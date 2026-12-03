# Notele ediției 0.34.0

## Interfață

Butonul **Next hand** de pe ecranul de scor ocupă mai puțină înălțime vizuală și rămâne centrat sub cărți. Zona vizuală a butonului este de 28 dp, cu un spațiu superior de 4 dp; ținta accesibilă păstrează înălțimea de 48 dp. Ecranul folosește un singur control nativ, fără noduri de accesibilitate duplicate.

## Calificare

- Regresie Maven: 65 de suite și 607 teste; zero eșecuri, erori sau teste sărite.
- Android JVM: 31 de suite și 159 de teste; zero eșecuri, erori sau teste sărite.
- Acceptanță Android nativă: trei jocuri complete consecutive în același meci — Rentz, Tricks și Whist — pe profilul compact 720×1280, densitate 360 și font 150%. Au fost auditate independent 101 tranziții; raportul Extent conține capturi Android originale inline Base64.
- APK de producție: RentzLab-0.34.0.apk, versiunea 0.34.0 (cod 38), semnătură de producție, `debuggable=false`, SHA-256 `2c90680a9907723587f57027d9f3e364d3953ffd31f327b00e730f1f39708949`.
- Publicare GitHub: tagul `v0.34.0`; APK-ul și fișierul checksum au fost descărcate autentificat și anonim. Ambele canale au returnat octeții și checksum-ul așteptați.

## Proveniență și limite

Rapoartele Extent originale, capturile, receipt-urile RAG și copiile descărcate rămân în depozitul extern de audit indicat în manifest. Acceptanța nativă califică profilul compact și cele trei jocuri menționate; nu afirmă acoperire pentru toate rezoluțiile sau combinațiile de joc.
