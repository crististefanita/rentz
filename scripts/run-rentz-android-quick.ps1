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
Import-Module (Join-Path $PSScriptRoot 'RentzAndroidQuickPlan.psm1') -Force
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
$relative = [IO.Path]::GetRelativePath($root, $RunRoot)
if (($relative -notmatch '^\.\.(?:[/\\]|$)' -and -not [IO.Path]::IsPathRooted($relative)) -or
        (Test-Path -LiteralPath $RunRoot)) { throw 'Use a fresh external run directory.' }
Assert-AtfPhysicalPath -Path $RunRoot
if ($MavenRepository) {
    $MavenRepository = [IO.Path]::GetFullPath($MavenRepository)
    Assert-AtfWritablePath -Path $MavenRepository -ProjectRoot $root
}

$commit = git -C $root rev-parse --verify "$SourceCommit^{commit}"
if ($LASTEXITCODE -or $commit -cne $SourceCommit) { throw 'Android source commit could not be pinned.' }
$tree = git -C $root rev-parse "$commit^{tree}"
if ($LASTEXITCODE) { throw 'Android source tree could not be pinned.' }

# Treat a rename as a deletion and an addition so each source set can trigger its suite.
$plan = Get-RentzAndroidQuickPlan
if ($BaseCommit -and $BaseCommit -cne $commit) {
    git -C $root merge-base --is-ancestor $BaseCommit $commit 2>$null
    if ($LASTEXITCODE -eq 0) {
        $changed = git -C $root diff --name-only --no-renames -z $BaseCommit $commit --
        if ($LASTEXITCODE -eq 0) {
            $paths = @(($changed -join "`n") -split "`0" | Where-Object { $_ })
            $plan = Get-RentzAndroidQuickPlan -Paths $paths -BaseVerified
        }
    }
}

function Read-QuickJvmSuites([string]$Reports, [string]$Destination) {
    $null = New-Item -ItemType Directory -Path $Destination
    foreach ($file in Get-ChildItem -LiteralPath $Reports -Filter 'TEST-*.xml' -File -ErrorAction SilentlyContinue) {
        Copy-Item -LiteralPath $file.FullName -Destination $Destination
        [xml]$xml = Get-Content -LiteralPath (Join-Path $Destination $file.Name) -Raw
        $suite = $xml.testsuite
        if ($file.Name -cne "TEST-$($suite.name).xml" -or [int]$suite.tests -ne @($suite.testcase).Count) {
            throw "Invalid JUnit suite inventory in $($file.Name)."
        }
        [pscustomobject]@{
            name = [string]$suite.name; tests = [int]$suite.tests; failures = [int]$suite.failures
            errors = [int]$suite.errors; skipped = [int]$suite.skipped
        }
    }
}

