# Inventarul infrastructurii și spațiile de lucru

## Pe scurt

Pornește de la checkout-ul înscris în registru și directorul alocat rulării. Inventarul leagă spațiul de lucru de scopul său și de dovezile produse. Consultă [retenția](ATF_Retention.md) după execuție sau retragere.

## Contract

[Registrul infrastructurii](../../../config/infrastructure-workspaces.json) declară checkout-urile, directoarele sursei, colecțiile externe și tipurile de workspace. Un nume care pare ATF nu este o înregistrare; o zonă de lucru cere identitate, responsabil și scop verificabile.

Lansatoarele și controalele infrastructurii folosesc PowerShell 7.

| Zonă | Rol și limită |
|---|---|
| Grupul checkout-urilor | Numai proiectele ATF declarate în registru; nu primește staging sau rezultate. |
| Sursa Rentz | Modulele, configurația, documentația și scripturile declarate. |
| Depozitul extern | `rentz_back/.imp` lângă grupul checkout-urilor. Git identifică checkout-ul principal, astfel încât toate worktree-urile folosesc aceeași rădăcină permanentă. `RENTZ_DATA_ROOT` poate selecta numai această rădăcină sau un descendent al ei. |
| `distribution` | Artefacte publicate și dovezi de verificare a descărcării; conținutul se păstrează ca livrare externă și nu este workspace de build. |
| `infrastructure/workspaces` | Copii de compilare și fixture-uri cu descriptor `.atf-workspace.json`; identitatea directorului trebuie să coincidă cu descriptorul. |
| `.atf-signing` în checkout-ul principal | Cheia persistentă Rentz și credențiala DPAPI. Directorul are ACL privat, este ignorat de Git și rămâne la locul lui când curățăm datele generate. |
| `infrastructure/cache` | Dependențe reutilizabile; nu este sursă și nu devine rezultat de testare. |
| `infrastructure/governance` | Rezultate imuabile ale guvernanței, inclusiv proba negativă înaintea curățării. |
| `validation` | Probe de preflight, verificări de documentație și fixture-uri de validare păstrate pentru audit; sunt în afara sursei și nu sunt șterse automat. |

## Creare și verificare

Git fixează rădăcina comună înainte de alocare. După validarea căii fizice, tipul destinației stabilește ce registru și ce descriptor se aplică.

```mermaid
flowchart LR
    accTitle: Admiterea destinației pentru un workspace sau un artefact
    accDescr: Checkout-ul principal fixează rădăcina de date. Calea fizică este verificată înainte de alegerea unei categorii de workspace ori de produs.
    GIT["Director Git comun"] -->|fixează| ROOT{"Rădăcină admisă?"}
    ROOT -->|nu| STOP["Refuză destinația"]
    ROOT -->|da| ROLE{"Ce se alocă?"}
    ROLE -->|workspace| WORK["Tip și descriptor"]
    ROLE -->|artefact| ART["Colecție înregistrată"]
```

<details>
<summary><strong>Legendă — Cum se verifică fiecare destinație</strong></summary>

- **Rădăcină** — în checkout-urile Git, `Get-AtfDataRoot` rezolvă `rentz_back/.imp` din checkout-ul principal. `RENTZ_DATA_ROOT` poate indica aceeași rădăcină sau un descendent, în afara sursei și a Windows TEMP.
- **Cale fizică** — allocatorul verifică părinții existenți ai căii și refuză un junction sau alt reparse point. Un nume care pare înregistrat nu justifică traversarea unui link.
- **Workspace** — tipul declarat produce un director `<tip>-<id>` și descriptorul `.atf-workspace.json`. Inventarul confruntă numele, proprietarul, tipul și rădăcina sursei cu descriptorul.
- **Artefact** — `Assert-AtfArtifactPath` cere o colecție declarată sub rădăcina externă. Directorul `infrastructure` are propriul allocator pentru cache, workspace și guvernanță.

</details>

[Allocatorul](../../../scripts/InfrastructureWorkspaces.psm1) · [Inventarul infrastructurii](../../../scripts/test-infrastructure-governance.ps1)

Inventarul live verifică separat familia istorică de compilare interzisă în TEMP. Celelalte directoare ale sistemului au alți responsabili.

