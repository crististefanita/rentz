# Dovezi de calificare pentru Rentz Lab 0.36.1

| Etapă | Dovadă originală | Rezultat observat |
|---|---|---|
| Regresie offline | componentExtent, componentReceipt, androidJvmReceipt | Au trecut 641 teste Maven și 191 teste Android JVM. |
| Acceptanță Android | nativeExtent, nativeReceipt, uiSanityBuild | RENTZ, TRICKS, WHIST pe profilul compact. 101 tranziții auditate și 36 capturi PNG inline. |
| APK semnat | productBuild, ragReport | Aceeași sursă, semnătură și amprentă SHA-256. |
| Publicare | publicationReceipt, publicationExtent, githubRelease, anonymousDownload, downloadExtent | APK-ul și checksum-ul coincid pe căile autentificată și anonimă. |

Manifestul indică pentru fiecare fișier original calea relativă la rădăcina de dovezi, dimensiunea și SHA-256. Receipt-ul nativ consemnează și restaurarea datelor și a afișajului, precum și eliberarea rezervării.

[Manifestul ediției](../release-validation.json) · [Procesul de livrare](../../../docs/rentz/delivery/ATF_Release.md)

Quick CI a trecut 127 teste Maven și 191 teste Android JVM pe candidat. JaCoCo a măsurat 1474 din 2184 ramuri Android. Comparația exclusiv editorială a păstrat recipisa de omitere. [Quick pe candidat](https://github.com/crististefanita/rentz/actions/runs/48549282823) · [Comparația editorială](https://github.com/crististefanita/rentz/actions/runs/48545155013)
