# Adaptorul WEB Rentz

## Pe scurt

GitHub Pages rulează Rentz într-un worker local. Shell-ul comun trimite acțiuni legate de revizie, iar adaptorul întoarce o proiecție publică și o înregistrare locală separată pentru persistență.

[Indexul dovezilor pentru adaptoare](../docs/rentz/adapters/README.md#rag-evidence) · [Rezultatele păstrate pentru Web local și Pages](#observed-web-evidence)

```mermaid
flowchart LR
    accTitle: Procesarea locală a comenzii cu revizie
    accDescr: Shell-ul transmite cererea worker-ului. Sesiunea comună refuză reviziile depășite, iar comenzile admise trec prin motorul Rentz folosit și de Android.
    UI["Acțiune și revizie din shell"] -->|trimite cu ID-ul cererii| WORK["Worker și RentzPage"]
    WORK -->|apelează BrowserSession| CURRENT{"Revizie actuală?"}
    CURRENT -->|nu| STALE["409 și recitirea stării"]
    CURRENT -->|da| ENGINE["GameSession"]
    ENGINE -->|proiectează rezultatul| RESULT["Cadru public și checkpoint local"]
```

<details>
<summary><strong>Legendă — Cine deține comanda</strong></summary>

- **Transport** — `localTransport` asociază răspunsul worker-ului cu ID-ul cererii. Când Web Locks este disponibil, îl folosește pentru cheia profilului local.
- **Comandă** — `BrowserSession` verifică revizia pentru modificări. Shell-ul recitește starea la `409` sau `500` și raportează o intrare invalidă la `400`.
- **Proiecție** — shell-ul primește mâna jucătorului și observațiile publice. Jurnalul privat este un câmp separat al răspunsului worker-ului, folosit pentru persistența locală.

</details>

[Transportul local](pages/web/local-transport.mjs) · [Punctul de intrare TeaVM](pages/src/main/java/ro/cardtable/browser/RentzPage.java)

<a id="browser-resumption"></a>

### Stocarea locală și reluarea

`localStorage` păstrează numele, progresul realizărilor, checkpoint-ul și clasamentele locale sub cheia `rentzlab:pages:profile:v1`. Playback-ul și sosirea sunt tranzitorii, astfel că reluarea unei mâini încheiate folosește direct scorul confirmat.

```mermaid
flowchart LR
    accTitle: Reluarea unei partide salvate în browser
    accDescr: Lipsa checkpoint-ului deschide meniul. Un checkpoint salvat trebuie să permită reluarea legală. Dacă stocarea nu este disponibilă, transportul poate continua cu copia din memorie.
    LOAD["Citește profilul local"] -->|furnizează checkpoint-ul| EXISTS{"Partidă salvată?"}
    EXISTS -->|nu| MENU["Deschide fără partidă"]
    EXISTS -->|da| VALID{"Codec și replay reușite?"}
    VALID -->|nu| ERROR["Afișează eroarea de salvare"]
    VALID -->|da| RESUME["Afișează starea refăcută"]
```

<details>
<summary><strong>Legendă — Ce poate recupera reluarea</strong></summary>

- **Format** — `rentz-browser-v1` păstrează seed-ul, regulile, adversarii și comenzile acceptate, cu o limită de un milion de caractere și 5.000 de comenzi la citire. Android folosește propriul codec JSON.
- **Refuz** — o partidă incompatibilă se elimină din starea worker-ului și este raportată ca `savedGameError`. Un răspuns valid al transportului poate salva checkpoint-ul golit.
- **Stocare** — dacă accesul la stocare eșuează, pagina folosește profilul din memorie și raportează `storageError`. Reluarea după reîncărcare depinde de o scriere reușită în stocarea locală.

</details>

[Codec-ul checkpoint-ului](src/main/java/ro/rentzlab/browser/RentzCheckpoint.java) · [Controalele transportului](pages/verify-rentz-transport.mjs)

### Resursele publicate

Build-ul Pages împachetează motorul compilat, shell-ul comun și adaptoarele locale într-un singur graf de resurse.

```mermaid
flowchart LR
    accTitle: Împachetarea unei ediții WEB coerente
    accDescr: Un graf nou cu toate dependențele primește o singură revizie de conținut. Manifestul leagă resursele rescrise de amprentele octeților.
    INPUT["Fișiere proaspăt compilate"] -->|verifică referințele| GRAPH{"Graf complet și neîmpachetat?"}
    GRAPH -->|nu| STOP["Oprește build-ul"]
    GRAPH -->|da| REV["Atribuie o singură revizie"]
    REV -->|rescrie și calculează hash-uri| OUT["Resurse versionate și manifest"]
    OUT -->|recitește octeții| CHECK["Verifică pachetul"]
```

<details>
<summary><strong>Legendă — De ce un cache populat încarcă o singură ediție</strong></summary>

- **Producător** — recipisele Browser 0.6 curentă și versionată fixează runtime-ul și testele la intrările producătorului. Build-ul refuză dependențele lipsă sau punctele de integrare schimbate.
- **Revizie** — importurile locale, worker-ul, stilurile și fontul primesc același parametru `build`. Revizia se derivează din numele sortate și amprentele lor înaintea rescrierii URL-urilor.
- **Integritate** — `asset-revision.json` consemnează SHA-256 pentru octeții rescriși. Înainte de publicare se verifică toate fișierele, inclusiv fontul comun de culori și licența sa.

</details>

[Recipisa Browser versionată](lib/browser-build-0.6.json) · [Împachetare](pages/package-assets.mjs) · [Controalele pachetului](pages/verify-pages-assets.mjs)

### Reutilizarea prezentării native

`RentzCardSpace.profile` leagă ambele adaptoare de aceleași componente neutre. O modificare de contract nu schimbă forma sau scara cărții depuse.

| Responsabilitate comună | Consum în Rentz | Verificare rapidă |
|---|---|---|
| Locuri și levată | `TableGeometry.BoardSpec`, `TableSizing`, `PlayedCardMetrics`; `boardProfile` transmite explicit sloturile către renderer. | Aceleași dreptunghiuri și sloturi pentru 3–6 locuri, măsurate în AAR și în motorul Web compilat. |
| Fețe și marcaj | `CardFaceMetrics`, `HandLayoutMetrics`, `PlayedCardStyle`, `CardHighlight`. | Fixture-ul tipografic livrat în JAR-ul de teste se confruntă cu AAR-ul; funcția reală `placePlayed` primește DOM mock. |
| Scor și istoric | `RentzScoreContent` proiectează o singură dată valorile confirmate; `RentzScoreLayout` selectează rolurile Jucător/Δ:/Σ: din `ScoreGridStyle`. WEB transmite proiecția direct rendererului comun. | Aceleași rânduri, totaluri, etichete și multiplicatori în ambele adaptoare; reprezentările contradictorii sunt refuzate. |
| Meniu | `RentzGameMenu` specializează `TableMenuContent`; WEB filtrează rutele indisponibile folosind aceeași proiecție. Modulele comune `table-menu` și `profile` păstrează callbacks și închiderea. | Scor indisponibil înainte de confirmarea mâinii; istoric direct, oprire condiționată, păstrarea rutelor WEB de profil și clasamente. |
| Automat | `TurnPacing` furnizează cadența; `auto-game` deține programarea în browser. Controllerul Android păstrează reviziile și lifecycle-ul. | Ceas controlat pentru oprire, pauză, reluare și sosirea la scor; callback-ul nativ întârziat nu modifică alt ecran. |
| Secvența Rentz | Adaptorul cere banda liberă și dezactivează poziționarea unei cărți per loc. Punctele sloturilor goale și rangurile de deschidere ne jucate se centrează în indexul vizibil; rangul și simbolul cărților depuse rămân în colțul indexului, la fel ca în APK. | Ancore comune neschimbate; aceeași regulă de aliniere este verificată în adaptorul Android și DOM/CSS pentru 3–6 locuri. |
| Fereastra Realizări | Corpul listei WEB derulează înăuntrul dialogului când detaliile depășesc înălțimea vizibilă; antetul, paginarea și închiderea rămân în dialog. APK-ul folosește lista și detaliul derulabil din componenta comună. | Contractul CSS și clasele DOM sunt verificate în componente; preview-ul WEB verifică vizual detalii extinse fără decuparea comenzilor. |

Fețele depuse păstrează dimensiunea comună pe toate cele șapte sub-jocuri cu levate, la aceeași fereastră și scară de font. Numărul de locuri schimbă sloturile, nu scara feței; ferestrele foarte scunde păstrează în Android adaptarea explicită la bugetul măsurat. [Integrarea nativă](../docs/rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser)

`RentzText` conține vocabularul portabil al jocului. `RentzUiText` îl adaptează la dialogurile native; browserul compilează modelul portabil fără clase Android. Istoricul păstrează aceeași paletă și același separator, iar măsurătorile simulate verifică ferestre compacte, înalte și font mărit; rasterizarea și gesturile se califică separat pe platformă.

<a id="rentz-playback"></a>

### Secvența vizibilă a unei mâini Rentz

Adaptorul admite întregul lot de playback Rentz înainte de primul cadru. Controlul privește prezentarea după ce motorul a acceptat mutarea și transportul a prelucrat checkpoint-ul.

```mermaid
flowchart LR
    accTitle: Admiterea și redarea cadrelor secvenței Rentz
    accDescr: Verifică fiecare cadru public înainte de randare. Apoi arată o carte confirmată la fiecare pas și păstrează secvența finală înaintea scorului confirmat.
    BATCH["Cadre publice înainte și după"] -->|validează fiecare cadru| CHECK{"Lot valid?"}
    CHECK -->|nu| REJECT["Refuză înainte de redare"]
    CHECK -->|da| DRAW["Afișează câte o carte"]
    DRAW -->|verifică finalul| FINISH{"Există cadru de sosire?"}
    FINISH -->|nu| NEXT["Afișează partida curentă"]
    FINISH -->|da| SCORE["Așteaptă 1,8 s și afișează scorul"]
```

<details>
<summary><strong>Legendă — Ce poate schimba un cadru</strong></summary>

- **Validare** — cere locul activ corect și exact o carte publică nouă. Mutarea umană scoate aceeași carte din mâna vizibilă, mutarea adversă păstrează mâna, iar colecțiile de mâini private sunt refuzate.
- **Redare** — feedback-ul comun ridică întâi cartea aleasă. La ture automate, afișează actorul înainte să aștepți 550 ms și să aplici cadrul următor.
- **Sosire** — păstrează secvența finală și totalurile precedente în timp ce afișezi câștigătorul și numărul cărților neplasate. Marcajul AutoPlay rămâne vizibil și dezactivat până la scor.

</details>

Marcajele cărților legale vin din motor și rămân vizibile în AutoPlay, când atingerea este dezactivată. Secvența ocupă banda liberă dintre ancorele fixe la 3–6 locuri și măsoară `clientWidth/clientHeight` înaintea scalării scenei. [Adaptorul DOM](pages/web/rentz-ui.mjs) · [Controalele redării](pages/verify-rentz-ui.mjs) · [Integrarea nativă](../docs/rentz/adapters/ATF_UiIntegration.md#decontarea-unei-secvențe-rentz)

## Contractul de compatibilitate cu APK-ul

- Adaptorul WEB nu implementează o a doua versiune a jocului.
- Testele compilează aceleași surse `game-core` și `GameSession` pe care le folosește APK-ul, apoi verifică stratul de browser la granița publică.
- Sursa WEB proprie `PlayerNames` există numai în compilarea TeaVM: înlocuiește apelurile Unicode indisponibile în acel runtime, iar testul ei compară rezultatele direct cu biblioteca de nume folosită de APK.
- Codul nativ și APK-ul nu sunt schimbate de această adaptare.

### Scor și clasament comune

```mermaid
flowchart LR
    accTitle: Ce proiecție a scorului ajunge în browser?
    accDescr: Motorul furnizează scorurile confirmate. Rezultatul compact cere concordanța valorilor și etichetelor canonice, iar istoricul păstrează fiecare mână și perechea de valori per loc.
    CONFIRMED["Valori confirmate de motor"] -->|alege| VIEW{"Ce ecran?"}
    VIEW -->|rezultat| MATCH{"Corespund cele trei coloane?"}
    MATCH -->|da| SCORE["Afișează scorul confirmat"]
    MATCH -->|nu| REFUSE["Respinge proiecția"]
    VIEW -->|istoric| GRID["Afișează fiecare mână"]
```

<details>
<summary><strong>Legendă — Ce proiecție a scorului ajunge în browser?</strong></summary>

- **Rezultat.** Pentru 3–6 locuri, cere un singur rând de perechi confirmate și concordanță pentru numele, delta și totalul fiecărui loc. Tabelul compact afișează Jucător, Δ: și Σ: cu text normal și legenda dedesubt. Contribuțiile exacte rămân în detalii.
- **Istoric.** Fiecare mână are o pereche Δ și Σ pentru fiecare loc, fără punctuație în antet. Adaptorul afișează etichetele mâinii și sub-jocului și transmite rendererului comun valorile confirmate.
- **Motor.** `ScoreSettlement` deține ordinea de sosire la Rentz și ordinea locurilor la celelalte contracte. `ScoreStandings` deține departajarea competitivă. Probele adaptoarelor compară valorile motorului la 3–6 locuri și verifică premiul unic de zero în profilul Rentz curent.

</details>

[Adaptorul de scor Web](pages/web/rentz-score.mjs) · [Verificările acțiunilor din scor](pages/verify-score-actions.mjs) · [Contractul istoricului Android](../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md)

### Levatele folosesc animația comună

`RentzTable` proiectează un `PlayStep` pentru fiecare carte acceptată în levată, inclusiv cartea proprie. Toate cele șapte contracte cu levate folosesc același renderer.

```mermaid
flowchart LR
    accTitle: Încheierea levatei înainte de avansarea mesei
    accDescr: Levata completă rămâne vizibilă 1.000 ms și apoi se deplasează în 500 ms la câștigător. Levada următoare sau scorul apar după colectare.
    CARD["Actor și carte acceptată"] -->|depune| TRICK{"Levată completă?"}
    TRICK -->|nu| CARD
    TRICK -->|da| HOLD["Păstrează fețele vizibile 1.000 ms"]
    HOLD -->|colectează în 500 ms| COLLECT["Deplasează spre câștigător"]
    COLLECT -->|încheie| NEXT["Levată nouă sau scor confirmat"]
```

<details>
<summary><strong>Legendă — Ce așteaptă rendererul</strong></summary>

- **Ritm** — o carte jucată manual apare imediat. Turele automatizate folosesc întârzierea `TurnPacing`, iar fereastra de colectare vine din `TrickCollectionMotion`.
- **Colectare** — rendererul comun pornește din dreptunghiul fiecărei cărți și țintește locul câștigătorului. Mișcarea redusă încheie tot etapa de colectare înaintea scorului.
- **Probe** — componentele cu ceas controlat acoperă ordinea, câștigătorul și tranzițiile exacte la 3–6 locuri. Rularea în browser verifică acele cărți și scorul vizibil în pagina construită.

</details>

| Strat | Ce verificăm | Dovezi |
|---|---|---|
| Adaptor JVM | Rulează endpoint-ul Java compilat și sesiunea comună la 3–6 locuri. Verifică revizia, acțiunile legale, realizările și reluarea. | Comparațiile componentelor și contractul comun de viewport. |
| Reper nativ | Compară normalizarea numelor, măsurătorile mesei, mișcarea și tipografia cu artefactele Android fixate. | Paritatea numelor în Java și fixture-urile de geometrie și prezentare extrase din AAR. |
| Pages compilat | Rulează motorul TeaVM generat și rendererul livrat. Verifică marcajele legale, refuzul cadrelor, persistența și împachetarea. | Mock-uri Node pentru DOM și ceas, plus componente Chromium pentru meniu, istoric și acțiunile scorului. |
| Acceptanță WEB | Folosește controalele paginii, încheie ambele tipuri de contract și reîncarcă pagina. | Capturile și checkpoint-urile originale din pagina construită și browserul folosit. |
| Acceptanță Android | Verifică separat instalarea, repornirea, fonturile și marginile native, gesturile și mișcarea pe hardware. | Recipisa dispozitivului pentru APK și configurația observată. |

## Compilare și verificări locale

Necesită PowerShell 7, JDK 21, Maven și Node.js 24. Toate clasele generate, cache-urile și paginile construite se scriu într-un director extern checkout-ului.

```powershell
$env:RENTZ_WORK_ROOT = '<external-rentz-artifacts>'
$components = Join-Path $env:RENTZ_WORK_ROOT 'browser-components'
$pages = Join-Path $env:RENTZ_WORK_ROOT 'browser-pages'
.\atf-ui-browser\Test-RentzBrowserComponents.ps1 -WorkRoot $components
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $pages
```

```mermaid
flowchart LR
    accTitle: Ce verificări admit un pachet Pages?
    accDescr: Verifică adaptorul JVM și intrările fixate, compilează motorul TeaVM și verifică rendererul livrat înainte de versionarea și verificarea grafului de resurse.
    INPUT["Intrări fixate și JVM"] -->|compilează| ENGINE["Motor TeaVM"]
    ENGINE -->|verifică| BEHAVIOR{"Trec probele de livrare?"}
    BEHAVIOR -->|da| PACKAGE["Versionează și verifică pachetul"]
    BEHAVIOR -->|nu| HOLD["Oprește buildul"]
```

<details>
<summary><strong>Legendă — Ce verificări admit un pachet Pages?</strong></summary>

- **Intrări.** Lansatorul componentelor verifică endpointul, sesiunea comună și viewportul cu runtime-ul și testele fixate. Builderul Pages confruntă și numele și prezentarea cu artefactele Android fixate.
- **Comportament.** Node verifică motorul compilat, transportul și rendererul livrat. Chromium verifică meniul, istoricul și acțiunile din scor în pagina construită.
- **Pachet.** Versionează resursele și recitește graful împachetat, verificând resursele meniului și ancorele UI pentru ediția versionată.

</details>

Logul Pages păstrat pentru `3a1202bcc26cd2dbcbc1` consemnează 16 cazuri de redare, 24 de cazuri de colectare măsurată, 56 de mâini complete cu levate și 356 de colectări. Mai consemnează două verificări ale răspunsurilor de transport, 96 de cazuri Chromium pentru meniu și istoric și 19 profiluri pentru acțiunile din scor. Cifrele descriu buildul local. [Builderul Pages](Build-RentzPages.ps1) · [Rezultate păstrate](#observed-web-evidence)

### Acceptanța WEB prin browser MCP

Folosește pagina construită și controalele publice pentru acceptanța completă. Consemnează ediția sau preview-ul care a produs dovezile.

```mermaid
flowchart LR
    accTitle: Calificarea unui traseu WEB cu contracte diferite
    accDescr: Confirmă o mână Rentz și continuă până la confirmarea unui alt contract. Recitește istoricul după reîncărcarea aceleiași origini în browser.
    RENTZ["Încheie Rentz și verifică scorul"] -->|pornește mâna următoare| HAND{"Contract diferit confirmat?"}
    HAND -->|nu| NEXT["Continuă prin controale"]
    NEXT -->|verifică următorul scor| HAND
    HAND -->|da| RESTORE{"Istoric identic după reîncărcare?"}
    RESTORE -->|nu| FAIL["Păstrează dovada eșecului"]
    RESTORE -->|da| PASS["Consemnează domeniul calificat"]
```

<details>
<summary><strong>Legendă — Ce acoperă dovada din browser</strong></summary>

- **Rulare** — folosește patru locuri și dificultatea Greu. AI-ul poate alege din nou Rentz, iar o repetare legală lasă deschisă condiția de contracte diferite.
- **Reluare** — confruntă identitatea mâinii, `Δ:` și `Σ:` din rezultat și toate rândurile confirmate înainte și după reîncărcare. Măsoară cărțile depuse în masa vizibilă, fără DOM-ul pregătit în fundal.
- **Dovezi** — păstrează octeții originali ai checkpoint-urilor și imaginilor și publică verificările evaluate. Rulările locale, publice și mobile au fiecare identitatea lor.

</details>

[Fluxul reutilizabil](tests/rentz-web-flow.mjs) primește TAB-ul MCP și un callback care salvează captura JPEG originală și checkpoint-ul în directorul extern al rulării. Comenzile trec numai prin controalele publice. Scriptul nu injectează distribuiri, scoruri sau rezultate.

| Pas | Verificare |
|---|---|
| `achievements()` înainte de `start()` | Deschide catalogul prin meniul real, extinde criteriile unei realizări, verifică progresul, derularea dialogului și navigarea la pagina următoare; apoi închide dialogul. Fiecare observație este salvată ca punct de control pentru raportul Extent. |
| `start()` | Configurează patru locuri, Greu, dezvăluie cărțile și alege Rentz din dropdown. |
| `waitForScore()` → `score(1)` | Așteaptă sfârșitul real și confruntă premiile 300/200/100/0, perechile Δ:/Σ: și detaliile. Așteptarea este limitată la 40 de secunde pe apel. |
| `next()` → `waitForScore()` → `score(n)` | Termină următorul sub-joc; verifică identitatea și cumulul. Continuă până există și un sub-joc distinct de Rentz. |
| `history()` → `restore()` | Confruntă toate rândurile, numele și legenda înainte și după reîncărcare. |
| `geometry(titlu)` | Măsoară DOM-ul vizibil cu cărți depuse: patru rânduri, patru locuri, checkbox prezent și nicio intersecție cu jucătorii. |

AI-ul poate alege legitim din nou Rentz pentru alt alegător. În acel caz, etapa pentru un sub-joc distinct se continuă prin controalele normale; repetarea legală nu este defect de produs și nu califică singură scenariul mixt.

Verificările numerice extinse, cazurile de refuz și matricea 3–6 locuri rămân în componente. DOM-ul mock folosește chiar rendererul din JAR; motorul compilat joacă două mâini consecutive și verifică istoricul după restaurare. `component-comparisons` păstrează comparațiile evaluate de build pentru raportare, fără reconstruirea verdictului din numărul de linii al logului.

[Publicatorul Extent](tests/atf/rentz/browser/reporting/RentzWebAcceptanceReport.java) consumă comparațiile și checkpoint-urile.

- Folosește biblioteca Reporting declarată de checkout-ul calificat.
- Păstrează originalele JPEG/PNG; pentru contractul PNG al bibliotecii reîncodifică numai pixelii decodați, fără corecție vizuală.
- Distinge candidatul local, pagina publică, browserul mobil offline și calificarea APK.

## Pornire locală

Folosiți lansatorul și un build extern:

```powershell
$env:RENTZ_WORK_ROOT = '<external-rentz-artifacts>'
$local = Join-Path $env:RENTZ_WORK_ROOT 'browser-local'
.\atf-ui-browser\Start-RentzBrowser.ps1 -WorkRoot $local
```

## Publicare

[Workflow-ul Pages](../.github/workflows/rentz-pages.yml) rulează pentru modificările urmărite pe `main`. Califică JVM și pachetul browser compilat înainte să încarce artefactul static și să îl publice.

[README-ul principal](../README.md) trimite la jocul public. Păstrează verificarea anonimă a URL-ului public și dovezile din build-ul local sau preview la edițiile lor.

<a id="observed-web-evidence"></a>

## Rezultate WEB păstrate

Controalele motorului compilat și din Chromium, recipisa resurselor publicate și reluarea publică răspund unor întrebări diferite. Alege dovada potrivită afirmației.

```mermaid
flowchart LR
    accTitle: Alegerea dovezii pentru comportamentul WEB
    accDescr: Componentele acoperă candidatul compilat. Disponibilitatea publică cere dovada publicării, iar reluarea publică cere o interacțiune în browser.
    CLAIM["Ce trebuie confirmat?"] -->|comportament compilat| LOCAL["Citește build-ul local și componentele"]
    CLAIM -->|disponibilitate publică| DEPLOY["Citește revizia publicată"]
    CLAIM -->|reluare publică| RESUME["Confruntă starea înainte și după reload"]
```

<details>
<summary><strong>Legendă — Cum păstrăm rulările comparabile</strong></summary>

- **Local** — păstrează revizia build-ului, numărătorile de componente și profilurile browser executate. Simularea compilată și componentele Chromium descriu fiecare propria populație.
- **Publicare** — leagă manifestul public de commitul publicat și de revizia resurselor. Verificarea livrării folosește HTML-ul și manifestul servite efectiv.
- **Reluare** — confruntă contractul, mâna, cărțile vizibile și totalurile pe aceeași origine după **Continuă partida**. Traseul mixt complet cere ambele contracte încheiate și istoricul confirmat.

</details>

| Dovadă consemnată | Rezultat | Domeniu |
|---|---|---|
| Build local din sursa live, 9 dec. 2026 | Revizia `3a1202bcc26cd2dbcbc1`, 10.173 de comparații JVM, 51 de cazuri de viewport, 875 de comparații ale motorului compilat | Adaptor și pachet compilat, inclusiv 56 de mâini de levate încheiate, 96 de cazuri Chromium pentru meniu și istoric și 19 profile pentru acțiunile de scor. Numărătorile aparțin unor suite distincte. |
| Publicare Pages, 9 dec. 2026 | Revizia `d39c652476e5f0d2e199` cu 25 de intrări în manifest și HTTP 200 | Pachet publicat din commitul `cfa0f1f`. [Workflow GitHub Pages](https://github.com/crististefanita/rentz/actions/runs/48189677266) |
| Reluare publică, 9 dec. 2026 | Mâna 2/32, Levate, aceeași mână proprie, aceleași cărți depuse și totaluri | O partidă existentă la patru locuri, redeschisă prin UI-ul public înainte și după reîncărcare. |

## Surse

- [Regulile și arhitectura motorului Rentz](../rentz-lab-app/game-core/README.md)
- [JAR-ul comun Card Table Browser 0.6](lib/atf-ui-browser-0.6.jar) · [checksum](lib/atf-ui-browser-0.6.jar.sha256)
- [JAR-ul comun de teste de componentă 0.6](lib/atf-ui-browser-0.6-tests.jar) · [checksum](lib/atf-ui-browser-0.6-tests.jar.sha256)
- [Receipt-ul versionat 0.6](lib/browser-build-0.6.json)

### Textul scorului și continuitatea comună

- Textele scorului Web folosesc scara comună 1,5 o singură dată. Rolul dialogului de calcul rămâne explicit în adaptor; regulile și valorile provin din Rentz.
- JAR-ul de teste livrează și `shared-presentation.test.mjs`: constructorul real, ordinea AI/jucător, colectarea și tipografia în Chromium. Probele specifice Rentz păstrează oraclele celor șapte contracte de levate și ale secvenței.
- Build-ul Pages extrage și verifică toate contractele din aceeași listă. Exporturile de playback vin din JAR-ul fixat; lipsa unui fișier oprește calificarea înaintea executării adaptorului.
- Contractele portabile și comparațiile DOM nu înlocuiesc acceptanța pixelilor Android. Artefactul Android nu se schimbă prin actualizarea JAR-ului Web.

## Acțiunile scorului

Acțiunile de rezultat folosesc rolurile comune de 24/21 unități logice, cu 50% peste rolurile de bază 16/14. Adaptorul Android folosește fabrica `ScreenViews.scoreActionButton`; Web folosește aceleași tokenuri exportate din bibliotecă.

- Etichetele lungi se împachetează, iar înălțimea urmează conținutul cu țintă tactilă minimă de 48 de unități. Pagina completă rămâne derulabilă.
- Cifrele tabelului, punctele și dialogurile generice își păstrează rolurile; profilul, regulile și callback-urile rămân ale jocului.
- Testele consumă JAR-ul comun de teste și compară rolurile cu AAR-ul efectiv. Acoperiți RO/EN, ferestre scunde, text mărit și ultima acțiune, fără a echivala componentele cu rasterizarea nativă.

## Meniu și istoric comune

Shell-ul comun deține meniul inițial închis, extinderea lui și grila istoricului. Rentz furnizează intrările localizate, valorile și callback-urile rutelor.

| Ce trebuie să păstreze adaptorul | Dovada de consultat |
|---|---|
| Poziția meniului și acțiunile | Deschide comanda shell-ului și verifică încadrarea, închiderea și un singur callback pentru fiecare rută admisă. [Controale Chromium](pages/verify-menu-history.mjs) |
| Dispunerea istoricului | Păstrează titlul cu text normal și coloanele `Δ` și `Σ` alăturate pentru fiecare jucător. Confruntă separatorul comun și acțiunile scorului cu reperul extras din AAR. |
| Starea rutelor | Istoricul se poate deschide și gol, scorul își folosește proiecția corespunzătoare, iar oprirea AutoPlay depinde de starea activă. [Decizia meniului și limitele native](../docs/rentz/adapters/ATF_UiIntegration.md#meniul-și-aspectul-istoricului) |
