# Dovezile calificării Rentz Lab 0.36.4

| Etapă | Originale în manifest | Rezultat observat |
|---|---|---|
| Regresie offline | componentExtent, componentReceipt, androidJvmReceipt, executionArchive | Au trecut 643 teste Maven și 191 Android JVM. Arhiva păstrează 105 fișiere JUnit XML și logurile buildului. |
| Acceptanță nativă | nativeExtent, nativeReceipt, uiSanityBuild, nativeDevelopmentLedger, developmentLedgerOrigin | Rentz, Levate și Whist. 101 tranziții auditate și 36 capturi în Extent. |
| APK semnat instalat | signedSmokeReceipt, signedSmokeHome, signedSmokeSetup, signedSmokeHomeHierarchy, signedSmokeSetupHierarchy, signedSmokeSignature | Pe API 28 s-au verificat amprenta instalată, configurarea și restaurarea. |
| Build și publicare | productBuild, ragReport, publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | Octeții semnați corespund pe ambele canale de descărcare verificate. |

Manifestul consemnează calea relativă, dimensiunea și SHA-256 pentru fiecare original. Dosarul portabil păstrează aceste fișiere și APK-ul în rădăcina de date live.

[Extent componente original](component-suite-extent.html) · [Extent Android original cu capturi](android-extent.html)

[Manifestul ediției](../release-validation.json) · [Procesul de livrare](../../../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
