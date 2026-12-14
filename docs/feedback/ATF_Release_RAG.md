# Feedback · Release RAG

<a id="test-execution-audit"></a>

## Open release checks

<a id="first-private-apk-qualification"></a>

### Qualify the first staged APK in the private Actions caller

**P1 · Waiting for a runner.** Candidate 0.36.7 is in staging. The pinned private caller needs an online runner with the release label. [Actions procedure](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification)

The hosted caller gate verifies the dispatch, commit format and version before assigning Windows work. Update the caller's reviewed workflow reference before the first qualification run. [Caller check](../../.github/workflows/rentz-apk-qualification.yml)

| Close the item when | Original evidence |
| --- | --- |
| One qualified source binds regression, native acceptance, signing and installed smoke. | APK qualification receipt, both original Extent reports and the candidate checksum. |
| Both branches declare the linked execution ZIP for that edition. | Catalog digest, the clean-clone ZIP verdict and the publication closeout receipt. |
| The advisory pilot reviews the original signed dossier from the private run. | Review receipt linking the installation report, signature proof and original XML. |

The [published Android dossier](../../artifacts/README.md) holds the latest signed APK and originals from manual qualification.

<a id="calificarea-permisiunilor-pe-canalul-github"></a>

## Qualification of GitHub channel permissions

**P3 · Rentz distribution.** The RAG launcher checks identity, permissions and Git operations on the private test channel. Closure requires the live PASS receipt and its Extent report with three distinct identities and a released reservation. [Qualification workflow](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Prepare the private test channel, two writers and one reader. Verify authentication against distinct GitHub IDs.
- Retain the reader's write refusal, the foreign SHA refusal and the coordinated promotion evidence. [Component checks](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)

<a id="apk-launcher-preflight"></a>
<a id="offline-library-bootstrap"></a>
<a id="android-native-resume"></a>
<a id="android-lease-preflight"></a>
<a id="langgraph-apk-native-origin"></a>

[Quick registry and Maven cache](../rentz/verification/ATF_TestingGuide.md#quick-release-preflight) · [Android preflight and resume](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification) · [LangGraph review](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review)
