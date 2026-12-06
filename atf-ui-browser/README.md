# Rentz browser adapter

## At a glance

The browser shares the Rentz engine with Android and uses the Card Table Browser shell to display the game. Its adapter passes page actions to `GameSession`, which owns rules, legal commands, AI and scoring. Players see their own hand and public observations while opponents' hands stay inside the engine.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Web actions and public observations
    accDescr: The Web adapter submits revision-bound commands to the shared session. The renderer receives public observations and stores local data in the browser.
    U[Browser UI] -->|action and revision| P[RentzPage adapter]
    P -->|calls| S[Shared BrowserSession]
    S -->|sends command| G[Rentz GameSession]
    G -->|uses| C[Rentz game-core]
    G -->|public observation| P
    P -->|local JSON| U
    U -->|saves| L[(localStorage: profile, progress, replay)]
```

<details>
<summary><strong>Legend — Web actions and public observations</strong></summary>

- The played card and actor reach the browser through a public observation.
- The session owns the game state.

</details>

The shell owns the table, dialogs, revision-bound commands, animations and responsive layout. Rentz owns the eight subgames, card sequence, scoring, profile content, achievements and history.

### Published resources

One content revision identifies the complete browser bundle.

| Responsibility | Contract |
|---|---|
| Update | HTML, static and dynamic imports, worker, styles and font request the same revision in their URLs. |
| Consistency | A browser on an older edition loads the new shell and adapter together. |
| Integrity | The build rereads the manifest and each fingerprint. It rejects missing dependencies and repeated packaging. |
| Persistence | The profile and session retain the existing local storage key. |

The consumer pins Card Table Browser 0.6 through the [current receipt](lib/browser-build.json) and [versioned receipt](lib/browser-build-0.6.json), which bind runtime and test JARs to the Whist commit and SHA-256 digests. The shared `CardTableSuits` font draws suit symbols in Rentz order. The build checks that the static bundle contains both the font and its license.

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

### Visible sequence of a Rentz hand

- For a human move, the shared feedback first raises the selected card.
- The adapter projects one snapshot into two places. The card leaves the player's hand and its public Rentz slot becomes occupied.
- For each AI card, the active seat remains visible after the first frame and before the 550 ms delay. Each step advances the board by one card.
- The AutoPlay checkbox stays in the header throughout playback. The adapter retains the previous state's `auto-step` marker and suppresses card buttons during animation.
- Legal Rentz cards retain the APK highlight in automatic mode. Outline and fill use the shell's `CardHighlight.IN_PLACE` tokens. Automatic play disables tapping. This browser rule applies while the Rentz sequence is on the table.
- Each snapshot contains only the player's own hand and the public sequence.

- Shared seat anchors stay fixed. The adapter measures the available band between the actual seat boxes.
- `RentzPageLayout` uses `TableGeometry.fullWidthCardBand` for 3–6 seats. Player rectangles and hand geometry come from the shared layout. Trick-taking games retain the center reserved by `BoardSpec`.
- Rows read `clientWidth` and `clientHeight` before the shared scene transform. Page scaling applies once to geometry and index fonts.
- Rentz-specific insets apply only to the sequence. Other subgames use the shared slots and dimensions.

- The adapter validates the entire snapshot batch before the first render.
- Each step must change exactly one free slot into a played card. A human move must remove the same card from the player's hand. An opponent move must leave that hand intact.
- The active seat must match the actor. The payload must exclude opponents' hand collections.
- An invalid frame rejects the whole batch and leaves the previously displayed board intact.

```mermaid
%%{init: {"sequence":{"actorMargin":18,"width":62,"wrap":true,"messageMargin":23,"mirrorActors":false}}}%%
sequenceDiagram
    accTitle: Rentz card playback
    accDescr: The shell confirms the player's card, then replays one public frame per AI card. The final board remains visible before the score.
    participant J as Player
    participant W as Web shell
    participant A as Adapter
    participant S as Session
    J->>W: Select a legal card
    W->>W: Raise the card
    W->>A: Send the action and revision
    A->>S: Apply the move and advance the AI
    S-->>A: Public frames per card
    A-->>W: Ordered public frames
    W->>W: Remove the player's card and update the sequence
    loop For each AI card
        W->>W: Highlight seat, wait one frame + 550 ms
        W->>W: Show the next Rentz slot
    end
    opt Rentz hand has ended
        W->>W: Hold for 1.8 s, then show score
    end
