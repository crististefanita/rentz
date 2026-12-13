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

[Revizia Quick în RAG](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) descrie traseul pentru schimbările limitate la teste.

<a id="apk-launcher-preflight"></a>

### Verifică registrul lansatoarelor înainte de pregătirea ediției

**P1 · Infrastructură de livrare.** Verificările preliminare pentru 0.36.6 au găsit două probleme.

- [Registrul de infrastructură](../../config/infrastructure-workspaces.json) include acum producătorul și verificatorul ZIP-ului de execuție.
- Controlul de închidere verifică mesajul actual pentru declarațiile de rapoarte lipsă și cere în continuare refuzul.

| Îmbunătățire | Criteriu de închidere |
| --- | --- |
| Rulează scanarea efectivă a registrului în Quick când se schimbă producătorii PowerShell de livrare sau registrul lor. | Quick verifică producătorul neînregistrat și cazul declarațiilor lipsă înainte de suita completă, emulator și semnare. |
| Păstrează refuzul original și verdictul registrului. | Recipisa Quick indică diagnosticul și fișierele care au declanșat verificarea. |

<a id="offline-library-bootstrap"></a>

### Califică reutilizarea intrărilor Maven identice

**P2 · Regresie offline.** Logul Maven 0.36.6 arată apeluri `install-file` pentru bibliotecile locale fixate. [POM-ul rădăcină](../../pom.xml) instalează acești binari ca intrări pentru testele Rentz.

| Starea cache-ului | Dovada cerută |
| --- | --- |
| Gol sau alterat | Instalează JAR-ul și POM-ul fixate sub rezervarea cache-ului. Verifică ambele amprente. |
| Deja verificat | Reutilizează cele două fișiere identice. Păstrează decizia și aceeași populație de teste ale proiectului. |

Verifică un cache gol, unul pregătit și unul utilizat simultan înainte de a schimba comportamentul implicit.

## Verificări de dovezi integrate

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
