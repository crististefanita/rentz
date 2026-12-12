#requires -Version 7.0
[CmdletBinding(DefaultParameterSetName = 'Fresh')]
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [Parameter(Mandatory, ParameterSetName = 'Reuse')][string]$PreviousRun,
    [Parameter(Mandatory, ParameterSetName = 'Reuse')][ValidatePattern('^[a-f0-9]{64}$')][string]$PreviousReceiptSha256,
    [string]$MavenRepository,
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $PSScriptRoot 'RentzGradleEvidence.psm1') -Force
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
Assert-AtfArtifactPath -Path $RunRoot -ProjectRoot $root
if (Test-Path -LiteralPath $RunRoot) { throw 'Use a fresh engine evidence run directory.' }

$commit = git -C $root rev-parse --verify "$SourceCommit^{commit}"
if ($LASTEXITCODE -or $commit -cne $SourceCommit) { throw 'The requested source commit is unavailable.' }
$tree = git -C $root rev-parse --verify "${commit}:rentz-lab-app"
if ($LASTEXITCODE -or $tree -cnotmatch '^[a-f0-9]{40}$') { throw 'The Android project tree is unavailable.' }

$receiptName = 'engine-qualification.json'
$logName = 'build.log'
$null = New-Item -ItemType Directory -Path $RunRoot
$elapsed = [Diagnostics.Stopwatch]::StartNew()
$durations = [ordered]@{}
$originals = @{}
$baseCommit = $null
$changed = @()
$admission = 'no-prior-evidence'
$status = 'FAIL'
$failure = $null
$seal = $null
$testCount = 0
$execution = $null
$fingerprint = $null
$log = Join-Path $RunRoot $logName
$stage = Join-Path $RunRoot 'source/rentz-lab-app'

function Get-EvidenceHash([string]$Path) {
    Assert-AtfPhysicalPath -Path $Path
    (Get-FileHash -LiteralPath $Path).Hash.ToLowerInvariant()
}

function Save-PreviousFile([string]$RelativePath, [string]$Sha256) {
    $from = Join-Path $PreviousRun $RelativePath
    if ((Get-EvidenceHash $from) -cne $Sha256) { throw "Original evidence differs: $RelativePath" }
    $to = Join-Path $RunRoot "previous/$RelativePath"
    $null = New-Item -ItemType Directory -Path (Split-Path -Parent $to) -Force
    Copy-Item -LiteralPath $from -Destination $to
    if ((Get-EvidenceHash $to) -cne $Sha256) { throw "Retained evidence differs: $RelativePath" }
}

