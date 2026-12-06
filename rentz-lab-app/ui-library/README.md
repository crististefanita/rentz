# Qualified Android UI library

## At a glance

The local Maven repository contains Whist's `ro.cardtable:card-table-ui:0.3`, `ro.cardtable:card-table-core:0.3` and `ro.cardtable:card-table-names:0.1.0`. The UI AAR supplies the Android adapter, and the core JAR supplies portable Java geometry, presentation, timing and content contracts. Rentz declares both UI coordinates because it uses types from both artifacts.

- [Provenance](provenance.json) records SHA-256 for the AAR, core JAR, fixtures, POMs, metadata, source and receipt. Browser has a separate distribution, test JAR and receipt.
- Gradle resolves the `ro.cardtable` group exclusively from this repository. A Whist checkout or a machine-specific library path plays no part in the build.
- `CardUiAdoptionTest` checks files, coordinates and loaded classes against the qualified AAR and core JAR. Every shared class has one artifact owner.
- `PortableUiBuildTest` requires the same producer commit in the Android and Browser receipts and reconciles their common paths with the SHA-256-pinned `card-table-core` archive. Missing, duplicate or changed bytes reject parity.
- Typography checks read expected values from shared `ActionTypography` and verify Android `sp` and browser `rem` mappings at selected font scales.
- An update requires producer qualification and reruns the consumer components. Changed bytes have a new version.
- Provenance includes the native receipt. The current Browser receipt matches its versioned edition. Binary parity covers source and provenance. Component tests verify Rentz adaptations, while platform rendering has its own acceptance.

The inventory checks every Android and Browser file in the admitted manifests. Previous library versions remain in the Git revision of the edition that used them.

## Responsibilities

| Shared | Rentz |
|---|---|
| Menu, profile ports and theme | Text, language, preferences and routes. |
| `GameTitleBar` and optional AutoPlay | `RentzGameHeader` projects progress and contract. The consumer owns state and AI cancellation, including Stop while AutoPlay is active. |
| Achievement list, details and progress popup | YAML catalog, filters, eligibility and progress storage. |
| Frames, geometry, hand and public cards | Reveal, actor, legality, pass and sequences. |
| Highlight palette and free band between seats | Legal-card status and band content. |
| Deterministic names and animated collection | Public seat names, trick winner and publication timing. |
| Shared pacing after the first visible frame | The Rentz adapter keeps its API and delegates timing and scene checks to the shared contract. |
| Visible data and intents | Scoring, journal, lifecycle and command execution. |

[Integration and verification](../../docs/rentz/adapters/ATF_UiIntegration.md) · [Application components](../app/README.md)

<a id="regresie-și-livrare-către-rentz"></a>

## Consumer regression and adoption

Android and Web use platform-specific packages and renderers. Portable code owns anchors, card faces, timing and intents. The game adapter owns data, legality and score, and fits the four Rentz rows into the free band.

1. Qualify Whist from one source snapshot across library components, display, AutoPlay commands, bidding, history and achievements. Reconcile JUnit and Extent. Installation and native rendering have separate evidence.
2. Admit the AAR, core JAR, fixtures and source together using the inventory and hashes in `provenance.json`. Keep `card-ui-build.json`. For Browser, retain the 0.6 runtime, test JAR, checksums and versioned receipt.
3. Compare SHA-256 at the producer, delivery and consumer. Keep `card-table-ui:0.3` and `card-table-core:0.3` paired. Android and Browser receipts must agree on source commit and hashes of every common path.
4. Run Rentz checks for binary adoption, 3–6 seat anchors, header and AutoPlay cancellation. Web checks pin the Browser 0.6 producer receipt and exercise viewport, sequence and menu contracts. [Web qualification](../../atf-ui-browser/README.md#compilare-și-verificări-locale)
5. Keep device observations for native glyphs, insets, touch and focus. Close [feedback](../../docs/feedback/ATF_Rentz_UI_ToDo.md) with the verified version and observation.

[Android provenance](provenance.json) · [Browser 0.6 receipt](../../atf-ui-browser/lib/browser-build-0.6.json) · [Geometry regression](../app/src/test/java/ro/rentzlab/app/ui/table/RentzCardSpaceTest.java) · [AutoPlay regression](../app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java)
