# Comparative quality review

## Overview

The grades describe verification maturity on a 1–100 scale. The table uses the locally available `origin/main` snapshots on 2026-12-12. For delivery, each project is assessed against its own product or evidence package.

| Project and revision | Docs 15% | Tests 20% | CI and RAG 20% | Delivery 20% | Reuse 15% | Governance 10% | Weighted grade |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Whist J4 · `969fd83` | 95 | 94 | 91 | 95 | 98 | 97 | **94.7** |
| Rentz · `439f9c2` | 92 | 94 | 92 | 93 | 86 | 94 | **91.9** |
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
| Rentz | Both retained editions passed a fresh size and SHA-256 comparison of **46 portable originals**, four Git Extent files, the APKs and their checksums. 0.36.5 records **841 JVM cases**, three native hands and the installed signed digest. | Git carries the Extent originals. Raw XML, logs and other portable originals are in the live dossier. Gradle reuse proves two tasks within the same source revision. [0.36.5 evidence](../../release/0.36.5/reports/README.md) · [Gradle admission](../rentz/delivery/ATF_Release.md) |
| Chess | The published workflow resolves a source base, plans the review and retains LangGraph checkpoints and selected JVM receipts. All **eight archived ZIPs** from the two retained editions matched their inventories. | Hosted source review and Android release qualification are independent operations. [Actions workflow](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/.github/workflows/chess-rag.yml) · [Release evidence](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/release/0.18.4/reports/README.md) |
| ATF J1 | A focused receipt links launch ID, source, selector and observed invocation identities. Both sampled archived selections, Shop and AutoEx, match the XML and Extent hashes. | The reviewed tree has no hosted workflow. The public XML is a projection with the original's digest recorded in the receipt. [Receipt contract](https://github.com/crististefanita/atf_j1/blob/59b84a6b101ca0c73503ae705bb36f5052e43597/docs/testing/ATF_Test_Evidence.md) |
| ATF AI | A declared cohort binds JaCoCo to compiled classes and original Surefire results. The external review manifest qualifies source, selection and native verdicts. | The reviewed tree has no hosted workflow. Reuse starts with the local runner and evidence contract. [Coverage guide](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Test_Coverage.md) · [Review evidence](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Review_Evidence.md) |

GitHub confirmed successful executions of Quick on `439f9c2` and Chess RAG on `1f681be`. The Rentz 0.36.5 GitHub release exposes the APK and its checksum. [Rentz Quick](https://github.com/crististefanita/rentz/actions/runs/48959758820) · [Chess RAG](https://github.com/crististefanita/chess/actions/runs/48965792977) · [Rentz release](https://github.com/crististefanita/rentz/releases/tag/v0.36.5)

## Next changes in Rentz

The grades above belong to the pinned audit. Use the rows below for open work and its closure criteria.

| Priority | Owner and open change | Evidence required |
| --- | --- | --- |
| P1 | **Release · Qualify the first staged APK in the private Actions caller.** [Delivery feedback](ATF_Release_RAG.md#first-private-apk-qualification) | Retain the native and installed-smoke receipts, the APK signature and both Extent originals. Verify the execution ZIP from a clean clone of the published catalog. Review the original signed Actions dossier with the advisory pilot. |

The [Quick RAG review](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) owns the bounded engine-test route. [Signed Gradle admission](../rentz/delivery/ATF_Release.md) and [editorial reconciliation](../rentz/verification/ATF_Qualification.md) describe their separate reuse rules.

## Integrated checks

| Area | Evidence |
| --- | --- |
| Focused JVM receipts | The offline verifier checks original XML, log and the exact invocations. Discovery controls exercise an equal-count substitution with renewed hashes and a foreign launch ID. [Receipt guide](../rentz/verification/ATF_TestingGuide.md#focused-selection-receipt) |
| Engine replay and last tricks | Quick selects both unit suites. They cover public-state divergence, sole first place across every feasible deal, and incomplete enumeration or replay. The existing AI continuation component covers the longer flow. [Replay suite](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/FullMatchRolloutUnitTest.java) · [Last-tricks suite](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/LastTricksWinProofUnitTest.java) |
| LangGraph producer layouts | The pilot reads the sealed game-core origin in the manual `ui-sanity` and Actions `ui-build` paths. The controls verify restored evidence, altered XML, a foreign source receipt and a linked producer. [Pilot contract](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review) |
