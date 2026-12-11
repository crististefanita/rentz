# Rentz Lab 0.36.3 qualification evidence

| Stage | Originals in the manifest | Observed result |
|---|---|---|
| Offline regression | [Component Extent](component-suite-extent.html) · componentReceipt, androidJvmReceipt, executionArchive | 641 Maven and 191 Android JVM tests passed. The archive retains 105 JUnit XML files and build logs. |
| Native acceptance | [Native Extent](android-extent.html) · nativeReceipt, uiSanityBuild, nativeDevelopmentLedger, developmentLedgerOrigin | Rentz, Tricks and Whist. 101 audited transitions and 36 captures in Extent. |
| Installed signed APK | signedSmokeReceipt, signedSmokeHome, signedSmokeSetup, signedSmokeHomeHierarchy, signedSmokeSetupHierarchy, signedSmokeSignature | API 28 verified the installed digest, setup and restoration. |
| Release build and publication | productBuild, ragReport, publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | Signed bytes match both verified download channels. |

The linked Extent reports reproduce the exact bytes qualified by RAG. The manifest ties each catalog report to its original evidence and includes both copies in the edition integrity inventory. The portable dossier retains all originals and the APK under the live data root.

[Edition manifest](../release-validation.json) · [Delivery process](../../../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
