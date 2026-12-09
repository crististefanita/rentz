# Rentz components and qualification gates

## At a glance

Component tests exercise a public API with controlled inputs and independent expected results. The execution receipt and original runner results identify the cases that contribute to qualification.

## Choose a test level

Exercise a rule through the smallest API that exposes its effect. A virtual match checks engine integration and termination. The [testing strategy](ATF_TestingStrategy.md) defines when to move a check between levels.

| Family | Properties and boundaries | Source |
|---|---|---|
| Table and deck | Population, uniqueness, ranks and opening rank for every player count. | [RentzRulesTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzRulesTest.java) |
| Tricks | Following suit, discarding without trump and the winning card in the led suit. | [TrickRules](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/TrickRules.java) and rule components. |
| Scoring | Accumulated contributions, Q♦ in two categories, doubling once and cumulative score. | [ScoreProfile](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/ScoreProfile.java) |
| Independent settlement | Each trick-taking contract, points per capturing player, total pool, blind choice and closure priority. In the sequence, finish order and the last remaining hand. | [RentzSettlementTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSettlementTest.java) |
| Sequences | Opening, adjacent ranks, duplicates, pass, ace, lowest card and players who have finished. | [RentzSequenceTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) |
| Phases | Consume each choice once, reject without mutation, close once, reset hand facts and reach the correct terminal count. | Session and settlement components. |
| Controlled boundaries | Ace with no continuation, illegal or foreign card, previously consumed choice, refusal of a blind final choice, null profile and an isolated fixed deal. | [RentzBoundaryTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) |
| Information | Own hand, opponent hand sizes and public events that retain the actor. | [ATF contracts](../../../atf-tests/src/test/java/atf/rentz/RentzRuleComponentTest.java) and event components. |
| YAML profile | Typed parity, duplicate and unknown fields, wrong types and unqualified status. | `RentzRuleComponentTest` and [RuleProfiles](../../../atf-tests/src/main/java/atf/rentz/RuleProfiles.java) |
| Provenance and traceability | Keep observations partial and unknown values distinct from zero. Require a single document and existing API and test declarations. | [RuleCatalog](../../../atf-tests/src/main/java/atf/rentz/RuleCatalog.java) and ATF components. |
| Policies | Penalty targets, economical winning plays, the player's own sequence, ace, compatible deals and the same decision for the same permitted observation. | [RentzAiTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzAiTest.java) |
| Match strategy | Distinct objectives, ties, public ledger, remaining contract portfolio and the same decision across different hidden actual deals. | [RentzMatchStrategyTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzMatchStrategyTest.java) |
| Hard policy refinement | Local penalty, demonstrable public capture, preserved uncertainty, a separate opponent model and symmetric budget stops. | [RentzHardRefinementTest](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzHardRefinementTest.java) |
| Uncertainty | Aggregate by deal, complete rotations and primary objective. Reject promotion without qualified progress. | [ClusteredEvaluationTest](../../../atf-tests/src/test/java/atf/rentz/evaluation/ClusteredEvaluationTest.java) and the arena gate. |
| API portability | A static guard rejects `List/Set/Map.of/copyOf` factories in the engine, which has no core-library desugaring. Its scope is this API family. | [SourceLayoutTest](../../../atf-tests/src/test/java/atf/rentz/governance/SourceLayoutTest.java). The native runtime is qualified separately. |
| Offline evaluation | Reject exposed data, a corrupt or concurrently used registry and a negative oracle result. Retain private logs only for the evaluated role. | [OfflineArenaComponentTest](../../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java) |
| Strict registry | Reject duplicate properties at any level, coerced types, incompatible fields and extra content. Rejection preserves bytes and the valid neighbor retains its exposure. | [EvaluationRegistryValidationTest](../../../atf-tests/src/test/java/atf/rentz/EvaluationRegistryValidationTest.java) |
| Virtual match | Conservation, exhaustion of choices, rotation, scoring and the action limit. | Generated cases in `RentzRulesTest`. |
| Rentz UI without a device | Romanian and English menus, profile, reveal, legal choice, actor, sequences, score, restore and stale callbacks. Comparisons are captured during execution. | [UI components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/) and the [presentation guide](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/README.md). |
| Browser and Android tricks without a device | Seven trick-taking contracts at 3–6 seats. Check fixed frames, intermediate card counts, actor before move and collection before score. The browser runs shipped functions with a simulated clock and DOM. Check each animated copy's position and size, winner target and motion samples from the compiled setup. Android JVM checks timing from the first visible frame. | [Compiled engine and shared playback](../../../atf-ui-browser/pages/verify-trick-contracts.mjs), [binary geometry](../../../atf-ui-browser/pages/verify-shared-ui.mjs) and [TrickPreviewTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/TrickPreviewTest.java). |
| Adaptive history without a device | Sizes at 3–6 seats, signed values, a multiline legend and 288 Δ/Σ pairs from 48 hands. The codec reconstructs the journal used by the sanity check. | [History components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/) and [grid contract](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md). |
| Native selectors without a device | Non-clickable AdapterView item, disabled neighbor, passive text and ambiguous targets. | [Selector checks](../../../atf-tests/tools/test-ui-selectors.ps1). |
| Android session without a device | Refusal without journaling, the player's projection, deterministic restore, incompatible identities and blind eligibility at the last choice. | [GameSessionTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java), run by Gradle. |
| Codec without a device | One strict document, exact types and numeric ranges, command payload, explicit legacy format and valid restore. | [SessionJsonValidationTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java), run by Gradle. |
| Infrastructure without a device | Script discovery, explicitly scoped TEMP reads, alternative APIs and rejection of links without following them. | [PowerShell controls](../../../atf-tests/tools/test-workspace-governance.ps1), run before Maven. |
| Lifecycle without a device | Durable checkpoint, pause, replaced owner, noncooperative calculation, delayed callback and I/O refusal without adopting the candidate. | [Lifecycle components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/) and [contract](../game/ATF_Lifecycle.md). |
| Native CLI without a device | A real Java process handles public decisions, audit, exposure and errors. Check Unicode transport and a corrupt public score against a valid neighbor. | [RentzNativeFlowTest](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlowTest.java). |
| Java governance | Complete inventory, package and path, cohesion without waivers, imports and dependency direction between model and AI. | [SourceLayoutTest](../../../atf-tests/src/test/java/atf/rentz/governance/SourceLayoutTest.java). |
| Binary adoption | Physical pairs, provenance, loaded `CodeSource`, rejection cases and public contracts. | [Library components](../../../atf-tests/src/test/java/atf/rentz/libraries/). |
| Publication | Timing, diagnostics, failing phases, combined causes and Extent/fallback artifacts. | [Adapter and its checks](../../../atf-tests/src/test/java/atf/rentz/RentzRulePublicationTest.java). |
| Selection and process | Explicit population, changed owner, timeout, fresh capture and cleanup. | [Runtime controls](../../../atf-tests/tools/test-runtime-controls.ps1). |

