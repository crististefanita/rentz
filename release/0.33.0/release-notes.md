# Notele ediției 0.33.0

## Schimbare

Termenul de așteptare pentru acțiunile UI care citesc ierarhia Android a fost aliniat cu limita ADB. Timeout-ul nu mai poate opri validarea unei acțiuni înainte ca operația ADB permisă să se încheie.

## Calificare

- Regresie offline: 95 suite și 758 de teste; zero eșecuri, erori sau teste sărite.
- Android JVM și Maven au trecut pe sursa fixată `bc23c78d0264bd6f0f02924b6a094000abbb717c`.
- Acceptanță nativă: trei jocuri complete consecutive în același meci — Rentz, Tricks și Whist — pe profilul compact 720×1280, densitate 360 și font 150%. Oracolul independent a verificat 101 tranziții; raportul Extent păstrează capturi Android originale inline Base64.
- APK de producție: `RentzLab-0.33.0.apk`, versiune 0.33.0 (cod 37), semnătură de producție, `debuggable=false`, SHA-256 `5606af73b82b7d501fcb6eabe021f635ab04de44ef01a8d9931d216f54c973cd`.
- Publicare: tag `v0.33.0` legat de commitul calificat. APK-ul și fișierul checksum au fost descărcate cu autentificare și anonim, cu SHA-256 și arhiva ZIP verificate.

## Proveniență și limite

Rapoartele Extent originale, capturile, receipt-urile RAG, dovada de build și copiile descărcate rămân în depozitul extern de audit indicat în manifest. Acceptanța nativă acoperă configurația de ecran și cele trei jocuri enumerate; nu afirmă acoperire pentru toate rezoluțiile sau toate combinațiile de joc.

[Strategia de testare](../../docs/rentz/ATF_TestingStrategy.md) · [Procesul de livrare](../../docs/rentz/ATF_Release.md)
