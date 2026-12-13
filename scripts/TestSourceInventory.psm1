$script:InventoryBootstrap=$null
function Invoke-RentzInventoryProcess {
    param([string]$Executable,[string[]]$CommandArgs,[string]$Runtime)
    $start=[Diagnostics.ProcessStartInfo]::new()
    $start.FileName=$Executable;$start.UseShellExecute=$false;$start.CreateNoWindow=$true
    $start.RedirectStandardOutput=$true;$start.RedirectStandardError=$true
    $start.StandardOutputEncoding=[Text.Encoding]::UTF8;$start.StandardErrorEncoding=[Text.Encoding]::UTF8
    foreach($argument in $CommandArgs){$start.ArgumentList.Add($argument)}
    $process=[Diagnostics.Process]::new();$process.StartInfo=$start
    try{
        if(-not$process.Start()){throw 'TEST-INVENTORY: process did not start'}
        $stdout=$process.StandardOutput.ReadToEndAsync();$stderr=$process.StandardError.ReadToEndAsync()
        if(-not$process.WaitForExit(120000)){$process.Kill($true);[void]$process.WaitForExit(5000);throw "TEST-INVENTORY: bounded parser deadline exceeded ($([IO.Path]::GetFileName($Executable)))"}
        if(-not$stdout.Wait(5000)-or-not$stderr.Wait(5000)){throw 'TEST-INVENTORY: parser streams did not finish'}
        $output=$stdout.GetAwaiter().GetResult();$diagnostic=$stderr.GetAwaiter().GetResult()
        if($process.ExitCode-ne0){throw "TEST-INVENTORY: parser failed. $diagnostic $output"}
        return $output
    }finally{$process.Dispose()}
}
function Get-RentzInventoryClassIdentity {
    param([string]$Classes)
    return (@(Get-ChildItem -LiteralPath $Classes -Recurse -File|Sort-Object FullName|ForEach-Object{
        [IO.Path]::GetRelativePath($Classes,$_.FullName)+'='+((Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash)
    })-join'|')
}
function Get-RentzGovernanceDependencies {
    param([Parameter(Mandatory)][string]$Owner)
    $root=[IO.Path]::GetFullPath($Owner)
    $manifest=Get-Content -Raw -LiteralPath (Join-Path $root 'config/library-provenance.json')|ConvertFrom-Json -Depth 100
    $kit=$manifest.governanceLibrary
    if($null-eq$kit-or$kit.coordinate-cnotmatch'^atf[.]api:atf-governance-kit:[A-Za-z0-9_.-]+$'){throw 'TEST-INVENTORY: explicit Governance publication required'}
    $core=@($kit.dependencies|Where-Object{$_.coordinate-cmatch'^atf[.]api:atf-core:[A-Za-z0-9_.-]+$'})
    if($core.Count-ne1){throw 'TEST-INVENTORY: exactly one selected Core dependency required'}
    $rows=@()
    foreach($descriptor in @($kit,$core[0])){
        $parts=$descriptor.coordinate.Split(':')
        $files=@{}
        foreach($extension in @('jar','pom')){
            $relative='lib/'+$parts[1]+'-'+$parts[2]+'.'+$extension
            $hash=$descriptor.($extension+'Sha256')
            if($descriptor.$extension-cne$relative-or$relative.Contains('..')-or$hash-cnotmatch'^[0-9a-f]{64}$'){throw 'TEST-INVENTORY: canonical pinned dependency pair required'}
            $file=Join-Path $root $relative
            if(-not(Test-Path -LiteralPath $file -PathType Leaf)-or(Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()-cne$hash){throw 'TEST-INVENTORY: selected dependency bytes differ from provenance'}
            $files[$extension]=$file
        }
        $rows+=[pscustomobject]@{coordinate=$descriptor.coordinate;jar=$files.jar;pom=$files.pom;jarRelative=$descriptor.jar;pomRelative=$descriptor.pom;jarSha256=$descriptor.jarSha256;pomSha256=$descriptor.pomSha256}
    }
    return ,$rows
}
function Get-RentzSourceInventory {
    param([Parameter(Mandatory)][string]$ProjectRoot,[Parameter(Mandatory)]$Layout,
          [string]$InventorySourceRoot=(Split-Path -Parent $PSScriptRoot),
          [string]$JavaHome='C:\tools\Java21\jdk-21.0.12.1+1')
    $owner=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
    Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1')
    $sourceDirectory=Join-Path $InventorySourceRoot 'atf-tests/src/main/java/atf/rentz/discovery'
    $sourceNames=@('JavaTestDeclarations.java','TestLayers.java','TestSourceInventory.java','AnnotationGraph.java','TestHierarchy.java','InheritedMethods.java','JavaMethodInheritance.java')
    $sourceRows=@(foreach($name in $sourceNames){
        $file=Join-Path $sourceDirectory $name
        if(-not(Test-Path -LiteralPath $file -PathType Leaf)){throw "TEST-INVENTORY: implementation source absent: $name"}
        [pscustomobject]@{name=$name;path=$file;sha256=(Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash}
    })
    $dependencies=Get-RentzGovernanceDependencies -Owner $InventorySourceRoot
    $dependencyClasspath=($dependencies|ForEach-Object{$_.jar})-join[IO.Path]::PathSeparator
    $key=$JavaHome+'|'+(($sourceRows|ForEach-Object{$_.name+'='+$_.sha256})-join'|')+'|'+(($dependencies|ForEach-Object{$_.coordinate+'='+$_.jarSha256+'='+$_.pomSha256})-join'|')
    if($null-eq$script:InventoryBootstrap-or$script:InventoryBootstrap.key-ne$key){
        $work=New-AtfWorkspace -Kind governance -ProjectRoot $owner
        New-Item -ItemType Directory "$work/source","$work/classes","$work/runtime"|Out-Null
        foreach($row in $sourceRows){
            Copy-Item -LiteralPath $row.path -Destination (Join-Path "$work/source" $row.name)
            if((Get-FileHash -LiteralPath (Join-Path "$work/source" $row.name)).Hash-ne$row.sha256){throw 'TEST-INVENTORY: implementation changed while copying'}
        }
        $compile=@('-J-Xmx256m',('-J-Djava.io.tmpdir='+$work+'/runtime'),'-proc:none','--release','21','-encoding','UTF-8','-cp',$dependencyClasspath,'-d',"$work/classes")+@($sourceRows|ForEach-Object{Join-Path "$work/source" $_.name})
        Invoke-RentzInventoryProcess -Executable (Join-Path $JavaHome 'bin/javac.exe') -CommandArgs $compile -Runtime "$work/runtime"|Set-Content "$work/compile.log" -Encoding utf8NoBOM
        $script:InventoryBootstrap=[pscustomobject]@{key=$key;work=$work;classes="$work/classes";identity=(Get-RentzInventoryClassIdentity "$work/classes");sources=$sourceRows}
    }
    $bootstrap=$script:InventoryBootstrap
    if((Get-RentzInventoryClassIdentity $bootstrap.classes)-cne$bootstrap.identity){throw 'TEST-INVENTORY: bootstrap class bytes changed'}
    $sourceBuilds=@($Layout.roots|Where-Object{$_.role-in@('main','test')}|Group-Object -Property {
        if($_.psobject.Properties['build']) {
            if($_.build-isnot[string]-or$_.build-cnotmatch'^[a-z][a-z0-9-]*$'){throw 'TEST-INVENTORY: invalid source build'}
            $_.build
        } else { 'native' }
    })
    $external=@()
    if($Layout.psobject.Properties['externalNonTestBases']){
        if($Layout.externalNonTestBases-isnot[array]-or@($Layout.externalNonTestBases|Where-Object{$_-isnot[string]-or$_-notmatch'^[A-Za-z_$][A-Za-z0-9_.$]*$'}).Count){throw 'TEST-INVENTORY: invalid external interface registry'}
        $external=@($Layout.externalNonTestBases|ForEach-Object{'external='+[string]$_})
    }
    if(-not$sourceBuilds.Count){throw 'TEST-INVENTORY: no declared source roots'}
    $bridgeRows=@(foreach($build in $sourceBuilds) {
        $roots=@($build.Group|ForEach-Object{[string]$_.role+'='+[string]$_.path})+$external
        $bindings=@('-Drentz.governance.libraryOwner='+[IO.Path]::GetFullPath($InventorySourceRoot))
        for($index=0;$index-lt$dependencies.Count;$index++){
            $dependency=$dependencies[$index]
            foreach($field in @('coordinate','jarRelative','pomRelative','jarSha256','pomSha256')){
                $bindings+=('-Drentz.governance.dependency.'+$index+'.'+$field+'='+$dependency.$field)
            }
        }
        $command=@('-Xmx256m','-XX:ActiveProcessorCount=2','-XX:TieredStopAtLevel=1',('-Djava.io.tmpdir='+$bootstrap.work+'/runtime'))+$bindings+@('-cp',($bootstrap.classes+[IO.Path]::PathSeparator+$dependencyClasspath),'atf.rentz.discovery.TestSourceInventory',[IO.Path]::GetFullPath($ProjectRoot))+$roots
        $output=Invoke-RentzInventoryProcess -Executable (Join-Path $JavaHome 'bin/java.exe') -CommandArgs $command -Runtime ($bootstrap.work+'/runtime')
        $buildLines=@(($output.TrimEnd([char[]]@([char]10,[char]13)))-split [Environment]::NewLine)
        if(-not$buildLines.Count-or$buildLines[0]-cne'ATF-TEST-INVENTORY-2'){throw 'TEST-INVENTORY: bridge protocol absent'}
        $buildLines|Select-Object -Skip 1
    })
    if((Get-RentzInventoryClassIdentity $bootstrap.classes)-cne$bootstrap.identity){throw 'TEST-INVENTORY: bootstrap changed during inspection'}
    $entries=@(foreach($line in $bridgeRows){
        $cells=$line.Split([char]9)
        if($cells.Count-ne9-or@($cells[2..4]|Where-Object{$_-cnotin@('true','false')}).Count){throw 'TEST-INVENTORY: malformed bridge row'}
        $file=[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($cells[0]))
        [pscustomobject]@{file=$file;name=$cells[1];executable=($cells[2]-ceq'true');concrete=($cells[3]-ceq'true');nested=($cells[4]-ceq'true');kind=$cells[5];layers=@(if($cells[6]){$cells[6].Split(',')});suites=@(if($cells[7]){$cells[7].Split(',')});caseClasses=@(if($cells[8]){$cells[8].Split(',')})}
    })
    return [pscustomobject]@{entries=$entries;implementationSources=$sourceRows;bootstrap=$bootstrap.work;dependencies=$dependencies}
}
Export-ModuleMember -Function Get-RentzSourceInventory
