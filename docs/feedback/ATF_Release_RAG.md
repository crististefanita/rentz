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

<a id="calificarea-permisiunilor-pe-canalul-github"></a>

## Qualification of GitHub channel permissions

**P3 · Rentz distribution.** The RAG launcher checks identity, permissions and Git operations on the private test channel. Closure requires the live PASS receipt and its Extent report with three distinct identities and a released reservation. [Qualification workflow](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Prepare the private test channel, two writers and one reader. Verify authentication against distinct GitHub IDs.
- Retain the reader's write refusal, the foreign SHA refusal and the coordinated promotion evidence. [Component checks](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
