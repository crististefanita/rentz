# Feedback Rentz

## Pe scurt

Tabelul urmărește șase priorități de proiect. Registrele responsabile păstrează și criteriile punctuale de model, interfață și biblioteci comune.

<a id="todo-uri-active-prioritate-100"></a>
<a id="active-work-ranked-by-priority"></a>

## Priorități de proiect

| Ordine | Prioritate și criteriu | Scor /100 | Restanță concretă |
| ---: | --- | ---: | --- |
| 1 | **P1 · Reînnoirea bazei schimbărilor de teste** · [criteriu de guvernanță](ATF_Test_Governance.md#renew-test-change-baseline) | 87 (39+27+16+5) | Revizuiește cele 78 de controale din fiecare ediție cu ultima zi de valabilitate pe 29 decembrie 2026. |
| 2 | **P1 · Primul APK calificat din apelantul privat Actions** · [feedback de livrare](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | Candidatul din staging așteaptă un runner `rentz-release` online. Califică și publică APK-ul semnat cu originalele native și ZIP-ul de execuție. |
| 3 | **P1 · Dovada originală a unei schimbări de test protejate** · [criteriu de guvernanță](ATF_Test_Governance.md#seal-test-change-proof) | 78 (33+24+15+6) | Leagă o schimbare revizuită a motorului de metodele efectiv executate și de rezultatele originale. |
| 4 | **P1 · Identitate, progres și accesibilitatea realizărilor** · [backlog realizări](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | Califică importul și sincronizarea profilului, migrarea pragurilor și fusurilor, textul mărit și navigarea asistivă. |
| 5 | **P2 · Acoperire repetabilă pentru checkpoint** · [criteriu de măsurare](ATF_Test_Governance.md#checkpoint-coverage-evidence) | 68 (27+20+16+5) | Rulează din nou cazurile Android JVM selectate și păstrează dovezile originale de acoperire și testare. |
| 6 | **P3 · Permisiunile rezervării pe GitHub** · [criteriul de distribuție](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Califică un depozit privat de test gol cu două conturi de scriere și unul de citire. Păstrează recipisa live și raportul Extent după eliberarea rezervării. |

<details>
<summary><strong>Legenda scorului</strong></summary>

- **Impact** până la 40 și **criterii rămase** până la 30.
- **Fezabilitate** până la 20 și **datorie documentară** până la 10.
- Ordonează scorurile în interiorul fiecărei clase de prioritate.

</details>

## Registre responsabile

| Arie | Acceptanță rămasă |
| --- | --- |
| Reguli și model | [Admiterea variantelor și a portofoliilor](ATF_Rentz.md) |
| Interfață și profil | [Probe de platformă](ATF_Rentz_UI_ToDo.md) · [Realizări și profil](ATF_Rentz_Achievements_ToDo.md) |
| Livrare | [Calificarea APK și permisiunile rezervării](ATF_Release_RAG.md) |
| Guvernanța testelor | [Reînnoirea registrului, dovada originală și acoperirea](ATF_Test_Governance.md) |
| Guvernanță comună | [Regula comună pentru exemplele de comenzi](#command-disclosure-feedback) |

<a id="command-disclosure-feedback"></a>

### Guvernanță comună

| Responsabil | Acceptanță rămasă |
| --- | --- |
| Producătorul Governance Kit | Livrează o singură regulă care primește limbajele shell și profilul rezumatului din configurația consumatorului. |
| Consumatorul Rentz | Păstrează inventarul local de ghiduri. Verifică dacă regula refuză închiderea lipsă și `open="false"` și acceptă exemplele JSON și Mermaid vizibile. [Controalele curente](../governance/Shared_Governance.md#command-disclosure-controls) |

### Prioritate foarte mică

- **iOS nativ.** Revine în plan printr-o decizie separată de produs. [Criterii de admitere](../rentz/delivery/ATF_Release.md#calificarea-ios)

<a id="verified-progress"></a>
<a id="închidere-și-transfer"></a>
<a id="biblioteci-comune"></a>
<a id="contract-generic-pentru-guvernanță"></a>
<a id="inventar-executabil-și-runtime-comun"></a>

## Actualizarea registrului

Urmează [închiderea feedbackului](../rentz/verification/ATF_Documentation.md#feedback-closeout), [baza schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) și [responsabilitatea controalelor comune](../governance/Shared_Governance.md).
