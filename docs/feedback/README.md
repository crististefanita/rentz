<a id="feedback-și-responsabilități"></a>
# Feedback and ownership

<a id="pe-scurt"></a>
## At a glance

The owner registers hold the acceptance criteria. This index brings together the remaining work, ordered by priority. [Rentz guides](../rentz/README.md)

| Area | Register |
| --- | --- |
| Rules and model | [Original game, rules and integration](ATF_Rentz.md) |
| Interface and player profile | [UI acceptance](ATF_Rentz_UI_ToDo.md) · [Achievements](ATF_Rentz_Achievements_ToDo.md) |
| Quality and delivery | [Engine and verification](ATF_RentzQuality.md) · [RAG and APK](ATF_Release_RAG.md) · [Comparative review](ATF_Comparative_Review.md) |
| Shared governance | [Adoption and remaining translation work](ATF_Shared_Governance.md) |

<a id="todo-uri-active-prioritate-100"></a>
## Active work ranked by priority

The priority score adds impact /40, unmet criteria /30, feasibility /20 and documentation debt /10. Scores order work within P1, P2 and P3.

| Order | Priority and criterion | Priority /100 | Remaining work |
|---:|---|---:|---|
| 1 | **P1 · Native table, turn and score acceptance** · [UI backlog](ATF_Rentz_UI_ToDo.md) | 84 (39+23+14+8) | Observe a one-card or empty hand in a short window, forced pass, resumption after pause and ties. Check ranks in the fan and actor labels with enlarged text. |
| 2 | **P1 · Original-version rules and values** · [rule register](ATF_Rentz.md) | 84 (36+26+14+8) | Independently confirm the preset, unlabeled values and execution boundaries. Claims in the instructions require their own original-run evidence. |
| 3 | **P1 · First APK qualified in the private Actions caller** · [delivery feedback](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | Retain the signed and native evidence for the staged SHA and verify its execution ZIP from the published catalog. |
| 4 | **P1 · Resume an interrupted Android qualification** · [native resume criterion](ATF_Release_RAG.md#android-native-resume) | 82 (35+25+15+7) | Reopen the original regression and UI build receipts for the same SHA. Qualify a fresh native attempt that leaves the interrupted attempt intact. |
| 5 | **P1 · Auto play and delegation timing** · [turn criteria](ATF_Rentz_UI_ToDo.md#p1--bifa-automat-și-ritmul-turei) | 81 (33+25+15+8) | The JVM verifies a single choice and cancellation of a scheduled decision. On the APK, confirm one frame per move, the actor frame and cancellation during navigation. |
| 6 | **P1 · Starting the reference application** · [rule register](ATF_Rentz.md) | 74 (31+28+9+6) | Determine why the WebView starts black and capture a reproducible working startup. |
| 7 | **P1 · Achievement identity, progress and accessibility** · [achievement backlog](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | The local foundation exists. Outstanding work includes profile import/sync, provenance, migration of thresholds and time zones, enlarged text and assistive catalog navigation. |
| 8 | **P1 · iOS support and qualification** · [iOS criteria](ATF_Rentz.md#platforma-ios) | 66 (20+25+14+7) | Decide whether iOS is in scope. Approval would require a native target, build, tests and independent evidence. |
| 9 | **P2 · AI promotion and hypothetical-deal calibration** · [Rentz quality](ATF_RentzQuality.md) | 82 (33+26+15+8) | Full offline continuation exists. Promotion requires independent comparison on fresh sets, a documented sampler and transport of the public ledger in integration. |
| 10 | **P2 · Native menu and history acceptance** · [U10–U11](ATF_Rentz_UI_ToDo.md#u10u11--acceptanța-nativă-a-meniului-și-istoricului) | 78 (30+23+17+8) | Confirm regular-weight text, separators, Name dialog focus and fixed-header drag/fling. A tap opens a single detail. Returning restores the scroll position. |
| 11 | **P2 · Rule variants and configurable schedules** · [rule register](ATF_Rentz.md) | 77 (26+25+18+8) | Define contracts and cases for Totals Plus and disabled subgames before implementing either variant. |
| 12 | **P2 · Name policy in the shared dialog** · [UI backlog](ATF_Rentz_UI_ToDo.md) | 72 (25+22+16+9) | The J4 owner must align its UTF-16 filter with the consumer's character policy while preserving Rentz validation. |
| 13 | **P2 · Session compatibility and score migration** · [rule register](ATF_Rentz.md) | 67 (23+20+16+8) | Migrate older sessions and new profile options without losing or reinterpreting data. |
| 14 | **P2 · Typed test inheritance** · [shared governance contract](README.md#contract-generic-pentru-guvernanță) | 61 (20+18+15+8) | Qualify a reusable inheritance API against Rentz's existing Jupiter cases before moving this remaining local adapter. |
| 15 | **P3 · GitHub reservation permissions** · [distribution criterion](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Qualify the private channel with the three required accounts and retain the live receipt and Extent report. |
| 16 | **P3 · Test Kit example portability** · [Test Kit adoption](../../lib/README.TestKit.md) | 48 (15+10+15+8) | Verify IntelliJ import from the isolated cache. An automated test already compiles the example and checks its verdict against the published JAR. |

<details>
<summary><strong>Score legend and closure</strong></summary>

- **90–100** · Immediate attention. **75–89** · Substantial risk or impact. **50–74** · Schedulable work.
- Feasibility reflects the size of the change, available evidence and the owner's ability to execute it.
- Close an item when its owner's acceptance criterion and original receipt agree.

</details>

<a id="închidere-și-transfer"></a>

## Closing and transferring findings

- [Release originals and installation evidence](../rentz/delivery/ATF_Retention.md#published-evidence-pair) · Published editions and their retention.
- [ADB preflight and LangGraph checks](ATF_Release_RAG.md#android-lease-preflight) · Integrated release controls.
- [Test baseline](../governance/ATF_Test_Changes_Baseline.md) · Source, verification and evidence required for a test change.

<a id="biblioteci-comune"></a>

## Shared libraries

The producer owns the library, native tests and packaging. Include its version, SHA-256, reproduction and acceptance criterion in feedback. [Binary contracts and local checks](../../lib/README.md)

<a id="contract-generic-pentru-guvernanță"></a>

## Shared governance contract

The remaining typed inheritance API must preserve the existing Jupiter oracle. [Acceptance criteria](ATF_Shared_Governance.md#remaining-reuse-boundary) · [Ownership](../governance/Shared_Governance.md)

<a id="inventar-executabil-și-runtime-comun"></a>

### Executable inventory and runtime

[Infrastructure](../rentz/delivery/ATF_Infrastructure.md#rolurile-scripturilor-și-citirea-temp) owns physical workspace checks. [Shared governance](../governance/Shared_Governance.md) owns source classification and runtime inventory.
