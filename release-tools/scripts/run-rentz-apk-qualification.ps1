#requires -Version 7.0
param(
    [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [Parameter(Mandatory)][ValidatePattern('^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)$')][string]$Version,
    [Parameter(Mandatory)][string]$RunRoot,
    [string]$ResumeNativeFrom
)

$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $PSScriptRoot 'RentzExecutionArchive.psm1') -Force
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
Assert-AtfArtifactPath -Path $RunRoot -ProjectRoot $project
if (Test-Path -LiteralPath $RunRoot) { throw 'Use a fresh APK qualification directory.' }

$producerRun = $RunRoot
$resume = $null
$originals = @{}
if ($ResumeNativeFrom) {
    $producerRun = [IO.Path]::TrimEndingDirectorySeparator([IO.Path]::GetFullPath($ResumeNativeFrom))
    Assert-AtfArtifactPath -Path $producerRun -ProjectRoot $project
    $separator = [IO.Path]::DirectorySeparatorChar
    if ($RunRoot.Equals($producerRun, [StringComparison]::OrdinalIgnoreCase) -or
        $RunRoot.StartsWith($producerRun + $separator, [StringComparison]::OrdinalIgnoreCase) -or
        $producerRun.StartsWith([IO.Path]::TrimEndingDirectorySeparator($RunRoot) + $separator, [StringComparison]::OrdinalIgnoreCase)) {
        throw 'Use a fresh qualification directory outside the interrupted attempt.'
    }
}

$evidence = Join-Path $RunRoot 'evidence'
$candidate = Join-Path $RunRoot 'candidate'
$null = New-Item -ItemType Directory -Path $evidence
$regression = Join-Path $producerRun 'regression'
$ui = Join-Path $producerRun 'ui-build'
$native = Join-Path $RunRoot 'native'
$build = Join-Path $RunRoot 'signed-build'
$rag = Join-Path $RunRoot 'rag'
$smoke = Join-Path $RunRoot 'smoke'
$clock = [Diagnostics.Stopwatch]::StartNew()
$stages = [Collections.Generic.List[object]]::new()
$ready = $false
$failure = ''
$apkSha256 = ''
$executionArchive = $null
$preflightEvidence = @('android-preflight/result.json', 'android-preflight/lease.json',
    'android-preflight/device-state.txt', 'android-preflight/device-state.stderr.txt')

function Complete-QualificationStage([string]$Status) {
    $current = $stages[$stages.Count - 1]
    $current.elapsedMs = $clock.ElapsedMilliseconds - $current.startMs
    $current.status = $Status
}

function Start-QualificationStage([string]$Name) {
    if ($stages.Count) { Complete-QualificationStage 'PASS' }
    $stages.Add([ordered]@{
        stage = $Name
        startMs = $clock.ElapsedMilliseconds
        elapsedMs = $null
        status = 'RUNNING'
    })
}

function Read-RunJson([string]$RelativePath, [string]$Root = $RunRoot) {
    $file = Join-Path $Root $RelativePath
    Assert-AtfPhysicalPath -Path $file
    Get-Content -Raw -LiteralPath $file | ConvertFrom-Json
}

function Save-Original([string]$RelativePath, [string]$Root = $RunRoot, [string]$Target = $RelativePath) {
    $source = Join-Path $Root $RelativePath
    Assert-AtfPhysicalPath -Path $source
    $before = Get-Item -LiteralPath $source
    $hash = (Get-FileHash -LiteralPath $source).Hash.ToLowerInvariant()
    if ($Root -ceq $producerRun -and $ResumeNativeFrom -and $RelativePath -cne 'evidence/result.json') {
        $entry = $originals[$RelativePath]
        if (!$entry -or $entry.path -cne $RelativePath -or $entry.bytes -ne $before.Length -or $entry.sha256 -cne $hash) {
            throw "Original qualification evidence differs at $RelativePath."
        }
        $originals.Remove($RelativePath)
    }
    $destination = Join-Path $evidence $Target
    $null = New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destination)
    Copy-Item -LiteralPath $source -Destination $destination
    if ($hash -ine (Get-FileHash -LiteralPath $destination).Hash) {
        throw "Evidence changed while copying $RelativePath."
    }
}

