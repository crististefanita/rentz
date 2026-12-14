<a id="strategia-de-testare-rentz"></a>
# Rentz testing strategy

<a id="pe-scurt"></a>
## At a glance

Choose the smallest test boundary that exposes the changed behavior. Extend the proof when the requirement depends on a real runtime, renderer or installed artifact. Every result should name the case, the observation and the run that produced it.

[Module × level matrix](ATF_TestMatrix.md) · [Testing guide](ATF_TestingGuide.md) · [Executable test map](ATF_ExecutableTests.md) · [Collections and governance](ATF_Qualification.md) · [Android acceptance](../adapters/ATF_Android.md) · [Published edition and evidence](../../../artifacts/README.md)

<a id="alegerea-nivelului"></a>
## Choosing a test level

| Level | Contract and entry point |
| --- | --- |
| Unit | An isolated calculation or decision on controlled input. <br> Use the JVM suite of the owner. The [game engine](../../../rentz-lab-app/game-core/README.md) checks scoring profiles, deal seeds, settlement breakdowns and public-ledger restoration with isolated unit cases. |
| Component | A public boundary, such as a legal command, state projection, codec or renderer adapter, with controlled inputs and a visible result. <br> Use the [regression collection](ATF_Qualification.md#colecții-și-populații) for Maven and Android JVM, or the JVM component selection for the [Web adapter](../../../atf-ui-browser/README.md). |
| Integration | Real collaborators or a packaging boundary, such as replay through the engine, reconciliation of reports or the compiled Web bundle. <br> Use the [offline arena](../game/ATF_Learning.md), [qualification](ATF_Qualification.md) or the [Web build checks](../../../atf-ui-browser/README.md#compilare-și-verificări-locale). |
| E2E | A user action and its visible outcome on an identified APK or built page. <br> For Android, use the [release path](../delivery/ATF_Release.md#ordinea-calificării-android-curente) or a [focused device check](../adapters/ATF_Android.md). For Web, use the [real browser journey](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp). |

A focused check stops at the first state that proves its rule or rejection. The native release selection runs on an identified UI sanity build.

<a id="change-to-evidence"></a>
### From change to evidence

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Start from the observable change
    accDescr: The smallest reliable boundary determines the first check. Add a device or browser check for platform behavior and retain the expected and observed results.
    CHANGE["Behavior change"]
    OWNER{"Which boundary proves it?"}
    HOST["Focused unit or component check"]
    PLATFORM["Touch, render or restart"]
    PROOF["Expected outcome and original observation"]
    CHANGE -->|defines observation| OWNER
    OWNER -->|isolates contract| HOST
    OWNER -->|requires real runtime| PLATFORM
    HOST -->|checks contract| PROOF
    PLATFORM -->|records platform result| PROOF
```

<details>
<summary><strong>Legend — When does a change need platform evidence?</strong></summary>

- **Host checks.** Start with a unit check for an isolated calculation, a component for an API contract, or integration for real collaborators or packaged inputs.
- **Platform check.** Add a focused run for touch, rasterization, process restart or browser persistence. Retain the artifact identity and original observation.
- **Both paths.** Record the expected result and the first observation that establishes it. Pair a legal case with a rejection case when the contract can refuse the action.

</details>

[Confirmed scoring](ATF_ExecutableTests.md#confirmed-scoring) · [Next hand after resuming](ATF_ExecutableTests.md#next-hand-after-resume) · [Android acceptance](../adapters/ATF_Android.md#livrabile-și-limite)

### Select the minimum proof for a change

| Change | First check and follow-up |
| --- | --- |
| Rules, forced pass or scoring | Run the exact legal and rejected neighbors in the [executable map](ATF_ExecutableTests.md). Assert the score and any state that must survive a refusal. <br> **Extend when.** The change also affects the summary a player sees or the way the score is restored. |
| Table, menu or gestures | Assert geometry or the state transition in the component. Reuse the same input and independent expectation for Android and Web when both implement the contract. [Shared journal](#același-jurnal-în-android-și-web) <br> **Extend when.** The requirement depends on actual paint, touch, focus, font scaling or timing. Observe the affected profile in its own renderer. |
| Save format, resume or achievement credit | For a format change, restore a valid journal and change one field at a time. Assert the decoder's refusal and the original journal's restored state. [Saved commands](ATF_ExecutableTests.md#saved-commands) For resume and credit, replay through the production adapter and check early advance or duplicate credit. <br> **Extend when.** The requirement depends on process restart, Android storage or browser persistence. |
| Documentation or report | Run factual governance for claims. Check receipt identity and original case outcomes for report changes. [Editorial reconciliation](ATF_Qualification.md#reconcilierea-unei-revizii-editoriale) <br> **Extend when.** Tested inputs or the artifact changed. Qualify the affected executable scope on the candidate. |

Record the selected case, the expected observation and why this boundary can produce it. For shared Android and Web behavior, compare both adapters with the same independent expectations. Add the renderer's own observation when the change affects how the outcome is presented.

<a id="când-mutăm-o-verificare"></a>
## Moving a check

Start with the assertion. Separate the computation of the result from the gesture, rendering or resumption through which the user observes it.

```mermaid
flowchart LR
    accTitle: Choosing evidence for an assertion
    accDescr: An assertion that depends on Android stays on the device. On the host, choose between an isolated rule, a component contract and real collaboration.
    CLAIM["Assertion"] -->|needs| DEVICE{"Native effect?"}
    DEVICE -->|yes| NATIVE["Device check"]
    DEVICE -->|no| RULE{"Isolated rule?"}
    RULE -->|yes| UNIT["Unit"]
    RULE -->|no| JOINT{"Cross-module collaboration?"}
    JOINT -->|isolated contract| COMPONENT["Component"]
    JOINT -->|collaboration| INTEGRATION["Integration"]
```

<details>
<summary><strong>Legend — Which checks move and which stay</strong></summary>

- **Assertion.** Record the invariant, input, exercised path and oracle. For a check that moves, keep a case that would fail if the rule disappeared and a neighboring valid case.
- **Boundary exercised.** Check a pure result in memory, a file or projection contract in a component, and agreement between real participants in integration. For example, a value comparison is a local check, while reconciling the suite with XML and Extent exercises the chain of evidence.
- **Device check.** Keep the representative route for touch, display, navigation and resumption after restart. For a mixed requirement, verify values and edge cases offline, then exercise the native effect on the candidate APK.

</details>

Update the selection, RAG fixture and [test-change control](ATF_Qualification.md#revizuirea-unei-schimbări-de-test) together. Compare what each check proves before qualifying an edition.

| Invariant | Component and Android |
| --- | --- |
| The Hard catalog contains the correct goals in order | [Catalog test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementFullCatalogComponentTest.java) compares population, order, RO/EN labels and row identities with the catalog. <br> **Android.** Open Training, apply dialog filters, check an empty result, open an entry and reset. |
| Help displays Rentz awards for the actual seat count | [Awards test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) checks the award matrix for three to six players and the RO/EN descriptions. <br> **Android.** Open Help, observe representative awards and their accessibility, then return to the menu. |
| Only a confirmed match awards the title | [Credit test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java) checks the saved key during a match and after confirmed first place. [Resume test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java) verifies refusal after resuming a played hand. <br> **Android.** Observe manual credit, assisted progress and preservation of progress across restart. |

### Measure the assertion with JaCoCo

| Step | Evidence to keep |
| --- | --- |
| Identify a branch | Name the production method and the caller-visible result that needs a direct assertion. |
| Repeat the same measurement | Use the same production class files and JaCoCo version. Report the covered and total branches for the named method and the passing case counts before and after the test change. |
| Check the assertion | Run the new case on an isolated copy with the condition removed. Record the expected failure alongside the original JUnit logs and JaCoCo XML. |

<a id="rentz-component-evidence"></a>

| Change | Direct evidence |
| --- | --- |
| Public replay | Replay the first trick and a forced Rentz pass. Refuse a different actor, legal-card set or settled points. [Evaluation unit cases](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionEvaluatorUnitTest.java) · [Sampling components](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionMomentsTest.java) |
| Restore a table | Compare the scores and transition to the next hand against the [shared journal](#next-hand-after-resume). Exercise malformed commands and stale owners in [checkpoint tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) and [controller tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java). |

<a id="alegerea-probelor-android"></a>
## Choosing Android evidence

- **Android release path.** 3 complete hands, with Rentz first.

The runner rejects a repeated contract in this sequence.

| Scenario | Host check and device evidence |
| --- | --- |
| Three consecutive contracts | Simulated observations verify player transitions and scoring. Independent replay checks commands and outcomes. <br> **Android.** Required pre-release qualification checks gestures, geometry and resumption in the same APK. |
| Three-, five- and six-seat tables | JVM tests check geometry and match awards to observable finish order. Simulated hierarchies check marker position and reject overlapping frames or duplicated seats at settlement. <br> **Android.** `-SeatExtremes` verifies actual placement and first touch in Rentz and Tricks. [Mock controls](../../../atf-tests/tools/test-ui-selectors.ps1) |
| End of a Rentz hand with three, five or six seats | Mocks reject an early player, duplicate command or continuation, and a score displayed before settlement. The projection bounds the index to the visible strip. <br> **Android.** `-TableEndings` measures the real pause, verifies rank and suit in the PNG and compares the score route with the terminal board. |
| Finish order, collection and short screens | A controlled clock verifies the duration, retained pending awards and continuity across redraws. An oracle based on the lead suit checks the collection seat. <br> **Android.** `-TableEndings -ShortTables` verifies frame order and actual geometry with three, five and six seats. |
| Compact scoring | The projection checks available space, seat order and signed values. <br> **Android.** Changes to position, text or density require a focused native check. |
| History, details and height changes | Components cover the model, scores, totals, 48-hand log and rows in overlapping pages. <br> **Android.** Changes to scrolling, touch, window size or fixed-header integration. |
| Help, catalog and profile | Offline checks cover content, filters, eligibility and persistence. <br> **Android.** Changes to navigation, keyboard, accessibility or dialog display. |
| Rentz markers and trick collection | The engine and projection verify legal moves, markers and saved state. <br> **Android.** Changes to raster output, pacing, reattachment after relaunch or card placement. |

Choose a focused check according to the interaction that changed. Native evidence records gestures, screenshots and process resumption. [Runner options](../adapters/ATF_Android.md#livrabile-și-limite)

<a id="anatomia-unui-test-auditabil"></a>
## Anatomy of an auditable test

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Where an auditable case gets its verdict
    accDescr: An action produces an observation and an independent rule supplies the expectation. The runner records the assertion outcome before report reconciliation.
    ACTION["Fixture and action"]
    OBSERVED["Observed value or state"]
    ORACLE["Independent expectation"]
    ASSERT["Case assertion"]
    ORIGINAL["Original XML or runner receipt"]
    EXTENT["Extent reconciliation when published"]
    ACTION -->|produces| OBSERVED
    OBSERVED -->|supplies actual value| ASSERT
    ORACLE -->|supplies expected value| ASSERT
    ASSERT -->|records case result| ORIGINAL
    ORIGINAL -->|grounds reconciliation| EXTENT
```

<details>
<summary><strong>Legend — From observed values to the original result</strong></summary>

- **Assertion.** The fixture and action produce the observation. The independent oracle supplies the expectation.
- **Original result.** Read Maven or Gradle XML, the focused Pages output or the Android execution receipt, according to the runner.
- **Extent.** When published, reconciliation checks its cases and verdicts against the original run.

</details>

- Use the same assertion contract when the case runs individually and when a suite discovers it.
- Mock process, storage or UI boundaries. Exercise actual game rules through the engine and keep their oracle independent.
- Record the relevant input, expected result and observed value. Reconcile the report with the XML or Android execution receipt for that run.

<a id="scenarii-ca-documentație-executabilă"></a>
## Scenarios as executable documentation

A scenario describes a precondition, an action and a result the user can observe. Domain tests explain scoring. Component tests explain application decisions and the state presented to the user.

| Journey | Executable check and scope |
| --- | --- |
| Choose a contract, play manually or automatically, then see the score | [The table presentation test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/presentation/RentzTablePresentationTest.java) checks input locking, a forced move, the transition to scoring and the return to the table. <br> **Scope.** Android acceptance covers the rendered result and gestures. |
| Rebuild the history after resuming | [The replay test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzHistoryReplayTest.java) reads the hands from the log and compares the score and history with the reconstructed result. <br> **Scope.** Dedicated Android checks exercise persistence and resumption after restart. |
| Credit a tactic and show progress | [Trick facts](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementTacticsTest.java) are derived from the cards and play order. [Progress tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java) verify eligibility and retention of credit. <br> **Scope.** Injected facts exercise eligibility. A separate check verifies fact extraction. |

[The executable test map](ATF_ExecutableTests.md) links contract choice, card plays, tricks, scoring and session transitions to exact methods and JVM commands.

<a id="același-jurnal-în-android-și-web"></a>
### One move log for Android and Web

The [shared move log](../../../rentz-lab-app/app/src/test/resources/rentz/ten-clubs-journal.json) contains confirmed commands and scenario expectations. Both adapters start immediately before the final card of the trick. They reject an early advance, then check the capture of the opponent’s ten, scores in seat order, history and credit retained after resumption.

On Android, a delegated play of the same card retains the tactical fact. The manual achievement stays locked.

| Platform | Test | Input |
|---|---|---|
| Android | [Android journal test](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzPublicJournalTest.java) | The controller, checkpoint and models used by scoring and Achievements, with an in-memory repository. |
| Web | [Web journal test](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzPublicJournalComponentTest.java) | Local Pages commands, the Web checkpoint and the data passed to the page’s history and catalogue. |

Run the Android check from `rentz-lab-app/`, where the Gradle wrapper is located.

~~~powershell
.\gradlew.bat :app:testDebugUnitTest --tests '*RentzPublicJournalTest'
~~~

Run the Web check from the project root. Set `$browserWork` to an absolute output path outside the source tree.

~~~powershell
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -ComponentsOnly
~~~

<a id="shared-score-history"></a>
### One journal for score and history

The fixture starts just before the last card of the second hand.

The first hand awards Ana 100. In the second hand, Alex takes the king of hearts and loses 100. Ana's hand points are then 0 and her running total is still 100, so reversing those columns fails the check.

[Shared score/history fixture](../../../rentz-lab-app/app/src/test/resources/rentz/score-history-journal.json) · [Exact selectors and negative cases](ATF_ExecutableTests.md#web-android-score-history)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: How two replays prove the same score and history
    accDescr: Android and Web replay one journal and project score and history separately. Compare each output with the fixed rows, including after resume and after a repeated action.
    FIXTURE["Shared saved journal"]
    ANDROID["Android replay"]
    WEB["Web replay"]
    ACTUAL["Score and history projections"]
    EXPECTED["Fixed signed points and totals"]
    CHECK["Assertions after settlement and resume"]
    FIXTURE -->|feeds| ANDROID
    FIXTURE -->|feeds| WEB
    ANDROID -->|projects| ACTUAL
    WEB -->|projects| ACTUAL
    ACTUAL -->|supplies both outputs| CHECK
    EXPECTED -->|defines rows| CHECK
```

<details>
<summary><strong>Legend — One journal for score and history</strong></summary>

- **Before settlement.** Early advance preserves the first row and keeps the current hand score hidden.
- **After settlement and resume.** Both adapters keep the same two rows, player order, signed hand points and running totals. A repeated action creates no additional row.

- Both adapters compare their output with the same independently specified rows.

</details>

<a id="rentz-finish-evidence"></a>
### Rentz finishing order and restored history

For each table size from three to six, replay a fixed Rentz journal up to the last action. The fixture records the expected arrival order and awards for the current scoring profile. It also distinguishes the order of the awards from the seat order in the score table and history.

[Shared 3–6 seat journals](../../../rentz-lab-app/app/src/test/resources/rentz/rentz-finish-journal.json) · [Focused Android and Web selectors](ATF_ExecutableTests.md#rentz-finish-journal)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: What finishing a Rentz hand confirms
    accDescr: Early advance leaves the hand pending. The final action confirms awards in arrival order, while history keeps seat order and survives resume without a duplicate row.
    FIXTURE["Saved prefix · 3–6 seats"]
    EARLY["Early advance"]
    CLOSE["Final legal action"]
    HIDDEN["No confirmed points yet"]
    AWARDS["Awards in finish order"]
    HISTORY["One row in seat order"]
    RESUME["Same history after resume"]
    FIXTURE -->|sets pending hand| EARLY
    FIXTURE -->|feeds final action| CLOSE
    EARLY -->|preserves pending state| HIDDEN
    CLOSE -->|confirms finish order| AWARDS
    CLOSE -->|records by seat| HISTORY
    HISTORY -->|replays once| RESUME
```

<details>
<summary><strong>Legend — Rentz finishing order and restored history</strong></summary>

- **Before the last action.** The next-hand request is refused. No score or history row is confirmed.
- **At settlement.** The detail panel follows the arrival order. The only zero is in the hand-points column for the last finisher.
- **After resuming.** The history retains one row in seat order. Repeating the closing move creates no extra result.

</details>

<a id="trick-contract-evidence"></a>
### From closing trick to restored history

The fixture pairs each of the seven contracts with each table size from three to six. Every saved prefix stops one legal card before settlement. Both JVM adapters replay the same commands and compare their output with fixed expected values for each seat.

At six seats, Totals follows a confirmed Whist hand. That case checks both history rows and examples in which the running total differs from the current hand points.

[Shared trick-contract journals](../../../rentz-lab-app/app/src/test/resources/rentz/trick-contracts-journal.json) · [Focused Android and Web selectors](ATF_ExecutableTests.md#trick-contract-journals)

| Contract | Points awarded to the trick winner | Close boundary in the fixture |
|---|---|---|
| Tricks | −10 for each trick | Eight completed tricks |
| Queens | −25 per queen captured | Last queen, after completing the trick |
| Diamonds | −20 per diamond captured | Last diamond, after completing the trick |
| King of hearts | −100 for capturing K♥ | The trick that captures K♥ |
| Totals | Sum tricks, queens, diamonds and K♥. The three- and five-seat cases double that sum with a blind choice. | Eight completed tricks |
| Whist | +10 for each trick. Uses the same plays as Tricks. | Eight completed tricks |
| Ten of clubs | +100 for capturing 10♣ | The trick that captures 10♣ |

```mermaid
stateDiagram-v2
    direction LR
    accTitle: From the closing card to restored history
    accDescr: Both adapters open the same saved prefix. Early advance leaves it unchanged. The final legal card adds one row, and resuming preserves all confirmed rows.
    state "Saved" as PENDING
    state "Scored" as CONFIRMED
    state "Restored" as RESTORED
    state "Unchanged" as UNCHANGED
    state "No duplicate" as UNCHANGED_HISTORY
    PENDING --> CONFIRMED: legal card
    PENDING --> UNCHANGED: early advance
    CONFIRMED --> RESTORED: resume
    CONFIRMED --> UNCHANGED_HISTORY: repeat card
```

<details>
<summary><strong>Legend — From the closing card to restored history</strong></summary>

- **Before settlement.** The next-hand request is refused with one card left in the trick. The checkpoint and any earlier rows remain intact.
- **At settlement.** Δ is the hand score and Σ is the running total for that seat. One history row is added.
- **After resuming.** History keeps its hand order and seat order. Repeating the closing card adds no row.

</details>

<a id="next-hand-after-resume"></a>
### Next hand after resuming

For each table size from three to six, replay a fixed journal to the settlement just before the last chooser and to the settlement just after that chooser. At each checkpoint, reopen, advance once and reopen the new hand to check the chosen seat and the preserved score.

| Seats | Advance to the last bot | Return to the player |
|---|---|---|
| 3 | Hand 3 · seat 2 | Hand 4 · seat 0 |
| 4 | Hand 4 · seat 3 | Hand 5 · seat 0 |
| 5 | Hand 5 · seat 4 | Hand 6 · seat 0 |
| 6 | Hand 6 · seat 5 | Hand 7 · seat 0 |

Android JVM stops at the chooser’s turn. Pages runs the bot choice before returning its view, so the accepted command identifies the bot and the live table shows each carried total. When the human chooses, the view exposes the exact remaining contract keys.

[Shared next-hand journals](../../../rentz-lab-app/app/src/test/resources/rentz/next-hand-journal.json) · [Focused Android and Web selectors](ATF_ExecutableTests.md#next-hand-after-resume)

```mermaid
stateDiagram-v2
    direction LR
    accTitle: Resume on either side of the final chooser
    accDescr: Open a confirmed hand and advance once. The last bot chooses after the penultimate settlement, and the player chooses after the final settlement in the rotation. Reopening preserves history, and rejected commands leave the new hand unchanged.
    state "Saved score" as SETTLED
    state "Loaded" as LOADED
    state "Last bot" as BOT
    state "Player" as HUMAN
    state "New hand" as RESTORED
    SETTLED --> LOADED: resume
    LOADED --> BOT: before final
    LOADED --> HUMAN: after final
    BOT --> RESTORED: resume
    HUMAN --> RESTORED: resume
    RESTORED --> RESTORED: repeat refused
```

<details>
<summary><strong>Legend — Resume on either side of the final chooser</strong></summary>

- **Chooser.** Seat indices start at zero. The same saved input feeds both adapters for each transition in the table.
- **Contract choices.** Only the contract already chosen by the player is unavailable on return. A contract used by someone else stays available.
- **Totals and history.** Both adapters carry over Σ in seat order and keep the confirmed rows. Rejected actions leave the latest save intact.

</details>

<a id="rulare-și-dovezi"></a>
## Execution and evidence

Archive each published release by its own source tag and run. The current and previous dossiers preserve XML, logs, original Extents and the signed APK with its checksum. [Published evidence pair](../delivery/ATF_Retention.md#published-evidence-pair)

| Scope | Entry point and evidence |
| --- | --- |
| One rule or Android JVM transition | The [executable map](ATF_ExecutableTests.md) links the cases and exact selector. <br> **Evidence.** Read the runner XML to confirm the selected methods ran and passed. |
| Web adapter parity | Use the focused Pages selector, for example [next hand after resuming](ATF_ExecutableTests.md#next-hand-after-resume). <br> **Evidence.** Check the exit code and the cases printed by the runner, including seat counts when the journal has several table sizes. |
| Hosted Maven quick | Run the [quick workflow](../../../.github/workflows/rentz-jvm-qualification.yml) on the full commit from `main`. <br> **Evidence.** Match the run and receipt to that commit, compare the original Surefire XML with Maven totals, and verify the receipt inventory. |
| Offline regression | [ATF collections](ATF_Qualification.md#colecții-și-populații) select Maven and Android JVM checks. <br> **Evidence.** The [suite Extent report and execution receipt](ATF_Components.md#execuție) link the source manifest, XML inventory and verdict. |
| Visible device behavior | [Android acceptance](../adapters/ATF_Android.md#livrabile-și-limite) identifies the APK and profile under test. <br> **Evidence.** Read the native Extent report, original captures and receipt for actions, outcomes and restoration. |
| Manual device or browser check | Record the artifact digest or deployed revision, platform and profile, steps, expected and observed behavior, and original capture or log. Attach it to the scenario reviewed. Its verdict covers that observation. |
| Published edition | The [release catalog](../../../artifacts/README.md) links to the edition manifest. <br> **Evidence.** Read the GitHub APK and checksum, then the original reports and receipts identified by the manifest. |

A focused run proves the scenarios it selected. Manual evidence supports operator review. The APK release decision uses the source-bound receipts and original reports in the [release process](../delivery/ATF_Release.md#ordinea-calificării-android-curente).

<a id="limba-rapoartelor"></a>
### Report language

Extent reports publish English titles, descriptions, phases, comparison names and field labels authored by Rentz adapters. Project documentation and the game interface have their own language contracts.

| Input | Publication rule |
|---|---|
| Explanatory adapter text | Use English, including acceptance limits and RAG gate diagnostics. |
| Expected or observed UI value | Keep the original language during comparison. |
| Screenshot, hierarchy, log and executed command | Preserve the original evidence. |
| Report regenerated from a saved run | Use a new directory and record input hashes. Identify execution source and adapter source separately. Report regeneration does not run E2E again. |

Governance checks publisher-owned text, and components compare the rendered result with the captured Unicode values and verdict. Android, Web and offline arena reporting checks run without an emulator. Each adapter owns its explanations, Reporting preserves the supplied text, and RAG can read the original evidence again.

- For an editorial revision, run governance on the new commit and verify the identity of the tested inputs. [Editorial reconciliation](ATF_Qualification.md#reconcilierea-unei-revizii-editoriale) keeps reports attached to the source that produced them.
- Keep open findings in [feedback](../../feedback/README.md) and dated reports in the [evidence store](../delivery/ATF_Infrastructure.md).
