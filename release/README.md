# Livrarea Rentz Lab

## Pe scurt

Catalogul arată ultima ediție calificată și starea reală a descărcării. Rapoartele originale și copiile de audit rămân în depozitul extern de dovezi.

## Ultima ediție calificată

[Rentz Lab 0.36.4](0.36.4/README.md) este ediția publicată. Versiunea, APK-ul și dovezile de mai jos aparțin sursei atestate de tagul ediției.

| Artefact | Ce verifici | Legătură |
|---|---|---|
| APK și checksum | Binarul instalabil și amprenta SHA-256 publicată. | [GitHub Release v0.36.4](https://github.com/crististefanita/rentz/releases/tag/v0.36.4) |
| Notele ediției | Schimbarea livrată și limitele profilului verificat. | [Notele ediției](0.36.4/release-notes.md) |
| Manifest | Commitul sursă, semnătura, inventarul, dimensiunile și hash-urile. | [Manifestul ediției](0.36.4/release-validation.json) |
| Extent și receipt-uri originale | Regresia componentelor, acceptanța nativă, buildul și descărcarea verificată. | [Indexul dovezilor](0.36.4/reports/README.md) |

- Manifestul consemnează locația inițială în `qualification.evidenceRoot`. Dosarul portabil păstrează sub `originals/` fiecare cale din `qualification.evidence`. Cheile `componentExtent` și `nativeExtent` indică rapoartele HTML. Compară dimensiunea și SHA-256 înainte să îl folosești într-un audit. [Checkout-ul live și verificarea offline](../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
- Catalogul păstrează edițiile calificate curentă și precedentă. Tagurile istorice și dovezile de audit sunt arhivate separat.
- Pentru comportamentul Android și Web, pornește de la [indexul dovezilor pentru adaptoare](../docs/rentz/adapters/README.md#rag-evidence). Manifestul versionat rămâne sursa pentru această ediție. Indexul trimite la dovezile distincte pentru host, Web local și Pages public, folosite la revizuirea RAG.
- [Fișa de recuperare Android 0.35.0](../docs/rentz/adapters/README.md#native-original-recovery) consemnează amprentele SHA-256 așteptate și rezultatul căutării în arhive pentru recipisa nativă și raportul Extent.

## Ediția calificată precedentă

[Rentz Lab 0.36.3](0.36.3/README.md) își păstrează dovezile și manifestul. [APK și checksum](https://github.com/crististefanita/rentz/releases/tag/v0.36.3) · [Indexul dovezilor](0.36.3/reports/README.md)

[Procesul livrării](../docs/rentz/delivery/ATF_Release.md) · [Calificarea componentelor](../docs/rentz/verification/ATF_Qualification.md)
