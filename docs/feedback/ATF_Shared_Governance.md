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
<summary>Sursa calificată și dovezile</summary>

În ediția engleză, martorul inițial a semnalat un tip de excepție greșit în testul inventarului. Cele 15 cazuri din selecția afectată au fost reluate după corecție. Recipisa indică sursa și XML-ul fiecărui caz.

Revizia calificată [`841a0189`](https://github.com/crististefanita/rentz/commit/841a01899388bf61a0a4f5fd2340c1b21685c0f7).

SHA-256 al recipisei externe de acceptanță nativă `d2af37ec6789f4e6d1e59dd156766d8ddd4523ca425f664685f917fb9ad3e052`.

</details>

Gradle a analizat 61 / 39 surse și 143 / 71 clase (Android debug / teste JVM). G6 a citit 63 constatări PMD și 74 SpotBugs. Intrările executabile verificate au aceiași octeți în ambele ediții.

Toate cele 177 de cazuri JVM Android au trecut. Raportul JaCoCo enumeră 131 clase măsurate.

Componentele originale ale jurnalului au verificat refuzul unei acțiuni premature, decontarea și reluarea. La integrarea jurnalului, cele două ediții aveau aceleași 287 de intrări de sursă Web și Android. [Harta testelor executabile](../rentz/ATF_ExecutableTests.md) arată opt perechi de cazuri JVM, inclusiv refuzul unei mutări ilegale, jocul automat și trecerea la mâna următoare. Selecția pentru publicare cuprinde 134 de cazuri pe ediție. Ea include șapte verificări ale hărții, 32 de invocări care verifică legarea regulilor și verificarea celor trei trimiteri din ediția publicată către documentația activă.

Legarea regulilor delegă sintaxa Java către `JavaSourceParser` din G6. În șase verificări comparative, implementarea comună a păstrat diagnosticele originale, ordinea refuzurilor și recitirea sursei după remediere. Rentz păstrează regulile Jupiter și JUnit 4.

## Limita reutilizabilă rămasă

| Prioritate /100 | Maturitate /100 | Pas următor concret |
|---:|---:|---|
| 61 | 78 | Proiectați un API comun tipizat al moștenirii numai după ce poate păstra identitatea suprascrierilor generice, metodele implicite din interfețe, suitele imbricate, compoziția `@Inherited` și oracolul diferențial Jupiter existent. |

Adaptorul actual al ierarhiei păstrează comportamentele. O potrivire simplificată a adnotărilor nu este un înlocuitor acceptabil. [Harta responsabilităților](../governance/Shared_Governance.md) înregistrează mecanismele deja comune și limita de compatibilitate rămasă.

## Disciplina dovezilor

- Calificați sursa exactă a consumatorului, octeții bibliotecilor selectate și selectorul nativ complet.
- Păstrați încercările eșuate separat și numărați fiecare identitate finală de test o singură dată.
- Păstrați comenzile, XML-ul brut și logurile diagnostice în workspace-ul extern; înregistrați hash-urile lor în recipisa acceptanței.
- Închideți un criteriu numai după executarea cu succes a cazurilor sale originale negative și reparate.

## Acoperirea lingvistică

Cele 20 de ghiduri ale migrării și harta testelor executabile au ediții în engleză și română. Celelalte 33 de căi Markdown conțineau aceeași sursă în română pe ambele ramuri la revizie.

| Sursă păstrată | Documente | Acțiune următoare |
|---|---:|---|
| Ghiduri active de proiect | 24 | Responsabilul documentației Rentz traduce toate cele 24 de ghiduri în main și verifică titlurile, ancorele, diagramele și legăturile primite față de main_RO. Consultați [indexul documentației](../README.md). |
| Material istoric Contract Whist | 6 | Păstrați documentul original și precizați limba atunci când îl citați. |
| Documente ale versiunii 0.34.0 | 3 | Păstrați sursa publicată și identificați-o drept document în limba română. |

<details>
<summary>Inventarul activ de traducere · 24 de ghiduri, 17.564 de cuvinte la revizie</summary>

- [atf-tests/src/main/java/atf/rentz/distribution/README.md](../../atf-tests/src/main/java/atf/rentz/distribution/README.md)
- [docs/README.md](../README.md)
- [docs/feedback/ATF_Release_RAG.md](ATF_Release_RAG.md)
- [docs/feedback/ATF_Rentz.md](ATF_Rentz.md)
- [docs/feedback/ATF_RentzQuality.md](ATF_RentzQuality.md)
- [docs/feedback/ATF_Rentz_Achievements_ToDo.md](ATF_Rentz_Achievements_ToDo.md)
- [docs/feedback/ATF_Rentz_UI_ToDo.md](ATF_Rentz_UI_ToDo.md)
- [docs/rentz/ATF_Documentation.md](../rentz/ATF_Documentation.md)
- [docs/rentz/ATF_Infrastructure.md](../rentz/ATF_Infrastructure.md)
- [docs/rentz/ATF_Retention.md](../rentz/ATF_Retention.md)
- [docs/rentz/ATF_RuleSources.md](../rentz/ATF_RuleSources.md)
- [docs/rentz/ATF_UiIntegration.md](../rentz/ATF_UiIntegration.md)
- [docs/rentz/README.md](../rentz/README.md)
- [lib/README.Console.md](../../lib/README.Console.md)
- [lib/README.Core.md](../../lib/README.Core.md)
- [lib/README.Mock.md](../../lib/README.Mock.md)
- [lib/README.Reporting.md](../../lib/README.Reporting.md)
- [lib/README.TestKit.md](../../lib/README.TestKit.md)
- [release/README.md](../../release/README.md)
- [rentz-lab-app/README.md](../../rentz-lab-app/README.md)
- [rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/README.md)
- [rentz-lab-app/game-core/README.md](../../rentz-lab-app/game-core/README.md)
- [rentz-lab-app/ui-library/README.md](../../rentz-lab-app/ui-library/README.md)
- [rentz-reference/README.md](../../rentz-reference/README.md)

</details>