function Assert-QuickJvmSuites([string]$TestRoot, [object[]]$Suites) {
    $expected = @(Get-ChildItem -LiteralPath $TestRoot -Filter '*Test.java' -File -Recurse | ForEach-Object {
        [IO.Path]::GetRelativePath($TestRoot, $_.FullName).Replace('\', '/').Replace('/', '.') -creplace '\.java$', ''
    })
    if (!$Suites.Count -or (Compare-Object $expected @($Suites.name) -CaseSensitive) -or
            @($Suites | Where-Object { !$_.tests -or $_.failures -or $_.errors -or $_.skipped }).Count) {
        throw "The JVM test population could not be verified against $TestRoot."
    }
}

$evidence = Join-Path $RunRoot 'evidence'
$null = New-Item -ItemType Directory -Path $evidence
$status = 'SKIPPED'
$exitCode = $null
$errorMessage = $null
$archiveHash = $null
$androidSuites = @()
$engineSuites = @()
$counters = @()
$tasks = @()
$coverage = Join-Path $RunRoot 'coverage'
try {
    if ($plan.runAndroid -or $plan.runEngine) {
        $status = 'FAIL'
        if ($plan.runAndroid -and (!$Sdk -or !(Test-Path -LiteralPath $Sdk -PathType Container))) {
            throw 'Android SDK is unavailable.'
        }
        $stage = Join-Path $RunRoot 'source'
        $archive = Join-Path $RunRoot 'source.zip'
        git -C $root archive --format=zip --output=$archive $commit rentz-lab-app
        if ($LASTEXITCODE) { throw 'Android source archive failed.' }
        $archiveHash = (Get-FileHash -LiteralPath $archive).Hash.ToLowerInvariant()
        Expand-Archive -LiteralPath $archive -DestinationPath $stage
        $lab = Join-Path $stage 'rentz-lab-app'
        $arguments = @('--no-daemon', '--console=plain', '-p', $lab)
        if ($plan.runAndroid) {
            ('sdk.dir=' + [IO.Path]::GetFullPath($Sdk).Replace('\', '/')) |
                Set-Content -LiteralPath (Join-Path $lab 'local.properties') -Encoding ascii
            $arguments += "-Prentz.coverageDir=$coverage"
            $tasks += ':app:rentzAndroidJvmCoverage'
        } else {
            $arguments += '--configure-on-demand'
        }
        if ($plan.runEngine) { $tasks += ':game-core:test' }
        if ($MavenRepository) {
            $arguments += "-Prentz.mavenRepository=$($MavenRepository.Replace('\', '/'))"
        }
        if ($Offline) { $arguments += '--offline' }
        $log = Join-Path $evidence 'gradle.log'
        & (Join-Path $lab 'gradlew.bat') @arguments @tasks *> $log
        $exitCode = $LASTEXITCODE

        if ($plan.runAndroid) {
            $androidSuites = @(Read-QuickJvmSuites "$coverage-build/test-results/testDebugUnitTest" (Join-Path $evidence 'junit'))
        }
        if ($plan.runEngine) {
            $engineSuites = @(Read-QuickJvmSuites "$lab/game-core/build/test-results/test" (Join-Path $evidence 'engine-junit'))
        }
        if ($exitCode -ne 0 -or !(Select-String -LiteralPath $log -Pattern '^BUILD SUCCESSFUL\b' -Quiet)) {
            throw "Gradle verdict could not be verified. Exit code: $exitCode. Read gradle.log."
        }
        if ($plan.runEngine) { Assert-QuickJvmSuites "$lab/game-core/src/test/java" $engineSuites }
        if ($plan.runAndroid) {
            Assert-QuickJvmSuites "$lab/app/src/test/java" $androidSuites
            Copy-Item -LiteralPath $coverage -Destination $evidence -Recurse
            [xml]$report = Get-Content -LiteralPath (Join-Path $evidence 'coverage/jacoco.xml') -Raw
            $counters = @($report.report.counter | ForEach-Object {
                [ordered]@{ type = [string]$_.type; covered = [int]$_.covered; missed = [int]$_.missed }
            })
            if (!($counters | Where-Object { $_.type -ceq 'LINE' -and $_.covered -gt 0 }) -or
                    !(Test-Path -LiteralPath (Join-Path $coverage 'html/index.html') -PathType Leaf)) {
                throw 'JaCoCo did not report executed Android application classes.'
            }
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
    $suites = @($androidSuites + $engineSuites)
    [ordered]@{
        schemaVersion = 1; kind = 'android-jvm-quick'; status = $status; decision = $plan.decision
        sourceCommit = $commit; sourceTree = $tree; baseCommit = $BaseCommit; affectedPaths = $plan.affectedPaths
        gradleTasks = $tasks
        sourceArchiveSha256 = $archiveHash; gradleExitCode = $exitCode; error = $errorMessage
        tests = [int](($suites | Measure-Object -Property tests -Sum).Sum); suites = $suites
        testCounts = [ordered]@{
            android = [int](($androidSuites | Measure-Object -Property tests -Sum).Sum)
            engine = [int](($engineSuites | Measure-Object -Property tests -Sum).Sum)
        }
        coverage = $counters; files = $files
    } | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding utf8NoBOM
}
if ($errorMessage) { throw $errorMessage }
Write-Output (Join-Path $evidence 'result.json')
