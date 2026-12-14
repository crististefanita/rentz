# Calificarea consumatorului și colecțiile offline

## Pe scurt

O rulare de calificare leagă commitul și cazurile selectate de rezultatele originale. Folosește procedura de reluare când rularea se oprește sau când rezultatul nu poate fi urmărit până la sursă.

## Contract

O bibliotecă publicată, un proces încheiat și un HTML prezent au identități distincte de acceptanța produsului. Calificarea leagă intrările înghețate, populația selectată și rezultatele observate; un rezultat al altui consumator nu este acceptanță locală.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Ce identifică o rulare offline calificată
    accDescr: Sursa, bibliotecile și colecția identifică rularea. Rezultatele originale permit verificarea cazurilor selectate și a verdictelor înregistrate.
    SOURCE["Manifestul sursei"]
    LIB["Perechi JAR și POM aprobate"]
    SELECTION["Colecția selectată"]
    RUN["Execuție offline"]
    ORIGINAL["Rezultate originale și recipisă"]
    RECONCILE["Controlul cazurilor și verdictelor"]
    SOURCE -->|fixează revizia| RUN
    LIB -->|fixează binarele| RUN
    SELECTION -->|definește cazurile| RUN
    RUN -->|păstrează| ORIGINAL
    ORIGINAL -->|fundamentează| RECONCILE
    SELECTION -->|stabilește cazurile| RECONCILE
```

<details>
<summary><strong>Legendă — Identitate și comportament</strong></summary>

- Hash-ul identifică octeții declarați, nu demonstrează singur corectitudinea sau autenticitatea producătorului.
- Probele de comportament rulează clasele din JAR-ul efectiv, iar documentele și rezultatele istorice rămân legate de execuția lor originală.

- Leagă perechile JAR și POM aprobate de sursa înghețată și de colecția selectată. Rulează testele offline și reconciliază recipisa și raportul cu rularea respectivă.

</details>

## Poarta bibliotecilor

| Control | Sursă și limită |
|---|---|
| Suprafață declarată | [Politica adopției](../../../config/library-adoption.json) cere cele șase biblioteci și ghidurile admise; [proveniența](../../../config/library-provenance.json) deține identitățile și originea. |
| Pereche fizică | Versiunea din POM-ul rădăcină, coordonata publicată, hash-urile JAR/POM și POM-ul încorporat trebuie să corespundă. |
| Coeziune binară | O versiune per bibliotecă, fără repository imbricat, implementări sursă paralele, surse Java în JAR sau clase străine bibliotecii. |
| Originea clasei | `CodeSource` trebuie să fie un JAR ale cărui octeți corespund perechii declarate; prezența numelui clasei nu este suficientă. |
| Contract consumat | [Componentele binare](../../../atf-tests/src/test/java/atf/rentz/libraries/) verifică JSON și URL, politica Console, catalogul Mock și refuzurile de integritate. |
| Reporting | Adaptorul de test și inspectorul public confruntă Extent și fallback cu o populație declarată, verdicturi și comparații independente. |
| Responsabilitate | Test Kit este consumat prin JAR/POM; codul, nativele și guvernanța implementării rămân la owner; [rutarea feedback-ului](../../feedback/README.md#biblioteci-comune) separă defectele comune de intrările consumatorului. |

Livrarea se compară cu perechea publicată și dovada producătorului, apoi primește acceptanță locală. Perechea înlocuită și proveniența ei se arhivează extern înaintea promovării; nu se reconstruiește biblioteca vecină pentru a satisface testele consumatorului.

## Colecții și populații

[Registrul colecțiilor](../../../config/test-collections.json) este interpretat de [selectorul PowerShell](../../../scripts/TestCollections.psm1). Intrarea standard este `regression`; o opțiune necunoscută, un selector fără țintă sau o populație XML diferită opresc calificarea.

| Colecție | Scop și etape |
| --- | --- |
| `quick` | Reguli, frontiere și integrare rapidă. <br> Selecția Maven declarată, inclusiv adopția binară, paritatea surselor UI comune Android–WEB și guvernanța sursei; controale de infrastructură și runtime. |
| `regression` | Calificarea offline standard. <br> Toate clasele Maven de test, componente Android JVM, infrastructură și runtime. |
| `learning` | Regresii ale politicilor și mecanismului de evaluare. <br> Selecție Maven pentru AI și arenă; nu antrenează și nu admite automat date noi. |
| `infrastructure` | Adopție, surse, documentație și adaptorul de publicare. <br> Selecția Maven a porților și controalele PowerShell. |
| `android-jvm` | Coordonare, codec și persistență fără dispozitiv. <br> Bootstrap binar și teste Gradle ale aplicației; fără asamblare APK. |

<details>
<summary><strong>Rulează colecția de regresie</strong></summary>

```powershell
.\scripts\run-rentz-components.ps1 -Collection regression
```

</details>

Comanda pornește din rădăcina proiectului în PowerShell 7, cu JDK 21, Maven, SDK Android și cache-urile pregătite. [Infrastructura](../delivery/ATF_Infrastructure.md) alocă staging-ul și ieșirile externe; [lansatorul Android JVM](../../../scripts/test-rentz-android-jvm.ps1) primește sursa înghețată, nu o altă versiune live.

- Un [inventar executabil comun](../../../atf-tests/src/main/java/atf/rentz/discovery/TestSourceInventory.java) alimentează clasificarea și selecția. Formele Jupiter declarate, inclusiv compoziția, sunt analizate înaintea convenției de nume; o sursă executabilă neconformă este refuzată explicit.
- Când controlul verifică toate colecțiile simultan, selectorul construiește planurile în ordinea cerută din același inventar Java. Fiecare plan validează selecția și apartenența la module.
- Clasele executate trebuie să coincidă cu selecția derivată din sursă; dublurile, suitele goale, eșecurile și skip-urile refuză calificarea.
- Android JVM păstrează propria populație XML și receipt; nu este raportat drept test Maven sau execuție Android nativă.
- Asamblarea APK cere calificarea `regression`, inclusiv Android JVM; o colecție focalizată nu devine acceptanță integrală prin redenumirea rezultatului.
- Arena și adaptorul nativ cer descriptorul clasei compilate și componenta lor calificată; nu depind de existența unui scenariu narativ fără legătură.

<a id="quick-jvm-impact"></a>
### Impactul Quick JVM și dovezile

[Quick CI](../../../.github/workflows/rentz-jvm-qualification.yml) fixează același commit pentru ambele joburi. Maven rulează selecția declarată `quick`, iar Gradle folosește [selectorul de impact](../../../scripts/RentzAndroidQuickPlan.psm1) pentru a alege suita care trebuie rulată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Traseele Quick CI și dovezile lor
    accDescr: Rularea pornește de la un commit fixat. Maven execută Quick, iar Gradle alege motorul, aplicația, ambele suite sau doar recipisa. Fiecare job publică propria arhivă de dovezi.
    SHA["Commit SHA"]
    MAVEN["Maven · quick"]
    IMPACT{"Impact Gradle"}
    CORE["Motor JVM"]
    APP["Aplicație JVM + JaCoCo"]
    BOTH["Motor + aplicație"]
    SKIP["SKIPPED"]
    MZIP["ZIP Maven"]
    GZIP["ZIP Gradle"]
    SHA -->|fixează| MAVEN
    SHA -->|identifică| IMPACT
    MAVEN -->|publică| MZIP
    IMPACT -->|alege testele| CORE
    IMPACT -->|cere aplicația| APP
    IMPACT -->|rulează ambele| BOTH
    IMPACT -->|omite rularea| SKIP
    CORE -->|păstrează XML| GZIP
    APP -->|păstrează JaCoCo| GZIP
    BOTH -->|arhivează| GZIP
    SKIP -->|notează decizia| GZIP
```

