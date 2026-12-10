# Rentz distribution contracts

## At a glance

This package verifies the declared identity and acquisition of the APK. Android signing, installation and rendering have separate owners.

## Responsibility

| Component | Responsibility |
|---|---|
| ReleaseCatalog | Compares Gradle with the product edition dossier. It binds the single Game-section version to the published edition or the verified test APK. |
| ApkDownloadTarget | Declares the repository, version, complete payload and SHA-256 before access. |
| ReleaseDownloadAcceptance | Explicit live CLI with six comparisons and Extent. The offline regression leaves it out. |
| GitHubApkDownload | Checks metadata, bounds redirects and reads the full payload. Credentials stay with the API origin. |
| `retrieval.ReleaseCorpusSearch` | Validates the corpus and filters, then produces the index, citations and abstention signal. |
| `qualification.ReleaseQualification` | Checks the candidate and receipts against the gates and records signing and review eligibility. Corpus abstention blocks both decisions. |
| ReleaseReadinessRag | Assembles the report and rechecks the source and index before writing. |
| NativeUiEvidence and AndroidSourceEvidence | Qualify the game receipt and bind the APK and Android manifest to the qualified source. |
| NativeExtentEvidence | Reconciles original PNGs, step order and each expected/actual comparison with the native report. |
| ApkPayload and ReleasePaths | Check SHA-256, CRC for every ZIP entry and canonical paths. An error response is rejected as an APK. |

Components exercise the real loopback transport with small ZIP fixtures. Select live acceptance explicitly after publication. The [release process](../../../../../../../docs/rentz/delivery/ATF_Release.md) distinguishes the two platform proofs.

Start with the [prebuild and promotion decisions](../../../../../../../docs/rentz/delivery/ATF_Release.md#rag-stage-decisions). The report records each gate and its receipt. Publication uses the operator workflow described in that guide.