function Save-QualifiedRegression {
    $component = Read-RunJson 'regression/result.json' $producerRun
    if ($component.status -cne 'PASS' -or $component.sourceCommit -cne $SourceCommit -or
            $component.collection.name -cne 'regression' -or $component.componentExtentQualified -isnot [bool] -or
            !$component.componentExtentQualified) {
        throw 'The source-bound full regression did not qualify.'
    }
    foreach ($path in @('result.json', 'maven.log', 'source-identity.json', 'component-suite-extent.html',
            'android-jvm/result.json', 'android-jvm/gradle.log', 'android-jvm/gradle-test-evidence.json')) {
        Save-Original "regression/$path" $producerRun
    }
    if ($component.mavenBootstrap) {
        Save-Original 'regression/maven-bootstrap.json' $producerRun
        $cacheProof = Read-RunJson 'regression/maven-bootstrap.json' $producerRun
        $retained = Join-Path $evidence 'regression/maven-bootstrap.json'
        if ($component.mavenBootstrap.path -cne 'maven-bootstrap.json' -or
            $component.mavenBootstrap.status -cne 'VERIFIED' -or $cacheProof.status -cne 'VERIFIED' -or
            (Get-FileHash -LiteralPath $retained).Hash -ine $component.mavenBootstrap.sha256) {
            throw 'The verified Maven bootstrap receipt differs from the original regression.'
        }
    }
    foreach ($module in @('atf-tests', 'rentz-lab-app-game-core', 'android-jvm')) {
        $relative = "regression/$module"
        $paths = @(Get-ChildItem -LiteralPath (Join-Path $producerRun $relative) -File -Filter 'TEST-*.xml')
        if (!$paths.Count) { throw "Original XML population is empty at $relative." }
        foreach ($path in $paths) { Save-Original "$relative/$($path.Name)" $producerRun }
    }
    return $component
}

function Save-QualifiedUiBuild {
    $receipt = Read-RunJson 'ui-build/ui-sanity-build-qualification.json' $producerRun
    if ($receipt.status -cne 'PASS' -or $receipt.sourceCommit -cne $SourceCommit -or $receipt.versionName -cne $Version) {
        throw 'The isolated UI APK does not identify the staged candidate.'
    }
    Save-Original 'ui-build/ui-sanity-build-qualification.json' $producerRun
    Save-Original 'ui-build/build.log' $producerRun
    if ($ResumeNativeFrom) {
        $apk = Join-Path $ui 'rentz-lab-ui-sanity.apk'
        Assert-AtfPhysicalPath -Path $apk
        if ($receipt.componentRun -ine $regression -or $receipt.apk -ine $apk -or
            $receipt.applicationId -cne 'ro.rentzlab.app.uisanity' -or $receipt.newAuditedCases -lt 1 -or
            (Get-FileHash -LiteralPath $apk).Hash -ine $receipt.apkSha256) {
            throw 'The original UI APK or its regression binding differs from the qualification receipt.'
        }
    }
}

function Read-NativeResume {
    $relative = 'native-resume/original-qualification.json'
    Save-Original 'evidence/result.json' $producerRun $relative
    $path = Join-Path $evidence $relative
    $prior = Get-Content -Raw -LiteralPath $path | ConvertFrom-Json
    $names = $prior.stages.stage -join ','
    $expected = if ($names -ceq 'identity,android-preflight,regression,ui-build,native') {
        'PASS,PASS,PASS,PASS,FAIL'
    } elseif ($names -ceq 'identity,regression,ui-build,native') {
        'PASS,PASS,PASS,FAIL'
    } else { '' }
    if ($prior.schemaVersion -ne 1 -or $prior.kind -cne 'apk-qualification' -or
        $prior.status -cne 'BLOCKED' -or $prior.stage -cne 'native' -or
        $prior.sourceCommit -cne $SourceCommit -or $prior.version -cne $Version -or
        !$expected -or ($prior.stages.status -join ',') -cne $expected) {
        throw 'Resume requires a terminal native failure after passing regression and UI build on the same candidate.'
    }
    if ((Test-Path -LiteralPath (Join-Path $producerRun 'native')) -or
        @($prior.files | Where-Object { $_.path -clike 'native/*' }).Count) {
        throw 'The original attempt contains native output. Review Android restoration before a fresh qualification.'
    }
    foreach ($entry in $prior.files) {
        if ($entry.path -cnotmatch '^(regression|ui-build)/') { continue }
        if ($originals.ContainsKey($entry.path)) { throw "Original qualification lists $($entry.path) more than once." }
        $originals.Add($entry.path, $entry)
    }
    return [ordered]@{
        originalRun = $producerRun
        receipt = $relative
        receiptSha256 = (Get-FileHash -LiteralPath $path).Hash.ToLowerInvariant()
    }
}

