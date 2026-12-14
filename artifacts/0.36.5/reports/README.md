# Rentz Lab 0.36.5 qualification evidence

| Stage | Originals in the manifest | Observed result |
|---|---|---|
| Offline regression | componentExtent, componentReceipt, androidJvmReceipt, executionArchive | 650 Maven and 191 Android JVM tests passed. The archive retains 106 JUnit XML files, build logs and Gradle seals. |
| Native acceptance | nativeExtent, nativeReceipt, uiSanityBuild, nativeDevelopmentLedger | Rentz, Tricks and Whist. 101 audited transitions and 36 captures in Extent. |
| Gradle reuse | gradleReuseAudit, langGraphCheckpoint, langGraphReplay | 153 game-core cases and 191 app cases. Both sets of original XML files match by SHA-256. |
| Installed signed APK | signedSmokeReceipt, signedSmokeHome, signedSmokeSetup, signedSmokeHomeHierarchy, signedSmokeSetupHierarchy, signedSmokeSignature | API 28 verified the installed digest, setup and restoration. |
| Release build and publication | productBuild, ragReport, publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | Signed bytes match both verified download channels. |

The manifest records each original file’s relative path, size and SHA-256. The portable dossier retains those files and the APK under the live data root.

[Original component Extent](component-suite-extent.html) · [Original Android Extent with captures](android-extent.html)

[Edition manifest](../release-validation.json) · [Delivery process](../../../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
