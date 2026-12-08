# Local Android application acceptance

## At a glance

Start with an identified APK and device lease. Choose the shortest journey that captures the expected touch, rendered frame or restart. The [testing strategy](../verification/ATF_TestingStrategy.md) identifies checks that can run on the host.

## Scope

The native adapter uses the offline engine and players with the declared lab profile. The local and reference applications have separate packages, data and qualifications. Local acceptance covers the lab application, while reference presets and interface fidelity require their own evidence.

## Admission

| Gate | Contract |
|---|---|
| Source | Create an isolated copy, record its SHA-256 identity and check for concurrent changes. |
| Components | The engine and Android session pass with all selected tests enabled. |
| APK | Identify the SHA-256, certificate, package and version before installation. |
| Resource | Acquire an atomic exclusive lease. Each ADB command verifies the owner. |
| Data | Archive and compare internal session files before testing and after restoration. Identify any previously installed APK exactly. |
| Update | Require a qualified predecessor, the same certificate and empty session data. A different binary or a session requiring migration blocks the update. |
| Display | Read the initial configuration and check it again on close. Resizing requires an explicit selection. |

The [isolated build](../../../scripts/build-rentz-android.ps1) runs outside the source tree with the SDK and dependencies prepared. The full Gradle entry includes `:game-core:test`, `:app:testDebugUnitTest` and `:app:assembleDebug`. The `algorithm-build` entry runs without an SDK.

## Action and verification

| Component | Responsibility |
|---|---|
| [ADB transport](../../../rentz-reference/tools/RentzAndroid.psm1) | Verifies the lease, runs commands and retrieves a hierarchy and capture from the same attempt. |
| [UI oracle](../../../rentz-reference/tools/RentzUiOracle.psm1) | Waits for the requested label or revision, chooses controls and rejects stale observations. Its observation interfaces support offline fixtures. |
| [Native runner](../../../atf-tests/tools/run-shared-ui-sanity.ps1) | Binds actions to concrete interfaces. Publishes the frame admitted by the oracle and its scenario comparisons to Extent. |

