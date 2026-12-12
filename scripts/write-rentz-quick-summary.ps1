#requires -Version 7.0

[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$ArtifactUrl
)

$ErrorActionPreference = 'Stop'
if (!$env:GITHUB_STEP_SUMMARY -or $ArtifactUrl -cnotmatch '^https://github\.com/[^/]+/[^/]+/actions/runs/[0-9]+/artifacts/[0-9]+$') {
    throw 'The summary needs a GitHub Actions artifact and summary file.'
}
$result = Get-Content -LiteralPath (Join-Path $RunRoot 'evidence/result.json') -Raw | ConvertFrom-Json
if ($result.schemaVersion -ne 1 -or $result.sourceCommit -cnotmatch '^[a-f0-9]{40}$' -or
        $result.status -cnotin @('PASS', 'FAIL', 'SKIPPED') -or $result.tests -isnot [ValueType]) {
    throw 'Invalid Quick evidence receipt.'
}

$backtick = [char]96
switch -CaseSensitive ($result.kind) {
    'jvm-selection' {
        $title = 'JVM selection'
        $selectors = @($result.selectors)
        if (!$selectors.Count -or @($selectors | Where-Object { $_ -cnotmatch '^[A-Za-z0-9.$_*#,+!-]+$' }).Count) {
            throw 'Invalid exact selector in the JVM receipt.'
        }
        $details = "Selector — $backtick$($selectors -join ', ')$backtick"
    }
    'android-jvm-quick' {
        $title = 'Android and engine impact'
        if ($result.decision -cnotmatch '^[a-z0-9-]+$') { throw 'Invalid decision in the Android receipt.' }
        $details = "Decision — $backtick$($result.decision)$backtick"
    }
    default { throw 'Unknown Quick receipt kind.' }
}
@(
    "## $title"
    ""
    "- Source — $backtick$($result.sourceCommit)$backtick"
    "- Outcome — $backtick$($result.status)$backtick"
    "- $details"
    "- Tests — $($result.tests)"
    ""
    "[Original receipt and evidence]($ArtifactUrl)"
    ""
) | Add-Content -LiteralPath $env:GITHUB_STEP_SUMMARY -Encoding utf8
