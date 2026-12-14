# Livrarea Rentz Lab

## Pe scurt

Catalogul păstrează două ediții calificate. Fiecare ediție are în Git manifestul și ambele rapoarte Extent originale. GitHub Releases publică APK-ul semnat și checksum-ul.

## Rulări automate de teste

[Workflow-ul de calificare JVM](../.github/workflows/rentz-jvm-qualification.yml) păstrează rezultatele testelor în `artifacts/runs/` în spațiul său de lucru. Arhivele încărcate conțin XML-urile, logurile și recipisele rulării.

[Verificarea comună a rapoartelor](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).

## Ultima ediție calificată

[Rentz Lab 0.36.6](0.36.6/README.md) este ediția publicată. Versiunea, APK-ul și dovezile de mai jos aparțin sursei atestate de tagul ediției.

| Artefact | Ce verifici | Legătură |
|---|---|---|
| APK și checksum | Binarul instalabil și amprenta SHA-256 publicată. | [GitHub Release v0.36.6](https://github.com/crististefanita/rentz/releases/tag/v0.36.6) |
| Notele ediției | Schimbarea livrată și limitele profilului verificat. | [Notele ediției](0.36.6/release-notes.md) |
| Manifest | Commitul sursă, semnătura, inventarul, dimensiunile și hash-urile. | [Manifestul ediției](0.36.6/release-validation.json) |
| Ambele rapoarte Extent originale și ZIP-ul de execuție | Deschide rapoartele componentelor și ale probei pe dispozitiv. Verifică XML-urile, logurile și recipisele din ZIP. | [Indexul dovezilor](0.36.6/reports/README.md) · [ZIP-ul de execuție](0.36.6/reports/RentzLab-0.36.6-execution.zip) |

- Manifestul consemnează locația inițială în `qualification.evidenceRoot`. Dosarul portabil păstrează sub `originals/` fiecare cale din `qualification.evidence`. Cheile `componentExtent` și `nativeExtent` indică rapoartele HTML. Compară dimensiunea și SHA-256 înainte să îl folosești într-un audit. [Checkout-ul live și verificarea offline](../docs/rentz/delivery/ATF_Release.md#live-checkout-closeout)
- Catalogul păstrează edițiile calificate curentă și precedentă. Tagurile istorice și dovezile de audit sunt arhivate separat.
- Pentru comportamentul Android și Web, pornește de la [indexul dovezilor pentru adaptoare](../docs/rentz/adapters/README.md#rag-evidence). Manifestul versionat rămâne sursa pentru această ediție. Indexul trimite la dovezile distincte pentru host, Web local și Pages public, folosite la revizuirea RAG.
- [Fișa de recuperare Android 0.35.0](../docs/rentz/adapters/README.md#native-original-recovery) consemnează amprentele SHA-256 așteptate și rezultatul căutării în arhive pentru recipisa nativă și raportul Extent.

## Ediția calificată precedentă

[Rentz Lab 0.36.5](0.36.5/README.md) păstrează în Git ambele rapoarte Extent originale. Manifestul indică ZIP-ul de execuție în `qualification.evidence.executionArchive` pentru recuperare din depozitul original sau din dosarul portabil. [APK și checksum](https://github.com/crististefanita/rentz/releases/tag/v0.36.5) · [Indexul dovezilor](0.36.5/reports/README.md)

[Procesul livrării](../docs/rentz/delivery/ATF_Release.md) · [Calificarea componentelor](../docs/rentz/verification/ATF_Qualification.md)
