#requires -Version 7.0

[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$MavenEvidence,
    [Parameter(Mandatory)][string]$AndroidEvidence,
    [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [ValidatePattern('^(?:[a-f0-9]{40})?$')][string]$BaseCommit = '',
    [Parameter(Mandatory)][string]$ReviewFile,
    [switch]$EngineRag
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $PSScriptRoot 'RentzAndroidQuickPlan.psm1') -Force

$ReviewFile = [IO.Path]::GetFullPath($ReviewFile)
foreach ($directory in $MavenEvidence, $AndroidEvidence) {
    $relative = [IO.Path]::GetRelativePath([IO.Path]::GetFullPath($directory), $ReviewFile)
    if (![IO.Path]::IsPathRooted($relative) -and $relative -notmatch '^\.\.(?:[/\\]|$)') {
        throw 'Write the review outside the original evidence directories.'
    }
}
Assert-AtfWritablePath -Path $ReviewFile -ProjectRoot $root
if (Test-Path -LiteralPath $ReviewFile) { throw 'Use a fresh Quick review file.' }
$null = New-Item -ItemType Directory -Force -Path (Split-Path -Parent $ReviewFile)

function Read-QuickEvidence([string]$Directory, [string]$Kind) {
    $location = [IO.Path]::GetFullPath($Directory)
    Assert-AtfPhysicalPath -Path $location
    $path = Join-Path $location 'result.json'
    Assert-AtfPhysicalPath -Path $path
    $bytes = [IO.File]::ReadAllBytes($path)
    $receipt = [Text.Encoding]::UTF8.GetString($bytes) | ConvertFrom-Json
    if ($receipt.schemaVersion -ne 1 -or $receipt.kind -cne $Kind -or
            $receipt.sourceCommit -cne $SourceCommit -or $receipt.sourceTree -cne $tree) {
        throw "The $Kind receipt identifies a different source."
    }
    $entries = @(Get-ChildItem -LiteralPath $location -Force -Recurse)
    if (@($entries | Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint }).Count) {
        throw "The $Kind evidence contains a reparse point."
    }
    $files = [Collections.Generic.Dictionary[string, object]]::new([StringComparer]::Ordinal)
    foreach ($entry in $entries | Where-Object { !$_.PSIsContainer }) {
        $name = [IO.Path]::GetRelativePath($location, $entry.FullName).Replace('\', '/')
        if ($name -cne 'result.json') { $files.Add($name, $entry) }
    }
    if ($files.Count -ne @($receipt.files).Count) { throw "The $Kind file inventory differs." }

    $seen = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    foreach ($record in $receipt.files) {
        if (!$seen.Add($record.path) -or !$files.ContainsKey($record.path)) {
            throw "The $Kind file inventory contains an unknown or duplicate path."
        }
        $file = $files[$record.path]
        if ($file.Length -ne $record.bytes -or (Get-FileHash -LiteralPath $file.FullName).Hash.ToLowerInvariant() -cne $record.sha256) {
            throw "The $Kind artifact bytes differ from the receipt."
        }
    }
    [pscustomobject]@{
        receipt = $receipt; files = $files; receiptPath = $path
        sha256 = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
    }
}

function Read-QuickXml($Evidence, [string]$Pattern) {
    $settings = [Xml.XmlReaderSettings]::new()
    $settings.DtdProcessing = [Xml.DtdProcessing]::Prohibit
    foreach ($name in $Evidence.files.Keys | Where-Object { $_ -cmatch $Pattern } | Sort-Object -CaseSensitive) {
        $file = $Evidence.files[$name]
        $reader = [Xml.XmlReader]::Create($file.FullName, $settings)
        try { $xml = [Xml.XmlDocument]::new(); $xml.Load($reader) }
        finally { $reader.Dispose() }
        $suite = $xml.DocumentElement
        $count = [int]$suite.GetAttribute('tests')
        if ($suite.LocalName -cne 'testsuite' -or $file.Name -cne "TEST-$($suite.GetAttribute('name')).xml" -or
                $count -lt 1 -or $suite.SelectNodes('testcase').Count -ne $count -or
                $suite.SelectNodes('testcase/failure|testcase/error|testcase/skipped').Count -or
                @(@('failures', 'errors', 'skipped') | Where-Object { $suite.GetAttribute($_) -cne '0' }).Count) {
            throw 'Quick contains an incomplete or failing JUnit suite.'
        }
        [pscustomobject]@{ tests = $count; suite = $suite; path = $name }
    }
}

function Save-QuickOriginals($Evidence, [string]$Destination) {
    $null = New-Item -ItemType Directory -Path $Destination
    Assert-AtfPhysicalPath -Path $Evidence.receiptPath
    [IO.File]::Copy($Evidence.receiptPath, (Join-Path $Destination 'result.json'))
    foreach ($record in $Evidence.receipt.files) {
        $source = $Evidence.files[$record.path].FullName
        Assert-AtfPhysicalPath -Path $source
        $target = Join-Path $Destination $record.path
        $null = New-Item -ItemType Directory -Force -Path (Split-Path -Parent $target)
        Assert-AtfPhysicalPath -Path $target
        [IO.File]::Copy($source, $target)
    }
    $retained = Read-QuickEvidence $Destination $Evidence.receipt.kind
    if ($retained.sha256 -cne $Evidence.sha256) { throw 'The retained Quick receipt differs from the original.' }
}

$review = [ordered]@{
    schemaVersion = 1; kind = 'quick-evidence-review'; authority = 'advisory'
    status = 'NEEDS_REVIEW'; sourceCommit = $SourceCommit; baseCommit = $BaseCommit
}
if ($EngineRag) {
    $review.kind = 'quick-engine-rag-review'
    $review.question = 'gate:quick-engine-review'
    $review.reviewerSha256 = (Get-FileHash -LiteralPath $PSCommandPath).Hash.ToLowerInvariant()
}

try {
    $tree = git -C $root rev-parse --verify "$SourceCommit^{tree}"
    if ($LASTEXITCODE -or $tree -cnotmatch '^[a-f0-9]{40}$') { throw 'The Quick source tree is unavailable.' }
    $plan = Get-RentzAndroidQuickPlan
    if ($BaseCommit -and $BaseCommit -cne $SourceCommit) {
        git -C $root merge-base --is-ancestor $BaseCommit $SourceCommit 2>$null
        if (!$LASTEXITCODE) {
            $paths = git -C $root diff --no-renames --name-only -z $BaseCommit $SourceCommit --
            if ($LASTEXITCODE) { throw 'The Quick source diff is unavailable.' }
            $changed = @(($paths -join "`n") -split "`0" | Where-Object { $_ })
            $plan = Get-RentzAndroidQuickPlan -Paths $changed -BaseVerified
        }
    }
    $review.sourceTree = $tree
    $review.plan = $plan
    if ($EngineRag) {
        if ($plan.decision -cne 'engine-test-inputs-changed') {
            throw 'Quick RAG requires a verified base and an engine-test-only JVM plan.'
        }
        $pinnedPlanner = git -C $root rev-parse --verify "$($SourceCommit):scripts/RentzAndroidQuickPlan.psm1"
        if ($LASTEXITCODE) { throw 'The impact policy at the pinned source is unavailable.' }
        $loadedPlanner = git -C $root hash-object -- (Join-Path $PSScriptRoot 'RentzAndroidQuickPlan.psm1')
        if ($LASTEXITCODE -or $pinnedPlanner -cne $loadedPlanner) {
            throw 'The loaded impact policy differs from the pinned source.'
        }
        $review.impactPolicyBlob = $pinnedPlanner
        $prefix = 'rentz-lab-app/game-core/src/test/java/'
        $suitePaths = @($plan.affectedPaths)
        if (@($suitePaths | Where-Object { $_ -cnotmatch ('^' + [regex]::Escape($prefix) + '(?:[\w$]+/)+[\w$]+Test\.java$') }).Count) {
            throw 'Quick RAG accepts a single Java test suite change.'
        }
        $delta = @(git -C $root -c core.quotePath=false diff --find-renames --name-status $BaseCommit $SourceCommit -- @suitePaths)
        if ($LASTEXITCODE -or $delta.Count -ne 1 -or $delta[0] -cnotmatch '^(?:A|M|R\d+)\t') {
            throw 'Quick RAG accepts one added, modified or renamed test suite.'
        }
        $suitePath = $delta[0].Split([char]9)[-1]
        $suiteName = $suitePath.Substring($prefix.Length, $suitePath.Length - $prefix.Length - '.java'.Length).Replace('/', '.')
        $review.changedSuite = [ordered]@{ path = $suitePath; name = $suiteName }
    }

    $maven = Read-QuickEvidence $MavenEvidence 'jvm-selection'
    $android = Read-QuickEvidence $AndroidEvidence 'android-jvm-quick'
    $m = $maven.receipt
    $a = $android.receipt
    if ($m.status -cne 'PASS' -or $m.mavenExitCode -ne 0 -or $m.module -cne 'atf-tests' -or !$m.runId -or
            !@($m.selectors).Count -or !$maven.files.ContainsKey('maven.log') -or
            !(Select-String -LiteralPath $maven.files['maven.log'].FullName -Pattern '^\[INFO\]\s+BUILD SUCCESS\s*$' -Quiet)) {
        throw 'The Maven Quick selection has no passing receipt and log.'
    }
    if ($EngineRag) {
        $registry = git -C $root show "$($SourceCommit):config/test-collections.json"
        if ($LASTEXITCODE) { throw 'The pinned Quick selector registry is unavailable.' }
        $selectors = (($registry -join [char]10) | ConvertFrom-Json).collections.quick.maven
        if (!@($selectors).Count -or ($selectors -join ',') -cne ($m.selectors -join ',')) {
            throw 'Maven selectors differ from the Quick registry at the pinned source.'
        }
    }
    git -C $root cat-file -e "$($SourceCommit):scripts/RentzQuickReleaseChecks.psm1" 2>$null
    if (!$LASTEXITCODE) {
        Import-Module (Join-Path $PSScriptRoot 'RentzQuickReleaseChecks.psm1') -Force
        $releasePlan = Get-RentzQuickReleasePlan -Repository $root -SourceCommit $SourceCommit -BaseCommit $BaseCommit
        if (!$maven.files.ContainsKey('release-checks.json') -or !$maven.files.ContainsKey('release-checks.log')) {
            throw 'Quick release inputs have no retained verdict or log.'
        }
        $release = Get-Content -Raw -LiteralPath $maven.files['release-checks.json'].FullName | ConvertFrom-Json
        $releaseStatus = if ($releasePlan.run) { 'PASS' } else { 'SKIPPED' }
        if ($release.schemaVersion -ne 1 -or $release.kind -cne 'quick-release-inputs' -or
                $release.sourceCommit -cne $SourceCommit -or $release.baseCommit -cne $BaseCommit -or
                $release.status -cne $releaseStatus -or $release.findings.Count -or $release.diagnostic -or
                $release.decision -cne $releasePlan.decision -or
                ($release.affectedPaths -join [char]0) -cne ($releasePlan.affectedPaths -join [char]0)) {
            throw 'The Quick release verdict differs from the recomputed source plan.'
        }
        $review.releaseInputs = [ordered]@{
            status=$release.status; decision=$release.decision; affectedPaths=$release.affectedPaths
            receiptSha256=(Get-FileHash -LiteralPath $maven.files['release-checks.json'].FullName).Hash.ToLowerInvariant()
            registrySha256=$release.registrySha256
        }
    }


    $pinnedPom = (git -C $root show "$($SourceCommit):pom.xml") -join [char]10
    if ($LASTEXITCODE) { throw 'The pinned Maven project is unavailable.' }
    $profiles = @([regex]::Matches($pinnedPom, '<name>!rentz\.maven\.reuse\.(bootstrap-[a-z-]+)</name>') |
        ForEach-Object { $_.Groups[1].Value } | Sort-Object -CaseSensitive)
    if ($profiles.Count) {
        if (!$maven.files.ContainsKey('maven-bootstrap.json')) { throw 'Quick has no Maven bootstrap receipt.' }
        $bootstrap = Get-Content -Raw -LiteralPath $maven.files['maven-bootstrap.json'].FullName | ConvertFrom-Json
        $expectedInstalls = @()
        $observedProfiles = @(foreach ($library in $bootstrap.libraries) {
            $pair = @($library.files)
            if ($library.decision -cnotin @('install','reuse') -or $pair.Count -ne 2 -or
                @($pair | Where-Object { $_.path -clike '*.jar' }).Count -ne 1 -or
                @($pair | Where-Object { $_.path -clike '*.pom' }).Count -ne 1 -or
                @($pair | Where-Object {
                    $_.sha256 -cnotmatch '^[a-f0-9]{64}$' -or $_.afterSha256 -cne $_.sha256 -or
                    ($library.decision -ceq 'reuse' -and (!$_.locallyInstalled -or $_.beforeSha256 -cne $_.sha256))
                }).Count) {
                throw 'Quick Maven bootstrap does not attest a verified JAR/POM pair.'
            }
            if ($library.decision -ceq 'install') { $expectedInstalls += $library.profile }
            $library.profile
        })
        $log = Get-Content -Raw -LiteralPath $maven.files['maven.log'].FullName
        $installs = @([regex]::Matches($log, 'install-file \((bootstrap-[a-z-]+)\)') | ForEach-Object { $_.Groups[1].Value })
        if ($bootstrap.schemaVersion -ne 1 -or $bootstrap.kind -cne 'maven-local-libraries' -or
                $bootstrap.status -cne 'VERIFIED' -or $bootstrap.mavenExitCode -ne 0 -or $bootstrap.mismatches.Count -or
                (($observedProfiles | Sort-Object -CaseSensitive) -join ',') -cne ($profiles -join ',') -or
                (($installs | Sort-Object -CaseSensitive) -join ',') -cne (($expectedInstalls | Sort-Object -CaseSensitive) -join ',')) {
            throw 'Quick Maven bootstrap receipt and original log disagree.'
        }
        $review.mavenBootstrap = [ordered]@{
            status=$bootstrap.status; installed=$installs.Count; reused=$profiles.Count-$installs.Count
            receiptSha256=(Get-FileHash -LiteralPath $maven.files['maven-bootstrap.json'].FullName).Hash.ToLowerInvariant()
        }
    }

    $mavenXml = @(Read-QuickXml $maven '^junit/[^/]+/TEST-[^/]+\.xml$')
    foreach ($record in $mavenXml) {
        $expected = @{ 'atf.evidence.source' = $SourceCommit; 'atf.evidence.runId' = $m.runId; test = ($m.selectors -join ',') }
        foreach ($stamp in $expected.GetEnumerator()) {
            $property = @($record.suite.SelectNodes('properties/property') | Where-Object { $_.GetAttribute('name') -ceq $stamp.Key })
            if ($property.Count -ne 1 -or $property[0].GetAttribute('value') -cne $stamp.Value) { throw 'A Maven XML run stamp differs.' }
        }
    }
    if (!$mavenXml.Count -or ($mavenXml | Measure-Object tests -Sum).Sum -ne $m.tests) {
        throw 'Maven XML and receipt totals disagree.'
    }

    $tasks = @(
        if ($plan.runAndroid) { ':app:rentzAndroidJvmCoverage' }
        if ($plan.runEngine) { ':game-core:test' }
    )
    if ([string]$a.baseCommit -cne $BaseCommit -or $a.decision -cne $plan.decision -or
            ($a.affectedPaths -join "`0") -cne ($plan.affectedPaths -join "`0") -or
            ($a.gradleTasks -join "`0") -cne ($tasks -join "`0")) {
        throw 'The Android receipt differs from the recomputed impact plan.'
    }
    if ($tasks.Count) {
        if ($a.status -cne 'PASS' -or $a.gradleExitCode -ne 0 -or !$android.files.ContainsKey('gradle.log') -or
                !(Select-String -LiteralPath $android.files['gradle.log'].FullName -Pattern '^BUILD SUCCESSFUL(?: |$)' -Quiet)) {
            throw 'The selected Gradle tasks have no passing receipt and log.'
        }
    } elseif ($a.status -cne 'SKIPPED' -or $android.files.Count) {
        throw 'An unaffected Android diff requires a receipt-only verdict.'
    }
    $appXml = @(Read-QuickXml $android '^junit/TEST-[^/]+\.xml$')
    $engineXml = @(Read-QuickXml $android '^engine-junit/TEST-[^/]+\.xml$')
    $appTests = [int](($appXml | Measure-Object tests -Sum).Sum)
    $engineTests = [int](($engineXml | Measure-Object tests -Sum).Sum)
    if ([bool]$appTests -ne $plan.runAndroid -or [bool]$engineTests -ne $plan.runEngine -or
            $null -eq $a.testCounts.android -or $null -eq $a.testCounts.engine -or $null -eq $a.tests -or
            $appTests -ne $a.testCounts.android -or $engineTests -ne $a.testCounts.engine -or ($appTests + $engineTests) -ne $a.tests) {
        throw 'Gradle XML counts disagree with the receipt or selected population.'
    }

    $review.maven = [ordered]@{ receiptSha256 = $maven.sha256; selectors = $m.selectors; xml = $mavenXml.Count; tests = $m.tests }
    $review.android = [ordered]@{
        receiptSha256 = $android.sha256; decision = $a.decision; tasks = $tasks; appTests = $appTests; engineTests = $engineTests
    }
    if ($EngineRag) {
        $mavenSuite = @($mavenXml | Where-Object { $_.suite.GetAttribute('name') -ceq $suiteName })
        $engineSuite = @($engineXml | Where-Object { $_.suite.GetAttribute('name') -ceq $suiteName })
        if ($mavenSuite.Count -ne 1 -or $engineSuite.Count -ne 1) {
            throw 'The changed suite must have one original XML in each JVM runner.'
        }
        $originals = Join-Path (Split-Path -Parent $ReviewFile) 'originals'
        $null = New-Item -ItemType Directory -Path $originals
        Save-QuickOriginals $maven (Join-Path $originals 'maven')
        Save-QuickOriginals $android (Join-Path $originals 'engine')
        $review.maven.originals = 'originals/maven'
        $review.android.originals = 'originals/engine'
        $review.changedSuite.maven = [ordered]@{ xml = "originals/maven/$($mavenSuite[0].path)"; tests = $mavenSuite[0].tests }
        $review.changedSuite.engine = [ordered]@{ xml = "originals/engine/$($engineSuite[0].path)"; tests = $engineSuite[0].tests }
    }
    $review.status = 'RECEIPTS_MATCHED'
} catch {
    $review.diagnostic = $_.Exception.Message
    throw
} finally {
    $review | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath $ReviewFile -Encoding utf8NoBOM
}
