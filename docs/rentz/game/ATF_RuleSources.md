# Rule provenance and confidence

## At a glance

Record each rule with its source and confidence status. Read the [rule contracts](ATF_Rules.md) for the behavior implemented by the model.

## Sources of truth

The [official Rentz listing](https://play.google.com/store/apps/details?id=com.boonwiz.rentz) identifies the package and publisher claims. Published text establishes a declared rule. Observing the installed app and testing the mechanism provide distinct evidence.

| Status | Meaning |
|---|---|
| `PUBLISHER_DECLARED` | The publisher explicitly describes a rule. Runtime behavior still requires observation. |
| `PUBLISHER_APK_DECLARED` | The instruction comes from an identified resource in the signed APK. The manifest retains the artifact hash and resource key. |
| `PUBLISHER_SCREENSHOT_OBSERVED` | A value is legible in a publisher screenshot. Preset and runtime version have separate evidence. |
| Declaration with interpretation | The mechanism is described and an implementation boundary still needs clarification. |
| `LAB_VARIANT_REQUIRES_REFERENCE_CONFIRMATION` | A lab convention awaiting confirmation against the original app. |
| Unimplemented | An extension or product option outside the active model. |

## Relevant publisher declarations

- Three to six players, eight cards per player and eight base subgames.
- Each player chooses each subgame once. A blind choice doubles the score.
- The deck uses the highest ranks appropriate for the table, with all cards dealt. Trick play follows suit and has no trump.
- A blind choice doubles every player's points. It is unavailable when the chooser has one remaining subgame.
- The chooser leads the hand. Any exception in sequence play needs separate qualification.
- Totals combines penalties, including both categories for the queen of diamonds.
- The sequence opening rank depends on table size. An ace gives another move and the lowest card skips the next actor.
- Classic and Traditional presets, configurable points and subgame options.
- Ten of Clubs ends when the target is captured. Sequence play allows a pass when the actor has no legal continuation.

The inventory records the rules in original wording for the lab. The [manifest](../../../config/rentz-rules.yaml) binds rule identities to code and components.

Packaged instructions can be read from the identified APK resources. The text declares rules and options. Dynamic preset values, active settings and actual enforcement require additional evidence.

## Numeric observations and preset identity

The [numeric inventory](../../../config/rentz-reference-observations.yaml) records each legible value in the publisher's choice and score screenshots. It retains the image URL, observed table and explicit unknowns. Executable profiles have a separate contract.

| Evidence level | Establishes | Independent verification |
|---|---|---|
| Visible numeric label | Magnitude and unit of the labeled contribution. | Classic or Traditional identity when the label is absent. |
| Awards visible in history | Set of awards assigned at the observed table. | Full order of places tied to finish events. |
| Statement about doubling | Declared blind-choice contract. | Runtime enforcement for each subgame. |
| Configured and evaluated profile | Engine behavior at those values. | Equivalence to a publisher preset or another platform. |

Simulation establishes behavior only for the selected lab inputs. A screenshot qualifies its visible controls and values. Agreement across platforms on one value leaves the rules to be compared independently.

## Open confirmations

| Boundary | What to confirm |
|---|---|
| Scoring | Tie observed values to their preset, verify Whist points, every finish label and other table sizes. |
| Schedule | Initial chooser and mapping between leftward rotation and seat indices. Chooser rotation and opening are declared. |
| Tricks | Runtime enforcement and additional restrictions. Following suit and playing without trump are declared in the APK. |
| Completion | Closing conditions for Queens and Diamonds. Ending when the Ten of Clubs is captured is declared. |
| Sequences | An ace without a continuation, finished players and last place. Passing without a legal card is declared. |
| Variants | Totals Plus and disabling subgames are unimplemented. New games use the upper middle rank in the [lab rules](ATF_Rules.md#pregătirea-mesei). Logs retain the policy from the original match. Confirm the original app preset and options separately. |

[Another Rentz platform](https://rentz.doizece.ro/rentz/help) documents its own variant. Use it to identify questions and cases. Treat the BoonWiz package as the reference for its own rules.

## Retention

- In source, retain rules, status, profiles, observations and independent components.
- In the external evidence store, retain APKs, signatures, captures, logs and run results.
- In feedback, retain the unresolved difference and its observable closure criterion.

Confirming a profile requires identified source material, captured values and independent scoring. A change to a YAML label or agreement between an engine and its own simulation has a different scope.
