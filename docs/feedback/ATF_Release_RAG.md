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

**P1 · Infrastructură de livrare.** Prima încercare 0.36.6 s-a oprit înaintea regresiei. Producătorul și verificatorul ZIP-ului de execuție lipseau din [registrul de infrastructură](../../config/infrastructure-workspaces.json). Candidatul 0.36.6 include ambele intrări. Următoarea încercare a găsit mesajul vechi în controlul de închidere pentru declarații lipsă. Controlul actualizat cere același refuz.

| Îmbunătățire | Criteriu de închidere |
| --- | --- |
| Rulează scanarea efectivă a registrului în Quick când se schimbă producătorii PowerShell de livrare sau registrul lor. | Quick verifică producătorul neînregistrat și cazul declarațiilor lipsă înainte de suita completă, emulator și semnare. |
| Păstrează refuzul original și verdictul registrului. | Recipisa Quick indică diagnosticul și fișierele care au declanșat verificarea. |

<a id="android-lease-preflight"></a>

### Verifică rezervarea comună înainte de calificarea Android

**P1 · Acceptanță Android.** La 0.36.6, regresia și buildul UI au trecut înainte ca lansatorul nativ să întâlnească directorul de rezervare lipsă. Proba reluată a folosit aceeași sursă și recipisele originale trecute.

Închide punctul când un runner nou pregătește directorul declarat înainte de regresie și verifică ruta ADB. O rezervare ocupată trebuie să păstreze proprietarul și starea dispozitivului. După o oprire înaintea primei comenzi ADB, reluarea probei native trebuie să verifice sursa și amprentele recipiselor precedente. [Pregătirea runnerului](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification)

<a id="offline-library-bootstrap"></a>

### Califică reutilizarea intrărilor Maven identice

**P2 · Regresie offline.** Logul Maven 0.36.6 arată apeluri `install-file` pentru bibliotecile locale fixate. [POM-ul rădăcină](../../pom.xml) instalează acești binari ca intrări pentru testele Rentz.

| Starea cache-ului | Dovada cerută |
| --- | --- |
| Gol sau alterat | Instalează JAR-ul și POM-ul fixate sub rezervarea cache-ului. Verifică ambele amprente. |
| Deja verificat | Reutilizează cele două fișiere identice. Păstrează decizia și aceeași populație de teste ale proiectului. |

Verifică un cache gol, unul pregătit și unul utilizat simultan înainte de a schimba comportamentul implicit.

<a id="langgraph-apk-native-origin"></a>

### Citește în LangGraph ambele căi sigilate pentru game-core

**P2 · Revizia dovezilor.** Dosarul manual folosește `ui-sanity`. [Lansatorul APK](../../scripts/run-rentz-apk-qualification.ps1) folosește `ui-build`. [Pilotul consultativ](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review) recunoaște acum calea dosarului manual.

Califică ambele structuri cu recipisele originale. Cazurile pozitive trebuie să deschidă ambele structuri. Cazurile negative trebuie să refuze XML-ul înlocuit și recipisele din altă rulare. Verdictul de calificare rămâne la RAG.

## Calificarea permisiunilor pe canalul GitHub

**P3 · Echipa de distribuție Rentz.** Lansatorul RAG verifică distinct identitatea, drepturile și operațiile Git pe canalul privat de test. Închiderea cere receipt-ul live `PASS` și raportul Extent asociat, cu cele trei identități și referința eliberată la final. [Fluxul de calificare](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Pregătiți canalul privat de test și accesul pentru două conturi cu scriere și un cont cu citire. Verificați autenticarea prin ID-uri GitHub distincte.
- Arhivați dovada cu refuzul scrierii pentru cititor, refuzul SHA-ului străin și promovarea coordonată. [Probe de componentă](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
