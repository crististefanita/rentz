# Shared UI integration

## At a glance

Whist publishes an Android AAR and a Web shell JAR that share geometry, card and transition contracts. Rentz supplies commands, rules, text and data. Component checks qualify shared behavior and platform acceptance observes each renderer.

<a id="frontiera-consumatorului"></a>

## Consumer boundary

Both platforms read confirmed outcomes from the engine. Rentz chooses the projection and labels, and each platform supplies its own controls.

```mermaid
flowchart LR
    accTitle: Selecting a score projection
    accDescr: The player can read confirmed history before any hand is scored. Hand details require a settled result and use the same presentation on both platforms.
    DATA["Confirmed results"] -->|selects requested view| KIND{"Which score view?"}
    KIND -->|history| HISTORY["Confirmed rows or empty history"]
    KIND -->|hand details| DETAILS["RentzScoreDetails"]
    HISTORY -->|adapts| RENDER["Android widgets or browser shell"]
    DETAILS -->|adapts| RENDER
```

<details>
<summary><strong>Legend — From engine result to screen</strong></summary>

- **Facts** — the engine owns deltas, totals and contributions. Seat identity is preserved even when displayed names are identical.
- **History** — the portable model contains confirmed rows and uses compact `Δ` and `Σ` headings. An in-progress hand is excluded.
- **Details** — use the settled hand, seat names and localized game text. The common projection supplies immutable rows, finish order and contributions with `Δ:` and `Σ:` on both adapters.

</details>

The component oracle covers every contract at 3–6 seats, including signed values, identical names and both languages. [Presenter](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/RentzScoreDetails.java) · [Score components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java)

| Shared entry point | Rentz responsibility |
|---|---|
| `HomeMenuContent` and `HomeMenu` | EN/RO text, restore availability and real navigation routes. The app owns the initial profile and preferences. |
| `PlayerNameDialog` and `NameEdit` | Name validation, seat identity, save, reset and errors. |
| `ScreenViews` | Explicit picker labels and window guards, with shared widget geometry and style. |
| `GameTitleBar` | Measures the menu, title and optional control. `RentzGameHeader` supplies hand progress, subgame, localization and AutoPlay state. |
| `atf-ui-browser` | Shared Web shell and viewport. Rentz supplies content, commands and profile storage. |
| `CardFace` and `CardFaceDrawable` | Project a card only after its permitted reveal. Opponent hands and the seed remain outside presentation. |
| `HandLayoutMetrics` | Eight cards per seat, a centered single card and explicit empty-hand handling. |

Rentz owns the table, sequence, contract selector and scoring adapters. The product library keeps ATF Core, Reporting and Kit outside the APK.

The manifest uses `CardTableTheme`. Whist supplies its equivalent `AppTheme` alias. Window, routes and preferences belong to the consumer.

<a id="admiterea-bibliotecilor-de-produs"></a>

## Admitting product libraries

Admit the binary and the behavior with separate checks. Start with the coordinates in the actual Android build and the provenance of the producer.

```mermaid
flowchart LR
    accTitle: Admitting product UI dependencies
    accDescr: Provenance and compatibility must match first. JVM and APK checks qualify the consumer build, then native or web acceptance verifies the affected behavior.
    INPUT["Pinned AAR, JAR and metadata"] -->|compares| MATCH{"Identity and SDK compatible?"}
    MATCH -->|no| STOP["Reject adoption"]
    MATCH -->|yes| BUILD{"JVM and APK gates pass?"}
    BUILD -->|no| STOP
    BUILD -->|yes| PROOF["Qualify platform behavior"]
```

<details>
<summary><strong>Legend — What each gate establishes</strong></summary>

- **Identity** — compare the declared coordinates, source archives, Maven metadata and SHA-256. The Android library's `minSdk 24` is compatible with the consumer's `minSdk 26`.
- **Build** — stage the pinned source in a registered workspace and keep checks external. JVM components exercise the adapters, and APK compilation checks the actual D8 and manifest inputs.
- **Acceptance** — confirm the user interaction on the target platform with its own evidence. The library version and binary digest stay bound to the build.

</details>

[UI library provenance](../../../rentz-lab-app/ui-library/provenance.json) · [Active Gradle declarations](../../../rentz-lab-app/app/build.gradle) · [Registered workspace](../delivery/ATF_Infrastructure.md)

The active `dependencyResolutionManagement.repositories` declaration isolates the product dependency.

