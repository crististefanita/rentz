param([string]$Project,[string]$Output)
$ErrorActionPreference='Stop'
Import-Module "$Project/rentz-reference/tools/RentzAndroid.psm1" -Force
if(Test-Path "$Project/rentz-reference/tools/RentzSandbox.psm1"){Import-Module "$Project/rentz-reference/tools/RentzSandbox.psm1" -Force}
Import-Module "$Project/scripts/RentzAndroidPreflight.psm1" -Force
Add-Type -AssemblyName System.Formats.Tar
$null=New-Item -ItemType Directory -Force $Output
$results=[Collections.Generic.List[object]]::new()
function Check($value,$message){if(!$value){throw $message}}
function Case($name,[scriptblock]$body){try{& $body;$results.Add(@{name=$name;status='PASS'})}catch{$results.Add(@{name=$name;status='FAIL';actual=$_.Exception.Message})}}
function TarBytes([string]$Name='files/session.json',[int]$Uid=10001,[string]$Data='original'){
 $memory=[IO.MemoryStream]::new();$writer=[System.Formats.Tar.TarWriter]::new($memory,$true)
 try{$entry=[System.Formats.Tar.PaxTarEntry]::new([System.Formats.Tar.TarEntryType]::RegularFile,$Name);$entry.Uid=$Uid;$entry.DataStream=[IO.MemoryStream]::new([Text.Encoding]::UTF8.GetBytes($Data));$writer.WriteEntry($entry)}finally{$writer.Dispose()}
 return ,$memory.ToArray()
}
function Context($name,[bool]$present=$true,[string]$member='files/session.json'){
 $root=Join-Path $Output $name;$null=New-Item -ItemType Directory $root
 $run=Join-Path $root 'run';$other=Join-Path $root 'other';$null=New-Item -ItemType Directory $run,$other
 $lease=Join-Path $root 'current.json';'{"active":false}'|Set-Content $lease
 $state=[pscustomobject]@{apk=$(if($present){[Text.Encoding]::UTF8.GetBytes(('APK-original'*300))}else{$null});data=(TarBytes $member);push=$null;commands=[Collections.Generic.List[string]]::new();ordinal=0;wrongRestore=$false;differentMetadata=$false;failUninstall=$false}
 $port={param($p)
  $state.ordinal++;$commandArgs=@($p.Arguments);$key=$commandArgs-join' ';$state.commands.Add($key)
  $file=Join-Path $run ("response-$($state.ordinal).bin");$out='';$exit=0
  if($key-eq'shell pm path ro.rentzlab.app.uisanity'){if($state.apk){$out='package:/data/app/offline/base.apk'}else{$exit=1}}
  elseif($key-eq'exec-out cat /data/app/offline/base.apk'){[IO.File]::WriteAllBytes($file,$state.apk)}
  elseif($key-like'exec-out run-as ro.rentzlab.app.uisanity tar -c *'){[IO.File]::WriteAllBytes($file,$state.data)}
  elseif($commandArgs[0]-eq'uninstall'){$state.apk=$null;if($state.failUninstall){throw 'Controlled response loss after uninstall'}}
  elseif($commandArgs[0]-eq'install'){$state.apk=[IO.File]::ReadAllBytes($commandArgs[-1])}
  elseif($commandArgs[0]-eq'push'){$state.push=[IO.File]::ReadAllBytes($commandArgs[1])}
  elseif($key-like'shell run-as ro.rentzlab.app.uisanity tar -xof *'){$state.data=if($state.wrongRestore){TarBytes -Data wrong}elseif($state.differentMetadata){TarBytes -Uid 20002}else{$state.push}}
  [pscustomobject]@{Output=$out;ExitCode=$exit;File=$file}
 }.GetNewClosure()
 Start-RentzAndroidLease -Path $lease -RunRoot $run -Owner 'offline test' -Serial 'offline-fixture'|Out-Null
 [pscustomobject]@{root=$root;run=$run;other=$other;lease=$lease;state=$state;port=$port}
}
function Save($c){Save-RentzTestSandbox -RunRoot $c.run -LeasePath $c.lease -Command $c.port}
function Restore($c){Restore-RentzTestSandbox -RunRoot $c.run -LeasePath $c.lease -TestApkSha256 ('f'*64) -Command $c.port}
Case 'one-owner-across-stages' {
 $c=Context 'stages';$id=(Get-Content "$($c.run)/lease.json" -Raw|ConvertFrom-Json).leaseId
 foreach($phase in @('PREPARE','TEST','RESTORE')){
  Set-RentzAndroidLeasePhase -Path $c.lease -RunRoot $c.run -Phase $phase|Out-Null
  $denied=$false;try{Start-RentzAndroidLease -Path $c.lease -RunRoot $c.other -Owner other -Serial offline-fixture|Out-Null}catch{$denied=$true}
  Check $denied "Another owner entered during $phase"; $current=Get-Content $c.lease -Raw|ConvertFrom-Json
  Check ($current.active-and$current.leaseId-ceq$id) 'Phase handoff exposed an inactive or foreign reservation'
 }
 Check (Close-RentzAndroidLease -Path $c.lease -LeaseId $id -Serial offline-fixture) 'Own session did not close'
}
Case 'foreign-phase-has-no-write' {
 $c=Context 'foreign-phase';$before=[IO.File]::ReadAllText($c.lease);'{"leaseId":"foreign","serial":"offline-fixture"}'|Set-Content "$($c.other)/lease.json"
 $denied=$false;try{Set-RentzAndroidLeasePhase -Path $c.lease -RunRoot $c.other -Phase TEST|Out-Null}catch{$denied=$true}
 Check ($denied-and[IO.File]::ReadAllText($c.lease)-ceq$before) 'A foreign run changed ownership'
}
Case 'existing-package-restored' {
 $c=Context 'existing';$apk=[Convert]::ToHexString($c.state.apk);Save $c|Out-Null
 Check (!$c.state.apk) 'Original was not removed after its verified backup';Restore $c|Out-Null
 Check ([Convert]::ToHexString($c.state.apk)-ceq$apk) 'Original APK changed'
 $proof=Get-Content "$($c.run)/sandbox-backup/restored.json" -Raw|ConvertFrom-Json
 Check ($proof.status-ceq'PASS'-and$proof.files.Count-eq1) 'Original regular-file bytes were not verified'
 Check (@($c.state.commands|Where-Object{$_-match'^(uninstall|shell am force-stop) ro.rentzlab.app$'}).Count-eq0) 'Product package was touched'
}
Case 'absent-package-stays-absent' {
 $c=Context 'absent' $false;Save $c|Out-Null;Restore $c|Out-Null
 Check (!$c.state.apk-and@($c.state.commands|Where-Object{$_-like'uninstall *'}).Count-eq0) 'Absent package caused destructive work'
}
Case 'unsafe-tar-before-uninstall' {
 $c=Context 'unsafe' $true '../escape.json';$denied=$false;try{Save $c|Out-Null}catch{$denied=$true}
 Check ($denied-and$c.state.apk-and@($c.state.commands|Where-Object{$_-like'uninstall *'}).Count-eq0) 'Unsafe TAR was used destructively'
}
Case 'corrupt-backup-keeps-lease' {
 $c=Context 'corrupt';Save $c|Out-Null;[IO.File]::WriteAllText("$($c.run)/sandbox-backup/original-data.tar",'corrupt')
 $count=$c.state.commands.Count;$denied=$false;try{Restore $c|Out-Null}catch{$denied=$true}
 Check ($denied-and$c.state.commands.Count-eq$count-and(Get-Content $c.lease -Raw|ConvertFrom-Json).active) 'Corrupt backup triggered a command or released ownership'
}
Case 'foreign-lease-before-restore' {
 $c=Context 'foreign-restore';Save $c|Out-Null;'{"active":true,"leaseId":"foreign","serial":"offline-fixture"}'|Set-Content $c.lease
 $count=$c.state.commands.Count;$denied=$false;try{Restore $c|Out-Null}catch{$denied=$true}
 Check ($denied-and$c.state.commands.Count-eq$count) 'Restore sent a command under another owner'
}
Case 'foreign-installed-apk-preserved' {
 $c=Context 'foreign-apk';Save $c|Out-Null;$c.state.apk=[Text.Encoding]::UTF8.GetBytes('FOREIGN')
 $denied=$false;try{Restore $c|Out-Null}catch{$denied=$true}
 Check ($denied-and[Text.Encoding]::UTF8.GetString($c.state.apk)-ceq'FOREIGN') 'Unknown package was overwritten'
}
Case 'wrong-restored-file-refused' {
 $c=Context 'wrong-restored';Save $c|Out-Null;$c.state.wrongRestore=$true;$denied=$false
 try{Restore $c|Out-Null}catch{$denied=$true}
 Check ($denied-and(Get-Content $c.lease -Raw|ConvertFrom-Json).active-and!(Test-Path "$($c.run)/sandbox-backup/restored.json")) 'Incorrect restored bytes were certified'
}
Case 'changed-archive-metadata-preserves-content' {
 $c=Context 'metadata';Save $c|Out-Null;$c.state.differentMetadata=$true;Restore $c|Out-Null
 Check (Test-Path "$($c.run)/sandbox-backup/restored.json") 'UID/timestamps were incorrectly treated as file corruption'
}
Case 'known-test-apk-is-removed-before-restore' {
 $c=Context 'known-test';Save $c|Out-Null;$c.state.apk=[Text.Encoding]::UTF8.GetBytes(('known-test'*300))
 $hash=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($c.state.apk)).ToLowerInvariant()
 Restore-RentzTestSandbox -RunRoot $c.run -LeasePath $c.lease -TestApkSha256 $hash -Command $c.port|Out-Null
 Check ([Text.Encoding]::UTF8.GetString($c.state.apk)-ceq('APK-original'*300)) 'Verified test APK was not replaced by the preserved APK'
}
Case 'lost-uninstall-response-is-recoverable' {
 $c=Context 'lost-uninstall';$c.state.failUninstall=$true;$failed=$false;try{Save $c|Out-Null}catch{$failed=$true}
 Check ($failed-and(Test-Path "$($c.run)/sandbox-backup/identity.json")) 'Recovery identity was not durable before uninstall'
 $c.state.failUninstall=$false;Restore $c|Out-Null
 Check (Test-Path "$($c.run)/sandbox-backup/restored.json") 'Ambiguous uninstall did not restore from the original backup'
}
Case 'phase-cannot-move-backwards' {
 $c=Context 'backwards';Set-RentzAndroidLeasePhase -Path $c.lease -RunRoot $c.run -Phase RESTORE|Out-Null
 $before=[IO.File]::ReadAllText($c.lease);$denied=$false;try{Set-RentzAndroidLeasePhase -Path $c.lease -RunRoot $c.run -Phase TEST|Out-Null}catch{$denied=$true}
 Check ($denied-and[IO.File]::ReadAllText($c.lease)-ceq$before) 'A completed phase was reopened'
}
Case 'empty-regular-file-roundtrip' {
 $c=Context 'empty-file' $true 'files/empty';$c.state.data=TarBytes -Name 'files/empty' -Data ''
 Save $c|Out-Null;Restore $c|Out-Null
 $identity=Get-Content "$($c.run)/sandbox-backup/identity.json" -Raw|ConvertFrom-Json
 Check ($identity.files.Count-eq1-and$identity.files[0].bytes-eq0-and
  $identity.files[0].sha256-ceq'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855') 'Empty regular file was lost or hashed as missing'
}
function PreflightFixture([string]$Name) {
 $root=Join-Path $Output $Name
 $null=New-Item -ItemType Directory $root
 return @{root=$root;run=(Join-Path $root 'run');lease=(Join-Path $root 'shared/lease.json')}
}

