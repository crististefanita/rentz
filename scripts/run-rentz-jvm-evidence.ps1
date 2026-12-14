#requires -Version 7.0
[CmdletBinding(DefaultParameterSetName = 'Quick')]
param(
    [Parameter(Mandatory, ParameterSetName = 'Verify')][string]$VerifyReceipt,
    [Parameter(Mandatory, ParameterSetName = 'Quick')]
    [Parameter(Mandatory, ParameterSetName = 'Focused')][string]$RunRoot,
    [ValidatePattern('^[a-f0-9]{40}$')][string]$SourceCommit,
    [Parameter(ParameterSetName = 'Quick')]
    [ValidatePattern('^(?:[a-f0-9]{40})?$')][string]$BaseCommit = '',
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
Import-Module (Join-Path $PSScriptRoot 'AtfMavenCache.psm1')
function Assert-FocusedSelectors([string[]]$Selectors) {
    if (!$Selectors.Count -or @($Selectors | Where-Object {
            $_ -cnotmatch '^[A-Za-z_$][A-Za-z0-9_$]*(?:\.[A-Za-z_$][A-Za-z0-9_$]*)*Test(?:#[A-Za-z_$][A-Za-z0-9_$]*)?$'
        }).Count -or @($Selectors | Sort-Object -Unique).Count -ne $Selectors.Count) {
        throw 'Select distinct literal JVM classes or Class#method selectors.'
    }
}

function Get-JvmEvidenceInventory([string]$Directory) {
    Get-ChildItem -LiteralPath $Directory -File -Recurse | Sort-Object FullName -CaseSensitive | ForEach-Object {
        $path = [IO.Path]::GetRelativePath($Directory, $_.FullName).Replace('\', '/')
        if ($path -cne 'result.json') {
            Assert-AtfPhysicalPath -Path $_.FullName
            [pscustomobject]@{
                path = $path; bytes = $_.Length
                sha256 = (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()
            }
        }
    }
}

function Get-FocusedJvmInvocations($Result, [string]$Report, [string[]]$Selectors, $Observed) {
    foreach ($case in $Result.invocations) {
        $matched = @($Selectors | Where-Object {
            $parts = $_ -split '#', 2
            $parts[0] -cin @($case.className, ($case.className -split '\.')[-1]) -and
                ($parts.Count -eq 1 -or $case.name -cmatch ('^' + [regex]::Escape($parts[1]) + '(?:\([^)]*\))?(?:\[\d+\])?$'))
        })
        if (!$matched.Count) { throw "Unexpected focused invocation: $($case.className)#$($case.name)" }
        foreach ($match in $matched) { [void]$Observed.Add($match) }
        [pscustomobject]@{ report = $Report; className = $case.className; name = $case.name; outcome = $case.outcome }
    }
}

if ($PSCmdlet.ParameterSetName -eq 'Verify') {
    $file = [IO.Path]::GetFullPath($VerifyReceipt)
    Assert-AtfPhysicalPath -Path $file
    if ([IO.Path]::GetFileName($file) -cne 'result.json') { throw 'Select the original evidence/result.json.' }
    $directory = Split-Path -Parent $file
    $receipt = Get-Content -Raw -LiteralPath $file | ConvertFrom-Json
    $parsedRun = [guid]::Empty
    if ($receipt.kind -cne 'jvm-selection' -or $receipt.schemaVersion -ne 1 -or $receipt.scope -cne 'focused' -or
            $receipt.status -cne 'PASS' -or $receipt.mavenExitCode -ne 0 -or
            $receipt.module -cnotin @('rentz-lab-app/game-core', 'atf-tests') -or
            ![guid]::TryParseExact($receipt.runId, 'D', [ref]$parsedRun) -or $receipt.sourceCommit -cnotmatch '^[a-f0-9]{40}$') {
        throw 'A passing focused JVM receipt with launch identity is required.'
    }
    Assert-FocusedSelectors $receipt.selectors
    $files = @(Get-JvmEvidenceInventory $directory)
    if (!$receipt.files.Count -or $files.path -cnotcontains 'maven.log' -or
            (Compare-Object $files $receipt.files -Property path, bytes, sha256 -CaseSensitive)) {
        throw 'The original evidence file inventory differs from the receipt.'
    }

    Import-Module (Join-Path $PSScriptRoot 'TestCollections.psm1') -Force
    $plan = [pscustomobject]@{ nestedReports = @() }
    $stamps = @{ 'atf.evidence.runId' = $receipt.runId; 'atf.evidence.source' = $receipt.sourceCommit; test = ($receipt.selectors -join ',') }
    $observed = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    $prefix = 'junit/' + $receipt.module.Replace('/', '-') + '/'
    $invocations = @(foreach ($report in $files.path | Where-Object { $_.StartsWith('junit/', [StringComparison]::Ordinal) }) {
        $original = Join-Path $directory $report
        $row = Read-RentzSurefireResult -Path $original -Module $receipt.module -Plan $plan -ExpectedProperties $stamps -IncludeInvocations
        if ($report -cne ($prefix + "TEST-$($row.name).xml") -or $row.failed -or $row.errors -or $row.skipped) {
            throw "Focused Surefire report is outside its module or did not pass: $report."
        }
        Get-FocusedJvmInvocations $row $report $receipt.selectors $observed
    })
    if (!$invocations.Count -or !$receipt.invocations.Count -or $receipt.tests -ne $invocations.Count -or
            $observed.Count -ne $receipt.selectors.Count -or
            (Compare-Object $invocations $receipt.invocations -Property report, className, name, outcome -CaseSensitive)) {
        throw 'The exact focused invocation population differs from the receipt.'
    }
    Write-Output $file
    return
}

$RunRoot = [IO.Path]::GetFullPath($RunRoot)
$relative = [IO.Path]::GetRelativePath($root, $RunRoot)
if (($relative -notmatch '^\.\.(?:[/\\]|$)' -and -not [IO.Path]::IsPathRooted($relative)) -or
        (Test-Path -LiteralPath $RunRoot)) { throw 'Use a fresh external run directory.' }
Assert-AtfPhysicalPath -Path $RunRoot
$repository = if ($MavenRepository) { [IO.Path]::GetFullPath($MavenRepository) } else { Join-Path $RunRoot 'maven' }
Assert-AtfWritablePath -Path $repository -ProjectRoot $root

$focused = $PSCmdlet.ParameterSetName -eq 'Focused'
if ($focused) { Assert-FocusedSelectors $Selector }
$revision = if ($SourceCommit) { $SourceCommit } else { 'HEAD' }
$commit = git -C $root rev-parse --verify "$revision^{commit}"
if ($LASTEXITCODE -or $commit -cnotmatch '^[a-f0-9]{40}$' -or ($SourceCommit -and $SourceCommit -cne $commit)) {
    throw 'The requested source commit is unavailable.'
}
$tree = git -C $root rev-parse "$commit^{tree}"
if ($LASTEXITCODE -or $tree -cnotmatch '^[a-f0-9]{40}$') { throw 'The source tree could not be pinned.' }

$stage = Join-Path $RunRoot 'source/atf_j5'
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
$invocations = [Collections.Generic.List[object]]::new()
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
        $guard = Join-Path $stage 'scripts/RentzQuickReleaseChecks.psm1'
        # An archived launcher with the Quick release parameter must have its registered guard.
        $tokens = $null; $parseErrors = $null
        $pinnedLauncher = Join-Path $stage 'scripts/run-rentz-jvm-evidence.ps1'
        $ast = [Management.Automation.Language.Parser]::ParseFile($pinnedLauncher,[ref]$tokens,[ref]$parseErrors)
        if ($parseErrors.Count) { throw 'The archived JVM evidence launcher could not be parsed.' }
        if ('BaseCommit' -cin $ast.ParamBlock.Parameters.Name.VariablePath.UserPath) {
            Import-Module $guard -Force
            $releasePlan = Get-RentzQuickReleasePlan -Repository $root -SourceCommit $commit -BaseCommit $BaseCommit
            $releaseInputs = @{
                ProjectRoot=$stage; DataRoot=$data; Evidence=$evidence
                SourceCommit=$commit; BaseCommit=$BaseCommit; Plan=$releasePlan
            }
            Invoke-RentzQuickReleaseChecks @releaseInputs
        }
        $plan = Get-RentzTestPlan -ProjectRoot $stage -InventorySourceRoot $stage -Collection quick -JavaHome $env:JAVA_HOME
        $Selector = @($plan.selectors)
        $Module = 'atf-tests'
    } else {
        $plan = [pscustomobject]@{nestedReports=@()}
    }

    $selection = $Selector -join ','
    $arguments = @('-B', '-ntp', '-pl', $Module, '-am', '-Dstyle.color=never',
        "-Dtest=$selection", '-Dsurefire.failIfNoSpecifiedTests=false',
        "-Dmaven.repo.local=$repository", "-Datf.evidence.runId=$runId", "-Datf.evidence.source=$commit",
        "-Drentz.report.output=$rendered/rentz-rules.html",
        "-Drentz.release.report.directory=$rendered", 'test')
    if ($Offline) { $arguments = @('-o') + $arguments }
    Assert-AtfPhysicalPath -Path $repository
    $null = New-Item -ItemType Directory -Force -Path $repository
    $savedJavaOptions = $env:JAVA_TOOL_OPTIONS
    $cacheLease = Enter-AtfJ5CacheLease -Repository $repository
    Push-Location $stage
    try {
        $bootstrap = Get-AtfJ5MavenBootstrap -ProjectRoot $stage -Lease $cacheLease
        $arguments = @($bootstrap.arguments) + $arguments
        # The JDK reads its default temporary directory at startup, including in Surefire forks.
        $env:JAVA_TOOL_OPTIONS = ('{0} -Djava.io.tmpdir="{1}"' -f $savedJavaOptions, $data).Trim()
        & $Maven --version *> $log
        if ($LASTEXITCODE) { throw 'Maven toolchain could not be identified.' }
        & $Maven @arguments *>> $log
        $testExit = $LASTEXITCODE
        $cacheStatus = Complete-AtfJ5MavenBootstrap -Plan $bootstrap -Lease $cacheLease -ExitCode $testExit -Receipt (Join-Path $evidence 'maven-bootstrap.json')
        if ($cacheStatus -ceq 'CACHE_MISMATCH') { throw 'Maven did not retain the pinned JAR/POM pairs.' }
    } finally {
        $env:JAVA_TOOL_OPTIONS = $savedJavaOptions
        Pop-Location
        $cacheLease.Dispose()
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
    $stamps = @{ 'atf.evidence.runId' = $runId; 'atf.evidence.source' = $commit; test = $selection }
    foreach ($owner in $modules) {
        $reports = Join-Path $stage "$owner/target/surefire-reports"
        foreach ($file in Get-ChildItem -LiteralPath $reports -File -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue) {
            $destination = Join-Path $raw ($owner.Replace('/', '-'))
            $null = New-Item -ItemType Directory -Force -Path $destination
            Copy-Item -LiteralPath $file.FullName -Destination $destination
            $original = Join-Path $destination $file.Name
            $row = Read-RentzSurefireResult -Path $original -Module $owner -Plan $plan -ExpectedProperties $stamps -IncludeInvocations:$focused
            $rows += $row
            if ($file.Name -cne ('TEST-' + $row.name + '.xml')) { throw 'Surefire filename and suite disagree.' }
            if ($focused) {
                $report = [IO.Path]::GetRelativePath($evidence, $original).Replace('\', '/')
                foreach ($case in Get-FocusedJvmInvocations $row $report $Selector $observed) { $invocations.Add($case) }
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
    $scope = if ($focused) { 'focused' } else { 'quick' }
    $receipt = [ordered]@{
        schemaVersion=1; kind='jvm-selection'; scope=$scope; status=$status; runId=$runId; sourceCommit=$commit; sourceTree=$tree
        sourceArchiveSha256=$archiveHash; launcherSha256=(Get-FileHash -LiteralPath $PSCommandPath).Hash.ToLowerInvariant()
        module=$Module; selectors=@($Selector); mavenExitCode=$testExit; error=$failure
        tests=[int](($rows | Measure-Object -Property tests -Sum).Sum); files=@(Get-JvmEvidenceInventory $evidence)
    }
    if ($focused) { $receipt.invocations = $invocations.ToArray() }
    $receipt | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding utf8NoBOM
}
if ($failure) { throw $failure }
Write-Output (Join-Path $evidence 'result.json')
