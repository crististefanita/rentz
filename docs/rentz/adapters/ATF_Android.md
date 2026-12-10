# Local Android application acceptance

## At a glance

Start with an identified APK and device lease. Choose the shortest journey that captures the expected touch, rendered frame or restart. The [testing strategy](../verification/ATF_TestingStrategy.md) identifies checks that can run on the host.

- **Android release path.** 3 complete hands, with Rentz first.

## Scope

The native adapter uses the offline engine and players with the declared lab profile. The local and reference applications have separate packages, data and qualifications. Local acceptance covers the lab application, while reference presets and interface fidelity require their own evidence.

## Admission

The isolated runner acquires its lease before using ADB and checks the initial state before installing. Cleanup checks the restored state even after a scenario fails.

```mermaid
flowchart LR
    accTitle: Admission and cleanup for device checks
    accDescr: A qualified APK enters the check after lease acquisition and preservation of the initial state. Release the lease after verifying restoration and cleanup.
    BUILD["Qualified APK"] -->|requests| LEASE{"Own lease?"}
    LEASE -->|no| STOP["Stop check"]
    LEASE -->|yes| BEFORE{"Initial state verified?"}
    BEFORE -->|yes| RUN["Install and test"]
    BEFORE -->|no| RESTORE["Clean up and verify"]
    RUN -->|on success or failure| RESTORE
    RESTORE -->|confirms state| RELEASE["Release token"]
    RESTORE -->|finds discrepancy| KEEP["Retain lease"]
```

<details>
<summary><strong>Legend — What each gate requires</strong></summary>

- **Qualified APK** — the snapshot retains source identity and checks for concurrent changes. The evidence binds component tests, package, version, certificate and binary SHA-256.
- **Lease** — each ADB command checks the owner. Before installation, preserve test-variant session data, identify any existing APK and read size, density and font scale.
- **Cleanup** — focused profiles can explicitly change display settings. The runner restores the settings and sandbox, checks protected package paths and releases only its own token when cleanup checks pass.

</details>

The product update gate has a separate contract with a qualified predecessor, the same certificate and empty session data. [Delivery flow](../delivery/ATF_Release.md)

The [isolated build](../../../scripts/build-rentz-android.ps1) runs outside the source tree with the SDK and dependencies prepared. The full Gradle entry includes `:game-core:test`, `:app:testDebugUnitTest` and `:app:assembleDebug`. The `algorithm-build` entry runs without an SDK.

## Action and verification

A capture can be technically valid and still show an earlier screen. The oracle admits the frame before the runner evaluates the scenario comparisons.

```mermaid
flowchart LR
    accTitle: From native capture to scenario checkpoint
    accDescr: A fresh frame satisfying the screen condition reaches the verifier. Delayed or interrupted frames can retry, and expiration stops verification.
    CAPTURE["Hierarchy and PNG"] -->|reads| VALID{"Frame admitted?"}
    VALID -->|yes| ASSERT["Evaluate comparisons"]
    VALID -->|no| TIME{"Time remaining?"}
    TIME -->|yes| CAPTURE
    TIME -->|no| FAIL["Fail without checkpoint"]
    ASSERT -->|records| POINT["Evidence and verdict"]
```

<details>
<summary><strong>Legend — What each result retains</strong></summary>

- **Admitted frame** — the hierarchy must be fresh and contain the label if the scenario requires one. A different label triggers another capture within the same checkpoint budget.
- **Recovery** — the runner can take at most two unambiguous System UI **Wait** actions and must capture a fresh frame afterward. Exhausting recovery stops the scenario with `ANDROID_SYSTEM_UI_ANR` and preserves evidence from the attempts.
- **Capture error** — an unconfirmed hierarchy permits another attempt. Other capture errors propagate immediately.
- **Comparisons** — an evaluated assertion that fails retains its checkpoint, values and verdict. If no frame is admitted, the scenario verifier stays uncalled and only available attempt evidence remains.
- **Boundaries** — native controls execute commands, and `actor-view.json` synchronizes route and revision. External decision-making receives the player's observation, while the audit replays the private journal separately.

</details>

