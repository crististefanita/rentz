#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$ReleaseManifest
)

$ErrorActionPreference = 'Stop'
Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $PSScriptRoot 'RentzExecutionArchive.psm1') -Force

$file = (Resolve-Path -LiteralPath $ReleaseManifest).ProviderPath
Assert-AtfPhysicalPath -Path $file
$manifest = Get-Content -Raw -LiteralPath $file | ConvertFrom-Json -AsHashtable
$version = $manifest.release.versionName
$source = $manifest.release.sourceCommit
$qualification = $manifest.qualification
$relative = "reports/RentzLab-$version-execution.zip"
if ($version -cnotmatch '^\d+\.\d+\.\d+$' -or $source -cnotmatch '^[a-f0-9]{40}$' -or
        $qualification.status -cne 'PASS' -or $qualification.catalogReports.executionArchive -cne $relative -or
        $qualification.suites.mavenTests -le 0 -or $qualification.suites.androidJvmTests -le 0) {
    throw 'The manifest does not declare a qualified catalog execution ZIP.'
}
$row = @($manifest.integrity.files | Where-Object path -CEQ $relative)
$original = $qualification.evidence.executionArchive
if ($row.Count -ne 1 -or $row[0].bytes -le 0 -or $row[0].sha256 -cnotmatch '^[a-f0-9]{64}$' -or
        $original.bytes -ne $row[0].bytes -or $original.sha256 -cne $row[0].sha256) {
    throw 'The release integrity inventory must match the original execution ZIP.'
}
$path = Join-Path (Split-Path -Parent $file) $relative
Assert-AtfPhysicalPath -Path $path
$hash = (Get-FileHash -LiteralPath $path).Hash.ToLowerInvariant()
if ($hash -cne $row[0].sha256 -or (Get-Item -LiteralPath $path).Length -ne $row[0].bytes) {
    throw 'The execution ZIP does not match the catalog manifest.'
}

$result = Read-RentzExecutionArchive -Path $path -SourceCommit $source -MavenTests $qualification.suites.mavenTests -AndroidJvmTests $qualification.suites.androidJvmTests
$result.version = $version
$result.sha256 = $hash
$result | ConvertTo-Json
