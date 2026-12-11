# Rentz Lab delivery

## At a glance

The catalog identifies the latest qualified edition and download status. Original reports and audit copies are retained in the external evidence store.

## Latest qualified edition

[Rentz Lab 0.36.4](0.36.4/README.md) is the published edition. Its version, APK and evidence are tied to the source attested by the tag.

| Artifact | What to verify | Link |
|---|---|---|
| APK and checksum | Installable binary and published SHA-256. | [GitHub Release v0.36.4](https://github.com/crististefanita/rentz/releases/tag/v0.36.4) |
| Edition notes | Delivered change and limits of the qualified profile. | [Release notes](0.36.4/release-notes.md) |
| Manifest | Source commit, signature, inventory, sizes and digests. | [Release manifest](0.36.4/release-validation.json) |
| Original Extent and receipts | Component regression, native acceptance, build and verified download. | [Evidence index](0.36.4/reports/README.md) |

- The manifest records the original location in `qualification.evidenceRoot`. A portable dossier preserves each `qualification.evidence` path under `originals/`. The `componentExtent` and `nativeExtent` entries identify the HTML reports. [Live checkout and offline verification](../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
- Compare the size and SHA-256 with the manifest before using a report for audit. The catalog retains the current and previous qualified editions. Historical tags and evidence have separate retention.
- For Android and Web behavior, start from the [adapter evidence index](../docs/rentz/adapters/README.md#rag-evidence). The versioned manifest remains the source for this edition. The index leads to separate host, local Web and public Pages records for RAG review.
- The [Android 0.35.0 recovery record](../docs/rentz/adapters/README.md#native-original-recovery) lists the expected SHA-256 and the archive search outcome for the native receipt and Extent report.

## Previous qualified edition

[Rentz Lab 0.36.3](0.36.3/README.md) retains its original proof and manifests. [APK and checksum](https://github.com/crististefanita/rentz/releases/tag/v0.36.3) · [Evidence index](0.36.3/reports/README.md)

[Delivery process](../docs/rentz/delivery/ATF_Release.md) · [Component qualification](../docs/rentz/verification/ATF_Qualification.md)
