#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$BuildQualification,
    [Parameter(Mandatory)][string]$RunRoot,
    [string]$BuildTools = 'C:/tools/whist-android-sdk/build-tools/36.0.0'
)
$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $project 'scripts/RentzAndroid.psm1') -Force
Import-Module (Join-Path $project 'scripts/RentzUiOracle.psm1') -Force
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
Assert-AtfArtifactPath -Path $BuildQualification -ProjectRoot $project
Assert-AtfArtifactPath -Path $RunRoot -ProjectRoot $project
if (Test-Path -LiteralPath $RunRoot) { throw 'Use a fresh smoke evidence directory.' }

$build = Get-Content -Raw -LiteralPath $BuildQualification | ConvertFrom-Json
$package = 'ro.rentzlab.app'
$apk = $build.productApk
if ($build.status -cne 'PASS' -or $build.sourceCommit -cnotmatch '^[a-f0-9]{40}$' -or
        $build.productApplicationId -cne $package -or $build.productDebuggable -ne $false -or
        $build.versionCode -le 0 -or $build.versionName -cnotmatch '^\d+\.\d+\.\d+$') {
    throw 'The smoke requires the qualified signed product.'
}
Assert-AtfArtifactPath -Path $apk -ProjectRoot $project
$apkHash = (Get-FileHash -LiteralPath $apk).Hash.ToLowerInvariant()
if ($apkHash -ine $build.productApkSha256) { throw 'The APK changed after qualification.' }

$null = New-Item -ItemType Directory -Path $RunRoot
$signature = Join-Path $RunRoot 'apksigner.log'
& "$BuildTools/apksigner.bat" verify --verbose --print-certs $apk *> $signature
if ($LASTEXITCODE) { throw 'APK signature verification failed.' }
$lines = @(Select-String -LiteralPath $signature -Pattern '^Signer #1 certificate SHA-256 digest: ([a-fA-F0-9]{64})$')
if ($lines.Count -ne 1 -or $build.productCertificate -cnotcontains $lines[0].Line) {
    throw 'The certificate differs from the production receipt.'
}
$certificate = $lines[0].Matches[0].Groups[1].Value.ToLowerInvariant()
$leasePath = 'C:/work/whist_back/android-ui-lease.json'
$null = New-Item -ItemType Directory -Force -Path (Split-Path -Parent $leasePath)
$lease = Start-RentzAndroidLease -Path $leasePath -RunRoot $RunRoot -Owner 'Rentz signed APK smoke'
$checks = [Collections.Generic.List[object]]::new()
$remoteFiles = [Collections.Generic.List[string]]::new()
$cleanup = [Collections.Generic.List[string]]::new()
$failure = ''
$mayHaveInstalled = $false
$released = $false
$wasAsleep = $false
$api = ''
$observedHash = ''
$observedVersion = ''
$observedCode = 0

