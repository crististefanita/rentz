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

<a id="data-transfer-boundaries"></a>

## Which data moves between processes?

The transfer model depends on the consuming process. Rentz declares `android:allowBackup="false"`. Session loading is local, and controlled Android tests have their own capture and replay route.

```mermaid
flowchart LR
    accTitle: Choosing data for resumption, diagnosis or qualification
    accDescr: Resumption reads the private checkpoint. Diagnostics read the actor projection. Qualification keeps original captures with their receipts.
    NEED{"What must the reader do?"}
    NEED -->|resume| PRIVATE["Private checkpoint and replay"]
    NEED -->|observe turn| DEBUG["Debug projection"]
    NEED -->|qualify run| EVIDENCE["Originals and receipt"]
    EVIDENCE -->|cites capture identity| REVIEW["Independent reread"]
```

<details>
<summary><strong>Legend — What each reader can infer</strong></summary>

- **Private checkpoint** — restore only through the supported schema, identity and legal replay. Seed, accepted commands and profile progress belong in this boundary.
- **Debug projection** — use the public state and human seat view to synchronize the test. Exercise controls through the UI and read the private log separately for a replay oracle.
- **Original capture** — keep the source and attempt identity, original path and SHA-256 with the receipt. An observation from a reference app is evidence for its own run and format.

</details>