| Poartă | Comportament |
|---|---|
| Lucru în curs | Schimbările și verificările se fac într-un worktree dedicat. Checkout-ul `main` primește integrarea după revizuirea rezultatului. |
| Lansatoare active | Componentele, build-ul Android, arena și sanity-ul nativ refuză execuția dacă inventarul are abateri. |
| Destinație de produs | Trebuie să fie într-o colecție declarată din depozitul extern, fără ieșire prin linkuri. |
| Cache de build | Se creează sub `infrastructure/cache`; seeding-ul nu mută și nu rescrie dovezile istorice. |
| JVM de componente | Directorul temporar al procesului este în workspace-ul înregistrat, separat de sursa live. |
| Colecții offline | [Selectorul](../../../scripts/TestCollections.psm1) citește registrul, iar lansatorul confruntă populația executată cu cea selectată; [calificarea](../verification/ATF_Qualification.md) separă Maven, Android JVM și controalele PowerShell. |
| Android JVM | [Lansatorul dedicat](../../../scripts/test-rentz-android-jvm.ps1) copiază sursa calificării în workspace Android; nu produce APK și nu rezervă dispozitiv. |
| Browser | [Compilarea paginii](../../../atf-ui-browser/Build-RentzPages.ps1) și [componentele adaptorului](../../../atf-ui-browser/Test-RentzBrowserComponents.ps1) au intrări explicite în registru. Snapshot-ul componentelor include `atf-ui-browser`, iar toate rădăcinile Java, inclusiv compilatorul TeaVM și probele CLI, rămân în inventarul de surse și sub limita de opt fișiere pe pachet. |
| Calibrarea realizărilor | [Lansatorul offline](../../../scripts/run-achievement-calibration.ps1) folosește catalogul și simulatorul compilate într-o rulare Android JVM admisă. Cronologia și statisticile partidelor se scriu în colecția `learning`. |

<a id="host-evidence-handoff"></a>
## Dovezi din verificarea fără emulator pentru RAG

Pentru revizuire, leagă fiecare rezultat de comanda, selecția și identitatea sursei testate. O reluare adaugă propria observație, cu propriile fișiere originale.

```mermaid
flowchart LR
    accTitle: Admiterea unei dovezi în revizuirea RAG
    accDescr: Revizuirea identifică încercarea și confruntă artefactele originale. O dovadă cu identitate incertă rămâne diagnostic, iar una verificată susține numai afirmația din domeniul ei.
    SOURCE["Commit și arbore"] -->|identifică| ATTEMPT["Încercare și selecție"]
    ATTEMPT -->|trimite la originale| CHECK{"Identitate confirmată?"}
    CHECK -->|nu| HOLD["Păstrează diagnosticul"]
    CHECK -->|da| CLAIM["Susține afirmația verificată"]
```

<details>
<summary><strong>Legendă — Ce poate susține o încercare</strong></summary>

- **Încercare** — păstrează logul, codul procesului, populația și rezultatele, inclusiv eșecurile și întreruperile. Pentru o reluare parțială, corelează cazul cu suita și clasa din XML înainte de a interpreta diferența.
- **Identitate** — rezolvă calea față de dosarul declarat și confruntă dimensiunea și SHA-256. Un fișier absent, schimbat sau legat de altă sursă cere originalul ori o nouă rulare.
- **Afirmație** — verificarea directă pe gazdă susține numai selecția executată. Porțile de release citesc separat recipisele fluxului înregistrat și rapoartele Extent originale.

</details>

