# Dovezi pentru Rentz Lab 0.33.0

Acest manifest leagă ediția publicată de commit, artefactul semnat, verificările offline și acceptanța nativă. Rapoartele Extent originale conțin observațiile așteptate și observate și capturile native inline Base64; ele rămân în depozitul extern de audit, nu în surse.

| Poartă | Rezultat și dovadă |
|---|---|
| Componente și guvernanță | 95 suite, 758 teste; zero eșecuri, erori sau teste sărite. Raport Extent și receipt-ul sunt hash-uite în manifest. |
| Android JVM și Maven | PASS pe sursa fixată `bc23c78d0264bd6f0f02924b6a094000abbb717c`. |
| Android nativ | Trei jocuri complete consecutive: Rentz primul, apoi Tricks și Whist; profil 720×1280, densitate 360, font 150%; 101 tranziții auditate independent. Raportul Extent include capturi originale inline Base64. |
| Build semnat | APK de producție, versiunea 0.33.0, cod 37, `debuggable=false`; SHA-256 verificat. |
| Publicare și descărcare | Tagul `v0.33.0`, APK și checksum verificate din GitHub atât autentificat, cât și anonim. |

Manifestul indică pentru fiecare dovadă calea externă, dimensiunea și SHA-256. [Manifestul calificării](../release-validation.json) · [Procesul de livrare](../../../docs/rentz/ATF_Release.md)