Case 'preflight-provisions-and-releases' {
 $c=PreflightFixture 'preflight-ready';$calls=[Collections.Generic.List[string]]::new()
 Check (!(Test-Path (Split-Path -Parent $c.lease))) 'Expected a freshly provisioned checkout'
 $port={
  param($p)
  $calls.Add(($p.Arguments -join ' '))
  $active=Assert-RentzAndroidReservation -Path $p.LeasePath -RunRoot $p.RunRoot
  if(!$active.active -or $p.TimeoutSeconds -ne 15){throw 'Expected a bounded command under its own lease'}
  [pscustomobject]@{Output="device`r`n";ExitCode=0}
 }.GetNewClosure()
 $proof=Invoke-RentzAndroidPreflight -RunRoot $c.run -LeasePath $c.lease -Command $port
 $persisted=Get-Content "$($c.run)/result.json" -Raw|ConvertFrom-Json
 Check ($calls.Count-eq1-and$calls[0]-ceq'get-state'-and$proof.status-ceq'PASS'-and$proof.deviceState-ceq'device') 'Expected exactly one successful route query'
 Check ($persisted.leaseReleased-and!(Get-Content $c.lease -Raw|ConvertFrom-Json).active) 'The probed device was not released'
}

Case 'preflight-preserves-foreign-lease' {
 $c=Context 'preflight-foreign'
 $run=Join-Path $c.root 'preflight'
 $before=Get-FileHash -LiteralPath $c.lease
 $calls=[Collections.Generic.List[string]]::new()
 $port={param($p) $calls.Add(($p.Arguments -join ' '));throw 'This command must not run'}.GetNewClosure()
 $failure='';try{Invoke-RentzAndroidPreflight -RunRoot $run -LeasePath $c.lease -Command $port|Out-Null}catch{$failure=$_.Exception.Message}
 $receipt=Get-Content "$run/result.json" -Raw|ConvertFrom-Json
 Check ($failure-match'reserved by another owner'-and$calls.Count-eq0-and!$receipt.commandAttempted-and$receipt.status-ceq'BLOCKED') 'The foreign lease admitted a device command'
 Check ((Get-FileHash -LiteralPath $c.lease).Hash-ceq$before.Hash) 'The foreign lease bytes changed'
}