```

<details>
<summary><strong>Legend — Rentz card playback</strong></summary>

- Dotted arrows return public observations.
- The wait paces AI cards. The confirmed score closes the hand.

</details>

## APK compatibility contract

- The web adapter delegates game rules to the common engine.
- Tests compile the same `game-core` and `GameSession` sources used by the APK and exercise the browser layer at its public boundary.
- The browser `PlayerNames` source is specific to TeaVM. It substitutes Unicode calls unavailable in that runtime. Its test compares results directly with the APK name library.
- This substitution is restricted to the browser build.

### Shared scoring and standings

- `ScoreSettlement` preserves finish order for Rentz and seat order for the other subgames.
- Each result row adapts the delta, confirmed total and contributions from engine history.
- The shared score renderer displays one row per player, with Player, Δ: and Σ: columns in normal-weight text. The legend follows the table. Exact contributions remain in Score details.
- Full history uses Δ and Σ columns for each seat, without colons, and identifies the hand and subgame. `rentz-score.mjs` adapts both views without recalculating points.
- The web flow checks the same label contract as the renderer and Android adapter. Fast controls accept a valid score and reject obsolete labels.
- `ScoreStandings` applies the competitive tie-break and final-total label used in the APK.
- Tests compare both adapters against the engine result for 3–6 players and verify exactly one zero in Rentz.

### Shared trick animation

For every trick-taking subgame, `RentzTable` projects each accepted card, including the player's own, into a `PlayStep`. The shared `playCards` renderer highlights the actor, plays cards in order and keeps the full trick visible until collection. Manual moves are immediate and automatic moves follow `TurnPacing`.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Trick display and collection
    accDescr: A completed trick holds all cards face up before moving them to the winner. The next trick or confirmed score follows collection.
    A[Highlighted player] -->|plays| B[Card on table]
    B -->|checks| C{Trick complete?}
    C -->|No| A
    C -->|Yes| D[All cards face up for 1,000 ms]
    D -->|collects| E[Cards move to winner over 500 ms]
    E -->|continues| F[Next trick or score]
```

<details>
<summary><strong>Legend — Trick display and collection</strong></summary>

- `TrickCollectionMotion` supplies the durations on Android and the web.
- The Rentz sequence keeps its rows on the table and plays the final arrival animation. Trick collection applies to the other seven subgames.

</details>

Components check event order, each possible human seat, the winner and timing for 3–6 seats. A controlled clock and simulated DOM exercise the packaged shared function, including reduced motion and keeping the table visible until collection completes. The MCP browser check observes the rendered faces and table.

| Layer | Checks without an emulator | Contract protected |
|---|---|---|
| JVM components | Shared configuration, 3–6 players, Normal and Hard, rules, legal actions, automatic transitions, results, history, profile, achievements and checkpoints. Names, scoring, ordered Rentz snapshots and the 550 ms delay are compared with the pinned Android UI library. | Rules and decision timing match the APK. The browser projection preserves the session result. |
| APK library parity | Compare NFC, the ten-code-point limit, valid and invalid names and deterministic opponents with `card-table-names`. TeaVM admits ten supplementary-plane letters and rejects the eleventh. Normalization is compared with Android `DisplayName`. | The TeaVM substitutions preserve the Android profile contract. |
| TeaVM API and DOM adapter | Start at 3–6 seats on Normal or Hard. Verify hidden cards before reveal, Rentz selection and opening anchors, legal moves, a full Rentz hand, arrival before scoring, progress, restore and the next hand. Real engine frames pass through the adapter with mock rendering. The final board must equal the confirmed state. | The compiled engine and adapter preserve the APK contracts independently of a physical device or live browser DOM. |
| DOM and local transport | Validate the entire batch, played-card identity, unchanged human hand on opponent turns, active-seat pacing and matching legal hand/sequence slots before and after `auto-step`. Check highlights, checkbox, 3–6 seat geometry, selector and header, 1.8 s arrival and return to score. | Invalid payloads cannot cause partial rendering. Legal cards and AutoPlay remain visible through playback. Four-seat space expands with fixed anchors. The Whist trump panel stays absent. |
| MCP browser check | Four seats on Hard, a full Rentz hand and another distinct subgame, result Δ:/Σ:, two-hand history, cumulative scores per seat, reload and played cards in compact and tall viewports. | Real controls, browser, worker, persistence and built artifacts work together. |