[Calificare și recuperarea dovezilor](../verification/ATF_Qualification.md#recovering-qualification) · [Propunerea LangGraph pentru revizuirea dovezilor](../verification/ATF_Qualification.md#langgraph-evidence-review)

**Exemplu arhivat.** Pentru rularea din 8 decembrie 2026 pe commitul `e36f6c3`, pornește de la `validation/rentz-offline-20261208-e36f6c3/rag-intake.json` din depozitul extern de dovezi. Urmărește referințele către rezultatele originale, inclusiv încercările folosite la reluare.

| Întrebarea de verificare | De unde începem | Cu ce confirmăm |
| --- | --- | --- |
| Ce a rulat și pe ce sursă? | `source-identity.json` și `rag-intake.json` | `host-result.json` și logul comenzii pentru acea încercare. |
| Ce cazuri Maven și-au schimbat rezultatul la reluare? | `maven-case-summary.json` | XML-urile Surefire din încercarea inițială și din reluări, corelate după suită, clasă și caz. |
| Ce a observat browserul sau un control? | Încercarea selectată în `rag-intake.json` | JSON-ul de comparație din browser, capturile sau `controls.json` din PowerShell. |
| Ce dovezi pot califica o livrare? | [Ghidul de calificare](../verification/ATF_Qualification.md#recovering-qualification) | Receipt-urile originale din fluxul înregistrat și rapoartele Extent cerute de porțile acestuia. |

Păstrați eșecurile și întreruperile alături de rezultatele trecute ulterior. Verdictul unei reluări acoperă cazurile pe care le-a rulat.

APK-ul publicat, folosit ca fixture, poate confirma identitatea și integritatea catalogului. Comportamentul nativ cere propriul receipt de execuție.

## Inventarul documentației

[Politica documentară](../../../config/documentation-policy.json) declară rădăcinile și indexurile active. [Contractul executabil](../../../atf-tests/src/test/java/atf/rentz/governance/DocumentationContractTest.java) verifică documentele neclasificate, reapariția arhivelor retrase și rutele modulelor către lansatoare și colecții înregistrate.

| Frontieră | Responsabilitate |
|---|---|
| Corpus înghețat | Producătorul componentelor copiază întregul `docs` și README-urile modulelor. |
| Ghid activ | Stil, legături, scheme și afirmații confruntate cu sursa; rezultatele unei rulări rămân externe. |
| Istoric Git | Materialele retrase se consultă la revizia care le conține. Dovezile unei ediții rămân indexate în manifestul ei. |
| Retenție | Dovezile externe nu se mută implicit, iar eliminarea cere revizuire explicită. |

## Rolurile scripturilor și citirea TEMP

Inventarul descoperă recursiv fișierele PowerShell din sursă și confruntă rolul și sintaxa înainte de a analiza accesul la TEMP.

```mermaid
flowchart LR
    accTitle: Admiterea unui script și a unei citiri TEMP
    accDescr: Un script descoperit are nevoie de rol și sintaxă validă. Citirile TEMP recunoscute sunt admise numai pentru funcțiile revizuite explicit.
    SCRIPT["Script descoperit"] -->|verifică| ROLE{"Rol și sintaxă valide?"}
    ROLE -->|nu| STOP["Raportează abaterea"]
    ROLE -->|da| TEMP{"Citește TEMP?"}
    TEMP -->|nu| OK["Trece acest control"]
    TEMP -->|da sau ambiguu| REVIEW{"Funcție revizuită?"}
    REVIEW -->|da| OK
    REVIEW -->|nu| STOP
```

<details>
<summary><strong>Legendă — Ce examinează analiza AST</strong></summary>

- **Rol** — producătorii și cititorii revizuiți au intrări distincte. Un fișier descoperit fără rol, o declarație către un fișier lipsă ori o eroare de sintaxă produce diagnostic.
- **Citire** — analiza identifică `TEMP` și `TMP`, API-urile temporare și numele de mediu dinamice pe care nu le poate stabili. O buclă peste nume constante netemporare este acceptată dacă variabila rămâne nereatribuită.
- **Revizie** — `reviewedTempReaders` fixează calea, rolul, motivul și funcțiile permise. O funcție nouă are nevoie de propria intrare de scop, iar dreptul de citire nu permite alocarea în TEMP.

</details>

Excluderile de descoperire vizează rădăcini generate precise. Un pachet de sursă numit `target` rămâne verificat, iar legăturile întâlnite sunt raportate fără a fi urmate.

[Controalele cu fixture-uri](../../../atf-tests/tools/test-workspace-governance.ps1) confruntă omisiunile inventarului, API-ul de mediu, citirile legitime, funcțiile neaprobate și linkurile imbricate. Lansatorul standard al componentelor le rulează înaintea Maven; eșecul oprește rularea și păstrează diagnosticul extern.

- **Fixture Git.** Worktree-ul imbricat are o rădăcină compactă în spațiul înregistrat. Crearea metadatelor și materializarea commitului sunt separate pentru limita internă `GIT_DIR` din versiunile mai vechi de Git for Windows. [Git for Windows](https://gitforwindows.org/git-cannot-create-a-file-or-directory-with-a-long-path.html)
- **Cale lungă.** Comenzile necesare primesc `core.longpaths=true` local procesului. Proba verifică octeții unui fișier a cărui cale depășește 260 de caractere, rădăcina comună a datelor și locația semnării cu o rădăcină de artefacte configurată.

Controlul AST acoperă formele declarate și recunoscute. Se aplică și verificările de destinație fizică, proprietar și drept de scriere la momentul operației.

## Curățare și probe

Sursa păstrează numai intrările întreținute: cod, configurație, documentație și biblioteci declarate. Datele generate, inclusiv un director istoric `.atf-data`, nu se reintroduc în checkout; allocatorul comun direcționează toate worktree-urile către depozitul extern. [Proba de inventar](../../../atf-tests/tools/test-workspace-governance.ps1) verifică refuzul directorului istoric și revenirea aceluiași inventar după eliminare.

| Intrare de semnare | Contract |
|---|---|
| `rentz-release.p12` | Cheia persistentă din `.atf-signing`; nu se regenerează la curățarea build-urilor. |
| `password.dpapi` | Credențiala necesară folosirii cheii existente. |
| `identity.json` | Alias, locații și amprenta certificatului; build-ul compară semnătura APK-ului cu identitatea declarată. |
| Copie de recuperare | Aceiași octeți esențiali; o identitate istorică se arhivează separat de cheia activă. |
| Export DER și loguri | Ieșiri regenerate în rularea externă, apoi retrase. |

1. Rulați testul pe starea reală și păstrați rezultatul eșuat înaintea ștergerii.
2. Identificați proprietarul, conținutul, referințele active și căile absolute; nu ștergeți prin wildcard sau după nume aproximativ.
3. Eliminați numai țintele autorizate și validate. Un director gol se elimină fără ștergere recursivă; apariția unui fișier nou oprește operația.
4. Rulați aceleași criterii și controalele negative, apoi păstrați rezultatul trecut.

Copiile istorice indicate de receipt-uri nu se rebotează și nu se șterg în masă pentru a obține verde. Datele și procesele altui proprietar se păstrează; restricția unei familii vechi nu este o permisiune de a curăța întregul director temporar.

- Regresia și buildul Android compilează în `infrastructure/workspaces`. Un `target` dintr-un astfel de spațiu poate conține clase pe care se bazează classpath-ul atestat al raportului sau al probei Android. Înainte de retragere, verificați receiptele, runtime-ul, worktree-urile Git și semnarea. [Retenția cache-urilor și a fixture-urilor](#retenția-cache-urilor-și-a-fixture-urilor)

- Lansatorul RAG alocă JVM-ului `java-scratch` în directorul rulării. La ieșire încearcă să elimine acest director și scrie `scratch-cleanup.json`, inclusiv dacă evaluatorul eșuează. Rezultatul curățării are propriul statut. [Lansatorul RAG](../../../scripts/run-release-rag.ps1) · [Controalele runtime](../../../atf-tests/tools/test-qualified-runtime.ps1)

### Verificare după curățare

Reluați RAG din worktree-ul commitului calificat, cu receiptele originale de componente, de build și de acceptanță nativă. Confirmați din nou porțile Extent pentru componente și Android, apoi verificați README-ul remote cu o descărcare autentificată proaspătă. O ediție deja publicată își păstrează manifestul și dovezile inițiale. [Porțile release-ului](ATF_Release.md#ordinea-calificării-android-curente)

### Inventarul țintelor Maven

`Get-RentzBuildRetention` lucrează numai prin citire. `REVIEW` trimite ținta la revizia operatorului în perimetrul scanat.

```mermaid
flowchart LR
    accTitle: Inventarierea unei ținte Maven înainte de revizie
    accDescr: O țintă exactă și rădăcinile dovezilor sunt scanate. Orice ieșire protejată, referință activă sau scanare incompletă păstrează ținta.
    TARGET["Țintă și perimetru"] -->|inventariază| COMPLETE{"Scanare completă?"}
    COMPLETE -->|nu| KEEP["KEEP"]
    COMPLETE -->|da| DEP{"Dependență sau dovadă?"}
    DEP -->|da| KEEP
    DEP -->|nu| REVIEW["REVIEW"]
```

<details>
<summary><strong>Legendă — De ce un director poate rămâne necesar</strong></summary>

- **Intrări** — furnizează calea exactă `target`, rădăcinile dovezilor, comenzile proceselor și worktree-urile Git. `WorkspaceByTarget` identifică workspace-ul superior când ținta se află într-un modul din staging.
- **KEEP** — poate indica XML, Extent, recipise sau binare chiar în țintă, o referință către ea în dovezi, un proces activ ori un worktree. Un fișier relevant necitibil sau legat face recensământul incomplet.
- **REVIEW** — nu s-a găsit o dependență în intrările furnizate. Operatorul recitește căile, procesele și referințele înainte de o decizie separată de curățare.

</details>

[Inventarul read-only](../../../scripts/BuildRetention.psm1) · [Probele cu referințe independente](../../../atf-tests/tools/test-workspace-governance.ps1)

Păstrează inventarul și rezultatul oricărei curățări ulterioare împreună cu dovezile rulării.

### Retenția cache-urilor și a fixture-urilor

Cache-ul folosit de build și cache-ul sintetic al unui fixture au contracte diferite. Alegerea unui cache Maven validează amplasarea, apoi rularea obține acces exclusiv înaintea utilizării.

```mermaid
flowchart LR
    accTitle: Selectarea și rezervarea cache-ului Maven
    accDescr: Un cache explicit este verificat la calea înregistrată. Cache-ul implicit trebuie să aibă marcajul de finalizare sau să fie inițializat, iar rularea refuză un lock deținut deja.
    INPUT{"Cache explicit?"} -->|da| PATH["Validează directorul"]
    INPUT -->|nu| MANAGED["Verifică markerul cache-ului"]
    PATH -->|furnizează calea| READY{"Cache pregătit?"}
    MANAGED -->|verifică starea| READY
    READY -->|nu| STOP["Refuză accesul"]
    READY -->|da| LEASE{"Poate obține lock-ul?"}
    LEASE -->|da| USE["Folosește cache-ul"]
    LEASE -->|nu| STOP
```

<details>
<summary><strong>Legendă — Ce persistă după rulare</strong></summary>

- **Explicit** — `-MavenRepository` cere un director fizic existent sub `infrastructure/cache`. Cache-ul obișnuit păstrează dependențele pentru alte rulări.
- **Implicit** — dacă directorul lipsește, pornește din depozitul Maven al utilizatorului și scrie markerul de inițializare după copiere. Un director existent fără marker este oprit pentru inspecție.
- **Rezervare** — Fișierul de rezervare persistă după rulare, iar închiderea lui permite următoarea rezervare. Cache-urile sintetice eligibile urmează planul de retenție separat.

</details>

[Gestionarea cache-ului](../../../scripts/AtfMavenCache.psm1) · [Planul pentru fixture și cache](ATF_Retention.md#planul-pentru-grupul-runtime)

## Dosarul selectat al livrării

Directorul `release` păstrează catalogul, documentele ediției active și manifestele cu digesturi. APK-ul și checksum-ul verificat se descarcă în `distribution/incoming/<versiune>`. Rapoartele, XML-urile, capturile și intrările atestate rămân în locațiile externe ale rulării. [Procesul APK](ATF_Release.md)

## Bootstrap și calificare executabilă

| Mecanism | Contract |
|---|---|
| Parser de sursă | Modulul de testare compilează parserul separat în workspace de guvernanță, cu JDK 21 și proces finit. Sursele aplicației sunt doar analizate, fără procesare de adnotări sau execuție; temporarele compilatorului aparțin aceluiași workspace. |
| [Planul colecției](../../../scripts/TestCollections.psm1) | Se derivă din snapshot-ul copiat. Sursele și octeții compilați identifică bootstrap-ul; o schimbare a cache-ului este refuzată, fără recapturarea așteptării. |
| [Calificarea runtime-ului](../verification/ATF_Qualification.md#identitatea-runtime-ului-calificat) | Fixează separat inventarul binarelor și resurselor de pe classpath. Controalele folosesc fixture-uri proprii și nu rezervă dispozitive sau date de antrenare. |
