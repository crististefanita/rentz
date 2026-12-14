# Guvernanța comună în Rentz

## Pe scurt

Rentz consumă biblioteca comună de guvernanță în format binar. Mecanismele comune inspectează dovezile; politicile locale stabilesc ce trebuie să demonstreze Rentz. Testele JUnit originale rămân autoritatea acceptanței.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Cum devin controalele comune dovezi Rentz
    accDescr: Politica locală stabilește domeniul, iar Governance Kit furnizează controalele. Poarta JUnit locală consemnează verdictul original și constatările.
    POLICY["Politica Rentz"]
    KIT["Governance Kit comun"]
    GATE["Poarta JUnit locală"]
    ORIGINAL["Verdict JUnit original"]
    FINDINGS["Constatări pe fișier și regulă"]
    REPORT["Raport publicat"]
    POLICY -->|definește domeniul| GATE
    KIT -->|furnizează controalele| GATE
    GATE -->|înregistrează execuția| ORIGINAL
    GATE -->|raportează abaterile| FINDINGS
    ORIGINAL -->|fundamentează| REPORT
```

<details>
<summary><strong>Legendă — Responsabilități și dovezi</strong></summary>

- **Politica locală** definește rădăcinile surselor, variantele de build, numele nivelurilor și proprietarii documentelor.
- **JAR-ul de guvernanță** deține admiterea canonică, parsarea sintactică, verificările documentelor și ale distribuției fizice.
- **Poarta JUnit** își păstrează identitatea testului și controalele adverse originale. Trecerea producătorului nu înlocuiește acceptanța consumatorului.
- **Dovezile** înregistrează cazurile executate. Prezentarea HTML nu transformă un caz neexecutat în succes.

- Poarta trimite fișierele selectate către Kit și consemnează verdictul original. Kitul returnează constatările pentru intrările respinse.

</details>

## Reutilizare și responsabilitate locală

| Domeniu | Mecanism comun | Responsabilitate Rentz |
|---|---|---|
| Documentație | Structură, proză, stil, diagrame, legături și portabilitate | Inventarul documentelor active, titluri de orientare și teste native ale proprietarilor |
| Calitatea surselor Java | Rădăcini canonice, fapte sintactice, pachete și coeziune | Build-uri Maven/Android/browser declarate, dependențe interzise și compatibilitate Android |
| Descoperirea testelor | Admiterea compilatorului și extragerea selectorilor literali | Semantica suprascrierilor moștenite, baze externe revizuite și niveluri de platformă |
| Livrarea bibliotecilor | Hash-uri ale perechilor, coordonate și POM încorporat exact | Distribuții acceptate, namespace marker, inventar plat și schema provenienței |
| Rapoarte | JAR-ul Reporting selectat și dovezile JUnit native | Comparații de business, identitatea colecției și autoritatea dovezii originale |

<a id="typed-jupiter-inheritance"></a>

Rezolvarea tipizată acoperă metodele implicite, suprascrierile generice, vizibilitatea și adnotările moștenite în suite imbricate. Adaptorul Rentz leagă adnotările proprii și compară selecția cu Jupiter. [Rezolvarea metodelor](../../atf-tests/src/main/java/atf/rentz/discovery/JavaMethodInheritance.java) · [Oracolul Jupiter](../../atf-tests/src/test/java/atf/rentz/governance/source/InheritedTestInventoryTest.java)

## Verificări native și indicații la eșec

<a id="command-disclosure-controls"></a>

Pentru exemplele de comenzi, adaptorul Rentz combină `ReadabilityRules.inspect` pentru blocurile shell și rezumate cu `MarkdownChecks.disclosures` pentru structura secțiunilor pliate. [Adaptor](../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationGovernanceSupport.java) · [Controale](../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationControlsTest.java)

| Poartă | Exemplu refuzat | Reparație |
|---|---|---|
| `LibraryAdoptionTest` | Un JAR cu hash recalculat încorporează alt POM | Restabiliți perechea JAR/POM calificată exactă |
| `TestLayerGovernanceTest` | Markeri ambigui ori ciclici, rădăcini evadate ori goale | Reparați declarația sau politica explicită a surselor |
| `SourceLayoutTest` | Motor de documentație copiat sau pachet greșit | Delegați bibliotecii comune; restabiliți proprietarul fizic al pachetului |
| `DocumentationControlsTest` | Ancoră eliminată sau legendă fără explicații | Reparați proprietarul referit și păstrați o legendă explicativă |

Eșecurile păstrează ID-uri stabile de regulă și indicații de fișier/linie unde sunt disponibile. Nu reparați un eșec eliminând oracolul, acceptând un inventar gol ori regenerând proveniența în jurul unor octeți modificați.

Citește împreună codul de diagnostic și intrarea respinsă. Folosește cazul vecin valid pentru a confirma că regula acceptă în continuare o intrare corectă. Păstrează ambele rezultate originale în [dovezile calificării locale](../rentz/verification/ATF_Qualification.md).

## Rapoarte și execuție

Pune comenzile de rulat într-un bloc `<details>` închis implicit. Numește acțiunea în `<summary>` și lasă câte o linie goală înainte și după blocul de cod marcat cu limbajul său, de exemplu `powershell` sau `bash`. Lasă la vedere decizia și legătura către dovadă.

Quick CI verifică exemplele de shell din `docs/governance/` și din ghidurile de livrare și calificare prin `DocumentationStyleGovernanceTest`. [Căutarea unui control](ATF_Test_Changes_Baseline.md#control-lookup) arată formatul.

Extent provine din aceeași distribuție Reporting folosită de producător. Rentz adaugă narațiunea scenariilor și comparațiile auditabile prin adaptorul local de publicare. Inventarul surselor, XML-ul nativ și recipisele colecției rămân dovezi separate.

<details>
<summary><strong>Rulați verificările Maven țintite</strong></summary>

Din rădăcina proiectului, cu JDK 21 și perechile fizice selectate prezente:

```powershell
mvn -B -ntp -pl atf-tests -am '-Dtest=LibraryAdoptionTest,SourceLayout*Test,TestLayerGovernanceTest,TestSourceInventoryTest,InheritedTestInventoryTest,Documentation*Test,DynamicPathDocumentationArchitectureTest,ReportNarrativeGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

Comanda rulează teste existente de componentă și guvernanță. Nu execută acceptanța Android ori E2E în browser.

</details>

Consultați [ghidul consumatorului](../../lib/README.Governance.md), [politica nativă a surselor](../../config/java-source-layout.json), [asocierile regulilor de documentație](../../config/documentation-validators.json) și [contractul Reporting](../../lib/README.Reporting.md).
