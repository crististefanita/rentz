<a id="transferul-mecanismelor-de-testare-și-învățare"></a>
# Reusing test and learning mechanisms

## At a glance

This guide explains what Rentz adopted and what another game can reuse. Each game team owns its rules, oracles and policy promotion. Shared libraries supply verification and reporting.

<a id="ce-reutilizăm"></a>
## Reusable mechanisms

| Mechanism | Reuse | Scope |
|---|---|---|
| Shared libraries | Preserve physical JAR/POM pairs and provenance. | The JVM testing API stays outside the game's Android runtime. |
| Test Kit | Classification, evaluated comparisons, lifecycle and the publication interface. | The Rentz test owns the expected value and its meaning. |
| Reporting | The same API and Extent style. | A game-specific publisher can implement its own bidding and scoring vocabulary. |
| Isolation | A disposable checkout, cache and external results. | Rentz owns its data directory and input identities. |
| Presentation | Coordination, accessibility and separation between the model and controls. | Each consumer verifies its own screen model and devices. |

The Whist engine, the original app's algorithm and its assets remain with their owners. Scorecards, trump, bidding and sequences from another game require an explicitly defined Rentz rule before adoption.

<a id="lecții-aplicate"></a>
## Lessons applied

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Shared infrastructure and game-specific rules
    accDescr: Record the confidence of an observation, prove the rule independently, and then adapt the verified domain model to the product.
    OBS[Observation] -->|given a status| CLAIM[Claim]
    CLAIM -->|defines| CASE[Independent component]
    CASE -->|qualifies| MODEL[Domain model]
    MODEL -->|enables| ADAPTER[Product adapter]
```

<details>
<summary><strong>Legend — Shared infrastructure and game-specific rules</strong></summary>

- Test Kit and Reporting preserve the evaluated comparison.
- The new domain defines its own rules and oracle. The same HTML can display different scoring and legal moves.

</details>

- Classify the author's statement, an observation and a hypothesis separately before implementation.
- The executable YAML profile, rule manifest and partial-observation catalog have different readers and limits. An unknown value remains unknown until evidence supports a value or preset.
- The policy receives the player's observation. Opponents' hands stay in the session.
- Public history retains the player and action context, so inference can still use them after a trick closes.
- A refused command preserves state. Closing a hand and dealing again are separate operations.
- A controlled deal checks the entire deck and replaces only the declared deal. Oracle data stays outside the policy's observation.
- Resolving a manifest reference, executing its test and confirming the rule's meaning each require their own evidence.
- Qualify JVM tests and Android APIs separately. The Java language version does not establish device method availability.
- Capture evidence at a fresh path and verify it was produced. A zero exit code alone cannot justify reusing an earlier XML.
- Verify dependency identity and concurrent access independently. A process using cached JARs retains those bytes throughout its run. Reject implicit empty classpath entries.
- A reproducible session can retain the seed and accepted commands privately. Restoration checks schema, profile and policy identity, including compatibility after rule changes.
- Debug observation can synchronize a check. Exercise buttons and cards through their controls while the oracle reads the private log independently.
- The interprocess protocol preserves Unicode independently of the host console. JSON carries escaped labels. Compare their decoded values before operating the UI.
- Monitor progress with numbered, immutable checkpoints. Readers can observe them without racing a single overwritten file. The final test receipt owns the result.

<a id="ce-cere-un-consumator-nou"></a>
## Requirements for another game

Choose the question the new consumer must answer. A fixture can verify a rule and reproduce a decision, while policy evaluation also needs held-out deals.

```mermaid
flowchart LR
    accTitle: Three distinct checks for transferred mechanisms
    accDescr: The game contract fixes observation and oracle. A controlled case verifies the decision, and the arena measures the policy on held-out data before review.
    RULES["Game rules"] -->|define| ORACLE["Independent oracle"]
    RULES -->|limit| OBS["Permitted observation"]
    ORACLE -->|checks outcome| CASE["Controlled case"]
    OBS -->|feeds| POLICY["Policy and budget"]
    CASE -->|qualifies mechanism| ARENA["Paired evaluation"]
    POLICY -->|is measured in| ARENA
