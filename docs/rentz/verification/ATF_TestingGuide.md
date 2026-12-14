# Rentz testing guide

## At a glance

Choose the level in the [testing strategy](ATF_TestingStrategy.md). Use this guide to run the smallest selection that answers your question and identify its original result.

## Test matrix

See the [detailed matrix by module and test level](ATF_TestMatrix.md) for executable routes, evidence and documentation governance.

| Area | Start with | Evidence |
| --- | --- | --- |
| Game rules and scoring | Maven in `rentz-lab-app/game-core`. Select the rule and its negative case in the [executable test map](ATF_ExecutableTests.md). | Surefire XML for the selected methods. |
| Session, history and shared Web–Android journal | Use Android JVM methods in `:app:testDebugUnitTest` with the Android SDK and the Pages selection `-ScoreHistoryOnly`. [Journal scenarios](ATF_ExecutableTests.md#web-android-score-history) | Gradle XML and the Pages adapter result for the same journal operations. |
| Components, library consumption and governance | The `regression` collection checks domain and release contracts. The `infrastructure` collection targets qualification and governance. [Collection registry](../../../config/test-collections.json) | Manifest, execution receipt, original XML and Extent from the selected run. |
| Android UI on the installed build | Choose a focused journey from [Android acceptance](../adapters/ATF_Android.md). Use its runner and device lease. | Native receipt, observed comparisons and the frame accepted by the oracle. |
| Web UI in a real browser | Choose the built page and run the [browser acceptance journey](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp). | Build or page identity, observations and original captures from that journey. |

## Run a focused check

| If you need to verify | Use | Open first |
| --- | --- | --- |
| A scoring rule and its negative case | The focused example below | `evidence/result.json` |
| The registered Maven JVM selection | The `quick` job in [GitHub Actions](../../../.github/workflows/rentz-jvm-qualification.yml) | `rentz-jvm-evidence` workflow artifact |
| The full offline regression collection | The component launcher with `regression` | `result.json` in the component run |

Use the component launcher from the project root for full local regression. For release qualification, use [attested source](ATF_Qualification.md#reproducerea-sursei-atestate).

~~~powershell
.\scripts\run-rentz-components.ps1 -Collection regression
~~~

Compare `component-suite-extent.html` with `component-suite-input.json` and `result.json` from that run. [Component evidence](ATF_Components.md) · [Qualification](ATF_Qualification.md)

<a id="focused-selection-receipt"></a>

### Focused JVM selection receipt

Run in PowerShell 7 from the project root. The example checks the finishing order, hand score, total and contributions for every seat, then checks that settlement rejects a missing confirmed value.

~~~powershell
$commit = (git rev-parse HEAD).Trim()
$runRoot = Join-Path (Split-Path -Parent (Get-Location).Path) "rentz-jvm-$([guid]::NewGuid())"
$cases = @(
    'ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions'
    'ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues'
)
.\scripts\run-rentz-jvm-evidence.ps1 -RunRoot $runRoot -SourceCommit $commit -Module rentz-lab-app/game-core -Selector $cases
~~~

```mermaid
stateDiagram-v2
    direction LR
    accTitle: How a focused JVM run earns its receipt
    accDescr: The launcher runs Maven from a pinned source. A passing receipt requires the expected selection and matching original XML. A failed attempt retains a diagnostic receipt once the evidence directory exists.
    state "Pinned source" as GIT
    state "Maven selection" as MAVEN
    state "Reconcile invocations" as CHECK
    state "PASS receipt" as PASS
    state "FAIL receipt" as FAIL
    GIT --> MAVEN: runs snapshot
    MAVEN --> CHECK: read exit and XML
    CHECK --> PASS: all checks pass
    CHECK --> FAIL: run or proof fails
```

<details>
<summary><strong>Legend — From committed source to named test results</strong></summary>

- **Pinned commit.** `sourceCommit`, `sourceTree` and `sourceArchiveSha256` identify the Git snapshot used by Maven.
- **Surefire XML.** The launcher checks the run stamp, commit and selector against the XML. Focused `PASS` requires evidence that every declared selector ran and that all observed cases belong to the selection and passed.
- **JVM receipt.** `evidence/result.json` binds the launch ID, log and original XML through its SHA-256 inventory. Each focused invocation records its report, class, exact name and outcome, including the native parameter label.
- **Failure.** An initialized run writes a `FAIL` receipt with the diagnostic and any retained originals. An invalid preflight request can stop before the evidence directory is created.

</details>

<details>
<summary><strong>Recheck the focused receipt offline</strong></summary>

The verifier compares the file inventory, XML run stamps and exact invocation labels and outcomes.

~~~powershell
.\scripts\run-rentz-jvm-evidence.ps1 -VerifyReceipt (Join-Path $runRoot 'evidence/result.json')
~~~

</details>

The launcher uses a per-run Maven cache by default. To run offline, pass `-Offline` and `-MavenRepository` pointing to a populated cache. The cache and Quick review output must stay outside the retired root directories `release/` and `rentz-reference/`. [JVM evidence launcher](../../../scripts/run-rentz-jvm-evidence.ps1)

<a id="quick-release-preflight"></a>

### Quick release preflight

| Source selection | Evidence before Maven |
| --- | --- |
| PowerShell, infrastructure registry, Quick or APK qualification workflow, or retained catalog declarations changed | Quick scans the pinned archive and validates the retained report declarations with the same rule as release closeout. |
| Other changes with a verified base | The preflight receipt records `SKIPPED` and the selected paths. |
| Base unavailable or unusable | Quick runs the checks conservatively. |

`evidence/release-checks.json` and `evidence/release-checks.log` retain the decision, exact SHA, paths and diagnostics in the original JVM artifact. A refusal stops the Maven selection.

<a id="managed-maven-bootstrap"></a>

### Managed Maven library cache

| JAR and POM at the installed coordinate | Maven action |
| --- | --- |
| Both digests match and the installation is recorded locally | Disable the `install-file` execution for that pair. |
| One file is missing, differs or has an unverified origin | Install the pinned pair. |
| Another run holds the reservation | Refuse the new cache operation. |

The reservation covers both hash checks and Maven execution. `maven-bootstrap.json` records the per-pair hashes before and after the run. Quick compares the decision with `maven.log`; the original JUnit population remains the receipt's acceptance criterion.

### Android impact in hosted Quick

- Pull request. Compare the PR base SHA with the tested merge commit.
- Manual run. Supply the tested source SHA and a verified ancestor.
- Android inputs include app and core sources, Gradle and dependency files, plus the Quick launcher and workflow. Markdown changes are editorial.

For a catalog closeout, use the qualified release source as the comparison base and the published catalog commit as the tested source. Keep the hosted job logs and artifact ZIPs together. Compare the ZIP digests, receipt file inventory and the commit and run stamps in the XML. [Quick outputs and receipt review](ATF_Qualification.md#quick-jvm-impact)

```mermaid
flowchart LR
    accTitle: Android component choice in Quick
    accDescr: Quick compares two commits. Android input changes and an unknown comparison run the suite. A confirmed unaffected diff retains a skip receipt.
    SOURCE["Source SHA and base SHA"] -->|verifies| BASE{"Verified ancestor?"}
    BASE -->|yes| DIFF{"Android inputs changed?"}
    BASE -->|unknown| JVM["Run Android JVM"]
    DIFF -->|yes| JVM
    DIFF -->|no| SKIP["SKIPPED receipt"]
    JVM -->|writes| REPORT["JUnit XML and Gradle log"]
    JVM -->|measures| COVERAGE["JaCoCo XML and HTML"]
    REPORT -->|binds| RECEIPT["Result and file hashes"]
    COVERAGE -->|binds| RECEIPT
```

<details>
<summary>Legend</summary>

- The first decision verifies that the base is an ancestor of the tested commit.
- The second decision limits Gradle to changes that can affect the Android suite.
- A run keeps the original reports and hashes. A skip keeps the same source identity and the decision.

</details>

| Artifact | Verify together |
| --- | --- |
| rentz-jvm-evidence | Maven receipt, log and original Surefire XML. |
| rentz-android-jvm-evidence | Android decision and source/base SHAs. A run adds the Gradle log, JUnit XML and JaCoCo XML/HTML plus their hashes. A skip retains the decision alone. |
