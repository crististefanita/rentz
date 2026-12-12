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

```powershell
$register = Get-Content -LiteralPath 'config/test-change-controls.json' -Raw | ConvertFrom-Json
$register.base
$path = 'rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java'
$matches = @($register.controls | Where-Object path -CEQ $path)
if ($matches.Count -ne 1) { throw 'Expected one control for the exact path.' }
$matches[0] | ConvertTo-Json
```

</details>

## JSON schema

| Field | Meaning |
| --- | --- |
| `base` | Full SHA of the reviewed ancestor, shared by the register. |
| `path`, `owner` | Exact repository-relative path and its owner. |
| `reason`, `criterion`, `proof` | Why it changed, the behavior checked and where to find the original evidence. |
| `sha256`, `expires` | Digest of the reviewed file bytes and last review date. |
| `allowDelete` | Explicit deletion permission for that path. |

For shift-left changes, compare the expectations before and after the move. Keep device behavior such as gestures, rendering and process restore covered by the [Android acceptance guide](../rentz/adapters/ATF_Android.md).

[Governance index](README.md) · [Chess register model](https://github.com/crististefanita/chess/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md)