The receipt binds runner, transport and oracle by SHA-256. Offline tests also check indexed history, including doubled contracts, overlapping pages and counting confirmed hands. [Offline checks](../../../atf-tests/tools/test-ui-selectors.ps1) · [Choosing checks](../verification/ATF_TestingStrategy.md#alegerea-probelor-android)

| Component | Responsibility |
|---|---|
| [ADB transport](../../../rentz-reference/tools/RentzAndroid.psm1) | Verifies the lease and targets `127.0.0.1:5555`. The default server is `tcp:192.168.56.1:5038`. A VirtualBox guest can set `RENTZ_ADB_SERVER_SOCKET` to `tcp:10.0.2.2:5038`. Hierarchy and capture come from the same attempt. |
| [UI oracle](../../../rentz-reference/tools/RentzUiOracle.psm1) | Waits for the requested label or revision, chooses controls and rejects stale observations. Its observation interfaces support offline fixtures. |
| [Native runner](../../../atf-tests/tools/run-shared-ui-sanity.ps1) | Binds actions to concrete interfaces. Publishes the frame admitted by the oracle and its scenario comparisons to Extent. |

`productFixtures/ui-selectors/assertions.json` retains comparisons from simulated observations. The [RAG gates](../delivery/ATF_Release.md) compare module identity with the execution receipt.

<a id="livrabile-și-limite"></a>

## Deliverables and boundaries

Choose the device scenario by the observation it must establish. The executed package, display profile and checkpoint population define the reach of the receipt.

```mermaid
flowchart LR
    accTitle: Choosing a focused Android scenario
    accDescr: A history question uses a qualified fixture. For active play, a release claim needs consecutive hands, while a targeted gesture or layout uses its focused scenario.
    QUESTION["Observation to prove"] -->|classifies| HISTORY{"Restored history?"}
    HISTORY -->|yes| FIXTURE["Qualified history fixture"]
    HISTORY -->|no| RELEASE{"Release journey?"}
    RELEASE -->|yes| THREE["Three consecutive hands"]
    RELEASE -->|no| FOCUS["Focused native scope"]
```

<details>
<summary><strong>Legend — What each route can establish</strong></summary>

- **History** — `-HistoryOnly` binds a six-seat, 48-hand fixture and its journal by hash. Swipes and detail checks qualify the grid, while the component run owns the journal's games.
- **Release** — `-ConsecutiveSubgames` completes Rentz and two distinct standard contracts in one four-seat match. Replay checks totals, history and the confirmed revision before and after restart.
- **Focused scope** — choose the narrow scenario for the observed gesture or window. Admission verifies the isolated package and option combination before ADB.

</details>

| Scope | Observed behavior |
|---|---|
| Default, optionally `-CompactScores` | One hand, menu, name, languages, history and restart. The compact continuation checks two-line score fit at 1.5× text and language switching. |
| `-SeatExtremes` | At 3, 5 and 6 seats, compare selection, active-seat label and first legal tap in Rentz and Tricks. Use 720 × 1280, 360 dpi and text scale 1.5. |
| `-TableEndings`, optionally `-ShortTables` | At 3, 5 and 6 seats, compare automatic frames, command revisions, arrival and score. The PNG measures the card index up to the next overlapping card. The 720 × 1040 profile also checks first-trick collection by the winner calculated from public cards. |
| `-RentzCardMarksOnly` | Check legal outlines and accessible actions through manual play, delegation and pass. |
| `-HistoryOnly` with `-HistoryMatrix` or `-HistoryDetails` | Traverse both axes to the last player and hand. The matrix resizes an open dialog between 720 × 1280 and 720 × 740 at 360 dpi and font 1.5. Details checks restored awards and profile. |
| `-HelpAwardsOnly` | Validate bilingual help and representative awards without starting a game. No deal exposure is recorded. |

[Native launcher](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Integration protocol](ATF_UiIntegration.md) · [History layout](ATF_UiIntegration.md#istoricul-adaptiv-rentz)

### UI command deadlines

An ADB hierarchy command has a 45-second deadline. Waiting for a visible `Tap` action allows 50 seconds, including five seconds for process return and frame validation. The selector test verifies this relationship independently of the ADB transport deadline.

| Check | Appropriate level |
|---|---|
| Center fit of tricks and cards for 3–6 seats, fonts and densities | JVM components with controlled measurements. The oracle compares the pixel limit with the dimension supplied by the rendering formula. |
| Cards still displayed at sequence completion | The component compares displayed slots with the engine's public play events. |
| Contract transitions and session resume | Components cover transitions and replay. The release path checks touch effects, geometry and actual process resume. |
| Rasterization, fonts and gestures | Focused native checks of the Rentz board or compact history according to the changed area. |

- The [prototype launcher](../../../atf-tests/tools/run-android-sanity.ps1) accepts the historical UI contract and rejects `card-table-ui-v1` before ADB. [Preflight control](../../../atf-tests/tools/test-qualified-runtime.ps1)
- External decisions require the active seat's observation. The JVM check verifies the choice and legal card. The CLI exercises the JSON and Unicode contracts. [Decision test](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlowTest.java)
- The current path uses scripted choices for reproducibility. The [Java oracle](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlow.java) reconciles the public projection after independently replaying the journal.

The UI action drives the app. A separate observer reads the actor revision, and the audit reads the private journal to reconstruct the same outcome.

```mermaid
flowchart LR
    accTitle: Closing a native execution with traceable evidence
    accDescr: A fresh frame and evaluated comparisons are retained with the result. The final verdict also requires the declared checkpoint population and successful cleanup.
    CAPTURE["Admitted checkpoint and evaluated comparisons"] -->|binds| RESULT["Raw UI result"]
    RESULT -->|checks population and cleanup| CLOSE{"Closeout complete?"}
    CLOSE -->|no| FAIL["Retain the failure"]
    CLOSE -->|yes| PUBLISH["Publish the retained inputs with Extent"]
    FAIL -->|with checkpoints| PUBLISH
```

<details>
<summary><strong>Legend — How to read the native receipt</strong></summary>

- **Runtime** — `native-runtime.json` pins the class name, explicit classpath, source and compiled identity of the Maven test adapter. Run the CLI from those qualified bytes.
- **Evidence** — retain expected and observed values, actions, original PNG, hierarchy and applicable journal hashes. The reporter consumes evaluated comparisons and verifies native exposure evidence.
- **Closeout** — check the required comparison population, protected package and display restoration, and ownership of the released token. The final receipt keeps cleanup diagnostics and binds the generated report by hash.

</details>

Runs that play a game or load a fixture require a qualified `ComponentRun`. The current runner records exposure in an isolated ledger copy and checks the shared ledger on the declared release and focused journeys. [Qualified oracle](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlow.java) · [Native Extent publisher](../../../atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java) · [Transfer and exposure](../delivery/ATF_Transfer.md#data-transfer-boundaries)

The journal identifies the rules version separately from the numeric profile and player policy. A known legacy format can resume only if every command remains valid. An incompatible choice stops restoration and preserves the original file.

<a id="observed-android-evidence"></a>

## Retained Android results

The retained host results support specific parts of the Android contract. Every row below refers to an existing run, with its own population.

| Evidence already retained | Recorded outcome | What it covers |
|---|---|---|
| Android release `0.36.0`, source `0d681b8` | 185 Android JVM tests passed. Native acceptance covered Rentz, Tricks and Whist, with 101 audited transitions and 36 PNGs. | Four seats, API 28, 720 × 1280, 360 dpi, font 1.5. The runner used the VirtualBox NAT bridge and verified restoration and lease release. [Edition manifest](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) |
| Android release `0.35.0`, source `f75a6c3` | 185 Android JVM tests passed. Native acceptance passed for Rentz, Tricks and Whist with 101 audited transitions and 37 PNGs. | Four seats, API 28, 720 × 1280, 360 dpi, font 1.5. The manifest records preserved state, restored display and release of the reservation. [Published manifest](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json) |
| Filtered Android JVM, 8 Dec 2026 | 60 tests in 9 suites, zero failures, errors or skips | Lifecycle, storage, achievements and scoring through an isolated Gradle build. The standard launcher refused the live checkout inventory, so the recorded pass belongs to the filtered isolated run. |
| Android JVM and oracle, 9 Dec 2026 | 13 presentation and input-permit tests, 4 native-flow contract tests, 112 simulated selector comparisons | Frame, timing, selector and audit contracts on the host. Simulated frames represent inputs to the oracle. |
| Session and profile, 9 Dec 2026 | 50 lifecycle and persistence tests, 30 profile, achievements and ranking tests | Ownership, checkpoint restore, credit and profile behavior. The two test populations can overlap with earlier filtered tests. |

The newer host results qualify their own source and selections. Device coverage follows the APK and display profile in the corresponding native receipt. [Testing levels](../verification/ATF_TestingStrategy.md#alegerea-probelor-android) · [Web evidence](../../../atf-ui-browser/README.md#observed-web-evidence)

The published manifest records the 0.35.0 native result. The [archive search](README.md#native-original-recovery) records the receipt and Extent availability separately, with the exact digests expected for each original.
