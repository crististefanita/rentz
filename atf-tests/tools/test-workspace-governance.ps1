param([Parameter(Mandatory)][string]$RunRoot)
$ErrorActionPreference='Stop'
$project=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Import-Module (Join-Path $project 'scripts/InfrastructureWorkspaces.psm1') -Force
$allowed=Get-AtfInfrastructurePath -Area governance -ProjectRoot $project
$RunRoot=[IO.Path]::GetFullPath($RunRoot)
if(-not$RunRoot.StartsWith($allowed+'\',[StringComparison]::OrdinalIgnoreCase)-or(Test-Path -LiteralPath $RunRoot)){throw 'Fresh registered governance run required.'}
New-Item -ItemType Directory -Path $RunRoot -Force|Out-Null
$fixture=New-AtfWorkspace -Kind fixture -ProjectRoot $project
$results=[Collections.Generic.List[object]]::new()
function Case([string]$Name,[scriptblock]$Body){try{& $Body;$results.Add([pscustomobject]@{name=$Name;status='PASS'})}catch{$results.Add([pscustomobject]@{name=$Name;status='FAIL';error=$_.Exception.Message})}}
function Require([bool]$Value,[string]$Reason){if(-not$Value){throw $Reason}}
function Setup([string]$Name){
    $base=Join-Path $fixture $Name;$p=Join-Path $base 'group/atf_j5';$d=Join-Path $base 'data';$t=Join-Path $base 'system-area'
    New-Item -ItemType Directory -Force -Path "$p/config","$p/docs/rentz/delivery",$d,$t|Out-Null
    $policy=Get-Content -Raw -LiteralPath (Join-Path $project 'config/infrastructure-workspaces.json')|ConvertFrom-Json
    $policy.producerScripts=@();$policy.reviewedTempReaders=@();$policy|ConvertTo-Json -Depth 6|Set-Content -LiteralPath "$p/config/infrastructure-workspaces.json" -Encoding utf8NoBOM
    '# Contract de fixture'|Set-Content -LiteralPath "$p/docs/rentz/delivery/ATF_Infrastructure.md" -Encoding utf8NoBOM
    return @{project=$p;data=$d;system=$t;policy=$policy}
}
function Findings($case){return @(Get-AtfWorkspaceFindings -ProjectRoot $case.project -DataRoot $case.data -SystemTempRoot $case.system -Policy $case.policy)}
Case 'Registered source and artifact directories pass' {$c=Setup 'registered';New-Item -ItemType Directory -Path "$($c.data)/learning"|Out-Null;Require ((Findings $c).Count-eq0) 'Valid registry rejected'}
Case 'Unknown source directory fails' {$c=Setup 'source';New-Item -ItemType Directory -Path "$($c.project)/scratch-unregistered"|Out-Null;Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-DIRECTORY') 'Unknown source directory accepted'}
Case 'Legacy in-source data is rejected and removing it restores the same inventory' {
    $c=Setup 'legacy-source-data'
    $legacy=Join-Path $c.project '.atf-data'
    Require ((Findings $c).Count-eq0) 'Clean source fixture was rejected'
    New-Item -ItemType Directory -Path $legacy|Out-Null
    $findings=Findings $c
    Require ($findings.Count-eq1-and$findings[0].code-ceq'INFRA-UNREGISTERED-DIRECTORY'-and[IO.Path]::GetFullPath($findings[0].path)-ceq[IO.Path]::GetFullPath($legacy)) 'Legacy data was accepted or a different boundary failed'
    Remove-Item -LiteralPath $legacy
    Require ((Findings $c).Count-eq0) 'The original inventory did not recover after removing legacy data'
}
Case 'Quick rejects writes to retired source directories before allocating output' {
    $c=Setup 'retired-quick-output'
    $scripts=Join-Path $c.project 'scripts'
    $null=New-Item -ItemType Directory -Path $scripts
    foreach($name in 'InfrastructureWorkspaces.psm1','AtfMavenCache.psm1','RentzAndroidQuickPlan.psm1',
        'run-rentz-jvm-evidence.ps1','run-rentz-android-quick.ps1','review-rentz-quick-evidence.ps1'){
        Copy-Item -LiteralPath (Join-Path $project "scripts/$name") -Destination $scripts
    }
    $sourceCommit='a'*40
    $run=Join-Path $c.data 'quick-run'
    Assert-AtfWritablePath -Path (Join-Path $c.data 'release/maven') -ProjectRoot $c.project
    Assert-AtfWritablePath -Path (Join-Path $c.project 'release-notes/review.json') -ProjectRoot $c.project
    foreach($folder in 'release','rentz-reference'){
        $retired=Join-Path $c.project $folder
        $cache=Join-Path $retired 'maven'
        $review=Join-Path $retired 'review.json'
        $calls=@(
            { & (Join-Path $scripts 'run-rentz-jvm-evidence.ps1') -SourceCommit $sourceCommit -RunRoot $run -MavenRepository $cache },
            { & (Join-Path $scripts 'run-rentz-android-quick.ps1') -SourceCommit $sourceCommit -RunRoot $run -MavenRepository $cache },
            { & (Join-Path $scripts 'review-rentz-quick-evidence.ps1') -SourceCommit $sourceCommit `
                -MavenEvidence (Join-Path $c.data 'maven') -AndroidEvidence (Join-Path $c.data 'android') -ReviewFile $review }
        )
        foreach($call in $calls){
            $rejected=$false
            try{ & $call }catch{ $rejected=$_.Exception.Message.StartsWith('INFRA-RETIRED-OUTPUT:',[StringComparison]::Ordinal) }
            Require ($rejected -and !(Test-Path -LiteralPath $retired) -and !(Test-Path -LiteralPath $run)) "Quick wrote or accepted a retired output: $retired"
        }
    }
}
Case 'Unknown project beside ATF projects fails' {$c=Setup 'project';New-Item -ItemType Directory -Path (Join-Path (Split-Path $c.project) 'random-project')|Out-Null;Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-DIRECTORY') 'Unknown checkout accepted'}
Case 'Unknown artifact collection fails' {$c=Setup 'artifact';New-Item -ItemType Directory -Path "$($c.data)/misc-random"|Out-Null;Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-DIRECTORY') 'Unknown output collection accepted'}
Case 'Future legacy compile name is rejected while unrelated OS folders are ignored' {$c=Setup 'legacy';New-Item -ItemType Directory -Path "$($c.system)/other-application","$($c.system)/whist-screen-compile-FutureSuffix"|Out-Null;$f=Findings $c;Require ($f.Count-eq1-and$f[0].code-eq'INFRA-FORBIDDEN-TEMP-WORKSPACE') 'Legacy scope is too broad or only matches the original name'}
Case 'An owner-looking name without descriptor fails' {$c=Setup 'missing';New-Item -ItemType Directory -Path "$($c.data)/infrastructure/workspaces/components-01234567890123456789012345678901" -Force|Out-Null;Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-WORKSPACE') 'Workspace name incorrectly treated as proof'}
Case 'Valid workspace descriptor passes and wrong owner fails' {
    $c=Setup 'descriptor';$id='01234567890123456789012345678901';$w="$($c.data)/infrastructure/workspaces/components-$id";New-Item -ItemType Directory -Path $w -Force|Out-Null
    $alternateRoot=Join-Path $fixture 'alternate-checkout/atf_j5';New-Item -ItemType Directory -Path $alternateRoot -Force|Out-Null
    $record=[ordered]@{schemaVersion=1;owner='atf_j5';kind='components';id=$id;sourceRoot=$alternateRoot};$record|ConvertTo-Json|Set-Content -LiteralPath "$w/.atf-workspace.json" -Encoding utf8NoBOM
    Require ((Findings $c).Count-eq0) 'A valid same-project worktree was rejected';$record.owner='unrelated';$record|ConvertTo-Json|Set-Content -LiteralPath "$w/.atf-workspace.json" -Encoding utf8NoBOM
    Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-WORKSPACE') 'Spoofed owner accepted'
}
Case 'Malformed descriptor fails closed' {$c=Setup 'malformed';$w="$($c.data)/infrastructure/workspaces/bad";New-Item -ItemType Directory -Force -Path $w|Out-Null;'{'|Set-Content -LiteralPath "$w/.atf-workspace.json";Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-WORKSPACE') 'Malformed descriptor accepted'}
Case 'Direct system temporary producer is detected from syntax' {$c=Setup 'producer';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;'$stage=[IO.Path]::GetTempPath()'|Set-Content -LiteralPath "$($c.project)/scripts/bad.ps1";$c.policy.producerScripts=@('scripts/bad.ps1');Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'Direct allocation accepted'}
Case 'A comment mentioning the old API is not executable allocation' {$c=Setup 'comment';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;'# [IO.Path]::GetTempPath()'|Set-Content -LiteralPath "$($c.project)/scripts/comment.ps1";$c.policy.producerScripts=@('scripts/comment.ps1');Require ((Findings $c).Count-eq0) 'Comment produced a false positive'}
Case 'Environment TEMP bypass is rejected' {$c=Setup 'environment';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;'$stage=Join-Path $env:TEMP "unregistered"'|Set-Content -LiteralPath "$($c.project)/scripts/bad.ps1";$c.policy.producerScripts=@('scripts/bad.ps1');Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'Environment bypass accepted'}
Case 'A newly named producer cannot hide outside the declared list' {$c=Setup 'new-producer';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;'$stage=[IO.Path]::GetTempPath()'|Set-Content -LiteralPath "$($c.project)/scripts/new-producer.ps1";Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-SCRIPT') 'New producer was not discovered'}
Case 'Even a harmless new script needs an explicit role' {$c=Setup 'new-harmless';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;'Write-Output "healthy"'|Set-Content -LiteralPath "$($c.project)/scripts/healthy.ps1";Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-SCRIPT') 'Undeclared script was silently accepted'}
Case 'Script discovery includes source modules outside the scripts directory' {$c=Setup 'module-script';New-Item -ItemType Directory -Force -Path "$($c.project)/rentz-lab-app/tools"|Out-Null;'Write-Output "healthy"'|Set-Content -LiteralPath "$($c.project)/rentz-lab-app/tools/new.ps1";Require (((Findings $c).code)-contains'INFRA-UNREGISTERED-SCRIPT') 'Module script was not discovered'}
Case 'Environment API TEMP and TMP bypasses are rejected' {
    foreach($name in @('TEMP','tmp')){$c=Setup ('environment-api-'+$name);New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;('$stage=[Environment]::GetEnvironmentVariable('''+$name+''')')|Set-Content -LiteralPath "$($c.project)/scripts/bad.ps1";$c.policy.producerScripts=@('scripts/bad.ps1');Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'Environment API bypass accepted'}
}
Case 'Unrelated environment settings and string examples remain valid' {$c=Setup 'unrelated-env';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;'$root=[Environment]::GetEnvironmentVariable(''RENTZ_DATA_ROOT''); $example="[Environment]::GetEnvironmentVariable(''TEMP'')"'|Set-Content -LiteralPath "$($c.project)/scripts/healthy.ps1";$c.policy.producerScripts=@('scripts/healthy.ps1');Require ((Findings $c).Count-eq0) 'Non-temporary setting or example was rejected'}
Case 'Computed environment names and bulk environment access fail closed' {
    foreach($code in @('$name="TEMP"; [Environment]::GetEnvironmentVariable($name)','[Environment]::GetEnvironmentVariables()')){$c=Setup ([guid]::NewGuid().ToString('N'));New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;$code|Set-Content -LiteralPath "$($c.project)/scripts/bad.ps1";$c.policy.producerScripts=@('scripts/bad.ps1');Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'Unproven environment access was accepted'}
}
Case 'A constant non-temporary environment loop passes while temporary or reassigned names fail' {
    $c=Setup 'bounded-environment';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null;$file="$($c.project)/scripts/producer.ps1";$c.policy.producerScripts=@('scripts/producer.ps1')
    'foreach($key in @(''JAVA_HOME'',''PATH'')){ $saved[$key]=[Environment]::GetEnvironmentVariable($key) }'|Set-Content -LiteralPath $file
    Require ((Findings $c).Count-eq0) 'A constant unrelated environment list was rejected'
    'foreach($key in @(''JAVA_HOME'',''TEMP'')){ [Environment]::GetEnvironmentVariable($key) }'|Set-Content -LiteralPath $file
    Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'A temporary name hidden in a loop was accepted'
    'foreach($key in @(''JAVA_HOME'')){ $key=''TEMP''; [Environment]::GetEnvironmentVariable($key) }'|Set-Content -LiteralPath $file
    Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'A reassigned environment name was accepted'
}
Case 'Reviewed temporary readers are limited to the named function' {
    $c=Setup 'scoped-reader';New-Item -ItemType Directory -Path "$($c.project)/scripts"|Out-Null
    $file="$($c.project)/scripts/reader.psm1";'function Inspect-Boundary { [IO.Path]::GetTempPath() }'|Set-Content -LiteralPath $file
    $c.policy.reviewedTempReaders=@([pscustomobject]@{path='scripts/reader.psm1';role='allocator';functions=@('Inspect-Boundary');reason='Read the forbidden boundary without allocating there'})
    Require ((Findings $c).Count-eq0) 'Reviewed boundary read was rejected'
    'function New-Unreviewed { [IO.Path]::GetTempPath() }'|Add-Content -LiteralPath $file
    Require (((Findings $c).code)-contains'INFRA-DIRECT-TEMP-PRODUCER') 'A new function inherited the reader exemption'
}
Case 'Reader entries need a reason and cannot replace producer identities' {
    $c=Setup 'reader-policy';$c.policy.reviewedTempReaders=@([pscustomobject]@{path='scripts/reader.psm1';role='allocator';functions=@('<script>');reason=''})
    $c.policy|ConvertTo-Json -Depth 8|Set-Content -LiteralPath "$($c.project)/config/infrastructure-workspaces.json"
    try{Get-AtfWorkspacePolicy -ProjectRoot $c.project|Out-Null;throw 'Missing reader reason accepted'}catch{Require ($_.Exception.Message-match'explicit role') 'Wrong reader policy failure'}
    $c.policy.reviewedTempReaders[0].reason='Review boundary';$c.policy.producerScripts=@('scripts/reader.psm1');$c.policy|ConvertTo-Json -Depth 8|Set-Content -LiteralPath "$($c.project)/config/infrastructure-workspaces.json"
    try{Get-AtfWorkspacePolicy -ProjectRoot $c.project|Out-Null;throw 'Producer identity was exempted'}catch{Require ($_.Exception.Message-match'distinct') 'Wrong overlapping identity failure'}
}
Case 'Discovery refuses a nested junction without following its scripts' {
    $c=Setup 'nested-script-link';$outside=Join-Path $fixture 'nested-link-target';New-Item -ItemType Directory -Path $outside,"$($c.project)/rentz-lab-app/tools" -Force|Out-Null
    '[IO.Path]::GetTempPath()'|Set-Content -LiteralPath (Join-Path $outside 'hidden.ps1')
    $link=Join-Path $c.project 'rentz-lab-app/tools/linked';New-Item -ItemType Junction -Path $link -Value $outside|Out-Null
    Require (((Findings $c).code)-contains'INFRA-REPARSE-POINT') 'Nested linked scripts escaped inventory'
    Require ((Get-Content -Raw -LiteralPath (Join-Path $outside 'hidden.ps1'))-match'GetTempPath') 'The linked destination was modified'
}
Case 'Duplicate registry names are rejected' {$c=Setup 'duplicate';$c.policy.sourceDirectories+=@('scripts');$c.policy|ConvertTo-Json -Depth 6|Set-Content -LiteralPath "$($c.project)/config/infrastructure-workspaces.json";try{Get-AtfWorkspacePolicy -ProjectRoot $c.project|Out-Null;throw 'Duplicate accepted'}catch{Require ($_.Exception.Message-match'Invalid or duplicate') 'Wrong duplicate failure'}}
Case 'Allocator rejects traversal kinds' {try{New-AtfWorkspace -Kind '../escape' -ProjectRoot $project|Out-Null;throw 'Traversal accepted'}catch{Require ($_.Exception.Message-match'not registered') 'Wrong traversal failure'}}
Case 'Allocator uses owned location and matching identity' {$w=New-AtfWorkspace -Kind governance -ProjectRoot $project;$record=Get-Content -Raw -LiteralPath (Join-Path $w '.atf-workspace.json')|ConvertFrom-Json;Require ($w.StartsWith((Get-AtfInfrastructurePath -Area workspaces -ProjectRoot $project)+'\',[StringComparison]::OrdinalIgnoreCase)-and$record.owner-eq'atf_j5'-and(Split-Path $w -Leaf)-eq($record.kind+'-'+$record.id)) 'Allocator escaped declared root'}
Case 'Component runner registers the tested source when invoked from a different checkout' {
    $root=$project
    $source=(Setup 'component-runner-source').project
    $data=Get-AtfDataRoot -ProjectRoot $root
    $tokens=$null
    $errors=$null
    $runner=Join-Path $root 'scripts/run-rentz-components.ps1'
    $ast=[Management.Automation.Language.Parser]::ParseFile($runner,[ref]$tokens,[ref]$errors)
    $allocator=@($ast.FindAll({
        param($node)
        $node -is [Management.Automation.Language.CommandAst] -and $node.GetCommandName() -eq 'New-AtfWorkspace'
    },$false))
    Require ($errors.Count-eq0 -and $allocator.Count-eq1) 'Expected one valid component workspace allocator'
    $saved=$env:RENTZ_DATA_ROOT
    try {
        $env:RENTZ_DATA_ROOT=$data
        $stage=& ([scriptblock]::Create($allocator[0].Extent.Text))
        $descriptor=Get-Content -LiteralPath (Join-Path $stage '.atf-workspace.json') -Raw|ConvertFrom-Json
        Require ($descriptor.kind-ceq'components' -and $descriptor.sourceRoot-ceq$source) 'RAG provenance must identify the tested source, not the checkout that invoked the runner'
    } finally { $env:RENTZ_DATA_ROOT=$saved }
}
Case 'Registered candidate uses its declared checkout layout for cross-project links' {$layout=Get-AtfCheckoutLayoutRoot -ProjectRoot $project;$descriptorPath=Join-Path (Split-Path -Parent $project) '.atf-workspace.json';$expected=$project;if(Test-Path -LiteralPath $descriptorPath){$descriptor=Get-Content -Raw -LiteralPath $descriptorPath|ConvertFrom-Json;$expected=[IO.Path]::GetFullPath([string]$descriptor.sourceRoot)};Require ($layout-ceq$expected) 'Candidate link checks ignored the registered checkout layout'}
Case 'POM-selected reporting artifact and provenance resolve by exact version' {$actual=Get-AtfReportingLibrary -ProjectRoot $project;[xml]$pom=Get-Content -Raw (Join-Path $project 'pom.xml');$expected='atf-reporting-'+$pom.SelectSingleNode("/*[local-name()='project']/*[local-name()='properties']/*[local-name()='atf.reporting.version']").InnerText.Trim();Require ($actual.name-ceq$expected-and(Test-Path -LiteralPath $actual.jar)-and(Test-Path -LiteralPath $actual.pom)-and$actual.sha256-eq(Get-FileHash -LiteralPath $actual.jar -Algorithm SHA256).Hash.ToLowerInvariant()) 'Reporting binary identity is not tied to the root Maven property'}
Case 'A future reporting patch selects its own artifact instead of a pinned JAR' {$fixture=Join-Path $RunRoot 'reporting-version-fixture';New-Item -ItemType Directory -Force -Path (Join-Path $fixture 'lib')|Out-Null;'<project><properties><atf.reporting.version>1.0.0-j99</atf.reporting.version></properties></project>'|Set-Content -LiteralPath (Join-Path $fixture 'pom.xml') -Encoding utf8NoBOM;'fixture-jar'|Set-Content -LiteralPath (Join-Path $fixture 'lib/atf-reporting-1.0.0-j99.jar') -Encoding utf8NoBOM;'fixture-pom'|Set-Content -LiteralPath (Join-Path $fixture 'lib/atf-reporting-1.0.0-j99.pom') -Encoding utf8NoBOM;$actual=Get-AtfReportingLibrary -ProjectRoot $fixture;Require ($actual.name-ceq'atf-reporting-1.0.0-j99') 'A future POM version resolved a pinned artifact'}
Case 'Data root cannot point inside operating-system Temp' {$saved=[Environment]::GetEnvironmentVariable('RENTZ_DATA_ROOT');try{[Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',(Join-Path ([IO.Path]::GetTempPath()) 'atf-bypass'));try{Get-AtfDataRoot -ProjectRoot $project|Out-Null;throw 'Temporary data root accepted'}catch{Require ($_.Exception.Message-match'must be outside') 'Wrong data-root failure'}}finally{[Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$saved)}}
Case 'Default data root stays anchored to the shared checkout in a nested worktree' {
    $base=Join-Path $fixture 'git'
    $canonical=Join-Path $base 'src/atf_j5'
    $expected=Join-Path $base 'rentz_back/.imp'
    $nested=Join-Path $expected 'worktrees/atf_j5'
    $padding='x'*[Math]::Max(16,(280-(Join-Path $nested 'payload/probe.txt').Length))
    $relative="payload/$padding/probe.txt"
    $tracked=Join-Path $canonical $relative
    $checkedOut=Join-Path $nested $relative
    New-Item -ItemType Directory -Force -Path (Join-Path $canonical 'config'),(Split-Path -Parent $tracked),(Split-Path -Parent $nested)|Out-Null
    '{}'|Set-Content -LiteralPath (Join-Path $canonical 'config/infrastructure-workspaces.json') -Encoding utf8NoBOM
    @('/.atf-signing/','/release-tools/.atf-signing/')|Set-Content -LiteralPath (Join-Path $canonical '.gitignore') -Encoding utf8NoBOM
    $content='Git checkout must preserve this file'
    [IO.File]::WriteAllText($tracked,$content)
    & git -C $canonical init --quiet
    Require ($LASTEXITCODE-eq0) 'Canonical fixture repository could not be initialized'
    & git -C $canonical config --local core.longpaths false
    Require ($LASTEXITCODE-eq0) 'Canonical fixture could not enforce default Git path behavior'
    & git -c core.longpaths=true -C $canonical add -- config/infrastructure-workspaces.json .gitignore $relative
    Require ($LASTEXITCODE-eq0) 'Canonical fixture source could not be staged'
    & git -C $canonical -c user.name='ATF Fixture' -c user.email='atf-fixture@example.invalid' -c commit.gpgsign=false commit --quiet -m 'fixture root'
    Require ($LASTEXITCODE-eq0) 'Canonical fixture commit could not be created'
    # Older Git for Windows passes the absolute gitfile path in GIT_DIR to the automatic checkout.
    & git -c core.longpaths=true -C $canonical worktree add --detach --no-checkout --quiet $nested HEAD
    Require ($LASTEXITCODE-eq0) 'Nested fixture worktree could not be created'
    & git -c core.longpaths=true -C $nested read-tree --reset -u HEAD
    Require ($LASTEXITCODE-eq0) 'Nested fixture worktree could not materialize HEAD'
    Require ($checkedOut.Length-gt260) 'The checkout did not exercise a long tracked path'
    Require ([IO.File]::ReadAllText($checkedOut)-ceq$content) 'Git changed the tracked bytes in the nested worktree'
    $localLongPaths=git -C $canonical config --local --get core.longpaths
    Require ($LASTEXITCODE-eq0-and$localLongPaths-ceq'false') 'The fixture changed the repository configuration to enable long paths'
    Write-Host "Git fixture path lengths: worktree=$($nested.Length), tracked file=$($checkedOut.Length)"
    $saved=[Environment]::GetEnvironmentVariable('RENTZ_DATA_ROOT')
    try{
        [Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$null)
        $actual=Get-AtfDataRoot -ProjectRoot $nested
        Require ($actual-ceq[IO.Path]::GetFullPath($expected)) 'Default data root followed the nested worktree path instead of the shared checkout'
        $signing=Get-AtfSigningDirectory -ProjectRoot $nested
        Require ($signing-ceq(Join-Path $canonical 'release-tools/.atf-signing')) 'The signing directory must stay in the canonical checkout'
        $null=New-Item -ItemType Directory -Force -Path $signing
        $expectedStore=Join-Path $signing 'rentz-release.p12'
        $expectedCredential=Join-Path $signing 'password.dpapi'
        'Fixture only'|Set-Content -LiteralPath $expectedStore,$expectedCredential
        [ordered]@{schemaVersion=1;alias='rentzlab-release';store=(Join-Path $canonical '.atf-signing/rentz-release.p12');
            credential=(Join-Path $canonical '.atf-signing/password.dpapi');certificateSha256=('a'*64)}|
            ConvertTo-Json|Set-Content -LiteralPath (Join-Path $signing 'identity.json')
        $identity=Get-AtfSigningIdentity -Directory $signing
        Require ($identity.store-ceq$expectedStore-and$identity.credential-ceq$expectedCredential-and$identity.certificateSha256-ceq('a'*64)) 'A moved identity must resolve current paths while preserving the certificate'
        $env:RENTZ_DATA_ROOT=Join-Path $base 'another-artifact-root'
        Require ((Get-AtfSigningDirectory -ProjectRoot $nested)-ceq$signing) 'An artifact root override redirected signing'
    }finally{[Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$saved)}
}
Case 'Existing signing identity moves within the canonical checkout without changing its bytes' {
    $c=Setup 'signing-migration'
    $scripts=Join-Path $c.project 'scripts'
    $legacy=Join-Path $c.project '.atf-signing'
    $destination=Join-Path $c.project 'release-tools/.atf-signing'
    $null=New-Item -ItemType Directory -Force -Path $scripts,$legacy,(Split-Path -Parent $destination)
    $releaseScripts=Join-Path $c.project 'release-tools/scripts'
    $null=New-Item -ItemType Directory -Path $releaseScripts
    Copy-Item -LiteralPath (Join-Path $project 'release-tools/scripts/Initialize-RentzSigning.ps1') -Destination $releaseScripts
    Copy-Item -LiteralPath (Join-Path $project 'scripts/InfrastructureWorkspaces.psm1') -Destination $scripts
    @('/.atf-signing/','/release-tools/.atf-signing/')|Set-Content -LiteralPath (Join-Path $c.project '.gitignore')
    git -C $c.project init --quiet
    Require ($LASTEXITCODE-eq0) 'Could not initialize the signing checkout fixture'
    $files=@('rentz-release.p12','password.dpapi','identity.json')
    'Fixture only'|Set-Content -LiteralPath (Join-Path $legacy $files[0]),(Join-Path $legacy $files[1])
    [ordered]@{schemaVersion=1;alias='rentzlab-release';store=(Join-Path $legacy $files[0]);
        credential=(Join-Path $legacy $files[1]);certificateSha256=('a'*64)}|
        ConvertTo-Json|Set-Content -LiteralPath (Join-Path $legacy $files[2])
    $before=@($files|ForEach-Object{(Get-FileHash -LiteralPath (Join-Path $legacy $_)).Hash})
    $access=(Get-Acl -LiteralPath $legacy).Sddl
    $initialize=Join-Path $releaseScripts 'Initialize-RentzSigning.ps1'
    $null=New-Item -ItemType Directory -Path $destination
    $refused=$false
    try{& $initialize -MigrateExisting|Out-Null}catch{$refused=$_.Exception.Message-match'Both signing locations exist'}
    Require ($refused-and(Test-Path -LiteralPath $legacy)) 'Migration accepted conflicting signing locations'
    Remove-Item -LiteralPath $destination
    $first=& $initialize -MigrateExisting|ConvertFrom-Json
    $second=& $initialize -MigrateExisting|ConvertFrom-Json
    $after=@($files|ForEach-Object{(Get-FileHash -LiteralPath (Join-Path $destination $_)).Hash})
    Require (!(Test-Path -LiteralPath $legacy)-and!(Compare-Object -ReferenceObject $before -DifferenceObject $after -SyncWindow 0)) 'Moving the signing directory changed its contents or left the old location'
    Require ((Get-Acl -LiteralPath $destination).Sddl-ceq$access) 'The signing directory access rules changed'
    Require ($first.store-ceq(Join-Path $destination $files[0])-and$second.store-ceq$first.store-and$first.certificateSha256-ceq$second.certificateSha256) 'Migrated custody is not stable across invocations'
}
Case 'Default data root refuses an unverified non-Git source path' {
    $untracked=Join-Path $fixture 'unverified-source/atf_j5';New-Item -ItemType Directory -Force -Path $untracked|Out-Null
    $saved=[Environment]::GetEnvironmentVariable('RENTZ_DATA_ROOT')
    try{
        [Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$null)
        try{Get-AtfDataRoot -ProjectRoot $untracked|Out-Null;throw 'Unverified source path received a default data root'}
        catch{Require ($_.Exception.Message-match'Default data root requires') 'Wrong unverified-source failure'}
    }finally{[Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$saved)}
}
Case 'A real checkout cannot allocate into a disposable legacy data root' {
    $saved=$env:RENTZ_DATA_ROOT
    try {
        $env:RENTZ_DATA_ROOT='C:\work\rentz_back\disposable-sibling'
        try { Get-AtfDataRoot -ProjectRoot $project|Out-Null; throw 'Disposable sibling accepted' }
        catch { Require ($_.Exception.Message-match'permanent.*\.imp') 'Legacy sibling was not rejected by permanent storage policy' }
    } finally { $env:RENTZ_DATA_ROOT=$saved }
}
Case 'Registry paths cannot escape through parent segments' {$c=Setup 'escape';$c.policy.producerScripts=@('../outside.ps1');$c.policy|ConvertTo-Json -Depth 6|Set-Content -LiteralPath "$($c.project)/config/infrastructure-workspaces.json";try{Get-AtfWorkspacePolicy -ProjectRoot $c.project|Out-Null;throw 'Escape accepted'}catch{Require ($_.Exception.Message-match'must stay inside') 'Wrong escape failure'}}
Case 'Unknown registry properties fail closed' {$c=Setup 'unknown';$c.policy|Add-Member -NotePropertyName allowEverything -NotePropertyValue $true;$c.policy|ConvertTo-Json -Depth 6|Set-Content -LiteralPath "$($c.project)/config/infrastructure-workspaces.json";try{Get-AtfWorkspacePolicy -ProjectRoot $c.project|Out-Null;throw 'Unknown field accepted'}catch{Require ($_.Exception.Message-match'Unknown or missing') 'Wrong unknown-field failure'}}
Case 'Duplicate JSON properties are rejected' {$c=Setup 'duplicate-property';$file="$($c.project)/config/infrastructure-workspaces.json";$raw=[IO.File]::ReadAllText($file);[IO.File]::WriteAllText($file,$raw.Replace('"schemaVersion": 1','"schemaVersion": 1, "schemaVersion": 1'));try{Get-AtfWorkspacePolicy -ProjectRoot $c.project|Out-Null;throw 'Duplicate property accepted'}catch{Require ($_.Exception.Message-match'Duplicate registry properties') 'Wrong duplicate-property failure'}}
Case 'Runtime output cannot escape into an unregistered collection' {try{Assert-AtfArtifactPath -Path (Join-Path (Get-AtfDataRoot -ProjectRoot $project) 'random-unregistered/run') -ProjectRoot $project;throw 'Unknown collection accepted'}catch{Require ($_.Exception.Message-match'not registered') 'Wrong collection failure'}}
Case 'Runtime output cannot target system Temp' {try{Assert-AtfArtifactPath -Path (Join-Path ([IO.Path]::GetTempPath()) 'random-output') -ProjectRoot $project;throw 'Output escape accepted'}catch{Require ($_.Exception.Message-match'outside the operating-system temporary directory') 'Wrong output-boundary failure'}}
Case 'Junction escape is detected without following its destination' {$c=Setup 'junction';$outside=Join-Path $fixture 'junction-destination';New-Item -ItemType Directory -Path $outside|Out-Null;$link=Join-Path $c.project 'linked-output';New-Item -ItemType Junction -Path $link -Value $outside|Out-Null;Require (((Findings $c).code)-contains'INFRA-REPARSE-POINT') 'Junction was not diagnosed';try{Assert-AtfPhysicalPath -Path (Join-Path $link 'new-output');throw 'Junction accepted'}catch{Require ($_.Exception.Message-match'reparse point') 'Wrong junction failure'};Require (@(Get-ChildItem -LiteralPath $outside -Force).Count-eq0) 'Junction destination was modified'}
Case 'The execution gate stops on an undocumented directory' {$c=Setup 'gate';New-Item -ItemType Directory -Path "$($c.project)/unregistered"|Out-Null;$saved=[Environment]::GetEnvironmentVariable('RENTZ_DATA_ROOT');try{[Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$c.data);try{Assert-AtfInfrastructure -ProjectRoot $c.project;throw 'Execution gate accepted invalid source'}catch{Require ($_.Exception.Message-match'Infrastructure governance refused execution') 'Wrong execution-gate failure'}}finally{[Environment]::SetEnvironmentVariable('RENTZ_DATA_ROOT',$saved)};Require (-not(Test-Path -LiteralPath "$($c.data)/infrastructure/workspaces")) 'The gate allocated output before refusing'}
Case 'Retention inventory keeps referenced, active, linked and Git targets' {
    $scope=Join-Path $fixture 'retention'
    $evidence=Join-Path $scope 'evidence'
    $names=@('unused','receipt','classpath','active','worktree','linked')
    $targets=@($names|ForEach-Object { Join-Path $scope "$_/target" })
    New-Item -ItemType Directory -Path ($targets+@($evidence)) -Force|Out-Null
    $receipt=[ordered]@{stage=(Split-Path -Parent $targets[1]);status='PASS'}
    $receipt|ConvertTo-Json|Set-Content -LiteralPath (Join-Path $evidence 'result.json')
    $classes=Join-Path $targets[2] 'classes'
    "<property name=`"java.class.path`" value=`"$classes;other.jar`"/>"|Set-Content -LiteralPath (Join-Path $evidence 'TEST-runtime.xml')
    $null=New-Item -ItemType Junction -Path (Join-Path $targets[5] 'out') -Target $evidence
    Import-Module (Join-Path $project 'scripts/BuildRetention.psm1') -Force
    $rows=@(Get-RentzBuildRetention -Target $targets -EvidenceRoot $evidence -ActiveCommandLine @("java -cp $($targets[3])/classes") -GitWorktree @((Split-Path -Parent $targets[4])))
    Require (($rows.status -join ',')-ceq'REVIEW,KEEP,KEEP,KEEP,KEEP,KEEP') 'Retention did not distinguish an unreferenced target from dependencies'
    Require ($rows[1].reasons -contains 'evidence' -and $rows[2].reasons -contains 'evidence' -and $rows[3].reasons -contains 'process' -and $rows[4].reasons -contains 'worktree' -and $rows[5].reasons -contains 'linked-path') 'Retention reasons were not independently attributable'
    $unknown=@(Get-RentzBuildRetention -Target $targets[0] -EvidenceRoot (Join-Path $scope 'unavailable'))
    Require ($unknown[0].status-ceq'KEEP'-and$unknown[0].reasons-contains'inventory-incomplete') 'An unreadable inventory boundary was treated as clean'
    Require (@($targets|Where-Object {Test-Path -LiteralPath $_}).Count-eq$targets.Count) 'Inventory unexpectedly deleted a target'
}

Import-Module (Join-Path $project 'scripts/RentzQuickReleaseChecks.psm1') -Force

function Setup-QuickCatalog([string]$Name) {
    $c = Setup $Name
    $path = Join-Path $c.project 'artifacts/0.1.0'
    $null = New-Item -ItemType Directory -Force -Path $path
    '{"currentVersion":"0.1.0","versions":["0.1.0"]}' |
        Set-Content -LiteralPath (Join-Path $c.project 'artifacts/index.json')
    $manifest = [ordered]@{
        qualification = [ordered]@{
            catalogReports = [ordered]@{
                componentExtent='reports/component-suite-extent.html'
                nativeExtent='reports/android-extent.html'
                executionArchive='reports/RentzLab-0.1.0-execution.zip'
            }
            evidence = @{executionArchive=@{sha256=('a'*64)}}
        }
        integrity = @{files=@(@{path='reports/RentzLab-0.1.0-execution.zip'})}
    }
    $c.manifestPath = Join-Path $path 'release-validation.json'
    $c.manifest = $manifest
    $manifest | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath $c.manifestPath
    $c.evidence = Join-Path $RunRoot $Name
    $null = New-Item -ItemType Directory -Path $c.evidence
    return $c
}

function Invoke-QuickCatalogFixture($Case,[bool]$Selected=$true) {
    $plan = if($Selected){
        @{decision='release-inputs-changed';affectedPaths=@('scripts/fixture.ps1');run=$true}
    }else{
        @{decision='no-release-inputs-changed';affectedPaths=@();run=$false}
    }
    try {
        Invoke-RentzQuickReleaseChecks -ProjectRoot $Case.project -DataRoot $Case.data -Evidence $Case.evidence -SourceCommit ('b'*40) -BaseCommit ('a'*40) -Plan $plan
    }catch{
        $failure = $_.Exception.Message
        Require ([bool]$failure) 'The release guard failed without a diagnostic'
    }
    Get-Content -Raw -LiteralPath (Join-Path $Case.evidence 'release-checks.json') | ConvertFrom-Json
}
Case 'Quick retains release impact and scans the actual registry' {
    $c = Setup-QuickCatalog 'quick-registry-passing'
    $record = Invoke-QuickCatalogFixture $c
    Require ($record.status -ceq 'PASS' -and $record.affectedPaths[0] -ceq 'scripts/fixture.ps1' -and
        $record.sourceCommit -ceq ('b'*40) -and $record.baseCommit -ceq ('a'*40) -and
        $record.checkedEditions[0] -ceq 'artifacts/0.1.0/release-validation.json') 'The registry and catalog receipt differs from the request'
}
Case 'Quick retains a skip or the original unregistered producer diagnostic' {
    $c = Setup-QuickCatalog 'quick-registry-blocked'
    $scripts = Join-Path $c.project 'scripts'
    $null = New-Item -ItemType Directory -Path $scripts
    '# harmless diagnostic' | Set-Content -LiteralPath (Join-Path $scripts 'fixture.ps1')
    $record = Invoke-QuickCatalogFixture $c $false
    Require ($record.status -ceq 'SKIPPED' -and !$record.registrySha256) 'Unchanged release inputs triggered a registry scan'
    $record = Invoke-QuickCatalogFixture $c
    $log = Get-Content -Raw -LiteralPath (Join-Path $c.evidence 'release-checks.log')
    Require ($record.status -ceq 'FAIL' -and $record.findings[0].code -ceq 'INFRA-UNREGISTERED-SCRIPT' -and
        $log -match 'INFRA-UNREGISTERED-SCRIPT.*fixture\.ps1') 'Undeclared producer or its diagnostic was lost'
}
Case 'Quick and closeout require the original catalog report declarations' {
    $c = Setup-QuickCatalog 'quick-catalog-blocked'
    $c.manifest.qualification.catalogReports.Remove('executionArchive')
    $c.manifest | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath $c.manifestPath
    $record = Invoke-QuickCatalogFixture $c
    $log = Get-Content -Raw -LiteralPath (Join-Path $c.evidence 'release-checks.log')
    Require ($record.status -ceq 'FAIL' -and $record.diagnostic -match 'catalog report declarations are incomplete' -and
        $log -match 'artifacts/0.1.0/release-validation.json') 'The catalog admitted a missing ZIP declaration'
}
$failed=@($results|Where-Object{$_.status-ne'PASS'})
[ordered]@{status=$(if($failed.Count){'FAIL'}else{'PASS'});tests=$results.Count;failed=$failed.Count;fixture=$fixture;results=$results}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $RunRoot 'controls.json') -Encoding utf8NoBOM
Write-Output ("Controls: {0}/{1} passed"-f($results.Count-$failed.Count),$results.Count)
if($failed.Count){$failed|ConvertTo-Json;exit 1}
exit 0