- A valid capture with an unexpected label starts another attempt. If the time budget expires, the scenario verifier remains uncalled and no checkpoint is recorded.
- The native receipt identifies the runner, transport and oracle by SHA-256. A changed module blocks qualification. [RAG gates](../delivery/ATF_Release.md)
- Offline regressions cover a delayed hierarchy, control selection, advancement to the next hand and the terminal score. The same function requires a single tap, increasing observation revisions and the immediately following hand. A stuck actor, stale revision or premature score stops the scenario.
- Offline and Android checks share the function that compares indexed history rows. It recognizes doubled contracts, deduplicates overlapping pages and counts confirmed contracts.
- The runtime receipt identifies `productFixtures/ui-selectors/assertions.json` for comparisons under simulated observations. [Offline checks](../../../atf-tests/tools/test-ui-selectors.ps1) · [Choosing Android checks](../verification/ATF_TestingStrategy.md#alegerea-probelor-android)

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Observations and native actions
    accDescr: An independent player uses the allowed observation. The ADB adapter captures the visible frame and the oracle replays the private journal separately.
    ORACLE["Replay"] -->|expects| AUDIT["Audit"]
    DEVICE["Device"] -->|observes| AUDIT
```

<details>
<summary><strong>Legend — Observations and native actions</strong></summary>

- The debug file is read only for synchronization and decision-making.
- Starting a match, selecting a subgame and playing cards all use native controls. Deals, outcomes and states come from the application.
- The replay oracle checks the expected transition against the private journal. The native adapter supplies the observed UI value and original PNG.
- The decision function receives only the player’s observation.

- The independent player proposes a legal action from the permitted debug view. ADB uses the native controls and captures the original PNG.

</details>

<a id="livrabile-și-limite"></a>

## Deliverables and boundaries

- The shared UI sanity check installs the isolated `ro.rentzlab.app.uisanity` variant and checks menu, profile, languages, one hand, history and restart. [Launcher](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Integration protocol](ATF_UiIntegration.md)
- `-SeatExtremes` runs separately with 3, 5 and 6 seats. It compares seat frames at selection and after the first legal tap in Rentz and Tricks at 720 × 1280, 360 dpi and 1.5 font scale. Native captures in Extent show the active-seat marker and sequence fit.
- `-TableEndings` plays one Rentz hand at 3, 5 and 6 seats on the same compact profile. It reconciles the monotonic actor log with one confirmed command per frame. Captures show play, the confirmed score and the reopened terminal board.
- `-TableEndings -ShortTables` uses 720 × 1040, 360 dpi and 1.5 font scale. It measures the finish frame and first Rentz score, then the collection of the first trick by the winner calculated from public cards. It checks seats, hand, continuation and sequence against the actual Android space.
- The index check uses only the visible area up to the next played card. It compares card identities with the public board and measures visible pixels for rank and suit in the actual PNG. [Verification levels](../verification/ATF_TestingStrategy.md#alegerea-probelor-android)
- **Android release path.** 3 complete hands, with Rentz first.

- `-ConsecutiveSubgames` plays the path within the same game. Captures compare seat frames at every hand boundary. The audit checks the grid, history after restart and an independent journal replay. Extent embeds native screenshots. Components cover 3–6 seats. The release check uses four seats on the compact profile.
- `-HistoryOnly` checks empty history and loads a 48-hand journal produced by components. Gestures traverse the full width of the final column and then reach the last hand. The check verifies alignment and preserved revision. Android qualifies gestures and display on the executed profile. The component run owns the recorded games. [History contract](ATF_UiIntegration.md#istoricul-adaptiv-rentz)
- `-HistoryOnly -HistoryMatrix` uses 1.5 font scale at 360 dpi. It reduces the height of the open dialog, verifies the scroll container change and restores the original window height. The launcher saves and restores emulator dimensions, density and font within the same lease. [Launcher](../../../atf-tests/tools/run-shared-ui-sanity.ps1)
- For an Android System UI dialog, the runner permits up to two **Wait** actions identified through the system hierarchy. Each action retains its screenshot and hierarchy. A fresh observation is required before evaluating the application. A persistent dialog stops the run with `ANDROID_SYSTEM_UI_ANR` and the captured evidence.
- On a sharing conflict the lease retries for up to four seconds. Release checks the lease identifier and device under the same exclusive lock. Cleanup errors retain their own diagnostics.
- `-HistoryOnly -HistoryDetails` opens two restored hands, checks score details and returns to the grid. The build receipt binds the qualified journal to its fixture by SHA-256. The check verifies the recorded profile and awards. [Hand detail contract](ATF_UiIntegration.md#detaliul-unei-mâini)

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

| Deliverable or boundary | Contract |
|---|---|
| Maven compilation | The adapter belongs to the test source set. Use its compiled class from the qualified build. |
| [UI publisher](../../../atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java) | Capture component comparisons when evaluated. Native steps include measured actions, assertions, the original PNG and inline hierarchy. The generic UI label retains the Android driver's ownership. |
| `native-runtime.json` descriptor | Fully qualified class name, explicit classpath, source identity and compiled class identity. The launcher verifies the descriptor and keeps the qualified snapshot. |
| [Lifecycle](../game/ATF_Lifecycle.md) | Checkpoint, ownership and background computation. JVM checks precede native calibration for pause, relaunch and filesystem errors. |
| Qualification | CLI compilation and tests qualify the CLI. Device execution needs native evidence. |
| External evidence | Evaluated comparisons, actions, original captures and binary identity. |
| Population | One deal covers its own subgame, display and application. A full match, all resolutions and reference fidelity each need separate evidence. |
| Failure | Retain the evidence and failing verdict. |
| Close | Release only the owned token. Other owners and products retain their data. |

The journal identifies the rules version separately from the numeric profile and player policy. A known legacy format can resume only if every command remains valid. An incompatible choice stops restoration and preserves the original file.
