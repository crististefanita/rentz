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
| Current delivery scope | Product decision. [Android, Web and future iOS](../rentz/delivery/ATF_Release.md#calificarea-ios) | **5 → 4.** Android and Web are active. Native iOS moved to very low priority. |
| Shipped Hard policy | The four-seat comparison, sampler check and signed APK identity are verified. [Decision and originals](../rentz/game/ATF_Learning.md#signed-0366-policy) | **4 → 3.** The comparison closed with a decision to withhold promotion. |
| APK caller and local achievement progress | [Hosted input guard](ATF_Release_RAG.md#first-private-apk-qualification) · [Shared Android and Web restore rules](../rentz/adapters/ATF_AchievementsProfile.md#local-progress-admission) | **3 → 3.** The device run and the profile transfer and accessibility criteria remain open. |

For a closure, record the accepted criterion and its original evidence. Update the priority table when the work remaining in a row changes. Publish the reviewed editions and verify the live checkout against origin/main.

<a id="todo-uri-active-prioritate-100"></a>
<a id="active-work-ranked-by-priority"></a>

## Open priorities and pending criteria

The table has **3 open priorities**. The priority score adds impact /40, unmet criteria /30, feasibility /20 and documentation debt /10. Scores order work within P1, P2 and P3.

| Order | Priority and criterion | Priority /100 | Remaining work |
|---:|---|---:|---|
| 1 | **P1 · First APK qualified in the private Actions caller** · [delivery feedback](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | The staged candidate awaits an online `rentz-release` runner. Qualify and publish the signed APK with its native originals and execution ZIP. |
| 2 | **P1 · Achievement identity, progress and accessibility** · [achievement backlog](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | Qualify profile import and sync, threshold and time-zone migration, enlarged text and assistive navigation. |
| 3 | **P3 · GitHub reservation permissions** · [distribution criterion](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Qualify an empty private test repository with two writers and one reader. Retain the live receipt and Extent report after the reservation is released. |

<details>
<summary><strong>Score legend and closure</strong></summary>

- **90–100** · Immediate attention
- **75–89** · Substantial risk or impact
- **50–74** · Schedulable work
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
