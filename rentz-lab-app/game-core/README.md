# Rentz rules engine

## At a glance

This Java model owns dealing, eight subgames, sequences, rotation, rejection and scoring under an explicit profile. Its production code runs independently of Android and ATF.

## Packages and dependencies

| Package | Responsibility |
|---|---|
| [`ro.rentzlab.core`](src/main/java/ro/rentzlab/core/) | Vocabulary, match state, legal moves, sequences and score. |
| [`ro.rentzlab.core.progress`](src/main/java/ro/rentzlab/core/progress/) | Public ledger validation and portfolio reconstruction. |
| [`ro.rentzlab.ai`](src/main/java/ro/rentzlab/ai/) | Player port, tactics, inference and search over the observation and engine API. |
| [`ro.rentzlab.ai.search`](src/main/java/ro/rentzlab/ai/search/) | Shared deal batches and a deterministic transition budget, under the public observation boundary. |
| [`ro.rentzlab.ai.tactics`](src/main/java/ro/rentzlab/ai/tactics/) | Public evidence for targets and local cost rules. The score oracle is independent. |

YAML rule aliases resolve via the typed public-class registry. [Source governance](../../config/java-source-layout.json) declares roots and dependency directions. A class move preserves points and policy weights.

## Contracts

| API or mechanism | Responsibility |
|---|---|
| `Card.deck` | Distinct deck with eight cards per seat. |
| `OpeningDeal`, `RentzMatch.fromOpeningDeal` | Controlled, validated and immutable first deal. Continuation uses a separate seed. |
| `RentzMatch.fromPublicProgress` | Restores score and choices from the validated ledger, with a hypothetical current deal and future. |
| `TrickRules` | Following suit and choosing the winner without trump. |
| `RentzBoard` | Contiguous sequences by suit. |
| `ScoreProfile` | Trick points, finish awards by table size, doubling and safe numeric range. |
| `ScoreSettlement`, `ScoreStandings` | Immutable projections for Android and Web hand results and final standings. |
| `RentzMatch` | Phases, choices, actions, public events and history. |
| `LabPolicy` | Baseline using only the actor's observation. |
| `RentzPlayer` | Stable Normal and Hard player port over the actor's observation. |
| `TacticalPolicy` | Negative targets, conservation of card strength and Rentz continuations. |
| `KnowledgeSampler` | Unknown cards, absent suits, passes and feasible deals. |
| `SearchPolicy`, `PolicySettings` | Common hypothetical deals, declared objective, hand or match horizon, budget and weights. |
| `MatchUtility`, `FullMatchRollout` | Final utilities and hypothetical continuation from public history. Evaluated as an offline candidate. |
| `DecisionMoments` | Complete batches, risk and stable tie-breaking. Deal generation, I/O and the player port are separate. |
| `DecisionEvaluator`, `RolloutBudget` | Retain only fully evaluated deals for all alternatives, stop symmetrically and use an explicit public fallback. |
| `TargetTactics` | Publicly provable target capture and penalty of the actor's own card. The opponent continuation uses the declared legacy model. |

`laboratory()` is the provisional lab profile. [Rules](../../docs/rentz/game/ATF_Rules.md) own semantics and limits. The [manifest](../../config/rentz-rules.yaml) records the confidence level of each claim.

## Verification

Run from the project root using PowerShell 7, JDK 21, Maven and the prepared cache. No Android SDK is needed for this collection.

~~~powershell
.\scripts\run-rentz-components.ps1 -Collection learning
~~~

[Infrastructure](../../docs/rentz/delivery/ATF_Infrastructure.md) creates a registered copy and retains results externally.

The `learning` collection checks policies and arena protocol. Maven `quick` runs the declared selection of engine units. `regression` runs every engine unit suite and needs the SDK for the app’s Android JVM phase.

| Family | Verification |
|---|---|
| [Scoring profile](src/test/java/ro/rentzlab/core/score/ScoreProfileUnitTest.java) · [Deal seed](src/test/java/ro/rentzlab/core/deal/DealSeedUnitTest.java) | Unit cases for award tables, exact score limits, trick inputs and aliases of the same deal state. |
| [Settlement breakdown](src/test/java/ro/rentzlab/core/score/HandScoringUnitTest.java) · [Public ledger](src/test/java/ro/rentzlab/core/progress/PublicProgressUnitTest.java) | Unit cases for the finishing order, score categories, cumulative history and the last available contract. |
| [Journal rules identity](src/test/java/ro/rentzlab/core/deal/DealEndingUnitTest.java) | Unit cases for the recorded deal ending, its canonical version and refusal of an unknown identity. |
| [Card contract](src/test/java/ro/rentzlab/core/card/CardUnitTest.java) | Unit cases for rank and suit labels and rejection of invalid ranks and table sizes. |
| [Shared score projection](src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java) | Unit cases for confirmed score rows and seat order when an older result has no breakdown or the finishing order is invalid. |
| [Rules](src/test/java/ro/rentzlab/core/RentzRulesTest.java) | Deck, tricks, choice, blind choice and simulated games. |
| [Sequences](src/test/java/ro/rentzlab/core/RentzSequenceTest.java) | Turn boundaries, completion and public memory. |
| [Scoring](src/test/java/ro/rentzlab/core/RentzSettlementTest.java) | Captor, independently recalculated contributions and pools, finishes and reset. |
| [Boundaries](src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) | Controlled deals and rejection without mutation. |
| [Policy settings](src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java) | Unit cases for legal budget endpoints and rejected weights or missing choices. Runs in Maven regression and in hosted Quick Gradle when engine tests change. |
| [Players](src/test/java/ro/rentzlab/core/RentzAiTest.java) | Tactical rules, feasible worlds and stable decisions for the same observation. |
| [Hard refinement](src/test/java/ro/rentzlab/core/RentzHardRefinementTest.java) | Publicly provable targets, uncertainty, local cost and budget across complete alternatives. |

A simulated match is domain integration. Smaller components keep independent expectations and verify rejection without mutation. [Test strategy](../../docs/rentz/verification/ATF_Components.md)

[Offline learning](../../docs/rentz/game/ATF_Learning.md) owns policy evolution. Hard uses a finite search budget and tactical continuations.
