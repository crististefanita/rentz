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

**P1 · Release infrastructure.** The first 0.36.6 attempt stopped before regression because the execution ZIP producer and verifier were missing from the [infrastructure registry](../../config/infrastructure-workspaces.json). Both entries are part of the 0.36.6 candidate. The next attempt exposed a stale diagnostic in the closeout control for missing report declarations. The updated control still requires that refusal.

| Follow-up | Close when |
| --- | --- |
| Run the actual registry scan in Quick when PowerShell release producers or their registry change. | An unregistered producer and the closeout case for missing declarations are checked before the full suite, emulator or signing starts. |
| Keep the original refusal and the registry verdict. | The Quick receipt links the diagnostics and identifies the triggering paths. |

<a id="android-lease-preflight"></a>

### Check the shared reservation before Android qualification

**P1 · Android acceptance.** On the 0.36.6 runner, regression and the UI APK passed before the native launcher encountered a missing reservation directory. The resumed attempt used the same source and original passing receipts.

Close when a freshly provisioned runner creates the declared reservation directory before regression and validates the ADB route. An occupied reservation must leave the existing owner and device state intact. A failure before the first ADB command should offer a native-stage resume that checks the source and previous receipt digests. [Runner preparation](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification)

<a id="offline-library-bootstrap"></a>

### Qualify reuse of identical Maven cache entries

**P2 · Offline regression.** The 0.36.6 Maven log shows `install-file` for pinned local libraries during bootstrap. The [root POM](../../pom.xml) installs these binaries as inputs to the Rentz tests.

| Cache case | Required evidence |
| --- | --- |
| Empty or changed | Install the pinned JAR and POM under the cache reservation. Verify both digests. |
| Already verified | Reuse the two matching files. Retain the decision and the same consumer test population. |

Exercise cold, warm and concurrently used caches before changing the default.

<a id="langgraph-apk-native-origin"></a>

### Read either sealed game-core location in LangGraph

**P2 · Evidence review.** The manual dossier uses `ui-sanity`. The [APK launcher](../../scripts/run-rentz-apk-qualification.ps1) uses `ui-build`. The [advisory pilot](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review) currently recognizes the manual path.

Qualify both layouts with their original receipts. A positive control must open each known layout. Negative controls must reject substituted XML and receipts from a foreign run. Keep RAG as the qualification authority.

<a id="calificarea-permisiunilor-pe-canalul-github"></a>

## Qualification of GitHub channel permissions

**P3 · Rentz distribution.** The RAG launcher checks identity, permissions and Git operations on the private test channel. Closure requires the live PASS receipt and its Extent report with three distinct identities and a released reservation. [Qualification workflow](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Prepare the private test channel, two writers and one reader. Verify authentication against distinct GitHub IDs.
- Retain the reader's write refusal, the foreign SHA refusal and the coordinated promotion evidence. [Component checks](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
