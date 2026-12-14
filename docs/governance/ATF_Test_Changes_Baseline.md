# Test change register

## At a glance

Use the [Rentz JSON register](../../config/test-change-controls.json) to review protected test and qualification changes. J0 owns the shared library and its tests. [J0 governance library](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) · [J0 test register](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md)

## Review a change

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Review of a protected Rentz test change
    accDescr: The baseline defines the diff. The path selects its JSON control, and the focused run supplies the original evidence for review.
    BASE["Base SHA"] -->|defines| DIFF["Git diff"]
    DIFF -->|finds by path| RECORD["JSON control"]
    DIFF -->|selects| CHECK["Focused check"]
    CHECK -->|retains| EVIDENCE["XML · log · receipt"]
    RECORD -->|sets criterion| REVIEW["Review"]
    EVIDENCE -->|supports| REVIEW
```

<details>
<summary><strong>Legend — Diff, review and evidence</strong></summary>

- **Base.** `base` is the recorded Git ancestor. The check reads committed and working changes, plus new files and ignored test sources or POMs.
- **Control.** Each protected path needs exactly one row. Git treats a rename as deletion plus addition.
- **Proof.** Run the smallest case that demonstrates the contract. Retain the original results outside the checkout and record the selected case in the review.

</details>

| Step | What to check | Source |
| --- | --- | --- |
| Read the diff | Compare the candidate with the recorded ancestor and identify every protected path. | [Git comparison](../../atf-tests/src/test/java/atf/rentz/governance/changes/GitTestChanges.java) |
| Review exact bytes | Check the owner, criterion, expiry and SHA-256 of every protected addition or edit. | [Executable validator](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) |
| Record evidence | Run the focused case, then qualify the frozen source with the collection required by the change. | [Test execution](../testing/execution/README.md) · [Qualification](../rentz/verification/ATF_Qualification.md#revizuirea-unei-schimbări-de-test) |

<a id="control-lookup"></a>

## Look up a control

<details>
<summary><strong>Look up a control with PowerShell</strong></summary>

Run this from the project root. The command displays the register’s active baseline and the review for one exact path.

The validator checks expiry on every declaration in the active register. Review the [baseline renewal criterion](../feedback/ATF_Test_Governance.md#renew-test-change-baseline) before the next deadline.

```powershell
$register = Get-Content -LiteralPath 'config/test-change-controls.json' -Raw | ConvertFrom-Json
$register.base
$path = 'rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java'
$matches = @($register.controls | Where-Object path -CEQ $path)
if ($matches.Count -ne 1) { throw 'Expected one control for the exact path.' }
$matches[0] | ConvertTo-Json
```

</details>

<a id="test-change-execution"></a>

## Run the checks

| When | How to run | What the result establishes |
| --- | --- | --- |
| A protected file changes | Run the register recipe below against the actual candidate, or use the offline `infrastructure` or `regression` collection. | The registered base, review validity and current file bytes satisfy the validator. |
| A test's behavior changes | Run its literal methods, including the accepted and rejected cases, with the appropriate runner below. | The required behavior was exercised. The JSON `proof` field identifies evidence for the review. The register validator checks that the field is populated. |
| The candidate is ready for qualification | Use the [declared offline collection](../rentz/verification/ATF_Qualification.md#colecții-și-populații). | Qualification reads the broader results for the frozen source. Quick CI runs its own selection. |

| Change | Test and selector | Expected proof |
| --- | --- | --- |
| Register, baseline or protected paths | Maven · `atf-tests` · [`TestChangeGovernanceTest`](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) | `protectedTestDifferencesNeedExactReviewedControlsAgainstActualGit` checks the candidate. `realRepositoryTracksStagedUnstagedUntrackedAndDeletedTests` checks the validator against a fixture repository, including unreviewed changes. |
| Engine · settings limits | Maven · `rentz-lab-app/game-core` · [`PolicySettingsUnitTest`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java) | `acceptsInclusiveBudgetAndWeightLimits` accepts both boundaries. `rejectsBudgetsOutsideTheAllowedRange` expects an exception for each out-of-range budget. |
| Android host behavior | Gradle · `:app:testDebugUnitTest` · [Android JVM launcher](../../scripts/test-rentz-android-jvm.ps1) | Keep the Gradle XML, log and receipt. Use the device acceptance route for gestures, rendering or process restart. |
| Web adapter behavior | [Browser component launcher](../../atf-ui-browser/README.md#compilare-și-verificări-locale) · `Test-RentzBrowserComponents.ps1 -WorkRoot` | Capture the component runner output in a log in the external work directory. Use the packaged Web checks for compiled assets or the public browser check for deployed behavior. |

Run the recipes from the root of the clean candidate checkout with PowerShell 7, JDK 21 and Maven on PATH. Set `$workRoot` to an absolute directory outside the checkout. The launcher creates a fresh run for each recipe.

<details>
<summary><strong>Run the register validator against the candidate</strong></summary>

The launcher runs tests from the pinned source snapshot. Pass the original Git checkout to the register validator so it can resolve the recorded ancestor.

```powershell
$source = (Get-Location).Path
$commit = (git rev-parse --verify HEAD).Trim()
$run = Join-Path $workRoot ("test-change-governance-" + [guid]::NewGuid().ToString("N"))
$savedOptions = $env:JAVA_TOOL_OPTIONS
try {
    $sourceOption = '-Drentz.governance.sourceRoot="{0}"' -f $source
    $env:JAVA_TOOL_OPTIONS = "$savedOptions $sourceOption".Trim()
    ./scripts/run-rentz-jvm-evidence.ps1 -RunRoot $run -SourceCommit $commit `
        -Module atf-tests -Selector 'TestChangeGovernanceTest'
} finally {
    $env:JAVA_TOOL_OPTIONS = $savedOptions
}
./scripts/run-rentz-jvm-evidence.ps1 -VerifyReceipt (Join-Path $run "evidence/result.json")
```

</details>

<details>
<summary><strong>Run the accepted and rejected settings cases</strong></summary>

The two literal selectors capture both sides of the budget contract.

```powershell
$commit = (git rev-parse --verify HEAD).Trim()
$run = Join-Path $workRoot ("policy-settings-" + [guid]::NewGuid().ToString("N"))
$cases = @('PolicySettingsUnitTest#acceptsInclusiveBudgetAndWeightLimits',
           'PolicySettingsUnitTest#rejectsBudgetsOutsideTheAllowedRange')
./scripts/run-rentz-jvm-evidence.ps1 -RunRoot $run -SourceCommit $commit `
    -Module 'rentz-lab-app/game-core' -Selector $cases
./scripts/run-rentz-jvm-evidence.ps1 -VerifyReceipt (Join-Path $run "evidence/result.json")
```

</details>

Both JVM runs keep their original XML under `evidence/junit/`, the Maven log in `evidence/maven.log` and the receipt in `evidence/result.json`. Receipt verification checks the source, selectors, result counts and file digests.

Record the selected cases and the original evidence location in the review. Use the [qualification collection](../rentz/verification/ATF_Qualification.md#colecții-și-populații) for the broader decision.

## JSON schema

| Field | Meaning |
| --- | --- |
| `base` | Full SHA of the reviewed ancestor, shared by the register. |
| `path`, `owner` | Exact repository-relative path and its owner. |
| `reason`, `criterion`, `proof` | Why it changed, the behavior checked and where to find the original evidence. |
| `sha256`, `expires` | Digest of the reviewed file bytes and last valid review day. |
| `allowDelete` | Explicit deletion permission for that path. |

For shift-left changes, compare the expectations before and after the move. Keep device behavior such as gestures, rendering and process restore covered by the [Android acceptance guide](../rentz/adapters/ATF_Android.md).

[Governance index](README.md)
