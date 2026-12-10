#requires -Version 7.0
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [ValidatePattern('^(?:[a-f0-9]{40})?$')][string]$BaseCommit = '',
    [string]$Sdk = $env:ANDROID_HOME,
    [string]$MavenRepository,
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1') -Force
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
$relative = [IO.Path]::GetRelativePath($root, $RunRoot)
if (($relative -notmatch '^\.\.(?:[/\\]|$)' -and -not [IO.Path]::IsPathRooted($relative)) -or
        (Test-Path -LiteralPath $RunRoot)) { throw 'Use a fresh external run directory.' }
Assert-AtfPhysicalPath -Path $RunRoot

$commit = git -C $root rev-parse --verify "$SourceCommit^{commit}"
if ($LASTEXITCODE -or $commit -cne $SourceCommit) { throw 'Android source commit could not be pinned.' }
$tree = git -C $root rev-parse "$commit^{tree}"
if ($LASTEXITCODE) { throw 'Android source tree could not be pinned.' }

# Treat a rename as a deletion and an addition so both paths can trigger the suite.
$decision = 'base-unavailable'
$affected = @()
if ($BaseCommit -and $BaseCommit -cne $commit) {
    git -C $root merge-base --is-ancestor $BaseCommit $commit 2>$null
    if ($LASTEXITCODE -eq 0) {
        $paths = @(git -C $root -c core.quotePath=false diff --name-only --no-renames $BaseCommit $commit --)
        if ($LASTEXITCODE -eq 0) {
            $affected = @($paths | Where-Object {
                ($_ -cmatch '^rentz-lab-app/' -and $_ -inotmatch '\.md$') -or
                $_ -cin @('.gitattributes', '.github/workflows/rentz-jvm-qualification.yml',
                    'scripts/run-rentz-android-quick.ps1', 'scripts/InfrastructureWorkspaces.psm1')
            })
            $decision = if ($affected.Count) { 'android-inputs-changed' } else { 'no-android-inputs-changed' }
        }
    }
}

$evidence = Join-Path $RunRoot 'evidence'
$null = New-Item -ItemType Directory -Path $evidence
$status = 'SKIPPED'
$exitCode = $null
$errorMessage = $null
$archiveHash = $null
$suites = @()
$counters = @()
$coverage = Join-Path $RunRoot 'coverage'
try {
    if ($decision -ne 'no-android-inputs-changed') {
        $status = 'FAIL'
        if (!$Sdk -or !(Test-Path -LiteralPath $Sdk -PathType Container)) { throw 'Android SDK is unavailable.' }
        $stage = Join-Path $RunRoot 'source'
        $archive = Join-Path $RunRoot 'source.zip'
        git -C $root archive --format=zip --output=$archive $commit rentz-lab-app
        if ($LASTEXITCODE) { throw 'Android source archive failed.' }
        $archiveHash = (Get-FileHash -LiteralPath $archive).Hash.ToLowerInvariant()
        Expand-Archive -LiteralPath $archive -DestinationPath $stage
        $lab = Join-Path $stage 'rentz-lab-app'
        ('sdk.dir=' + [IO.Path]::GetFullPath($Sdk).Replace('\', '/')) |
            Set-Content -LiteralPath (Join-Path $lab 'local.properties') -Encoding ascii

        $arguments = @('--no-daemon', '--console=plain', '-p', $lab,
            "-Prentz.coverageDir=$coverage", ':app:rentzAndroidJvmCoverage')
        if ($MavenRepository) {
            $arguments += "-Prentz.mavenRepository=$([IO.Path]::GetFullPath($MavenRepository).Replace('\', '/'))"
        }
        if ($Offline) { $arguments += '--offline' }
        $log = Join-Path $evidence 'gradle.log'
        & (Join-Path $lab 'gradlew.bat') @arguments *> $log
        $exitCode = $LASTEXITCODE

        $junit = Join-Path $evidence 'junit'
        $null = New-Item -ItemType Directory -Path $junit
        $reports = Join-Path "$coverage-build" 'test-results/testDebugUnitTest'
        foreach ($file in Get-ChildItem -LiteralPath $reports -Filter 'TEST-*.xml' -File -ErrorAction SilentlyContinue) {
            Copy-Item -LiteralPath $file.FullName -Destination $junit
        }
        foreach ($file in Get-ChildItem -LiteralPath $junit -Filter 'TEST-*.xml' -File) {
            [xml]$xml = Get-Content -LiteralPath $file.FullName -Raw
            $suite = $xml.testsuite
            if ($file.Name -cne "TEST-$($suite.name).xml" -or [int]$suite.tests -ne @($suite.testcase).Count) {
                throw "Invalid JUnit suite inventory in $($file.Name)."
            }
            $suites += [pscustomobject]@{
                name = [string]$suite.name; tests = [int]$suite.tests; failures = [int]$suite.failures
                errors = [int]$suite.errors; skipped = [int]$suite.skipped
            }
        }
        if ($exitCode -ne 0) { throw "Gradle failed with exit $exitCode. Read gradle.log." }
        $testRoot = Join-Path $lab 'app/src/test/java'
        $expected = @(Get-ChildItem -LiteralPath $testRoot -Filter '*Test.java' -File -Recurse | ForEach-Object {
            [IO.Path]::GetRelativePath($testRoot, $_.FullName).Replace('\', '/').Replace('/', '.') -creplace '\.java$', ''
        })
        if (!$suites.Count -or (Compare-Object $expected @($suites.name) -CaseSensitive) -or
                @($suites | Where-Object { !$_.tests -or $_.failures -or $_.errors -or $_.skipped }).Count -or
                !(Select-String -LiteralPath $log -Pattern '^BUILD SUCCESSFUL\b' -Quiet)) {
            throw 'The Android JVM population or Gradle verdict could not be verified.'
        }
        Copy-Item -LiteralPath $coverage -Destination $evidence -Recurse
        [xml]$report = Get-Content -LiteralPath (Join-Path $evidence 'coverage/jacoco.xml') -Raw
        $counters = @($report.report.counter | ForEach-Object {
            [ordered]@{ type = [string]$_.type; covered = [int]$_.covered; missed = [int]$_.missed }
        })
        if (!($counters | Where-Object { $_.type -ceq 'LINE' -and $_.covered -gt 0 }) -or
                !(Test-Path -LiteralPath (Join-Path $coverage 'html/index.html') -PathType Leaf)) {
            throw 'JaCoCo did not report executed Android application classes.'
        }
        $status = 'PASS'
    }
} catch {
    $errorMessage = $_.Exception.Message
} finally {
    $files = @(Get-ChildItem -LiteralPath $evidence -Recurse -File | Sort-Object FullName | ForEach-Object {
        [ordered]@{
            path = [IO.Path]::GetRelativePath($evidence, $_.FullName).Replace('\', '/')
            bytes = $_.Length
            sha256 = (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()
        }
    })
    [ordered]@{
        schemaVersion = 1; kind = 'android-jvm-quick'; status = $status; decision = $decision
        sourceCommit = $commit; sourceTree = $tree; baseCommit = $BaseCommit; affectedPaths = $affected
        sourceArchiveSha256 = $archiveHash; gradleExitCode = $exitCode; error = $errorMessage
        tests = [int](($suites | Measure-Object -Property tests -Sum).Sum); suites = $suites
        coverage = $counters; files = $files
    } | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding utf8NoBOM
}
if ($errorMessage) { throw $errorMessage }
Write-Output (Join-Path $evidence 'result.json')
