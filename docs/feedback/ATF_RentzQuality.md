# Calitatea Rentz: integritate, adaptoare și guvernanță

## Pe scurt

Aici se urmăresc rezultatele necesare pentru promovarea AI și limitele de mentenanță ale adaptoarelor. [Regulile și fidelitatea](ATF_Rentz.md) și [prezentarea tablei și scorului](ATF_Rentz_UI_ToDo.md) au criterii proprii.

## Q08: forța AI se măsoară la obiectivul declarat

**P2 · Responsabil: motorul AI și integrarea Android.** Promovarea candidatului la strategia implicită cere progres independent pe obiectivul declarat și admiterea codec-ului folosit de produs. [Contractul de evaluare](../rentz/game/ATF_Learning.md) · [Regresia de admitere](../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

- Un orizont mai lung trebuie să depășească reperul pe obiectivul declarat, pe lot nou, fără ajustare după expunere. O regresie măsurată păstrează candidatul experimental și implicitul produsului neschimbat.
- Identificați distribuția samplerului și familia de politici adverse, apoi separați variația lumilor de eroarea continuării. O pierdere devine regresie mică după justificarea independentă a deciziei.
- Pentru tactica live de joc în lipsa culorii, fixați varianta și comutatorul înaintea lotului. Comparați reperul și candidata pe aceleași distribuiri și rotații, separat pe contracte și număr de locuri. Raportați puncte, credit de victorie, cost și intervalul pereche pe seed. Un câștig pe subsetul tactic nu validează singur profilul global. [Ramura tactică](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/TacticalPolicy.java)
- Profilul contextual rămâne separat de candidatul cu dovadă publică. Reguli locale plauzibile sau componente verzi nu justifică păstrarea lor într-un candidat care pierde comparația pereche.
- Integrarea Android trebuie să transporte registrul public complet și să alinieze codec-ul, identitatea politicii și APK-ul înaintea calificării native. Componentele JVM nu închid această frontieră.

## Analiza statică Android

**P2 · Responsabil: integrarea Android și motorul de realizări.** Prioritatea se stabilește după efectul observabil și sursa semnalării. Un refuz la validarea checkpoint-ului, un rezultat modificabil și un callback ajuns la ecranul greșit cer probe independente. Semnalele din fixture-uri, listele deja imuabile și dependențele injectate se verifică în cod înainte de a deveni sarcini. [Taskul Gradle și dovezile native](../../rentz-lab-app/app/README.md)

Decizia mesei se poate verifica în JVM prin starea cadrului și acțiunea programată. Tacticile pornesc de la levatele confirmate și au exemple cu mai multe fapte simultane. [Exemplele aplicației](../rentz/verification/ATF_TestingStrategy.md#scenarii-ca-documentație-executabilă)

## Documentația executabilă a aplicației

| Prioritate | Lacună observată | Criteriu de închidere |
|---|---|---|
| P3 | Jurnalul comun acoperă trecerea din joc la decontare și reluare prin ambele adaptoare. Alegerea contractului și pasul forțat au încă probe separate. | Refolosiți formatul jurnalului pentru un exemplu scurt numai dacă apare o divergență între adaptoare la aceste tranziții. Asigurați o singură așteptare per stare publică. |

[Harta testelor executabile](../rentz/verification/ATF_ExecutableTests.md) verifică metodele și comenzile JVM pentru mutările mesei, punctaj, Automat și tranzițiile sesiunii.

## Distribuția APK

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|

| P2 | Contractele de transport și arhivă sunt adaptoare locale pentru distribuția produsului; reutilizarea printr-o bibliotecă comună nu este încă împachetată. Această lacună ține de publicare și este separată de adopția UI Card Table închisă în backlogul UI. | Prin ownerul comun, promovați un API generic cu nume de produs configurabil și oracole negative independente. Păstrați în consumator selecția versiunii, regulile Rentz și acceptanța consumatorului. |

<a id="rentz-comparative-review"></a>

## Revizuire comparativă cu J4, J7, J1 și J8

Notele de maturitate sunt cele consemnate în comparație. Prioritatea folosește grila Rentz pentru impact, criterii rămase, fezabilitate și datorie de documentare. [Calificare J4](https://github.com/crististefanita/whist/blob/8cfafc7d3979dae6c5a61628a5817c63e7b6eca3/.github/workflows/whist-components.yml) · [Arhivă J7](https://github.com/crististefanita/chess/blob/0b1fa576686427d69b933db9b7d30694e29f751a/release/0.18.2/reports/README.md) · [Recepise J1](https://github.com/crististefanita/atf_j1/blob/e88dca217fd6f9808d975b07a002b70d711eb4f4/docs/testing/ATF_Test_Evidence.md) · [Paritate J8](https://github.com/crististefanita/atf_j8/blob/e5566374b918cdc7b9474fbfd90fa929023cd4d9/artifacts/reports/README.md)

| Măsură | Rentz și reper /100 | Prioritate de remediere | Verificare și criteriu |
|---|---|---:|---|
| Dovezi portabile de release · J7 | 92 și 97 | 94 (40+28+17+9) | Dosarul recitește offline APK-ul, checksum-ul și originalele pe baza manifestului. Pentru închidere sunt necesare toate originalele și o probă nativă separată cu SHA-256 al APK-ului semnat instalat. [Procedură](../rentz/delivery/ATF_Release.md#portable-release-dossier) |
| Calificare CI pe commit fix · J4 | 79 și 91 | 83 (34+24+18+7) | Workflow-ul folosește selecția `quick` și arhivează logul, XML-ul și recipisa. Prima rulare găzduită trebuie să publice aceste fișiere pentru SHA-ul selectat. [Workflow](../../.github/workflows/rentz-jvm-qualification.yml) |
| Recepise pentru selecții focalizate · J1 | 92 și 96 | 76 (31+19+19+7) | Este disponibil un lansator care leagă commitul, arborele Git, selectorul și XML-urile originale. Cele două metode de punctaj selectate nominal au trecut. [Comandă și recepție](../rentz/verification/ATF_TestingGuide.md#focused-selection-receipt) |
| Același oracol pe ambele adaptoare · J8 | 89 și 92 | 71 (29+17+18+7) | Contractul existent verifică reluarea, istoricul, rotația alegerii și duplicatele la 3–6 locuri. Au trecut cele două metode Android JVM și probele Web la 3, 4, 5 și 6 locuri, inclusiv refuzul avansării duplicate. [Metode și comenzi](../rentz/verification/ATF_ExecutableTests.md#next-hand-after-resume) |

### Auditul de disponibilitate

- **0.34.0.** Manifestul indică 766 de teste și trei mâini native complete, în ordinea Rentz, Levate și Whist. La audit, cele 11 originale externe lipseau de la căile declarate, iar APK-ul și checksum-ul lipseau din dosarul local. Dosarul de calificare rămâne incomplet. [Manifestul ediției 0.34.0](https://github.com/crististefanita/rentz/blob/47f17e951cb5f47ed0125017ea6b368e5b0528ff/release/0.34.0/release-validation.json)
- **Recuperare 0.34.0.** APK-ul și checksum-ul din `validation/rentz-atf-j5-live-alignment-20261208/published-catalog` corespund manifestului. Verificarea portabilă a confirmat ambele fișiere și a raportat cele 11 originale lipsă.
- **0.35.0.** APK-ul și checksum-ul au fost confruntate cu manifestul. Cele două originale Android recuperate corespund după dimensiune și SHA-256. Dossierul returnează `INCOMPLETE` cu celelalte 11 chei lipsă. Proba nativă pe produsul semnat rămâne deschisă până când dispozitivul rezervat poate fi verificat din sesiunea curentă. [Indexul dovezilor Android](../rentz/adapters/README.md#native-original-recovery)
