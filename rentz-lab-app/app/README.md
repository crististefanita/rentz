<a id="prezentarea-android-rentz"></a>
# Rentz Android presentation

<a id="pe-scurt"></a>
## At a glance

The native app presents the Rentz engine to three to six players, who can choose Normal or Hard opponents, see their own cards, select a subgame and review scores. It combines the shared visual library with the lab profile and Rentz rules. Fidelity to the original app has its own acceptance criteria.

The [UI library](../../docs/rentz/adapters/ATF_UiIntegration.md) supplies the menu, name editor, theme, borders, layout geometry, hand and card placements in the live configuration. The [presentation guide](src/main/java/ro/rentzlab/app/ui/README.md) describes the Rentz adapters. The [feedback register](../../docs/feedback/ATF_Rentz_UI_ToDo.md) tracks differences still awaiting qualification.

- At the table, **Auto play** (`Joc automat`) delegates your seat to the AI for the current hand. You can turn it off at any time. You regain control when the hand is scored or the app resumes. [Delegating a seat](../../docs/rentz/game/ATF_Lifecycle.md#joc-automat-pentru-locul-tău)
- **Achievements** lists goals earned in play. **Training** has its own catalog and filters on the same local profile. [Progress and eligibility](../../docs/rentz/adapters/ATF_AchievementsProfile.md)

**Verification.** Use the [native acceptance guide](../../docs/rentz/adapters/ATF_Android.md) for gestures, rendering and device restart. Use the [adapter evidence index](../../docs/rentz/adapters/README.md#rag-evidence) to locate the retained Android JVM and native results for RAG review.

<a id="responsabilități"></a>
## Responsibilities

| Component | Contract |
|---|---|
| [MainActivity](src/main/java/ro/rentzlab/app/MainActivity.java) | Handles routes, lifecycle events and commands from the current UI frame. Other components compose the view. |
| [Rentz presentation](src/main/java/ro/rentzlab/app/ui/README.md) | Owns text, profiles, public projections, sequences, history and the 1.5-second trick presentation. |
| [Pinned UI and core pair](../ui-library/README.md) | `card-table-ui:0.3` supplies the Android adapter. `card-table-core:0.3` supplies portable contracts. The manifest checks the origin and hashes of both packages and excludes the Whist engine and ATF classes. |
| [RentzApplication](src/main/java/ro/rentzlab/app/RentzApplication.java) | Owns one process-wide session repository shared across activity instances. |
| [SessionController](src/main/java/ro/rentzlab/app/lifecycle/SessionController.java) | Saves an owner-bound checkpoint, computes on a separate copy and rejects stale results or callbacks. |
| [SessionRepository](src/main/java/ro/rentzlab/app/lifecycle/SessionRepository.java) | Tracks the owner generation and serializes the identity check with each write or callback. |
| [FileSessionStorage](src/main/java/ro/rentzlab/app/lifecycle/FileSessionStorage.java) | Atomically replaces a save from a unique cache staging file. It preserves canonical files and rejected originals. |
| [GameSession](src/main/java/ro/rentzlab/app/GameSession.java) | Validates commands through the engine and keeps a replayable log. The UI advances one automated turn at a time. Offline simulations can continue until the next human decision. |
| [SessionJson](src/main/java/ro/rentzlab/app/SessionJson.java) | Serializes the player's observation and the private log into separate documents. |
| [SavedJson](src/main/java/ro/rentzlab/app/SavedJson.java) | Reads exactly one complete document and checks exact values before restoration. |
| [Session components](src/test/java/ro/rentzlab/app/GameSessionTest.java) | Verify rejection without logging, restoration, history and the boundary on information available to a player. |
| [Rentz UI components](src/test/java/ro/rentzlab/app/ui/) | Exercise public projections, the player profile, frame permission, scoring and the AAR. They capture comparisons when evaluated. |
| [Adaptive history](src/main/java/ro/rentzlab/app/ui/score/README.md) | Keeps the hand column fixed during horizontal scrolling. The header stays visible when at least one full row fits. Δ and Σ come from confirmed hands. |
| [Save components](src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) | Exercise invalid inputs, numeric limits, explicit compatibility and valid neighboring cases. |
| [Lifecycle components](src/test/java/ro/rentzlab/app/lifecycle/) | Exercise deterministic interleavings, replaced owners, ignored cancellation, I/O refusal and delayed delivery on the JVM. |

On the first resume after process startup, the table can display the last confirmed trick from the log if the session has not advanced past its boundary. Its display period starts with the first ready frame and continues across redraws. [Presentation contract](src/main/java/ro/rentzlab/app/ui/README.md#continuitate-și-limite)

The [lifecycle contract](../../docs/rentz/game/ATF_Lifecycle.md) explains checkpoint order, resumption and the scope of JVM qualification. The AI policy receives only the permitted observation while the background engine privately reconstructs the game from the seed and log.

<a id="salvare-și-reluare"></a>
## Saving and resuming

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: What makes an Android session change visible
    accDescr: The controller prepares a candidate. The current repository owner must commit it before the table can expose the new session. The checkpoint restores the session on open.
    COMMAND["Player command"]
    CANDIDATE["Candidate session"]
    OWNER{"Can the owner commit?"}
    KEEP["Prior checkpoint"]
    SAVE["Session checkpoint"]
    VIEW["Updated table"]
    RESUME["Restored session"]
    COMMAND -->|prepares| CANDIDATE
    CANDIDATE -->|submits| OWNER
    OWNER -->|refuses| KEEP
    OWNER -->|writes| SAVE
    SAVE -->|admits view| VIEW
    SAVE -->|replays| RESUME
```

<details>
<summary><strong>Legend — Saved state and player input</strong></summary>

- **Prepare.** The controller applies legal input to a candidate and keeps the visible session until it commits. Busy or invalid input leaves the prior session in place. [Controller](src/main/java/ro/rentzlab/app/lifecycle/SessionController.java)
- **Commit.** The repository checks ownership and writes the private checkpoint through atomic replacement. Failure preserves the prior checkpoint. [Repository](src/main/java/ro/rentzlab/app/lifecycle/SessionRepository.java)
- **Resume.** Opening the app replays the saved checkpoint. The device acceptance checks the visible table and persistence on the tested APK. [Native acceptance](../../docs/rentz/adapters/ATF_Android.md#livrabile-și-limite)

</details>

<a id="contractul-documentului-salvat"></a>
## Saved document contract

Android and the JVM use the same [strict JsonReader](https://javadoc.io/static/com.google.code.gson/gson/2.11.0/com.google.gson/com/google/gson/stream/JsonReader.html). `org.json` holds validated values and handles serialization. The [build](build.gradle) declares the dependency.

The reader validates the checkpoint before passing commands to the game. A failure leaves the existing file available for diagnosis.

```mermaid
flowchart LR
    accTitle: Decoding a saved Android session
    accDescr: A single strict document must have a supported shape and identity. Commands must then replay legally before the checkpoint is returned.
    FILE["Private session.json"] -->|parses| DOC{"Strict shape and supported identity?"}
    DOC -->|no| REFUSE["Report error and preserve bytes"]
    DOC -->|yes| REPLAY{"Commands replay legally?"}
    REPLAY -->|no| REFUSE
    REPLAY -->|yes| RESUME["Return the validated checkpoint"]
```

<details>
<summary><strong>Legend — What the two validation gates inspect</strong></summary>

- **Document** — strict `JsonReader` requires one object and enforces the nesting limit of 16. Duplicate or unexpected fields, lenient syntax, trailing content and inexact integer tokens fail admission.
- **Identity** — distinguish schema, rule version, numeric profile and policy. Supported omissions get legacy defaults, with a matching rule and profile.
- **Replay** — check seat, card, action payload and play legality. Optional achievement marks are validated before the checkpoint is returned.

</details>

The seed supports the entire `long` range. Each `int` field has its own bounds. The reader rejects fractions, exponents and numeric strings.

An omitted `rules` field uses the supported legacy rule identity. Replay preserves the awards of the matching scoring profile. [Session codec](src/main/java/ro/rentzlab/app/SessionJson.java) · [Validation controls](src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · [Retained native and host evidence](../../docs/rentz/adapters/ATF_Android.md#observed-android-evidence)

<a id="verificare"></a>
## Verification

Run from the project root in PowerShell 7 with JDK 21, Maven, the Android SDK and prepared Gradle and Maven caches.

```powershell
.\scripts\run-rentz-components.ps1 -Collection android-jvm
```

The launcher prepares the [registered workspace](../../docs/rentz/delivery/ATF_Infrastructure.md) and runtime descriptor before the JVM tests. Use `regression` for full offline qualification.

| Area | What it qualifies |
|---|---|
| JVM components | Session behavior, JSON validation and lifecycle interleavings, independently of APK installation or device control. |
| [Android acceptance](../../docs/rentz/adapters/ATF_Android.md) | Installation, real controls, display and process restart on the tested configuration. A single hand covers only part of a complete match. |
| Extended presentation | Focused components and sanity checks cover RO/EN and the profile. Full accessibility, the display matrix and parity with the reference need separate evidence. |

### Gradle static analysis

Run from a worktree with JDK 21, the Android SDK and a prepared Gradle cache. Choose a new external directory for the reports.

~~~powershell
$review = Join-Path $env:RENTZ_WORK_ROOT 'android-static-review'
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:rentzAndroidStaticAnalysis "-Prentz.analysisDir=$review"
~~~

PMD reads Java sources from `src/main` and `src/test`. SpotBugs reads the javac output for the debug variant and its JVM tests. [Gradle task](static-analysis.gradle)

- `input.json` pins the sources, classes and PMD rules. `pmd.xml` and `spotbugs.xml` are the original analyzer reports.
- `result.json` confirms input coverage and integrity. Findings are candidates for code review.
- Missing classes, changed inputs or incomplete reports stop the run. The APK has its own [qualification path](../../docs/rentz/adapters/ATF_Android.md).

<a id="acoperire-android-jvm-cu-jacoco"></a>
### Android JVM coverage with JaCoCo

Choose an external directory for each run. Execute the same Android JVM tests on both revisions. The instrumented build uses a sibling directory whose name ends in `-build`.

~~~powershell
$coverage = Join-Path $env:RENTZ_WORK_ROOT 'android-jvm-coverage'
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:rentzAndroidJvmCoverage "-Prentz.coverageDir=$coverage"
~~~

- JaCoCo reads Gradle test execution data and the Java classes compiled for the debug app. Use its XML report to compare lines and branches per class, including after moving a validator.
- JVM tests exercise the decision and the resulting state change when a frame is replaced. Native tests cover platform widgets and events. [Gradle configuration](jvm-coverage.gradle)
