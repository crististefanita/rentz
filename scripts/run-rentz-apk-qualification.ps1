#requires -Version 7.0
param(
    [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [Parameter(Mandatory)][ValidatePattern('^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)$')][string]$Version,
    [Parameter(Mandatory)][string]$RunRoot
)

$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $PSScriptRoot 'RentzExecutionArchive.psm1') -Force
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
Assert-AtfArtifactPath -Path $RunRoot -ProjectRoot $project
if (Test-Path -LiteralPath $RunRoot) { throw 'Use a fresh APK qualification directory.' }

$evidence = Join-Path $RunRoot 'evidence'
$candidate = Join-Path $RunRoot 'candidate'
$null = New-Item -ItemType Directory -Path $evidence
$regression = Join-Path $RunRoot 'regression'
$ui = Join-Path $RunRoot 'ui-build'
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

function Read-RunJson([string]$RelativePath) {
    $file = Join-Path $RunRoot $RelativePath
    Assert-AtfPhysicalPath -Path $file
    Get-Content -Raw -LiteralPath $file | ConvertFrom-Json
}

function Save-Original([string]$RelativePath) {
    $source = Join-Path $RunRoot $RelativePath
    Assert-AtfPhysicalPath -Path $source
    $destination = Join-Path $evidence $RelativePath
    $null = New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destination)
    Copy-Item -LiteralPath $source -Destination $destination
    if ((Get-FileHash -LiteralPath $source).Hash -cne (Get-FileHash -LiteralPath $destination).Hash) {
        throw "Evidence changed while copying $RelativePath."
    }
}

function Save-XmlPopulation([string]$RelativePath) {
    $paths = @(Get-ChildItem -LiteralPath (Join-Path $RunRoot $RelativePath) -File -Filter 'TEST-*.xml')
    if (!$paths.Count) { throw "Original XML population is empty at $RelativePath." }
    foreach ($path in $paths) { Save-Original "$RelativePath/$($path.Name)" }
}

try {
    Start-QualificationStage 'identity'
    if ((Get-AtfReleaseSourceCommit -SourceRoot $project -ProjectRoot $project) -cne $SourceCommit) {
        throw 'The registered release worktree differs from the requested source.'
    }
    $catalog = Get-Content -LiteralPath (Join-Path $project 'release/index.json') -Raw | ConvertFrom-Json
    if ($catalog.candidate.version -cne $Version -or $catalog.candidate.versionCode -le 0 -or $catalog.currentVersion -ceq $Version) {
        throw 'The requested version must be the staged candidate in release/index.json.'
    }

    Start-QualificationStage 'android-preflight'
    Import-Module (Join-Path $PSScriptRoot 'RentzAndroidPreflight.psm1') -Force
    Invoke-RentzAndroidPreflight -RunRoot (Join-Path $RunRoot 'android-preflight') | Out-Null
    foreach ($path in $preflightEvidence) { Save-Original $path }

    Start-QualificationStage 'regression'
    & (Join-Path $PSScriptRoot 'run-rentz-components.ps1') -Collection regression -SourceRoot $project -RunRoot $regression | Out-Null
    $component = Read-RunJson 'regression/result.json'
    if ($component.status -cne 'PASS' -or $component.sourceCommit -cne $SourceCommit -or
            $component.collection.name -cne 'regression' -or $component.componentExtentQualified -isnot [bool] -or
            !$component.componentExtentQualified) {
        throw 'The source-bound full regression did not qualify.'
    }
    foreach ($name in @('result.json', 'maven.log', 'source-identity.json', 'component-suite-extent.html')) {
        Save-Original "regression/$name"
    }
    Save-Original 'regression/android-jvm/result.json'
    Save-Original 'regression/android-jvm/gradle.log'
    Save-Original 'regression/android-jvm/gradle-test-evidence.json'
    foreach ($module in @('atf-tests', 'rentz-lab-app-game-core', 'android-jvm')) {
        Save-XmlPopulation "regression/$module"
    }

    Start-QualificationStage 'ui-build'
    & (Join-Path $PSScriptRoot 'build-rentz-android.ps1') -UiSanityOnly -ComponentRun $regression -RunRoot $ui | Out-Null
    $uiReceipt = Read-RunJson 'ui-build/ui-sanity-build-qualification.json'
    if ($uiReceipt.status -cne 'PASS' -or $uiReceipt.sourceCommit -cne $SourceCommit -or $uiReceipt.versionName -cne $Version) {
        throw 'The isolated UI APK does not identify the staged candidate.'
    }
    Save-Original 'ui-build/ui-sanity-build-qualification.json'
    Save-Original 'ui-build/build.log'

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
    $android = Read-RunJson 'regression/android-jvm/result.json'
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
        elapsedMs = $clock.ElapsedMilliseconds; stages = $stages; executionArchive = $executionArchive; files = $files
    } | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding utf8NoBOM
}
Write-Output (Join-Path $evidence 'result.json')