~~~groovy
exclusiveContent {
    forRepository { maven { url = uri('ui-library') } }
    filter { includeGroup 'ro.cardtable' }
}
~~~

Declare the dependencies in the app module after admission.

~~~groovy
implementation 'ro.cardtable:card-table-ui:0.3'
implementation 'ro.cardtable:card-table-core:0.3'
implementation 'ro.cardtable:card-table-names:0.1.0'
~~~

The [admitted repository](../../../rentz-lab-app/ui-library/README.md) retains artifacts and digests. Tests reject a dependency on the Whist engine.

<a id="rolurile-textului-de-scor"></a>

### Score typography roles

`ScoreTypography` defines common logical dimensions. Android uses `sp`. The browser adapter exports `rem` tokens from the same enum for the shared CSS.

Result actions use `ActionTypography.COMMAND` and explanations use `ActionTypography.SUPPORTING`. Components derive expected values from the shared contract and exercise 1×, 1.5× and 2× scaling.

| Boundary | Verification |
|---|---|
| Native package | Provenance identifies the admitted receipt by SHA-256. Classes must load from the declared AAR. |
| Shared Android and Web source | [Receipt parity](../../../atf-tests/src/test/java/atf/rentz/libraries/PortableUiBuildTest.java) checks the producer commit, versioned Browser receipt and common path hashes against the pinned core source archive. Negative checks mutate each input. |
| Web adapter | The [compiled check](../../../atf-ui-browser/pages/verify-shared-ui.mjs) compares AAR enum values with the TeaVM palette and confirms that shipped CSS consumes the tokens. |

Rentz owns its scoring and labels. Library updates preserve `Δ` and `Σ` in history and `Δ:` and `Σ:` on the hand result.

<a id="componente-și-acceptanță"></a>

## Choose the evidence for a UI change

| Boundary | First check | Add platform proof when |
| --- | --- | --- |
| Score roles or menu entries | Compare both adapters against the same game fixture. | The change affects what a user sees or activates. |
| Layout geometry or motion | Measure the shared layout or transition. | The requirement depends on real touch, font scale or timing. |
| Confirmed state or history | Replay the saved journal and check the restored projection. | The requirement includes Android restart or Web persistence. |

