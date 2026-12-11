#requires -Version 7.0
$ErrorActionPreference = 'Stop'
Import-Module (Join-Path $PSScriptRoot '../../scripts/RentzAndroidQuickPlan.psm1') -Force

$engine = 'rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/deal/DealEndingUnitTest.java'
$production = 'rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/RentzMatch.java'
$app = 'rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java'
$fixture = 'rentz-lab-app/game-core/src/test/resources/journal.md'
$asset = 'rentz-lab-app/app/src/main/assets/journal.md'
$sharedUi = 'rentz-lab-app/ui-library/ro/cardtable/maven-metadata.xml'
$gradle = 'rentz-lab-app/game-core/build.gradle'
$selector = 'scripts/RentzAndroidQuickPlan.psm1'
$workflow = '.github/workflows/rentz-jvm-qualification.yml'
$docs = 'rentz-lab-app/game-core/README.md'

$cases = @(
    @{ name = 'engine unit source'; input = @($engine); affected = @($engine); engine = $true }
    @{ name = 'engine test resource'; input = @($fixture); affected = @($fixture); engine = $true }
    @{ name = 'engine production'; input = @($production); affected = @($production); android = $true }
    @{ name = 'app JVM test'; input = @($app); affected = @($app); android = $true }
    @{ name = 'packaged Markdown asset'; input = @($asset); affected = @($asset); android = $true }
    @{ name = 'app dependency'; input = @($sharedUi); affected = @($sharedUi); android = $true }
    @{ name = 'Gradle configuration'; input = @($gradle); affected = @($gradle); android = $true }
    @{ name = 'selector change'; input = @($selector); affected = @($selector); android = $true }
    @{ name = 'workflow change'; input = @($workflow); affected = @($workflow); android = $true }
    @{ name = 'mixed sources'; input = @($engine, $app, $docs); affected = @($engine, $app); android = $true; engine = $true }
    @{ name = 'both sides of a source-set move'; input = @($production, $engine); affected = @($production, $engine); android = $true; engine = $true }
    @{ name = 'documentation'; input = @($docs, 'docs/README.md'); affected = @() }
    @{ name = 'empty compared change'; input = @(); affected = @() }
    @{ name = 'unverified base'; input = @(); affected = @(); android = $true; unknown = $true }
)

foreach ($case in $cases) {
    $plan = Get-RentzAndroidQuickPlan -Paths $case.input -BaseVerified:(!$case.unknown)
    $decision = if ($case.unknown) { 'base-unavailable' }
    elseif ($case.android) { 'android-inputs-changed' }
    elseif ($case.engine) { 'engine-test-inputs-changed' }
    else { 'no-android-inputs-changed' }
    $expectedPaths = @($case.affected | Sort-Object -CaseSensitive)
    if ($plan.decision -cne $decision -or $plan.runAndroid -ne [bool]$case.android -or
            $plan.runEngine -ne [bool]$case.engine -or
            ($plan.affectedPaths -join '|') -cne ($expectedPaths -join '|')) {
        throw "Unexpected JVM plan for $($case.name): $($plan | ConvertTo-Json -Compress)"
    }
}
Write-Output "PASS $($cases.Count) Quick JVM impact cases"
