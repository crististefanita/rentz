#requires -Version 7.0
[CmdletBinding(DefaultParameterSetName = 'Quick')]
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [Parameter(Mandatory, ParameterSetName = 'Focused')]
    [ValidateSet('rentz-lab-app/game-core', 'atf-tests')][string]$Module,
    [Parameter(Mandatory, ParameterSetName = 'Focused')][string[]]$Selector,
    [string]$Maven = 'mvn',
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

$focused = $PSCmdlet.ParameterSetName -eq 'Focused'
if ($focused -and (!$Selector.Count -or @($Selector | Where-Object {
        $_ -cnotmatch '^[A-Za-z_$][A-Za-z0-9_$]*(?:\.[A-Za-z_$][A-Za-z0-9_$]*)*Test(?:#[A-Za-z_$][A-Za-z0-9_$]*)?$'
    }).Count -or @($Selector | Sort-Object -Unique).Count -ne $Selector.Count)) {
    throw 'Select distinct literal JVM classes or Class#method selectors.'
}
$revision = if ($SourceCommit) { $SourceCommit } else { 'HEAD' }
$commit = git -C $root rev-parse --verify "$revision^{commit}"
if ($LASTEXITCODE -or $commit -cnotmatch '^[a-f0-9]{40}$' -or ($SourceCommit -and $SourceCommit -cne $commit)) {
    throw 'The requested source commit is unavailable.'
}
$tree = git -C $root rev-parse "$commit^{tree}"
if ($LASTEXITCODE -or $tree -cnotmatch '^[a-f0-9]{40}$') { throw 'The source tree could not be pinned.' }

$stage = Join-Path $RunRoot 'source'
$evidence = Join-Path $RunRoot 'evidence'
$archive = Join-Path $RunRoot 'source.zip'
$log = Join-Path $evidence 'maven.log'
$rendered = Join-Path $evidence 'extent'
$raw = Join-Path $evidence 'junit'
$data = Join-Path $RunRoot 'data'
$savedData = $env:RENTZ_DATA_ROOT
$runId = [guid]::NewGuid().ToString()
$testExit = $null
$archiveHash = $null
$status = 'FAIL'
$rows = @()
$failure = $null

