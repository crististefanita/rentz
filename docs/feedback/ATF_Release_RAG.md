# Feedback · Release RAG

<a id="test-execution-audit"></a>

## Open release checks

<a id="first-private-apk-qualification"></a>

### Qualify the first staged APK in the private Actions caller

**P1 · Release operator.** Run the [APK qualification workflow](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification) for the next eligible candidate. The original signed Gradle reuse rules and [execution ZIP audit](../rentz/delivery/ATF_Release.md#execution-proof-catalog) have their own procedures.

| Close the item when | Original evidence |
| --- | --- |
| One qualified source binds regression, native acceptance, signing and installed smoke. | APK qualification receipt, both original Extent reports and the candidate checksum. |
| Both branches declare the linked execution ZIP for that edition. | Catalog digest, the clean-clone ZIP verdict and the publication closeout receipt. |
| The advisory pilot reviews the original signed dossier from the private run. | Review receipt linking the installation report, signature proof and original XML. |

The [published Android dossier](../../release/README.md) holds the signed APK and originals from the manual qualification path. This item closes with the execution and publication receipts from the private Actions caller.

The bounded [Quick review in RAG](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) owns the tests-only route.

## Integrated evidence checks

<a id="apk-launcher-preflight"></a>

### Check the launcher registry before Maven Quick

- Quick cites the pinned Git diff. PowerShell, registry and release manifest changes trigger the existing infrastructure scan and the shared catalog declaration check.
- An unavailable base selects the checks. The receipt and log retain the selected paths and any refusal. [Quick preflight](../rentz/verification/ATF_TestingGuide.md#quick-release-preflight)

- **Hosted proof.** Quick on 4632e4b admitted the launcher registry and both retained report declarations. [Reconciled receipt](https://github.com/crististefanita/rentz/actions/runs/49129784826/artifacts/16682558103) · [Original verdict and log](https://github.com/crististefanita/rentz/actions/runs/49129784826/artifacts/16682284777)

<a id="offline-library-bootstrap"></a>

### Reuse verified Maven library pairs

- The launcher holds the cache reservation through Maven and the final digest check. Each installed pair is reused when its JAR and POM match the pinned files.
- Maven repairs the affected pairs. The receipt records the decision per library alongside the original run log. [Maven cache evidence](../rentz/verification/ATF_TestingGuide.md#managed-maven-bootstrap)

- **Execution proof.** Hosted Quick installed six pairs in a fresh cache. Local controls reused all six in a warm cache and repaired just the altered pair, with the same 261 Maven invocations. [Hosted Maven evidence](https://github.com/crististefanita/rentz/actions/runs/49129784826/artifacts/16682284777) · [Cache controls](../../atf-tests/tools/test-cache-lease.ps1)

<a id="android-native-resume"></a>

### Reuse original inputs when native acceptance resumes

The launcher admits the same SHA and version and the original sealed regression and UI build. The offline checks cover a fresh native attempt, foreign source, altered or missing inputs and an existing native directory. The first private Actions qualification supplies the real device evidence. [Resume procedure](../rentz/delivery/ATF_Release.md#resume-native-acceptance)

<a id="android-lease-preflight"></a>

### Check the Android route before regression

The launcher provisions the reservation directory and issues `get-state` under a short lease. A busy reservation, offline bridge or lost owner blocks regression and leaves an auditable receipt. The offline checks exercise provisioning, ownership, reset and the stage order. [Runner and evidence](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification)

<a id="langgraph-apk-native-origin"></a>

### Read both sealed game-core locations in LangGraph

The advisory pilot opens `ui-sanity` in the manual dossier and `ui-build` in Actions. The offline controls cover both layouts, a replaced XML, a sealed foreign receipt and a linked producer. The next private APK qualification supplies the real Actions dossier for the advisory review. [Pilot contract](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review) · [First private APK](#first-private-apk-qualification)

The original manual 0.36.5 dossier matched all 47 signed JUnit files and reproduced the advisory verdict on replay.

<a id="calificarea-permisiunilor-pe-canalul-github"></a>

## Qualification of GitHub channel permissions

**P3 · Rentz distribution.** The RAG launcher checks identity, permissions and Git operations on the private test channel. Closure requires the live PASS receipt and its Extent report with three distinct identities and a released reservation. [Qualification workflow](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Prepare the private test channel, two writers and one reader. Verify authentication against distinct GitHub IDs.
- Retain the reader's write refusal, the foreign SHA refusal and the coordinated promotion evidence. [Component checks](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
