# Adaptoare Android și Web

## Pe scurt

Pornește de la comportamentul pe care vrei să-l explici. Ghidul descrie contractul, codul îl implementează, iar rezultatul păstrat arată ce s-a observat. [Indexul ghidurilor Rentz](../README.md)

<a id="adapter-routes"></a>

## Trasee de la comportament la cod

| Întrebare | Cod și verificare |
| --- | --- |
| Ce reia sesiunea Android? | [MainActivity](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/MainActivity.java) deține navigarea. [SavedJson](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/SavedJson.java) și [SessionJson](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/SessionJson.java) validează salvarea. Vezi [contractul aplicației](../../../rentz-lab-app/app/README.md) și [cazurile de validare a sesiunii](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java). |
| Ce dovedește un gest nativ, un cadru sau o repornire? | [Runnerul nativ](../../../atf-tests/tools/run-shared-ui-sanity.ps1) selectează scenariul. [Publicatorul Extent](../../../atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java) prezintă observațiile. [Ghidul de acceptanță Android](ATF_Android.md) |
| Cum redeschide Web mâna salvată? | [Transportul local](../../../atf-ui-browser/pages/web/local-transport.mjs) citește profilul browserului. [Workerul](../../../atf-ui-browser/pages/web/engine-worker.mjs) transmite checkpointul către [RentzPage](../../../atf-ui-browser/pages/src/main/java/ro/cardtable/browser/RentzPage.java). [Reluarea în browser](../../../atf-ui-browser/README.md#browser-resumption) |
| Cine afișează masa, scorul și istoricul? | Vezi [integrarea UI comună](ATF_UiIntegration.md) și adaptoarele Web pentru [masă](../../../atf-ui-browser/pages/web/rentz-ui.mjs) și [scor](../../../atf-ui-browser/pages/web/rentz-score.mjs). [Verificările meniului și istoricului în browser](../../../atf-ui-browser/pages/verify-menu-history.mjs) |
| Unde sunt gestionate realizările și identitatea locală? | Vezi [ghidul de profil și realizări](ATF_AchievementsProfile.md) pentru eligibilitate și stocare pe fiecare client. |

<a id="rag-evidence"></a>

## Rezultate păstrate pentru următorul RAG

```mermaid
flowchart LR
    accTitle: Cum susține un rezultat păstrat o afirmație?
    accDescr: Identifică domeniul observat, potrivește sursa sau artefactul și verifică originalul înainte de a cita rezultatul.
    CLAIM["Afirmație"] -->|alege| SCOPE["Domeniu observat"]
    SCOPE -->|identifică| ID["Sursă sau artefact"]
    ID -->|indică| ORIGINAL{"Original verificat?"}
    ORIGINAL -->|da| CITE["Citează rezultatul"]
    ORIGINAL -->|nu| LIMIT["Consemnează lipsa"]
```

<details>
<summary><strong>Legendă — Cum susține un rezultat păstrat o afirmație?</strong></summary>

- **Domeniu.** Alege între host, Android nativ, buildul Web local și Pages public, în funcție de afirmație.
- **Identitate.** Confruntă revizia sursei sau a artefactului și dispozitivul, browserul ori selecția consemnată.
- **Original.** Verifică traseul, dimensiunea și SHA-256. Dacă la locația consemnată ai doar manifestul, citează-l și precizează că originalul lipsește de acolo.

</details>

| Dovadă | Ce susține |
| --- | --- |
| Android JVM, 8–9 dec. 2026 | Rularea Gradle izolată a consemnat 60 de cazuri în 9 suite. Selecții separate pe host au consemnat 50 de cazuri pentru lifecycle și persistență și 30 pentru realizări, profil și clasament. Selecțiile se pot suprapune. [Selecții pe host](ATF_Android.md#observed-android-evidence) |
| Android 0.36.0, sursa `0d681b8` | Proba nativă a încheiat Rentz, Levate și Whist la patru locuri pe API 28. RAG a validat cele 101 tranziții auditate și raportul Extent original. [Manifestul ediției](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) |
| Android 0.35.0, sursa `f75a6c3` | Manifestul publicat consemnează acceptanța nativă pentru Rentz, Levate și Whist la patru locuri pe API 28 și 101 tranziții auditate. [Manifestul publicat](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json) · [Originale și SHA-256](#native-original-recovery) |

<a id="web-evidence-records"></a>

### Dovezi Web consemnate

| Dovadă | Ce s-a consemnat și cum se verifică |
| --- | --- |
| Web local, 9 dec. 2026, revizia `3a1202bcc26cd2dbcbc1` | Rularea a consemnat 10.173 de comparații JVM, 51 de cazuri de viewport și 875 de comparații ale motorului compilat în suite distincte. Logul de build separă redarea, colectarea măsurată, cele 56 de mâini complete cu levate, 96 de cazuri Chromium pentru meniu și istoric și 19 profiluri de scor. [Protocol de build](../../../atf-ui-browser/README.md#compilare-și-verificări-locale) |
| Pages public, 9 dec. 2026, revizia `d39c652476e5f0d2e199` | Publicare din `cfa0f1f` și o observație de disponibilitate cu HTTP 200 și 25 de intrări în manifest. [Workflow GitHub Pages](https://github.com/crististefanita/rentz/actions/runs/48189677266) |
| Reluare publică, 9 dec. 2026 | O partidă de Levate la patru locuri s-a redeschis după reîncărcare la mâna 2/32, cu aceeași mână proprie, aceleași cărți jucate și aceleași totaluri. [Protocol de acceptanță în browser](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) |

### Localizarea originalelor

Căile din tabel sunt relative la directorul extern `validation`. Dosarul de transfer `rentz-readme-rag-20261209/rag-intake.json` consemnează dimensiunile și amprentele SHA-256, referința sursei live și limitele fiecărei afirmații. [Contractul depozitului de dovezi](../delivery/ATF_Infrastructure.md#host-evidence-handoff)

| Dovadă | Locație în arhivă |
| --- | --- |
| Android pe host | `rentz-content-depth-20261208/android-jvm-direct-result.json`, `rentz-lifecycle-transfer-20261209/lifecycle-junit.log`, `rentz-achievements-profile-20261209/achievement-profile-junit.log` |
| Release Android | [Originale recuperate și amprentele din manifest](#native-original-recovery). Pentru calea inițială, combină `qualification.evidenceRoot` cu valoarea `path` a fiecărei intrări. |
| Web local | `rentz-ui-browser-20261209/browser-components.log` și `rentz-ui-browser-20261209/pages-build.log` |
| Pages public | `rentz-achievements-profile-20261209/public-asset-revision.json` și `rentz-achievements-profile-20261209/public-pages-resume.json` |

<a id="native-original-recovery"></a>

### Recuperarea originalelor Android 0.35.0

| Intrare din manifest | Octeți așteptați | SHA-256 așteptat | Rezultatul căutării |
| --- | ---: | --- | --- |
| `nativeReceipt` | 126.308 | `27161fbb1cfcb3cb52dddf90e9c8e1d91267613196b9ae890798c29c34a40973` | SHA-256 verificat · `rentz-native-archive-20261209/verified-originals/result.json` |
| `nativeExtent` | 13.497.744 | `83fffc3e5840e31e56f30f9c22a2e538107a91ffb09bbe526549be04bda2b57c` | SHA-256 verificat · `rentz-native-archive-20261209/verified-originals/android-extent.html` |

- Arhiva locală a păstrat fișierele la căile din manifest. Pentru fiecare fișier recuperat, dimensiunea și SHA-256 au coincis cu manifestul înainte și după copierea în depozitul extern de dovezi. Recipisa `PASS` identifică același raport prin câmpul `extentReportSha256`.
- Folosește [manifestul ediției](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json) pentru rezultatul consemnat al acceptanței. Fișierul extern `validation/rentz-native-archive-20261209/native-original-recovery.json` consemnează aria căutării, amprentele fișierelor candidate și disponibilitatea celor două originale pentru următorul RAG.
- Pentru căutare, pornește de la [indexul ghidurilor din README-ul principal](../../../README.md#android-web-evidence), indexat ca `product-navigation` în [corpusul de release](../../../config/release-rag-corpus.json). Urmează legăturile și folosește originalele ca să verifici afirmația. [Lansatorul de release](../../../scripts/run-release-rag.ps1) evaluează separat calificarea și cere receipt-uri legate de sursa candidatului. [Ordinea calificării](../delivery/ATF_Release.md#ordinea-calificării-android-curente)
