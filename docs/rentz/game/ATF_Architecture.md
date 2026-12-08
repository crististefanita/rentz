# Rentz domain architecture

## At a glance

The engine applies legal commands and owns the resulting state. Policies decide from permitted observations. Use the [session lifecycle](ATF_Lifecycle.md) for ownership, saving and resuming in Android.

## Boundaries

The Java engine is independent of Android, HTML reporting and the original application's algorithm. ATF uses JDK 21 for testing. The model targets Java 17 and also has a standalone Gradle JVM entry point.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Player and oracle inputs
    accDescr: The player proposes a move from its observation. The engine validates the move and the independent oracle verifies the outcome.
    OBS["Own view"] -->|feeds| POLICY["Player"]
    ENGINE["Game state"] -->|supplies| ORACLE["Oracle"]
```

<details>
<summary><strong>Legend — Player and oracle inputs</strong></summary>

- The engine owns the complete deal.
- The policy receives only the acting player's hand and public facts. The oracle can use additional information independently of that policy.

- The score profile configures the engine. A policy proposes a command from its own view and the engine validates it before applying it.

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

[PublicProgress](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/progress/PublicProgress.java) checks the schedule, pool, ranges, cumulative scores and seat allocation before constructing a continuation. A blind choice multiplies both scoring units and awards.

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

| Session boundary | Contract |
|---|---|
| Restore | Replay the accepted commands with the same profile and policy identity. |
| Debug projection | Excludes the seed and opposing hands. The [Android protocol](../adapters/ATF_Android.md) separates player and oracle inputs. |
