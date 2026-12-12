# Revizuire comparativă a calității

## Pe scurt

Notele de la 1 la 100 evaluează maturitatea verificărilor. Tabelul folosește reviziile `origin/main` disponibile local la 2026-12-12. La livrare, fiecare proiect este evaluat pentru produsul sau dosarul pe care îl distribuie.

| Proiect și revizie | Doc 15% | Teste 20% | CI și RAG 20% | Livrare 20% | Reutilizare 15% | Guvernanță 10% | Notă ponderată |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Whist J4 · `969fd83` | 95 | 94 | 91 | 95 | 98 | 97 | **94,7** |
| Rentz J5 · `439f9c2` | 92 | 94 | 92 | 93 | 86 | 94 | **91,9** |
| Chess J7 · `1f681be` | 94 | 97 | 97 | 97 | 89 | 96 | **95,3** |
| ATF J1 · `59b84a6` | 92 | 91 | 77 | 91 | 92 | 96 | **89,0** |
| ATF AI · `b020657` | 96 | 98 | 81 | 90 | 91 | 98 | **91,7** |

<details>
<summary><strong>Legenda notelor</strong></summary>

- **1–79** · Dovezi limitate sau parțiale pe axa evaluată.
- **80–89** · Controale reproductibile, cu lacune de acoperire sau de acces la dovezi.
- **90–94** · Rulări verificate și dovezi ușor de găsit pentru traseul principal.
- **95–100** · Identitate, retenție sau controale negative solide la frontiera auditată.

</details>

## Dovezile din spatele notelor

