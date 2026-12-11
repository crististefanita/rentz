# Dovezile calificării Rentz Lab 0.36.3

| Etapă | Originale în manifest | Rezultat observat |
|---|---|---|
| Regresie offline | [Extent de componente](component-suite-extent.html) · componentReceipt, androidJvmReceipt, executionArchive | Au trecut 641 teste Maven și 191 Android JVM. Arhiva păstrează 105 fișiere JUnit XML și logurile buildului. |
| Acceptanță nativă | [Extent nativ](android-extent.html) · nativeReceipt, uiSanityBuild, nativeDevelopmentLedger, developmentLedgerOrigin | Rentz, Levate și Whist. 101 tranziții auditate și 36 capturi în Extent. |
| APK semnat instalat | signedSmokeReceipt, signedSmokeHome, signedSmokeSetup, signedSmokeHomeHierarchy, signedSmokeSetupHierarchy, signedSmokeSignature | Pe API 28 s-au verificat amprenta instalată, configurarea și restaurarea. |
| Build și publicare | productBuild, ragReport, publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | Octeții semnați corespund pe ambele canale de descărcare verificate. |

Rapoartele Extent din linkuri reproduc exact octeții calificați de RAG. Manifestul leagă fiecare raport din catalog de dovada originală și include ambele copii în inventarul de integritate al ediției. Dosarul portabil păstrează setul complet de originale și APK-ul în rădăcina de date live.

[Manifestul ediției](../release-validation.json) · [Procesul de livrare](../../../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
