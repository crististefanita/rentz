# Livrarea și distribuția Rentz Lab

## Pe scurt

Livrarea Rentz Lab identifică APK-ul Android semnat, sursa construirii, porțile trecute și copia descărcată. Dosarul din Git documentează ediția, iar canalul GitHub Releases distribuie binarul.

## Stări și responsabilități

| Stare | Criteriu |
|---|---|
| DRAFT | Metadate și documente inspectabile; fără binar sau descărcare calificată. |
| PREPARED | Regresia offline și acceptanța nativă au trecut pentru candidatul fixat. Dosarul leagă buildul de test și recepțiile originale de acea sursă și verifică APK-ul semnat pentru distribuție. |
| PUBLISHED | Tagul identifică sursa calificată. Ediția publicată și APK-ul descărcat integral corespund canalului declarat și artefactului semnat. |

Revizuiește candidatul în această ordine.

1. Identifică sursa și APK-ul intrate în calificare.
2. Asociază recipisele originale cu acel candidat.
3. Compară descărcarea anonimă cu APK-ul publicat.

Folosește [reluarea calificării](../verification/ATF_Qualification.md#recovering-qualification) când rularea se încheie fără o recipisă utilizabilă.

<a id="calificarea-ios"></a>

## Domeniul livrării

| Platformă | Livrare și verificare |
| --- | --- |
| Android | [Catalogul APK-urilor semnate](../../../artifacts/README.md), cu dosarul RAG și verificarea APK-ului instalat. |
| Web | [Workflow-ul GitHub Pages](../../../.github/workflows/rentz-pages.yml), cu buildul și calificarea în browser. |
| iOS nativ | Prioritate foarte mică. O livrare nativă începe după o decizie separată de produs. |

<details>
<summary><strong>Admiterea unei viitoare ediții native iOS</strong></summary>

- **Componente.** Rulează aceiași vectori pentru reguli, punctaj, Normal și Hard, configurare și reluare pe ținta iOS aleasă. Verifică separat persistența și ciclul de viață.
- **Dispozitiv.** Fixează versiunile Xcode și iOS și califică matricea declarată. Pe un iPhone fizic, verifică instalarea, o partidă, salvarea și reluarea.
- **Distribuție.** Identifică artefactul semnat iOS și recipisele canalului. Verifică dacă un candidat iOS cu dovezi exclusiv Android semnalează lipsa dovezilor iOS.

</details>

## Versiunea candidatului și staging

| Schimbare | Exemplu de la 0.36.0 | Regula catalogului |
| --- | --- | --- |
| Întreținere compatibilă | 0.36.1 | Păstrează majorul și minorul. Crește patch-ul cu unu. |
| Linie nouă de livrare | 0.37.0 | Păstrează majorul, avansează minorul și pune patch-ul la zero. Minorii nepublicați pot fi omiși. |
| Ruptură de compatibilitate | 1.0.0 | Crește majorul cu unu și pune minorul și patch-ul la zero. |

- `artifacts/index.json` separă `currentVersion` de `candidate.version` și `candidate.versionCode`; pregătirea candidatului nu schimbă linkul produsului.
- Alege următoarea versiune din tabel. `versionCode` crește și corespunde valorilor Gradle.
- Candidatele și rezultatele se pregătesc în workspace-ul Rentz alocat, în afara checkout-ului. Dovezile originale ale rulărilor și APK-urile rămân sub rădăcina de date configurată prin `RENTZ_DATA_ROOT`, niciodată în TEMP arbitrar.
- Runner-ele folosesc workspace-uri externe înregistrate `components-<id>`, cu descriptor pentru proprietar, tip, ID și `sourceRoot`; RAG acceptă stagingul Android JVM numai când toate valorile corespund politicii și candidatului fixat.
- Promovarea în `main` păstrează același commit, manifest, rapoarte, APK și checksum. Orice schimbare de octeți cere o nouă calificare.
- După publicare și verificarea accesului, promovați versiunea la `currentVersion`, actualizați README-ul și eliminați `candidate` când acesta coincide cu ediția publicată.
- Revizuiți octeții exacți din `rentz-lab-app/app/build.gradle` și `artifacts/index.json` în [registrul schimbărilor de test](../../../config/test-change-controls.json). Actualizați intrările afectate la pregătirea candidatului și la promovarea catalogului publicat. [Procedura de revizie](../verification/ATF_Qualification.md#revizuirea-unei-schimbări-de-test) explică păstrarea bazei de comparație și înregistrarea dovezii.

Buildul de produs pornește numai după calificarea aceleiași surse prin probe offline și prin APK-ul separat de test. Verdictul de dinaintea buildului și revizuirea promovării folosesc dovezi diferite.

<a id="rag-stage-decisions"></a>

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Ce admit cele două decizii RAG
    accDescr: Regresia offline permite buildul de test. Execuția nativă și raportul ei completează dovezile înainte de semnarea produsului. A doua evaluare RAG adaugă pachetul semnat înaintea revizuirii operatorului.
    OFFLINE["Offline"]
    NATIVE["Probă nativă"]
    PRE{"RAG prebuild"}
    BUILD["APK semnat"]
    REVIEW{"RAG final"}
    HUMAN["Revizie"]
    HOLD["Diagnostic"]
    OFFLINE -->|admite UI| NATIVE
    NATIVE -->|alimentează| PRE
    PRE -->|permite| BUILD
    PRE -->|blochează| HOLD
    BUILD -->|alimentează| REVIEW
    REVIEW -->|admite| HUMAN
    REVIEW -->|blochează| HOLD
```

<details>
<summary><strong>Legendă — Ce deschide fiecare etapă</strong></summary>

- **Prebuild** — RAG cere `PASS` pentru regresie, Extent-ul componentelor, Android JVM, catalogul local și ambele porți native. Un checkout modificat, lipsa identității Git sau abținerea pe corpus împiedică `readyForProductBuild`.
- **Semnare** — builderul recalculează poarta și verifică acel commit înainte de a copia sursa Android. APK-ul produsului are propriul hash, distinct de cel al variantei UI-sanity.
- **Revizuire** — `release-build` adaugă identitatea și recipisa APK-ului semnat peste porțile deja admise. `READY_FOR_MAIN_PROMOTION_REVIEW` permite decizia operatorului, iar operațiile GitHub au propriile dovezi.

</details>

[Evaluatorul de calificare](../../../atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java) · [Builderul Android](../../../release-tools/scripts/build-rentz-android.ps1)

Buildul semnat compară intrările efective ale fiecărui task cu execuția originală. XML-urile aplicației provin din regresia Android JVM, iar cele pentru game-core din UI sanity. Când intrările diferă sau dovada originală lipsește, taskul rulează din nou. [Admiterea Gradle și pilotul LangGraph](../verification/ATF_Qualification.md#langgraph-evidence-review)

## Ordinea calificării Android curente

- Descărcați APK-ul ediției active și checksum-ul în `distribution/incoming/<versiune>` din depozitul extern.
- Comparați dimensiunea și SHA-256 cu manifestul înainte de regresie. Catalogul citește APK-ul și checksum-ul din `distribution/incoming/<versiune>` sub rădăcina externă de date. Git păstrează documentația și manifestul.

Din rădăcina proiectului, în PowerShell 7, cu JDK 21, Maven, SDK Android și cache-urile pregătite:

<details>
<summary><strong>Rulează regresia și pregătește dovezile UI native</strong></summary>

```powershell
.\scripts\run-rentz-components.ps1 -Collection regression -SourceRoot $registeredWorktree
.\release-tools\scripts\build-rentz-android.ps1 -UiSanityOnly -ComponentRun $passedRegression -RunRoot $isolatedBuild
.\atf-tests\tools\run-shared-ui-sanity.ps1 -BuildQualification (Join-Path $isolatedBuild 'ui-sanity-build-qualification.json') -ComponentRun $passedRegression -ConsecutiveSubgames -CompactConsecutive -RunRoot $nativeRun
.\release-tools\scripts\run-release-rag.ps1 -Question 'gate:native-ui Rentz' -ComponentRun $passedRegression -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $prebuildRag
```

</details>

După verdictul `readyForProductBuild=true`, construiți produsul cu identitatea de semnare provisionată. Builderul primește cele două dosare de acceptanță și recalculează verdictul pe sursa calificată înainte de staging Android și semnare.

<details>
<summary><strong>Construiește și califică APK-ul semnat</strong></summary>

```powershell
.\release-tools\scripts\build-rentz-android.ps1 -Configuration Release -ComponentRun $passedRegression -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $productBuild
.\release-tools\scripts\run-release-rag.ps1 -Question 'gate:release-build Rentz APK' -ComponentRun $passedRegression -BuildRun $productBuild -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $finalRag
```

</details>

Citește `report/release-rag-report.json` din directorul nou de ieșire RAG și verifică câmpurile care deschid etapa următoare.

| Decizie | Ce verifici în raport |
| --- | --- |
| Build și semnare | `releaseWorkflow.readyForProductBuild=true` după trecerea porților offline, de catalog local și native. |
| Revizuirea promovării | `releaseWorkflow.readyForMainPromotionReview=true` după ce trece și `release-build` pentru aceeași sursă. |
| Confirmarea publicării | Citește recipisele de publicare, descărcare și README pentru amprenta APK-ului aprobat. Porțile lor pot fi încă `NOT_RUN` în raportul dinaintea publicării. |

Raportul poate avea verdictul agregat `RAG-BLOCKED` când semnarea sau revizuirea promovării este eligibilă. Citește indicatorul din `releaseWorkflow` și porțile etapei respective. Publicarea cere fluxul separat al operatorului. [Evaluatorul](../../../atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java)

- Lansează RAG pentru release din checkout-ul fixat în câmpul `source` al recipisei de componente. Folosește aceeași rădăcină de date înregistrată `rentz_back/.imp` pentru rulările originale și un director nou de ieșire pentru fiecare evaluare. [Reconcilierea editorială](../verification/ATF_Qualification.md#reconcilierea-unei-revizii-editoriale) are propriile intrări.

- **Calificare locală:** regresie, Extent, Android JVM, build și acceptanța nativă obligatorie trebuie legate de același commit.
- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.

Verificatorul nativ stabilește verdictul execuției din receipt. Validarea Extent confruntă separat capturile și comparațiile originale. Un raport alterat păstrează verdictul execuției și blochează calificarea. [Contractele distribuției](../../../atf-tests/src/main/java/atf/rentz/distribution/README.md)
- **Distribuție reproductibilă.** Traseul consecutiv de release folosește distribuirea fixă declarată în Gradle. Proba focalizată `-TableEndings` activează și ea seed-ul de test. Din meniul normal se alege Rentz, apoi adversarii reali aleg Levate și Whist. Runnerul confruntă seed-ul din jurnal cu configurația și cere trei contracte distincte. Produsul folosește ceasul pentru partidele noi. [Configurația Android](../../../rentz-lab-app/app/build.gradle) · [Proba de componentă](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java)
- **Jocuri și afișaj.** Varianta `ro.rentzlab.app.uisanity` joacă în aceeași partidă contracte distincte până la `DEAL_END`. Profilul compact folosește 720 × 1280 pixeli, densitate 360 și text la 150%. Raportul verifică locurile, scorurile, istoricul după reluare și replay-ul independent, cu capturi native inline Base64. [Poarta RAG](../../../atf-tests/src/main/java/atf/rentz/distribution/ReleaseReadinessRag.java) · [Probe de release](../../../atf-tests/src/test/java/atf/rentz/governance/release/ReleaseGovernanceTest.java)
- **Legătura cu produsul:** RAG confruntă commitul și manifestul sursei, APK-ul de produs, APK-ul UI-sanity, raportul Extent și runnerul. Varianta UI-sanity este pachet de test distinct; hash-ul ei nu este raportat drept hash-ul APK-ului produs.
- **Profil de acceptanță:** runnerul citește dimensiunea logică, densitatea și scala de font din Android. RAG cere profilul compact efectiv și dimensiunea logică la fiecare checkpoint. Pierderea temporară a rădăcinii UI Automator se reîncearcă în limite, iar fiecare tap cere ierarhie proaspătă. Controalele dintr-un `ScrollView` propriu sunt căutate cu un buget finit de gesturi și observații. O ierarhie întârziată este recitită înaintea altui gest; căutarea poate reveni o singură dată spre început. O țintă ambiguă, dezactivată, străină sau observată după termen nu produce atingere.
- **Realizări:** acceptanța verifică panoul de progres la primul punctaj manual, închiderea și reluarea fără o notificare repetată. Totalul de obiective vine din catalog. În Antrenament verifică separat filtrul Greu, căutarea și eligibilitatea. Traseul include repornirea și redenumirea profilului.
- **Build după acceptanță:** folosiți `-UiSanityOnly` pentru pachetul de test. RAG poate verifica probele native cu `-UiBuildRun` înaintea buildului de produs. Porniți buildul semnat după `readyForProductBuild=true`, apoi rulați RAG cu ambele dosare.
- **Joc automat:** acceptanța nativă joacă prima carte din Rentz manual, apoi bifează delegarea și cere mutări proprii în jurnalul public până la scor. Tabla finală este verificată după deschiderea ei din ecranul de punctaj.
- **Promovare:** lipsa, FAIL-ul sau o captură fără verificare păstrează candidatul în `STAGED_CANDIDATE_ONLY`. Numai trecerea porților `native-ui` și `native-ui-report`, alături de regresie și build, permite `READY_FOR_MAIN_PROMOTION_REVIEW`; publicarea remote rămâne o etapă separată.
- **Staging:** `ReleaseCatalog` verifică separat ediția publicată local și pasul de versiune al candidatului.
- **Revizuire:** după trecerea porților locale, RAG poate raporta `READY_FOR_MAIN_PROMOTION_REVIEW`; operatorul decide promovarea.
- **Publicare:** rularea locală lasă porțile remote la `NOT_RUN`. Verificarea după push folosește dovada GitHub autentificată și răspunsul anonim, prin `verify-release-readme.ps1`; opțiunea `-Restricted` se folosește numai pentru un canal privat explicit.

- Lansatorul verifică workspace-ul și colecția completă, apoi scrie indexul și raportul într-un director extern nou. Filtrele `gate:`, `class:` și `version:` sunt exacte; sunt returnate cel mult cinci citări cu commit, cale, linii și SHA-256.
- Corpusul este allowlistat și verificat înainte de indexare. Testele negative acoperă lipsa sursei, fragmente ostile și date sensibile; textul recuperat nu are autoritate de execuție sau verdict.
- Căutarea furnizează citările, indexul și semnalul de abținere. Calificarea citește separat receiptele originale și păstrează abținerea drept motiv de blocare a verdictului, cu starea porților consemnată din dovezi.
- La scriere, o schimbare a snapshotului revocă eligibilitatea pentru build și revizuirea promovării. Raportul păstrează stările și diagnosticele porților deja citite. [Responsabilitățile distribuției](../../../atf-tests/src/main/java/atf/rentz/distribution/README.md)
- Poarta Extent confruntă fiecare suită și caz cu receipt-ul execuției și amprenta manifestului de sursă. Hash-ul HTML verifică integritatea fișierului; identitatea și rezultatele se verifică separat. [Dovezile componentei](../verification/ATF_Components.md#execuție)
- Pentru o regresie Maven eșuată înainte de Android JVM, lansatorul selectează classpath-ul din XML-urile Surefire ale modulului `atf-tests`, inclusiv dacă `game-core` apare primul. RAG păstrează `offline-regression = FAIL`, `android-jvm = NOT_RUN` și `aggregate = BLOCKED`. [Probe de guvernanță](../../../atf-tests/src/test/java/atf/rentz/governance/release/ReleaseGovernanceTest.java)
- Diagnosticul scrie `release-rag-failure-extent.html` alături de raportul JSON. Extent leagă verdictul de hash-urile receipt-ului și raportului de componentă originale.
- Buildul folosește numai sursa fixată din receipt-ul regresiei. [Criteriile RAG rămase](../../feedback/ATF_Release_RAG.md)

- Fazele RAG recitesc recipise și rapoarte Extent legate de sursă. La împachetare, Gradle admite un rezultat original numai când intrările și dovezile coincid. [Admiterea Gradle](../verification/ATF_Qualification.md#langgraph-evidence-review)

- **Cache concurent:** folosiți `-MavenRepository <cache-dedicat>` la calificare când alte procese pot încărca aceleași JAR-uri; calea rămâne în `infrastructure/cache`. Nu opriți procesele altui proprietar și nu transformați eroarea de înlocuire într-un rezultat verde.
- **Izolare.** Staging-ul rămâne în afara sursei. Git păstrează cataloagele edițiilor curentă și precedentă cu manifestele și fișierele Extent verificate. `candidate` rămâne separat până trec descărcările. `local-catalog` verifică APK-ul curent și checksum-ul din `distribution/incoming/<versiune>` și rapoartele păstrate după manifest.
- **Istoric.** Păstrați căile dovezilor originale și tagurile de sursă. Păstrați ambele ediții stabile la retragerea intrărilor GitHub Release mai vechi. [Retenția dovezilor](ATF_Retention.md#published-evidence-pair)
- **Commit fixat:** pregătiți candidatul DRAFT într-un worktree Rentz dintr-un workspace alocat de uneltele de release. Regresia refuză un worktree modificat și verifică din nou commit-ul, populația și hash-urile la final.
- **Intrări Android:** build-ul Release preia automat sursa din receipt-ul regresiei. Confruntă întregul inventar Android JVM, inclusiv configurația Gradle, resursele și biblioteca UI. `-UiSanityOnly` construiește pachetul de test izolat din același snapshot. Runnerul nativ produce propriul raport Extent.
- **Teste:** se păstrează populațiile Maven și Android JVM, fără FAIL, erori sau skip-uri; o selecție scurtă nu se redenumește regresie. Testele de guvernanță și controalele negative ale descărcării se execută offline înainte de publicare.
- **Build:** verifică sursa calificată, pachetul, versiunea, SDK-urile, caracterul nedebuggable, certificatul și alinierea. Numele final este `RentzLab-<versiune>.apk`.
- **Produs:** acceptanța nativă cu trei jocuri consecutive complete este obligatorie pentru fiecare APK candidat, inclusiv pentru refactorizări. Include Rentz și două contracte distincte, are rezervare proprie, registru de expuneri izolat și Extent auditat; registrul comun de învățare rămâne nemodificat. Lipsa ei nu devine PASS.
- **Date:** primul APK semnat are o identitate de cheie separată de prototipurile Debug. Nu dezinstalați automat un prototip cu date pentru a forța instalarea release-ului; migrarea datelor este o operație distinctă.

<a id="github-actions-apk-qualification"></a>
### Calificarea APK în Actions

[Workflow-ul reutilizabil](../../../.github/workflows/rentz-apk-qualification.yml) cheamă lansatoarele existente pe un runner Windows pregătit. Intrarea identifică SHA-ul revizuit și versiunea din staging.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Calificarea APK dintr-un workflow privat
    accDescr: O declanșare manuală fixează candidatul. O probă scurtă a dispozitivului precede regresia, acceptanța nativă, semnarea, RAG și proba instalării. Pachetul păstrat ajunge la revizia operatorului.
    REQUEST["Declanșare"] -->|fixează| SOURCE["SHA + versiune"]
    SOURCE -->|pornește| RUNNER["Runner Windows"]
    RUNNER -->|verifică ADB| PREFLIGHT{"Ruta răspunde?"}
    PREFLIGHT -->|admite| QUALIFY["Regresie · nativ · semnare"]
    PREFLIGHT -->|blochează| BLOCKED["Recipisa etapei blocate"]
    QUALIFY -->|exportă| APK["APK + checksum"]
    QUALIFY -->|păstrează| EVIDENCE["Recipise · Extent · ZIP"]
    APK -->|furnizează| REVIEW["Revizia operatorului"]
    EVIDENCE -->|susține| REVIEW
```

<details>
<summary><strong>Legendă — Runner, dovezi și promovare</strong></summary>

- **Runner.** După identitate și verificarea rutei Android, runnerul execută regresia, APK-ul izolat și trei mâini native, apoi RAG prebuild, semnarea, RAG final și proba de instalare.
- **Dovezi.** Artefactul de calificare păstrează XML-urile, logurile și recipisele selectate, ambele rapoarte Extent originale și, la succes, ZIP-ul de execuție. Artefactul candidatului conține APK-ul și checksum-ul.
- **Promovare.** Candidatul semnat ajunge la revizia operatorului. [Publicarea și descărcarea](#release-publication-download) descriu pașii separați pentru release și catalog.
- **Notă de diagnostic.** Pentru o etapă lentă sau întreruptă, consultă `stages[].startMs` și `stages[].elapsedMs` în `evidence/result.json`. Recipisa păstrează durata totală separat, în `elapsedMs`.

</details>

| Intrare pregătită | Valoare cerută |
| --- | --- |
| Repository apelant | Declanșare manuală dintr-un repository privat de operare al aceluiași owner. Accesul aparține operatorilor release-ului. |
| Control găzduit al intrărilor | Verifică declanșarea privată manuală, SHA-ul complet cu litere mici și versiunea numerică `major.minor.patch` înainte de alocarea Windows. Windows verifică apoi worktree-ul din staging. [Controlul apelantului](../../../.github/workflows/rentz-apk-qualification.yml) |
| Runner și mediu | Runner Windows cu eticheta `rentz-release`, cu Java, Maven, SDK, cache-uri, rezervarea Android și identitatea DPAPI existente. Configurează mediul `rentz-release` în repository-ul apelant. |
| Sursă | `RENTZ_RELEASE_SOURCE_ROOT` conține calea absolută către worktree-ul curat și înregistrat al candidatului. SHA-ul și versiunea din catalogul de staging trebuie să corespundă cererii. |

După verificarea sursei, [`android-preflight`](../../../scripts/RentzAndroidPreflight.psm1) obține rezervarea comună a dispozitivului și citește `get-state` pentru seria rezervată. Lansatorul păstrează recipisa rutei și ieșirea ADB disponibilă în `evidence/android-preflight`. Acceptanța nativă își obține propria rezervare la pornire.

În workflow-ul privat, înlocuiește cei trei substituenți cu SHA-ul workflow-ului revizuit, SHA-ul candidatului și versiunea din staging. Runnerul de semnare aparține apelantului privat. [Izolarea runnerului](https://docs.github.com/en/actions/reference/security/secure-use#hardening-for-self-hosted-runners) · [Accesul workflow-ului la runner](https://docs.github.com/en/actions/reference/workflows-and-actions/reusing-workflow-configurations#self-hosted-runners)

```yaml
on: workflow_dispatch
jobs:
  qualify:
    uses: crististefanita/rentz/.github/workflows/rentz-apk-qualification.yml@RENTZ_WORKFLOW_SHA
    with:
      source: REVIEWED_CANDIDATE_SHA
      version: 'CANDIDATE_VERSION'
```

Pentru o rulare locală, folosește PowerShell din același worktree înregistrat. Alege pentru `$run` un director nou sub rădăcina de date înregistrată.

<details>
<summary><strong>Rulează local calificarea APK-ului</strong></summary>

```powershell
.\release-tools\scripts\run-rentz-apk-qualification.ps1 -SourceCommit $sha -Version $version -RunRoot $run
```

</details>

Consultă `evidence/result.json` pentru verdict, ultima etapă și inventarul SHA-256.

| Verdict | Pas următor |
| --- | --- |
| `BLOCKED` | Urmărește `stage` și `failure` până la diagnosticul original. Pentru `INFRA-UNREGISTERED-SCRIPT`, verifică producătorii indicați în [registrul de infrastructură](../../../config/infrastructure-workspaces.json) înaintea unei rulări noi. |
| `READY_FOR_MAIN_PROMOTION_REVIEW` | Revizuiește candidatul semnat și [ZIP-ul de execuție](#execution-proof-catalog). |

<a id="resume-native-acceptance"></a>

### Reia acceptanța nativă înaintea operațiilor pe dispozitiv

Folosiți `-ResumeNativeFrom` cu directorul calificării întrerupte și un `-RunRoot` nou pentru același candidat înregistrat. Recipisa originală trebuie să indice `BLOCKED` la etapa `native`, cu regresia și buildul UI trecute. Directorul original `native` trebuie să lipsească.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Reluarea unei calificări Android oprite
    accDescr: Lansatorul verifică recipisa terminală și sursa, confruntă regresia și buildul UI, apoi verifică ruta Android înaintea unei probe native noi.
    PRIOR["Încercarea inițială"] -->|citește| PIN{"Intrări conforme?"}
    PIN -->|admite| EVIDENCE["Originale și APK UI"]
    EVIDENCE -->|verifică ruta| ADB["Preflight ADB"]
    ADB -->|rezervă| NATIVE["Probă nativă nouă"]
    PIN -->|blochează| REVIEW["Inspectează originalul"]
```

<details>
<summary><strong>Legendă — Intrările necesare pentru reluare</strong></summary>

- **Sursă** — păstrează commitul de livrare și versiunea pregătită. Copiază recipisa originală și fișierele admise ale regresiei și buildului UI în dosarul nou de dovezi.
- **Dispozitiv** — preflight închide rezervarea sa înainte ca acceptanța nativă să preia alta. Dacă proba inițială a lăsat rezultate native, verifică restaurarea.
- **Continuare** — acceptanța nativă reușită deschide RAG și semnarea. Promovarea are propria revizie.

</details>

<details>
<summary><strong>Comandă — Reia calificarea într-un director nou</strong></summary>

```powershell
./release-tools/scripts/run-rentz-apk-qualification.ps1 -SourceCommit $sha -Version $version `
    -ResumeNativeFrom $interruptedRun -RunRoot $freshRun
```

</details>

### Urmărește dovezile înainte de promovare

| Ce ai | Ce dovedește | Ce verifici după |
| --- | --- | --- |
| Recepțiile Maven și Android JVM | Regresia declarată s-a executat pentru sursa fixată. Dacă Maven eșuează și Android JVM rămâne nerulat, rezultatul agregat rămâne blocat. | Confruntă inventarul suitei și XML-ul sau Extent original cu manifestul sursei. [Calificare offline](../verification/ATF_Qualification.md) |
| Recepția nativă și Extent de la APK-ul UI de test | Mâinile selectate, reluarea și geometria s-au verificat în varianta de test și profilul de afișaj declarate. | Leagă calificarea buildului UI și dovada restaurării de același candidat și aceeași rulare. [Acceptanța Android](../adapters/ATF_Android.md) |
| APK-ul semnat și recipisa probei de instalare | Buildul calificat, APK-ul instalat și APK-ul exportat au aceeași amprentă. | Confruntă APK-ul, fișierul `.sha256` și `evidence/smoke/result.json`. Verifică semnatarul înainte de promovare. Verifică exemplarul public la [închiderea publicării](#release-publication-download). |

## Conservarea sesiunii Android

Runnerul păstrează **aceeași rezervare** în pregătire, execuție și restaurare. Schimbarea fazei se scrie sub blocarea exclusivă a fișierului, fără o stare intermediară liberă.

```mermaid
stateDiagram-v2
    direction LR
    accTitle: Rezervarea și recuperarea Android
    accDescr: Același proprietar păstrează rezervarea în pregătire, testare și restaurare. Restaurarea incompletă trece la recuperare cu același proprietar.
    state "Recuperare" as RECOVERY
    [*] --> PREPARE: rezervare exclusivă
    PREPARE --> TEST: backup verificat înainte de dezinstalare
    TEST --> RESTORE: succes sau eșec al testului
    RESTORE --> [*]: verifică și eliberează
    RESTORE --> RECOVERY: restaurare incompletă
    RECOVERY --> RESTORE: același proprietar și backup intact
```

<details>
<summary><strong>Legendă — Rezervarea și recuperarea Android</strong></summary>

- PREPARE conservă pachetul izolat, TEST execută acceptanța, iar RESTORE verifică atât datele, cât și afișajul.
- Săgețile numesc precondiția tranziției. Recuperarea păstrează proprietarul și copia originală până la închiderea verificată.

</details>

| Fază | Contract |
|---|---|
| Pregătire | Dacă pachetul izolat există, salvează APK-ul, arhiva și manifestul fișierelor înaintea primei comenzi distructive. Absența inițială este înregistrată explicit. |
| Execuție | Verifică proprietarul înainte și după fiecare comandă. Niciun pachet principal nu este țintă de ștergere. |
| Restaurare | Refuză un APK instalat necunoscut; reinstalează doar copia originală verificată și compară fișierele după cale, lungime și SHA-256. UID-ul și timpii arhivei nu definesc egalitatea conținutului. |
| Închidere | Recitește afișajul și pachetele protejate. Eliberează numai rezervarea proprie și numai după restaurare; la eroare păstrează rezervarea și copia pentru recuperare. |

Poarta nativă cere amprentele transportului, oracolului și conservării, precum și dovada restaurării din aceeași rezervare. Mock-urile verifică proprietarul străin, răspunsul pierdut după dezinstalare, arhivele nesigure și fișierele alterate. Acceptanța pe dispozitiv califică separat efectul real al instalării și al restaurării. [Orchestrare](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Conservare](../../../scripts/RentzSandbox.psm1) · [Probe offline](../../../atf-tests/src/test/java/atf/rentz/android/AndroidReservationComponentTest.java)

## Retragerea edițiilor publice

Retragerea urmează publicării și verificării canalului. Ediția stabilă curentă și predecesoarea ei rămân disponibile.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Retragerea condiționată a unei ediții vechi
    accDescr: După admiterea dovezilor, retragerea verifică autoritatea sub rezervare și arhivează metadatele. Numai absența din inventar confirmă ștergerea release-ului.
    EVIDENCE["Originale + README"]
    AUTH{"Autoritate?"}
    STOP["Oprește"]
    ARCHIVE["Metadate"]
    DELETE["Retrage ediția"]
    ABSENT{"Absentă?"}
    DONE["Confirmată"]
    KEEP["Păstrează rezervarea"]
    EVIDENCE -->|reverifică| AUTH
    AUTH -->|refuză| STOP
    AUTH -->|arhivează| ARCHIVE
    ARCHIVE -->|apoi retrage| DELETE
    DELETE -->|recitește| ABSENT
    ABSENT -->|da| DONE
    ABSENT -->|neconfirmat| KEEP
```

<details>
<summary><strong>Legendă — Ce dovedește retragerea</strong></summary>

- **Autoritate** — trebuie să coincidă commitul README, tagul sursei, `latest`, dreptul de scriere și linkul APK. Verificarea se repetă sub rezervare, înainte și după arhivarea fiecărei ediții eligibile.
- **Dovadă curentă** — APK-ul și checksum-ul se descarcă din nou, autentificat și anonim. SHA-256 și CRC-urile se confruntă înainte de retragere.
- **Arhivă** — se păstrează metadatele ediției, inventarul asset-urilor și toate tagurile de sursă. Se operează numai asupra înregistrărilor stabile cu versiune numerică mai veche.
- **Confirmare** — dacă răspunsul DELETE se pierde, o recitire poate confirma absența fără repetarea cererii. Cât timp rezultatul rămâne necunoscut, adaptorul păstrează rezervarea pentru recuperare.

</details>

- **Două surse de dovadă.** Regresia curentă califică uneltele care execută retragerea. Calificarea originală fixează versiunea, commitul produsului, APK-ul și cele două rapoarte originale. Niciuna nu este rescrisă pentru a o adapta la HEAD.

<details>
<summary><strong>Califică retragerea edițiilor înlocuite</strong></summary>

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'retire public editions' `
  -ComponentRun $currentComponents -RunRoot $attempt -RetireSupersededReleases `
  -OriginalQualification $originalRag -ReadmeVerification $verifiedReadme `
  -PublicationEvidence $originalDownloads `
  -OriginalComponentExtent $componentExtent -OriginalNativeExtent $nativeExtent
```

</details>

- **Intrări:** variabilele indică dovezi originale păstrate extern, în inventarul ATF. Verificarea README recitește ambele Extent și declară eligibilitatea.
- **Ieșiri:** comanda produce `release-retirement.json`, `release-retirement-extent.html`, descărcări noi și metadata arhivate.
- **Acces:** credențiala existentă se citește din mediul procesului sau din Git Credential Manager; nu intră în argumente sau rapoarte.
- **Refuz:** lipsa unui raport, un SHA diferit, un README vechi, o ediție stabilă mai nouă ori un cont fără scriere blochează retragerea.

[Politică și mock-uri](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleaseRetirementTest.java) · [Admiterea dovezilor](../../../atf-tests/src/main/java/atf/rentz/distribution/retirement/RetirementEvidence.java)

## Semnare și păstrarea cheii

- Cheia Rentz se păstrează în `release-tools/.atf-signing` din checkout-ul principal. Toate worktree-urile folosesc această locație. Directorul este privat și exclus din Git. [Instrumente de livrare și migrare](../../../release-tools/README.md)
- Parola aleatoare este protejată cu Windows DPAPI pentru utilizatorul curent. Procesul Java o primește prin mediu, fără argumente, loguri sau valori în Gradle.
- Inițializarea refuză o identitate parțială și nu rotește automat cheia. Pierderea cheii afectează actualizările: păstrați backup-ul cheii și o recuperare securizată a credențialei, inclusiv pentru schimbarea contului sau a calculatorului.
- [Contractul Android de semnare](https://developer.android.com/studio/publish/app-signing) deține compatibilitatea actualizărilor; `targetSdk` nu demonstrează singur funcționarea pe toate versiunile Android.

## Dosar și raportare

Pornește de la manifestul ediției. El identifică rapoartele Extent originale de componente și Android prin cale, dimensiune și hash. Citește receipt-ul de componente pentru totalurile testelor, pe cel nativ pentru profil și restaurare, iar pe cel de publicare pentru octeții descărcați.

| Fișier | Rol |
|---|---|
| `artifacts/index.json` | Versiunea curentă, repository-ul și lista a cel mult două ediții publicate, de la nouă la veche. |
| release-validation.json | Identitatea binarului, starea, calificarea și inventarul hash-urilor. |
| README și release-notes | Descărcare și capabilități confirmate; testele se explică prin legătura către reports. |
| reports/README | Scopul fiecărei selecții, proveniența, suprapunerile și limitele ei. |
| HTML Extent | Comparații capturate, diagnostice originale și corpuri inline; folderele cu copii redundante nu sunt livrabilul de audit. |
| XML și receipt | Numărare independentă și identitatea intrărilor; nu substituie expected/actual necapturat. |

- `atf-reporting` este dependența modulului Maven `atf-tests`; versiunea vine din proprietatea `atf.reporting.version`, iar testul de adopție verifică perechea JAR/POM și SHA-256 din [proveniența consumerului](../../../config/library-provenance.json).
- Colecția de componente produce Extent din XML-urile Surefire originale și reconciliază fiecare suită, testcase și total. Raportul nu inventează aserțiuni de domeniu pe care XML-ul nu le păstrează.
- Sanity-ul Android produce Extent prin aceeași bibliotecă. RAG confruntă fiecare checkpoint în ordinea execuției, cu toate perechile așteptat și observat, și verifică octeții PNG inline față de captura originală. Capturile identice pot referi aceeași imagine încorporată. Ierarhia nativă rămâne în dosarul de dovezi.
- Receipt-ul păstrează versiunea și hash-ul JAR-ului, sursa, intrările, rezultatul și digestul HTML. APK-ul și raportul rămân artefacte externe.

[Politica de reproducere a sursei](../verification/ATF_Qualification.md#reproducerea-sursei-atestate) păstrează octeții Git pentru toate intrările atestate. Înainte de push se confruntă inventarul din Git cu octeții din workspace. Dacă regresia a fost întreruptă, [schema de reluare](../verification/ATF_Qualification.md#recovering-qualification) arată ce poate citi RAG și când este nevoie de o rulare nouă.

<a id="portable-release-dossier"></a>

<a id="execution-proof-catalog"></a>

### ZIP-ul de execuție din catalog

| Pas | Dovadă |
| --- | --- |
| Export | `evidence/RentzLab-<versiune>-execution.zip` păstrează XML-urile Maven și Android JVM reușite, cele patru loguri de test și build și recipisele originale de componentă și Gradle. |
| Înregistrare | Copiază ZIP-ul verificat în directorul ediției, la calea din `executionArchive.path`. Declară calea în `qualification.catalogReports.executionArchive`, pune linkul în indexul de rapoarte și consemnează mărimea și SHA-256 în `integrity.files` și `qualification.evidence.executionArchive`. Intrarea din `evidence` folosește calea către original, relativă la rădăcina dovezilor din dosar. |
| Verificare | Rulează verificatorul cu manifestul ediției. Deschide ZIP-ul direct, verifică membrii după inventar și compară totalurile XML-urilor reușite cu cele ale ediției. |
| Închidere | Transmite `evidence/result.json` original cu `-ApkQualification` către [verificatorul README](../../../release-tools/scripts/verify-release-readme.ps1). Acesta confruntă ZIP-ul cu recipisa și cu ambele copii publicate ale catalogului. O ediție arhivată păstrează ZIP-ul lângă rapoartele Extent. |

<details>
<summary><strong>Verifică ZIP-ul de execuție dintr-o clonă curată</strong></summary>

Setează `$manifest` la calea manifestului unei ediții care declară un ZIP de execuție.

```powershell
pwsh -File release-tools/scripts/Test-RentzExecutionArchive.ps1 -ReleaseManifest $manifest
```

</details>

Dosarul portabil păstrează dovada completă de calificare și instalare. Cele două asseturi GitHub Release sunt APK-ul și checksum-ul său.

### Dosar portabil pentru audit offline

Folosește manifestul din revizia Git publicată și păstrează amprenta SHA-256 independent de dosarul copiat. Păstrează fișierul oficial `.sha256` lângă APK-ul descărcat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
stateDiagram-v2
    direction LR
    accTitle: Ce poate dovedi dosarul portabil
    accDescr: Verificarea compară amprenta manifestului, apoi APK-ul, checksum-ul și originalele. Originalele lipsă și erorile de integritate au rezultate distincte.
    state "Verifică manifestul" as MANIFEST
    state "Verifică dosarul" as FILES
    state "Eroare de integritate" as ERROR
    state "INCOMPLETE · cod 2" as INCOMPLETE
    state "PASS · cod 0" as PASS
    [*] --> MANIFEST: citește amprenta de încredere
    MANIFEST --> FILES: manifest conform
    MANIFEST --> ERROR: manifest diferit
    FILES --> ERROR: fișier prezent diferit
    FILES --> INCOMPLETE: original obligatoriu lipsă
    FILES --> PASS: toate fișierele corespund
```

<details>
<summary><strong>Legendă — Pe ce se bazează auditul offline</strong></summary>

- **Manifest.** `-ManifestSha256` identifică fișierul `release-validation.json` publicat. Calculează amprenta dintr-o copie de încredere înainte să muți dosarul.
- **Verificarea fișierelor.** Utilitarul verifică dimensiunea și amprenta APK-ului, textul checksum-ului oficial, precum și dimensiunea și amprenta fiecărui original. În dosar, fișierele se află în `apk/` și `originals/`.
- **Starea dosarului.** Verificarea măsoară integritatea dovezilor arhivate și arată dacă dosarul este complet. Păstrează proba nativă pe APK-ul semnat instalat împreună cu propriile dovezi.

</details>

Setează `$manifest` la manifestul publicat, `$trustedHash` la amprenta de încredere și `$apk` la APK-ul descărcat. Setează `$originals` la rădăcina declarată a dovezilor și `$dossier` la un director nou din afara checkoutului.

<details>
<summary><strong>Construiește și verifică dosarul portabil</strong></summary>

~~~powershell
.\release-tools\scripts\Test-RentzReleaseDossier.ps1 -Dossier $dossier -ManifestSha256 $trustedHash -ReleaseManifest $manifest -EvidenceRoot $originals -Apk $apk
.\release-tools\scripts\Test-RentzReleaseDossier.ps1 -Verify -Dossier $dossier -ManifestSha256 $trustedHash
~~~

</details>

| Rezultat | Semnificație |
| --- | --- |
| `PASS` · cod 0 | Toate originalele cerute și APK-ul corespund manifestului. |
| `INCOMPLETE` · cod 2 | APK-ul și originalele prezente corespund. Lista `missing` arată cheile din manifest ale originalelor care lipsesc. |
| Eroare cu oprire | O verificare de integritate a eșuat sau o intrare obligatorie este invalidă. |

Colectarea scrie `result.json`. `-Verify` recalculează și afișează starea curentă citind fișierele de pe disc. Pentru un original recuperat, colectează într-un dosar nou și transmite cheia din manifest și calea fișierului prin `-Recovered`. [Utilitarul de audit](../../../release-tools/scripts/Test-RentzReleaseDossier.ps1)

<a id="installed-signed-apk-smoke"></a>

### Smoke pe APK-ul semnat instalat

Rulează [proba APK-ului semnat](../../../release-tools/scripts/run-rentz-signed-smoke.ps1) cu `-BuildQualification` din buildul de producție și cu un `-RunRoot` nou. Folosește emulatorul de test API 28 pornit, sub rezervarea comună. Pachetul Rentz de producție și înregistrarea lui reținută trebuie să lipsească înaintea instalării.

~~~mermaid
flowchart LR
    accTitle: Proba APK-ului Rentz de producție instalat
    accDescr: Buildul semnat exact se instalează sub rezervare, se observă pe ecran și se elimină după verificarea identității.
    BUILD["APK semnat calificat"] -->|verifică certificatul| ADMIT["Instalare temporară"]
    ADMIT -->|citește SHA-256 din base.apk| ID["Identitate instalată"]
    ID -->|deschide Partidă nouă| SETUP["Configurare și Începe partida"]
    SETUP -->|captează PNG și ierarhia| RECORD["Observații originale"]
    RECORD -->|restaurează pachetele și activitatea| RECEIPT["Recipisa probei"]
~~~

<details>
<summary><strong>Legendă — Intrări și dovezi observate</strong></summary>

- **Identitate instalată.** Compară versiunea, pachetul și SHA-256 citite de pe APK-ul instalat cu buildul calificat și certificatul său.
- **Comportament observat.** Capturează meniul și configurarea. Deschide Partidă nouă și verifică acțiunea activă Începe partida.
- **Restaurare.** Elimină doar instalarea ale cărei octeți corespund acestei rulări. Restaurează inventarul pachetelor și activitatea din prim-plan înainte de eliberare.
- **Originale arhivate.** Păstrează recipisa, capturile, ierarhiile și verificarea semnăturii împreună cu revizia sursei. Fluxul nativ separat cu trei jocuri își păstrează APK-ul izolat și raportul Extent.

</details>

<a id="live-checkout-closeout"></a>

### Închiderea livrării în checkout-ul live

Catalogul public, checkout-ul live și dosarul portabil păstrează dovezile aceleiași ediții.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Finalizarea unei ediții Rentz publicate
    accDescr: Închiderea verifică originalele păstrate în Git în ambele ediții. Checkout-ul live urmează ramura main, iar dosarul portabil păstrează APK-ul verificat și dovezile originale.
    CATALOG["Catalog · main / main_RO"] -->|fixează rapoarte| REPORTS["Extent originale · ZIP de execuție"]
    REPORTS -->|verifică în Git| CLOSEOUT["Închiderea publicării"]
    CATALOG -->|identifică ediția| APK["APK publicat + checksum"]
    CATALOG -->|sincronizează main| LIVE["Checkout live"]
    APK -->|confirmă octeții semnați| DOSSIER["Dosar portabil"]
    LIVE -->|furnizează manifestul| DOSSIER
```

<details>
<summary><strong>Legendă — sursă sincronizată și dovezi portabile</strong></summary>

- **Catalog.** Ambele ramuri păstrează rapoartele Extent originale și ZIP-ul de execuție când ediția îl declară. [Închiderea publicării](#release-publication-download) confruntă copiile din Git.
- **Checkout live.** Sincronizează cu `origin/main` prin fast-forward și folosește manifestul ediției la verificarea semnatarului, a metadatelor Android și a amprentei SHA-256.
- **Dosar portabil.** Păstrează tagul sursei, amprenta manifestului și rezultatul verificării originalelor arhivate.

</details>

1. Rulează fetch de la `origin` în checkout-ul live și adu ramura curată `main` la `origin/main` cu `git merge --ff-only origin/main`. Păstrează editările și staging-ul de build în spațiul de dezvoltare alocat.
2. Află rădăcina de date a checkout-ului live cu `Get-AtfDataRoot`. Păstrează perechea publicată în `distribution/incoming/<version>`. Compară dimensiunea și amprenta SHA-256 a APK-ului, precum și checksum-ul oficial, cu manifestul. Folosește `apksigner verify --verbose --print-certs` și `aapt dump badging` pentru certificatul de semnare, pachet, versiune și indicatorii de release.
3. Colectează dosarul portabil în `distribution/dossiers/<version>`. Verifică-l folosind amprenta manifestului din catalogul publicat. Notează commitul sincronizat pe main, tagul sursei și verdictul dosarului. [Comenzile pentru dosarul portabil](#portable-release-dossier)
4. Verifică [ZIP-ul de execuție din catalog](#execution-proof-catalog) când apare în manifest. Pentru o ediție anterioară cu dovezile de execuție păstrate extern, confruntă XML-urile și logurile originale cu inventarul arhivat.

<a id="release-publication-download"></a>

## Publicare și descărcare

Publicarea, confirmarea accesului și dreptul de retragere au rezultate separate. Operatorul actualizează catalogul și linkul din README după ce ambele descărcări sunt confruntate cu binarul semnat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: De la release-ul publicat la eligibilitatea retragerii
    accDescr: Ambele descărcări trebuie să corespundă APK-ului semnat. După push, închiderea verifică rapoartele Extent originale și fiecare ZIP de execuție declarat, în ambele ramuri ale catalogului.
    PROOF{"Descărcări valide?"}
    HOLD["Diagnostic"]
    README["Publică indexul"]
    REPORTS{"Dovezile coincid?"}
    RECEIPT["Recipisă finală"]
    GATE{"Retragere?"}
    KEEP["Păstrează edițiile"]
    RETIRE["Eligibilă"]
    PROOF -->|eșuează| HOLD
    PROOF -->|admite| README
    README -->|verifică| REPORTS
    REPORTS -->|diferă| HOLD
    REPORTS -->|confirmă| RECEIPT
    RECEIPT -->|evaluează| GATE
    GATE -->|refuză| KEEP
    GATE -->|admite| RETIRE
```

<details>
<summary><strong>Legendă — Ce leagă binarul de linkul public</strong></summary>

- **Descărcări** — calea autentificată și cea anonimă citesc separat APK-ul și checksum-ul. Se verifică tagul `latest`, inventarul, dimensiunea, SHA-256 și CRC-urile arhivei APK.
- **Transport** — tokenul API rămâne la GitHub și nu este transmis CDN-ului. Proba Android poate consuma redirectul temporar al asset-ului, fără să îl includă în raport.
- **Catalog.** Publică cele două Extent originale calificate în `artifacts/<versiune>/reports/` pe fiecare ramură. Adaugă linkurile în indexul de rapoarte, căile în `qualification.catalogReports`, iar dimensiunile și amprentele în `integrity.files`.
- **Închidere.** După push, folosește același raport RAG. Verificatorul confruntă fișierele din ambele ediții păstrate, inclusiv fiecare [ZIP de execuție](#execution-proof-catalog) declarat, și consemnează verificările în `catalogReports`.
- **Retragere** — eligibilitatea cere și cele două Extent originale. Operația separată recitește autoritatea canalului, `latest` și descărcările înainte de a modifica edițiile vechi.

</details>

`-ResumePublicPublication` publică în repository-ul public al sursei. Verificarea cu `-Restricted` rămâne pentru dovada unui canal privat declarat. [Lansatorul RAG](../../../release-tools/scripts/run-release-rag.ps1) · [Verificarea README](../../../release-tools/scripts/verify-release-readme.ps1)

Pentru verificarea directă a eligibilității, transmite `-ComponentExtent` și `-NativeExtent` cu fișierele originale. Proba de acces are propria execuție, separată de regresia offline.

[Calificarea componentelor](../verification/ATF_Qualification.md) · [Protocolul Android](../adapters/ATF_Android.md) · [Catalogul livrării](../../../artifacts/README.md)

### Reluarea publicării GitHub

Din checkout-ul calificat, utilizați acreditările Git pentru tag și [API-ul GitHub Releases](https://docs.github.com/en/rest/releases/releases). Lansatorul folosește `GH_TOKEN`, `GITHUB_TOKEN` sau acreditarea Git existentă, păstrată numai în memoria procesului. Păstrați același jurnal în `.imp` între încercări și un director nou pentru fiecare rulare RAG.

<details>
<summary><strong>Reia publicarea cu jurnalul original</strong></summary>

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'GitHub publication' `
  -ComponentRun $components -BuildRun $build -NativeUiRun $native -UiBuildRun $uiBuild `
  -ResumePublicPublication -PublicationJournal $journal -PublicationChecksum $checksum -RunRoot $attempt
```

</details>

Jurnalul fixează identitatea încercării, iar inventarul remote stabilește starea curentă. După o întrerupere, recitirea precedă orice scriere nouă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Reconcilierea jurnalului cu release-ul și artefactele
    accDescr: Identitatea și inventarul sunt verificate înainte de creare sau upload. Draftul verificat reutilizează artefactele exacte, iar o ediție publicată se recitește fără o nouă promovare.
    INPUT["Jurnal + GitHub"]
    ID{"Identitate?"}
    STOP["Diagnostic"]
    STATE{"Publicat?"}
    REUSE["Recitește ediția"]
    DRAFT["Draft"]
    ASSETS["APK + SHA-256"]
    PROMOTE["Confirmă publicarea"]
    INPUT -->|compară| ID
    ID -->|diferă| STOP
    ID -->|coincide| STATE
    STATE -->|da| REUSE
    STATE -->|nu| DRAFT
    DRAFT -->|completează| ASSETS
    ASSETS -->|admite| PROMOTE
```

<details>
<summary><strong>Legendă — Ce se repetă și ce se păstrează</strong></summary>

- **Identitate** — comanda revalidează cele șapte porți și commitul calificat prezent în `main`. Jurnalul fixează repository-ul, tagul, commitul și hash-urile, iar un ID sau un asset diferit oprește încercarea.
- **Valorile recipiselor** — evaluarea curentă trebuie să coincidă cu recipisele păstrate. Un număr schimbat sau înlocuit cu text blochează publicarea.
- **Draft** — la creare, salvează ID-ul înainte de cel mult trei citiri pentru confirmare. Dacă draftul rămâne invizibil, păstrează ID-ul și `PUBLICATION-DRAFT-NOT-VISIBLE` pentru diagnostic.
- **ID cunoscut** — o încercare ulterioară cere același ID în inventar. Lipsa lui oprește reluarea înainte de crearea altui draft.
- **Artefacte** — trebuie să corespundă numele, starea, mărimea și SHA-256. Un fișier prezent și exact se reutilizează, iar un conflict refuză continuarea.
- **Ediție publicată** — reconcilierea poate reutiliza o ediție mai veche prin citiri. Dovada distribuției cere separat ca ediția verificată să fie `latest`.

</details>

Inventarul include toate paginile, iar ordinea compară numeric tagurile stabile `vMAJOR.MINOR.PATCH`. Un format stabil necunoscut oprește încercarea, iar `PUBLICATION-NEWER-STABLE` blochează scrierile unui draft depășit. [Implementare și mock-uri](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleasePublicationResumeTest.java)

Rularea publică scrie recipisele separate de descărcare și Extent în `publication-resume/distribution`. O descărcare întreruptă poate fi reluată din același jurnal de publicare.

### Rezervarea canalului de promovare

Rezervarea Git coordonează operatorii care folosesc același canal, inclusiv atunci când au jurnale diferite. După obținerea ei, operatorul recitește autoritatea deciziei înainte de PATCH.

```mermaid
flowchart LR
    accTitle: Promovarea sub rezervare și răspunsul incert
    accDescr: Canalul ocupat refuză promovarea. Cu rezervare, o verificare finală precedă PATCH; confirmarea inventarului eliberează tokenul, iar un rezultat incert îl păstrează.
    START["Draft verificat"] -->|cere| LEASE{"Canal liber?"}
    LEASE -->|nu| STOP["Refuză PATCH"]
    LEASE -->|da| CHECK{"Mai cere promovare?"}
    CHECK -->|nu| RELEASE["Eliberează rezervarea"]
    CHECK -->|da| PATCH["Trimite PATCH"]
    PATCH -->|recitește starea| CONFIRM{"Publicare confirmată?"}
    CONFIRM -->|da| RELEASE
    CONFIRM -->|nu| KEEP["Păstrează rezervarea"]
```

<details>
<summary><strong>Legendă — Ce decide soarta rezervării</strong></summary>

- **Canal** — un SHA unic identifică proprietarul referinței `refs/tags/atf-rentz-promotion-lock`. Un canal ocupat raportează `PUBLICATION-CHANNEL-IN-USE` fără cerere PATCH.
- **Recitire** — sub rezervare se verifică din nou sursa, inventarul, artefactele și ordinea versiunilor. Un draft devenit deja public sau o oprire înainte de PATCH eliberează rezervarea proprietarului.
- **Incertitudine** — răspunsul la PATCH poate fi pierdut ori inventarul poate rămâne neconfirmat. Rezervarea rămâne până la reconcilierea stării remote și a SHA-ului proprietarului.

</details>

Pentru recuperare, confirmă oprirea proprietarului anterior și confruntă rezultatul PATCH cu starea GitHub.

1. Citiți SHA-ul curent și confruntați-l cu dovada operației.
2. Ștergeți referința condiționat folosind SHA-ul confirmat.
3. Reluați verificarea versiunii din jurnalul propriu.

<details>
<summary><strong>Eliberează rezervarea pentru SHA-ul confirmat</strong></summary>

```powershell
$ref = 'refs/tags/atf-rentz-promotion-lock'
git ls-remote --refs $channel $ref
git push "--force-with-lease=${ref}:$ownerSha" $channel ":${ref}"
```

</details>

`$channel` este URL-ul Git al canalului de distribuție, iar `$ownerSha` este SHA-ul confirmat pentru operația închisă. [Condiția Git pentru actualizarea referinței](https://git-scm.com/docs/git-push) · [Probe de coordonare](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleasePromotionCoordinationTest.java)

### Calificarea permisiunilor pe GitHub

Folosiți un repository privat de test fără ediții și trei conturi GitHub distincte. Două conturi au drept de citire și scriere, iar al treilea poate citi. Alegeți explicit canalul de test și furnizați credențialele în mediul procesului, prin mecanismul local de secrete.

| Variabilă | Identitatea verificată |
|---|---|
| `RENTZ_PROMOTION_WRITER_A` | Primul cont cu citire și scriere |
| `RENTZ_PROMOTION_WRITER_B` | Al doilea cont cu citire și scriere |
| `RENTZ_PROMOTION_READER` | Contul cu citire |

<details>
<summary><strong>Califică permisiunile în repository-ul de test</strong></summary>

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'channel permissions' `
  -ComponentRun $components -RunRoot $attempt -PromotionTestRepository $testRepository
```

</details>

- **Identitate.** API-ul confirmă ID-uri de utilizator distincte și același ID de repository privat. Comenzile Git folosesc credențiala rolului curent, limitată la URL-ul de test.
- **Drepturi.** Cititorul primește refuz de la serviciul Git de scriere și rezervarea rămâne liberă. Operatorii o obțin pe rând, iar un SHA străin păstrează rezervarea curentă.
- **Dovadă.** `promotion-channel.json` identifică sursa și amprenta raportului Extent. O rulare incompletă rămâne `BLOCKED`. Certificarea APK-ului are porțile din [ordinea calificării Android](#ordinea-calificării-android-curente).

[Controalele offline ale probei](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java) · [Identități în API-ul GitHub](https://docs.github.com/en/rest/users/users) · [Permisiuni de repository](https://docs.github.com/en/rest/repos/repos#get-a-repository)

### Linkurile din README

README-ul principal introduce jocul și arhitectura ATF. După publicare, secțiunea **Jocul** conține exact două legături: APK-ul calificat, apoi jocul online. Catalogul și ghidul livrării rămân în secțiunile de documentație.

| Stare | Legături în ordine |
|---|---|
| `DRAFT` | Dosarul ediției |
| `PREPARED` | Dosarul ediției, APK-ul local |
| `PUBLISHED`, acces restricționat | APK-ul direct verificat, jocul online |
| `PUBLISHED`, acces public | APK-ul GitHub direct verificat, jocul online |

Catalogul verifică unicitatea secțiunii, ordinea și adresele. Verificatorul post-publicare cere aceeași formă în README-ul remote. Condițiile de acces, compatibilitatea Android și dovezile ediției se citesc în documentele de distribuție și în dosarul ediției.

Testele verifică README-ul activ față de catalogul curent. Indisponibilitatea are fixture separat, validat pozitiv înaintea mutărilor negative; publicarea unei ediții nu anulează controalele pentru canalul dispărut.

### Distribuție cu autentificare

Distribuiți candidatul numai după calificarea RAG locală și verificarea semnăturii. Folosiți un canal cu acces restricționat la conturile permise. Un prerelease GitHub dintr-un repository public are aceeași vizibilitate publică a artefactelor.

- Confirmați prin API că repository-ul GitHub al artefactelor este privat înainte de upload. Un repository privat separat, al aceluiași proprietar, permite păstrarea accesului existent la surse. Tagul din ambele repository-uri identifică același commit calificat.
- Verificați permisiunile și descărcați APK-ul și fișierul SHA-256 din GitHub Releases cu un cont autorizat. Confruntați dimensiunea, digestul și numele fișierului cu binarul calificat. Păstrați dovada în dosarul extern, fără acreditări sau URL-uri temporare.
- Registrul `artifacts/restricted-<versiune>.json` leagă release-ul și asset-ul privat de manifestul ediției active. Catalogul refuză o a doua rută de descărcare în README.
- După push, folosiți `verify-release-readme.ps1 -Restricted` cu raportul RAG local calificat și proba de descărcare autentificată. `run-release-rag.ps1 -PublicationEvidence <dovezi> -RestrictedPublication` transmite și rapoartele din rulările calificate.
- `retirement.extentEvidence` păstrează calea, lungimea, SHA-256 și commitul fiecărui Extent verificat. Un fișier lipsă, modificat sau atribuit altei surse blochează retragerea. Verificarea descărcării are verdict propriu.

### APK de test

Varianta `ui-sanity` are pachet și artefact separat pentru acceptanța Android. Secțiunea **Jocul** păstrează linkul ediției de produs calificate până la publicarea succesorului. Poarta `release-build` confruntă `versionName` din APK-ul semnat cu versiunea numerică din catalog și cere numele exact `RentzLab-<versiune>.apk`.

APK-ul de produs și APK-ul de test au același commit, cu pachete, semnături și hash-uri distincte. Rularea nativă califică varianta și profilul înregistrate. Acceptanța descărcării compară produsul de pe GitHub cu APK-ul semnat local.

### Proba Android a APK-ului livrat

- Identificați APK-ul folosit de fiecare probă nativă. Dacă măsurătorile folosesc un APK de test, notați-i hash-ul separat.
- Pentru acceptanța binarului livrat, instalați APK-ul semnat cu hash-ul din manifest și verificați identitatea instalată.
- Executați o probă scurtă de pornire și reluare. La upgrade, comparați salvarea înainte și după instalare pornind din versiunea publicată anterior.

## Acceptanța live a descărcării

Din rădăcina proiectului, după publicare, cu JDK 21 și descriptorul componentelor trecute:

<details>
<summary><strong>Verifică descărcarea publică a APK-ului</strong></summary>

```powershell
$runtime = Get-Content -Raw (Join-Path $componentRun 'native-runtime.json') | ConvertFrom-Json
& java -cp $runtime.classpath atf.rentz.distribution.ReleaseDownloadAcceptance (Get-Location).Path $newExternalDirectory
```

</details>

- Tokenul se citește din `GH_TOKEN` sau `GITHUB_TOKEN`; nu se transmite ca argument și nu intră în rapoarte.
- Intrarea cere starea PUBLISHED și identitatea curentă verificată; produce șase comparații efective și diagnostic FAIL la eroare, fără fallback la o versiune anterioară.
- Componentele offline califică separat oracolul comparațiilor, metadata și transportul loopback. Raportul live rămâne distinct de navigarea browserului și de instalarea Android.

## Corpuri complete în dosarul de audit

- Raportul de livrare configurează explicit `new ReportingSettings(240, ReportingSettings.DISABLE_BODY_DISPLAY_LIMIT)`: bugetul aserțiunii rămâne separat de păstrarea integrală a corpului. Setarea implicită a corpului este un preview de 100 de caractere, nu o arhivă recuperabilă prin expandare.
- Deschideți efectiv scenariul, faza și fiecare disclosure de corp în browserul offline; verificați ultima aserțiune și textul integral al dovezii. Nu considerați prezența unui titlu sau a prefixului JSON drept audit complet.
- Dacă prezentarea a trunchiat o probă capturată, regenerați numai HTML-ul din aceleași intrări, păstrând verdictul și durata execuției originale. Fără replay implicit sau nou rezultat JUnit dedus.
