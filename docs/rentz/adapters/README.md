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

## Dovezi pentru Android și Web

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

| Afirmație | Cu ce original o confrunți |
| --- | --- |
| Comportament Android pe JVM | Citește `rentz-android-jvm-evidence` din rularea Quick exactă. Decizia explică dacă a rulat Gradle. Deschide XML-urile, logul și recipisa suitei executate. [Dovezile Quick JVM](../verification/ATF_Qualification.md#quick-jvm-impact) |
| Comportament Android pe dispozitiv | Confruntă SHA-256 al APK-ului, nivelul API, scenariul și profilul de afișaj cu recipisa nativă și raportul Extent Android original. [Catalogul edițiilor](../../../artifacts/README.md) · [Acceptanța Android](ATF_Android.md#observed-android-evidence) |

<a id="web-evidence-records"></a>

### Dovezi Web

Folosește logul componentelor sau al buildului împachetat pentru comportamentul adaptorului. Pentru site-ul public, confruntă commitul publicării cu `asset-revision.json` servit. Pentru reluarea publică, compară starea înainte de reîncărcare și cea reluată în același profil. [Alegerea dovezii Web](../../../atf-ui-browser/README.md#observed-web-evidence) · [Workflow-ul Pages](../../../.github/workflows/rentz-pages.yml)

Pentru rulările arhivate, rezolvă câmpul `path` al intrării relativ la `qualification.evidenceRoot` sau la `originals/` din dosarul portabil. [Contractul depozitului de dovezi](../delivery/ATF_Infrastructure.md#host-evidence-handoff)

<a id="native-original-recovery"></a>

### Recuperarea din arhiva Android

Pentru 0.35.0, consultă `nativeReceipt` și `nativeExtent` în [manifestul ediției](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json). [Fișa de recuperare arhivată](https://github.com/crististefanita/rentz/blob/bdf207faa36151113af5dba694fb26040d3323da/docs/rentz/adapters/README.md#native-original-recovery) identifică inventarul extern și amprentele observate atunci.