[Android manifest](../../../rentz-lab-app/app/src/main/AndroidManifest.xml) · [Checkpoint contract](../game/ATF_Lifecycle.md#citirea-checkpoint-ului) · [Evidence retention](ATF_Retention.md) · [Proposed LangGraph evidence review](../verification/ATF_Qualification.md#langgraph-evidence-review)

### Loading an isolated history fixture

The history test loads a qualified journal into the isolated `ro.rentzlab.app.uisanity` package. It reads the installed file back before checking the UI.

```mermaid
flowchart LR
    accTitle: Loading an isolated history fixture
    accDescr: The history test records exposure before copying the fixture. The installed bytes must match its qualified hash before UI assertions can use the replay.
    FIXTURE["Qualified history journal"] -->|records exposure| EXPOSE["Confirmed registry entry"]
    EXPOSE -->|stages in isolated package| COPY["Installed checkpoint"]
    COPY -->|rereads| SAME{"SHA-256 matches?"}
    SAME -->|no| STOP["Fail the run"]
    SAME -->|yes| UI["Replay and check visible history"]
```

<details>
<summary><strong>Legend — Which receipt proves which step</strong></summary>

- **Exposure** — the launcher records the journal as development evidence before loading it. The fixture identity comes from the qualified components.
- **Readback** — the test stops the isolated package before staging and compares the installed journal with the fixture SHA-256. A match proves which bytes reached the package.
- **Replay** — the app still applies its normal checkpoint decoder. The UI checks confirm visible history independently of the readback hash.

</details>

The legacy prototype driver checks a separate contract for an already installed app. It verifies repeatable archives of the app’s `files` directory and checks the restored archive by SHA-256. It refuses to upgrade an installation with nonempty saved files pending separate migration qualification. [Isolated history launcher](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Legacy sanity launcher](../../../atf-tests/tools/run-android-sanity.ps1)

### When does a capture count as exposure?

A copied journal can reproduce an observed hand. Once the deal has been exposed, it cannot qualify as held out under another file name or seed alias.

```mermaid
flowchart LR
    accTitle: Transferring a native journal to the exposure registry
    accDescr: The launcher reserves exposure before play or controlled replay. The pending marker remains when capture identity is uncertain. A verified capture is recorded before releasing the marker.
    NATIVE["Native run or controlled replay"] -->|reserves before exposure| PENDING["Pending token"]
    PENDING -->|checks original bytes| CAPTURE{"SHA-256 bound and verified?"}
    CAPTURE -->|no| HOLD["Keep pending and block held-out run"]
    CAPTURE -->|yes| ENTRY["Record deal identity"]
    ENTRY -->|commits before release| DONE["Release token"]
```

<details>
<summary><strong>Legend — What persists after the transfer</strong></summary>

- **Pending** — qualifying a native game or history replay uses the common registry. A held-out arena refuses a run while any native exposure remains unresolved.
- **Bound capture** — `bind-exposure` records SHA-256 for the token, and `complete-exposure` verifies the bytes and records seed, player count and hash. The same token and capture can be retried after the atomic write.
- **Identity** — Rentz compares the effective 48-bit generator state for the same table size. Keep the reviewed registry at its canonical path, including past exposures, before starting held-out evaluation.

</details>

[Exposure protocol](../game/ATF_Learning.md#identitatea-distribuirii-și-expunerea) · [Registry controls](../../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

<a id="lecții-aplicate"></a>
## Lessons applied

Transfer a claim with the source that supports it and a test capable of rejecting it.

```mermaid
flowchart LR
    accTitle: Moving from an observation to an executable check
    accDescr: A claim needs an explicit basis and an independent negative control. If they hold, the new domain can adopt its own verified rule.
    OBS["Observation or statement"] -->|classifies| CLAIM{"Basis for an executable rule?"}
    CLAIM -->|no| PENDING["Keep claim open"]
    CLAIM -->|yes| CASE{"Independent positive and negative checks?"}
    CASE -->|no| PENDING
    CASE -->|yes| ADAPT["Qualify local rule and adapter"]
```

<details>
<summary><strong>Legend — What travels with the claim</strong></summary>

- **Basis** — preserve the difference between author statement, observation and hypothesis. A YAML profile, rule manifest and partial-observation catalog each serve a distinct reader.
- **Checks** — resolving a manifest reference, running the test and confirming the rule's meaning are separate checks. Test Kit retains the evaluated comparison, and the new game supplies the oracle.
- **Adapter** — verify rejected commands preserve state, use a fresh path for each capture and compare original evidence. Qualify JVM and device APIs separately.

</details>

| Boundary | Contract to carry forward |
|---|---|
| Replay and observation | The public history keeps actor and action context after a trick closes. Keep the seed and accepted commands in the private replay. Validate the entire deck for a controlled deal and replace only the declared deal. |
| Process and files | Preserve Unicode labels independently of the console and compare their decoded values before operating the UI. Numbered immutable checkpoints show progress; the final receipt supplies the verdict. |
| Runtime and cache | Pin dependency identity and refuse implicit empty classpath entries. Protect the cache separately while a process uses its JARs. |

<a id="ce-cere-un-consumator-nou"></a>
## Requirements for another game

Choose the evidence that answers the new consumer's question. A controlled case qualifies a rule or decision. Strategic progress also needs a held-out comparison.

```mermaid
flowchart LR
    accTitle: Deciding when an experiment supports promotion
    accDescr: First verify the mechanism independently, then check held-out identities. A passed strategic criterion admits the candidate; interrupted or inconclusive evidence preserves the reference.
    RULE["Local rules and oracle"] -->|test controlled case| VALID{"Mechanism verified?"}
    VALID -->|no| RETAIN["Keep reference and evidence"]
    VALID -->|yes| FRESH{"Held-out input admitted?"}
    FRESH -->|no| RETAIN
    FRESH -->|yes| PAIR{"Paired verdict meets criterion?"}
    PAIR -->|no or inconclusive| RETAIN
    PAIR -->|yes| ADMIT["Admit candidate for review"]
```

<details>
<summary><strong>Legend — What each gate verifies</strong></summary>

- **Mechanism** — define the deck, roles, actions, termination and score units, then verify replay and continuation separately. The oracle reads the controlled fixture, while the policy receives the permitted observation.
- **Held-out inputs** — freeze the generator, scoring profile, policies, opponent roles, budget, horizon and objective. Check exposure by effective deal identity before play.
- **Paired verdict** — change policy at the evaluated seat alone, group rotations by deal and compare alternatives on the same feasible worlds, counting only completed comparisons. Keep the reference and negative result when the threshold is unmet.

</details>

Measure work consumed separately from its cap. Report the objective declared before exposure, and keep the result with protocol and uncertainty. Use the consumer's own test root and inventory. [Rentz paired evaluation](../game/ATF_Learning.md#paired-evaluation-evidence)

| Regime | Identity and scope |
|---|---|
| Generation | Include game, variant, generator, profile, seed and positions. Identical seeds in different games can produce different deals. |
| Explicit first deal | Keep fixture identity and continuation seed separate. A policy comparison preserves the observed results. |
| Reserved evaluation | A deal already seen remains exposed even after its directory is renamed. |
| Strategic progress | Controlled states provide reproducibility. Qualification also needs fresh evaluation data. |

Before transferring a mechanism, name the new owner and use the consumer’s own fixtures, rule oracle and acceptance checks. Use the [test matrix](../verification/ATF_TestMatrix.md) to link executable cases with original evidence.

<a id="aplicare-la-holdem"></a>

## Applying the approach to Hold’em

Use Hold’em rules to define player observations and the settlement oracle. Start with small cases before playing paired matches.

- The player's observation exposes their hand, the board, stacks, actions and textual history.
- The local arena calls each player's policy with that player's observation, controlled seed and budget.

```mermaid
flowchart LR
    accTitle: Adapting the observation and oracle to Hold’em
    accDescr: The proposed adapter verifies settlement and tests the observation boundary before comparing policies on reserved deals.
    RULES["Hold’em rule contract"] -->|defines pots and outcomes| ORACLE{"Settlement oracle agrees?"}
    ORACLE -->|no| FIX["Resolve the local contract"]
    ORACLE -->|yes| VIEW{"Hidden inputs preserve the decision?"}
    VIEW -->|no| FIX
    VIEW -->|yes| ARENA["Compare frozen policies"]
```

<details>
<summary><strong>Legend — What belongs in the local adapter</strong></summary>

- **Settlement** — evaluate the same action under the consumer's pot and eligibility rules. Check chip conservation and ties with a separate oracle.
- **Observation** — vary hidden inputs while keeping the player's view, legal choices and policy seed fixed. The arena can retain private inputs for replay, and the policy uses the permitted view.
- **Comparison** — start with the local cases below. Retain the separation between tuning and reserved evaluation when moving on to paired matches.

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