- The build verifies the pinned shared JAR digests.
- The shared `hand-presentation.mjs` test runs with Rentz setup. It checks feedback for an invalid tap, raising a legal card, cancellation and applying a move exactly once. It needs no browser or emulator.
- The build also runs shared menu and typography contracts, compares AAR and TeaVM table behavior and executes shared AutoPlay tests. Mocks supply only DOM measurement and waiting. Geometry and scheduling come from the shipped library.

- Component checks cover logic, state, AI choices, scoring, history, profile and achievements.
- They use the actual engine sources, `GameSession` commands and native name JAR. The engine produces the game outcomes.

- For each Rentz action, the adapter sends public snapshots for the human card and every AI card in that response.
- The shell replays moves in game order. The header uses the two Android rows for hand progress and selected contract. It omits a duplicate title and trump panel.
- AutoPlay stays visible during intermediate frames, including opponent turns. The brief arrival pause keeps the checkbox visible and disabled.
- At terminal arrival, automatic play stops so that the score remains visible. The adapter holds the final complete sequence for 1.8 s and then shows the confirmed score.
- Playback is transient. Checkpoints and profiles omit it. Restoring a completed game shows the score directly.

- Native device qualification covers APK installation, Android lifecycle and system-driven restoration, vendor insets and fonts, real touch gestures and hardware performance.
- Browser game logic has its own acceptance criteria.
- Browser checks and actual publication qualify the web page separately.

<a id="compilare-și-verificări-locale"></a>

## Local build and verification

The build requires PowerShell 7, JDK 21, Maven and Node.js 24. Generated classes, caches and pages belong in a directory outside the checkout.

```powershell
$env:RENTZ_WORK_ROOT = '<external Rentz artifacts directory>'
$components = Join-Path $env:RENTZ_WORK_ROOT 'browser-components'
$pages = Join-Path $env:RENTZ_WORK_ROOT 'browser-pages'
.\atf-ui-browser\Test-RentzBrowserComponents.ps1 -WorkRoot $components
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $pages
```

`Test-RentzBrowserComponents.ps1` runs JVM tests for the adapter and shared session, extracts the versioned runtime and test bundle, and runs the viewport cases from the pinned test JAR. The web build runs endpoint JVM tests, compares the APK library, compiles TeaVM, verifies the generated engine with Node and runs DOM checks. A failure at any layer stops the build.

<a id="acceptanța-web-prin-browser-mcp"></a>

### Web acceptance through the MCP browser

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
$env:RENTZ_WORK_ROOT = '<external Rentz artifacts directory>'
$local = Join-Path $env:RENTZ_WORK_ROOT 'browser-local'
.\atf-ui-browser\Start-RentzBrowser.ps1 -WorkRoot $local
```

## Publication

The `.github/workflows/rentz-pages.yml` workflow publishes the static bundle from `main` after the native JVM tests and checks of the adapter and compiled engine pass. The browser stores profile and replay data on the device in `localStorage`.

The main README links to the published game. Public acceptance requires an anonymous check of that URL. Local builds and preview URLs have separate identities.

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

The test JAR supplies `menu-history-contract.mjs`, and `verify-menu-history.mjs` compares the actual menu and history renderer with the Android adapter's plan from the pinned AAR. Coverage includes Romanian and English, AutoPlay on and off, a confirmed result, 3–6 players, narrow windows and increased text. Titles and tables use normal-weight text, with separators between players that keep each Δ/Σ pair together.

- The shared Whist shell owns the hamburger control and `.whist-navigation` panel. Rentz projects localized routes and callbacks.
- The test opens the panel, verifies its fit and checks dismissal and the callback for each route.
- Browser profiles cover widths of 280, 414 and 760 px with root text at 16 and 24 px.
- `rentz.css` limits only the shared panel width to fit the viewport at increased font sizes.

The adapters own routes and AI suspension. The [shared contract and native boundaries](../docs/rentz/adapters/ATF_UiIntegration.md#meniul-și-aspectul-istoricului) distinguish component checks from acceptance of a published APK.
