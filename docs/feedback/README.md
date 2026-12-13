<a id="feedback-și-responsabilități"></a>
# Feedback and ownership

<a id="pe-scurt"></a>
## At a glance

The owner registers hold each acceptance criterion. The table below groups current priorities, with several criteria in some rows. [Rentz guides](../rentz/README.md)

| Area | Register |
| --- | --- |
| Rules and model | [Rentz Lab rules and model](ATF_Rentz.md) |
| Interface and player profile | [UI acceptance](ATF_Rentz_UI_ToDo.md) · [Achievements](ATF_Rentz_Achievements_ToDo.md) |
| Quality and delivery | [Engine and verification](ATF_RentzQuality.md) · [RAG and APK](ATF_Release_RAG.md) · [Quality requirements](ATF_Comparative_Review.md) |
| Shared governance | [Adoption and remaining translation work](ATF_Shared_Governance.md) |

<a id="verified-progress"></a>

## Verified progress

| Criterion or decision | Evidence or basis | Effect on the priority table |
| --- | --- | --- |
| Resume native acceptance offline | The launcher reuses the pinned regression and UI build. [Resume controls](ATF_Release_RAG.md#android-native-resume) · [Qualified implementation](https://github.com/crististefanita/rentz/commit/bdaf101138ee891fd4892ec03c4d834e40eebab2) | **16 → 15.** The offline implementation row closed. The device run remains in the first private APK qualification. |
| Check the launcher registry in Quick | The hosted review verified the registry and both retained editions. [Registry criterion and receipt](ATF_Release_RAG.md#apk-launcher-preflight) | **15 → 15.** The criterion closed in the release register. |
| Reuse verified Maven JAR/POM pairs | Hosted Quick installed six pairs in a fresh cache. Local controls verified six reuses in a warm cache and only one reinstall after corruption. [Cache criterion and receipts](ATF_Release_RAG.md#offline-library-bootstrap) | **15 → 15.** The criterion closed in the release register. |
| Name policy in the shared dialog | The pinned Whist filter accepts ten normalized code points. Three Android component cases cover typing, paste and save validation. [Criterion and original test cases](ATF_Rentz_UI_ToDo.md#name-dialog-policy) | **15 → 14.** The filter criterion closed. Native focus and the enlarged-text routes remain under UI acceptance. |
| Session compatibility and score migration | Three file-backed Android component cases verify scored replay, atomic save and refusal without overwriting the original. [Version rules and original test cases](ATF_Rentz.md#session-compatibility) | **14 → 13.** The compatibility criterion closed for the supported checkpoint identities. |
| Native menu and history | Android API 28 proved name focus and keyboard, fixed-column drag and fling, and scroll restoration after one detail on 3–6-seat tables. [Acceptance](ATF_Rentz_UI_ToDo.md#native-menu-history) | **13 → 12.** U10–U11 closed. Enlarged-text negative profile routes remain in U02–U03. |
| Test Kit example portability | IntelliJ IDEA 2024.3.7.1 imported the standalone consumer from the isolated Maven repository. The test verified the accepted verdict and the original JUnit failure with the published Kit. [Offline import and reproduction](../../lib/README.TestKit.md#offline-intellij-import) | **12 → 11.** The import criterion closed. |
| Native table, turn and score | Android API 28 verified the compact table and confirmed score at 3, 5 and 6 seats. [Acceptance](ATF_Rentz_UI_ToDo.md#compact-native-table) | **11 → 10.** U01, U04, U05, R02, U07, S01 and S04 closed for the native profile. |
| Native AutoPlay timing and cancellation | The original journal and frame trace confirmed delegation, navigation, system pause and reset at the next hand. [Acceptance](ATF_Rentz_UI_ToDo.md#android-autoplay-timing) | **10 → 9.** The APK criterion closed. Web playback stop stays in UI feedback. |
| Variant contract and configurable schedule | The engine verified smaller portfolios and public continuation at 3–6 seats. [Contract and cases](ATF_Rentz.md#qualified-match-schedule) | **9 → 8.** The engine contract is qualified. Product selection and Totals Plus scoring have separate admission criteria. |
| Typed test inheritance | The Jupiter oracle qualified the generic resolver used by the Rentz inventory. [API and cases](ATF_Shared_Governance.md#remaining-reuse-boundary) | **8 → 7.** The reusable API is qualified in Rentz. |
| Rentz Lab rules and scoring | Product scope decision. [Rule contract](../rentz/game/ATF_RuleSources.md) | **7 → 6.** The product uses its own rules and score profiles. The comparison criterion was withdrawn. |
| Native acceptance scope | Product scope decision. [Android acceptance](../rentz/adapters/ATF_Android.md) | **6 → 5.** Device acceptance covers the Rentz Lab APK. The external startup criterion was withdrawn. |
| Current delivery scope | Product decision. [Android, Web and future iOS](../rentz/delivery/ATF_Release.md#calificarea-ios) | **5 → 4.** Android and Web are active. Native iOS moved to very low priority. |

For a closure, record the accepted criterion and its original evidence. Update the priority table when the work remaining in a row changes. Publish the reviewed editions and verify the live checkout against origin/main.

<a id="todo-uri-active-prioritate-100"></a>
<a id="active-work-ranked-by-priority"></a>

## Open priorities and pending criteria

The table has **4 open priorities**. The priority score adds impact /40, unmet criteria /30, feasibility /20 and documentation debt /10. Scores order work within P1, P2 and P3.

| Order | Priority and criterion | Priority /100 | Remaining work |
|---:|---|---:|---|
| 1 | **P1 · First APK qualified in the private Actions caller** · [delivery feedback](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | The [public APK evidence](../../release/README.md) is verified. Complete the private run on `rentz-release`, then bind its signed APK, native originals and execution ZIP to publication. |
| 2 | **P1 · Achievement identity, progress and accessibility** · [achievement backlog](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | Qualify profile import and sync, threshold and time-zone migration, enlarged text and assistive navigation. |
| 3 | **P2 · AI promotion and hypothetical-deal calibration** · [Rentz quality](ATF_RentzQuality.md) | 82 (33+26+15+8) | Compare on fresh deals, document the sampler and verify the selected policy in the signed APK. |
| 4 | **P3 · GitHub reservation permissions** · [distribution criterion](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Qualify an empty private test repository with two writers and one reader. Retain the live receipt and Extent report after the reservation is released. |

<details>
<summary><strong>Score legend and closure</strong></summary>

- **90–100** · Immediate attention. **75–89** · Substantial risk or impact. **50–74** · Schedulable work.
- Feasibility reflects the size of the change, available evidence and the owner's ability to execute it.
- Close a test criterion with its original receipt. Record a scope withdrawal as a product decision.

</details>

### Very low priority

- **Native iOS.** Revisit when a separate product decision puts it on the delivery plan. [Admission criteria](../rentz/delivery/ATF_Release.md#calificarea-ios)

<a id="închidere-și-transfer"></a>

## Closing and transferring findings

- [Release originals and installation evidence](../rentz/delivery/ATF_Retention.md#published-evidence-pair) · Published editions and their retention.
- [Native resume, ADB preflight and LangGraph checks](ATF_Release_RAG.md#android-native-resume) · Integrated release controls.
- [Quick launcher registry](ATF_Release_RAG.md#apk-launcher-preflight) · [Maven library reuse](ATF_Release_RAG.md#offline-library-bootstrap)
- [Test baseline](../governance/ATF_Test_Changes_Baseline.md) · Source, verification and evidence required for a test change.

<a id="biblioteci-comune"></a>

## Shared libraries

The producer owns the library, native tests and packaging. Include its version, SHA-256, reproduction and acceptance criterion in feedback. [Binary contracts and local checks](../../lib/README.md)

<a id="contract-generic-pentru-guvernanță"></a>

## Shared governance contract

The typed inheritance API passed the existing Jupiter oracle. [Acceptance criteria](ATF_Shared_Governance.md#remaining-reuse-boundary) · [Ownership](../governance/Shared_Governance.md)

<a id="inventar-executabil-și-runtime-comun"></a>

### Executable inventory and runtime

[Infrastructure](../rentz/delivery/ATF_Infrastructure.md#rolurile-scripturilor-și-citirea-temp) owns physical workspace checks. [Shared governance](../governance/Shared_Governance.md) owns source classification and runtime inventory.
