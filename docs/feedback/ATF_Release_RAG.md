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

The bounded [Quick review in RAG](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) owns the tests-only route.

<a id="apk-launcher-preflight"></a>

### Validate the release launcher registry before staging

**P1 · Release infrastructure.** The 0.36.6 preflight exposed two gaps.

- The [infrastructure registry](../../config/infrastructure-workspaces.json) now lists the execution ZIP producer and verifier.
- The closeout control now expects the current diagnostic when report declarations are missing. It still requires the refusal.

| Follow-up | Close when |
| --- | --- |
| Run the actual registry scan in Quick when PowerShell release producers or their registry change. | An unregistered producer and the closeout case for missing declarations are checked before the full suite, emulator or signing starts. |
| Keep the original refusal and the registry verdict. | The Quick receipt links the diagnostics and identifies the triggering paths. |

<a id="offline-library-bootstrap"></a>

### Qualify reuse of identical Maven cache entries

**P2 · Offline regression.** The 0.36.6 Maven log shows `install-file` for pinned local libraries during bootstrap. The [root POM](../../pom.xml) installs these binaries as inputs to the Rentz tests.

| Cache case | Required evidence |
| --- | --- |
| Empty or changed | Install the pinned JAR and POM under the cache reservation. Verify both digests. |
| Already verified | Reuse the two matching files. Retain the decision and the same consumer test population. |

Exercise cold, warm and concurrently used caches before changing the default.

## Integrated evidence checks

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