try {
    $archive = Join-Path $RunRoot 'source.zip'
    git -C $root archive --format=zip --output=$archive $commit rentz-lab-app
    if ($LASTEXITCODE) { throw 'Could not archive the pinned Android project.' }
    Expand-Archive -LiteralPath $archive -DestinationPath (Split-Path -Parent $stage)
    $entries = @(Get-ChildItem -LiteralPath $stage -Recurse -Force)
    if (@($entries | Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint }).Count) {
        throw 'The archived project contains a reparse point.'
    }
    $inventory = @($entries | Where-Object { !$_.PSIsContainer } | ForEach-Object {
        [ordered]@{
            path = [IO.Path]::GetRelativePath($stage, $_.FullName).Replace('\', '/')
            sha256 = (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()
        }
    })
    $fingerprint = Get-RentzGradleSourceFingerprint $inventory
    $durations.snapshotMilliseconds = $elapsed.ElapsedMilliseconds
    $elapsed.Restart()

    if ($PreviousRun) {
        try {
            $admission = 'prior-evidence-invalid'
            $PreviousRun = [IO.Path]::GetFullPath($PreviousRun)
            Assert-AtfArtifactPath -Path $PreviousRun -ProjectRoot $root
            Save-PreviousFile $receiptName $PreviousReceiptSha256
            $prior = Get-Content -Raw -LiteralPath (Join-Path $RunRoot "previous/$receiptName") | ConvertFrom-Json
            if ($prior.schemaVersion -ne 1 -or $prior.kind -cne 'game-core-jvm' -or
                    $prior.status -cne 'PASS' -or $prior.decision -cne 'EXECUTED' -or
                    $prior.sourceCommit -cnotmatch '^[a-f0-9]{40}$') {
                throw 'Expected an original passing execution of game-core.'
            }
            $baseCommit = $prior.sourceCommit
            $admission = 'base-unavailable'
            git -C $root merge-base --is-ancestor $baseCommit $commit 2>$null
            if ($LASTEXITCODE) { throw 'Original source is unavailable or outside the candidate history.' }
            $names = git -C $root diff --no-renames --name-only -z $baseCommit $commit --
            if ($LASTEXITCODE) { throw 'The source diff could not be verified.' }
            $changed = @(($names -join "`n") -split "`0" | Where-Object { $_ })
            $admission = 'outside-editorial-scope'
            if ($prior.projectTree -cne $tree -or !$changed.Count -or
                    @($changed | Where-Object { $_ -cnotmatch '^docs/[^\x00-\x1f]+\.md$' }).Count) {
                throw 'Only an editorial diff outside the Android project can reuse this run.'
            }

            $admission = 'prior-evidence-invalid'
            $admitted = Get-RentzOriginalGradleTask $PreviousRun $receiptName 'game-core' $baseCommit $fingerprint $root
            if (!$admitted -or $admitted.origin.receiptSha256 -cne $PreviousReceiptSha256) {
                throw 'The original Gradle receipt, log or XML could not be verified.'
            }
            $priorTests = ($admitted.xml | ForEach-Object { [int]$_['tests'] } | Measure-Object -Sum).Sum
            if ($prior.tests -ne $priorTests) { throw 'The original receipt and XML totals differ.' }
            Save-PreviousFile 'gradle-test-evidence.json' $admitted.origin.sealSha256
            $originalSeal = Get-Content -Raw -LiteralPath (Join-Path $RunRoot 'previous/gradle-test-evidence.json') | ConvertFrom-Json
            if (@($originalSeal.tasks).Count -ne 1) { throw 'Expected one original Gradle task.' }
            Save-PreviousFile $logName $originalSeal.logSha256
            Save-PreviousFile 'gradle-tests/game-core.json' $originalSeal.tasks[0].decisionSha256
            foreach ($xml in $admitted.xml) { Save-PreviousFile "tests/game-core/$($xml.file)" $xml.sha256 }
            $admitted.directory = Join-Path $RunRoot 'previous/tests/game-core'
            $admitted.origin.sourceCommit = $baseCommit
            $originals['game-core'] = $admitted
            $admission = 'editorial-original-verified'
        } catch {
            Write-Verbose $_.Exception.Message
        }
    }
    $durations.admissionMilliseconds = $elapsed.ElapsedMilliseconds
    $elapsed.Restart()

    $plan = New-RentzGradleEvidencePlan $RunRoot $fingerprint $originals
    $arguments = @('--no-daemon', '--console=plain', '--configure-on-demand', '-p', $stage,
        '-I', (Join-Path $stage 'gradle/test-evidence.init.gradle'), "-Prentz.gradleEvidencePlan=$plan")
    if ($MavenRepository) {
        $arguments += "-Prentz.mavenRepository=$([IO.Path]::GetFullPath($MavenRepository).Replace('\', '/'))"
    }
    if ($Offline) { $arguments += '--offline' }
    & (Join-Path $stage 'gradlew.bat') @arguments ':game-core:test' *> $log
    $gradleExit = $LASTEXITCODE
    $durations.gradleMilliseconds = $elapsed.ElapsedMilliseconds
    $elapsed.Restart()
    if ($gradleExit -ne 0) {
        Copy-RentzGradleXml $stage $RunRoot 'game-core'
        throw "Gradle failed with exit $gradleExit. Read $logName."
    }
    $seal = Save-RentzGradleTestEvidence $RunRoot $stage $logName $commit $fingerprint @('game-core') $originals
    $execution = Get-Content -Raw -LiteralPath (Join-Path $RunRoot 'gradle-tests/game-core.json') | ConvertFrom-Json
    $tests = Join-Path $stage 'game-core/src/test/java'
    $expected = @(Get-ChildItem -LiteralPath $tests -Filter '*Test.java' -File -Recurse | ForEach-Object {
        [IO.Path]::GetRelativePath($tests, $_.FullName).Replace('\', '/').Replace('/', '.') -creplace '\.java$', ''
    })
    if (Compare-Object $expected @($seal.tests | ForEach-Object { $_.name }) -CaseSensitive) {
        throw 'Original XML does not cover the expected game-core suites.'
    }
    $testCount = [int](($seal.tests | ForEach-Object { [int]$_['tests'] } | Measure-Object -Sum).Sum)
    if (!$testCount) { throw 'The engine suite reported zero cases.' }
    $durations.sealMilliseconds = $elapsed.ElapsedMilliseconds
    $status = 'PASS'
} catch {
    $failure = $_.Exception.Message
    throw
} finally {
    [ordered]@{
        schemaVersion = 1; kind = 'game-core-jvm'; status = $status
        sourceCommit = $commit; projectTree = $tree; sourceFingerprint = $fingerprint
        baseCommit = $baseCommit; changedPaths = $changed; admission = $admission
        decision = $execution.decision; reason = $execution.reason; inputsSha256 = $execution.inputsSha256
        originalReceiptSha256 = $(if ($execution.decision -ceq 'REUSED') { $PreviousReceiptSha256 })
        gradleTestEvidenceSha256 = $seal.sha256; tests = $testCount
        durations = $durations; error = $failure
    } | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath (Join-Path $RunRoot $receiptName) -Encoding utf8NoBOM
}
Write-Output (Join-Path $RunRoot $receiptName)