$env:RENTZ_DATA_ROOT = $data
try {
    $null = Get-AtfDataRoot -ProjectRoot $stage
} finally {
    $env:RENTZ_DATA_ROOT = $savedData
}
$null = New-Item -ItemType Directory -Path $RunRoot, $stage, $evidence, $raw, $rendered, $data
try {
    git -C $root archive --format=zip --output=$archive $commit
    if ($LASTEXITCODE) { throw 'Git archive failed.' }
    $archiveHash = (Get-FileHash -LiteralPath $archive).Hash.ToLowerInvariant()
    Expand-Archive -LiteralPath $archive -DestinationPath $stage
    $env:RENTZ_DATA_ROOT = $data
    Import-Module (Join-Path $stage 'scripts/TestCollections.psm1') -Force
    if (!$focused) {
        $plan = Get-RentzTestPlan -ProjectRoot $stage -InventorySourceRoot $stage -Collection quick -JavaHome $env:JAVA_HOME
        $Selector = @($plan.selectors)
        $Module = 'atf-tests'
    } else {
        $plan = [pscustomobject]@{nestedReports=@()}
    }

    $selection = $Selector -join ','
    $repository = if ($MavenRepository) { [IO.Path]::GetFullPath($MavenRepository) } else { Join-Path $RunRoot 'maven' }
    $arguments = @('-B', '-ntp', '-pl', $Module, '-am', '-Dstyle.color=never',
        "-Dtest=$selection", '-Dsurefire.failIfNoSpecifiedTests=false',
        "-Dmaven.repo.local=$repository", "-Datf.evidence.runId=$runId", "-Datf.evidence.source=$commit",
        "-Drentz.report.output=$rendered/rentz-rules.html",
        "-Drentz.release.report.directory=$rendered", 'test')
    if ($Offline) { $arguments = @('-o') + $arguments }
    $savedJavaOptions = $env:JAVA_TOOL_OPTIONS
    Push-Location $stage
    try {
        # The JDK reads its default temporary directory at startup, including in Surefire forks.
        $env:JAVA_TOOL_OPTIONS = ('{0} -Djava.io.tmpdir="{1}"' -f $savedJavaOptions, $data).Trim()
        & $Maven --version *> $log
        if ($LASTEXITCODE) { throw 'Maven toolchain could not be identified.' }
        & $Maven @arguments *>> $log
        $testExit = $LASTEXITCODE
    } finally {
        $env:JAVA_TOOL_OPTIONS = $savedJavaOptions
        Pop-Location
    }

    $modules = @('rentz-lab-app/game-core', 'atf-tests')
    if ($focused) {
        $other = $modules | Where-Object { $_ -cne $Module }
        $otherReports = Join-Path $stage "$other/target/surefire-reports"
        if (Get-ChildItem -LiteralPath $otherReports -File -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue) {
            throw 'The focused selection ran in more than its declared module.'
        }
        $modules = @($Module)
    }
    $observed = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    foreach ($owner in $modules) {
        $reports = Join-Path $stage "$owner/target/surefire-reports"
        foreach ($file in Get-ChildItem -LiteralPath $reports -File -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue) {
            $destination = Join-Path $raw ($owner.Replace('/', '-'))
            $null = New-Item -ItemType Directory -Force -Path $destination
            Copy-Item -LiteralPath $file.FullName -Destination $destination
            $original = Join-Path $destination $file.Name
            $row = Read-RentzSurefireResult -Path $original -Module $owner -Plan $plan
            $rows += $row
            if ($file.Name -cne ('TEST-' + $row.name + '.xml')) { throw 'Surefire filename and suite disagree.' }
            [xml]$xml = Get-Content -Raw -LiteralPath $original
            foreach ($stamp in @{ 'atf.evidence.runId'=$runId; 'atf.evidence.source'=$commit; 'test'=$selection }.GetEnumerator()) {
                $values = @($xml.testsuite.properties.property | Where-Object name -CEQ $stamp.Key)
                if ($values.Count -ne 1 -or $values[0].value -cne $stamp.Value) { throw "Surefire run stamp differs: $($stamp.Key)" }
            }
            if ($focused) {
                foreach ($case in $xml.testsuite.testcase) {
                    $matched = @($Selector | Where-Object {
                        $parts = $_ -split '#', 2
                        $parts[0] -cin @($case.classname, ($case.classname -split '\.')[-1]) -and
                            ($parts.Count -eq 1 -or $case.name -cmatch ('^' + [regex]::Escape($parts[1]) + '(?:\([^)]*\))?(?:\[\d+\])?$'))
                    })
                    if (!$matched.Count) { throw "Unexpected focused invocation: $($case.classname)#$($case.name)" }
                    foreach ($match in $matched) { [void]$observed.Add($match) }
                }
            }
        }
    }

    if ($testExit -ne 0) { throw "Maven failed with exit $testExit. Read $log." }
    if ($focused) {
        if ($observed.Count -ne $Selector.Count -or @($rows | Where-Object {$_.failed -or $_.errors -or $_.skipped}).Count) {
            throw 'The selected methods did not all execute and pass.'
        }
    } else {
        Assert-RentzTestPopulation -Plan $plan -Results $rows
    }
    $status = 'PASS'
} catch {
    $failure = $_.Exception.Message
} finally {
    $env:RENTZ_DATA_ROOT = $savedData
    $files = @(Get-ChildItem -LiteralPath $evidence -File -Recurse | Sort-Object FullName | ForEach-Object {
        [ordered]@{
            path = [IO.Path]::GetRelativePath($evidence, $_.FullName).Replace('\', '/')
            bytes = $_.Length
            sha256 = (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()
        }
    })
    [ordered]@{
        schemaVersion=1; kind='jvm-selection'; status=$status; runId=$runId; sourceCommit=$commit; sourceTree=$tree
        sourceArchiveSha256=$archiveHash; launcherSha256=(Get-FileHash -LiteralPath $PSCommandPath).Hash.ToLowerInvariant()
        module=$Module; selectors=@($Selector); mavenExitCode=$testExit; error=$failure
        tests=[int](($rows | Measure-Object -Property tests -Sum).Sum); files=$files
    } | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding utf8NoBOM
}
if ($failure) { throw $failure }
Write-Output (Join-Path $evidence 'result.json')