function Adb([string]$Label, [string[]]$Arguments, [int[]]$Allowed = @(0)) {
    Invoke-RentzAdb -RunRoot $RunRoot -LeasePath $leasePath -Label $Label -Arguments $Arguments -AllowedExitCodes $Allowed
}
function Require([string]$Name, $Expected, $Observed) {
    $passed = $Expected -ceq $Observed
    $checks.Add([ordered]@{name=$Name;expected=$Expected;observed=$Observed;passed=$passed})
    if (!$passed) { throw "Signed APK smoke failed: $Name" }
}
function InstalledPath([string]$Label) {
    $answer = Adb $Label @('shell','pm','path',$package) @(0,1)
    $value = $answer.Output.Trim()
    if (!$value -and !$answer.Error.Trim()) { return '' }
    if ($value -cnotmatch '^package:(/data/app/[A-Za-z0-9_./=+-]+/base\.apk)$') { throw 'Expected one installed base APK.' }
    return $Matches[1]
}
function InstalledHash([string]$Label, [string]$Path) {
    $value = (Adb $Label @('shell','sha256sum',$Path)).Output.Trim()
    if ($value -cnotmatch '^([a-fA-F0-9]{64})\s+(/data/app/\S+/base\.apk)$' -or $Matches[2] -cne $Path) {
        throw 'Could not identify the installed product bytes.'
    }
    return $Matches[1].ToLowerInvariant()
}
function Observe([string]$Name) {
    $frame = Wait-RentzVisualCheckpoint -Deadline ([datetime]::UtcNow.AddSeconds(40)) -Recover { $false } -Capture {
        param($attempt)
        $label = "$Name-$attempt"
        $nodes = @(Save-RentzObservation -RunRoot $RunRoot -Name $label -Command {
            param($request)
            if ($request.Arguments[1] -ceq 'uiautomator') { $remoteFiles.Add($request.Arguments[-1]) }
            Invoke-RentzAdb @request -LeasePath $leasePath
        })
        [pscustomobject]@{label=$label;nodes=$nodes}
    }
    foreach ($suffix in @('.png','-hierarchy.txt')) {
        [IO.File]::Copy((Join-Path $RunRoot ($frame.label+$suffix)),(Join-Path $RunRoot ($Name+$suffix)))
    }
    return $frame.nodes
}
function Action($Nodes, [string[]]$Labels) {
    $Nodes | Where-Object { $_.enabled -ceq 'true' -and $_.clickable -ceq 'true' -and
        ($_.text -cin $Labels -or $_.description -cin $Labels) }
}
function Packages([string]$Label) {
    @((Adb $Label @('shell','pm','list','packages','-u')).Output -split '\r?\n' | Sort-Object)
}

