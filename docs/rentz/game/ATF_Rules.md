<a id="contractele-de-joc-rentz"></a>
# Rentz game contracts

## At a glance

Use the Rentz profile to derive legal moves, the hand result and cumulative score. The [executable map](../verification/ATF_ExecutableTests.md) pairs each documented outcome with a rejection case.

<a id="domeniu-și-statut"></a>
## Scope and status

The base model has eight subgames and tables of three to six players. [Provenance](ATF_RuleSources.md) distinguishes the author's statements from the lab's interpretation. The provisional profile has not qualified as an original preset.

| Term | Unit in the model |
|---|---|
| Match | The full schedule of choices for all seats. |
| Hand | One deal of eight cards per player under one selected subgame. |
| Subgame | The objective and scoring applied to that deal. There is no trick bid. |
| Trick | One card from each seat, captured by a single player. |
| Sequence | A run of cards in the same suit extended on the table. Cards remain in the row. |

<a id="pregătirea-mesei"></a>
## Preparing the table

| Players | Deck size | Ranks in play | Opening rank for sequences |
|---:|---:|---|---|
| 3 | 24 | 9–A | Q |
| 4 | 32 | 7–A | J |
| 5 | 40 | 5–A | 10 |
| 6 | 48 | 3–A | 9 |

- Each player receives eight distinct cards. The active deck has no remaining cards or turned-up trump.
- A new Rentz game opens each suit with the higher of the active deck's two middle ranks.
- Logs with an explicit `sequenceOpening` keep that policy. When the field is absent, `ACTIVE_MIDDLE` selects the upper middle rank for the table.
- The choice of first player and direction of rotation are independent of the opening rank.

<a id="alegerea-și-programul"></a>
## Selection and schedule

The chooser consumes an available contract. A blind choice adds two conditions before the command can be recorded.

```mermaid
flowchart LR
    accTitle: Admitting a subgame choice
    accDescr: The engine checks phase, chooser and availability. A blind choice also requires a hidden hand and at least two remaining contracts.
    REQUEST["Choose command"] -->|checks| OWNER{"Choice available?"}
    OWNER -->|no| REFUSE["Reject"]
    OWNER -->|yes| BLIND{"Blind choice?"}
    BLIND -->|no| PLAY["Consume and start"]
    BLIND -->|yes| HIDDEN{"Hidden, with alternatives?"}
    HIDDEN -->|yes| PLAY
    HIDDEN -->|no| REFUSE
```

<details>
<summary><strong>Legend — What can change the choice</strong></summary>

- **Available** — the phase must be `CHOOSE`, the command must come from the chooser and the contract must remain available to that seat. Rejection preserves the contract list and events.
- **Blind** — revealing the hand or reaching the last contract disallows doubling. In the Android UI, revealing the hand opens ordinary selection.
- **Start** — the model starts the hand with the chooser. Any original-app exception concerning the opening card requires its own confirmation.

</details>

A match has `8 × player count` hands, and each settlement adds one record with the delta and totals. `DEAL_END` retains the confirmed hand until the Next hand action rotates the chooser. `MATCH_END` closes the schedule.

[Match engine](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/RentzMatch.java) · [Boundary tests](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java)

<a id="sub-jocurile-cu-levate"></a>
## Trick-taking subgames

```mermaid
flowchart LR
    accTitle: From a legal card to trick scoring
    accDescr: A card follows the led suit when possible. The completed trick determines the winner, points and whether the hand closes.
    PLAY["Card on turn"] -->|checks| LEGAL{"Legal card?"}
    LEGAL -->|no| REFUSE["Reject"]
    LEGAL -->|yes| FULL{"Trick complete?"}
    FULL -->|no| NEXT["Next seat"]
    FULL -->|yes| SCORE["Winner and points"]
    SCORE -->|checks| FINISH{"End condition?"}
    FINISH -->|yes| CLOSE["Close the hand"]
    FINISH -->|no| LEAD["Winner leads"]
```

<details>
<summary><strong>Legend — What the last card determines</strong></summary>

- **Legality** — a player holding the led suit must follow it. Otherwise they can discard any card in hand, while only the led suit competes to win.
- **Winner** — the highest rank in the led suit takes every card in the trick. In Totals, Q♦ counts as both a queen and a diamond, and K♥ contributes separately alongside the trick penalty.
- **Closure** — check the target after scoring the complete trick. Remaining cards stay in hand, and replaying an older journal preserves its Queens and Diamonds rule.

</details>

[Card legality and trick winner](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/TrickRules.java)

The model follows the instructions for the led suit and trick winner. It has no Romanian Whist trump, trick bidding or mandatory ruff.

| Subgame | Objective and scoring | Modeled ending |
|---|---|---|
| Tricks | Avoid tricks. Each trick incurs a penalty. | After eight tricks. |
| Queens | Avoid all four queens. Each captured queen incurs a penalty. | At the end of the trick capturing the last queen. |
| Diamonds | Avoid diamonds. Each captured diamond incurs a penalty. | At the end of the trick capturing the last diamond in the active deck. |
| King of Hearts | Avoid K♥. The trick winner captures it and receives the penalty. | Once that trick's winner is established. |
| Totals | Combine penalties for tricks, queens, diamonds and K♥. | After all cards have been played. |
| Whist | Take tricks. Each earns the configured reward. | After eight tricks. |
| Ten of Clubs | Capture 10♣ for the configured reward. | After the trick containing 10♣, as instructed in the APK. |

<a id="rentz-secvențe-fără-levate"></a>
## Rentz sequence play

Each suit starts at the table's opening rank and extends by one rank at either end. After a legal play, finishing order and the end condition take precedence over rank effects.

