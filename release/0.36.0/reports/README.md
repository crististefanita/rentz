# Rentz Lab 0.36.0 qualification evidence

| Stage | Original evidence | Observed result |
|---|---|---|
| Offline regression | componentExtent, componentReceipt, androidJvmReceipt | 640 Maven tests and 185 Android JVM tests passed. |
| Android acceptance | nativeExtent, nativeReceipt, uiSanityBuild | RENTZ, TRICKS, WHIST on the compact profile. 101 audited transitions and 36 inline PNGs. |
| Signed APK | productBuild, ragReport | Same source, signing identity and SHA-256. |
| Publication | publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | Authenticated and anonymous APK and checksum copies match. |

The manifest gives each original file's path relative to the evidence root, size and SHA-256. The native receipt also records preservation of data, display and release of the reservation.

[Edition manifest](../release-validation.json) · [Delivery process](../../../docs/rentz/delivery/ATF_Release.md)
