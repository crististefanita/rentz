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

## Calificarea permisiunilor pe canalul GitHub

**P3 · Echipa de distribuție Rentz.** Lansatorul RAG verifică distinct identitatea, drepturile și operațiile Git pe canalul privat de test. Închiderea cere receipt-ul live `PASS` și raportul Extent asociat, cu cele trei identități și referința eliberată la final. [Fluxul de calificare](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Pregătiți canalul privat de test și accesul pentru două conturi cu scriere și un cont cu citire. Verificați autenticarea prin ID-uri GitHub distincte.
- Arhivați dovada cu refuzul scrierii pentru cititor, refuzul SHA-ului străin și promovarea coordonată. [Probe de componentă](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
