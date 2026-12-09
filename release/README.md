# Livrarea Rentz Lab

## Pe scurt

Catalogul arată ultima ediție calificată și starea reală a descărcării. Rapoartele originale și copiile de audit rămân în depozitul extern de dovezi.

## Ultima ediție calificată

[Rentz Lab 0.36.0](0.36.0/README.md) este ediția publicată. Versiunea, APK-ul și dovezile de mai jos aparțin sursei atestate de tagul ediției.

| Artefact | Ce verifici | Legătură |
|---|---|---|
| APK și checksum | Binarul instalabil și amprenta SHA-256 publicată. | [GitHub Release v0.36.0](https://github.com/crististefanita/rentz/releases/tag/v0.36.0) |
| Notele ediției | Schimbarea livrată și limitele profilului verificat. | [Notele ediției](0.36.0/release-notes.md) |
| Manifest | Commitul sursă, semnătura, inventarul, dimensiunile și hash-urile. | [Manifestul ediției](0.36.0/release-validation.json) |
| Extent și receipt-uri originale | Regresia componentelor, acceptanța nativă, buildul și descărcarea verificată. | [Indexul dovezilor](0.36.0/reports/README.md) |

- Pentru un raport original, combină rădăcina din `qualification.evidenceRoot` cu valoarea `path` a dovezii din `qualification.evidence`, în manifest. Cheile `componentExtent` și `nativeExtent` indică cele două rapoarte HTML. Compară dimensiunea și SHA-256 înainte să îl folosești într-un audit.
- Catalogul surselor păstrează numai ultima ediție calificată; tagurile istorice și dovezile de audit sunt arhivate separat.
- Pentru comportamentul Android și Web, pornește de la [indexul dovezilor pentru adaptoare](../docs/rentz/adapters/README.md#rag-evidence). Manifestul versionat rămâne sursa pentru această ediție. Indexul trimite la dovezile distincte pentru host, Web local și Pages public, folosite la revizuirea RAG.
- [Fișa de recuperare Android 0.35.0](../docs/rentz/adapters/README.md#native-original-recovery) consemnează amprentele SHA-256 așteptate și rezultatul căutării în arhive pentru recipisa nativă și raportul Extent.

[Procesul livrării](../docs/rentz/delivery/ATF_Release.md) · [Calificarea componentelor](../docs/rentz/verification/ATF_Qualification.md)
