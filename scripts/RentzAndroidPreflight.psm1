#requires -Version 7.0

Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1')
Import-Module (Join-Path $PSScriptRoot '../rentz-reference/tools/RentzAndroid.psm1')

function Invoke-RentzAndroidPreflight {
    param(
        [Parameter(Mandatory)][string]$RunRoot,
        [string]$LeasePath = 'C:\work\whist_back\android-ui-lease.json',
        [scriptblock]$Command = { param($Parameters) Invoke-RentzAdb @Parameters }
    )

    $ErrorActionPreference = 'Stop'
    $RunRoot = [IO.Path]::GetFullPath($RunRoot)
    $LeasePath = [IO.Path]::GetFullPath($LeasePath)
    Assert-AtfPhysicalPath -Path $RunRoot
    if (Test-Path -LiteralPath $RunRoot) { throw 'Use a fresh Android preflight directory.' }
    $null = New-Item -ItemType Directory -Path $RunRoot

    $lease = $null
    $receipt = [ordered]@{
        schemaVersion = 1
        status = 'BLOCKED'
        deviceState = $null
        serial = $null
        commandAttempted = $false
        leaseReleased = $false
        failure = ''
    }
    try {
        Assert-AtfPhysicalPath -Path $LeasePath
        $null = [IO.Directory]::CreateDirectory((Split-Path -Parent $LeasePath))
        Assert-AtfPhysicalPath -Path $LeasePath
        $lease = Start-RentzAndroidLease -Path $LeasePath -RunRoot $RunRoot -Owner 'Rentz APK route preflight'
        $receipt.serial = $lease.serial
        $receipt.commandAttempted = $true
        $check = & $Command @{
            RunRoot = $RunRoot
            LeasePath = $LeasePath
            Arguments = @('get-state')
            Label = 'device-state'
            TimeoutSeconds = 15
        }
        $receipt.deviceState = ([string]$check.Output).Trim()
        if ($check.ExitCode -ne 0 -or $receipt.deviceState -cne 'device') {
            throw 'ANDROID-BRIDGE: the leased serial did not report device.'
        }
    } catch {
        $receipt.failure = $_.Exception.Message
    } finally {
        if ($lease) {
            try {
                $receipt.leaseReleased = Close-RentzAndroidLease -Path $LeasePath -LeaseId $lease.leaseId -Serial $lease.serial
                if (!$receipt.leaseReleased) { throw 'ANDROID-LEASE: preflight ownership changed before closeout.' }
            } catch {
                $receipt.failure = (@($receipt.failure, $_.Exception.Message) | Where-Object { $_ }) -join ' '
            }
        }
        if (!$receipt.failure) { $receipt.status = 'PASS' }
        $receipt | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $RunRoot 'result.json') -Encoding utf8NoBOM
    }
    if ($receipt.failure) { throw $receipt.failure }
    return [pscustomobject]$receipt
}

Export-ModuleMember -Function Invoke-RentzAndroidPreflight