<details>
<summary><strong>Legendă — Traseele Gradle și fișierele originale</strong></summary>

- La redenumire, fiecare cale este verificată după setul ei de surse.
- JaCoCo din arhiva Gradle măsoară clasele aplicației. Fișierele motorului conțin rezultatele originale JVM.

| Schimbare | Sarcină Gradle | Originale alături de `result.json` |
| --- | --- | --- |
| Doar teste ale motorului sau fixture-urile lor | `:game-core:test` | `engine-junit/` și `gradle.log` |
| Aplicație, motor de producție, intrări de build sau bază Git neverificabilă | `:app:rentzAndroidJvmCoverage` | `junit/`, `gradle.log` și `coverage/` |
| Teste ale motorului și intrări ale aplicației | Ambele sarcini în aceeași invocare | Ambele dosare XML, un log și acoperirea aplicației |
| Nicio cale afectată, cu bază Git verificată | `SKIPPED` | Recipisa consemnează decizia și zero teste |

</details>

**Citirea recipiselor**

1. **Deschide rezumatele joburilor.** În **Android and engine impact**, vezi de ce Quick a selectat sau a omis Gradle. **Original receipt and evidence** deschide arhiva jobului.
2. **Confruntă revizia și selecția.** Compară `sourceCommit` și `sourceTree`. Citește `baseCommit`, `affectedPaths`, `gradleTasks` și `testCounts` din recipisa Gradle.
3. **Verifică rularea.** Confruntă numărul de cazuri din XML și verdictul din log cu recipisele. Compară fiecare fișier din `files` cu SHA-256 din inventar.

