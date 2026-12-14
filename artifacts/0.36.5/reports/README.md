# Dovezile calificării Rentz Lab 0.36.5

| Etapă | Originale în manifest | Rezultat observat |
|---|---|---|
| Regresie offline | componentExtent, componentReceipt, androidJvmReceipt, executionArchive | Au trecut 650 teste Maven și 191 Android JVM. Arhiva păstrează 106 fișiere JUnit XML, logurile buildului și manifestele Gradle. |
| Acceptanță nativă | nativeExtent, nativeReceipt, uiSanityBuild, nativeDevelopmentLedger | Rentz, Levate și Whist. 101 tranziții auditate și 36 capturi în Extent. |
| Reutilizare Gradle | gradleReuseAudit, langGraphCheckpoint, langGraphReplay | 153 de cazuri game-core și 191 din aplicație. XML-urile originale coincid după SHA-256. |
| APK semnat instalat | signedSmokeReceipt, signedSmokeHome, signedSmokeSetup, signedSmokeHomeHierarchy, signedSmokeSetupHierarchy, signedSmokeSignature | Pe API 28 s-au verificat amprenta instalată, configurarea și restaurarea. |
| Build și publicare | productBuild, ragReport, publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | Octeții semnați corespund pe ambele canale de descărcare verificate. |

Manifestul consemnează calea relativă, dimensiunea și SHA-256 pentru fiecare original. Dosarul portabil păstrează aceste fișiere și APK-ul în rădăcina de date live.

[Extent componente original](component-suite-extent.html) · [Extent Android original cu capturi](android-extent.html)

[Manifestul ediției](../release-validation.json) · [Procesul de livrare](../../../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
