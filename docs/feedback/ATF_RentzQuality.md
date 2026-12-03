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

| Arie | Criteriu de închidere |
|---|---|
| Activitate și reconstrucția ecranului | Extrageți selecția stării ecranului din randare. Verificați printr-o probă de componentă că un callback de filtrare întârziat ajunge la ecranul care l-a inițiat sau este ignorat după reconstrucție. Păstrați textul, filtrele și navigarea la întoarcere. |
| Validarea checkpoint-ului | Separați citirea identității, a jurnalului și a progresului. Aceleași documente vechi și curente trebuie acceptate, iar aceleași erori de structură trebuie respinse înainte de orice scriere. |
| Clasificarea tacticilor pentru realizări | Descompuneți acumularea faptelor unei levate. Comparați fiecare contribuție și realizare cu rezultatul existent pe aceleași mâini, inclusiv cazurile cu mai multe fapte simultane. |

## Distribuția APK

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|

| P2 | Contractele de transport și arhivă sunt adaptoare locale pentru distribuția produsului; reutilizarea printr-o bibliotecă comună nu este încă împachetată. Această lacună ține de publicare și este separată de adopția UI Card Table închisă în backlogul UI. | Prin ownerul comun, promovați un API generic cu nume de produs configurabil și oracole negative independente. Păstrați în consumator selecția versiunii, regulile Rentz și acceptanța consumatorului. |
