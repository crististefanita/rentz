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
- Logs that declare a policy keep their original opening rank. Older logs without the field use the historical median.
- The choice of first player and direction of rotation are independent of the opening rank.

<a id="alegerea-și-programul"></a>
## Selection and schedule

- The chooser selects one of their available subgames. The choice is consumed once.
- Every player chooses each base subgame once, giving the modeled match `8 × players` hands.
- The initial chooser is a parameter. Selection then rotates to the next seat independently of the trick winner.
- The author states that the chooser leads the hand. Rentz-specific exceptions, such as a compulsory card of a particular suit, require separate confirmation.
- A blind choice commits before the hand is revealed. A later blind attempt is rejected without consuming a subgame.
- A player with only one available subgame cannot choose blind, even with a hidden hand. The ordinary choice remains available.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Closing a hand once
    accDescr: Legal moves reach settlement. The next chooser rotates only if choices remain; otherwise the match ends.
    CHOOSE[Choice] -->|commits profile| PLAY[Legal moves]
    PLAY -->|reach terminal condition| SCORE[Close and score]
    SCORE -->|choices remain| NEXT[Next hand]
    NEXT -->|rotates chooser| CHOOSE
    SCORE -->|choices exhausted| END[Match complete]
```

<details>
<summary><strong>Legend — Closing a hand once</strong></summary>

- Closing a hand adds one ledger entry and one score adjustment.
- Dealing again is a separate command. The terminal observation retains the number of the hand just completed.

</details>

<a id="sub-jocurile-cu-levate"></a>
## Trick-taking subgames

| Subgame | Objective and scoring | Modeled ending |
|---|---|---|
| Tricks | Avoid tricks. Each trick incurs a penalty. | After eight tricks. |
| Queens | Avoid all four queens. Each captured queen incurs a penalty. | At the end of the trick capturing the last queen. |
| Diamonds | Avoid diamonds. Each captured diamond incurs a penalty. | At the end of the trick capturing the last diamond in the active deck. |
| King of Hearts | Avoid K♥. The trick winner captures it and receives the penalty. | Once that trick's winner is established. |
| Totals | Combine penalties for tricks, queens, diamonds and K♥. | After all cards have been played. |
| Whist | Take tricks. Each earns the configured reward. | After eight tricks. |
| Ten of Clubs | Capture 10♣ for the configured reward. | After the trick containing 10♣, as instructed in the APK. |

- In a new match, scoring the decisive trick closes a fixed-target contract. Cards left in players' hands create no further tricks.
- Older logs retain the previous Queens and Diamonds endings so that their commands and scores can be replayed.

Players must follow suit, and the highest card of the led suit wins. A player void in that suit may discard any other card. The model has no trump, trick bidding or mandatory ruff from Romanian Whist.

An off-suit card can contribute a penalty without winning the trick. In Totals, Q♦ counts both as a queen and a diamond. K♥ adds its own penalty alongside the trick penalty.

<a id="rentz-secvențe-fără-levate"></a>
## Rentz sequence play

Each suit has its own row, which new games open at the rank in the table above. A player can then extend either end by exactly one rank. Saved games with the jack-opening rule still open with the jack after restoration.

| Situation | Effect in the model |
|---|---|
| Unopened suit | Only its opening rank is legal. |
| Existing row | Extend one end by one rank. |
| Card already played or below the minimum rank | Reject the move without changing the table. |
| Legal card available | Reject a voluntary pass. |
| No legal card | Pass play to the next eligible player. |
| Ace with cards remaining | The same player takes another turn and may have to pass. |
| Lowest card | Skip the next eligible player exactly once. |
| Player empties their hand | Assign their place in the finish order and remove them from rotation. |
| All but one player have finished | Award points by finish order. Last place receives the only zero. |

The lab profile awards 300 points to the winner. At four- to six-player tables the awards still total 600. Only last place receives zero.

| Players | Awards in finish order |
|---|---|
| 3 | 300 · 200 · 0 |
| 4 | 300 · 200 · 100 · 0 |
| 5 | 300 · 175 · 100 · 25 · 0 |
| 6 | 300 · 150 · 75 · 50 · 25 · 0 |

Choosing blind doubles the awards. Sessions with a historical profile retain its scoring after restoration.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Eligible players in the Rentz sequence
    accDescr: After updating finish order, the card rank determines which player with cards remaining goes next.
    CARD[Legal card] -->|updates| FINISH[Finish order]
    FINISH -->|game continues| EFFECT[Rank effect]
    EFFECT -->|ace with cards remaining| SAME[Same player]
    EFFECT -->|lowest card| SKIP[Skip one eligible player]
    EFFECT -->|other rank| NEXT[Next eligible player]
```

<details>
<summary><strong>Legend — Eligible players in the Rentz sequence</strong></summary>

- A player with no remaining cards gets no extra turn from an ace and cannot be skipped.
- With two players left, the lowest card can return the turn to its owner. Finishing the last placing takes precedence.

</details>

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