try {
    Require 'Booted device under lease' 'device' ((Adb 'device' @('get-state')).Output.Trim())
    $api = (Adb 'api' @('shell','getprop','ro.build.version.sdk')).Output.Trim()
    Require 'API level' '28' $api
    Require 'Current Android user' '0' ((Adb 'user' @('shell','am','get-current-user')).Output.Trim())
    $users = (Adb 'users' @('shell','pm','list','users')).Output
    Require 'Only the primary Android user exists' 1 @([regex]::Matches($users,'(?m)^\s*UserInfo\{\d+:')).Count
    $packagesBefore = Packages 'packages-before'
    Require 'Product and retained package record absent' $false ($packagesBefore -ccontains "package:$package")
    Require 'Product base APK was absent' '' (InstalledPath 'base-before')
    $foreground = (Adb 'foreground-before' @('shell','dumpsys','activity','activities')).Output
    if ($foreground -cnotmatch '(?m)mResumedActivity:.*?\bu0\s+([A-Za-z0-9_.$]+/[A-Za-z0-9_.$]+)') {
        throw 'The foreground activity must be known before installation.'
    }
    $initialActivity = $Matches[1]
    $wasAsleep = (Adb 'power-before' @('shell','dumpsys','power')).Output -match 'mWakefulness=Asleep'
    Adb 'wake' @('shell','input','keyevent','KEYCODE_WAKEUP') | Out-Null
    Adb 'dismiss-keyguard' @('shell','wm','dismiss-keyguard') | Out-Null
    Set-RentzAndroidLeasePhase -Path $leasePath -RunRoot $RunRoot -Phase TEST | Out-Null
    $mayHaveInstalled = $true
    $install = (Adb 'install' @('install',$apk)).Output
    Require 'Fresh installation' $true ($install -match '(?:^|\r?\n)Success\s*\z')
    $observedHash = InstalledHash 'base-sha256' (InstalledPath 'base-installed')
    Require 'Installed APK SHA-256' $apkHash $observedHash
    $metadata = (Adb 'package' @('shell','dumpsys','package',$package)).Output
    if ($metadata -match '(?m)^\s*versionName=(\S+)') { $observedVersion = $Matches[1] }
    if ($metadata -match '(?m)^\s*versionCode=(\d+)') { $observedCode = [int]$Matches[1] }
    Require 'Installed version name' $build.versionName $observedVersion
    Require 'Installed version code' ([int]$build.versionCode) $observedCode
    $launch = (Adb 'launch' @('shell','am','start','-W','-n',"$package/.MainActivity")).Output
    Require 'Rentz activity launched' $true ($launch -match '(?m)^Status: ok\s*$')
    $new = @(Action @(Observe 'home') @('New game','Partidă nouă'))
    Require 'One enabled New game action' 1 $new.Count
    if ($new[0].bounds -cnotmatch '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$') { throw 'Missing New game coordinates.' }
    $x = [int](([int]$Matches[1] + [int]$Matches[3]) / 2)
    $y = [int](([int]$Matches[2] + [int]$Matches[4]) / 2)
    Adb 'open-setup' @('shell','input','tap',"$x","$y") | Out-Null
    $start = @(Action @(Observe 'setup') @('Start game','Începe partida'))
    Require 'New game opens setup with one enabled Start game action' 1 $start.Count
} catch {
    $failure = $_.Exception.Message
} finally {
    try {
        Set-RentzAndroidLeasePhase -Path $leasePath -RunRoot $RunRoot -Phase RESTORE | Out-Null
        if ($mayHaveInstalled) {
            $remaining = InstalledPath 'base-cleanup'
            if ($remaining) {
                Require 'Only the smoke installation can be removed' $apkHash (InstalledHash 'base-sha256-cleanup' $remaining)
                Require 'Remove the smoke installation' 'Success' ((Adb 'uninstall' @('uninstall',$package)).Output.Trim())
            }
            Require 'Restore product absence' '' (InstalledPath 'base-after')
            Require 'Restore package inventory' $true (($packagesBefore -join [char]10) -ceq ((Packages 'packages-after') -join [char]10))
            $restore = (Adb 'foreground-after' @('shell','am','start','-W','-n',$initialActivity)).Output
            Require 'Previous foreground activity restored' $true ($restore -match '(?m)^Status: ok\s*$')
        }
        for ($i = 0; $i -lt $remoteFiles.Count; $i++) {
            Adb "clean-observation-$i" @('shell','rm','-f',$remoteFiles[$i]) | Out-Null
        }
        if ($wasAsleep) { Adb 'restore-sleep' @('shell','input','keyevent','KEYCODE_SLEEP') | Out-Null }
        $released = Close-RentzAndroidLease -Path $leasePath -LeaseId $lease.leaseId -Serial $lease.serial
        if (!$released) { throw 'Could not release the owned device lease.' }
    } catch { $cleanup.Add($_.Exception.Message) }
}
$status = if (!$failure -and !$cleanup.Count -and $released) { 'PASS' } else { 'FAIL' }
$images = @(foreach ($name in @('home.png','setup.png')) {
    $file = Join-Path $RunRoot $name
    if (Test-Path -LiteralPath $file) {
        [ordered]@{path=$name;bytes=(Get-Item -LiteralPath $file).Length;sha256=(Get-FileHash -LiteralPath $file).Hash.ToLowerInvariant()}
    }
})
[ordered]@{
    schemaVersion=1; kind='installed-signed-apk-smoke'; status=$status; sourceCommit=$build.sourceCommit
    device=[ordered]@{serial=$lease.serial;api=$api}
    installed=[ordered]@{package=$package;versionName=$observedVersion;versionCode=$observedCode;sha256=$observedHash;certificateSha256=$certificate}
    checks=$checks; images=$images; leaseReleased=$released; failure=$failure; cleanupFailures=$cleanup
} | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath (Join-Path $RunRoot 'result.json') -Encoding utf8NoBOM
if ($status -cne 'PASS') { throw "Signed APK smoke did not qualify; inspect $RunRoot" }
Write-Output $RunRoot
