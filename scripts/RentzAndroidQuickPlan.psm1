#requires -Version 7.0
Set-StrictMode -Version Latest

function Get-RentzAndroidQuickPlan {
    param(
        [AllowEmptyCollection()][string[]]$Paths = @(),
        [switch]$BaseVerified
    )

    $controls = @(
        '.gitattributes',
        '.github/workflows/rentz-jvm-qualification.yml',
        'scripts/run-rentz-android-quick.ps1',
        'scripts/RentzAndroidQuickPlan.psm1',
        'scripts/InfrastructureWorkspaces.psm1'
    )
    $engine = @()
    $android = @()
    foreach ($path in $Paths) {
        if ($path -cin $controls) {
            $android += $path
        } elseif ($path -cmatch '^rentz-lab-app/' -and
                ($path -inotmatch '\.md$' -or $path -cmatch '/src/[^/]+/(?:assets|res|resources)/')) {
            if ($path -cmatch '^rentz-lab-app/game-core/src/test/') {
                $engine += $path
            } else {
                $android += $path
            }
        }
    }

    $decision = if (!$BaseVerified) { 'base-unavailable' }
    elseif ($android.Count) { 'android-inputs-changed' }
    elseif ($engine.Count) { 'engine-test-inputs-changed' }
    else { 'no-android-inputs-changed' }

    [pscustomobject]@{
        decision = $decision
        runAndroid = !$BaseVerified -or $android.Count -gt 0
        runEngine = $engine.Count -gt 0
        affectedPaths = @($android + $engine | Sort-Object -CaseSensitive -Unique)
    }
}

Export-ModuleMember -Function Get-RentzAndroidQuickPlan
