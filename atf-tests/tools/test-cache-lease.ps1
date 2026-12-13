param([string]$Output='')
$ErrorActionPreference='Stop'
Import-Module (Join-Path $PSScriptRoot '../../scripts/AtfMavenCache.psm1') -Force
Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1') -Force
$fixture=New-AtfWorkspace -Kind fixture -ProjectRoot ([IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..')))
$first=Enter-AtfJ5CacheLease -Repository $fixture
$blocked=$false
try {try{$unexpected=Enter-AtfJ5CacheLease -Repository $fixture;$unexpected.Dispose()}catch{$blocked=$true}}finally{$first.Dispose()}
if(-not$blocked){throw 'Concurrent cache mutation was not refused.'}
$second=Enter-AtfJ5CacheLease -Repository $fixture
$second.Dispose()

$lease=Enter-AtfJ5CacheLease -Repository $fixture
try {
    $project=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
    $cold=Get-AtfJ5MavenBootstrap -ProjectRoot $project -Lease $lease
    if(!$cold.libraries.Count -or $cold.arguments.Count){throw 'An empty cache claimed reusable Maven pairs.'}
    foreach($library in $cold.libraries){
        $metadata=[Collections.Generic.List[string]]::new()
        foreach($file in $library.files){
            $target=Join-Path $fixture $file.path
            $parent=Split-Path -Parent $target
            $null=New-Item -ItemType Directory -Force -Path $parent
            $name=Split-Path -Leaf $target
            Copy-Item -LiteralPath (Join-Path $project "lib/$name") -Destination $target
            $metadata.Add("$name>=")
        }
        $metadata | Set-Content -LiteralPath (Join-Path $parent '_remote.repositories')
    }
    $warm=Get-AtfJ5MavenBootstrap -ProjectRoot $project -Lease $lease
    if($warm.arguments.Count -ne $cold.libraries.Count){throw 'Matching Maven pairs could not be reused.'}
    $library=$warm.libraries[0]
    foreach($file in $library.files){
        $path=Join-Path $fixture $file.path
        'altered' | Set-Content -LiteralPath $path
        $changed=Get-AtfJ5MavenBootstrap -ProjectRoot $project -Lease $lease
        if(@($changed.libraries | Where-Object decision -CEQ 'install').profile -cne $library.profile -or
            $changed.arguments.Count -ne ($warm.arguments.Count-1)){
            throw 'An altered JAR or POM did not isolate the affected Maven pair.'
        }
        Copy-Item -LiteralPath (Join-Path $project ('lib/'+(Split-Path -Leaf $path))) -Destination $path -Force
    }
    $metadataPath=Join-Path (Split-Path -Parent (Join-Path $fixture $library.files[0].path)) '_remote.repositories'
    (Get-Content -LiteralPath $metadataPath) -replace '>=$','>remote=' | Set-Content -LiteralPath $metadataPath
    $unknown=Get-AtfJ5MavenBootstrap -ProjectRoot $project -Lease $lease
    if($unknown.arguments.Count -ne ($warm.arguments.Count-1)){throw 'An unverified Maven cache origin was reused.'}
}finally{$lease.Dispose()}
$result=[ordered]@{status='PASS';concurrentAccessRefused=$blocked;availableAfterRelease=$true;verifiedPairs=$warm.libraries.Count;alteredJarAndPomRefused=$true;unverifiedOriginRefused=$true;fixture=$fixture}
if($Output){$result|ConvertTo-Json|Set-Content -LiteralPath $Output -Encoding utf8NoBOM}
$result|ConvertTo-Json
