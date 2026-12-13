# Feedback pentru adopția guvernanței comune

## Pe scurt

Revizia înlocuiește mecanismele reutilizabile de calitate cu binarul comun selectat. Politica locală și autoritatea testelor native originale rămân în Rentz. Lucrările fără legătură ale jocului, interfeței și release-ului sunt în afara schimbării.

## Starea acceptanței

| Domeniu | Constatare constructivă | Criteriu de acceptanță |
|---|---|---|
| Documentație | Motoarele locale de stil, proză, diagrame și legături duplicau reguli comune | Testele proprietarilor și controalele negative existente invocă regulile comune cu profile explicite |
| Inventar Java | Descoperirea reparsa aceeași sursă printr-un backend privat de compilator | Admiterea canonică și parsarea comună în lot păstrează oracolul real Jupiter al moștenirii |
| Biblioteci fizice | Verificările locale XML, de hash și arhivă duplicau mecanismele producătorului | Verificarea comună a perechii păstrează toate refuzurile originale de corupere și verifică arhiva încărcată efectiv |
| Puntea originală de surse | Bootstrap-ul bazat numai pe JDK nu poate încărca biblioteca comună adoptată | Compilarea/execuția folosesc perechile GovKit/Core fixate exact și refuză octeții modificați |
| Narațiunea rapoartelor | Textul autorului era parsat în sarcini repetate ale compilatorului | Un lot sintactic comun păstrează limita dovezii localizate și controalele negative/reparate |
| Analiză Android | Gradle decoda XML-ul nativ prin convenții locale | Cititorul comun validează PMD și SpotBugs. Rentz verifică exact clasele debug și de test JVM și deține cele șase reguli PMD |

La integrarea bibliotecii, Rentz a verificat aceeași selecție de guvernanță în ambele ediții.

| Verificare | Engleză | Română |
|---|---:|---:|
| Cazuri native trecute | 94/94 | 94/94 |
| Metode JUnit păstrate din baza ediției | 82/82 | 78/78 |
| Verificări ale punții originale de inventariere | 3/3 | 3/3 |

Puntea a respins modificarea arhivei JAR și a clasei de pornire. Restaurarea octeților originali a restabilit inventarul de 282 intrări.

<details>
<summary><strong>Sursa calificată și dovezile</strong></summary>

În ediția engleză, martorul inițial a semnalat un tip de excepție greșit în testul inventarului. Cele 15 cazuri din selecția afectată au fost reluate după corecție. Recipisa indică sursa și XML-ul fiecărui caz.

Revizia calificată [`841a0189`](https://github.com/crististefanita/rentz/commit/841a01899388bf61a0a4f5fd2340c1b21685c0f7).

SHA-256 al recipisei externe de acceptanță nativă `d2af37ec6789f4e6d1e59dd156766d8ddd4523ca425f664685f917fb9ad3e052`.

</details>

- **Analiza Android** a cuprins 61 de surse de depanare și 39 de test, cu 143 și respectiv 71 de clase compilate. G6 a citit 63 de constatări PMD și 74 SpotBugs pentru intrări executabile identice în ambele ediții.
- **Acoperirea JVM Android** a înregistrat 177 de cazuri trecute și 131 de clase în JaCoCo.
- **Comportamentul jurnalului** a acoperit refuzul unei acțiuni premature, decontarea și reluarea. La integrarea jurnalului, cele două ediții aveau aceleași 287 de intrări de sursă Web și Android.
- **Selecția pentru publicare** include șapte [verificări ale hărții](../rentz/verification/ATF_ExecutableTests.md), 32 de invocări pentru legarea regulilor și verificarea a trei legături din ediția publicată, între cele 134 de cazuri. Harta grupează opt perechi de scenarii JVM, inclusiv refuzul unei mutări ilegale, jocul automat și trecerea la mâna următoare.
- **Legarea regulilor** deleagă sintaxa Java către `JavaSourceParser` din G6 și păstrează regulile Jupiter și JUnit 4 în Rentz. Șase verificări comparative au confirmat diagnosticele, ordinea refuzurilor și recitirea sursei după remediere.

<a id="remaining-reuse-boundary"></a>

## Moștenirea tipizată calificată

| Strat | Responsabilitate |
| --- | --- |
| API Java | Rezolvă identitatea semnăturii, vizibilitatea și prioritatea claselor față de metodele implicite. |
| Adaptor Rentz | Leagă parametrii generici și adnotările de inventarul sursei, inclusiv suitele imbricate. |
| Oracol Jupiter | Compară verdictul real al descoperirii și adnotările pentru metode implicite, moștenire tranzitivă, vizibilitate și compoziție cu <code>@Inherited</code>. |

API-ul este folosit în inventarul Rentz. O mutare ulterioară într-o bibliotecă comună va trece prin același oracol de consum. [API Java](../../atf-tests/src/main/java/atf/rentz/discovery/JavaMethodInheritance.java) · [Cazuri Jupiter](../../atf-tests/src/test/java/atf/rentz/governance/source/InheritedTestInventoryTest.java)

## Comenzi pliate în biblioteca de guvernanță

Rentz combină `ReadabilityRules.inspect` cu `MarkdownChecks.disclosures`. Prima regulă identifică comenzile de shell și verifică eticheta. A doua detectează un `<details>` rămas fără tag de închidere, pe care prima regulă îl acceptă dacă rulează singură.

**Propunere pentru J0.** Oferă o singură verificare pentru comenzile pliate, cu limbaje shell și criterii pentru etichetă configurabile. Astfel, fiecare ATF își poate alege ghidurile și reutiliza aceleași verificări.

- Acceptă comanda într-un bloc complet, cu etichetă care descrie acțiunea.
- Respinge aceeași comandă dacă lipsește `</details>` sau apare `open="false"`.
- Acceptă exemplele vizibile JSON și Mermaid.

Vezi [testele Rentz](../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationControlsTest.java).

## Disciplina dovezilor

- Calificați sursa exactă a consumatorului, octeții bibliotecilor selectate și selectorul nativ complet.
- Păstrați încercările eșuate separat și numărați fiecare identitate finală de test o singură dată.
- Păstrați comenzile, XML-ul brut și logurile diagnostice în workspace-ul extern; înregistrați hash-urile lor în recipisa acceptanței.
- Închideți un criteriu numai după executarea cu succes a cazurilor sale originale negative și reparate.

## Acoperirea lingvistică

[Verificarea edițiilor](../rentz/verification/ATF_Documentation.md) controlează structura și legăturile tehnice ale ghidurilor pereche. [Registrul edițiilor](../../config/documentation-editions.json) declară populația exactă revizuită.

| Responsabil | Starea traducerii |
| --- | --- |
| Feedback de model Rentz | [Registrul regulilor și modelului](ATF_Rentz.md) este disponibil în ambele ediții. Ancorele românești inițiale sunt valabile și în ediția engleză. |
| Feedback Rentz | Mai trebuie completate edițiile EN pentru [calitate](ATF_RentzQuality.md), [interfață](ATF_Rentz_UI_ToDo.md) și [realizări](ATF_Rentz_Achievements_ToDo.md). Criteriile de componentă și native rămân în feedbackul responsabil. |
| Ghidurile bibliotecilor comune | [Responsabilitatea și proveniența bibliotecilor](../governance/Shared_Governance.md) urmăresc materialul comun și producătorul său. |
| Dovezi publicate | Documentele fiecărei ediții păstrează limba și octeții dovezilor publicate. [Retenție](../rentz/delivery/ATF_Retention.md#published-evidence-pair) |
