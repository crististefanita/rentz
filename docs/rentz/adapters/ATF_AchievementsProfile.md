# Realizări și profil local

## Pe scurt

Profilul local identifică progresul, jurnalul partidei dovedește eligibilitatea, iar fiecare realizare creditează dovezi distincte până la prag. Pe Android, **Realizări** afișează 18 obiective de joc, iar **Antrenament** afișează 800 de obiective. Browserul prezintă catalogul combinat și își salvează progresul în propriul profil local.

## Identitatea profilului

```mermaid
flowchart LR
    accTitle: Deschiderea sau crearea profilului local
    accDescr: Fiecare platformă încarcă UUID-ul local și fusul calendarului. Dacă perechea lipsește, creează una nouă.
    START["Deschide aplicația"] -->|citește identitatea locală| FOUND{"Profil deja salvat?"}
    FOUND -->|da| READ["Încarcă UUID-ul și fusul"]
    FOUND -->|nu| CREATE["Generează UUID-ul și alege fusul"]
    CREATE -->|salvează| READ
    READ -->|atribuie| PROGRESS["Progresul realizărilor"]
```

<details>
<summary><strong>Legendă — Ce câmpuri identifică profilul</strong></summary>

- **Android** — `ProfileSettings` salvează UUID-ul și fusul sistemului de la creare în preferințele `rentz-ui`. Folosește fusul salvat și după schimbarea fusului dispozitivului.
- **Browser** — `RentzBrowserProfile` creează un UUID cu fusul `UTC` și pune perechea în câmpul versionat al progresului. Pages îl păstrează în `localStorage` pentru originea curentă.
- **Afișare** — numele preferat și limba sunt alegeri de prezentare. Realizările aparțin identității profilului, iar locul aparține partidei.

</details>

| Ce păstrează aplicația | Android | Browser |
|---|---|---|
| Numele afișat | Preferința `name`, cu eticheta implicită când este goală | `name`, separat de progres |
| Partidă și progres | `session.json` conține jurnalul și marcajele realizărilor pentru identitatea curentă | Câmpuri distincte `checkpoint` și `progress` în obiectul stocat |
| Rezultate | `rentz-rankings-v1` în preferințele UI | `rankings` în obiectul stocat |

