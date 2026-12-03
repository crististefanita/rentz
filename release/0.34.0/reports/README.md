# Dovezi de calificare pentru Rentz Lab 0.34.0

Această ediție leagă sursa, testele, APK-ul semnat și publicarea GitHub prin manifest și prin receipt-uri cu SHA-256. Rapoartele HTML Extent păstrează comparațiile așteptat/observat; raportul nativ include capturile originale inline Base64.

| Poartă | Dovadă |
|---|---|
| Maven și componente | 65 de suite, 607 teste; toate au trecut. |
| Android JVM | 31 de suite, 159 de teste; toate au trecut. |
| Android nativ | Trei jocuri complete consecutive: Rentz, Tricks și Whist; profil 720×1280, densitate 360, font 150%; 101 tranziții auditate. |
| Build și semnătură | APK de producție 0.34.0, cod 38, `debuggable=false`; SHA-256-ul din manifest. |
| Publicare și descărcare | Tag `v0.34.0`; APK și checksum descărcate și verificate autentificat și anonim. |

Dovezile complete sunt păstrate în `C:/work/rentz_back/.imp`, sub directoarele `components`, `android-acceptance` și `distribution`. Căile, dimensiunile și hash-urile fiecărui receipt utilizat sunt indexate în `release-validation.json`.

[Manifestul ediției](../release-validation.json) · [Procesul de livrare](../../../docs/rentz/ATF_Release.md)
