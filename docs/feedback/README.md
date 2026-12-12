<a id="feedback-și-responsabilități"></a>
# Feedback and ownership

<a id="pe-scurt"></a>
## At a glance

The [Rentz register](ATF_Rentz.md) tracks open rule, modeling and integration gaps. Stable rules belong in the [Rentz guides](../rentz/README.md). Evidence from individual runs stays in external storage.

- [Rentz UI feedback](ATF_Rentz_UI_ToDo.md) tracks remaining differences in interaction, geometry and scoring through component checks and targeted native evidence. The [graphics library](../../rentz-lab-app/ui-library/README.md) and Rentz adapters have separate checks.
- [Integrity and quality](ATF_RentzQuality.md) owns outstanding strategy and documentation criteria. Validation, lifecycle, source governance and [consumer qualification](../rentz/verification/ATF_Qualification.md) each have an owner and evidence. Native qualification records the real platform.
- [RAG feedback](ATF_Release_RAG.md) tracks the first APK qualification from the private Actions caller and the GitHub channel permissions. The [release guide](../rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente) owns Android gates.
- [Achievement expansion](ATF_Rentz_Achievements_ToDo.md) tracks candidate goals, synchronization and outstanding accessibility evidence. [Current integration](../rentz/adapters/ATF_UiIntegration.md#realizări-și-profil-local)

<a id="todo-uri-active-prioritate-100"></a>
## Active work ranked by priority

The table scores remediation priority by adding impact (40), unmet criteria (30), feasibility (20) and documentation debt (10). It shows each contribution and orders classes P1, P2, then P3. Within a class, the higher score comes first.

- **Impact, up to 40.** Effect on game correctness, data or a mandatory gate.
- **Unmet criteria, up to 30.** How much of the acceptance criterion remains outstanding.
- **Feasibility, up to 20.** A bounded reproduction, fix and owner raise the score. External access or an unresolved scope decision lowers it.
- **Documentation debt, up to 10.** Ambiguity or contradictions between the requirement source and closure criterion.

| Order | Priority and criterion | Priority /100 | Remaining work |
|---:|---|---:|---|
| 1 | **P1 · Native table, turn and score acceptance** · [UI backlog](ATF_Rentz_UI_ToDo.md) | 84 (39+23+14+8) | Observe a one-card or empty hand in a short window, forced pass, resumption after pause and ties. Check ranks in the fan and actor labels with enlarged text. |
| 2 | **P1 · Original-version rules and values** · [rule register](ATF_Rentz.md) | 84 (36+26+14+8) | Independently confirm the preset, unlabeled values and execution boundaries. Claims in the instructions require their own original-run evidence. |
| 3 | **P1 · First APK qualified in the private Actions caller** · [delivery feedback](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | Retain the signed and native evidence for the staged SHA and verify its execution ZIP from the published catalog. |
| 4 | **P1 · Auto play and delegation timing** · [turn criteria](ATF_Rentz_UI_ToDo.md#p1--bifa-automat-și-ritmul-turei) | 81 (33+25+15+8) | The JVM verifies a single choice and cancellation of a scheduled decision. On the APK, confirm one frame per move, the actor frame and cancellation during navigation. |
| 5 | **P1 · Starting the reference application** · [rule register](ATF_Rentz.md) | 74 (31+28+9+6) | Determine why the WebView starts black and capture a reproducible working startup. |
| 6 | **P1 · Achievement identity, progress and accessibility** · [achievement backlog](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | The local foundation exists. Outstanding work includes profile import/sync, provenance, migration of thresholds and time zones, enlarged text and assistive catalog navigation. |
| 7 | **P1 · iOS support and qualification** · [iOS criteria](ATF_Rentz.md#platforma-ios) | 66 (20+25+14+7) | Decide whether iOS is in scope. Approval would require a native target, build, tests and independent evidence. |
| 8 | **P2 · AI promotion and hypothetical-deal calibration** · [Rentz quality](ATF_RentzQuality.md) | 82 (33+26+15+8) | Full offline continuation exists. Promotion requires independent comparison on fresh sets, a documented sampler and transport of the public ledger in integration. |
| 9 | **P2 · Native menu and history acceptance** · [U10–U11](ATF_Rentz_UI_ToDo.md) | 78 (30+23+17+8) | On the APK, confirm regular-weight title and table text, continuous separators, gestures and focus in the Name dialog. The shared plan and components leave raster behavior to platform qualification. |
| 10 | **P2 · Rule variants and configurable schedules** · [rule register](ATF_Rentz.md) | 77 (26+25+18+8) | Define contracts and cases for Totals Plus and disabled subgames before implementing either variant. |
| 11 | **P2 · Name policy in the shared dialog** · [UI backlog](ATF_Rentz_UI_ToDo.md) | 72 (25+22+16+9) | The J4 owner must align its UTF-16 filter with the consumer's character policy while preserving Rentz validation. |
| 12 | **P2 · Session compatibility and score migration** · [rule register](ATF_Rentz.md) | 67 (23+20+16+8) | Migrate older sessions and new profile options without losing or reinterpreting data. |
| 13 | **P2 · Gestures on the fixed history header** · [UI backlog](ATF_Rentz_UI_ToDo.md) | 65 (24+18+15+8) | Verify drags and flings originating on the fixed header. A drag scrolls. A tap opens exactly one detail. |
| 14 | **P2 · Typed test inheritance** · [shared governance contract](README.md#contract-generic-pentru-guvernanță) | 61 (20+18+15+8) | Qualify a reusable inheritance API against Rentz's existing Jupiter cases before moving this remaining local adapter. |
| 15 | **P3 · GitHub reservation permissions** · [distribution criterion](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Qualify the private channel with the three required accounts and retain the live receipt and Extent report. |
| 16 | **P3 · Test Kit example portability** · [Test Kit adoption](../../lib/README.TestKit.md) | 48 (15+10+15+8) | Verify IntelliJ import from the isolated cache. An automated test already compiles the example and checks its verdict against the published JAR. |

Scores of 90–100 require immediate attention, 75–89 indicate substantial risk or impact, and 50–74 identify schedulable work. Lower scores reflect more limited impact or feasibility. Close a requirement when the owner's acceptance criterion and receipt agree.

<a id="închidere-și-transfer"></a>
## Closing and transferring findings

- **P1 · Release originals and signed APK smoke (94/100) · Closed in 0.36.3.** The installed digest, signer and setup transition were verified on API 28. The published manifest identifies the original captures, hierarchies and receipt. [0.36.3 evidence](https://github.com/crististefanita/rentz/blob/cd25dc7c80c3f9cf00288d87b95106bf214da8a8/release/0.36.3/reports/README.md)

- Close a criterion with an identified source and verification.
- Move a stable mechanism into its owner's guide before removing its explanation from feedback.
- Record game rules, individual run data and common-library defects separately.

<a id="biblioteci-comune"></a>
## Shared libraries

[Shared governance adoption](ATF_Shared_Governance.md) records the current mechanisms, native acceptance and remaining inheritance API boundary.

The ATF producer owns the common libraries, their native tests and packaging. A producer request includes the JAR version, SHA-256, reproduction, expectation, observation and acceptance criterion. [Binary contracts and local checks](../../lib/README.md)

<a id="contract-generic-pentru-guvernanță"></a>
## Shared governance contract

**P2 · Typed test inheritance.** The shared library now runs the common checks. Rentz still owns the rules for method overrides, inherited tests and nested containers. The [acceptance record](ATF_Shared_Governance.md) identifies the verified cases and the outstanding API contract.

The shared API takes the repository root, active inventory and retention policy, and returns findings that identify the file and rule. To replace a local adapter, compare its inventory with the shared result, exercise each rejection and restore a passing input. Check the JAR/POM version and provenance separately.

<a id="inventar-executabil-și-runtime-comun"></a>
### Executable inventory and runtime

The common source reader supplies compiler syntax trees for classification and selection. Rentz declares each root, source set and build. Consumer tests exercise unsupported declarations and altered bootstrap bytes independently.

Runtime qualification checks the ordered classpath and recursively inventories classes and resources. The test boundary records what was loaded, and the launcher checks the same expectation before and after execution. Rentz owns the game rules, the player's observation and the meaning of the score.

- **Windows Git fixtures.** Consumers can verify long-path materialization, file bytes and process-scoped settings. The [infrastructure check](../rentz/delivery/ATF_Infrastructure.md#rolurile-scripturilor-și-citirea-temp) exercises the physical workspace.
