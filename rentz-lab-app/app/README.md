# Prezentarea Android Rentz

## Pe scurt

Modulul oferă o interfață nativă minimală pentru motorul Rentz: masă cu trei până la șase locuri, adversari Normal/Hard, cărți proprii, alegerea sub-jocului și istoricul punctelor. Interfața consumă nucleul vizual comun, cu profil de laborator și reguli Rentz proprii; calificarea fidelității față de aplicația originală rămâne distinctă.

[Nucleul UI](../../docs/rentz/adapters/ATF_UiIntegration.md) este consumat în configurația live: meniu, editor de nume, temă, chenare, geometrie, mână și depuneri. [Atlasul prezentării](src/main/java/ro/rentzlab/app/ui/README.md) delimitează adaptoarele Rentz, iar [feedback-ul](../../docs/feedback/ATF_Rentz_UI_ToDo.md) păstrează diferențele încă necalificate.

- Pe masă, bifa **Joc automat** îi dă AI-ului locul tău pentru mâna curentă. Debifezi oricând, iar controlul revine automat la tine la scor sau la revenirea în aplicație. [Contractul delegării](../../docs/rentz/game/ATF_Lifecycle.md#joc-automat-pentru-locul-tău)
- **Realizări** arată obiectivele acordate din joc. **Antrenament** are catalog și filtre proprii, pe același profil local. [Progres și eligibilitate](../../docs/rentz/adapters/ATF_AchievementsProfile.md)

**Verificare.** Folosește [ghidul de acceptanță nativă](../../docs/rentz/adapters/ATF_Android.md) pentru gesturi, randare și repornirea aplicației pe dispozitiv. În [indexul dovezilor pentru adaptoare](../../docs/rentz/adapters/README.md#rag-evidence) găsești rezultatele Android JVM și native păstrate pentru revizuirea RAG.

## Responsabilități

| Componentă | Contract |
|---|---|
| [MainActivity](src/main/java/ro/rentzlab/app/MainActivity.java) | Rute, lifecycle și emiterea unei comenzi pentru cadrul UI curent; compoziția este delegată. |
| [Prezentare Rentz](src/main/java/ro/rentzlab/app/ui/README.md) | Texte, profil, proiecții publice, secvențe, istoric și prezentarea levatei timp de 1,5 secunde. |
| [Perechea UI/core fixată](../ui-library/README.md) | `card-table-ui:0.3` oferă adaptorul Android, iar `card-table-core:0.3` oferă contractele portabile; manifestul verifică hash-urile și proveniența ambelor, fără motor Whist sau clase ATF în pachete. |
| [RentzApplication](src/main/java/ro/rentzlab/app/RentzApplication.java) | Un singur repository al sesiunii în proces, partajat între instanțele activității. |
| [SessionController](src/main/java/ro/rentzlab/app/lifecycle/SessionController.java) | Checkpoint pe proprietar, calcul pe copie separată și refuzul rezultatelor ori callback-urilor depășite. |
| [SessionRepository](src/main/java/ro/rentzlab/app/lifecycle/SessionRepository.java) | Generația proprietarului și serializarea verificării identității cu scrierea sau callback-ul. |
| [FileSessionStorage](src/main/java/ro/rentzlab/app/lifecycle/FileSessionStorage.java) | Înlocuire atomică din staging unic în cache; fișierele canonice și originale refuzate sunt păstrate. |
| [GameSession](src/main/java/ro/rentzlab/app/GameSession.java) | Comenzi validate de motor și jurnal reproductibil; UI-ul avansează câte o tură automatizată, iar simulările offline pot consuma turele până la următoarea decizie umană. |
| [SessionJson](src/main/java/ro/rentzlab/app/SessionJson.java) | Serializare explicită; observația actorului și jurnalul privat sunt documente distincte. |
| [SavedJson](src/main/java/ro/rentzlab/app/SavedJson.java) | Citire strictă a unui singur document și valori exacte înaintea restaurării. |
| [Componente de sesiune](src/test/java/ro/rentzlab/app/GameSessionTest.java) | Refuz fără jurnalizare, restaurare, istoric și frontiera informației. |
| [Componente UI proprii](src/test/java/ro/rentzlab/app/ui/) | Contracte Rentz reale, proiecții publice, profil, permis de cadru, scor și AAR; comparații capturate la evaluare. |
| [Istoric adaptiv](src/main/java/ro/rentzlab/app/ui/score/README.md) | Coloana mâinii rămâne fixă la derularea orizontală. Antetul rămâne vizibil dacă încape cel puțin un rând complet. Δ și Σ provin din mâinile confirmate. |
| [Componente ale salvării](src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) | Intrări invalide, limite numerice, compatibilitate explicită și vecini valizi. |
| [Componente de lifecycle](src/test/java/ro/rentzlab/app/lifecycle/) | Intercalări deterministe, proprietar înlocuit, anulare ignorată, refuz IO și livrări întârziate, fără emulator. |

La prima reluare după pornirea procesului, masa poate prezenta ultima levată confirmată din jurnal, dacă sesiunea se află încă la limita ei. Termenul vizual pornește la primul cadru pregătit și continuă la redesenare. [Contractul prezentării](src/main/java/ro/rentzlab/app/ui/README.md#continuitate-și-limite)

[Contractul de lifecycle](../../docs/rentz/game/ATF_Lifecycle.md) explică ordinea checkpoint-urilor, reluarea și limita calificării JVM. Politica AI primește numai observația permisă, chiar dacă motorul de fundal reconstruiește privat partida din seed și jurnal.

## Salvare și reluare

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Când devine vizibilă o schimbare a sesiunii Android
    accDescr: Controlerul pregătește o sesiune candidată. Proprietarul curent o salvează înainte de afișare. La redeschidere, sesiunea se reconstruiește din checkpoint.
    COMMAND["Comanda jucătorului"]
    CANDIDATE["Sesiune candidată"]
    OWNER{"Poate scrie proprietarul?"}
    KEEP["Checkpoint anterior"]
    SAVE["Checkpoint salvat"]
    VIEW["Masă actualizată"]
    RESUME["Sesiune restaurată"]
    COMMAND -->|pregătește| CANDIDATE
    CANDIDATE -->|transmite| OWNER
    OWNER -->|refuză| KEEP
    OWNER -->|scrie| SAVE
    SAVE -->|permite afișarea| VIEW
    SAVE -->|reia| RESUME
```

<details>
<summary><strong>Legendă — Starea salvată și intrarea jucătorului</strong></summary>

- **Pregătire.** Controlerul aplică intrarea legală pe o sesiune candidată și păstrează sesiunea vizibilă până la salvare. În timpul unei operații sau la o comandă invalidă, sesiunea anterioară rămâne vizibilă. [Controler](src/main/java/ro/rentzlab/app/lifecycle/SessionController.java)
- **Salvare.** Repozitoriul verifică proprietarul și scrie checkpoint-ul privat prin înlocuire atomică. La eșec, checkpoint-ul anterior se păstrează. [Repozitoriu](src/main/java/ro/rentzlab/app/lifecycle/SessionRepository.java)
- **Reluare.** La redeschidere, aplicația reia checkpoint-ul salvat. Acceptanța nativă verifică masa vizibilă și persistența pe APK-ul testat. [Acceptanța nativă](../../docs/rentz/adapters/ATF_Android.md#livrabile-și-limite)

</details>

## Contractul documentului salvat

Android și JVM folosesc același [JsonReader strict](https://javadoc.io/static/com.google.code.gson/gson/2.11.0/com.google.gson/com/google/gson/stream/JsonReader.html). `org.json` păstrează valorile validate și le serializează. [Build-ul](build.gradle) declară dependența.

Cititorul validează checkpoint-ul înainte să transmită comenzile motorului. O eroare lasă fișierul existent disponibil pentru diagnostic.

```mermaid
flowchart LR
    accTitle: Decodarea unei sesiuni Android salvate
    accDescr: Un singur document strict trebuie să aibă formă și identitate acceptate. Comenzile trebuie apoi rejucate legal înainte de returnarea checkpoint-ului.
    FILE["session.json privat"] -->|parsează| DOC{"Formă strictă și identitate acceptată?"}
    DOC -->|nu| REFUSE["Raportează eroarea și păstrează octeții"]
    DOC -->|da| REPLAY{"Comenzi legale la replay?"}
    REPLAY -->|nu| REFUSE
    REPLAY -->|da| RESUME["Întoarce checkpoint-ul validat"]
```

<details>
<summary><strong>Legendă — Ce inspectează cele două porți</strong></summary>

- **Document** — `JsonReader` strict cere un singur obiect și verifică limita de imbricare 16. Câmpurile duplicate sau neașteptate, sintaxa permisivă, conținutul ulterior și tokenurile întregi inexacte duc la refuz.
- **Identitate** — schema, versiunea regulilor, profilul numeric și politica au câmpuri distincte. Omisiunile acceptate folosesc valori implicite vechi, cu reguli și profil compatibile.
- **Replay** — verifică locul, cartea, payload-ul acțiunii și legalitatea mutării. Marcajele opționale de realizări se validează înainte de returnarea checkpoint-ului.

</details>

Seed-ul folosește întregul domeniu `long`. Fiecare câmp `int` are limitele sale. Cititorul refuză fracții, exponenți și șiruri numerice.

Omiterea câmpului `rules` folosește identitatea de reguli veche acceptată. Replay-ul păstrează premiile profilului de punctaj corespunzător. [Codec-ul sesiunii](src/main/java/ro/rentzlab/app/SessionJson.java) · [Controalele validării](src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · [Dovezile native și de pe host](../../docs/rentz/adapters/ATF_Android.md#observed-android-evidence)

## Verificare

Din rădăcina proiectului, în PowerShell 7, cu JDK 21, Maven, SDK Android și cache-urile Gradle/Maven pregătite:

```powershell
.\scripts\run-rentz-components.ps1 -Collection android-jvm
```

Lansatorul pregătește [workspace-ul înregistrat](../../docs/rentz/delivery/ATF_Infrastructure.md) și descriptorul runtime înaintea testelor JVM. Calificarea completă offline folosește `regression`.

| Arie | Ce califică |
|---|---|
| Componente JVM | Sesiunea, validarea JSON și intercalările modelului de lifecycle; fără APK sau controlul dispozitivului. |
| [Acceptanță Android](../../docs/rentz/adapters/ATF_Android.md) | Instalarea, controalele efective, afișarea și repornirea procesului pe configurația folosită; o mână nu califică o partidă completă. |
| Prezentare extinsă | RO/EN și profilul au componente și sanity focalizat; accesibilitatea completă, matricea afișajului și paritatea cu referința cer probe distincte. |

### Analiză statică Gradle

Rulați dintr-un worktree cu JDK 21, SDK Android și cache-ul Gradle pregătit. Alegeți o cale externă nouă pentru rapoarte.

~~~powershell
$review = Join-Path $env:RENTZ_WORK_ROOT 'android-static-review'
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:rentzAndroidStaticAnalysis "-Prentz.analysisDir=$review"
~~~

PMD citește sursele Java din `src/main` și `src/test`. SpotBugs citește clasele produse de javac pentru varianta debug și testele JVM. [Sarcina Gradle](static-analysis.gradle)

- `input.json` fixează sursele, clasele și regulile PMD. `pmd.xml` și `spotbugs.xml` sunt rapoartele native.
- `result.json` confirmă acoperirea și integritatea intrărilor. Constatările sunt candidate pentru revizia codului.
- Rularea se oprește la clase lipsă, intrări schimbate sau rapoarte incomplete. Calificarea APK-ului folosește propriul [traseu](../../docs/rentz/adapters/ATF_Android.md).

### Acoperire Android JVM cu JaCoCo

Alegeți o cale externă pentru fiecare rulare și folosiți aceleași teste Android JVM pentru cele două revizii comparate. Build-ul instrumentat se scrie într-un director soră extern, cu sufixul `-build`.

~~~powershell
$coverage = Join-Path $env:RENTZ_WORK_ROOT 'android-jvm-coverage'
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:rentzAndroidJvmCoverage "-Prentz.coverageDir=$coverage"
~~~

- JaCoCo citește execuția testelor Gradle și clasele Java compilate pentru aplicația debug. Raportul XML permite compararea liniilor și ramurilor pe clasă, inclusiv după mutarea unui validator.
- Testele JVM verifică decizia pură și mutarea efectivă a stării la schimbarea cadrului. Rularea nativă rămâne rezervată widgeturilor și evenimentelor platformei. [Configurația Gradle](jvm-coverage.gradle)
