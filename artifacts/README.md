# Rentz Lab delivery

## At a glance

The catalog keeps two qualified editions. Each edition includes its manifest and both original Extent reports in Git. GitHub Releases serves the signed APK and checksum.

## Automated test runs

The [JVM qualification workflow](../.github/workflows/rentz-jvm-qualification.yml) retains test results under `artifacts/runs/` in its workspace. Use the uploaded archives to read the XML, logs and receipts for a run.

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).

## Latest qualified edition

[Rentz Lab 0.36.6](0.36.6/README.md) is the published edition. Its version, APK and evidence are tied to the source attested by the tag.

| Artifact | What to verify | Link |
|---|---|---|
| APK and checksum | Installable binary and published SHA-256. | [GitHub Release v0.36.6](https://github.com/crististefanita/rentz/releases/tag/v0.36.6) |
| Edition notes | Delivered change and limits of the qualified profile. | [Release notes](0.36.6/release-notes.md) |
| Manifest | Source commit, signature, inventory, sizes and digests. | [Release manifest](0.36.6/release-validation.json) |
| Both original Extents and execution ZIP | Open the component and device reports. Verify the XML, logs and receipts in the ZIP. | [Evidence index](0.36.6/reports/README.md) · [Execution ZIP](0.36.6/reports/RentzLab-0.36.6-execution.zip) |

- The manifest records the original location in `qualification.evidenceRoot`. A portable dossier preserves each `qualification.evidence` path under `originals/`. The `componentExtent` and `nativeExtent` entries identify the HTML reports. [Live checkout and offline verification](../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
- Compare the size and SHA-256 with the manifest before using a report for audit. The catalog retains the current and previous qualified editions. Historical tags and evidence have separate retention.
- For Android and Web behavior, start from the [adapter evidence index](../docs/rentz/adapters/README.md#rag-evidence). The versioned manifest remains the source for this edition. The index leads to separate host, local Web and public Pages records for RAG review.
- The [Android 0.35.0 recovery record](../docs/rentz/adapters/README.md#native-original-recovery) lists the expected SHA-256 and the archive search outcome for the native receipt and Extent report.

## Previous qualified edition

[Rentz Lab 0.36.5](0.36.5/README.md) keeps both original Extents in Git. The manifest lists its execution ZIP under `qualification.evidence.executionArchive` for retrieval from the original evidence store or portable dossier. [APK and checksum](https://github.com/crististefanita/rentz/releases/tag/v0.36.5) · [Evidence index](0.36.5/reports/README.md)

[Delivery process](../docs/rentz/delivery/ATF_Release.md) · [Component qualification](../docs/rentz/verification/ATF_Qualification.md)
