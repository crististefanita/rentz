# Rentz domain architecture

## At a glance

The engine applies legal commands and owns the resulting state. Policies decide from permitted observations. Use the [session lifecycle](ATF_Lifecycle.md) for ownership, saving and resuming in Android.

## Boundaries

The Java engine is independent of Android, HTML reporting and the original application's algorithm. ATF uses JDK 21 for testing. The model targets Java 17 and also has a standalone Gradle JVM entry point.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: From the acting player's observation to an audited transition
    accDescr: The engine projects a limited view for the policy and applies legal commands. The offline audit compares observations taken before and after the move.
    ENGINE["Complete match"] -->|projects actor view| OBS["Own hand · public facts"]
    OBS -->|feeds| POLICY["Player policy"]
    POLICY -->|proposes card| APPLY["Validate and play"]
    APPLY -->|records outcome| AFTER["Resulting observation"]
    OBS -.->|supplies before state| ORACLE["Offline audit"]
    AFTER -->|supplies after state| ORACLE
```

<details>
<summary><strong>Legend — Policy view and independent check</strong></summary>

- **Observation.** `RentzMatch.observe` supplies the actor’s visible hand and public facts. `RentzMatch` owns the complete deal.
- **Transition.** The policy proposes the card, and the engine owns legality, application and scoring under the selected profile.
- **Audit.** In the offline arena, `OfflineGameAudit.card` compares the acting player’s observations before and after the selected card. The audit evaluates the transition independently of the policy's recommendation.

</details>

| Component | Contract |
|---|---|
| `Card`, `Contract` | Deck and vocabulary for the eight subgames. |
| `OpeningDeal` | An immutable, complete deck partition for a controlled first deal. |
| `TrickRules` | Legal plays and determination of the winner without trump. |
| `RentzBoard` | Opening and contiguous extension by suit. |
| `ScoreProfile` | Scoring, accumulation and numeric bounds. |
| `RentzMatch` | Phases, chooser, rotation, refusal, closure and history. |
| `Observation` | Own hand, opponent hand sizes, table, public events and an immutable ledger of completed hands. |
| `MatchUtility`, `FullMatchRollout` | Separate final objectives from hypothetical continuation. The [learning guide](ATF_Learning.md) defines the remaining contract portfolio and the boundaries of the offline candidate. |
| `LabPolicy` | A deterministic, explainable baseline. Expert-level play requires independent qualification. |
| `RentzPlayer`, `TacticalPolicy`, `SearchPolicy` | Normal/Hard interface, public tactics and comparison of alternatives across the same hypothetical deals. |
| `KnowledgeSampler`, `PolicySettings` | Feasible hypothetical deals and separate budgets and weights for play policy and scoring rules. |
| `DecisionEvaluator`, `RolloutBudget` | The `ai.search` package evaluates an atomic shared batch within a transition cap. The work count is independent of elapsed CPU time. |
| `TargetTactics` | Target evidence and local cost in `ai.tactics`. The acting player's policy and opponent model have separate roles. |
| `RuleProfiles` | Strict reading of the YAML profile in JVM infrastructure. |
| `RuleCatalog` | Partial provenance and bindings from the manifest to current APIs and test declarations. |
| `OfflineArena`, `EvaluationRegistry` | Full CPU games, paired comparisons, data exposure and external retention. |
| `GameSession`, `SessionJson` | Android adapter commands, a reproducible private journal and separately serialized public observations. |
| `SavedJson` | Strict reader shared by JVM and Android. Requires a single document and exact numbers before validating shape and replaying commands. |
| `MainActivity`, `RentzApplication` | Native presentation and composition of one repository per process. AI calculation and writes belong outside the activity. |
| `SessionController`, `SessionRepository`, `FileSessionStorage` | Checkpoint, separate working copy, revocable ownership and atomic replacement. The [lifecycle contract](ATF_Lifecycle.md) governs interleavings. |

## Public memory

`ro.rentzlab.core` owns the model and rules, and `ro.rentzlab.ai` owns policies and inference. AI consumes the engine observation. The [Java inventory](../../../config/java-source-layout.json) and governance checks protect that dependency direction and the Maven and Android roots.

| Information | Contract |
|---|---|
| Own hand | May remain hidden before a blind choice. It becomes visible to the acting player during play. |
| Public observation | Opponent hand sizes, blind commitment, hand points, totals, finish order and public events. The deal seed and opposing cards remain private. |
| Stability | The engine returns immutable lists. Later moves cannot change an observation already delivered. `completedHands` also retains immutable vectors of points and totals. |
| Event | Actor, action, card and board size before the action. |
| Pass | Records the current boundary of play. A later move may open a continuation. |

<a id="admiterea-scorurilor-din-registru"></a>

### Admit scores from the ledger

The engine validates the ledger before using totals or remaining contracts in a hypothetical continuation. Validation follows each hand in schedule order.

```mermaid
flowchart LR
    accTitle: Admitting the public ledger before simulation
    accDescr: Every hand must follow the schedule and have scores that fit the profile. The next chooser must match the rotation before progress can be restored.
    LEDGER["Confirmed hands"] -->|checks order| SCHEDULE{"Valid schedule?"}
    SCHEDULE -->|no| FAIL["Reject ledger"]
    SCHEDULE -->|yes| SCORE{"Compatible scores?"}
    SCORE -->|no| FAIL
    SCORE -->|yes| NEXT{"Chooser matches?"}
    NEXT -->|no| FAIL
    NEXT -->|yes| RESTORE["Restore progress"]
