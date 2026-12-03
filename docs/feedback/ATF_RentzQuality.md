# Calitatea Rentz: integritate, adaptoare și guvernanță

## Pe scurt

Aici se urmăresc rezultatele necesare pentru promovarea AI și limitele de mentenanță ale adaptoarelor. [Regulile și fidelitatea](ATF_Rentz.md) și [prezentarea tablei și scorului](ATF_Rentz_UI_ToDo.md) au criterii proprii.

## Q08: forța AI se măsoară la obiectivul declarat

**P2 · Responsabil: motorul AI și integrarea Android.** Promovarea candidatului la strategia implicită cere progres independent pe obiectivul declarat și admiterea codec-ului folosit de produs. [Contractul de evaluare](../rentz/ATF_Learning.md) · [Regresia de admitere](../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

- Un orizont mai lung trebuie să depășească reperul pe obiectivul declarat, pe lot nou, fără ajustare după expunere. O regresie măsurată păstrează candidatul experimental și implicitul produsului neschimbat.
- Identificați distribuția samplerului și familia de politici adverse, apoi separați variația lumilor de eroarea continuării. O pierdere devine regresie mică după justificarea independentă a deciziei.
- Pentru tactica live de joc în lipsa culorii, fixați varianta și comutatorul înaintea lotului. Comparați reperul și candidata pe aceleași distribuiri și rotații, separat pe contracte și număr de locuri. Raportați puncte, credit de victorie, cost și intervalul pereche pe seed. Un câștig pe subsetul tactic nu validează singur profilul global. [Ramura tactică](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/TacticalPolicy.java)
- Profilul contextual rămâne separat de candidatul cu dovadă publică. Reguli locale plauzibile sau componente verzi nu justifică păstrarea lor într-un candidat care pierde comparația pereche.
- Integrarea Android trebuie să transporte registrul public complet și să alinieze codec-ul, identitatea politicii și APK-ul înaintea calificării native. Componentele JVM nu închid această frontieră.

## Analiza statică Android

**P2 · Responsabil: integrarea Android și motorul de realizări.** Prioritatea se stabilește după efectul observabil și sursa semnalării. Un refuz la validarea checkpoint-ului, un rezultat modificabil și un callback ajuns la ecranul greșit cer probe independente. Semnalele din fixture-uri, listele deja imuabile și dependențele injectate se verifică în cod înainte de a deveni sarcini. [Taskul Gradle și dovezile native](../../rentz-lab-app/app/README.md)

Decizia mesei se poate verifica în JVM prin starea cadrului și acțiunea programată. Tacticile pornesc de la levatele confirmate și au exemple cu mai multe fapte simultane. [Exemplele aplicației](../rentz/ATF_TestingStrategy.md#scenarii-ca-documentație-executabilă)

## Documentația executabilă a aplicației

| Prioritate | Lacună observată | Criteriu de închidere |
|---|---|---|
| P3 | Jurnalul comun acoperă trecerea din joc la decontare și reluare prin ambele adaptoare. Alegerea contractului și pasul forțat au încă probe separate. | Refolosiți formatul jurnalului pentru un exemplu scurt numai dacă apare o divergență între adaptoare la aceste tranziții. Asigurați o singură așteptare per stare publică. |
| P3 | Harta existentă descrie ariile și clasele, iar comanda uzuală selectează o colecție largă. | Pentru fiecare parcurs important identificați metoda, comanda minimă de rulare, vecinul negativ și rezultatul observabil. Verificați automat că metoda și selecția există. |

## Distribuția APK

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|

| P2 | Contractele de transport și arhivă sunt adaptoare locale pentru distribuția produsului; reutilizarea printr-o bibliotecă comună nu este încă împachetată. Această lacună ține de publicare și este separată de adopția UI Card Table închisă în backlogul UI. | Prin ownerul comun, promovați un API generic cu nume de produs configurabil și oracole negative independente. Păstrați în consumator selecția versiunii, regulile Rentz și acceptanța consumatorului. |
