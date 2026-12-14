#requires -Version 7.0
[CmdletBinding(DefaultParameterSetName = 'Collect')]
param(
    [Parameter(Mandatory)][string]$Dossier,
    [Parameter(Mandatory)][ValidatePattern('^[0-9a-fA-F]{64}$')][string]$ManifestSha256,
    [Parameter(Mandatory, ParameterSetName = 'Collect')][string]$ReleaseManifest,
    [Parameter(Mandatory, ParameterSetName = 'Collect')][string]$EvidenceRoot,
    [Parameter(Mandatory, ParameterSetName = 'Collect')][string]$Apk,
    [Parameter(ParameterSetName = 'Collect')][hashtable]$Recovered = @{},
    [Parameter(Mandatory, ParameterSetName = 'Verify')][switch]$Verify
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).Path
Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1') -Force

function Assert-Original([string]$File, [long]$Bytes, [string]$Sha256) {
    Assert-AtfPhysicalPath -Path $File
    $info = Get-Item -LiteralPath $File
    if ($info.PSIsContainer -or $info.Length -ne $Bytes -or
            (Get-FileHash -LiteralPath $File).Hash -ine $Sha256) {
        throw "Release evidence differs from its manifest: $File"
    }
}

function Copy-Original([string]$File, [string]$Destination) {
    $null = New-Item -ItemType Directory -Force -Path (Split-Path -Parent $Destination)
    Assert-AtfPhysicalPath -Path $Destination
    [IO.File]::Copy($File, $Destination)
}

$Dossier = [IO.Path]::GetFullPath($Dossier)
$relative = [IO.Path]::GetRelativePath($root, $Dossier)
if ($relative -notmatch '^\.\.(?:[/\\]|$)' -and -not [IO.Path]::IsPathRooted($relative)) {
    throw 'Keep release evidence outside the checkout.'
}
Assert-AtfPhysicalPath -Path $Dossier
$manifestFile = if ($Verify) { Join-Path $Dossier 'release-validation.json' } else { [IO.Path]::GetFullPath($ReleaseManifest) }
Assert-AtfPhysicalPath -Path $manifestFile
if ((Get-FileHash -LiteralPath $manifestFile).Hash -ine $ManifestSha256) {
    throw 'Release manifest does not match the trusted digest.'
}
$manifest = Get-Content -Raw -LiteralPath $manifestFile | ConvertFrom-Json -AsHashtable
$identity = $manifest.release
$version = $identity.versionName
if ($manifest.publication.state -cne 'PUBLISHED' -or $manifest.qualification.status -cne 'PASS' -or
        $version -cnotmatch '^\d+\.\d+\.\d+$' -or $identity.apkName -cne "RentzLab-$version.apk" -or
        $identity.sourceCommit -cnotmatch '^[a-f0-9]{40}$' -or $identity.sha256 -cnotmatch '^[a-f0-9]{64}$' -or $identity.apkBytes -le 0 -or
        !$manifest.qualification.evidence.Count) {
    throw 'Expected a published edition with qualified originals.'
}

$inventory = $manifest.qualification.evidence
$paths = [Collections.Generic.HashSet[string]]::new([StringComparer]::OrdinalIgnoreCase)
foreach ($entry in $inventory.Values) {
    if ($entry.path -cnotmatch '^[A-Za-z0-9_.-]+(?:/[A-Za-z0-9_.-]+)+$' -or
            @($entry.path.Split('/') | Where-Object {$_ -in @('.', '..')}).Count -or
            !$paths.Add($entry.path) -or $entry.sha256 -cnotmatch '^[a-f0-9]{64}$' -or $entry.bytes -le 0) {
        throw 'Invalid original evidence inventory in the release manifest.'
    }
}

$payload = Join-Path $Dossier ('apk/' + $identity.apkName)
if (!$Verify) {
    if (Test-Path -LiteralPath $Dossier) { throw 'Create the dossier in a fresh directory.' }
    foreach ($key in $Recovered.Keys) {
        if (!$inventory.Contains($key)) { throw "Unknown recovered evidence key: $key" }
    }
    $Apk = [IO.Path]::GetFullPath($Apk)
    $assetChecksum = "$Apk.sha256"
    Assert-Original $Apk $identity.apkBytes $identity.sha256
    Assert-AtfPhysicalPath -Path $assetChecksum
    if ((Get-Content -Raw -LiteralPath $assetChecksum).Trim() -cne "$($identity.sha256)  $($identity.apkName)") {
        throw 'The downloaded checksum does not match the edition.'
    }
    $null = New-Item -ItemType Directory -Path $Dossier
    $manifestCopy = Join-Path $Dossier 'release-validation.json'
    Copy-Original $manifestFile $manifestCopy
    if ((Get-FileHash -LiteralPath $manifestCopy).Hash -ine $ManifestSha256) { throw 'The manifest changed while copying.' }
    Copy-Original $Apk $payload
    Copy-Original $assetChecksum "$payload.sha256"
    foreach ($key in $inventory.Keys) {
        $entry = $inventory[$key]
        $source = if ($Recovered.ContainsKey($key)) { [IO.Path]::GetFullPath($Recovered[$key]) } else { Join-Path $EvidenceRoot $entry.path }
        if (!(Test-Path -LiteralPath $source) -and !$Recovered.ContainsKey($key)) { continue }
        Assert-Original $source $entry.bytes $entry.sha256
        Copy-Original $source (Join-Path $Dossier ('originals/' + $entry.path))
    }
}

Assert-Original $payload $identity.apkBytes $identity.sha256
Assert-AtfPhysicalPath -Path "$payload.sha256"
if ((Get-Content -Raw -LiteralPath "$payload.sha256").Trim() -cne "$($identity.sha256)  $($identity.apkName)") {
    throw 'The dossier checksum does not match the edition.'
}
$verified = @()
$missing = @()
foreach ($key in $inventory.Keys) {
    $entry = $inventory[$key]
    $file = Join-Path $Dossier ('originals/' + $entry.path)
    if (!(Test-Path -LiteralPath $file)) { $missing += $key; continue }
    Assert-Original $file $entry.bytes $entry.sha256
    $verified += $key
}
$result = [ordered]@{
    schemaVersion=1; kind='published-release-evidence'; version=$version; sourceCommit=$identity.sourceCommit
    manifestSha256=$ManifestSha256.ToLowerInvariant(); apkSha256=$identity.sha256
    status=$(if ($missing.Count) { 'INCOMPLETE' } else { 'PASS' })
    verified=$verified; missing=$missing
}
$json = $result | ConvertTo-Json -Depth 4
if (!$Verify) { $json | Set-Content -LiteralPath (Join-Path $Dossier 'result.json') -Encoding utf8NoBOM }
Write-Output $json
if ($missing.Count) { exit 2 }
exit 0
