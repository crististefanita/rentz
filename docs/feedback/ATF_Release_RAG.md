# Feedback · Release RAG

<a id="test-execution-audit"></a>

## Repeated tests in release qualification

**P1 · Android packaging.** The 0.36.4 evidence identifies the same 190 Android source inputs by path and SHA-256 in regression, UI sanity and the signed build. The Gradle XML agrees on the executed app cases across all three runs and on the game-core cases across both builds. [Qualified source](https://github.com/crististefanita/rentz/commit/ab5810cb88cd44be76064388f36181f30968b745) · [Release evidence index](https://github.com/crististefanita/rentz/blob/24fe92223485bd355413f90a5da11569f803ceaa/release/0.36.4/reports/README.md)

| Stage | Executed cases | Purpose |
| --- | ---: | --- |
| Android JVM regression | 191 app | Establish the original component verdict and XML. |
| UI sanity build | 191 app + 153 game-core | The app run uses `rentz.uiEvidence` to produce the inspection data and history fixture for native acceptance. |
| Signed build | 191 app + 153 game-core | The launcher requests both Gradle test tasks again. This build also runs the Release checks, assembles and verifies the signed APK. |
| RAG prebuild, signed review and publication | Three reads of the same offline originals | All three RAG reports bind the same component Extent and per-suite receipt by SHA-256. |

The Maven reactor also ran 153 game-core cases. Its exact XML invocation labels differ from Gradle's. Matching totals alone cannot establish equivalence across the two runners.

- **Reuse target** — the signed build executes **344 cases** already present in the earlier Gradle populations.
- **Timing** — Gradle reported 5m 42s for the entire signed build, which includes compilation, lint and packaging. Measure test-task time separately before claiming a saving. [Build task selection](../../scripts/build-rentz-android.ps1)

### Proposed admission for signed packaging

Whist resolves one decision per component group and retains the original Extent, receipt and source fingerprint. Rentz can start with one narrower boundary inside the same candidate. [Whist evidence reuse](https://github.com/crististefanita/whist/blob/07fb324f81ccda594ead21cd3c489cd7ea22331f/docs/testing/execution/ATF_ReleaseEvidence.md#re-use-of-component-evidence)

```mermaid
flowchart LR
    accTitle: Proposed reuse decision for signed packaging
    accDescr: Compare the requested Gradle task with its original execution. Reuse an original only when the relevant inputs and evidence agree. Otherwise execute the task and seal its result.
    TASK["Requested Gradle task"] -->|describes| INPUTS["Sources, toolchain and dependencies"]
    ORIGINAL["Original XML, log and receipt"] -->|proves| MATCH{"Inputs and evidence agree?"}
    INPUTS -->|compares| MATCH
    MATCH -->|yes| KEEP["Reference the original"]
    MATCH -->|no or unknown| RUN["Execute the task"]
    KEEP -->|admits| PACK["Assemble and verify signature"]
    RUN -->|seals| PACK
    PACK -->|qualifies| SMOKE["Installed smoke and RAG closeout"]
```

<details>
<summary><strong>Legend — What a reusable result must prove</strong></summary>

- **App** — The first candidate is the plain debug JVM run from regression. The UI-sanity execution keeps its own fixtures and assertions.
- **Game core** — Evaluate the Gradle result from UI sanity against the same Gradle task in signed packaging. Seal its original XML, log and receipt first.
- **Fallback** — Execute when inputs, tools, dependencies, case inventory or original hashes cannot be verified. A source change reopens the corresponding scope.

</details>

The current release path continues to run both test tasks during packaging. A reuse change needs independent positive and negative admission controls and a measured comparison on the same APK candidate. [Release workflow](../rentz/delivery/ATF_Release.md)

### Hosted check on the published catalog

Quick on `24fe922` passed **127 tests** across **12 Surefire XML files**. The Android job compared the qualified source tag with the published catalog and recorded `SKIPPED` with `no-android-inputs-changed`. Both ZIP digests matched GitHub's upload log and the receipt hashes matched the extracted files. [Quick CI run and artifacts](https://github.com/crististefanita/rentz/actions/runs/48799434709)


<a id="calificarea-permisiunilor-pe-canalul-github"></a>

## Qualification of GitHub channel permissions

**P3 · Rentz distribution.** The RAG launcher checks identity, permissions and Git operations on the private test channel. Closure requires the live PASS receipt and its Extent report with three distinct identities and a released reservation. [Qualification workflow](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Prepare the private test channel, two writers and one reader. Verify authentication against distinct GitHub IDs.
- Retain the reader's write refusal, the foreign SHA refusal and the coordinated promotion evidence. [Component checks](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