| Proiect | Punct forte demonstrat | Limită observată |
| --- | --- | --- |
| Whist | 0.29.7 a preluat **12 colecții și 1.041 de invocări**. Șapte colecții afectate au rulat **816 invocări**. Cele două APK-uri păstrate corespund checksum-urilor. | Manifestele declară semnătura Android Debug pentru canalul de test. Schimbarea de mentenanță a selectat zero fluxuri native. [Politica de impact](https://github.com/crististefanita/whist/blob/969fd83152aaf5eac858bd457f2480790f769130/docs/testing/execution/ATF_ReleaseEvidence.md) · [Dovezile păstrate](https://github.com/crististefanita/whist/blob/969fd83152aaf5eac858bd457f2480790f769130/release/0.29.7/reports/README.md) |
| Rentz | Am confruntat dimensiunea și SHA-256 pentru **46 de originale portabile**, patru Extent din Git, ambele APK-uri și checksum-urile lor. 0.36.5 consemnează **841 de cazuri JVM**, trei mâini native și digestul APK-ului semnat instalat. | Git păstrează originalele Extent. XML-urile brute, logurile și celelalte originale sunt în dosarul live. Reutilizarea Gradle dovedește două taskuri pe aceeași revizie de sursă. [Dovezi 0.36.5](../../release/0.36.5/reports/README.md) · [Admiterea Gradle](ATF_Release_RAG.md#test-execution-audit) |
| Chess | Workflow-ul publicat fixează baza Git, planifică revizia și păstrează checkpointurile LangGraph și recipisele JVM selectate. Toate cele **opt arhive ZIP** ale celor două ediții corespund inventarelor. | Revizia sursei pe GitHub și calificarea release-ului Android sunt operațiuni independente. [Workflow Actions](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/.github/workflows/chess-rag.yml) · [Dovezile release-ului](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/release/0.18.4/reports/README.md) |
| ATF J1 | Recipisa focalizată leagă ID-ul lansării, sursa, selectorul și identitatea invocărilor observate. Selecțiile Shop și AutoEx verificate corespund hashurilor XML și Extent. | Revizia citită nu conține workflow-uri găzduite. XML-ul public este o proiecție, iar recipisa păstrează digestul originalului. [Contractul recipisei](https://github.com/crististefanita/atf_j1/blob/59b84a6b101ca0c73503ae705bb36f5052e43597/docs/testing/ATF_Test_Evidence.md) |
| ATF AI | O populație declarată leagă probele JaCoCo de clasele compilate și de rezultatele Surefire originale. Manifestul extern califică sursa, selecția și verdictul nativ. | Revizia citită nu conține workflow-uri găzduite. Reutilizarea pornește de la lansatorul local și contractul dovezilor. [Ghidul de acoperire](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Test_Coverage.md) · [Dovezile revizuirii](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Review_Evidence.md) |

GitHub confirmă trecerea Quick pe `439f9c2` și trecerea RAG Chess pe `1f681be`. Release-ul Rentz 0.36.5 oferă pe GitHub APK-ul și checksum-ul. [Rentz Quick](https://github.com/crististefanita/rentz/actions/runs/48959758820) · [Chess RAG](https://github.com/crististefanita/chess/actions/runs/48965792977) · [Release-ul Rentz](https://github.com/crististefanita/rentz/releases/tag/v0.36.5)

## Următoarele schimbări în Rentz

| Prioritate | Schimbare și responsabilitate | Dovadă de acceptare |
| --- | --- | --- |
| P1 | **CI · Adaugă o revizie RAG de citire a diff-ului.** Refolosește rezultatul Quick pe SHA-ul fixat. Aplică modelul Chess de plan și reconciliere peste selectorii Rentz. | O schimbare în testele motorului păstrează baza, sursa, aria afectată, XML-ul original, logul și recipisa. Rulează o singură dată și consemnează zero cazuri ale aplicației. O bază indisponibilă produce un plan conservator. |
| P1 | **Release · Califică workflow-ul cu primul APK pregătit.** Apelează workflow-ul local din repository-ul privat și păstrează dosarul complet. Preia modelul Chess de arhivă compactă pentru dovezile rulării. | O rulare reală leagă SHA-ul, verdictul nativ, semnătura APK-ului, digestul instalat și ambele Extent originale. Dintr-o clonă curată, arhiva release-ului verifică XML-urile, logurile și recipisele cu digestul din catalog. |
| P1 | **Calificare · Dovedește reutilizarea între revizii pentru o colecție independentă.** Începe cu o schimbare exclusiv de documentație și cazurile JVM ale motorului. Aplică admiterea Whist după ce identifici intrările producătorului. | Aceleași intrări și dependențe admit XML-ul și recipisa originale. O resursă a motorului modificată sau un digest diferit declanșează rulare nouă. Logul măsoară fiecare etapă. Porțile native obligatorii rămân active. |
| P2 | **Dovezi de test · Păstrează identitatea invocărilor focalizate.** Completează recipisa existentă cu ID-ul lansării și rezultatele cazurilor selectate, după J1. | Două populații XML cu același număr de cazuri și invocări diferite primesc verdicte distincte. Cazurile parametrizate păstrează etichetele native. |
| P2 | **Motor · Acoperă reluarea cu stare publică invalidă.** Țintește `FullMatchRollout.restore`, măsurată la **12/18 ramuri** în populația locală a motorului. | Un test determinist acceptă o reluare validă și respinge o mână lipsă sau totaluri, tură, mutări legale ori puncte divergente. Un control negativ izolat probează aserțiunea. Compară cu JaCoCo aceleași clase compilate și păstrează componenta de continuare AI. [Contractul reluării](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/FullMatchRollout.java) |

~~~mermaid
flowchart LR
    accTitle: De la un diff verificabil la un APK auditabil
    accDescr: Schimbarea definește planul și se leagă de Quick. Candidatul APK trece prin calificarea dedicată. Recipisele originale susțin ambele revizii.
    DIFF["Diff fixat"] -->|selectează| PLAN["Plan RAG"]
    QUICK["Recipisă Quick"] -->|reconciliază| PLAN
    PLAN -->|consemnează| EVIDENCE["Manifestul dovezilor"]
    CANDIDATE["APK pregătit"] -->|califică| NATIVE["Probe native și semnare"]
    NATIVE -->|adaugă originale| EVIDENCE
~~~

<details>
<summary><strong>Legendă — Revizia diff-ului și calificarea APK</strong></summary>

- **Quick.** Reconciliază rezultatele originale cu revizia fixată și aria selectată.
- **APK.** Atașează probele native, recipisa semnăturii și digestul instalat la ediția verificată.

</details>

Lansatorul privat Actions și schimbarea de acoperire `MatchUtility` sunt candidați locali. Dovezile lor completează comparația. [Procedura de release](../rentz/delivery/ATF_Release.md) · [Dovezile Quick](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)
