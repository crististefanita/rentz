# Matricea de testare Rentz

## Pe scurt

Folosește matricea pentru a alege runnerul potrivit graniței modificate și pentru a găsi dovada pe care o verifici după rulare.

[Niveluri de testare](#module-level-matrix) · [Runnere și dovezi](#runners-and-evidence) · [Propunerea de revizuire LangGraph](#langgraph-review) · [Guvernanța documentației](#documentation-governance)

<a id="module-level-matrix"></a>

## Matrice detaliată modul × nivel de testare

| Modul sau suprafață de testare | Unitar | Componentă | Integrare | E2E | Granița verificată |
| --- | :---: | :---: | :---: | :---: | --- |
| [game-core](../rentz-lab-app/game-core/README.md) | — | M / G | — | — | Reguli, mutări legale și punctaj confirmat prin API-ul motorului. Maven și Gradle descoperă aceleași surse de componentă. |
| [atf-tests](README.md) | M | M | M | — | Verificări izolate, contractele regulilor și adaptoarelor, arena offline, reconcilierea dovezilor și guvernanță. |
| [Aplicația Android](../rentz-lab-app/app/README.md) | — | G | — | A | Sesiune, jurnal și proiecții UI pe gazdă. Gesturi, geometrie, punctaj și repornire pe APK-ul instalat. |
| [Adaptorul Web și Pages](../atf-ui-browser/README.md) | — | W | W | B | Adaptorul și jurnalul comun pe JVM, motorul compilat și adaptorul prin Node, apoi un parcurs într-un browser real. |

Codul runnerului indică o cale de verificare. `—` arată că rândul nu are o cale separată la nivelul respectiv. Celulele descriu verificări executabile, independent de cazurile selectate într-o anumită colecție.

Atât `game-core`, cât și aplicația Android declară niveluri de componentă specifice buildului. Verificările JVM pe gazdă se clasifică după ce exercită, inclusiv atunci când taskul Gradle se numește `testDebugUnitTest`. Web `W` folosește motorul compilat real pentru integrare și un mediu controlat pentru componente. [Strategia de testare](../docs/rentz/verification/ATF_TestingStrategy.md) · [Inventarul surselor](../config/java-source-layout.json)

<a id="runners-and-evidence"></a>

## Runnere și dovezi

| Cod | Punct de intrare | Dovadă originală de verificat |
| :---: | --- | --- |
| M | [Reactorul Maven](../pom.xml) | XML Surefire. Pentru o colecție declarată, consultă și recipisa de execuție și raportul Extent. |
| G | [Modulele Gradle](../rentz-lab-app/settings.gradle) | XML Gradle din `:game-core:test` sau `:app:testDebugUnitTest`. Taskul aplicației necesită SDK-ul Android și rulează fără dispozitiv. |
| W | [Buildul și componentele Web](../atf-ui-browser/README.md#compilare-și-verificări-locale) | Ieșirea și codul de terminare al selecției JVM sau Node. Verifică scenariile raportate de runnerul ales. |
| A | [Acceptanța Android](../docs/rentz/adapters/ATF_Android.md) | Identitatea APK-ului, recipisa rulării pe dispozitiv, capturile originale și comparațiile. |
| B | [Acceptanța în browser](../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) | Identitatea buildului sau a paginii, observațiile și capturile originale din parcursul în browser. |

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Alege dovada pentru granița modificată
    accDescr: O schimbare conduce la o rulare țintită. Adaugă o probă pe platformă dacă riscul depinde de dispozitiv sau de browser.
    CHANGE["Comportament modificat"] -->|identifică| LEVEL{"Unde se poate observa?"}
    LEVEL -->|contract pe gazdă| HOST["M / G / W"]
    LEVEL -->|comportament pe platformă| PLATFORM["A / B"]
    HOST -->|înregistrează| PROOF["Rezultat original"]
    PLATFORM -->|înregistrează| PROOF
```

<details>
<summary><strong>Legendă — Alege dovada pentru granița modificată</strong></summary>

- Pentru rezultate deterministe, pornește cu cel mai restrâns runner care poate observa efectul. Pentru atingere, randare reală sau repornire, folosește platforma corespunzătoare.
- Un rezultat țintit acoperă cazurile selectate. O livrare se bazează pe toate porțile de calificare care i se aplică.

</details>

Găsești selecțiile exacte de metode în [harta testelor executabile](../docs/rentz/verification/ATF_ExecutableTests.md). Folosește [registrul colecțiilor](../config/test-collections.json) pentru `regression` sau `infrastructure` și [ghidul de calificare](../docs/rentz/verification/ATF_Qualification.md) pentru interpretarea recipiselor.

<a id="langgraph-review"></a>

## Propunere LangGraph pentru revizuirea dovezilor

Fluxul consultativ propus începe după o rulare eșuată sau întreruptă. PowerShell execută testele, iar RAG decide calificarea. [Contractul de reluare](../docs/rentz/verification/ATF_Qualification.md#recovering-qualification)

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Revizuirea propusă a unei rulări salvate
    accDescr: Compară identitatea salvată cu dovezile de pe disc, apoi sugerează pasul operatorului susținut de dovezi.
    START["Rulare salvată"] -->|verifică| ID{"Identitatea dovezilor?"}
    ID -->|nepotrivire| FIND["Găsește originalul"]
    ID -->|lipsește recipisa finală| RETRY["Consultă jurnalele"]
    ID -->|amprentele coincid| RAG["Verifică prin RAG"]
```

<details>
<summary><strong>Legendă — Revizuirea propusă a unei rulări salvate</strong></summary>

- Checkpointul ar păstra commitul, ID-ul rulării și amprentele recipisei și rapoartelor originale. Operatorul ar rezolva nepotrivirile sau ar examina rezultatele parțiale înainte de o nouă rulare.
- Propunerea ar înregistra acțiunea sugerată, dovezile citate și răspunsul operatorului.

</details>

<a id="documentation-governance"></a>

## Guvernanța documentației

| Control | Ce verifici |
| --- | --- |
| [Nivelurile din surse](src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) | Fiecare clasă JVM executabilă declară un singur nivel permis de build. Compară inventarul înainte să modifici un marcaj din matrice. |
| [Selecțiile documentate](src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) | Harta executabilă identifică metode JUnit reale și selectează cazul pozitiv și perechea sa negativă. |
| [Afirmațiile despre fluxul nativ](src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) | Parcursul documentat de livrare corespunde numărului de mâini și primului contract din configurație. |
| [Validatorii documentației](../config/documentation-validators.json) | Consultă verificările declarate pentru structură, text, diagrame, legături și căile artefactelor. |
| [Paritatea edițiilor](tools/documentation-editions.mjs) | Compară cele două revizii Git pentru inventarul ghidurilor, nivelurile titlurilor, comenzi, destinațiile legăturilor și topologia Mermaid. Revizuiește împreună traducerile și celulele tabelelor. |

Când se schimbă un rând, verifică responsabilul și selecția executabilă, precizează observația așteptată și trimite la dovada originală. Păstrează o întrebare per diagramă, titluri și descrieri accesibile și o legendă pliabilă imediat sub fiecare diagramă. Folosește legături relative stabile și rulează verificările offline de documentație. [Standardul documentației](../docs/rentz/verification/ATF_Documentation.md)
