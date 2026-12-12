# Matricea de testare Rentz

## Pe scurt

Folosește matricea pentru a alege runnerul potrivit graniței modificate și pentru a găsi dovada pe care o verifici după rulare.

[Niveluri de testare](#module-level-matrix) · [Runnere și dovezi](#runners-and-evidence) · [LangGraph](#langgraph-review) · [Guvernanța documentației](#documentation-governance)

<a id="module-level-matrix"></a>

## Matrice detaliată modul × nivel de testare

| Modul | U | C | I | E2E |
| --- | :---: | :---: | :---: | :---: |
| [game-core](../../../rentz-lab-app/game-core/README.md) | M / G | M / G | — | — |
| [atf-tests](../../../atf-tests/README.md) | M | M | M | — |
| [Android](../../../rentz-lab-app/app/README.md) | — | G | — | A |
| [Web](../../../atf-ui-browser/README.md) | — | W | W | B |

U înseamnă unitar, C componentă, I integrare, iar E2E desemnează parcursul complet. Linia lungă marchează un nivel fără traseu separat. Codurile sunt explicate la [runnere și dovezi](#runners-and-evidence).

<details>
<summary><strong>Ce verifică fiecare modul</strong></summary>

- **game-core.** Testele unitare verifică izolat profilurile de punctaj, seed-urile distribuției, detaliile decontării și refacerea registrului public. Componentele exercită mutări, tranziții legale și punctaje confirmate. Maven și Gradle descoperă ambele niveluri.
- **atf-tests.** Verificări izolate, contractele regulilor și adaptoarelor, arena offline, reconcilierea dovezilor și guvernanță.
- **Android.** Sesiune, jurnal și proiecții UI pe gazdă. Gesturi, geometrie, punctaj și repornire pe APK-ul instalat.
- **Web.** Adaptorul și jurnalul comun pe JVM, motorul compilat și adaptorul prin Node, apoi un parcurs într-un browser real.

</details>


`game-core` declară niveluri de unitate și de componentă, iar aplicația Android declară un nivel de componentă. Verificările JVM pe gazdă se clasifică după ce exercită, inclusiv atunci când taskul Gradle se numește `testDebugUnitTest`. Web `W` folosește motorul compilat real pentru integrare și un mediu controlat pentru componente. [Strategia de testare](ATF_TestingStrategy.md) · [Inventarul surselor](../../../config/java-source-layout.json)

<a id="runners-and-evidence"></a>

## Runnere și dovezi

| Runner | Dovezi |
| --- | --- |
| **M** · [Maven](../../../pom.xml) | XML Surefire. Pentru o colecție declarată, citește și recipisa și raportul Extent. |
| **G** · [Gradle](../../../rentz-lab-app/settings.gradle) | XML JVM al motorului sau al aplicației. Taskul aplicației folosește SDK-ul Android pe gazdă. |
| **W** · [Build Web](../../../atf-ui-browser/README.md#compilare-și-verificări-locale) | Codul de ieșire JVM sau Node și cazurile afișate de runnerul ales. |
| **A** · [Android](../adapters/ATF_Android.md) | Identitatea APK-ului, recipisa rulării pe dispozitiv, capturile originale și comparațiile. |
| **B** · [Browser](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) | Identitatea buildului sau a paginii, observațiile și capturile originale din parcursul în browser. |

Taskurile Gradle sunt `:game-core:test` pentru motor și `:app:testDebugUnitTest` pentru aplicație. [Impactul și recipisele Quick CI](ATF_Qualification.md#quick-jvm-impact)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Alegerea runnerului după ce poate observa
    accDescr: Alege verificarea pe host, Android sau browser după frontiera schimbată. Păstrează identitatea și observațiile originale pentru fiecare runner selectat.
    CHANGE["Comportament modificat"]
    NEED{"Ce frontieră îl poate observa?"}
    HOST["Runnere pe host · M / G / W"]
    ANDROID["Android instalat · A"]
    WEB["Traseu în browser · B"]
    PROOF["Identitatea rulării și dovezi originale"]
    CHANGE -->|identifică frontiera| NEED
    NEED -->|izolează comportamentul| HOST
    NEED -->|cere dispozitiv| ANDROID
    NEED -->|cere browser| WEB
    HOST -->|păstrează rezultatul| PROOF
    ANDROID -->|păstrează captura| PROOF
    WEB -->|păstrează observațiile| PROOF
```

<details>
<summary><strong>Legendă — Alege dovada pentru granița modificată</strong></summary>

- Pentru rezultate deterministe, pornește cu cel mai restrâns runner care poate observa efectul. Pentru atingere, randare reală sau repornire, folosește platforma corespunzătoare.
- Un rezultat țintit acoperă cazurile selectate. O livrare se bazează pe toate porțile de calificare care i se aplică.

</details>

Găsești selecțiile exacte de metode în [harta testelor executabile](ATF_ExecutableTests.md). Folosește [registrul colecțiilor](../../../config/test-collections.json) pentru `regression` sau `infrastructure` și [ghidul de calificare](ATF_Qualification.md) pentru interpretarea recipiselor.

<a id="langgraph-review"></a>

## Pilotul LangGraph pentru revizuirea dovezilor

Pilotul verifică recipisa Gradle din buildul semnat și XML-urile originale după calificarea RAG. Checkpoint-ul înregistrează candidatul și fișierele care coincid, lipsesc sau diferă. [Pornește și reia pilotul](ATF_Qualification.md#langgraph-evidence-review)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
stateDiagram-v2
    direction LR
    accTitle: Revizuire propusă pentru originale conforme, lipsă sau diferite
    accDescr: Revizuirea propusă fixează recipisa finală. Așteaptă originalele lipsă, se blochează la o amprentă diferită și prezintă operatorului dovezile verificate.
    state "Recipisă finală" as RECEIPT
    state "Verifică amprente" as CHECK
    state "Cere originalul lipsă" as WAIT
    state "Înregistrează diferența" as BLOCK
    state "Propune următorul pas" as ADVICE
    state "Decizia operatorului" as OPERATOR
    RECEIPT --> CHECK: fixează identitatea rulării
    CHECK --> WAIT: original lipsă
    WAIT --> CHECK: aceeași rulare
    CHECK --> BLOCK: amprentă diferită
    CHECK --> ADVICE: originale conforme
    ADVICE --> OPERATOR: consemnează decizia
```

<details>
<summary><strong>Legendă — De la rulare la recomandare</strong></summary>

- **Rulare.** Pornește de la commit, colecție și ID-ul rulării.
- **Probe.** Consemnează fișierele originale prezente și amprentele lor.
- **Pas următor.** Operatorul poate consulta logurile, localiza originalele sau consulta RAG cu dovezile confirmate.

</details>

<a id="documentation-governance"></a>

## Guvernanța documentației

| Control | Ce verifici |
| --- | --- |
| [Nivelurile din surse](../../../atf-tests/src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) | Fiecare clasă JVM executabilă declară un singur nivel permis de build. Compară inventarul înainte să modifici un marcaj din matrice. |
| [Selecțiile documentate](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) | Harta executabilă identifică metode JUnit reale și selectează cazul pozitiv și perechea sa negativă. |
| [Afirmațiile despre fluxul nativ](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) | Parcursul documentat de livrare corespunde numărului de mâini și primului contract din configurație. |
| [Validatorii documentației](../../../config/documentation-validators.json) | Consultă verificările declarate pentru structură, text, diagrame, legături și căile artefactelor. |
| [Paritatea edițiilor](../../../atf-tests/tools/documentation-editions.mjs) | Compară cele două revizii Git pentru inventarul ghidurilor, nivelurile titlurilor, comenzi, destinațiile legăturilor și topologia Mermaid. Revizuiește împreună traducerile și celulele tabelelor. |

Când se schimbă un rând, verifică responsabilul și selecția executabilă, precizează observația așteptată și trimite la dovada originală. Păstrează o întrebare per diagramă, titluri și descrieri accesibile și o legendă pliabilă imediat sub fiecare diagramă. Folosește legături relative stabile și rulează verificările offline de documentație. [Standardul documentației](ATF_Documentation.md)
