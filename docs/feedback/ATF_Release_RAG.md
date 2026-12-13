# Feedback · RAG pentru release

<a id="test-execution-audit"></a>

## Verificări de livrare deschise

<a id="first-private-apk-qualification"></a>

### Califică primul APK din apelantul privat Actions

**P1 · Operator de livrare.** Rulează [workflow-ul de calificare APK](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification) pentru următorul candidat eligibil. Regulile de reutilizare Gradle și [auditul ZIP-ului de execuție](../rentz/delivery/ATF_Release.md#execution-proof-catalog) au proceduri proprii.

| Închide punctul când | Dovada originală |
| --- | --- |
| Aceeași sursă calificată leagă regresia, proba nativă, semnarea și verificarea instalării. | Recipisa calificării APK, ambele rapoarte Extent originale și checksum-ul candidatului. |
| Ambele ramuri declară și leagă ZIP-ul de execuție al ediției. | Amprenta din catalog, verdictul ZIP din clonă curată și recipisa de închidere a publicării. |
| Pilotul revizuiește dosarul semnat original al rulării private. | Recipisa reviziei și referințele către raportul de instalare, dovada semnăturii și XML-urile originale. |

[Dosarul Android publicat](../../release/README.md) păstrează APK-ul semnat și originalele calificării manuale. Punctul se închide cu recipisele de execuție și publicare ale apelantului privat din Actions.

[Revizia Quick în RAG](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) descrie traseul pentru schimbările limitate la teste.

## Verificări de dovezi integrate

<a id="apk-launcher-preflight"></a>

### Verifică registrul lansatoarelor înainte de Maven Quick

- Quick citește diferențele Git ale sursei fixate. Schimbările PowerShell, ale registrului și ale manifestelor de release declanșează scanarea de infrastructură și controlul comun al declarațiilor din catalog.
- În lipsa unei baze verificate, Quick selectează controalele. Recipisa și logul păstrează căile selectate și eventualele refuzuri. [Verificarea preliminară Quick](../rentz/verification/ATF_TestingGuide.md#quick-release-preflight)

- **Dovadă găzduită.** Quick pe 4632e4b a admis registrul lansatoarelor și declarațiile rapoartelor din ambele ediții păstrate. [Recipisa reconciliată](https://github.com/crististefanita/rentz/actions/runs/49129784826/artifacts/16682558103) · [Verdictul și logul original](https://github.com/crististefanita/rentz/actions/runs/49129784826/artifacts/16682284777)

<a id="offline-library-bootstrap"></a>

### Reutilizează perechile Maven verificate

- Lansatorul păstrează rezervarea cache-ului până la verificarea amprentelor după Maven. Perechea instalată se reutilizează când JAR-ul și POM-ul coincid cu fișierele fixate.
- Maven repară perechile afectate. Recipisa consemnează decizia pe bibliotecă și se păstrează alături de logul original. [Dovezile cache-ului Maven](../rentz/verification/ATF_TestingGuide.md#managed-maven-bootstrap)

- **Dovadă de execuție.** Quick găzduit a instalat șase perechi într-un cache nou. Probele locale au reutilizat toate perechile din cache-ul pregătit și au reparat doar perechea alterată, cu aceleași 261 de invocări Maven. [Dovezile Maven găzduite](https://github.com/crististefanita/rentz/actions/runs/49129784826/artifacts/16682284777) · [Controalele cache-ului](../../atf-tests/tools/test-cache-lease.ps1)

<a id="android-native-resume"></a>

### Refolosește intrările originale la reluarea acceptanței native

Lansatorul admite același SHA și aceeași versiune, cu regresia și buildul UI originale sigilate. Probele offline acoperă o încercare nativă nouă, sursa străină, intrările modificate sau lipsă și un director nativ existent. Prima calificare din Actions privat furnizează dovada pe dispozitiv. [Procedura de reluare](../rentz/delivery/ATF_Release.md#resume-native-acceptance)

<a id="android-lease-preflight"></a>

### Verifică ruta Android înainte de regresie

Lansatorul pregătește directorul rezervării și cere `get-state` sub o rezervare scurtă. Un dispozitiv ocupat, o rută indisponibilă sau pierderea rezervării blochează regresia și lasă o recipisă auditabilă. Probele offline verifică pregătirea directorului, proprietarul, resetarea și ordinea etapelor. [Runnerul și dovezile](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification)

<a id="langgraph-apk-native-origin"></a>

### Citește în LangGraph ambele căi sigilate pentru game-core

Pilotul consultativ deschide `ui-sanity` în dosarul manual și `ui-build` în Actions. Controalele offline acoperă ambele structuri, un XML înlocuit, o recipisă sigilată din altă sursă și un producător legat. Următoarea calificare APK privată furnizează dosarul Actions original pentru revizia consultativă. [Contractul pilotului](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review) · [Primul APK privat](#first-private-apk-qualification)

Dosarul manual original 0.36.5 a confirmat toate cele 47 de XML-uri JUnit din buildul semnat și a reprodus verdictul consultativ la reluare.

## Calificarea permisiunilor pe canalul GitHub

**P3 · Echipa de distribuție Rentz.** Lansatorul RAG verifică distinct identitatea, drepturile și operațiile Git pe canalul privat de test. Închiderea cere receipt-ul live `PASS` și raportul Extent asociat, cu cele trei identități și referința eliberată la final. [Fluxul de calificare](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Pregătiți canalul privat de test și accesul pentru două conturi cu scriere și un cont cu citire. Verificați autenticarea prin ID-uri GitHub distincte.
- Arhivați dovada cu refuzul scrierii pentru cititor, refuzul SHA-ului străin și promovarea coordonată. [Probe de componentă](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