Sincronizarea între dispozitive, comutarea profilului și importul progresului sunt urmărite separat ca lucrări planificate. [Registrul pentru profil](../../feedback/ATF_Rentz_Achievements_ToDo.md#profil-proveniență-și-progres)

[Setările profilului Android](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/ProfileSettings.java) · [Adaptorul profilului WEB](../../../atf-ui-browser/src/main/java/ro/rentzlab/browser/RentzBrowserProfile.java)

<a id="local-name-policy"></a>

## Editarea numelui afișat

```mermaid
flowchart LR
    accTitle: Validarea numelui modificat pe Android
    accDescr: Android validează numele pentru masa curentă înainte de scrierea preferinței. O editare respinsă lasă numele anterior activ.
    EDIT["Editare sau resetare"] -->|normalizează| VALID{"Nume valid și disponibil?"}
    VALID -->|nu| KEEP["Păstrează numele existent"]
    VALID -->|da| SAVE{"Preferința s-a salvat?"}
    SAVE -->|nu| KEEP
    SAVE -->|da| APPLY["Afișează numele nou"]
```

<details>
<summary><strong>Legendă — Ce schimbă editarea numelui</strong></summary>

- **Regula numelui** — taie spațiile marginale, normalizează NFC și acceptă până la zece puncte de cod Unicode din litere, cifre, spații, apostrofuri sau cratime. Resetarea salvează preferința goală și afișează eticheta implicită.
- **Masa activă** — refuză un nume folosit de un adversar. O partidă nouă evită numele uman când atribuie numele adversarilor, iar cea existentă păstrează ordinea consemnată.
- **Dialogul Android** — deschiderea editorului din masă invalidează cadrul afișat și suspendă controller-ul. La închidere se reîncarcă aceeași partidă înainte să continue tura.

</details>

Schimbarea numelui păstrează UUID-ul profilului, calendarul și marcajele deja înregistrate. Depozitul Android raportează proprietarului o scriere sincronă eșuată. În Pages, după o eroare de stocare, valoarea nouă poate rămâne activă doar în memorie. [Testele profilului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/profile/ProfileSettingsTest.java) · [Cazuri de componentă pentru editor](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/profile/RentzNameInputComponentTest.java) · [Ciclul de viață](../game/ATF_Lifecycle.md) · [Persistență WEB](../../../atf-ui-browser/README.md#browser-resumption)

## Eligibilitatea din jocul confirmat

Recorderul observă comenzile acceptate și construiește dovada când motorul punctează mâna. O realizare poate deveni eligibilă cât timp obiectivele anterioare din ordinea recomandată rămân blocate.

```mermaid
flowchart LR
    accTitle: Evaluarea eligibilității unei realizări
    accDescr: Mâna punctată trebuie să îndeplinească cerințele pentru contract, proveniența comenzilor și obiectiv. Refuzul are o explicație specifică.
    HAND["Mână punctată și proveniența comenzilor"] -->|verifică| MODE{"Contract și mod potrivite?"}
    MODE -->|nu| DENY["Explică motivul refuzului"]
    MODE -->|da| GOAL{"Context și obiectiv îndeplinite?"}
    GOAL -->|nu| DENY
    GOAL -->|da| CREDIT["Dovadă eligibilă"]
```

<details>
<summary><strong>Legendă — Ce poate dovedi motorul</strong></summary>

- **Mână manuală** — cere cel puțin o carte jucată manual și nicio alegere sau carte umană delegată ori cu origine necunoscută. Turele adversarilor și pasele obligatorii păstrează validă dovada manuală.
- **Partidă manuală** — cere ultima mână confirmată, decizii umane verificate pe toată durata și cel puțin o carte jucată manual. Egalitățile păstrează același loc, iar criteriul de podium cere și terminarea înaintea ultimului loc.
- **Context și obiectiv** — folosește dimensiunea mesei, dificultatea, contractul, categoriile scorului sau faptele tactice refăcute din mutările acceptate. Detaliul poate explica același refuz ca evaluatorul de eligibilitate.

</details>

| Origine înregistrată | Efect asupra eligibilității locale |
| --- | --- |
| `MANUAL` | O carte jucată de om contribuie la dovada de joc manual. |
| `DELEGATED` | Mâna poate avansa progresul asistat. Alegerea sau cartea delegată exclude dovada manuală pentru acea mână. |
| `AUTOMATIC` | Tura adversarului sau pasul obligatoriu pot coexista cu dovada manuală. Pasul obligatoriu nu acordă credit pentru o carte jucată manual. |
| `UNKNOWN` | Comenzile vechi fără origine se refac cu origine necunoscută. Ele nu dovedesc joc manual. |

[Proba de proveniență și replay](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementPilotTest.java) · [Proba pentru pasul forțat și proveniența partidei](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java)

Cele 18 reguli de joc sunt generate din YAML, câte șase pe nivel. Catalogul leagă ID-urile stabile, modurile, metricile, pragurile și textele localizate, iar build-ul respinge declarațiile invalide. Catalogul de Antrenament păstrează 500 de obiective Ușor, 200 Mediu și 100 Greu. [Regulile executabile](../../../rentz-lab-app/app/src/main/achievement-rules/rentz-gameplay-achievements.yaml) · [Recorderul comenzilor](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/achievements/AchievementHand.java)

## Creditarea dovezilor distincte

```mermaid
flowchart LR
    accTitle: Decizia de a avansa progresul pe baza unei dovezi eligibile
    accDescr: După eligibilitate se verifică pragul și duplicatele. Obiectivele zilnice cer și o zi strict ulterioară în calendarul profilului.
    EVIDENCE["Dovadă eligibilă"] -->|derivează cheia unității| UNIQUE{"Sub prag și cheie nouă?"}
    UNIQUE -->|nu| KEEP["Păstrează progresul"]
    UNIQUE -->|da| DAY{"Ziua blochează obiectivul zilnic?"}
    DAY -->|da| KEEP
    DAY -->|nu| ADD["Adaugă cheia și instantul UTC"]
```

<details>
<summary><strong>Legendă — Cum se refuză creditul repetat</strong></summary>

- **Identitatea partidei** — combină numărul de jucători cu seed-ul efectiv de 48 de biți al generatorului. Seed-urile brute diferite care reproduc același flux de distribuiri au aceeași cheie.
- **Progres** — fiecare realizare are propria listă de marcaje. Rejucarea unei mâini deja creditate sau reîntâlnirea unui prag deja atins păstrează numărătoarea.
- **Calendar** — marcajele zilnice cer o partidă diferită și o dată ulterioară ultimei zile creditate, interpretată în fusul salvat al profilului. Ceasul dispozitivului furnizează instantul.

</details>

| Unitatea dovezii | Partea din cheie |
|---|---|
| `HAND` | Identitatea partidei și numărul mâinii |
| `CONTRACT` | ID-ul contractului |
| `TABLE` | Numărul de jucători |
| `MATCH`, `DAY` | Identitatea partidei |

[Progres și deduplicare](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/achievements/AchievementProgress.java) · [Identitatea efectivă a distribuirii](../game/ATF_Learning.md#identitatea-distribuirii-și-expunerea)

## Persistență și notificări

```mermaid
flowchart LR
    accTitle: Salvarea progresului și decizia de afișare a notificării
    accDescr: Android salvează sesiunea și marcajele într-un fișier. Pages întoarce checkpoint-ul și progresul în câmpuri pentru transportul local.
    UPDATE["Joc confirmat și marcaje actualizate"] -->|alege platforma| PLATFORM{"Android sau browser?"}
    PLATFORM -->|Android| NATIVE["Salvează atomic session.json"]
    PLATFORM -->|browser| WEB["Întoarce checkpoint și progres"]
    NATIVE -->|după salvare| NOTICE{"Au crescut marcajele de joc?"}
    WEB -->|după evaluare| NOTICE
    NOTICE -->|da| SHOW["Oferă o notificare tranzitorie"]
    NOTICE -->|nu| QUIET["Afișează scorul sau masa curentă"]
```

<details>
<summary><strong>Legendă — Ce supraviețuiește redeschiderii</strong></summary>

- **Android** — proprietarul creditează mâinile nou punctate și scrie marcajele împreună cu sesiunea. O scriere eșuată păstrează checkpoint-ul și progresul anterior.
- **Browser** — după o acțiune acceptată, adaptorul revede mâinile punctate disponibile, iar cheile dovezilor previn creditul repetat. Când stocarea este disponibilă, transportul scrie câmpurile întoarse ca un singur obiect local.
- **Notificare** — Android consumă o singură dată notificarea la scorul corespunzător, cu un rezumat al deblocărilor și al progresului parțial. Notificarea browserului este tranzitorie, iar refacerea checkpoint-ului singură nu creditează marcaje sau recreează notificarea.

</details>

<a id="local-progress-admission"></a>

| Reluarea progresului local | Regula de admitere |
| --- | --- |
| Profil | Fiecare adaptor citește formatul existent, UUID-ul și fusul salvat. Android aplică marcajele doar profilului local cu aceeași identitate. |
| Marcaje | Validatorul comun verifică ID-ul realizării, pragul, cheia dovezii și duplicatele. |
| Zile | Marcajele zilnice cer partide diferite și date strict crescătoare în fusul salvat. |
| Refuz | Progresul invalid este refuzat la citire. Citirea păstrează valoarea originală din stocare. |

[Teste pentru checkpoint Android](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · [Teste de reluare Web](../../../atf-ui-browser/tests/ro/rentzlab/browser/RentzBrowserComponentTest.java) · [Admiterea checkpoint-ului](../game/ATF_Lifecycle.md#citirea-checkpoint-ului)

## Explorarea obiectivelor

```mermaid
flowchart LR
    accTitle: De la catalog la vederea filtrată
    accDescr: Interfața Android alege Realizări sau Antrenament și combină filtrele. Alegerea unui rând afișează regula și dovada din ultima mână.
    ROUTE["Realizări sau Antrenament"] -->|alege catalogul| FILTER["Text și filtre"]
    FILTER -->|potrivește în ordinea de învățare| FOUND{"Există obiective potrivite?"}
    FOUND -->|nu| EMPTY["Afișează rezultatul gol"]
    FOUND -->|da| LIST["Proiectează rânduri și stare stabile"]
    LIST -->|deschide obiectivul| DETAIL["Explică regula și ultima mână"]
```

<details>
<summary><strong>Legendă — Ce aparține interfeței</strong></summary>

- **Filtre** — Android combină dificultatea, contractul, starea, modul de joc și căutarea în RO și EN, inclusiv fără diacritice. Recomandarea consultă masa și dificultatea selectate și înainte de prima mână.
- **Detalii** — arată regula, unitatea dovezii, progresul și motivul pentru care ultima mână trece sau e refuzată. O dovadă eligibilă poate fi deja creditată.
- **Cadru** — numai cadrul Android care a deschis dialogul poate aplica ori reseta selecțiile în așteptare. Biblioteca UI comună afișează lista, detaliul și panoul de progres din proiecția Rentz.

</details>

Recomandarea este orientativă. Pages grupează catalogul combinat după etapa de învățare și proiectează textele localizate, pragurile și progresul din aceleași reguli. [Catalogul și filtrele Android](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/screens/AchievementBrowser.java) · [Catalogul din browser](../../../atf-ui-browser/src/main/java/ro/rentzlab/browser/RentzBrowserProfile.java)

## Clasamentul final și rezultatele locale

```mermaid
flowchart LR
    accTitle: Înregistrarea unui rezultat confirmat în clasamentul local
    accDescr: În rezultate intră doar partida încheiată. O cheie existentă păstrează datele anterioare, altfel registrul sortează și limitează rândurile noi.
    TOTAL["Totaluri finale confirmate"] -->|caută cheia partidei| KNOWN{"Partidă deja păstrată?"}
    KNOWN -->|da| HOLD["Păstrează rândurile salvate"]
    KNOWN -->|nu| STORE["Salvează nume și scor pe fiecare loc"]
    STORE -->|sortează și limitează| LIST["Primele 40 de rânduri locale"]
```

<details>
<summary><strong>Legendă — Două vederi ale scorului</strong></summary>

- **Clasament final** — ordonează totalurile confirmate din partida curentă cu locuri de competiție. Totalurile egale împart locul și păstrează ordinea mesei.
- **Rezultate locale** — salvează numele și punctele fiecărui loc, leagă partida de numărul de jucători, dificultate și seed-ul brut și sortează după scor, apoi nume. Deduplicarea caută în rândurile păstrate.
- **Realizări** — obiectivele de partidă folosesc deznodământul confirmat de motor și cheia dovezii de realizare. Lista rezultatelor locale servește la afișarea rezultatelor înregistrate.

</details>

[Registrul rezultatelor locale](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/profile/RentzRankings.java) · [Clasamentul final în UI](ATF_UiIntegration.md#clasamentul-final)

## Calibrare și verificare

```mermaid
flowchart LR
    accTitle: Legătura dintre probele de componentă și oportunitățile de realizare
    accDescr: O recipisă Android JVM trecută admite calibrarea offline. Loturile de calibrare și evaluare rezervată estimează oportunități și păstrează rezultatele originale.
    RECEIPT["Recipisă de componente Android JVM"] -->|confruntă| PASS{"Componentele de joc au trecut?"}
    PASS -->|nu| STOP["Refuză calibrarea"]
    PASS -->|da| SIM["Simulează loturile declarate"]
    SIM -->|înregistrează oportunitățile| EVIDENCE["Păstrează cronologia și rezumatul"]
```

<details>
<summary><strong>Legendă — La ce întrebare răspunde fiecare probă</strong></summary>

- **Componente** — folosesc mâini pozitive și negative pentru a verifica creditul, proveniența manuală, scrierile eșuate, reluarea marcajelor și limitele zilei în fusul salvat.
- **Calibrare** — planul separă calibrarea de lotul rezervat la 3–6 locuri, Normal și Greu, în simulările Product și Mixed. Măsoară oportunitățile sub politica și bugetul declarate.
- **Acceptanță** — confirmă pe dispozitiv cele două rute Android, filtrele, notificarea la scor și repornirea procesului. Pe Web, verifică lista și reluarea partidei în pagina construită.

</details>

| Verificare | Punct de intrare |
|---|---|
| Regulile și dovezile de joc | [GameplayAchievementComponentTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java) |
| Acoperirea Antrenamentului și filtrele | [AchievementFullCatalogComponentTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementFullCatalogComponentTest.java) · [AchievementBrowserComponentTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementBrowserComponentTest.java) |
| Oportunități offline | [Planul calibrării](../../../rentz-lab-app/config/rentz-achievement-calibration.yaml) · [Lansator calificat](../../../scripts/run-achievement-calibration.ps1) |
| Domeniul dispozitivului și browserului | [Sanity Android](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Acceptanța WEB](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) · [Feedback și lucrări planificate](../../feedback/ATF_Rentz_Achievements_ToDo.md) |
