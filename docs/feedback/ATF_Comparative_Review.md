# Revizuire comparativă a calității

## Pe scurt

Notele de la 1 la 100 evaluează maturitatea verificărilor. Tabelul folosește reviziile `origin/main` disponibile local la 2026-12-12. La livrare, fiecare proiect este evaluat pentru produsul sau dosarul pe care îl distribuie.

| Proiect și revizie | Doc 15% | Teste 20% | CI și RAG 20% | Livrare 20% | Reutilizare 15% | Guvernanță 10% | Notă ponderată |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Whist J4 · `969fd83` | 95 | 94 | 91 | 95 | 98 | 97 | **94,7** |
| Rentz · `439f9c2` | 92 | 94 | 92 | 93 | 86 | 94 | **91,9** |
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
| Rentz | Am confruntat dimensiunea și SHA-256 pentru **46 de originale portabile**, patru Extent din Git, ambele APK-uri și checksum-urile lor. 0.36.5 consemnează **841 de cazuri JVM**, trei mâini native și digestul APK-ului semnat instalat. | Git păstrează originalele Extent. XML-urile brute, logurile și celelalte originale sunt în dosarul live. Reutilizarea Gradle dovedește două taskuri pe aceeași revizie de sursă. [Dovezi 0.36.5](../../release/0.36.5/reports/README.md) · [Admiterea Gradle](../rentz/delivery/ATF_Release.md) |
| Chess | Workflow-ul publicat fixează baza Git, planifică revizia și păstrează checkpointurile LangGraph și recipisele JVM selectate. Toate cele **opt arhive ZIP** ale celor două ediții corespund inventarelor. | Revizia sursei pe GitHub și calificarea release-ului Android sunt operațiuni independente. [Workflow Actions](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/.github/workflows/chess-rag.yml) · [Dovezile release-ului](https://github.com/crististefanita/chess/blob/1f681be8b6d0968a351e94f9eeb277831cd0f598/release/0.18.4/reports/README.md) |
| ATF J1 | Recipisa focalizată leagă ID-ul lansării, sursa, selectorul și identitatea invocărilor observate. Selecțiile Shop și AutoEx verificate corespund hashurilor XML și Extent. | Revizia citită nu conține workflow-uri găzduite. XML-ul public este o proiecție, iar recipisa păstrează digestul originalului. [Contractul recipisei](https://github.com/crististefanita/atf_j1/blob/59b84a6b101ca0c73503ae705bb36f5052e43597/docs/testing/ATF_Test_Evidence.md) |
| ATF AI | O populație declarată leagă probele JaCoCo de clasele compilate și de rezultatele Surefire originale. Manifestul extern califică sursa, selecția și verdictul nativ. | Revizia citită nu conține workflow-uri găzduite. Reutilizarea pornește de la lansatorul local și contractul dovezilor. [Ghidul de acoperire](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Test_Coverage.md) · [Dovezile revizuirii](https://github.com/crististefanita/ATF_AI/blob/b02065767378145f239aaa644389e70480261fe4/docs/quality/Review_Evidence.md) |

GitHub confirmă trecerea Quick pe `439f9c2` și trecerea RAG Chess pe `1f681be`. Release-ul Rentz 0.36.5 oferă pe GitHub APK-ul și checksum-ul. [Rentz Quick](https://github.com/crististefanita/rentz/actions/runs/48959758820) · [Chess RAG](https://github.com/crististefanita/chess/actions/runs/48965792977) · [Release-ul Rentz](https://github.com/crististefanita/rentz/releases/tag/v0.36.5)

## Următoarele schimbări în Rentz

Notele de mai sus aparțin auditului fixat. Tabelul de mai jos păstrează lucrările deschise și criteriile lor de închidere.

| Prioritate | Responsabil și schimbare deschisă | Dovadă cerută |
| --- | --- | --- |
| P1 | **Livrare · Califică primul APK din apelantul privat Actions.** [Feedback de livrare](ATF_Release_RAG.md#first-private-apk-qualification) | Păstrează recipisele native și de instalare, semnătura APK și ambele Extent originale. Verifică ZIP-ul de execuție dintr-o clonă curată a catalogului publicat. Revizuiește dosarul Actions semnat cu pilotul consultativ. |

[Revizia Quick în RAG](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) descrie traseul delimitat pentru testele motorului. [Admiterea Gradle pentru buildul semnat](../rentz/delivery/ATF_Release.md) și [reconcilierea editorială](../rentz/verification/ATF_Qualification.md) dețin regulile lor de reutilizare.

## Verificări integrate

| Zonă | Dovadă |
| --- | --- |
| Recipise JVM țintite | Verificatorul offline confruntă XML-urile originale, logul și invocările exacte. Controalele acoperă înlocuirea unei etichete cu păstrarea totalului și recalcularea amprentelor, precum și un ID de lansare străin. [Ghidul recipiselor](../rentz/verification/ATF_TestingGuide.md#focused-selection-receipt) |
| Reluarea motorului și ultimele levate | Quick selectează ambele suite unitare. Ele acoperă divergențele stării publice, primul loc fără egalitate în toate distribuțiile fezabile și enumerarea sau reluarea incompletă. Componenta de continuare AI acoperă traseul extins. [Suita de reluare](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/FullMatchRolloutUnitTest.java) · [Suita ultimelor levate](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/LastTricksWinProofUnitTest.java) |
| Căile producătorilor în LangGraph | Pilotul citește originea sigilată a game-core din `ui-sanity` în dosarul manual și `ui-build` în Actions. Probele verifică recuperarea originalului, XML-ul modificat, recipisa din altă sursă și un producător legat. [Contractul pilotului](../rentz/verification/ATF_Qualification.md#langgraph-evidence-review) |
