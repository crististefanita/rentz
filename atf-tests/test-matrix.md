# Matricea de testare Rentz

## Pe scurt

Folosește matricea pentru a alege runnerul potrivit graniței modificate și pentru a găsi dovada pe care o verifici după rulare.

[Niveluri de testare](#module-level-matrix) · [Runnere și dovezi](#runners-and-evidence) · [Propunerea de revizuire LangGraph](#langgraph-review) · [Guvernanța documentației](#documentation-governance)

<a id="module-level-matrix"></a>

## Matrice detaliată modul × nivel de testare

| Modul | Unitar | Comp | Int | E2E |
| --- | :---: | :---: | :---: | :---: |
| [game-core](../rentz-lab-app/game-core/README.md) | — | M / G | — | — |
| [atf-tests](README.md) | M | M | M | — |
| [Android](../rentz-lab-app/app/README.md) | — | G | — | A |
| [Web](../atf-ui-browser/README.md) | — | W | W | B |

Comp înseamnă componentă, Int înseamnă integrare, iar E2E desemnează parcursul complet. Linia lungă marchează un nivel fără traseu separat. Codurile sunt explicate la [runnere și dovezi](#runners-and-evidence).

<details>
<summary><strong>Ce verifică fiecare modul</strong></summary>

- **game-core.** Reguli, mutări legale și punctaje confirmate prin motor. Maven și Gradle descoperă aceleași surse de componentă.
- **atf-tests.** Verificări izolate, contractele regulilor și adaptoarelor, arena offline, reconcilierea dovezilor și guvernanță.
- **Android.** Sesiune, jurnal și proiecții UI pe gazdă. Gesturi, geometrie, punctaj și repornire pe APK-ul instalat.
- **Web.** Adaptorul și jurnalul comun pe JVM, motorul compilat și adaptorul prin Node, apoi un parcurs într-un browser real.

</details>


Atât `game-core`, cât și aplicația Android declară niveluri de componentă specifice buildului. Verificările JVM pe gazdă se clasifică după ce exercită, inclusiv atunci când taskul Gradle se numește `testDebugUnitTest`. Web `W` folosește motorul compilat real pentru integrare și un mediu controlat pentru componente. [Strategia de testare](../docs/rentz/verification/ATF_TestingStrategy.md) · [Inventarul surselor](../config/java-source-layout.json)

<a id="runners-and-evidence"></a>

## Runnere și dovezi

| Runner | Dovezi |
| --- | --- |
| **M** · [Maven](../pom.xml) | XML Surefire. Pentru o colecție declarată, citește și recipisa și raportul Extent. |
| **G** · [Gradle](../rentz-lab-app/settings.gradle) | XML Gradle din `:game-core:test` sau `:app:testDebugUnitTest`. Taskul aplicației necesită SDK-ul Android și rulează fără dispozitiv. |
| **W** · [Build Web](../atf-ui-browser/README.md#compilare-și-verificări-locale) | Codul de ieșire JVM sau Node și cazurile afișate de runnerul ales. |
| **A** · [Android](../docs/rentz/adapters/ATF_Android.md) | Identitatea APK-ului, recipisa rulării pe dispozitiv, capturile originale și comparațiile. |
| **B** · [Browser](../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) | Identitatea buildului sau a paginii, observațiile și capturile originale din parcursul în browser. |

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Alege dovada pentru granița modificată
    accDescr: O schimbare conduce la o rulare țintită. Adaugă o probă pe platformă dacă riscul depinde de dispozitiv sau de browser.
    NEED{"Cere platforma?"}
    NEED -->|se poate izola| HOST["M / G / W"]
    NEED -->|cere rulare reală| PLATFORM["A / B"]
```

<details>
<summary><strong>Legendă — Alege dovada pentru granița modificată</strong></summary>

- Pentru rezultate deterministe, pornește cu cel mai restrâns runner care poate observa efectul. Pentru atingere, randare reală sau repornire, folosește platforma corespunzătoare.
- Un rezultat țintit acoperă cazurile selectate. O livrare se bazează pe toate porțile de calificare care i se aplică.

</details>

Găsești selecțiile exacte de metode în [harta testelor executabile](../docs/rentz/verification/ATF_ExecutableTests.md). Folosește [registrul colecțiilor](../config/test-collections.json) pentru `regression` sau `infrastructure` și [ghidul de calificare](../docs/rentz/verification/ATF_Qualification.md) pentru interpretarea recipiselor.

<a id="langgraph-review"></a>

## Propunere LangGraph pentru revizuirea dovezilor

Fluxul consultativ propus începe după o rulare eșuată sau întreruptă. PowerShell execută testele, iar RAG decide calificarea. [Contractul de reluare](../docs/rentz/verification/ATF_Qualification.md#langgraph-evidence-review)

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: De la rulare la recomandare
    accDescr: Revizuirea propusă leagă rularea de dovezile verificabile și consemnează o recomandare pentru operator.
    RUN["Rulare"] -->|leagă| EVIDENCE["Probe"]
    EVIDENCE -->|susține| ACTION["Pas următor"]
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
| [Nivelurile din surse](src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) | Fiecare clasă JVM executabilă declară un singur nivel permis de build. Compară inventarul înainte să modifici un marcaj din matrice. |
| [Selecțiile documentate](src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) | Harta executabilă identifică metode JUnit reale și selectează cazul pozitiv și perechea sa negativă. |
| [Afirmațiile despre fluxul nativ](src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) | Parcursul documentat de livrare corespunde numărului de mâini și primului contract din configurație. |
| [Validatorii documentației](../config/documentation-validators.json) | Consultă verificările declarate pentru structură, text, diagrame, legături și căile artefactelor. |
| [Paritatea edițiilor](tools/documentation-editions.mjs) | Compară cele două revizii Git pentru inventarul ghidurilor, nivelurile titlurilor, comenzi, destinațiile legăturilor și topologia Mermaid. Revizuiește împreună traducerile și celulele tabelelor. |

Când se schimbă un rând, verifică responsabilul și selecția executabilă, precizează observația așteptată și trimite la dovada originală. Păstrează o întrebare per diagramă, titluri și descrieri accesibile și o legendă pliabilă imediat sub fiecare diagramă. Folosește legături relative stabile și rulează verificările offline de documentație. [Standardul documentației](../docs/rentz/verification/ATF_Documentation.md)