Calificarea APK folosește [lansatorul Android JVM](../../../scripts/test-rentz-android-jvm.ps1). [Pilotul LangGraph](#langgraph-evidence-review) citește dovezile semnate după trecerea porții RAG `release-build`.

### Citirea revizuirii Quick

Jobul consultativ descarcă ambele artefacte Quick originale și recalculează impactul Android din comparația Git cerută. Verifică sursa și arborele, digesturile recipiselor, populațiile XML și verdictele din loguri.

| Starea recipisei | Semnificație |
| --- | --- |
| `RECEIPTS_MATCHED` | Ambele artefacte originale indică aceeași sursă. Decizia Gradle și populațiile XML native corespund taskurilor selectate. |
| `NEEDS_REVIEW` | Diagnosticul indică sursa, recipisa, logul ori XML-ul lipsă sau diferit. |

Workflow-ul EN/RO păstrează `verdict.json`, `diagnostics.txt` și `exit-code.txt` în același artefact de verificare a edițiilor. Verdictul conține SHA-urile edițiilor verificate.


<a id="quick-engine-rag-review"></a>

### Folosește dovezile Quick în RAG pentru un test de motor

Folosește artefactele Maven și Gradle originale din [aceeași rulare Quick](#quick-jvm-impact). Pilotul admite un singur test Java adăugat, modificat sau mutat în motor, cu o bază Git verificată și un plan Gradle limitat la motor.

```mermaid
flowchart LR
    accTitle: Revizia RAG consultativă a unei schimbări în testele motorului
    accDescr: Perechea de revizii identifică testul schimbat. Pilotul confruntă ambele artefacte Quick, apoi păstrează originalele și recipisa consultativă.
    DIFF["Bază + SHA testat"] -->|selectează| SCOPE{"O singură suită de motor?"}
    QUICK["Maven + Gradle originale"] -->|furnizează XML și loguri| CHECK["Confruntă recipisele"]
    SCOPE -->|admite| CHECK
    SCOPE -->|respinge| HOLD["Necesită revizuire"]
    CHECK -->|coincid| BUNDLE["Dosar consultativ"]
    CHECK -->|diferă| HOLD
```

<details>
<summary><strong>Legendă — Arie, verdict și originale</strong></summary>

- **Arie.** Baza trebuie să fie strămoș Git. Revizia confruntă politica de impact și lista de selectori Maven cu arborele Git testat.
- **Dovadă.** Fiecare runner trebuie să conțină XML-ul original al suitei schimbate. Planul Gradle selectează `:game-core:test` și consemnează zero cazuri ale aplicației.
- **Rezultat.** `report/quick-engine-review.json` leagă perechea de revizii, selecția, aria și amprentele recipiselor originale. `report/originals/` păstrează XML-urile, logurile și recipisele.
- **Autoritate.** Revizia citește rezultatele existente și întoarce `RECEIPTS_MATCHED` sau `NEEDS_REVIEW`. Calificarea APK trece prin regresia completă și porțile de livrare.

</details>

<details>
<summary><strong>Confruntă o rulare Quick din rădăcina de date înregistrată</strong></summary>

Folosește SHA-ul testat și baza din recipisa Gradle. Setează `$maven` și `$gradle` la artefactele originale extrase, iar `$reviewRun` la un director nou din rădăcina de date înregistrată.

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'gate:quick-engine-review' -SourceCommit $sha -BaseCommit $base -QuickMavenEvidence $maven -QuickAndroidEvidence $gradle -RunRoot $reviewRun
```

</details>

[Lansatorul RAG](../../../release-tools/scripts/run-release-rag.ps1) · [Confruntarea dovezilor](../../../scripts/review-rentz-quick-evidence.ps1)

## Reproducerea sursei atestate

[Atributele Git](../../../.gitattributes) dezactivează conversia text pentru intrările din repository. Același tag livrează aceiași octeți indiferent de `core.autocrlf`. Manifestul `source-identity.json` și porțile RAG confruntă fișierele efective prin SHA-256. [Proba cu două worktree-uri](../../../atf-tests/src/test/java/atf/rentz/governance/release/ReleaseGitPolicyTest.java)

Pentru un tag anterior acestei politici, porniți de la manifestul original și confirmați SHA-256 din receipt. Creați două worktree-uri izolate ale tagului.

<details>
<summary><strong>Compară setările de checkout pe tagul ediției</strong></summary>

```powershell
git -c core.autocrlf=false worktree add --detach $rawWorktree $tag
git -c core.autocrlf=true worktree add --detach $convertedWorktree $tag
```

</details>

- Folosiți pentru fiecare cale copia al cărei hash coincide cu manifestul. Reconfruntați inventarul complet în worktree-ul de recitire.
- Dacă o cale rămâne fără o copie exactă, folosiți snapshotul original sau păstrați calificarea blocată. Tagul și dovezile originale rămân sursele de adevăr.

## Reconcilierea unei revizii editoriale

Păstrați checkout-ul curat și rularea `regression` care au produs dovada originală. Dintr-un al doilea worktree înregistrat, pe commitul editorial, rulați colecția `infrastructure`. Compositorul cere controalele de documentație și verifică fiecare receipt împotriva sursei sale.

<details>
<summary><strong>Verifică reconcilierea editorială</strong></summary>

```powershell
.\scripts\run-rentz-components.ps1 -Collection infrastructure -SourceRoot $candidate -RunRoot $documentationRun
.\release-tools\scripts\run-release-rag.ps1 -Question "editorial reconciliation" -ComponentRun $originalRegression -DocumentationRun $documentationRun -RunRoot $reviewRun
```

</details>

Apelați a doua comandă din worktree-ul editorial. Folosiți același depozit de artefacte și directoare de rulare distincte.

| Verificare | Ce apare în dovadă |
|---|---|
| Commituri curate din același repository | Commitul testat trebuie să fie strămoșul reviziei editoriale. |
| Flux nativ | Colecția `infrastructure` include [testul fluxului nativ](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) cu rezultat PASS. Proba verifică trei mâini complete, cu Rentz prima. Dacă lipsește sau eșuează, reconcilierea este blocată. |
| Diferența Git | Căile modificate, adăugate sau eliminate sunt fișiere Markdown obișnuite din `docs/rentz`, `docs/feedback`, `docs/README.md` sau `README.md`. |
| Intrări înghețate | Setul căilor diferite din cele două manifeste coincide cu diferența Git. SHA-256 agregat identifică toate intrările comune, în ordinea căilor. |
| Dovezi păstrate | Compoziția înregistrează căile și hash-urile receipt-urilor, inclusiv ale execuției pe suite, ale manifestelor și ale rapoartelor Extent originale. Documentele diferite au hash înainte și după. |

- Rezultatele sunt `documentation-reconciliation.json` și `documentation-reconciliation.html`.
- Un rezultat original eșuat sau o diferență executabilă blochează compoziția. Arhivele dinaintea receipt-ului pe suite rămân dovezi istorice. Pentru o calificare nouă, rulează colecția pe sursa fixată.
- Această dovadă acoperă echivalența intrărilor offline și guvernanța documentelor. Pentru APK, Android nativ și promovare rămân aplicabile porțile pe commit exact. [Procesul de release](../delivery/ATF_Release.md)

<a id="engine-editorial-reuse"></a>

### Reutilizarea colecției JVM a motorului după un diff editorial

[Lansatorul motorului](../../../scripts/run-rentz-engine-evidence.ps1) rulează `:game-core:test` din revizia Git fixată. Pentru reutilizare după o revizie de documentație, transmite recipisa originală și SHA-256-ul ei.

| Poartă | Decizie |
| --- | --- |
| Sursă | Sursa anterioară este strămoș, diff-ul schimbă exclusiv Markdown sub `docs/`, iar arborele proiectului Android coincide. |
| Dovezi | Rularea anterioară a executat taskul. Recipisa, sigiliul Gradle, decizia, logul și XML-urile corespund digesturilor. |
| Gradle | Gradle compară intrările efective, inclusiv clasele, resursele, dependențele și toolchain-ul. Intrările identice păstrează XML-ul original. O diferență pornește taskul. |

<details>
<summary><strong>Verifică reutilizarea dovezilor JVM originale ale motorului</strong></summary>

~~~powershell
./scripts/run-rentz-engine-evidence.ps1 -SourceCommit $base -RunRoot $original -Offline
$receipt = Join-Path $original 'engine-qualification.json'
$digest = (Get-FileHash -LiteralPath $receipt).Hash.ToLowerInvariant()
./scripts/run-rentz-engine-evidence.ps1 -SourceCommit $head -RunRoot $review `
  -PreviousRun $original -PreviousReceiptSha256 $digest -Offline
~~~

</details>

- **Stocare.** Păstrează ambele directoare sub rădăcina de date înregistrată.
- **Recipisă.** Verifică cele două commituri, căile schimbate, decizia și timpii de pregătire, admitere, Gradle și sigilare.
- **Originale.** Logul curent arată verdictul taskului. La reutilizare, `previous/` păstrează logul, recipisa și XML-urile originale verificate.

Recipisa califică populația JVM a motorului. Promovarea APK-ului cere în continuare [regresia completă și porțile native](../delivery/ATF_Release.md).


## Legăturile manifestelor către teste

[Catalogul regulilor](../../../atf-tests/src/main/java/atf/rentz/RuleCatalog.java) leagă fiecare regulă de implementare și de o declarație de test eligibilă. Referința metodei are forma clasei și a numelui ei; metoda trebuie să fie declarată direct, fără supraîncărcare ambiguă, în clasa și pachetul așteptate.

[Verificatorul sintactic](../../../atf-tests/src/main/java/atf/rentz/bindings/TestVerification.java) deleagă analiza Java către `JavaSourceParser` din biblioteca J0.

- **Prelucrarea sursei** citește fiecare fișier o singură dată în lot, închide managerul de fișiere la eroare și recitește fișierul la apelul următor. Analiza nu generează clase, nu procesează adnotări și nu execută teste.
- **Politica Rentz** verifică cele două motoare JUnit și identifică regula, fișierul și metoda în diagnostic. O eroare de sintaxă indică și linia sursă.

| Frontieră | Contract |
|---|---|
| Proprietar | Clasă concretă și metodă directă unică, de instanță, cu rezultat void și corp. |
| Marker | Jupiter Test sau ParameterizedTest, calificat ori rezolvat neambiguu prin importuri; numele străine sau mascate sunt refuzate. |
| Text și sintaxă | Comentariile, literalii și blocurile de text nu declară metode; sintaxa invalidă este refuzată cu identitatea regulii, fișierului și metodei. |
| Domeniu | Catalogul nu deduce moștenirea, adnotările compuse sau alte forme Jupiter; acestea cer o extindere explicită, nu acceptare după nume. |

Un import explicit are prioritate față de importurile cu wildcard. Dacă markerul simplu rămâne ambiguu între pachete necunoscute, declarați importul explicit sau numele calificat; existența unui marker în altă clasă nu autorizează metoda legată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: De la regula declarată la cazul executat
    accDescr: Legarea în sursă verifică declarația și o poate respinge. JUnit descoperă și execută selecția, apoi consemnează cazurile și rezultatele.
    DECL["Manifestul regulii"]
    BIND{"Legătură validă în sursă?"}
    PLAN["Planul JUnit selectat"]
    FINDING["Diagnostic pe regulă, fișier și metodă"]
    RUN["Execuția cazurilor descoperite"]
    RESULT["Cazuri și rezultate originale"]
    DECL -->|numește metoda| BIND
    BIND -->|admite declarația| PLAN
    BIND -->|raportează refuzul| FINDING
    PLAN -->|descoperă cazuri| RUN
    RUN -->|consemnează rezultate| RESULT
```

<details>
<summary><strong>Legendă — Declarație și execuție</strong></summary>

- Catalogul verifică prima relație.
- JUnit descoperă testele, iar lansatorul verifică populația și rezultatele selecției. O declarație necesită în continuare dovezi despre execuție, rezolvarea parametrilor și fidelitatea față de produsul original.

</details>

[Regresiile legăturilor](../../../atf-tests/src/test/java/atf/rentz/governance/RuleBindingGovernanceTest.java) aparțin colecției de infrastructură și validează și manifestele curente de reguli și politici. JDK 21 este precondiție a verificatorului; motorul Android nu primește această dependență.

## Proces și captură proaspătă

| Frontieră | Invariantă |
|---|---|
| Înaintea comenzii | Verifică proprietarul și refuză numele de dovezi deja existente. |
| Proces deținut | UTF‑8 explicit, timeout de execuție și așteptări finite pentru terminare și drenarea stream-urilor; nu oprește alte procese. |
| După comandă | Verifică din nou proprietarul; un rezultat întors după revocare nu este acceptat. |
| Rezultat semantic | Exit zero nu confirmă singur dump-ul; mesajul de eroare, fișierul lipsă sau XML-ul invalid refuză observația. |
| Captură | XML nou, nume remote unic și semnătură PNG; octeții nativi sunt păstrați. Aceste verificări nu înlocuiesc acceptanța vizuală. |
| Eroare secundară | Închiderea nu înlocuiește cauza principală; diagnosticul de cleanup se păstrează separat. |

[Controalele runtime](../../../atf-tests/tools/test-runtime-controls.ps1) injectează procesul și fișierele rezervării. Porturile de test nu trimit comenzi ADB; [protocolul nativ](../adapters/ATF_Android.md) păstrează calificarea pe dispozitiv separat.

## Publicare și interpretare

O rulare de regresie produce trei verdicte distincte. Un raport Extent valid poate documenta o execuție eșuată, iar un rezultat Maven favorabil poate exista înaintea producerii recipisei pentru Android JVM.

```mermaid
flowchart LR
    accTitle: Identitatea sursei și cele trei verdicte offline
    accDescr: O identitate invalidă blochează toate cele trei porți. Pentru o dovadă admisă, RAG citește separat raportul, verdictul Maven și recipisa Android JVM.
    RUN["Dovezi originale"] -->|verifică sursa și raportul| ID{"Dosar admis?"}
    ID -->|dosar invalid| BLOCK["Trei porți blocate"]
    ID -->|admite HTML și XML| REPORT["Dovadă Extent"]
    ID -->|evaluează cazurile originale| MAVEN["Verdict Maven"]
    ID -->|verifică recipisa taskului| GRADLE["Verdict Android JVM"]
```

<details>
<summary><strong>Legendă — Cum se citește fiecare verdict</strong></summary>

- **Identitate** — `ReleaseQualification` verifică `result.json`, colecția, commitul și manifestul sursei, apoi recitește inputul suitei, XML-urile originale și raportul `component-suite-extent.html`. Un pachet invalid poate bloca toate cele trei porți.
- **Maven** — codul de ieșire nenul, un skip ori o suită fără teste înseamnă `FAIL`. `PASS` cere o populație prezentă, fără abateri de runtime sau selecție și cu zero eșecuri, erori și skipuri.
- **Maven fără populație completă** — rezultatul poate fi `NOT_RUN` dacă nicio eroare nu explică absența ei.
- **Android JVM.** Lipsa recipisei etapei dă `NOT_RUN`. O recipisă admisă susține `PASS` sau `FAIL` în funcție de execuție, iar o recipisă inconsistentă sau legată de altă sursă dă `BLOCKED`.
- **Extent.** Raportul confirmă că populația și rezultatele corespund originalelor. Dacă Maven și Android JVM trec, dar verdictul declarat de producător le contrazice, poarta Extent rămâne blocată.

</details>

[Evaluatorul de calificare](../../../atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java) · [Testele de calificare](../../../atf-tests/src/test/java/atf/rentz/distribution/qualification/ReleaseQualificationTest.java)

[Adaptorul Reporting](../../../atf-tests/src/test/java/atf/rentz/RentzRulePublication.java) transmite comparațiile deja evaluate și verdictul Kitului. Faza păstrează diagnosticul și durata execuției; rendererul măsoară publicarea separat.

| Probă | Ce trebuie păstrat |
|---|---|
| Pregătire, corp și închidere | Faza reală a erorii și verdictul JUnit; o pregătire eșuată nu produce o invocare verde. |
| Erori combinate | Cauza principală, erorile de teardown, publicare și close, fără înlocuire sau succes inventat. |
| Întrerupere controlată | Statut de skip, distinct de PASS; skip-ul refuză calificarea colecției standard. |
| Artefact fizic | Populația, expected/actual, verdicturile și resursele confruntate prin inspectorul public; un mutant cu resursă externă trebuie refuzat. |

XML-urile și receipt-urile descriu toate probele executate. HTML-ul narativ rămâne o selecție explicită de contracte auditate, fără a pretinde că publică fiecare probă de infrastructură sau fiecare distribuire virtuală.

[Componente](ATF_Components.md) · [Lifecycle aplicație](../game/ATF_Lifecycle.md) · [Învățare](../game/ATF_Learning.md)

<a id="recovering-qualification"></a>

### Reluarea după o întrerupere

Pentru o calificare APK oprită înaintea operațiilor pe dispozitiv, urmați [reluarea acceptanței native](../delivery/ATF_Release.md#resume-native-acceptance).

Pornește de la `result.json` în directorul rulării de componente. [Lansatorul RAG](../../../release-tools/scripts/run-release-rag.ps1) evaluează recipisele de regresie încheiate. La o execuție parțială, păstrează originalele înainte de reluare.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Recuperarea dovezilor după o întrerupere
    accDescr: Fără recipisa finală se reia colecția într-un director nou. Cu recipisă finală, deciziile se bazează pe originalele confruntate de RAG.
    RECEIPT{"result.json?"}
    NEW["Rulare nouă"]
    VERIFY{"RAG admite?"}
    ORIGINAL["Caută originalele"]
    RAG["Verdicte"]
    RECEIPT -->|lipsește| NEW
    RECEIPT -->|există| VERIFY
    VERIFY -->|blochează| ORIGINAL
    VERIFY -->|admite| RAG
```

<details>
<summary><strong>Legendă — Ce faci cu încercarea existentă</strong></summary>

- **Rulare nouă.** Păstrează jurnalele și XML-urile parțiale. Reia aceeași colecție din sursa fixată, într-un director nou, astfel încât primele rezultate să rămână atribuibile încercării lor.
- **Caută originalele.** Urmărește diagnosticul RAG până la recipisa, manifestul sursei sau Extent-ul aceleiași rulări. Reevaluează după recuperarea originalului.
- **Verdicte pe porți** — folosește o recipisă `FAIL` pentru diagnostic și verifică identitatea și populația înainte de a folosi un `PASS`. Califică orice remediere ca sursă nouă.

</details>

<a id="langgraph-evidence-review"></a>

#### Pilotul LangGraph pentru revizuirea dovezilor

Pilotul LangGraph verifică dovezile Gradle după ce poarta RAG `release-build` trece. Scrie un checkpoint consultativ. PowerShell selectează taskurile, RAG decide calificarea, iar operatorul revizuiește promovarea.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Pilotul LangGraph pentru revizuirea dovezilor
    accDescr: Lansatorul verifică identitatea candidatului. LangGraph inspectează ambele taskuri și clasifică dovezile într-un checkpoint consultativ. Reluarea verifică aceeași identitate.
    RAG["RAG · build · sigiliu Gradle"] -->|verifică identitatea| BIND{"Același candidat?"}
    PRIOR["Checkpoint anterior"] -.->|verifică reluarea| BIND
    BIND -->|admite| INSPECT["Inspectează dovezile taskurilor"]
    BIND -->|respinge| ERROR["Eroare de intrare"]
    INSPECT -->|observă XML și loguri| CLASSIFY["Clasifică recipisele"]
    INSPECT -.->|refuză originea incompatibilă| ERROR
    CLASSIFY -->|consemnează verdictul| CHECKPOINT["Checkpoint consultativ"]
```

<details>
<summary><strong>Legendă — Cum citești verdictul pilotului</strong></summary>

- **Admisie.** Lansatorul leagă amprenta APK-ului, commitul sursă, recipisa buildului semnat și sigiliul Gradle înainte să pornească graful. Reluarea cere aceeași identitate și un fișier nou pentru rezultat.
- **Dovezi.** Graful inspectează deciziile celor două taskuri Gradle, logurile și XML-urile. Taskurile reutilizate trimit și la recipisele și XML-urile producătorului original.
- **Căile producătorilor.** Sigiliul indică directorul taskului original din aceeași încercare. O cale nedeclarată sau un director legat oprește validarea intrării.

| Verdict | Acțiune |
| --- | --- |
| `RECEIPTS_MATCHED` | Deciziile taskurilor, logul buildului și amprentele XML coincid. Pentru taskurile reutilizate coincid și dovezile producătorului original. |
| `WAITING_EVIDENCE` | Recuperează octeții originali folosind numele fișierelor consemnate. Reia cu checkpoint-ul anterior și un fișier nou pentru rezultat. |
| `INVALID_EVIDENCE` | Investighează fișierul sau recipisa modificată. Checkpoint-ul păstrează constatările. |
| Eroare de intrare | Lipsa recipiselor de identitate, alt candidat sau o cale incompatibilă a producătorului opresc execuția. Recuperează intrările calificate înainte să reiei pilotul. |

</details>

Setează `$attempt` la directorul calificării originale. Căile raportului și ale buildului sunt relative la acest director. Exemplul folosește structura din Actions.

| Calificare | Raport RAG | Build semnat | Original game-core | Original app |
| --- | --- | --- | --- | --- |
| Dosar manual | `rag-signed/report/release-rag-report.json` | `signed` | `ui-sanity` | `regression/android-jvm` |
| Actions | `rag/report/release-rag-report.json` | `signed-build` | `ui-build` | `regression/android-jvm` |

<details>
<summary><strong>Rulează pilotul LangGraph pentru revizuirea dovezilor</strong></summary>

```powershell
$pilot = 'atf-tests/tools/langgraph-evidence'
npm ci --prefix $pilot --ignore-scripts
$rag = Join-Path $attempt 'rag/report/release-rag-report.json'
$signed = Join-Path $attempt 'signed-build'
$first = Join-Path $attempt 'gradle-review.json'
node "$pilot/pilot.mjs" $rag $signed $first
node "$pilot/pilot.mjs" $rag $signed (Join-Path $attempt 'gradle-review-resumed.json') $first
```

</details>

La reluare, checkpoint-ul înregistrează și SHA-256 al checkpoint-ului anterior. Scripturile folosesc Node.js 20 sau mai nou și dependențele fixate în lockfile.

Fixture-urile pilotului verifică ambele structuri și reluarea după recuperarea originalului. Ele probează și XML-ul înlocuit, recipisa de pe altă sursă și producătorul nedeclarat sau legat.

[Implementarea pilotului](../../../atf-tests/tools/langgraph-evidence/pilot.mjs) · [Pilotul din Chess](https://github.com/crististefanita/chess/blob/main_RO/docs/release/README.md#pilotul-langgraph)

[Restaurarea dispozitivului Android](../adapters/ATF_Android.md) · [Reluarea publicării GitHub](../delivery/ATF_Release.md#reluarea-publicării-github)

## Guvernanța permanentă

Colecția de infrastructură execută porțile pe copia înghețată. [Inventarul sursei](../../../config/java-source-layout.json) deține rădăcinile și excluderile exacte; [politica de retenție](../../../config/documentation-policy.json) declară ghidurile active și cere păstrarea materialelor retrase în Git.

| Poartă | Control și limită |
| --- | --- |
| Nivel | [Rezolvarea adnotărilor](../../../atf-tests/src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) cere un singur nivel permis per build; urmărește forme calificate, compoziție, ambiguități, cicluri și clase Jupiter imbricate. <br> **Limită.** Graful sursei rezolvă strămoșii cunoscuți, semnăturile substituite și metadatele compuse; baza externă necunoscută cere refuz explicit. Jupiter rămâne oracol independent. |
| Maven ATF | Markerii Unit, Component, Integration și E2E provin din Kit. Clasele ajutătoare fără teste executabile nu cer marker. <br> **Limită.** Un marker din alt namespace cu același nume nu califică sursa. |
| Gradle JVM | Motorul folosește markerii Jupiter `RentzUnitLayer` și `RentzComponentLayer`. Aplicația folosește `AndroidComponentLayer` ca metadată JUnit 4. <br> **Limită.** Markerii sunt exclusiv în sursele de test. Producția nu importă ATF sau clasificarea de test. |
| Ghiduri | [Testele Rentz](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/) aplică regulile comune pentru structură, proză, diagrame și linkuri. <br> **Limită.** Proiectul selectează documentele active și păstrează regulile de retenție a instantaneelor. |
| Reguli | [Manifestul validatorilor](../../../config/documentation-validators.json) asociază fiecare test local cu regulile declarate. <br> **Limită.** [Biblioteca publicată de J0](../../governance/Shared_Governance.md) execută verificările comune. Rentz păstrează cazurile negative și verifică remedierea. |
| Schimbări | [Controlul Git](../../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) confruntă diferențele reale cu baza explicită și [controalele exacte](../../../config/test-change-controls.json). <br> **Limită.** Controlul unei schimbări nu este acceptanța comportamentului produsului. |

[Governance Kit](../../../lib/README.Governance.md) admite rădăcinile Maven și pe cele declarate pentru Android și Web. Încărcarea din lansator verifică perechile JAR/POM, iar un singur lot sintactic pe build furnizează ierarhia, adnotările și rândurile colecției. Probe separate verifică rădăcinile suprapuse, sursa invalidă și revenirea după remediere.

### Revizuirea unei schimbări de test

Pornește de la [registru, selectorii expliciți și comenzile pentru dovezi](../../governance/ATF_Test_Changes_Baseline.md#test-change-execution).

1. Fixați un commit de bază existent și strămoș al HEAD; nu substituiți baza cu numele unei rulări.
2. Citiți diferențele comise, pregătite, nepregătite și fișierele noi, inclusiv testele ignorate de Git.
3. Păstrați pentru fiecare cale protejată motivul, criteriul independent, responsabilul, proba, expirarea și hash-ul octeților revizuiți. După publicare, înlocuiți controlul de staging al `artifacts/index.json` cu motivul și criteriul catalogului publicat, receipt-ul descărcării și retenția tagurilor/dovezilor, apoi recalculați hash-ul exact. Ștergerea cere permisiune explicită în control.
4. Rulați defectul urmărit înaintea remedierii și păstrați separat erorile de compilare sau infrastructură.
5. Calificați sursa înghețată; o modificare paralelă sau o schimbare după revizie refuză rezultatul și cere reconciliere.

Lansatorul transmite rădăcina originală explicit. Linkurile interne se verifică în snapshot; linkurile locale externe folosesc originalul numai când documentul copiat are aceiași octeți, fără a transforma un link lipsă în excepție permisă. Git este consultat read-only în checkout; singurele repository-uri modificate de probe sunt fixture-uri izolate.

## Identitatea runtime-ului calificat

[Inventarul classpath-ului](../../../atf-tests/src/main/java/atf/rentz/runtime/ClasspathInventory.java) păstrează ordinea intrărilor și hash-ul fiecărui JAR, fiecărei clase și resurse din directoare. Schimbarea datei unui fișier nu schimbă identitatea octeților; adăugarea și ștergerea sunt schimbări de populație.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Ce runtime au calificat testele?
    accDescr: Compară inventarele complete și ordonate la începutul și la finalul planului JUnit. Potrivirea octeților identifică descriptorul, verificat independent de launcher.
    BEFORE["Classpath la începutul planului"]
    AFTER["Classpath la finalul planului"]
    COMPARE{"Aceeași ordine și aceiași octeți?"}
    PROOF["Atestare runtime"]
    BLOCK["Calificare blocată"]
    DESCRIPTOR["Descriptor calificat"]
    LAUNCH["Controalele launcherului"]
    BEFORE -->|capturează| COMPARE
    AFTER -->|capturează| COMPARE
    COMPARE -->|atestă potrivirea| PROOF
    COMPARE -->|respinge diferențele| BLOCK
    PROOF -->|ancorează| DESCRIPTOR
    DESCRIPTOR -->|ghidează reverificarea| LAUNCH
```

<details>
<summary><strong>Legendă — Octeții runtime-ului calificat</strong></summary>

- [Listenerul](../../../atf-tests/src/test/java/atf/rentz/governance/runtime/QualifiedRuntimeListener.java) observă începutul și sfârșitul planului exterior JUnit.
- Recorderul unei execuții imbricate nu înlocuiește atestarea planului; rezultatul funcțional al testului și stabilitatea binarelor rămân condiții distincte.

- Manifestul leagă classpath-ul observat, iar descriptorul identifică runtime-ul care a fost executat.

</details>

| Frontieră | Contract |
|---|---|
| Început și sfârșit JUnit | Același inventar complet; un test trecut care schimbă classpath-ul nu produce o calificare validă. |
| Descriptor | Referințe și hash-uri către inventar și atestare, token unic și classpath executabil explicit. Lipsa atestării sau un descriptor vechi cere recalificare. |
| Lansare | [Verificatorul PowerShell](../../../scripts/RuntimeQualification.psm1) confruntă independent octeții și populația, înaintea comenzii și după execuție. Nu generează așteptarea din runtime-ul găsit după schimbare. |
| Căi | Intrări absolute, fără elemente goale, duplicate, resurse lipsă sau linkuri fizice; ordinea este păstrată. |
| Metadata Surefire | Separatorul final raportat este eliminat numai după confruntarea rădăcinilor efective ale classloaderului. Un director de lucru implicit suplimentar refuză calificarea; comanda runtime nu conține intrări goale. |
| Limită | Verificare la granițele protocolului, în workspace deținut și cu cache rezervat; nu este un sandbox împotriva unui proces ostil care rescrie fișiere. |

[Componentele](../../../atf-tests/src/test/java/atf/rentz/governance/runtime/) verifică atât capturarea, cât și listenerul într-un JVM separat. [Controalele lansatorului](../../../atf-tests/tools/test-qualified-runtime.ps1) păstrează vecinul valid și modificări de helper, resursă, JAR, populație, ordine și referințe, fără pornirea jocului sau a emulatorului.

## Inventarul sursei executabile

[Parserul JDK](../../../atf-tests/src/main/java/atf/rentz/discovery/) este o capabilitate a modulului de testare, fără JUnit sau Android în bootstrap. [Puntea PowerShell](../../../scripts/TestSourceInventory.psm1) compilează numai parserul într-un workspace înregistrat, verifică octeții săi la reutilizare și interoghează sursele înghețate ale selecției.

- Apartenența Maven provine din modulele declarate; o cale Android fixă nu decide excluderea din Maven.
- Clasele ajutătoare, comentariile, literalii și tipurile de adnotare nu devin suite.
- Clasele executabile declarate folosesc un fișier și un nume convenționale; formatele Jupiter neconforme sunt refuzate, fără omisiune tăcută.
- Graful urmărește baze și interfețe disponibile, suprascrieri, supraîncărcări și substituții generice. Clasele abstracte nu devin suite autonome; metodele lor pot face descendenții executabili.
- Vizibilitatea Java și descoperirea Jupiter sunt distincte: o metodă package-private din alt pachet nu dispare doar fiindcă un descendent declară același nume.
- Metadatele compuse respectă moștenirea declarată; interfețele urmează contractul verificat cu Jupiter. O bază externă necunoscută nu devine automat helper.
- Populația selectată se confruntă în continuare cu XML-urile reale; cazurile lipsă, suplimentare, goale sau omise nu pot califica rularea.

[Controalele de descoperire](../../../atf-tests/tools/test-test-discovery.ps1) folosesc aceeași capabilitate ca [poarta nivelurilor](../../../atf-tests/src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java), nu o expresie regulată paralelă.

### Frontiere explicite ale ierarhiei

| Frontieră | Contract și verificare |
|---|---|
| Surse și roluri | [Layout-ul](../../../config/java-source-layout.json) separă main, test și apartenența la build; sursele de producție pot avea strămoși externi, dar o suită care depinde de acea ierarhie trebuie rezolvată. |
| Interfețe externe fără teste | Lista exactă externalNonTestBases este o declarație revizuită, nu o excludere de fișiere. [Proba pe JAR-urile calificate](../../../atf-tests/src/test/java/atf/rentz/governance/source/InheritedTestInventoryTest.java) cere interfețe fără metode de test și confruntă contractul markerilor externi. |
| Platformă | Rezolvarea poate consulta metadatele JDK prin classloaderul platformei, fără inițializarea ori încărcarea claselor aplicației. |
| Override și compoziție | Aceleași surse de fixture sunt analizate și compilate într-un spațiu propriu, apoi descoperite de Jupiter; parserul nu își definește singur rezultatul așteptat. |
| Necunoscut sau ciclu | Refuz înaintea selecției. Tipurile corecte semantic și execuția efectivă rămân verificate de compilator și de populația XML. Alte motoare de test cer un adaptor și probe proprii. |

### Containere Jupiter imbricate

```text
Clasă selectată → lanțul superclaselor → containere Nested executabile
         ↓                                      ↓
  selectorul Maven                     clase binare așteptate
                                                ↓
                         XML Surefire → suite și proprietarii cazurilor
```

[Inventarul](../../../atf-tests/src/main/java/atf/rentz/discovery/TestSourceInventory.java) păstrează separat numele clasei selectate și numele binare ale containerelor. Jupiter execută containerele de instanță moștenite și când strămoșul care le declară este abstract. Un container static adnotat Nested nu intră în această proiecție.

[Poarta populației](../../../scripts/TestCollections.psm1) confruntă lista suitelor și clasele din elementele testcase pentru grupurile imbricate. Un XML al clasei exterioare poate avea zero cazuri, iar cazurile pot apărea grupate în XML-ul unui container interior. O clasă binară comună mai multor rădăcini selectate oprește calificarea, deoarece raportul Surefire nu poate atribui independent cazurile fiecărei rădăcini.

| Raport | Validare |
|---|---|
| Suită simplă | Poarta confruntă contoarele și atribuie cazurile clasei din antet. Numele complet al fiecărei invocări trebuie să fie unic în clasă. Surefire distinge cazurile parametrizate, repetate și dinamice prin identificatori de invocare. |
| Grup imbricat | Inventarul stabilește clasele permise. Poarta confruntă identitatea formată din clasă și numele complet al invocării, inclusiv între rapoarte. Surefire poate consolida cazurile într-un container și poate lăsa celelalte rapoarte fără noduri. |
| Structură XML | Poarta acceptă elementele Surefire cunoscute, fără namespace de element. Un rezultat de caz trebuie să fie copilul direct al cazului. Declarațiile de schemă ale raportului autentic rămân valide. |
| Raport refuzat | Lansatorul păstrează XML-ul original și diagnosticul la fișier ilizibil, nume inconsecvent sau caz invalid. Atestarea runtime-ului eligibil continuă după validarea populației. |
