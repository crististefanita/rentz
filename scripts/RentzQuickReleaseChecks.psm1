#requires -Version 7.0

function Get-RentzQuickReleasePlan {
    param([string]$Repository, [string]$SourceCommit, [string]$BaseCommit)

    if ($BaseCommit -and $BaseCommit -cne $SourceCommit) {
        git -C $Repository merge-base --is-ancestor $BaseCommit $SourceCommit 2>$null
        if (!$LASTEXITCODE) {
            $delta = git -C $Repository diff --no-renames --name-only -z $BaseCommit $SourceCommit --
            if ($LASTEXITCODE) { throw 'The Quick release source diff is unavailable.' }
            $paths = @(($delta -join [char]10) -split [char]0 | Where-Object {
                $_ -imatch '\.ps(?:1|m1)$' -or
                $_ -cin @('config/infrastructure-workspaces.json', '.github/workflows/rentz-jvm-qualification.yml',
                    '.github/workflows/rentz-apk-qualification.yml', 'artifacts/index.json') -or
                $_ -cmatch '^artifacts/[^/]+/release-validation\.json$'
            } | Sort-Object -CaseSensitive -Unique)
            return [ordered]@{
                decision = $(if ($paths.Count) { 'release-inputs-changed' } else { 'no-release-inputs-changed' })
                affectedPaths = $paths
                run = [bool]$paths.Count
            }
        }
    }
    return [ordered]@{decision='base-unavailable'; affectedPaths=@(); run=$true}
}

function Invoke-RentzQuickReleaseChecks {
    param([string]$ProjectRoot, [string]$DataRoot, [string]$Evidence, [string]$SourceCommit,
        [string]$BaseCommit, $Plan)

    Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1')
    Import-Module (Join-Path $PSScriptRoot '../release-tools/scripts/RentzExecutionArchive.psm1')
    $registry = Join-Path $ProjectRoot 'config/infrastructure-workspaces.json'
    $receipt = [ordered]@{
        schemaVersion=1; kind='quick-release-inputs'; sourceCommit=$SourceCommit; baseCommit=$BaseCommit
        decision=$Plan.decision; affectedPaths=$Plan.affectedPaths; status='SKIPPED'
        registrySha256=$null; findings=@(); checkedEditions=@(); diagnostic=$null
    }
    $log = Join-Path $Evidence 'release-checks.log'
    try {
        "Release checks: $($receipt.decision) ($SourceCommit)" | Set-Content -LiteralPath $log -Encoding utf8NoBOM
        if (!$Plan.run) { return }
        $receipt.status = 'FAIL'
        $receipt.registrySha256 = (Get-FileHash -LiteralPath $registry).Hash.ToLowerInvariant()
        $policy = Get-AtfWorkspacePolicy -ProjectRoot $ProjectRoot
        # The archive has an isolated data root. Full qualification checks the runner's storage.
        $receipt.findings = @(Get-AtfWorkspaceFindings -ProjectRoot $ProjectRoot -DataRoot $DataRoot -SystemTempRoot $DataRoot -Policy $policy)
        if ($receipt.findings.Count) {
            foreach ($finding in $receipt.findings) {
                "$($finding.code): $($finding.path) - $($finding.reason)" | Add-Content -LiteralPath $log
            }
            throw $receipt.findings[0].code
        }

        $catalog = Get-Content -Raw -LiteralPath (Join-Path $ProjectRoot 'artifacts/index.json') | ConvertFrom-Json
        if (!$catalog.versions -or $catalog.currentVersion -cnotin $catalog.versions) { throw 'The retained release catalog is incomplete.' }
        foreach ($version in $catalog.versions) {
            if ($version -cnotmatch '^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)$') { throw 'Invalid version in the retained release catalog.' }
            $relative = "artifacts/$version/release-validation.json"
            $manifestPath = Join-Path $ProjectRoot $relative
            Assert-AtfPhysicalPath -Path $manifestPath
            $manifest = Get-Content -Raw -LiteralPath $manifestPath | ConvertFrom-Json
            $archive = Join-Path $ProjectRoot "artifacts/$version/reports/RentzLab-$version-execution.zip"
            $null = Get-RentzCatalogReportPaths -Manifest $manifest -Version $version -Edition $relative -RequireArchive:(Test-Path -LiteralPath $archive)
            $receipt.checkedEditions += $relative
        }
        $receipt.status = 'PASS'
        "Verified the launcher registry and $($receipt.checkedEditions.Count) retained report declarations." | Add-Content -LiteralPath $log
    } catch {
        $receipt.status = 'FAIL'
        $receipt.diagnostic = $_.Exception.Message
        $receipt.diagnostic | Add-Content -LiteralPath $log
        throw
    } finally {
        $receipt | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $Evidence 'release-checks.json') -Encoding utf8NoBOM
    }
}

Export-ModuleMember -Function Get-RentzQuickReleasePlan,Invoke-RentzQuickReleaseChecks