foreach($mode in 'offline','reset'){
 Case "preflight-blocks-$mode-and-releases" {
  $c=PreflightFixture "preflight-$mode"
  $port={
   param($p)
   if($mode-ceq'reset'){throw 'Controlled bridge reset'}
   [pscustomobject]@{Output='offline';ExitCode=0}
  }.GetNewClosure()
  $failed=$false;try{Invoke-RentzAndroidPreflight -RunRoot $c.run -LeasePath $c.lease -Command $port|Out-Null}catch{$failed=$true}
  $receipt=Get-Content "$($c.run)/result.json" -Raw|ConvertFrom-Json
  Check ($failed-and$receipt.commandAttempted-and$receipt.status-ceq'BLOCKED'-and$receipt.leaseReleased) 'An unavailable bridge was admitted or retained an owned lease'
  if($mode-ceq'offline'){Check ($receipt.deviceState-ceq'offline') 'Offline diagnostics were lost'}
  else{Check ($receipt.failure-match'Controlled bridge reset') 'Transport diagnostics were lost'}
  Check (!(Get-Content $c.lease -Raw|ConvertFrom-Json).active) 'Failed preflight leaked the reservation'
 }
}

Case 'preflight-refuses-lost-ownership' {
 $c=PreflightFixture 'preflight-handoff'
 $foreign='{"active":true,"leaseId":"foreign","serial":"127.0.0.1:5555"}'
 $port={
  param($p)
  [IO.File]::WriteAllText($p.LeasePath,$foreign)
  [pscustomobject]@{Output='device';ExitCode=0}
 }.GetNewClosure()
 $failure='';try{Invoke-RentzAndroidPreflight -RunRoot $c.run -LeasePath $c.lease -Command $port|Out-Null}catch{$failure=$_.Exception.Message}
 $receipt=Get-Content "$($c.run)/result.json" -Raw|ConvertFrom-Json
 Check ($failure-match'ownership changed'-and$receipt.status-ceq'BLOCKED'-and!$receipt.leaseReleased) 'A response under lost ownership was admitted'
 Check ([IO.File]::ReadAllText($c.lease)-ceq$foreign) 'Preflight closed the replacement reservation'
}