```mermaid
flowchart LR
    accTitle: Passing, finishing and rank effects in Rentz sequence play
    accDescr: Pass is mandatory when there is no legal card. An accepted card records a finish and can close the hand before any rank effect applies.
    TURN{"Legal card available?"} -->|no| PASS["Forced pass"]
    TURN -->|yes| PLAY["Extend sequence"]
    PASS -->|advances| NEXT["Next active seat"]
    PLAY -->|updates finishing order| END{"One seat left?"}
    END -->|yes| SCORE["Close and score"]
    END -->|no| ACE{"Ace and cards left?"}
    ACE -->|yes| SAME["Keep the turn"]
    ACE -->|no| MIN{"Lowest rank?"}
    MIN -->|yes| SKIP["Skip one active seat"]
    MIN -->|no| NEXT
```

<details>
<summary><strong>Legend — Who stays in the rotation</strong></summary>

- **Extension** — an unopened suit accepts only the opening rank, and an open sequence accepts only an immediate neighbor. An illegal card or a pass when a legal move exists preserves state.
- **Finish** — an empty hand removes that seat from rotation. When one seat with cards remains, it completes the finishing order and awards are applied immediately.
- **Rank** — an ace keeps the turn only while the player has cards, and the pass rule still applies. The lowest rank skips one active seat and, with two active seats, may return play to the same player.

</details>

[Sequence tests](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java)

Saved sessions using the jack rule still open the suit with the jack.

The lab profile awards 300 points to the winner. At four- to six-player tables the awards still total 600. Only last place receives zero.

| Players | Awards in finish order |
|---|---|
| 3 | 300 · 200 · 0 |
| 4 | 300 · 200 · 100 · 0 |
| 5 | 300 · 175 · 100 · 25 · 0 |
| 6 | 300 · 150 · 75 · 50 · 25 · 0 |

Choosing blind doubles the awards. Sessions with a historical profile retain its scoring after restoration.

The author describes the ace, lowest-card and compulsory-pass effects. Removal of finished players and precedence of competing boundaries are explicit model interpretations. An author's statement alone does not establish how the original executable behaved.

<a id="punctaj-și-siguranță-numerică"></a>
## Scoring and numeric safety

The [typed profile](../../../config/rentz-score-profiles.yaml) declares penalties, rewards and a finish-award schedule for each table size. Its status is `LABORATORY_ONLY`. Values for the original “Classic” and “Traditional” presets remain unconfirmed.

The [partial observations](../../../config/rentz-reference-observations.yaml) record the following values visible in official four-player screenshots.

| Contribution | Displayed value | Scope |
|---|---:|---|
| Negative trick | −50 | The screenshot does not identify the preset. |
| Queen | −40 | Per captured queen. |
| Diamond | −30 | Per diamond. |
| K♥ | −200 | Penalty for the target card. |
| 10♣ | +200 | Reward for the target card. |
| First Rentz finisher | +400 | The label explicitly identifies first place. |

The published score sheet also shows `0, 100, 200, 400` without identifying every finishing position. Those values do not determine the Classic or Traditional preset, Whist reward per trick or awards at other table sizes.

The observation catalog prevents assigning an unconfirmed preset, using partial data as a runtime profile or treating an unknown value as zero. The [provenance guide](ATF_RuleSources.md) defines the boundary between these observations and the lab profile.

```text
Totals = −trick_penalty
         −queen_count × queen_penalty
         −diamond_count × diamond_penalty
         −king_of_hearts_indicator × king_penalty

Blind_delta = 2 × Normal_delta
New_total = Previous_total + Hand_delta
```

Doubling applies once per player, including finish awards. Before a match, the engine rejects profiles that could exceed the integer range. The scoring calculation also checks individual arithmetic operations.

| Public fact | When the lab updates it |
|---|---|
| Trick-hand points | On completion of the trick. A penalty card alone does not identify which player will capture it. |
| Match totals | At hand closure. |
| Sequence finishes and points | Publish finish order as players go out. Award points when the last place is determined. |

These boundaries describe the laboratory model. The presentation of the original application has a separate evidence requirement.

<a id="informație-și-obiectivul-deciziei"></a>
## Information and decision objectives

| Context | Permitted information and objective |
|---|---|
| Choosing | Choose among remaining subgames. The player can see their hand after revealing it. A blind choice precedes that access. |
| Negative subgame | Avoid the contributions that incur penalties. The captured object and the player winning the trick have different roles. |
| Whist and Ten of Clubs | Capture the declared rewards. These subgames have no bid objective or imported streak bonus. |
| Sequences | Finish before opponents using legal continuations and rank effects. There is no led suit. |
| Inference | Own cards, public moves, passes at their actual boundary, hand sizes, points and finish order. Opponents' hands and future deck order remain hidden. |

The YAML manifest describes the rules and confidence in them, while the scoring profile supplies points. [Normal and Hard players](ATF_Learning.md) have separate strategy weights, mechanisms and budgets, with a retained reference for comparison. Qualify separately by subgame, position and player count because aggregate gains alone cannot establish mastery of every rule.

<a id="conservare-și-limite"></a>
## Conservation and limits

The invariant is `cards in hands + cards played = active deck`. A hand that closes early retains unplayed cards. Those cards score no points automatically and do not enter the winning trick.

The base profile does not implement Totals Plus, disabled subgames, redealing on request or a mandatory blind final choice. [Feedback](../../feedback/ATF_Rentz.md) tracks these differences and their evidence requirements.

[Components](../verification/ATF_Components.md) · [Sources](ATF_RuleSources.md) · [Engine](../../../rentz-lab-app/game-core/README.md) · [Transferring the mechanism](../delivery/ATF_Transfer.md#aplicare-la-holdem)