```

<details>
<summary><strong>Legend — What each check preserves</strong></summary>

- **Rules and oracle** — define the deck, roles, actions, termination and score units. For the same decision, the oracle starts from the fixture and the policy receives the player's projection.
- **Controlled case** — reconstruct progress from the public ledger and verify continuation quality separately. A public proof can resolve a decision before sampling when its premise can be established.
- **Policy and budget** — compare alternatives on the same feasible worlds and count only worlds completed for every alternative. Separate work consumed from the cap and declare the own-player model, opponents and horizon.
- **Paired evaluation** — change policy only at the evaluated seat and group rotations by deal. Keep the reference, held-out data and negative verdict when the strategic criterion remains unmet.

</details>

Test configuration takes the new consumer's own root and inventory. The [Rentz example for pairs and clusters](../game/ATF_Learning.md#paired-evaluation-evidence) shows what the protocol, summary and verdict retain.

| Regime | Identity and scope |
|---|---|
| Generation | Include game, variant, generator, profile, seed and positions. Identical seeds in different games can produce different deals. |
| Explicit first deal | Keep fixture identity and continuation seed separate. A policy comparison preserves the observed results. |
| Reserved evaluation | A deal already seen remains exposed even after its directory is renamed. |
| Strategic progress | Controlled states provide reproducibility. Qualification also needs fresh evaluation data. |

<a id="aplicare-la-holdem"></a>
Before transferring a mechanism, name the new owner and use the consumer's own fixtures, rule oracle and acceptance checks. Use the [test matrix](../../../atf-tests/test-matrix.md) as a model for locating executable cases and original evidence.

## Applying the approach to Hold’em

Use Hold’em rules to define player observations and the settlement oracle. Start with small cases before playing paired matches.

- The player's observation exposes their hand, the board, stacks, actions and textual history.
- The local arena calls each player's policy with that player's observation, controlled seed and budget.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Responsibility at each boundary
    accDescr: Confirmed rules define both the engine and the oracle. The arena compares policies on separate deal populations before a promotion decision.
    RULES[Confirmed rules] -->|define| ENGINE[Engine and independent oracle]
    ENGINE -->|project| VIEW[Player observation]
    VIEW -->|feeds| POLICY[Policy and budget]
    POLICY -->|compared in| ARENA[Arena with separate deal sets]
    ARENA -->|decides| GATE[Promote or retain reference]
```

<details>
<summary><strong>Legend — Responsibility at each boundary</strong></summary>

- The engine applies the rule. The oracle checks its outcome.
- The arena can see the deal for replay. The policy sees only the player's observation.
- The tuning set permits replay and adjustment. The evaluation set qualifies a frozen candidate.

</details>

| Order | Reused mechanism | What Hold’em must define and verify |
|---|---|---|
| 1. Rules and oracle | [Rule status](../game/ATF_Rules.md#domeniu-și-statut), a profile separate from strategy and refused commands without side effects. | Define stacks, blinds, heads-up order, call amount and raise unit. Distinguish a below-minimum all-in from reopening action. Verify pot eligibility, ties and the odd-chip rule. Confirm variants before implementation. |
| 2. Observation and replay | [Player projection and private log](../game/ATF_Learning.md#informația-permisă), with the same accepted actions after resumption. | Copy observation collections and type the player, street, action, amount and amount convention. Change only opponents' cards, the hidden deck or dealer seed. The same view and separate policy seed must yield the same decision. |
| 3. Components | [Small fixture and negative control](../verification/ATF_Components.md#oracol-și-control-negativ), properties and an evaluator independent of the AI. | Verify chip conservation at every transition, refused commands without state changes, the best five-card ranking against an independent oracle and settlement of pots. Check suit-renaming invariance and replay digest. |
| 4. Policy | [Contextual weights](../game/ATF_Learning.md#reguli-tactice-și-ponderi), explicit limits, a legal fallback and a fixed reference. | Start with deterministic legal decisions. Distinguish hand classification, pot odds, texture and position from equity estimation and weighted opponent ranges. Compare sampling against exact enumeration on small states. |
| 5. Evaluation | [Separate deal sets](../game/ATF_Learning.md#identitatea-distribuirii-și-expunerea), paired comparison and pre-execution refusal. | Freeze rules, generator, policy, budget and metric. Replay each deal at equivalent positions against the same opponents. Aggregate by deal, or by session if stacks carry across hands. Report big blinds per 100 hands, uncertainty, drawdown and cost. |

Adopt shared libraries through local adapters. Thresholds, weights, scores, seeds, replays, Android code and Rentz rules stay with the game. Start locally and verify any transport separately with mocks.

<a id="responsabilități-rămase"></a>
## Remaining responsibilities

[Rentz feedback](../../feedback/ATF_Rentz.md) owns rule confirmation and future integration. Send reusable library or governance API requirements to the common owner identified in [feedback](../../feedback/README.md), with a reproduction and the selected binary identity.
