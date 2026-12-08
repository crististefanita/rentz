# Building and evaluating Rentz players

## At a glance

Use a component check for a decision on controlled input and paired evaluation for a policy comparison across deals. Keep candidate, budget and reserved population identifiable in the [evaluation evidence](#paired-evaluation-evidence).

## Scope and limits

Players optimize points under the configured profile using their own hand and public information. Rules and strategy have separate models. Equivalence with the original application's presets is an [open criterion](ATF_RuleSources.md).

| Policy | Subgame choice | Card choice |
|---|---|---|
| Retained baseline, `LabPolicy` | Simple estimate from the player's own ranks. | Lowest rank in negative contracts and highest in positive contracts or sequences. |
| Normal, `RentzPlayer` | Simple baseline choice within its declared limit. | Public tactical rules without simulated opposing deals. |
| Hard, `RentzPlayer` | Compares available games across the same hypothetical deals. | A forced move, the public ace rule or a comparison through hand continuations. |

Hard has explicit hypothetical-deal and transition budgets. The [default policy](../../../config/rentz-policy.yaml) declares the application's tactics and budget. Offline profiles keep the evaluation baseline, local proof, heuristics and full-match evaluation separate.

| Profile | Mechanism under evaluation |
|---|---|
| [Hard with public proof](../../../config/rentz-hard-policy.yaml) | Retains legacy tactics. Short-circuits a decision only for a demonstrable target capture under the hand objective. |
| [Experimental contextual](../../../config/rentz-contextual-policy.yaml) | Adds card cost and penalty disposal to the player's own continuation. A locally correct rule can still hurt match strategy. |
| [Experimental match](../../../config/rentz-match-policy.yaml) | Evaluates the terminal objective with matched budgets. The product default remains separate. |
| [Victory and public captures](../../../config/rentz-victory-policy.yaml) | Uses hand margin until the final hand and final standings thereafter. Adds certain captures and enumeration of small endgames. |

| Objective | Horizon and utility | Boundary |
|---|---|---|
| `HAND_MARGIN` | End of hand, own points minus opponents' mean. | Final match rank is outside the objective. |
| `MATCH_POINTS` | End of match, player's final total. | Maximizing points may favor a different risk from winning the match. |
| `MATCH_WIN_SHARE` | End of match, one divided among tied leaders and zero for everyone else. | A conditional frequency under the sampled deals and continuations. Real-world probability requires calibration. |
| `MATCH_WIN_LAST_HAND` | Hand margin until the final deal. On the final hand, prioritize mean win credit, then distance from the best rival. | Uses the terminal objective only when the current hand closes the match. |
| `MATCH_WIN_PROVEN` | Starts from the hand-margin choice. In short trick endings it can replace that choice with a card guaranteeing first place. | Requires complete proof within budget. Retains the initial choice without it. |

<a id="informația-permisă"></a>

## Permitted information

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Hypothetical deals and private cards
    accDescr: Public evidence constrains the sampled deals. Actual opponents' cards and the deal seed stay with the arena oracle.
    OBS[Player hand and public events] -->|constrain| KNOW[Feasible card assignments]
    KNOW -->|construct| WORLDS[Shared hypothetical deals]
    WORLDS -->|compare choices at the declared horizon| ROLL[Hand or match continuations]
    ROLL -->|measure points| DECIDE[Legal decision]
    SECRET[Actual opponents' cards and deal seed] -->|remain with| ORACLE[Arena oracle]
```

<details>
<summary><strong>Legend — Hypothetical deals and private cards</strong></summary>

- The policy receives `Observation`. The match object, generator and arena files belong to other roles.
- The simulator can follow the consequences of a hypothetical deal. It never learns the actual opponents' cards from that construction.

</details>

| Public fact | Constraint | Boundary |
|---|---|---|
| Played card | Remove that card from the unknown set and assign it to the public actor. | Other cards of the same rank remain possible. |
| Discard outside the led suit | The actor cannot hold the led suit among the remaining cards. | A suit the actor was free to discard cannot be inferred absent. |
| Pass in Rentz | The actor held no playable card on the board at that moment. | Later moves can open additional continuations. |
| Hand size | Constrains the capacity of each seat. | Does not identify ranks by itself. |
| Public hand history | Reconstructs totals, rotation and subgames remaining to each chooser. | Actual opposing cards and the real deal seed remain private. |

`KnowledgeSampler` matches cards to available seats in randomized order and replays candidate deals that satisfy the constraints against public history. This establishes feasibility. Uniform sampling, calibrated probabilities and opponent intentions require separate evidence.

The victory profile also tries enumeration when at most six cards remain unknown.

- Build distinct assignments that respect hand sizes and suits excluded by public play.
- Use the full enumeration when all alternatives fit within the deal and transition budgets. Otherwise fall back to sampling.
- Limit enumeration to the current hand, including a hand that ends the match.

### Prove victory in the final tricks

On the last hand, when each seat has at most two cards and the actor has two legal moves, Hard can examine remaining deals and every legal response. It changes the margin choice only if that choice fails to guarantee first place and the alternative wins outright in every continuation. The existing engine checks following suit, trick winners and scoring, including closure on target capture.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Proof before switching a card
    accDescr: Evaluate legal responses in compatible deals. Replace the initial choice only when the alternative is certified within the remaining budget.
    BASE[Hand-margin choice] -->|starts| WORLDS[Compatible deals]
    WORLDS -->|constrain| PLAYS[Legal responses]
    PLAYS -->|determine| RANK[Final score per continuation]
    RANK -->|certifies an alternative| MOVE[Switch card]
    RANK -->|keeps original choice| BASE
```

<details>
<summary><strong>Legend — Proof before switching a card</strong></summary>

- The proof uses the budget remaining after search, capped at 4,096 transitions.
- It applies to trick-taking contracts.
- The public-capture profile has a separate evaluation.

</details>

<a id="reguli-tactice-și-ponderi"></a>

## Tactical rules and weights

| Context | Mechanism | Interpretation |
|---|---|---|
| Negative contract, actor void in led suit | Discard an available penalty. At equal penalty, protect low exit cards and prefer shorter suits when opponents still hold them. | Count higher and lower unseen cards of the suit. |
| Negative contract, every legal card of the suit loses | Play the highest card certain to lose. Under a queen, play the jack and retain a smaller card. | Normal applies the rule directly. Hard closes the decision from the public trick. |
| Negative contract, leading the trick | When every remaining opposing card of the suit is higher, lead the highest safe loser. | Retains low ranks for later tricks. Hard may compare continuations. |
| Negative contract, last actor forced to win | Minimize the cost of the played card. At equal cost discard the higher strength. | Penalties already on the table are common to every alternative. |
| Ten of Clubs with public proof | With no higher unknown club outside the hand, use the winning play to capture the target. | Under `HAND_MARGIN`, proof closes the decision without sampling. It does not certify the full-match horizon. |
| Positive Whist, final seat | Win with the lowest available winner. | The completed trick verifies the rank. |
| Ten of Clubs, unwinnable trick | Retain the target when another legal discard exists. | A local rule. Future capture remains uncertain. |
| Sequences | Weight connected cards in the player's hand, opened ends and how close a skipped actor is to finishing. | These features are recomputed from context. |
| Legal ace in sequences | Play the ace for an extra turn while preserving the other legal continuations. | A public shortcut in the lab variant. |

In the victory profile, a remaining higher card can threaten the current trick only if a later seat could hold it.

- In Whist, the lowest certain winner breaks ties between equal estimates. Search also considers losing the trick to retain winners.
- In Ten of Clubs, a certain capture closes the decision when the target is already in the trick or is the card being played.

The candidate fixes the coefficients in `PolicySettings`. Context changes after a move. Outcomes do not automatically rewrite the coefficients.

| Input | Actual use |
|---|---|
| Strategy YAML | `PolicyInputs` validates the schema, parameters and code/test bindings. The baseline schema is checked against the factory. The candidate schema separately declares its complete objective. |
| JVM arena | The protocol pins the policy file, objective, budget and families before data exposure. `HARD_REFERENCE` is a retained evaluation baseline. The menu exposes Normal and Hard. |
| Android application | Uses `PolicySettings.defaults()` from the APK with `PUBLIC_VOID_AWARE` tactics. `handMarginReference()` remains the comparison policy. |

Changing defaults requires updating the configuration, factory and parity check, then rebuilding the candidate. A different profile supplied explicitly to the engine has a separate evaluation identity.

```text
utility  = own_points − mean_opponent_points
estimate = mean_utility_across_deals
choice   = estimate − risk_weight × standard_deviation
```

Every alternative in one decision uses the same hypothetical deals. The formula uses the declared objective's utility. Only `HAND_MARGIN` uses the margin expression on the first line.

## Full-match horizon

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Full-match rollouts
    accDescr: Restore public totals and the remaining portfolio, then score each candidate to the end using the same hypothetical continuation seed.
    LEDGER[Immutable public results] -->|restore totals and remaining choices| RESTORE[Validated hypothetical state]
    SAMPLE[Player hand and feasible deal] -->|supply current deal| RESTORE
    RESTORE -->|applies choice and public events| FUTURE[Tactical play to completion]
    SHUFFLE[Hypothetical seed shared across choices] -->|deals future hands| FUTURE
    FUTURE -->|scores final objective| UTILITY[Comparable utility]
```

<details>
<summary><strong>Legend — Full-match rollouts</strong></summary>

- `fromPublicProgress` validates rotation, portfolio, pool, seat allocation and cumulative points from the public ledger.
- `FullMatchRollout.restore` checks totals and replays the current hand.
- Missing complete history rejects the match objective.
- [Ledger contract](ATF_Architecture.md#admiterea-scorurilor-din-registru)

</details>

| Mechanism | Contract and boundary |
|---|---|
| Subgame allocation | The current choice leaves the chooser's portfolio. The continuation consumes all remaining choices in legal order. |
| Shared future | Alternatives receive the same future hypothetical deals derived from the sampler. The actual seed is private. |
| Simulated actors | The player's continuation may use new tactics. Opponents retain the declared legacy tactical model and see only their own hypothetical hands. There is no recursive Hard search or access to the actual opponent's difficulty. |
| Cost | Cap hypothetical deals and transitions per decision. Record actual work and elapsed time separately. |
| Equal utility | Full-match objectives use margin against the leader only when primary estimates tie within numeric tolerance. |
| Validated history | The ledger establishes internal consistency. Historical card-by-card legality requires its own transition audit. |
| Model error | Longer continuations may amplify poor tactics or deal variance. A longer horizon alone establishes no advantage. |

[Situational regressions](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzMatchStrategyTest.java) distinguish points from victory, public advantage from current cards and permitted observation from private facts. Tactical components separately retain penalties, pass, ace and finish boundaries.

## Budget and comparability

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Equal limits and actual work
    accDescr: Keep only batches completed for every choice. Stop symmetrically and use the explicit fallback if none is complete.
    LIMIT[Declared limits] -->|cap transitions| BATCH[One deal shared by all choices]
    BATCH -->|confirms all continuations| COMMIT[Comparable estimates]
    BATCH -->|rejects incomplete batch| STOP[Symmetric stop]
    STOP -->|keeps completed batches| COMMIT
    STOP -->|without a complete batch| FALLBACK[Explicit public tactic]
```

<details>
<summary><strong>Legend — Equal limits and actual work</strong></summary>

- `RolloutBudget` counts the choice, public replay and forward transitions of the continuation.
- Sampling, object allocation and CPU time have separate costs. Measured duration remains visible.

</details>

| Boundary | Contract |
|---|---|
| Shared batch | A deal contributes only after every alternative completes. A favorable prefix for the first card cannot enter the mean. |
| Budget exhausted | Use complete shared batches. With none, report the public fallback and exclude partial estimates. |
| Decision receipt | Record requested and completed deals, alternatives, transitions, cap and exhaustion. Forced moves and public proofs record only work actually performed. |
| Comparable settings | Match maximum deals, transition cap and risk. Also report actual consumption, fallbacks and decision time. |
| Long horizon | It may use far more transitions under the same caps. Latency and precision can differ even with equal parameters. |
| Reproducibility | Old profiles retain legacy tactics. The strategy schema identifies objective, tactics and cap. A new candidate has no implicit effect on the product default. |

## Improvement and evaluation

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Freeze the candidate before evaluation
    accDescr: Development deals guide focused regressions. Evaluate the pinned candidate on fresh deals tracked by the exposure register.
    DEV[Development deals] -->|locate loss| QUESTION[Decision to investigate]
    QUESTION -->|narrows| CASE[Focused regression]
    CASE -->|qualifies| FREEZE[Frozen source and protocol]
    FREEZE -->|pass exposure register| FRESH[Fresh evaluation]
    FRESH -->|shows improvement or regression| REVIEW[Review decision]
```

<details>
<summary><strong>Legend — Freeze the candidate before evaluation</strong></summary>

- The registry records exposure before the run, including interrupted attempts.
- Changing a candidate or directory name cannot reopen exposed deals. They remain available for diagnosis under their original role.

</details>

<details>
<summary><strong>Validation conditions</strong></summary>

The registry uses a closed schema. Duplicate keys, extra documents, coerced types and unknown fields are rejected before writing. Invalid input preserves existing bytes. The [validation regressions](../../../atf-tests/src/test/java/atf/rentz/EvaluationRegistryValidationTest.java) compare each refusal with a valid neighbor and the record of previous exposures.

</details>

| Mechanism | Check |
|---|---|
| Paired comparison | For Hard, replace only the evaluated player with legacy Hard at the same seat. Keep opponents and deal identical. The Normal family describes the opponents. |
| Game correctness | `OfflineGameAudit` independently recomputes public legality, winning player, points and termination. |
| Data identity | Game namespace, generator version, player count and effective generator state. Retain the original seed for reproduction and identify candidate source separately. |
| Promotion | Require `FRESH_EVALUATION`, both Normal and retained Hard families, a positive lower bound on the primary objective and no win-credit regression in either family. Unequal budgets, absent families or insufficient data reject promotion. |
| Retention | The summary keeps every comparison. Full journals are retained for representative losses and one contrasting win. |
| Diagnosis | A loss alone cannot label a move incorrect. A regression requires a rule, invariant or independent comparison. |

<a id="paired-evaluation-evidence"></a>

### Read a paired evaluation

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: From one Hard comparison to one seed cluster
    accDescr: The candidate and legacy Hard share a deal and seat. The arena records a delta for that pair and groups all seat rotations of the deal into one cluster per opponent family.
    START["Same deal and seat"] -->|uses| CANDIDATE["Hard candidate"]
    START -->|uses| CONTROL["Legacy Hard"]
    CANDIDATE -->|compares| PAIR["Paired delta"]
    CONTROL -->|compares| PAIR
    PAIR -->|groups rotations| CLUSTER["One seed cluster"]
```

<details>
<summary><strong>Legend — Pair and cluster</strong></summary>

- **Pair.** Keep the scoring profile and opponent policies fixed within the family. Compare the candidate and legacy Hard from the same seat.
- **Cluster.** At a four-player table, the four seat rotations of a deal contribute one statistical unit per opponent family. Bootstrap resamples these units. [Cluster tests](../../../atf-tests/src/test/java/atf/rentz/evaluation/ClusteredEvaluationTest.java)

</details>

| Read in order | What it answers |
|---|---|
| `protocol.json` | Which candidate, opponent families, seeds and limits did the run declare? |
| `summary.json` | What changed for each pair? Read the lower bound for the declared metric and check win credit for each family. |
| `admission.json` | Does the evidence match trusted inputs, and does it qualify the policy for promotion? [Admission tests](../../../atf-tests/src/test/java/atf/rentz/ArenaAdmissionTest.java) |
| `arena-extent.html` | What criteria and metrics were reported for each family? The CLI writes Extent after the consistency check passes. |

Use the retained candidate journal to locate a public state that reproduces a decision. A focused regression checks that state against its rule and a neighboring case.

The arena qualifies policy evidence. [Delivery qualification and the proposed LangGraph review](../verification/ATF_Qualification.md#recovering-qualification) cover the release receipts.

<a id="identitatea-distribuirii-și-expunerea"></a>

### Deal identity and exposure

[DealSeed](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/deal/DealSeed.java) defines identity for `jvm-shuffle-eight-cards-v1`. The low 48 seed bits identify its effective initial state. Identical state and player count repeat the stream of deals.

| Boundary | Rule |
|---|---|
| Protocol and batch | Two values with the same effective state reject the batch before simulation. Direct registry admission performs the same check. |
| History | The registry reads v1 history and preserves entry order during v2 migration. Rejection retains old bytes, including histories with multiple labels for one state. |
| Development | Intentional replay of the same original seed is permitted when all matching exposures were for development and have the same label. |
| Reserved evaluation | The arena requires a reviewed v2 registry bound to the shared path. Prior exposure for the same table rejects fresh evaluation. A reserved state cannot later be reused for development. |
| Aggregation | `ClusteredEvaluation` rejects aliases before bootstrapping and groups all rotations of the same state. The minimum is eight clusters, with a correction for the declared family count. |

The arena and native launchers use the common registry under the installation's data root. Both the arena launcher and Java entry point reject alternative paths. A copied v2 registry stays bound to its original destination.

- **Review.** Verify exposures, name the reviewer and keep the decision reference. An empty history requires an explicit clean-install review.
- **Migration.** Atomic initialization retains existing entry order. The review may append exposures. [Initialization command](../../../atf-tests/README.md#inițializarea-registrului)

Define deal equivalence and history handling before changing the generator.

#### Exposure during native qualification

| Stage | Contract |
|---|---|
| Before dealing | Under the same lock, the launcher creates a marker in the shared registry. Outstanding native exposures block reserved evaluation. |
| Journal available | At capture, `bind-exposure` binds the journal's SHA-256 to its token. `complete-exposure` verifies the bytes and registers the seed, player count and hash. Release the marker after the atomic write. Register a history journal before loading it. |
| Publication | The receipt retains journal name, SHA-256 and token. The reporter verifies the evidence and preserves access to historical receipts. |

For a path that starts a match or loads a journal, use a component result that qualifies the native adapter. Set `ComponentRun` when the build does not declare the directory. Help-only paths expose no deals.

- **Resume.** Rerun `complete-exposure <journal> <registry> <token>` through the qualified classpath. An existing row with the same token and SHA-256 is recognized after marker release. Other runs retain their leases.
- **Interrupted before binding.** Verify the original journal in the run evidence, then call `bind-exposure <registry> <token> <sha256>`. Retain the marker if the capture is missing or uncertain.
- **Recover an old marker.** A plain-token marker requires the same capture check. If the registry already has an exposure under that token, the verified binding must also confirm its recorded seed and player count.

[Registry components](../../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java) check a foreign journal, changed bytes, rejection of a deal alias and recovery after writing.

| Interpretation | Rule |
|---|---|
| Primary objective | Choose margin difference, final points or win credit before exposure. Other metrics remain secondary. |
| Uncertainty | A finite, deterministic bootstrap supplies a one-sided bound. Its scope excludes undeclared adaptive trials. |
| Insufficient data | The lower bound is `null`. Seat rotations cannot increase the number of independent deals. |
| Retained baseline | Fix baseline tactics and weights. `matchedReferenceSettings` aligns deal count, risk and transition cap with the candidate. The comparison profile stays outside the menu. |
| No promotion | A report can reject strategic progress even when all transitions are legal and all components pass. The product baseline is retained. |
| Identity | The summary records policy, effective settings, frozen source and classpath. An APK requires its own identity, separate from JVM evaluation. |

## Admit replayed results

The gate compares each arm's score and opponent sum with conservative bounds from the trusted profile. The schedule includes all eight contracts for each chooser, repeated penalties in Totals and possible doubling. The opponent sum accounts for shared card contributions and possible finish awards. [Boundary regressions](../../../atf-tests/src/test/java/atf/rentz/ArenaAdmissionTest.java)

These bounds eliminate impossible magnitudes. The transition audit establishes the actual result.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Admission from trusted inputs
    accDescr: Trusted context determines the expected identity. Complete pairs are used to recompute the evaluation and decide admission.
    EXPECTED[Trusted context] -->|checks| ID[Declared identity]
    RESULT[Received result] -->|supplies| ID
    ID -->|admits| PAIRS[Complete set of pairs]
    PAIRS -->|recomputes| AGG[Clusters, costs and evaluation]
    AGG -->|separates| VERDICT[Consistency and promotion]
```

<details>
<summary><strong>Legend — Admission from trusted inputs</strong></summary>

- [PromotionAdmission](../../../atf-tests/src/main/java/atf/rentz/arena/PromotionAdmission.java) receives the protocol, source SHA-256 and policy read from trusted inputs.
- The result cannot define its own acceptance baseline.
- The CLI producer verifies this boundary before publication and records its verdict in `admission.json`.

</details>

<details>
<summary><strong>Implementation and checks</strong></summary>

```text
Requested profile + protocol → settings with experiment budget
                              ├→ objective → metric across deals
                              └→ effective policies → actors → paired games
Trusted inputs → same resolution → compare with summary and cost
```

| Actor | Configuration used in play |
|---|---|
| HARD | Requested profile with the protocol's deal count. |
| HARD_REFERENCE | Legacy tactics, `HAND_MARGIN` search objective and baseline weights. Deal count, risk and transition cap match the requested profile. |
| NORMAL | Heuristic policy without hypothetical-deal search. |
| BASELINE | Deterministic `LabPolicy` choices without hypothetical-deal search. |

For a search candidate, the control uses HARD_REFERENCE at the evaluated seat. For other candidates it uses the family policy at every seat. Extent displays the requested profile separately from the actual actors. It compares caps when both evaluated actors use search.

</details>

| Input or stage | Contract |
|---|---|
| Independent context | The protocol and qualified source come from verified receipts. Read policy and scoring profile from the pinned snapshot. Construct `Expected` from those inputs. |
| Complete declaration | `declaredProtocol` records candidate, order, seeds, players, deal count, retention and policy file. A historical summary without it is readable but ineligible for retrospective admission. |
| Effective configuration and policy | The protocol overrides the deal count. [ArenaPolicies](../../../atf-tests/src/main/java/atf/rentz/arena/ArenaPolicies.java) binds the objective to the candidate actor and, for each family, opponents and control. Admission rejects summaries missing this declaration. |
| Executed scoring profile | The summary, retained games and Extent record the typed profile used for both arms. Admission compares penalties, rewards and award order with the trusted profile. A historical summary lacking it remains readable and ineligible. |
| CLI launch | The hash-verified manifest must include the score file. Its frozen profile configures the run and provides the independent acceptance expectation. |
| Pairs | Require exactly one pair per family, seed and seat. Check actors, margin difference, credit and costs before aggregation. |
| Margin and credit | Margin is seat score minus the opponent mean. Credit is zero for a loss and 1/k when k players share first place. A positive margin can accompany a loss. Positive credit at zero margin requires a tie across the table. |
| Numeric score filters | In each arm, the final score and the opponent sum implied by the margin must be multiples of the common divisor of the trusted profile's contributions. The opponent sum must be integral. Zero contributions require a table-wide tie. |
| Opponent deficit | For a leader with positive credit, each lower-ranked seat contributes at least one scoring step to the total deficit. Admission computes the deficit from the verified integer sum. |
| Recalculation | [FamilyAnalysis](../../../atf-tests/src/main/java/atf/rentz/arena/FamilyAnalysis.java) rebuilds aggregates, costs, clusters and bootstrap from pairs. It compares the complete result, including the received `promotes` flag. |
| Retention | Journal names must match the protocol's declared selection. External file bytes have a separate integrity check. |

| Verdict | Interpretation |
|---|---|
| Inconsistent | Reject before interpreting progress. The diagnostic identifies the violated boundary. |
| Consistent, no promotion | Data is complete but the phase is development, evidence is insufficient or a strategic criterion failed. A strategic loss is a valid experiment outcome. |
| Consistent, eligible | Only fresh evaluation passing the existing strategic criteria in every family is eligible. Admission neither changes thresholds nor selects the product profile. |

[Admission components](../../../atf-tests/src/test/java/atf/rentz/ArenaAdmissionTest.java) retain a complete valid neighbor and independent corruptions of identity, population, budget and aggregates. The public promotion API requires explicit context. Calls without `Expected` are unsupported.

Admission verifies the structure and consistency of declared pairs. Provenance, runtime inventory and card-by-card replay have separate contracts. A fabricated dataset can be arithmetically consistent.

## Bring a policy into the product and UI

| Stage | Criterion before extending scope |
|---|---|
| Engine and policies | Passing components, permitted observation, bounded cost and validated offline games. |
| Local application | The Android adapter uses the default factory and `RentzPlayer` interface. The full candidate remains offline. The debug codec does not yet carry `completedHands` to an external player. Promotion needs separate integration and qualification. |
| Original application | Identify package and profile, establish a usable screen and retain unresolved rules as open. |
| E2E | Start and play scenarios through the interface under an exclusive lease. Preserve data and display, retain native captures and compare scores with the oracle. |

Offline games and injected results keep their own execution identities. The [transfer guide](../delivery/ATF_Transfer.md) records reusable lessons. [Components](../verification/ATF_Components.md) and [feedback](../../feedback/ATF_Rentz.md) own checks and active gaps.

## Refactor mechanisms independently

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Boundaries in paired evaluation
    accDescr: Restore public progress, simulate common deals, aggregate full batches and compare policies in paired evaluations.
    LEDGER[Public ledger] -->|validates| RESTORE[Restored progress]
    RESTORE -->|feeds| MATCH[Game transitions]
    MATCH -->|simulate| WORLDS[Shared hypothetical deals]
    WORLDS -->|aggregate atomically| MOMENTS[Estimates]
    MOMENTS -->|feed| FAMILY[Paired evaluation]
```

<details>
<summary><strong>Legend — Boundaries in paired evaluation</strong></summary>

- Public progress validates the schedule and profile.
- Game continuation and search resources have separate responsibilities.

</details>

<details>
<summary><strong>Implementation and checks</strong></summary>

| Responsibility | Implementation and invariant |
|---|---|
| Public progress | [PublicProgress](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/progress/PublicProgress.java) admits allocations consistent with schedule and profile. It copies public data into immutable structures. |
| Transition | [RentzMatch](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/RentzMatch.java) keeps its facade. Sequence and trick paths remain distinct. |
| Evaluation | [DecisionEvaluator](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/search/DecisionEvaluator.java) preserves deal–alternative order, hypothetical seed and transition budget accounting. |
| Estimates | [DecisionMoments](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/search/DecisionMoments.java) admits only complete batches. Stable order, risk and tie-breaking remain explicit. |
| Experiment | [FamilyAnalysis](../../../atf-tests/src/main/java/atf/rentz/arena/FamilyAnalysis.java) aggregates rotations, metrics and costs independently of simulation and I/O. OfflineArena owns execution, exposure registration and retention. |

</details>

Retain a compiled baseline before refactoring and compare public observations, moves, estimates, scores, completed hypothetical deals, fallbacks and actual transitions. Measure time separately. An identical match alone cannot replace situational regressions.

Keep the protocol, source and comparison results in the external store. Aggregation and infrastructure can evolve independently of YAML profile promotion. The [transfer guide](../delivery/ATF_Transfer.md) preserves this boundary for other games.