[Journal selectors](../verification/ATF_ExecutableTests.md#web-android-score-history) · [Test matrix](../verification/ATF_TestMatrix.md)

## Components and acceptance

- Use actual Rentz data to check projections, one-shot callbacks, language, names, legal commands and rejection.
- Retain lifecycle, codec and session components. Private saves remain separate from presentation.
- Compare geometry and text with the shared reference using controlled fixtures and an independent oracle. JVM callbacks and Android gestures have separate proofs.
- Add a focused native sanity after the relevant components pass. Keep the APK, logs and results in the external workspace.

The [UI backlog](../../feedback/ATF_Rentz_UI_ToDo.md) owns remaining criteria. [Offline qualification](../verification/ATF_Qualification.md) and [Android acceptance](ATF_Android.md) identify each execution and its limits.

<a id="matricea-de-afișaj"></a>

### Display matrix

| Parameter | Component selection |
|---|---|
| Usable width | 320, 360, 393, 412, 600 and 800 dp. Measure logical units separately from pixels. |
| Orientation | Portrait and landscape, including space lost to system bars. |
| Font scale | 1.0, 1.3 and 2.0. |
| Content | 3–6 seats, eight cards in hand, a full board and up to 48 hands in history. |

Use an explicit scroll mode or adaptive layout when space becomes tight. Keep all players, values and cards at readable sizes. Interactive controls keep a minimum 48 × 48 dp target under [Android accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps).

[Adaptive layouts with Views](https://developer.android.com/develop/ui/views/layout/responsive-adaptive-design-with-views) explain platform sizing. The project selects the matrix above.

<a id="componente-comune-și-oracole-rentz"></a>

## Shared components and Rentz oracles

| Shared and rule-neutral | Rentz |
|---|---|
| `HomeMenuContent`, dropdown and name editor ports | Text, preferences, names, routes and saves. |
| `SeatContent`, `PlayerSeatFrame`, `BoardLayout` | Names, active actor, score and mapping from engine seats to display seats. |
| `HandCard`, `HandFan`, `CenteredHandView` | Reveal, legal cards, passes and applying the selected command once. |
| `PlayedCardContent`, `PlayedCardsView` | Public trick and collection timing. The sequence uses its own center composition. |
| `CollectionTarget` and common animator | Detect a new trick from public events, find its winner and retain the deadline on resize. |
| Java `PlayerNames` | Exclude the human name at start and project AI names by seat. Old journals reconstruct names from the seed. Different exclusions may require saving the actual list. |

Whist owns bidding, trump and its scoring tests. Rentz tests its actual observations and commands, including eight cards per seat, blind selection, passes, sequences and scoring.

Models carry visible data. Components exercise 3–6 seats. Native acceptance records the configuration actually executed.

<a id="nume-scoruri-și-ordinea-mâinii"></a>

### Names, scores and hand order

| Contract | Oracle |
|---|---|
| Player frame | Show the full name and both score lines, including 2× text, diacritics and long negative values. |
| Opponent names | The shared picker reserves the human name at 3–6 seats. Restore preserves names and seat order. Older journals use the seed. |
| Visible hand | Sort ♠ ♥ ♣ ♦ and ascending rank. The projection preserves identity and legality. Native acceptance checks physical order and centering of the last card. |

[Hand components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/RentzTableContentTest.java)

<a id="marcajul-cărților-jucabile-în-rentz"></a>

### Legal-card highlighting in Rentz

On the human turn in the Rentz sequence, every legal card has cream fill and a gold outline. The engine observation supplies the highlighted set, including during AutoPlay. Tapping is available during manual control.

An illegal manual tap briefly colors the selected card and shows the legal alternatives. Components compare the marked set after manual and delegated moves, forced passes and turn changes.

`-RentzCardMarksOnly` checks accessible actions and captured colors for one or several legal cards, after a move and after a pass. [Geometry components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/RentzCardSpaceTest.java) · [Android runner](../../../atf-tests/tools/run-shared-ui-sanity.ps1)

<a id="schimbarea-contractului-la-masă"></a>

### Changing contracts at the table

Reserve the place for the active-seat label before fitting the table. At the same viewport and font scale, choosing a contract and playing it use the same seat rectangles.

```mermaid
flowchart LR
    accTitle: Fitting a contract into the measured table
    accDescr: Measure seat anchors once for the frame. Choice, sequence and trick receive the available center band.
    SIZE["Viewport and label height"] -->|measures once| SEATS["Fixed anchors for this frame"]
    SEATS -->|allocates remaining band| MODE{"Which presentation?"}
    MODE -->|choose| CHOICE["Contract selector"]
    MODE -->|Rentz| ROWS["Four sequence rows"]
    MODE -->|tricks| TRICK["Shared slots"]
```

<details>
<summary><strong>Legend — What changes between frames</strong></summary>

- **Measurement** — reserve the greatest height of Choose, Play and Pass at the current language and scale. On short screens reduce trick-row gaps first and keep the last row's top and height rounding separate.
- **Browser commit** — prepare the next table and its layout before exposing it. Keep seat elements by identity across compatible frames and recompute geometry on resize.
- **Header and menu** — put hand progress above the contract and keep `×2` beside it. The browser hides the shell's duplicate title and trump panel, while the history-first menu exposes the routes and conditional AutoPlay stop without executing them.

</details>

Components check geometry at controlled sizes and awards in seat order. Mocks reject overlap, a marker on the wrong actor and duplicate or foreign seats. [Geometry](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/RentzCardSpaceTest.java) · [Scoring](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) · [Mocks](../../../atf-tests/tools/test-ui-selectors.ps1)

Release acceptance compares the four-seat rectangles across contract changes, moves and restore. The focused run compares selection and first touch in Rentz and Tricks at 3, 5 and 6 seats. [Release gate](../delivery/ATF_Release.md#ordinea-calificării-android-curente) · [Focused check](ATF_Android.md#livrabile-și-limite)

<a id="decontarea-unei-secvențe-rentz"></a>

### Settling a Rentz sequence

Android shows each automatic actor before the 550 ms delay. The isolated APK log binds the frame, turn start and committed revision.

- The arrival frame retains the prior totals and shows the winner and count of unplayed cards for 1.8 s from the first render. The terminal board retains played cards and empty slots, with the legible index ending at the next overlapping card.
- The confirmed hand opens the score page. Its Next hand uses the same primary button as Start game in setup. It follows the score summary and appears before Scoring details so that the full action fits on the qualified compact profile. The return to the table preserves the revision and the compact table action of up to 220 dp.

[Lifecycle](../game/ATF_Lifecycle.md) · [Android proof](ATF_Android.md#livrabile-și-limite) · [Web playback admission](../../../atf-ui-browser/README.md#rentz-playback)

<a id="decizia-cadrului-mesei-android"></a>

## Android table frame decision

The confirmed score and the visible table have separate deadlines. Temporary presentation takes precedence over the score screen and scheduling automatic action.

```mermaid
flowchart LR
    accTitle: Table frame decision after a confirmed move
    accDescr: Arrival or collection retains the table until its deadline. A confirmed result then opens the score unless the player is reviewing the terminal table.
    STATE["Confirmed state"] -->|projects| HOLD{"Presentation active?"}
    HOLD -->|yes| TABLE["Keep table visible"]
    TABLE -->|at deadline| STATE
    HOLD -->|no| SCORE{"Show score?"}
    SCORE -->|yes| VIEW["Confirmed score"]
    SCORE -->|no| PLAY["Play or review table"]
```

<details>
<summary><strong>Legend — When the frame changes</strong></summary>

- **Presentation** — the window starts at the first visible frame and lasts 1,800 ms for Rentz arrival and 1,500 ms for trick collection. Redrawing reuses the remaining time, and presentation adds no game commands.
- **Score** — read the confirmed result used by history. Viewing the terminal table preserves its revision, and continuation is available in `DEAL_END`.
- **Action** — for an automatic turn, the visible frame precedes the delay, and delivery rechecks the frame and busy state. Table commands use a permit tied to generation and revision.

</details>

[Android activity](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/MainActivity.java) · [Presentation tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/TrickPreviewTest.java)

<a id="traseul-minim-de-calificare"></a>

## Minimum qualification path

For the isolated Android route, keep the component snapshot, APK identity and native receipt linked from the beginning.

```mermaid
flowchart LR
    accTitle: Admitting the isolated Android build
    accDescr: The registered snapshot supplies JVM tests, Lint and the isolated APK. Only an admitted build receipt can reach the device runner.
    SOURCE["Registered component snapshot"] -->|checks and assembles| GATES{"JVM, Lint and identity pass?"}
    GATES -->|no| HOLD["Retain diagnostics"]
    GATES -->|yes| RECEIPT["Isolated APK and build receipt"]
    RECEIPT -->|admits before ADB| NATIVE["Native scenario under lease"]
    NATIVE -->|retains| RAW["Evaluated comparisons and originals"]
```

<details>
<summary><strong>Legend — Read each receipt at its boundary</strong></summary>

- **Components** — use the registered external workspace and cache. Keep `:app:testDebugUnitTest` XML and evaluated comparisons captured through `-Prentz.uiEvidence`.
- **Isolated binary** — pair `:app:lintDebug` and `:app:assembleUiSanity` with the admitted package, signature, SHA-256 and source inventory. Build and runtime API compatibility have separate evidence.
- **Native** — pass `-BuildQualification` and a fresh `-RunRoot`, then acquire the device lease. The runner exercises the declared scenario and verifies its cleanup.

</details>

Compile SDK 36 and a recent JDK have different scope from Android 28 runtime API availability. [Java support and desugaring](https://developer.android.com/studio/write/java8-support) explain this boundary. Lint and native acceptance exercise the portable use.

| Receipt fields | Verified source |
|---|---|
| `status`, `appTests`, `newAuditedCases` | Gradle XML without failures or skips and the audited case inventory. |
| `apk`, `applicationId`, `apkSha256`, `apkBytes` | `assembleUiSanity` APK, binary manifest, signature and full-file digest. |
| `stage`, `sourceManifestSha256` | Registered external snapshot and the verified pre/post build inventory. |
| `assertionDirectory`, `capturedComparisons` | Comparisons recorded by the final execution, with a nonempty population. |
| `uiLibrary`, `lintErrors`, `lintWarnings` | AAR provenance and Lint results for those inputs. |

The runner uses scripted selections for a repeatable native path and verifies results by independent replay. External player decisions are checked from the actor observation and CLI. [Scope of the two paths](ATF_Android.md#livrabile-și-limite)

<a id="auditul-cititorului-extent"></a>

## Auditing the Extent viewer

Start with the run's expected population and the captured originals. The viewer audit checks access to that evidence and leaves the original source of the verdict visible.

```mermaid
flowchart LR
    accTitle: Auditing report content against retained evidence
    accDescr: Reconcile the executed methods and comparison counts, then resolve captured files and verify they remain reachable in the viewer.
    MANIFEST["Population and original captures"] -->|compares counts| CASES{"Methods and comparisons match?"}
    CASES -->|no| HOLD["Keep discrepancy for review"]
    CASES -->|yes| IMAGES{"Referenced images resolve?"}
    IMAGES -->|no| HOLD
    IMAGES -->|yes| READ["Expand steps and reach last row"]
```

<details>
<summary><strong>Legend — What the viewer check adds</strong></summary>

- **Population** — Spark groups methods by class. Count executed methods and evaluated comparisons separately and inspect the failing values when present.
- **Captures** — follow shared references back to their original PNG and verify decoding, fit and full dismissal. Expand step, assertion and body disclosures and scroll to the last row.
- **Source** — Chromium can check the report viewer offline. Device gestures and captures keep the ADB and UI Automator provenance of the original run.

</details>

| Captured scenario | What to read |
|---|---|
| Final trick and restart | The [driver](../../../atf-tests/tools/run-trick-collection-sanity.ps1) plays the last legal move. [Frame analysis](../../../atf-tests/tools/analyze-trick-collection.mjs) measures timestamps and card centers against the winner frame. |
| Compact scores and help | `-CompactScores` covers wrapping and language switching. `-HelpAwardsOnly` covers representative awards, while [JVM score components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) cover the full award matrix. |
| Restored history details | `-HistoryDetails` binds the saved profile and confirmed awards from the qualified fixture. |

The retained [Android results](ATF_Android.md#observed-android-evidence) and [Web results](../../../atf-ui-browser/README.md#observed-web-evidence) identify the source, layer and population behind each verdict.

<a id="realizări-și-profil-local"></a>

## Achievements and local profile

The local profile and the accepted hand journal determine what progress appears after a settlement. Android separates Achievements and Training. The browser presents the same rules through its combined catalog.

The guide covers profile persistence, manual and delegated evidence, duplicate credit, filters and the notice shown after a successful checkpoint. [Achievements and local profile](ATF_AchievementsProfile.md)

<a id="clasamentul-final"></a>

## Final standings

- At `MATCH_END`, the result lists name, place and confirmed total before the last hand details.
- Sort numerically in descending order. Equal totals share a place and preserve seat order. Skip the corresponding number of subsequent places.
- Standings are projected from the totals. Confirmed history and seat order stay stable across resume.

[Standings components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) cover ties, negative scores and four table sizes. The [UI backlog](../../feedback/ATF_Rentz_UI_ToDo.md#p1--geometrie-secvențe-și-scor) tracks full-session and layout checks beyond the three-hand release path.

<a id="istoricul-adaptiv-rentz"></a>

## Adaptive Rentz history

The grid measures widths, aligns subcolumns and keeps a fixed hand column with hand, contract, chooser and ×2 marker. The score columns use **Δ** and **Σ**. The header stays fixed when a full first row fits.

| Owner | Contract |
|---|---|
| Shared library | `ScoreTableView` and `ScoreHistoryView` own Android rendering, column measurement and synchronized scrolling. |
| Rentz | `RentzScoreContent` projects `ScoreTableContent` and `HistoryContent` with Rentz text and scoring. |
| Adapters | Android retains IDs and the hand callback. Web adapts the portable models to the shared renderer. |
| Qualification | Android checks the loaded AAR. ATF compares portable-source hashes from Android and Web receipts. |

Measure the confirmed history against the current window and font. The height decision selects the vertical scroll container; the width decision governs synchronized horizontal scroll.

```mermaid
flowchart LR
    accTitle: Selecting the history scroll layout
    accDescr: An empty history shows a message. If the first row fits, keep the heading and legend outside the row scroll. Otherwise place them inside the dialog scroll.
    INPUT["Confirmed history and measured window"] -->|counts rows| ROWS{"Any confirmed rows?"}
    ROWS -->|no| EMPTY["Show empty history"]
    ROWS -->|yes| FIT{"First full row fits?"}
    FIT -->|yes| PIN["Pin heading and legend"]
    FIT -->|no| SCROLL["Scroll the whole dialog"]
```

<details>
<summary><strong>Legend — What stays visible while scrolling</strong></summary>

- **Width** — measure text with the active font and allow the hand label to wrap. The fixed hand column uses at most 40% of the Android grid, and the score header moves horizontally with the scores.
- **Height** — use one vertical viewport for scores and hand descriptions when the first row fits below the header and legend. A short window scrolls the whole dialog so that the last row remains reachable.
- **Evidence** — component checks replay up to 48 hands and audit values by seat. The native history matrix exercises both scroll axes, the last row and resizing the open dialog.

</details>

- Components measure both dimensions and replay 48 confirmed hands for six seats. The engine supplies points and an independent oracle sums deltas. [History components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/)
- Shared geometry and style stay neutral. Rentz owns the score model, categories, legend and accessible descriptions.
- `-HistoryOnly` reads `historyFixture` and `historyFixtureSha256` from the receipt. The native run scrolls both axes and checks revision and totals after returning. [Android launcher](../../../atf-tests/tools/run-shared-ui-sanity.ps1)
- `-HistoryMatrix` adds 720 × 1280 and 720 × 740 at 360 dpi, 1.5× text and EN. API 28 checks the last score group, hand 48, the legend and resizing the open dialog.
- See the [grid guide](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md) for precise invariants and test traps.

<a id="detaliul-unei-mâini"></a>

### Hand details

| Responsibility | Contract |
|---|---|
| Engine | Confirms deltas, totals, contributions and finish order. Q♦ counts in both categories in Totals. |
| Journal | Stores commands and the original profile. Replay rebuilds the public result for compatible journals. |
| UI | Tap the underlined hand label. Rentz uses the engine's finish order and explains the last-place award. |
| Evidence | Components derive contributions from observed cards. Native sanity opens a doubled trick hand and a Rentz hand from a restored log. |

Help uses the active profile's awards for 3–6 players, including alternate profiles. Native checks compare help and zero awards after restore in both languages.

[History grid and details](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md)

<a id="spațiul-dintre-chenare"></a>

### Space between seats

| Part | Responsibility |
|---|---|
| Shared table | Tricks use `TableGeometry.BoardSpec`, `PlayedCardsView` and `TableSeatLayout`. Rentz measures frames and reserves its sequence separately. |
| Sequences | Keep the four rows between the same seat anchors as subgame selection. Fit the grid into the available height. |
| Sequence cards | Center rows across the free band. At four seats the band uses 23 extra pixels without moving anchors. Center the empty dot and unplayed opening rank; played cards keep rank and suit in their physical corner. |
| Sequence turns | Shade legal cards and show each automatic seat before the 550 ms delay. Forced pass follows the same timing. The [lifecycle contract](../game/ATF_Lifecycle.md) defines frame, worker, checkpoint and cancellation. |

- The [geometry test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/RentzCardSpaceTest.java) checks shared anchors, seating, card order, centering and non-overlap for 3–6 seats.
- Android and Web verify the common centered anchor for empty markers and opening ranks Q/J/10/9. Device acceptance verifies native pixels separately.
- Web components check the same rule through DOM classes on compact windows.
- The [adoption test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/libraries/CardUiAdoptionTest.java) identifies the shared Android AAR.
- [UI feedback](../../feedback/ATF_Rentz_UI_ToDo.md) owns remaining device rendering checks.

<a id="antetul-mesei-și-autoplay"></a>

### Table header and AutoPlay

`RentzGameHeader` projects progress, subgame and accessibility text into `GameTitleBar`. The shared widget resolves the title and checkbox from actual width and keeps a 48 dp target. The activity owns state, frame validation and cancellation.

- Components check EN/RO text and checkbox state, including hiding after settlement. An inactive control cannot start AutoPlay on a blocked turn. An active control can stop it while AI works.
- Adoption checks `GameTitleBar` bytes in the pinned AAR. The producer owns measuring and touch-target tests.
- Web declares `--whist-menu-touch: 48px` and `--whist-title-gap: 8px`. The adapter and compiled engine checks reject their absence.
- `RentzCardSpaceTest` uses shared profiles of 320×599, 360×740, 393×800 at 2× font and 600×1140 alongside Rentz profiles. It compares seat anchors and the center band at 3–6 seats.

[Header adapter](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/chrome/RentzGameHeader.java) · [Header components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/chrome/RentzGameHeaderComponentTest.java) · [Shared header check](https://github.com/crististefanita/whist/blob/main/whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java)

<a id="de-la-ultima-levată-la-următorul-sub-joc"></a>

### From the last trick to the next subgame

In the consecutive-subgame route, the oracle starts at the confirmed hand and requires evidence that the immediately following hand has started.

```mermaid
flowchart LR
    accTitle: Confirming the next hand after a single tap
    accDescr: After a single tap, only the game route with a higher revision and the immediately following hand is accepted. Resolve the chooser before admitting PLAY.
    END["DEAL_END"] -->|tap once| READ["Read actor state"]
    READ -->|checks| FRESH{"Correct revision and hand?"}
    FRESH -->|no| FAIL["Refuse with diagnosis"]
    FRESH -->|yes| PHASE{"PLAY phase?"}
    PHASE -->|yes| ACCEPT["Confirm hand"]
    PHASE -->|no| CHOOSE{"CHOOSE within budget?"}
    CHOOSE -->|yes, resolve choice| READ
    CHOOSE -->|no| FAIL
```

<details>
<summary><strong>Legend — What the continuation oracle accepts</strong></summary>

- **Input** — `Start-RentzNextDeal` requires `DEAL_END`. After a single continuation tap it waits for `GAME`, a non-busy actor, a strictly higher revision and a hand number increment of one.
- **Choice** — the runner uses the selector for a human actor and rereads the projection for an automatic actor. Each iteration must advance the revision, and the choice limit stops a stalled scenario.
- **Evidence** — Android verifies the change through visible controls. Independent replay checks the journal and score, while offline tests inject stalled actors, stale revisions and wrong hand numbers.

</details>

<details>
<summary><strong>Collection and restoration details</strong></summary>

- The first table frame starts 1,000 ms of visible cards and 500 ms of collection and fade. A cold restore at the exact trick boundary permits one visual replay. Animation adds no journal commands.
- A settled checkpoint opens directly. The renderer checks the absolute deadline and removes expired cards before building the score page.
- With hardware acceleration and default animation scale, Android schedules movement, shrink and fade in the same 1,500 ms window. Cards arrive before fading. The software path uses the shared animator.

</details>

- After collection, hand score shows contract, multiplier, **Δ:** and **Σ:** from the same result as history. It uses three regular-weight columns. Score details includes contributions and final standings, and Next hand waits for a deliberate action.
- During normal selection after reveal, the AI suggestion uses legal options, profile and difficulty. Blind selection omits the suggestion. Advice leaves confirmation to the player.
- Distinguish the exact component deadline from observed emulator timing. Extent retains measurements outside tolerance.

<a id="adaptarea-secvenței-și-a-scorului-în-browser"></a>

### Browser sequence and score adaptation

The shared seat anchors define the available center band. The adapter measures the visible table and prepares a replacement while leaving the old frame available.

```mermaid
flowchart LR
    accTitle: Laying out the next browser frame before exposing it
    accDescr: Common seat placement precedes Rentz sequence measurement. Trick layouts keep their common slots, and prepared frames are excluded from visible geometry checks.
    MEASURE["Client size and actor clearance"] -->|places seats| KIND{"Rentz sequence?"}
    KIND -->|yes| BAND["Fit four rows in free band"]
    KIND -->|no| SLOTS["Use shared trick slots"]
    BAND -->|refits after placement| FRAME["Expose updated table"]
    SLOTS -->|provides geometry| FRAME
```

<details>
<summary><strong>Legend — What stays stable across a resize</strong></summary>

- **Measurement** — read `clientWidth/clientHeight` before scene scaling. Empty command groups take no layout space and `data-preparing` trees stay outside geometry observations.
- **Sequence** — the Rentz adapter reapplies the measured band after common placement and on resize. The legal highlight keeps the same engine-selected cards when AutoPlay disables taps.
- **Tricks** — four seats use the shared cross and other supported tables use the exported rows. Animated copies travel from the original card rectangles to the winner's seat.

</details>

[Live browser adapter](../../../atf-ui-browser/pages/web/rentz-ui.mjs) · [Shared UI controls](../../../atf-ui-browser/pages/verify-shared-ui.mjs)

| Area | Adaptation | Verification |
|---|---|---|
| Legal hint | Mark the sequence with a DOM attribute. | Check the outline with and without AutoPlay, including older mobile Chrome. |
| Mobile browser | Use visible height, including when the address bar is shown. | Viewport mocks and offline Chrome on a device. |
| Page updates | One content revision identifies imports, worker, styles and font. | Cached page, score-only change, missing dependency and published bytes. |
| Score | Compile `RentzScoreContent` and `RentzText` in both adapters. The legend defines Δ for hand points and Σ for total. | Compare native and Web rows by subgame, language and normal or blind choice. |
| Result presentation | Reuse the grid and `ScoreGridStyle`, including Player/Δ:/Σ: weights and regular text. Open contributions on request. | 3–6 seats, EN/RO and signed values. |
| Tricks | Each card has a playback frame. `TrickCollectionMotion` defines visible state and collection. | Show all faces before collection. Check the score transition after collection, including reduced motion. |
| Restore | Preserve confirmed rows and contract identity. | Rentz and another contract, with history before and after reload. |
| Menu | `RentzGameMenu` supplies shared entries. The Web adapter resolves each route against the current projection. | Check score and history availability, conditional stop and valid EN/RO callbacks. |
| AutoPlay | `TurnPacing` supplies cadence. DOM scheduling and Android lifecycle keep separate owners. | Stop, pause, revision and delayed delivery with components and a controlled clock. |

[MCP acceptance path](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp)

The test JAR covers viewport, hand feedback, menu and card-face proportions. `verify-shared-ui.mjs` compares actual placement with the AAR reference. `verify-shared-automation.mjs` controls the shared scheduler's clock.

History fixtures cover widths from 280 to 600, short and tall windows and text from 1× to 2×. They check signed numbers, the last seat and the last hand in the scrollable area. Native glyphs, gestures and extreme windows need platform observations.

<a id="antetele-istoricului"></a>

## History headings

History uses `Δ` and `Σ` without colons. The hand result and table use `Δ:` and `Σ:`. Both adapters receive the same score values, seat order and legend from the compiled projection.

<a id="spațiul-deasupra-jucătorului"></a>

## Space above a player frame

| Layer | Responsibility |
|---|---|
| Android | `PlayerSeatView` includes the actor label in measured seat height. |
| Shared Web shell | Measures the external marker and supplies `actorClearance`. |
| Rentz adapter | `RentzPageLayout` removes that reserve from the sequence band while retaining the shared anchors. |
| Components | Compare profiles with and without the reserve and reject overlap. |

<a id="acțiunile-scorului"></a>

## Score actions

Result actions use shared 24/21 unit roles, 50% larger than the base 16/14 roles. Android uses `ScreenViews.scoreActionButton`, and Web consumes the exported tokens.

- Wrap long labels, expand to content and retain a 48-unit tap target. Keep the full page scrollable.
- Numeric table cells and generic dialogs retain their roles. Rentz owns profile, rules and callbacks.
- Compare test-JAR roles with the actual AAR. Exercise EN/RO, short windows, increased text and the last action. Native glyphs have their own acceptance.

<a id="meniul-și-aspectul-istoricului"></a>

## Menu and history appearance

The menu's labels and order come from `RentzGameMenu`. The active projection supplies the data required by each callback.

```mermaid
flowchart LR
    accTitle: Resolving history and score actions
    accDescr: History opens from the current match even before settlement. Live totals and settled hand details use distinct projections.
    ACTION["Requested score view"] -->|selects| ROOT{"History requested?"}
    ROOT -->|yes| HISTORY["Show confirmed rows or empty history"]
    ROOT -->|no| LIVE{"Current total requested?"}
    LIVE -->|yes| TOTAL["Read live totals by seat"]
    LIVE -->|no| DETAIL["Use confirmed hand details"]
```

<details>
<summary><strong>Legend — Which data each route reads</strong></summary>

- **History** — show confirmed hands in order or an explicit empty history. Keep compact `Δ` and `Σ` in the same player group.
- **Live totals** — read the active match's running totals. Hand details use a separate confirmed result with the exact contributions and `Δ:` and `Σ:` labels.
- **Menu** — the shared shell opens and dismisses the menu, and the adapter invokes one local callback. The stop action appears only while AutoPlay is available to stop.

</details>

Components open the initially closed menu, verify the panel fit and exercise every route at 280/414/760 px with root text at 16/24 px.

| Action | Availability |
|---|---|
| Score history | First action, including before the first confirmed hand. |
| Score sheet | Shows the running total for each seat. |
| Stop AutoPlay | Appears when enabled, after score and before the profile. |
| Your name | Edits the local display name. |
| High scores | Persistent local finished-match results ordered by final score. |
| Main menu | Always the last route. |

- Opening the name dialog suspends the controller and invalidates earlier AI callbacks. Saving edits the profile; closing resumes the same session.
- `HistoryAppearance.REGULAR_GROUPS` uses regular text and the shared two-unit separator `#71846c`. Android widgets and Web CSS use the shared values.
- The separator keeps each player's Δ and Σ together. Rentz defines values and awards.
- Android admits `card-table-ui:0.3` with `card-table-core:0.3`. Browser 0.6 has its own test JAR and provenance. The consumer uses those contracts through its adapters.
- Components compare the Android plan, measured Chromium style, history model and binary provenance. Android raster, focus and gestures require native acceptance.
