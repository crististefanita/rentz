<a id="lacunele-active-ale-modelului-rentz"></a>
# Open Rentz model gaps

<a id="reguli-și-fidelitate"></a>
## Rules and fidelity

| Priority | Owner and observed gap | Evidence to close |
| --- | --- | --- |
| P1 | Rules. The catalog retains observed magnitudes. The association with Classic or Traditional and the remaining values still need confirmation. | Retain a capture naming the preset and each value, including the Whist award and labelled finishing places for each table size. Compare independent observations and verify doubling per contract. [Rule provenance](../rentz/game/ATF_RuleSources.md) |
| P1 | Rules. The APK instructions specify the deck, tricks without trumps, capture of the 10♣ and the restriction on the last blind choice. | On an identified reference APK, observe the first chooser, early closure for Queens and Diamonds, players who have finished and the final place in sequences. Record the observed execution beside the existing resource evidence. [First chooser in the engine](../rentz/verification/ATF_ExecutableTests.md#contract-choice) |
| P2 | AI. Normal contract selection uses the baseline. Hard continues against tactical opponents over feasible deals. | [Strategy criteria](ATF_RentzQuality.md#q08-forța-ai-se-măsoară-la-obiectivul-declarat) cover sampling calibration, contract and card decisions, and admission of the Android codec. |

<a id="qualified-match-schedule"></a>

## Configurable engine schedule

| Input | Verified contract |
| --- | --- |
| Valid portfolio | Every seat chooses each enabled contract once. An empty portfolio is refused. |
| Match at 3–6 seats | The match length is the number of seats multiplied by the number of enabled contracts. Every seat makes its last choice after seeing the cards. |
| Public continuation | The engine restores the portfolio and confirmed totals. A ledger that uses an excluded contract is refused. |
| Current format | Android and Web setup and journals use the standard portfolio of eight contracts. |

[Engine API](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/schedule/MatchSchedule.java) · [Portfolio tests](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/schedule/MatchScheduleUnitTest.java)

### Admitting a scoring variant

| Case | Required evidence for Totals Plus |
| --- | --- |
| Identity and choice | An example with the option enabled and disabled, with its own journal identity. |
| Trick points | A reference sample with named categories and values. Include a case where one card contributes to two categories. |
| Ending and blind choice | Compare visible and blind scoring, the last trick and the full score fund under the observed completion rule. |
| Save and resume | Confirm the variant identity and totals after restoration. Preserve journals for the eight standard contracts. |

Totals Plus becomes available after scoring and completion have been qualified. Exposing portfolios in Android or Web requires setup and journal support before device acceptance. [Rule sources](../rentz/game/ATF_RuleSources.md)

<a id="integrare-și-infrastructură"></a>
## Integration and infrastructure

| Priority | Owner and observed gap | Evidence to close |
| --- | --- | --- |
| P1 | Reference app. Startup can show a black WebView on the inspected Android configuration. | Identify the runtime and cause with focused checks. Retain a usable startup screen and readable instructions before qualifying the rules. |

<a id="platforma-ios"></a>
## iOS platform

**P1 · Rentz product.** A separate iOS delivery starts with a product scope decision. [Current qualification](../rentz/delivery/ATF_Release.md#calificarea-ios)

- **Components.** Run the same rule, score, Normal and Hard, configuration and resume vectors on the chosen iOS engine. Exercise persistence and adapter lifecycle separately.
- **Native acceptance.** Pin the Xcode and iOS versions and qualify the declared matrix. On a physical iPhone, verify installation, a match, saving and resumption.
- **Distribution.** Identify the artifact, signer and iOS channel receipts. Provide Android-only evidence to a candidate that declares iOS and verify that the gate identifies the missing iOS proof.

<a id="contracte-înrudite"></a>
## Related contracts

- [Reusable governance and Kit adoption](README.md#contract-generic-pentru-guvernanță)
- [Evidence retention](../rentz/delivery/ATF_Infrastructure.md#retenția-cache-urilor-și-a-fixture-urilor)
- [Presentation and scoring](ATF_Rentz_UI_ToDo.md)

<a id="session-compatibility"></a>

## Verified session compatibility

The Android file uses checkpoint schema 1. Rentz replays the journal under its recorded rules and score profile. The file is rewritten atomically on the next successful checkpoint.

| Input | Compatibility rule |
| --- | --- |
| Missing rules, V1 or V2 | Keep legacy hand endings and the **LABORATORY_V1** awards. The next write records V2 explicitly. |
| V3 | Keep completion on capture of the scoring cards and **LABORATORY_V1**. |
| V4 | Keep the unique-last-place rule and **LABORATORY_V2** awards. |
| Optional fields | An omitted sequence opener uses **ACTIVE_MIDDLE** and an omitted roster is derived from the seed. Explicit **JACK**, roster, command origin and the matching profile's achievement marks survive save and resume. Missing achievement progress starts empty. |
| Unsupported identity | An unsupported schema, rules, score profile, policy or sequence opener refuses both the load and the first write. The original file stays byte-for-byte intact. |

The five-seat checkpoint cases assert hand points and cumulative totals across continuation. For a change to the format, scoring or profile options, record the affected identities and migration rules and extend the fixture matrix. [Original file-backed cases](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/migration/SessionMigrationComponentTest.java) · [Quick evidence procedure](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)