```

<details>
<summary><strong>Legend — What can invalidate the ledger</strong></summary>

- **Schedule** — hand numbers are consecutive, choosers rotate and each seat consumes a contract once. A blind choice for a seat's last contract is rejected.
- **Scores** — points must sum to the contract's pool, each total must follow from the previous total, and the seat allocation must be possible. Blind choices multiply both scoring units and awards.
- **Progress** — `PublicProgress` reconstructs immutable remaining contracts, totals and completed hands. A complete ledger of `8 × player count` hands has no continuation.

</details>

[Ledger validator](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/progress/PublicProgress.java) · [Public progress tests](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/progress/PublicProgressTest.java)

| Contract | Additional allocation requirement |
|---|---|
| Tricks, Queens, Diamonds and Whist | Every score is a multiple of the contract unit. A zero pool requires zero at every seat. |
| King of Hearts and Ten of Clubs | Exactly one seat receives the entire nonzero value. |
| Rentz | Seat values form a permutation of the first awards in the profile, one per player. Ties and zeros retain their multiplicity. |
| Totals | The vector must be achievable by allocating eight tricks and the penalty cards. The queen of diamonds contributes to both categories at the same seat. Each trick contains exactly one card from each player. |

The [Totals allocator](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/progress/TotalsAllocation.java) searches the remaining capture counts and memoizes rejected states. The per-seat bound depends on deck size, with at most 1,728 counter combinations at six players.

An admitted ledger establishes an arithmetic allocation consistent with the schedule and score. A card-level transition audit establishes whether the actual deal, play order and winners were legal.

<a id="configurație-și-trasabilitate"></a>

## Configuration and traceability

| Input | Consumer | Contract |
|---|---|---|
| [Scoring](../../../config/rentz-score-profiles.yaml) | `RuleProfiles` → `ScoreProfile` | Executable typed configuration with a lab identity. A parity check compares it with the Java factory. |
| [Manifest](../../../config/rentz-rules.yaml) | `RuleCatalog.claims` and the binding audit | Status, provenance and references to implementation and components. Strategy has its own inputs. |
| [Observations](../../../config/rentz-reference-observations.yaml) | `RuleCatalog.evidence` | Partial numeric source information with unknowns preserved. These observations cannot create an executable profile on their own. |
| [Hard strategy](../../../config/rentz-hard-policy.yaml) and [contextual profile](../../../config/rentz-contextual-policy.yaml) | `PolicyInputs` → `PolicySettings` | Typed objective, tactics, hypothetical deal count and transition cap. Public evidence is tracked separately from experimental heuristics. |

Every input rejects duplicate keys, unknown fields and extra YAML documents. A rule change requires reconciliation of code, components and status. A binding audit establishes the reference, while correctness and actual execution each require their own evidence.

## Controlled deals

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Controlled first deal and continuation
    accDescr: The validated fixture replaces only the first deal. A separate seed generates later hands, while the player sees its permitted observation.
    FIXTURE[Explicit deal] -->|validates partition| DEAL[OpeningDeal]
    DEAL -->|replaces first deal only| ENGINE[Rentz engine]
    ENGINE -->|projects player's hand| ACTOR[Permitted observation]
    SEED[Continuation seed] -->|deals subsequent hands| ENGINE
```

<details>
<summary><strong>Legend — Controlled first deal and continuation</strong></summary>

- Each seat has eight cards. Their union is exactly the table's deck, with no duplicates or missing cards.
- The copies are immutable. The acting player receives only its permitted observation and cannot reveal cards through a blind choice.

</details>

`fromOpeningDeal` makes small cases reproducible through the public constructor, independent of Android or injected outcomes. The continuation seed affects only subsequent deals. The oracle can inspect the fixture privately while playing strength has its own qualification.

## Android adapter

Composition, geometry and auditing have separate native boundaries. Contract choices, board, score and observations retain Rentz semantics. Whist trump, bidding and series remain specific to Whist.

Android compatibility requires the actual API and runtime. JVM tests cover separate contracts from on-device Java method availability, WebView and native rendering. The [learning protocol](ATF_Learning.md) distinguishes policies, arena evaluation and E2E admission.

### Two ways to reconstruct state

Session resumption and hypothetical simulation reconstruct different states. The inputs and outputs show what a policy can observe and what the oracle can verify.

```mermaid
flowchart LR
    accTitle: Session resumption and hypothetical continuation
    accDescr: The private journal allows valid commands to be replayed. The public ledger and a hypothetical deal allow a continuation to be built for search.
    PRIVATE["Private journal"] -->|validates identity| REPLAY{"Valid commands?"}
    REPLAY -->|yes| SESSION["Resumed session"]
    REPLAY -->|no| REFUSE["Reject restoration"]
    PUBLIC["Public ledger"] -->|admits scores| MODEL["Hypothetical continuation"]
    DEAL["Feasible deal"] -->|fixes hand| MODEL
```

<details>
<summary><strong>Legend — What each path reconstructs</strong></summary>

- **Private journal** — `SessionJson` checks schema, rules, scoring profile and policy. `GameSession.restore` starts from the saved seed and applies the recorded commands in order.
- **Historical fields** — with no `rules`, the reader uses `RENTZ_RULES_V1`. With no `sequenceOpening`, it uses `ACTIVE_MIDDLE`, and an explicitly saved `JACK` is preserved.
- **Refusal** — incompatible identity or an invalid command prevents adoption. The repository preserves the file it read, and the controller can retry a read failure.
- **Continuation** — `fromPublicProgress` reconstructs totals, remaining contracts and chooser, then opens the current hand with a feasible deal and a hypothetical seed for later hands. The policy receives the player's observation, without the private journal.

</details>

[Session reader](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/SessionJson.java) · [Ownership and checkpoint](ATF_Lifecycle.md)

The debug projection excludes the seed and opposing hands. The [Android protocol](../adapters/ATF_Android.md) shows how this interface connects to private journal auditing.
