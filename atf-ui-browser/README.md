# Rentz browser adapter

## At a glance

GitHub Pages runs Rentz in a local worker. The shared shell sends revision-bound actions; the adapter returns a public projection and a separate local persistence record.

[Adapter evidence index](../docs/rentz/adapters/README.md#rag-evidence) · [Retained local and Pages results](#observed-web-evidence)

```mermaid
flowchart LR
    accTitle: Processing a revision-bound page command locally
    accDescr: The shell sends an action to the worker. The shared session rejects stale revisions, and accepted commands run through the same Rentz engine used by Android.
    UI["Shell action and revision"] -->|posts with request ID| WORK["Worker and RentzPage"]
    WORK -->|calls BrowserSession| CURRENT{"Revision current?"}
    CURRENT -->|no| STALE["409 and state refresh"]
    CURRENT -->|yes| ENGINE["GameSession"]
    ENGINE -->|projects outcome| RESULT["Public frame and local checkpoint"]
```

<details>
<summary><strong>Legend — Which part owns the command</strong></summary>

- **Transport** — `localTransport` correlates worker replies by request ID. It uses Web Locks for the local profile key when available.
- **Command** — `BrowserSession` checks the revision for mutations. The shell asks for fresh state on `409` or `500`, and reports invalid input on `400`.
- **Projection** — the shell receives the human hand and public observations. The private command journal is a separate worker field used for local persistence.

</details>

[Local transport](pages/web/local-transport.mjs) · [TeaVM entry point](pages/src/main/java/ro/cardtable/browser/RentzPage.java)

<a id="browser-resumption"></a>

### Local storage and resumption

`localStorage` keeps the name, achievement progress, checkpoint and local rankings under `rentzlab:pages:profile:v1`. Playback and arrival are transient, so resuming a finished hand uses its confirmed score directly.

```mermaid
flowchart LR
    accTitle: Resuming a game stored in the browser
    accDescr: An absent checkpoint opens the menu. A stored checkpoint must replay successfully. If storage is unavailable, the transport can continue with its in-memory copy.
    LOAD["Read local profile"] -->|supplies checkpoint| EXISTS{"Saved game present?"}
    EXISTS -->|no| MENU["Open without a match"]
    EXISTS -->|yes| VALID{"Codec and replay pass?"}
    VALID -->|no| ERROR["Show saved-game error"]
    VALID -->|yes| RESUME["Show reconstructed state"]
```

<details>
<summary><strong>Legend — What resumption can recover</strong></summary>

- **Format** — `rentz-browser-v1` stores the seed, rules, opponents and accepted commands, with a bound of one million characters and 5,000 commands on read. Android uses its own JSON codec.
- **Refusal** — an incompatible saved match is cleared from the worker state and reported as `savedGameError`. A successful transport reply can persist that cleared checkpoint.
- **Storage** — after storage access fails, the page uses its in-memory profile and reports `storageError`. Automatic reload recovery depends on a successful write to local storage.

</details>

[Checkpoint codec](src/main/java/ro/rentzlab/browser/RentzCheckpoint.java) · [Transport controls](pages/verify-rentz-transport.mjs)

### Published resources

The Pages build packages the compiled engine, shared shell and local adapters as a single asset graph.

```mermaid
flowchart LR
    accTitle: Packaging a coherent browser edition
    accDescr: A fresh graph with all dependencies receives one content revision. The manifest binds the rewritten assets to their byte digests.
    INPUT["Fresh compiled files"] -->|checks references| GRAPH{"Graph complete and fresh?"}
    GRAPH -->|no| STOP["Fail the build"]
    GRAPH -->|yes| REV["Assign one content revision"]
    REV -->|rewrites and hashes| OUT["Versioned assets and manifest"]
    OUT -->|rereads bytes| CHECK["Verify packaged graph"]
```

<details>
<summary><strong>Legend — Why a warm cache still loads one edition</strong></summary>

- **Producer** — the current and versioned Browser 0.6 receipts pin the runtime and tests to producer inputs. The build rejects missing dependencies or changed integration anchors.
- **Revision** — stamp local module imports, the worker, styles and font with the same `build` query. The revision is derived from the sorted names and hashes before URL rewriting.
- **Integrity** — `asset-revision.json` records SHA-256 of the rewritten bytes. Verify all files plus the shared suit font and license before deployment.

</details>

[Versioned browser receipt](lib/browser-build-0.6.json) · [Packaging](pages/package-assets.mjs) · [Bundle controls](pages/verify-pages-assets.mjs)

### Reuse native presentation

`RentzCardSpace.profile` binds both adapters to the same neutral components. Changing the contract leaves the played card's shape and scale intact.

| Shared responsibility | Rentz use | Verification |
|---|---|---|
| Seats and tricks | `TableGeometry.BoardSpec`, `TableSizing` and `PlayedCardMetrics` define geometry. `boardProfile` supplies explicit slots to the renderer. | The AAR and compiled web engine produce the same rectangles and slots for 3–6 seats. |
| Faces and highlights | `CardFaceMetrics`, `HandLayoutMetrics`, `PlayedCardStyle` and `CardHighlight`. | The test JAR typography fixture is compared with the AAR. The real `placePlayed` function receives a mock DOM. |
| Score and history | `RentzScoreContent` projects confirmed values once. `RentzScoreLayout` selects the Player, Δ: and Σ: roles from `ScoreGridStyle`. The browser passes the projection directly to the shared renderer. | Both adapters produce the same rows, totals, labels and multipliers. Contradictory representations are rejected. |
| Menu | `RentzGameMenu` specializes `TableMenuContent`. The web adapter filters unavailable routes from the same projection. Shared `table-menu` and `profile` modules own callbacks and dismissal. | Check score availability after hand confirmation, direct history, conditional stop and the browser's profile and leaderboard routes. |
| Automatic play | `TurnPacing` supplies the cadence. `auto-game` schedules browser turns. The Android controller owns revisions and lifecycle. | A controlled clock verifies stop, pause, resume and arrival at the score. A delayed native callback cannot change another screen. |
| Rentz sequence | The adapter requests the free card band and disables per-seat placement. Empty slot dots and unplayed opening ranks are centered in the visible index. Played ranks and suits stay in the index corner as in the APK. | Shared anchors stay fixed. Android and DOM/CSS check the same alignment rule for 3–6 seats. |
| Achievements dialog | Expanded details scroll within the browser dialog while its header, pagination and close action remain inside. The APK uses the shared scrollable list and detail view. | Components verify CSS and DOM classes. A browser preview checks that expanded details leave the controls visible. |

All seven trick-taking subgames use the same face size at a given viewport and font scale. Seat count changes slot placement. On very short Android windows, the adapter fits cards to the measured height. [Native integration](../docs/rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser)

The browser compiles the portable vocabulary in `RentzText` independently of Android classes, while `RentzUiText` adapts it to native dialogs. History shares the palette and separator. Simulated measurements cover compact and tall windows and increased font size, and platform qualification covers rasterization and gestures.

<a id="rentz-playback"></a>

### Visible sequence of a Rentz hand

The adapter admits the full Rentz playback batch before rendering its first frame. That check applies to presentation after the engine has accepted the move and the transport has processed the checkpoint.

```mermaid
flowchart LR
    accTitle: Admission and playback of Rentz sequence frames
    accDescr: Validate every public frame before rendering. Then show one committed card at a time and hold the final sequence before the confirmed score.
    BATCH["Public before-and-after frames"] -->|validates every frame| CHECK{"Batch valid?"}
    CHECK -->|no| REJECT["Reject before playback"]
    CHECK -->|yes| DRAW["Render one card at a time"]
    DRAW -->|checks finish| FINISH{"Arrival present?"}
    FINISH -->|no| NEXT["Show current match"]
    FINISH -->|yes| SCORE["Hold 1.8 s, then show score"]
```

<details>
<summary><strong>Legend — What one frame may change</strong></summary>

- **Validation** — require the correct active seat and one distinct new public card. The human move removes the same card from the visible hand, an opponent move preserves it, and private hand collections are rejected.
- **Playback** — the shared feedback raises the chosen card first. For automatic turns, show the actor before waiting 550 ms and applying the next frame.
- **Arrival** — retain the final sequence and previous totals while showing the winner and unplayed-card count. The AutoPlay marker remains visible and disabled until the score.

</details>

Legal-card highlights come from the engine and stay visible during AutoPlay, when taps are disabled. The sequence uses the free band between fixed anchors at 3–6 seats. It measures `clientWidth/clientHeight` before scene scaling. [DOM adapter](pages/web/rentz-ui.mjs) · [Playback controls](pages/verify-rentz-ui.mjs) · [Native integration](../docs/rentz/adapters/ATF_UiIntegration.md#decontarea-unei-secvențe-rentz)

## APK compatibility contract

- The web adapter delegates game rules to the common engine.
- Tests compile the same `game-core` and `GameSession` sources used by the APK and exercise the browser layer at its public boundary.
- The browser `PlayerNames` source is specific to TeaVM. It substitutes Unicode calls unavailable in that runtime. Its test compares results directly with the APK name library.
- This substitution is restricted to the browser build.

### Shared scoring and standings

```mermaid
flowchart LR
    accTitle: Which score projection reaches the browser?
    accDescr: The engine supplies confirmed scores. A settlement requires matching canonical values and labels, while history preserves each hand and its pair of values per seat.
    CONFIRMED["Confirmed engine values"] -->|selects| VIEW{"Which view?"}
    VIEW -->|settlement| MATCH{"Three columns match?"}
    MATCH -->|yes| SCORE["Render confirmed score"]
    MATCH -->|no| REFUSE["Reject projection"]
    VIEW -->|history| GRID["Render each hand"]
```

<details>
<summary><strong>Legend — Which score projection reaches the browser?</strong></summary>

- **Settlement.** For 3–6 seats, require one row of confirmed pairs and agree on every player label, delta and total. The compact table renders Player, Δ: and Σ: in regular text with the legend below. Exact contributions stay in the details.
- **History.** A hand has a Δ and Σ pair per seat, without punctuation on the headings. The adapter displays hand and subgame labels and passes the confirmed values to the shared renderer.
- **Engine.** `ScoreSettlement` owns finish order for Rentz and seat order for the other contracts. `ScoreStandings` owns the competitive tie-break. Adapter checks compare the engine values at 3–6 seats and verify the single zero award in the current Rentz profile.

</details>

[Web score adapter](pages/web/rentz-score.mjs) · [Score action checks](pages/verify-score-actions.mjs) · [Android history contract](../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md)

### Shared trick animation

`RentzTable` projects one `PlayStep` per accepted trick card, including the player's own. All seven trick-taking contracts use the same renderer.

```mermaid
flowchart LR
    accTitle: Completing a trick before advancing the table
    accDescr: A full trick remains visible for 1,000 ms and then moves to the winner for 500 ms. Only after collection can the next trick or confirmed score appear.
    CARD["Actor and accepted card"] -->|plays| TRICK{"Trick complete?"}
    TRICK -->|no| CARD
    TRICK -->|yes| HOLD["Keep faces visible for 1,000 ms"]
    HOLD -->|collects for 500 ms| COLLECT["Move toward winner"]
    COLLECT -->|finishes| NEXT["Next trick or confirmed score"]
```

<details>
<summary><strong>Legend — What the renderer waits for</strong></summary>

- **Cadence** — a manual play is immediate. Automated moves use the delay from `TurnPacing`, and the collection window comes from `TrickCollectionMotion`.
- **Collection** — the shared renderer starts from each card rectangle and targets the winner's seat. Reduced motion still completes the collection stage before the score.
- **Evidence** — controlled clocks cover the projected card order, winner and exact transitions at 3–6 seats. A browser run checks the visible cards and the score in the built page.

</details>

| Layer | What to check | Evidence |
|---|---|---|
| JVM adapter | Run the compiled Java endpoint and shared session at 3–6 seats. Check revision, legal actions, achievements and restore. | Component comparisons and the common viewport contract. |
| Native reference | Compare normalized names and the measured table, motion and typography with the pinned Android artifacts. | Java name parity and the AAR-derived metrics and presentation fixtures. |
| Compiled Pages | Run the generated TeaVM engine and the shipped renderer. Verify legal highlights, frame rejection, persistence and packaging. | Node DOM and clock mocks plus Chromium component checks for menu, history and score controls. |
| Browser acceptance | Use real page controls, finish both contract types and reload. | Original captures and checkpoints from the exact built page and browser. |
| Android acceptance | Verify installation, restart, native fonts and insets, gestures and hardware motion separately. | Device receipt for the APK and observed configuration. |

<a id="compilare-și-verificări-locale"></a>

## Local build and verification

The build requires PowerShell 7, JDK 21, Maven and Node.js 24. Generated classes, caches and pages belong in a directory outside the checkout.

```powershell
$env:RENTZ_WORK_ROOT = '<external-rentz-artifacts>'
$components = Join-Path $env:RENTZ_WORK_ROOT 'browser-components'
$pages = Join-Path $env:RENTZ_WORK_ROOT 'browser-pages'
.\atf-ui-browser\Test-RentzBrowserComponents.ps1 -WorkRoot $components
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $pages
```

```mermaid
flowchart LR
    accTitle: Which checks admit a packaged Pages build?
    accDescr: Validate the JVM adapter and pinned inputs, compile the TeaVM engine and exercise the delivered renderer before stamping and checking the asset graph.
    INPUT["Pinned inputs and JVM"] -->|compile| ENGINE["TeaVM engine"]
    ENGINE -->|exercises| BEHAVIOR{"Delivery checks pass?"}
    BEHAVIOR -->|yes| PACKAGE["Stamp and verify package"]
    BEHAVIOR -->|no| HOLD["Stop the build"]
```

<details>
<summary><strong>Legend — Which checks admit a packaged Pages build?</strong></summary>

- **Inputs.** The component runner checks the endpoint, shared session and viewport using the pinned runtime and tests. The Pages builder also compares names and presentation with the pinned Android artifacts.
- **Behavior.** Node checks the compiled engine, transport and delivered renderer. Chromium checks menu, history and score actions against the built page.
- **Package.** Version the assets and reread the packaged graph, verifying menu assets and UI anchors for the stamped edition.

</details>

The retained Pages log for `3a1202bcc26cd2dbcbc1` recorded 16 playback cases, 24 measured collection cases, 56 complete trick hands and 356 collections. It also recorded two transport reply checks, 96 Chromium menu and history cases, and 19 score-action profiles. These counts describe the local build. [Pages builder](Build-RentzPages.ps1) · [Retained results](#observed-web-evidence)

<a id="acceptanța-web-prin-browser-mcp"></a>

### Web acceptance through the MCP browser

Use the built web page and public controls for end-to-end acceptance. Record which edition or preview produced the evidence.

```mermaid
flowchart LR
    accTitle: Qualifying a mixed-contract browser run
    accDescr: Confirm a Rentz hand and continue until another contract is confirmed. Reread the history after reloading the same browser origin.
    RENTZ["Finish Rentz and check score"] -->|starts next hand| HAND{"Distinct contract confirmed?"}
    HAND -->|no| NEXT["Continue using the controls"]
    NEXT -->|checks next score| HAND
    HAND -->|yes| RESTORE{"History matches after reload?"}
    RESTORE -->|no| FAIL["Keep failing evidence"]
    RESTORE -->|yes| PASS["Record qualified browser scope"]
```

<details>
<summary><strong>Legend — What the browser proof covers</strong></summary>

- **Run** — use a four-seat Hard game. The AI can choose Rentz again and a legitimate repeat does not complete the mixed-contract condition.
- **Restore** — compare hand identity, `Δ:` and `Σ:` in the result and all confirmed history rows across reload. Measure deposited cards in the visible table and exclude preparation DOM.
- **Evidence** — preserve original checkpoint and image bytes and publish their evaluated comparisons. Record local, public and mobile runs with their own identities.

</details>

The [reusable flow](tests/rentz-web-flow.mjs) receives the MCP tab and a callback that writes the original JPEG and checkpoint to the external run directory. It drives public controls. The session supplies the deals, scores and outcomes.

| Step | Check |
|---|---|
| `achievements()` before `start()` | Open the catalog through the real menu. Expand one achievement's criteria and verify progress, dialog scrolling and next-page navigation. Close the dialog. Save each observation as a checkpoint for Extent. |
| `start()` | Set four seats and Hard, reveal the cards and select Rentz from the dropdown. |
| `waitForScore()` → `score(1)` | Wait for the actual finish. Check 300/200/100/0 awards, Δ:/Σ: pairs and details. Each wait is capped at 40 seconds. |
| `next()` → `waitForScore()` → `score(n)` | Complete the next subgame. Check identity and cumulative score. Continue until the history includes a subgame distinct from Rentz. |
| `history()` → `restore()` | Compare all rows, names and the legend before and after reloading. |
| `geometry(title)` | Measure the visible DOM with played cards. Require four rows, four seats, a visible checkbox and no overlap with seat boxes. |

A different chooser may legitimately select Rentz again. Continue using the public controls until a second subgame appears. A legal repeat alone leaves the mixed scenario unqualified.

Components cover extended numeric checks, rejection cases and the 3–6 seat matrix, with the mock DOM exercising the renderer from the JAR. The compiled engine plays two consecutive hands and checks history after restore. The build stores the comparisons it actually evaluated in `component-comparisons` for reporting.

The [Extent publisher](tests/atf/rentz/browser/reporting/RentzWebAcceptanceReport.java) consumes comparisons and checkpoints.

- It uses the Reporting library declared by the qualified checkout.
- It retains original JPEG/PNG files. For the library's PNG contract it re-encodes only the decoded pixels, without visual correction.
- It distinguishes the local candidate, public page, offline mobile browser and APK qualification.

## Start locally

Use the launcher with an external build directory.

```powershell
$env:RENTZ_WORK_ROOT = '<external-rentz-artifacts>'
$local = Join-Path $env:RENTZ_WORK_ROOT 'browser-local'
.\atf-ui-browser\Start-RentzBrowser.ps1 -WorkRoot $local
```

## Publication

The [Pages workflow](../.github/workflows/rentz-pages.yml) runs for matching changes on `main`. It qualifies the JVM and the compiled browser package before uploading the static artifact and deploying it.

The [main README](../README.md) links to the public game. Keep anonymous checks of the public URL and evidence from a local build or preview tied to their own editions.

<a id="observed-web-evidence"></a>

## Retained Web results

The build's compiled-engine and Chromium checks, the deployed asset receipt and a public restart answer different questions. Select the evidence by the claim being made.

```mermaid
flowchart LR
    accTitle: Choosing evidence for browser behavior
    accDescr: Component results cover the compiled candidate. Published availability takes deployment evidence, and a public resume claim takes a browser interaction.
    CLAIM["What are we claiming?"] -->|compiled behavior| LOCAL["Read local build and component evidence"]
    CLAIM -->|public availability| DEPLOY["Read deployed revision"]
    CLAIM -->|public resume| RESUME["Compare before and after reload"]
```

<details>
<summary><strong>Legend — How to keep runs comparable</strong></summary>

- **Local** — retain the exact build revision, component counts and executed browser profiles. The compiled simulation and Chromium component checks each describe their own population.
- **Deploy** — bind the public manifest to the deployed commit and asset revision. Use the actual served HTML and manifest when checking release of the package.
- **Resume** — compare the contract, hand, visible cards and totals on the same origin after **Continue game**. A complete mixed-contract run needs both finished contracts and confirmed history.

</details>

| Recorded evidence | Result | Scope |
|---|---|---|
| Live-source local build, 9 Dec 2026 | Revision `3a1202bcc26cd2dbcbc1`, 10,173 JVM comparisons, 51 viewport cases, 875 compiled-engine comparisons | Compiled adapter and package checks, including 56 completed trick hands, 96 Chromium menu/history cases and 19 score-action profiles. Counts belong to separate suites. |
| Public Pages deployment, 9 Dec 2026 | Revision `d39c652476e5f0d2e199` with 25 manifest entries and HTTP 200 | Published package from commit `cfa0f1f`. [GitHub Pages workflow](https://github.com/crististefanita/rentz/actions/runs/48189677266) |
| Public saved-game resume, 9 Dec 2026 | Hand 2/32, Tricks, same own hand, played cards and running totals | One existing four-seat game reopened through the public UI before and after reload. |

## Sources

- [Rentz game rules and engine architecture](../rentz-lab-app/game-core/README.md)
- [Shared Card Table Browser 0.6 JAR](lib/atf-ui-browser-0.6.jar) · [checksum](lib/atf-ui-browser-0.6.jar.sha256)
- [Shared 0.6 component test JAR](lib/atf-ui-browser-0.6-tests.jar) · [checksum](lib/atf-ui-browser-0.6-tests.jar.sha256)
- [Versioned 0.6 receipt](lib/browser-build-0.6.json)

### Shared score text and continuity

- Web score text applies the common 1.5 scale once. The adapter explicitly selects the calculation dialog role. Rentz supplies the rules and values.
- The test JAR also ships `shared-presentation.test.mjs` for the real constructor, AI/player order, collection and typography in Chromium. Rentz retains independent expectations for the seven trick-taking contracts and the sequence.
- The Pages build extracts and verifies all contracts from the same list. Playback exports come from the pinned JAR. A missing file stops qualification before the adapter runs.
- Portable contracts and DOM comparisons have their own scope. Android pixel acceptance requires native checks. Updating the browser JAR leaves the Android artifact intact.

## Score actions

Result actions use the shared 24/21 logical-unit roles, 50% larger than the 16/14 base roles. Android uses `ScreenViews.scoreActionButton`. Web consumes the same library tokens.

- Long labels wrap. Height follows content with a minimum 48-unit touch target. The full page remains scrollable.
- Table numbers, points and generic dialogs retain their own roles. The game owns its profile, rules and callbacks.
- Tests use the shared test JAR and compare its roles with the actual AAR. Check Romanian and English, short windows, increased text and the last action. Native rasterization has a separate check.

## Shared menu and history

The shared shell owns the closed-by-default menu, disclosure and history grid. Rentz supplies the localized entries, values and route callbacks.

| What the adapter must preserve | Evidence to consult |
|---|---|
| Menu placement and dispatch | Open the shell's trigger and check fit, dismissal and one callback for each admissible route. [Chromium checks](pages/verify-menu-history.mjs) |
| History layout | Keep the regular-weight heading and adjacent `Δ` and `Σ` columns for each player. Compare the shared separator and score actions against the AAR-derived reference. |
| Route state | History can open while empty, score uses its corresponding projection, and stopping AutoPlay depends on the active state. [Menu decision and native boundaries](../docs/rentz/adapters/ATF_UiIntegration.md#meniul-și-aspectul-istoricului) |
