# Feedback · RAG pentru release

<a id="test-execution-audit"></a>

## Verificări de livrare deschise

<a id="first-private-apk-qualification"></a>

### Califică primul APK din apelantul privat Actions

**P1 · În așteptarea unui runner.** Candidatul 0.36.7 este în staging. Apelantul privat are workflow-ul fixat și cere un runner online cu eticheta de livrare. [Procedura Actions](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification)

Controlul găzduit verifică declanșarea, formatul commitului și versiunea înainte de a aloca lucrul pe Windows. Actualizează referința către workflow-ul revizuit în apelant înaintea primei calificări. [Controlul apelantului](../../.github/workflows/rentz-apk-qualification.yml)

| Închide punctul când | Dovada originală |
| --- | --- |
| Aceeași sursă calificată leagă regresia, proba nativă, semnarea și verificarea instalării. | Recipisa calificării APK, ambele rapoarte Extent originale și checksum-ul candidatului. |
| Ambele ramuri declară și leagă ZIP-ul de execuție al ediției. | Amprenta din catalog, verdictul ZIP din clonă curată și recipisa de închidere a publicării. |
| Pilotul revizuiește dosarul semnat original al rulării private. | Recipisa reviziei și referințele către raportul de instalare, dovada semnăturii și XML-urile originale. |

[Dosarul Android publicat](../../artifacts/README.md) păstrează ultimul APK semnat și originalele calificării manuale.

## Calificarea permisiunilor pe canalul GitHub

**P3 · Echipa de distribuție Rentz.** Lansatorul RAG verifică distinct identitatea, drepturile și operațiile Git pe canalul privat de test. Închiderea cere receipt-ul live `PASS` și raportul Extent asociat, cu cele trei identități și referința eliberată la final. [Fluxul de calificare](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Pregătiți canalul privat de test și accesul pentru două conturi cu scriere și un cont cu citire. Verificați autenticarea prin ID-uri GitHub distincte.
- Arhivați dovada cu refuzul scrierii pentru cititor, refuzul SHA-ului străin și promovarea coordonată. [Probe de componentă](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)

<a id="apk-launcher-preflight"></a>
<a id="offline-library-bootstrap"></a>
<a id="android-native-resume"></a>
<a id="android-lease-preflight"></a>
<a id="langgraph-apk-native-origin"></a>

[Registrul Quick și cache-ul Maven](../rentz/verification/ATF_TestingGuide.md#quick-release-preflight) · [Preflight și reluare Android](../rentz/delivery/ATF_Release.md#github-actions-apk-qualification) · [Revizia LangGraph](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review)
