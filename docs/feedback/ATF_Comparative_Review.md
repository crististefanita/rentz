# Comparative quality review

## Overview

The grades describe verification maturity on a 1–100 scale. The table uses the locally available `origin/main` snapshots on 2026-12-12. For delivery, each project is assessed against its own product or evidence package.

| Project and revision | Docs 15% | Tests 20% | CI and RAG 20% | Delivery 20% | Reuse 15% | Governance 10% | Weighted grade |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Whist J4 · `969fd83` | 95 | 94 | 91 | 95 | 98 | 97 | **94.7** |
| Rentz J5 · `439f9c2` | 92 | 94 | 92 | 93 | 86 | 94 | **91.9** |
| Chess J7 · `1f681be` | 94 | 97 | 97 | 97 | 89 | 96 | **95.3** |
| ATF J1 · `59b84a6` | 92 | 91 | 77 | 91 | 92 | 96 | **89.0** |
| ATF AI · `b020657` | 96 | 98 | 81 | 90 | 91 | 98 | **91.7** |

<details>
<summary><strong>Grade interpretation</strong></summary>

- **1–79** · Limited or partial evidence for the axis.
- **80–89** · Repeatable controls with gaps in scope or evidence availability.
- **90–94** · Verified executions and discoverable evidence for the main path.
- **95–100** · Strong identity, retention or negative controls at the audited boundary.

</details>

## Evidence behind the grades

| Project | Demonstrated strength | Remaining boundary |
| --- | --- | --- |
| Whist | 0.29.7 carried **12 collections and 1,041 invocations**. Seven affected collections ran **816 invocations**. Both retained APKs match their checksums. | The manifests identify Android Debug signing for the test channel. The maintenance diff selected zero native flows. [Impact policy](https://github.com/crististefanita/whist/blob/969fd83152aaf5eac858bd457f2480790f769130/docs/testing/execution/ATF_ReleaseEvidence.md) · [Retained evidence](https://github.com/crististefanita/whist/blob/969fd83152aaf5eac858bd457f2480790f769130/release/0.29.7/reports/README.md) |
| Rentz | Both retained editions passed a fresh size and SHA-256 comparison of **46 portable originals**, four Git Extent files, the APKs and their checksums. 0.36.5 records **841 JVM cases**, three native hands and the installed signed digest. | Git carries the Extent originals. Raw XML, logs and other portable originals are in the live dossier. Gradle reuse proves two tasks within the same source revision. [0.36.5 evidence](../../release/0.36.5/reports/README.md) · [Gradle admission](ATF_Release_RAG.md#test-execution-audit) |
| Chess | The published workflow resolves a source base, plans the review and retains LangGraph checkpoints and selected JVM receipts. All **eight archived ZIPs** from the two retained editions matched their inventories. | Hosted source review and Android release qualification are independent operations. [Actions workflow](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/.github/workflows/chess-rag.yml) · [Release evidence](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/release/0.18.4/reports/README.md) |
| ATF J1 | A focused receipt links launch ID, source, selector and observed invocation identities. Both sampled archived selections, Shop and AutoEx, match the XML and Extent hashes. | The reviewed tree has no hosted workflow. The public XML is a projection with the original's digest recorded in the receipt. [Receipt contract](https://github.com/crististefanita/atf_j1/blob/59b84a6b101ca0c73503ae705bb36f5052e43597/docs/testing/ATF_Test_Evidence.md) |
| ATF AI | A declared cohort binds JaCoCo to compiled classes and original Surefire results. The external review manifest qualifies source, selection and native verdicts. | The reviewed tree has no hosted workflow. Reuse starts with the local runner and evidence contract. [Coverage guide](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Test_Coverage.md) · [Review evidence](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Review_Evidence.md) |

GitHub confirmed successful executions of Quick on `439f9c2` and Chess RAG on `1f681be`. The Rentz 0.36.5 GitHub release exposes the APK and its checksum. [Rentz Quick](https://github.com/crististefanita/rentz/actions/runs/48959758820) · [Chess RAG](https://github.com/crististefanita/chess/actions/runs/48965792977) · [Rentz release](https://github.com/crististefanita/rentz/releases/tag/v0.36.5)

## Next changes in Rentz

| Priority | Change and owner | Acceptance evidence |
| --- | --- | --- |
| P1 | **CI · Add a read-only RAG review of the diff.** Reuse the Quick result on the pinned SHA. Apply the Chess plan-and-reconcile pattern to existing Rentz selectors. | An engine-test change retains base, head, impacted scope, original XML, log and receipt. It runs once and records zero app cases. An unavailable base yields a conservative plan. |
| P1 | **Release · Qualify the workflow on the first staged APK.** Use the local reusable workflow from the private release caller and retain the whole dossier. Adopt the compact Chess archive pattern for the execution evidence. | A real run binds the SHA, native verdict, APK signature, installed digest and both original Extent files. A clean checkout can verify a release asset containing the XML, logs and receipts using the catalog digest. |
| P1 | **Qualification · Prove reuse across revisions for one independent collection.** Start with a documentation-only change and the engine JVM cases. Adopt the existing Whist admission model after mapping the producer inputs. | An unchanged dependency closure admits the original XML and receipt. An engine resource change or a mismatched seal runs the collection afresh. Log measured time by stage. Keep mandatory native gates. |
| P2 | **Test evidence · Keep invocation identity for focused checks.** Extend the existing receipt with a launch ID and the selected case outcomes as in J1. | Two equal-count XML populations with different invocation identities yield different verdicts. Parameterized cases retain their native labels. |
| P2 | **Engine · Cover invalid public-state replay.** Target `FullMatchRollout.restore`, measured at **12/18 branches** in the local engine cohort. | A deterministic test accepts a valid replay and rejects a missing hand or divergent totals, turn, legal moves or deal points. An isolated negative control proves the assertion. Compare JaCoCo with identical production class bytes and keep the AI continuation component. [Replay contract](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/FullMatchRollout.java) |

~~~mermaid
flowchart LR
    accTitle: From a reviewable diff to an auditable APK
    accDescr: The source diff provides the plan and links to the Quick result. A staged APK candidate passes dedicated qualification. The original receipts support both reviews.
    DIFF["Pinned diff"] -->|selects| PLAN["RAG plan"]
    QUICK["Quick receipt"] -->|reconciles| PLAN
    PLAN -->|records| EVIDENCE["Evidence manifest"]
    CANDIDATE["Staged APK"] -->|qualifies| NATIVE["Native and signing gates"]
    NATIVE -->|adds originals| EVIDENCE
~~~

<details>
<summary><strong>Legend — Diff review and APK qualification</strong></summary>

- **Quick.** Reconcile the original results against the selected commit and scope.
- **APK.** Attach the native, signature and installed-digest receipts to the verified edition.

</details>

The private Actions launcher and the `MatchUtility` coverage change are local candidates. Their evidence is supplemental to the grades above. [Current release procedure](../rentz/delivery/ATF_Release.md) · [Quick evidence](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)