The [source policy](../../../config/java-source-layout.json) declares modules, mixed roots and exact exclusions for metadata and generated trees. Exclusions match the full generated path, so a Java package with the same name stays governed. Active Java outside the roots is rejected, and adding a file under `tools` cannot make it a compiled source set.

<a id="oracol-și-control-negativ"></a>

## Independent oracle and negative control

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: What makes a component assertion independent
    accDescr: Derive the expected value from the rule and profile. Compare it with the score or snapshot returned by the real engine on a controlled fixture.
    RULE["Rule and scoring profile"]
    EXPECTED["Expected value or invariant"]
    FIXTURE["Legal fixture and command"]
    ENGINE["Production engine API"]
    OBSERVED["Observed score or snapshot"]
    CHECK["Comparison and verdict"]
    RULE -->|derives independently| EXPECTED
    FIXTURE -->|exercises| ENGINE
    ENGINE -->|returns| OBSERVED
    EXPECTED -->|defines success| CHECK
    OBSERVED -->|supplies result| CHECK
```

<details>
<summary><strong>Legend — Independent expectations</strong></summary>

- The cumulative total, card conservation and refusal of a command have independently observable properties.
- An average score, a bot choice or agreement with the production helper cannot establish the expected result by itself.

- The rule supplies the expectation independently. A legal fixture exercises the engine API and supplies the observation.

</details>

- For cumulative scoring, keep each contribution and the blind multiplier separate in the expectation.
- For settlement, recompute the winner, contribution and total pool independently of the engine's winner and scoring functions. A profile with distinct values exposes swapped contributions.
- For the ace and lowest card, follow the eligible seats after the move, including a return to the actor with two players remaining.
- For a rejected command, compare the snapshot before the action with the snapshot after the error.
- Controlled deals check every observation and history after rejection, including players who did not issue the command.
- For termination, use an action bound to detect loops and the history to check each subgame was chosen exactly once.
- A separate component check confines special sequence effects to that subgame.

<a id="execuție"></a>

### Make the negative case sensitive

Start with two legal states on either side of the rule. Change a single precondition so that the success case shows the intended effect and its neighbor exercises the refusal.

| Case | Expected observation |
| --- | --- |
| Follow the required suit | The card enters the trick. The next seat becomes active. |
| Hold the required suit and try a different suit | The command is refused. Compare the public state and history with the observation made before the command. |

Use the [illegal move selectors](ATF_ExecutableTests.md#illegal-move) to locate the exact methods. A check of the exception alone would miss a mutation that occurred before the refusal.

## Execution

Run from the project root in PowerShell 7 with JDK 21, Maven, the Android SDK and prepared caches.

```powershell
.\scripts\run-rentz-components.ps1 -Collection regression
```

The launcher copies source, libraries and workflows into one hash-verified manifest, reconciles the Maven and Android JVM populations and retains XML outside the project. [Offline qualification](ATF_Qualification.md) owns the collections and gates. Test Kit records the comparisons actually evaluated, and the [publisher](../../../atf-tests/src/test/java/atf/rentz/RentzRulePublication.java) sends their outcome to the Extent library.

| Evidence | What the reader can verify |
|---|---|
| `component-suite-extent.html` | Suites and cases from Maven and Android JVM XML. The header records provenance. The comparison shows counts, empty suites and runner state. |
| `component-suite-input.json` | Module, name, XML path, SHA-256 and counts for each suite. Source identity and collection cover the entire selection. |
| `release-contracts/suite-reporting-contract.html` | Checks Extent against XML, including rejection of an empty suite or a run with a failure diagnostic. |
| `release-contracts/documentation-governance.html` | Evaluated documentation controls, including the diagnostic for a nonportable link and a valid neighboring link. |
| Domain and release contract reports | Expected value, observed value and diagnostic captured through Test Kit by participating tests. |

Generated deals retain the identity of the test that exercises them. The publisher calculates SHA-256 and parses the same XML bytes. Qualification requires at least one case per suite, zero failures, errors or skips and an execution that finished without a failure diagnostic.

The RAG reads evidence from the run's canonical directories and verifies manifest and execution receipt hashes. It reconciles the selected suites with Maven and Android JVM results. It then rebuilds the audit profile from the original XML and checks every suite and case identity and outcome against the existing HTML.

## Interpret the result

| Result | Scope | Remaining boundary |
|---|---|---|
| Passing component | Modeled contract within that component's scope. | The original preset, graphics, commercial features and expert playing strength each need their own evidence. |
| Generated deals | Regression of engine properties. | Reserved learning data has its own identities and partitions. |
| Manifest audit | Owning class and eligible test declaration, including negative mutations. | Execution, oracle independence and the truth of the external source need additional evidence. |

Change status in the [manifest](../../../config/rentz-rules.yaml) only when new evidence arrives. The [architecture](../game/ATF_Architecture.md) distinguishes source, configuration, observation and player evaluation.

To reuse the approach for another game, choose a minimal precondition, act through the public API, calculate the result independently and include a negative control that demonstrates what the oracle rejects. The [transfer plan](../delivery/ATF_Transfer.md#aplicare-la-holdem) applies this method to Hold’em.