try {
    Start-QualificationStage 'identity'
    if ((Get-AtfReleaseSourceCommit -SourceRoot $project -ProjectRoot $project) -cne $SourceCommit) {
        throw 'The registered release worktree differs from the requested source.'
    }
    $catalog = Get-Content -LiteralPath (Join-Path $project 'artifacts/index.json') -Raw | ConvertFrom-Json
    if ($catalog.candidate.version -cne $Version -or $catalog.candidate.versionCode -le 0 -or $catalog.currentVersion -ceq $Version) {
        throw 'The requested version must be the staged candidate in artifacts/index.json.'
    }

    if ($ResumeNativeFrom) {
        Start-QualificationStage 'native-resume-inputs'
        $resume = Read-NativeResume
        $component = Save-QualifiedRegression
        Save-QualifiedUiBuild
        if ($originals.Count) { throw 'Some original regression or UI build evidence is missing.' }
    }

    Start-QualificationStage 'android-preflight'
    Import-Module (Join-Path $PSScriptRoot '../../scripts/RentzAndroidPreflight.psm1') -Force
    Invoke-RentzAndroidPreflight -RunRoot (Join-Path $RunRoot 'android-preflight') | Out-Null
    foreach ($path in $preflightEvidence) { Save-Original $path }

    if (!$ResumeNativeFrom) {
        Start-QualificationStage 'regression'
        & (Join-Path $PSScriptRoot '../../scripts/run-rentz-components.ps1') -Collection regression -SourceRoot $project -RunRoot $regression | Out-Null
        $component = Save-QualifiedRegression

        Start-QualificationStage 'ui-build'
        & (Join-Path $PSScriptRoot 'build-rentz-android.ps1') -UiSanityOnly -ComponentRun $regression -RunRoot $ui | Out-Null
        Save-QualifiedUiBuild
    }

    Start-QualificationStage 'native'
    $uiQualification = Join-Path $ui 'ui-sanity-build-qualification.json'
    & (Join-Path $project 'atf-tests/tools/run-shared-ui-sanity.ps1') -BuildQualification $uiQualification `
        -ComponentRun $regression -ConsecutiveSubgames -CompactConsecutive -RunRoot $native | Out-Null
    Save-Original 'native/result.json'
    Save-Original 'native/android-extent.html'

    Start-QualificationStage 'prebuild-and-sign'
    # The release builder evaluates the native RAG gate itself before opening the signing identity.
    & (Join-Path $PSScriptRoot 'build-rentz-android.ps1') -Configuration Release -ComponentRun $regression `
        -UiBuildRun $ui -NativeUiRun $native -RunRoot $build | Out-Null
    $product = Read-RunJson 'signed-build/build-qualification.json'
    $prebuild = Read-RunJson 'signed-build/rag-prebuild/report/release-rag-report.json'
    if ($product.status -cne 'PASS' -or $product.sourceCommit -cne $SourceCommit -or
            $product.productVersionName -cne $Version -or $product.versionCode -ne $catalog.candidate.versionCode -or
            $prebuild.releaseWorkflow.readyForProductBuild -isnot [bool] -or !$prebuild.releaseWorkflow.readyForProductBuild -or
            $prebuild.releaseWorkflow.sourceCommit -cne $SourceCommit) {
        throw 'The prebuild verdict or signed APK receipt differs from the reviewed candidate.'
    }
    foreach ($name in @('build-qualification.json', 'build.log', 'apk-signature.txt', 'gradle-test-evidence.json',
            'rag-prebuild/report/release-rag-report.json')) {
        Save-Original "signed-build/$name"
    }

    Start-QualificationStage 'release-build-rag'
    & (Join-Path $PSScriptRoot 'run-release-rag.ps1') -Question 'gate:release-build Rentz APK' `
        -ComponentRun $regression -UiBuildRun $ui -NativeUiRun $native -BuildRun $build -RunRoot $rag | Out-Null
    $review = Read-RunJson 'rag/report/release-rag-report.json'
    Save-Original 'rag/report/release-rag-report.json'
    if ($review.releaseWorkflow.readyForMainPromotionReview -isnot [bool] -or !$review.releaseWorkflow.readyForMainPromotionReview -or
            $review.releaseWorkflow.sourceCommit -cne $SourceCommit -or $review.releaseWorkflow.candidateVersion -cne $Version) {
        throw 'RAG did not admit the signed candidate for promotion review.'
    }

    Start-QualificationStage 'installed-smoke'
    & (Join-Path $PSScriptRoot 'run-rentz-signed-smoke.ps1') `
        -BuildQualification (Join-Path $build 'build-qualification.json') -RunRoot $smoke | Out-Null
    $installed = Read-RunJson 'smoke/result.json'
    if ($installed.status -cne 'PASS' -or $installed.sourceCommit -cne $SourceCommit -or
            $installed.installed.sha256 -ine $product.productApkSha256 -or
            $installed.leaseReleased -isnot [bool] -or !$installed.leaseReleased) {
        throw 'The installed APK smoke did not verify the signed product.'
    }
    foreach ($name in @('result.json', 'apksigner.log', 'home.png', 'setup.png')) { Save-Original "smoke/$name" }

    Start-QualificationStage 'export'
    $android = Read-RunJson 'regression/android-jvm/result.json' $producerRun
    $archiveInputs = @{
        Evidence = $evidence; Version = $Version; SourceCommit = $SourceCommit
        MavenTests = ($component.results | Measure-Object -Property tests -Sum).Sum
        AndroidJvmTests = ($android.tests | Measure-Object -Property tests -Sum).Sum
    }
    $executionArchive = New-RentzExecutionArchive @archiveInputs
    $name = "RentzLab-$Version.apk"
    $apk = Join-Path $build $name
    Assert-AtfPhysicalPath -Path $apk
    if ([IO.Path]::GetFullPath($product.productApk) -ine $apk -or
            (Get-Item -LiteralPath $apk).Length -ne $product.productApkBytes) {
        throw 'The signed artifact path or byte count differs from the build receipt.'
    }
    $apkSha256 = (Get-FileHash -LiteralPath $apk).Hash.ToLowerInvariant()
    if ($apkSha256 -ine $product.productApkSha256) { throw 'The signed APK digest differs.' }
    $null = New-Item -ItemType Directory -Path $candidate
    $destination = Join-Path $candidate $name
    Copy-Item -LiteralPath $apk -Destination $destination
    if ((Get-FileHash -LiteralPath $destination).Hash -ine $apkSha256) { throw 'The exported APK digest differs.' }
    "$apkSha256  $name" | Set-Content -LiteralPath "$destination.sha256" -Encoding ascii
    Complete-QualificationStage 'PASS'
    $clock.Stop()
    $ready = $true
} catch {
    Complete-QualificationStage 'FAIL'
    $clock.Stop()
    $failure = $_.Exception.Message
    foreach ($path in $preflightEvidence + @('regression/result.json', 'regression/maven.log', 'regression/android-jvm/gradle.log',
            'native/result.json', 'signed-build/rag-prebuild/report/release-rag-report.json',
            'signed-build/build.log', 'rag/report/release-rag-report.json', 'smoke/result.json')) {
        if ((Test-Path -LiteralPath (Join-Path $RunRoot $path) -PathType Leaf) -and
                !(Test-Path -LiteralPath (Join-Path $evidence $path))) {
            try { Save-Original $path }
            catch { $failure += " Evidence could not be copied from $path." }
        }
    }
    throw
} finally {
    $files = @(Get-ChildItem -LiteralPath $evidence -File -Recurse | Sort-Object FullName | ForEach-Object {
        [ordered]@{
            path = [IO.Path]::GetRelativePath($evidence, $_.FullName).Replace('\', '/')
            bytes = $_.Length
            sha256 = (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()
        }
    })
    [ordered]@{
        schemaVersion = 1; kind = 'apk-qualification'; sourceCommit = $SourceCommit; version = $Version
        status = $(if ($ready) { 'READY_FOR_MAIN_PROMOTION_REVIEW' } else { 'BLOCKED' })
        stage = $stages[$stages.Count - 1].stage; failure = $failure; apkSha256 = $apkSha256
        elapsedMs = $clock.ElapsedMilliseconds; stages = $stages; executionArchive = $executionArchive; resume = $resume; files = $files
    } | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding utf8NoBOM
}
Write-Output (Join-Path $evidence 'result.json')