Case 'release-preflight-blocks-before-regression' {
 $source = Join-Path $Output 'release-preflight-source'
 $scripts = Join-Path $source 'scripts'
 $release = Join-Path $source 'release'
 $null = New-Item -ItemType Directory -Path $scripts,$release
 Copy-Item -LiteralPath "$Project/scripts/run-rentz-apk-qualification.ps1" -Destination $scripts
 $expectedCommit = 'a' * 40
 $version = '0.1.1'
 @{currentVersion='0.1.0';candidate=@{version=$version;versionCode=2}} |
  ConvertTo-Json | Set-Content -LiteralPath "$release/index.json"
 $workspacePort = @(
  'function Assert-AtfArtifactPath { param($Path, $ProjectRoot) }'
  'function Assert-AtfPhysicalPath { param($Path) }'
  "function Get-AtfReleaseSourceCommit { param(" + '$SourceRoot, $ProjectRoot' + ") '$expectedCommit' }"
 )
 $workspacePort | Set-Content -LiteralPath "$scripts/InfrastructureWorkspaces.psm1"
 '# Export occurs only after regression.' | Set-Content -LiteralPath "$scripts/RentzExecutionArchive.psm1"
 $preflightPort = @(
  'function Invoke-RentzAndroidPreflight {'
  ' param([string]$RunRoot)'
  ' $null = New-Item -ItemType Directory -Path $RunRoot'
  ' ''{"status":"BLOCKED","failure":"offline route fixture"}'' | Set-Content -LiteralPath (Join-Path $RunRoot ''result.json'')'
  ' throw ''offline route fixture'''
  '}'
  'Export-ModuleMember -Function Invoke-RentzAndroidPreflight'
 )
 $preflightPort | Set-Content -LiteralPath "$scripts/RentzAndroidPreflight.psm1"
 'throw ''Regression ran after the route was blocked.''' | Set-Content -LiteralPath "$scripts/run-rentz-components.ps1"
 $run = Join-Path $Output 'release-preflight-run'
 $failure = ''
 try {
  & "$scripts/run-rentz-apk-qualification.ps1" -SourceCommit $expectedCommit -Version $version -RunRoot $run
 } catch { $failure = $_.Exception.Message }
 Check ($failure -ceq 'offline route fixture') 'The release entry point did not retain the preflight failure'
 $receipt = Get-Content -Raw -LiteralPath "$run/evidence/result.json" | ConvertFrom-Json
 Check ($receipt.status -ceq 'BLOCKED' -and $receipt.stage -ceq 'android-preflight' -and
  $receipt.sourceCommit -ceq $expectedCommit -and $receipt.version -ceq $version -and
  ($receipt.stages.stage -join ',') -ceq 'identity,android-preflight' -and
  ($receipt.stages.status -join ',') -ceq 'PASS,FAIL') 'The original launcher admitted regression or lost source and stage identity'
 $original = (Get-FileHash -LiteralPath "$run/android-preflight/result.json").Hash
 $copy = (Get-FileHash -LiteralPath "$run/evidence/android-preflight/result.json").Hash
 Check ($receipt.files.Count -eq 1 -and $receipt.files[0].path -ceq 'android-preflight/result.json' -and
  $copy -ceq $original -and $receipt.files[0].sha256 -ceq $original.ToLowerInvariant()) 'The launcher evidence differs from the original preflight receipt'
}
$results|ConvertTo-Json -Depth 5|Set-Content "$Output/results.json" -Encoding utf8NoBOM
