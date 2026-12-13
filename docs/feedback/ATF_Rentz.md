<a id="lacunele-active-ale-modelului-rentz"></a>
# Open Rentz model gaps

<a id="reguli-și-fidelitate"></a>
## Rules and fidelity

| Priority | Owner and observed gap | Evidence to close |
| --- | --- | --- |
| P1 | Rules. The catalog retains observed magnitudes. The association with Classic or Traditional and the remaining values still need confirmation. | Retain a capture naming the preset and each value, including the Whist award and labelled finishing places for each table size. Compare independent observations and verify doubling per contract. [Rule provenance](../rentz/game/ATF_RuleSources.md) |
| P1 | Rules. The APK instructions specify the deck, tricks without trumps, capture of the 10♣ and the restriction on the last blind choice. | On an identified reference APK, observe the first chooser, early closure for Queens and Diamonds, players who have finished and the final place in sequences. Record the observed execution beside the existing resource evidence. [First chooser in the engine](../rentz/verification/ATF_ExecutableTests.md#contract-choice) |
| P2 | Rules. Totals Plus and enabling individual contracts need product rules and support. | Derive the number of hands from the validated selection. Verify that every seat plays exactly the enabled contracts. [Opening and resumption](../rentz/game/ATF_Rules.md#pregătirea-mesei) |
| P2 | AI. Normal contract selection uses the baseline. Hard continues against tactical opponents over feasible deals. | [Strategy criteria](ATF_RentzQuality.md#q08-forța-ai-se-măsoară-la-obiectivul-declarat) cover sampling calibration, contract and card decisions, and admission of the Android codec. |

<a id="integrare-și-infrastructură"></a>
## Integration and infrastructure

| Priority | Owner and observed gap | Evidence to close |
| --- | --- | --- |
| P1 | Reference app. Startup can show a black WebView on the inspected Android configuration. | Identify the runtime and cause with focused checks. Retain a usable startup screen and readable instructions before qualifying the rules. |
| P2 | Persistence. The rules version is explicit. Legacy compatibility covers validated command replay. | Qualify representative migrations and refusal of incompatible sessions while preserving the original file. Record version identity and migration rules when a profile, score or option changes. |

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
