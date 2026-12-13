# Calitatea Rentz: integritate, adaptoare și guvernanță

## Pe scurt

Aici se urmăresc rezultatele necesare pentru promovarea AI și limitele de mentenanță ale adaptoarelor. [Regulile și fidelitatea](ATF_Rentz.md) și [prezentarea tablei și scorului](ATF_Rentz_UI_ToDo.md) au criterii proprii.

## Q08: forța AI se măsoară la obiectivul declarat

**P2 · Responsabil: motorul AI și integrarea Android.** Promovarea candidatului la strategia implicită cere progres independent pe obiectivul declarat și admiterea codec-ului folosit de produs. [Contractul de evaluare](../rentz/game/ATF_Learning.md) · [Regresia de admitere](../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

- Un orizont mai lung trebuie să depășească reperul pe obiectivul declarat, pe lot nou, fără ajustare după expunere. O regresie măsurată păstrează candidatul experimental și implicitul produsului neschimbat.
- Identificați distribuția samplerului și familia de politici adverse, apoi separați variația lumilor de eroarea continuării. O pierdere devine regresie mică după justificarea independentă a deciziei. [Dovezile JVM directe](#q08-deterministic-checks)
- Pentru tactica live de joc în lipsa culorii, fixați varianta și comutatorul înaintea lotului. Comparați reperul și candidata pe aceleași distribuiri și rotații, separat pe contracte și număr de locuri. Raportați puncte, credit de victorie, cost și intervalul pereche pe seed. Un câștig pe subsetul tactic nu validează singur profilul global. [Ramura tactică](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/TacticalPolicy.java)
- Profilul contextual rămâne separat de candidatul cu dovadă publică. Reguli locale plauzibile sau componente verzi nu justifică păstrarea lor într-un candidat care pierde comparația pereche.
- Integrarea Android trebuie să transporte registrul public complet și să alinieze codec-ul, identitatea politicii și APK-ul înaintea calificării native. Componentele JVM nu închid această frontieră.

<a id="q08-deterministic-checks"></a>

### Dovezi Q08 pentru jurnal și obiectiv

Quick verifică acum jurnalul public acceptat înainte de eșantionare și utilitatea unui rezultat fix pentru fiecare obiectiv declarat. Arena evaluează calibrarea pe distribuiri noi și familii de adversari. [Ghidul de evaluare](../rentz/game/ATF_Learning.md#q08-input-proofs)

| JaCoCo și JUnit | Înainte | Cu probele unitare |
| --- | ---: | ---: |
| Constructorul samplerului (`KnowledgeSampler`) | 44/60 | 57/60 |
| `MatchUtility.value` | 20/28 | 28/28 |
| Ramuri în motor | 1067/1181 | 1088/1181 |
| Cazuri trecute în motor | 258 | 285 |

Comparația folosește aceleași 55 de clase compilate de producție, verificate prin SHA-256.

<a id="q08-search-admission"></a>

### Dovezi Q08 pentru admiterea în căutare

Admiterea în căutare verifică faza, actorul și acțiunile disponibile înaintea simulării. O singură carte legală este returnată imediat, cu zero distribuiri simulate și zero tranziții. [Ghidul de evaluare](../rentz/game/ATF_Learning.md#q08-input-proofs)

| JaCoCo și JUnit | Înainte | Cu probele unitare |
| --- | ---: | ---: |
| `SearchPolicy.choose` | 4/8 | 8/8 |
| `SearchPolicy.card` | 21/26 | 24/26 |
| Ramuri în motor | 1094/1181 | 1101/1181 |
| Cazuri trecute în motor | 293 | 301 |

Comparația folosește aceleași 55 de clase compilate de producție, verificate prin SHA-256.

## Analiza statică Android

**P2 · Responsabil: integrarea Android și motorul de realizări.** Prioritatea se stabilește după efectul observabil și sursa semnalării. Un refuz la validarea checkpoint-ului, un rezultat modificabil și un callback ajuns la ecranul greșit cer probe independente. Semnalele din fixture-uri, listele deja imuabile și dependențele injectate se verifică în cod înainte de a deveni sarcini. [Taskul Gradle și dovezile native](../../rentz-lab-app/app/README.md)

Decizia mesei se poate verifica în JVM prin starea cadrului și acțiunea programată. Tacticile pornesc de la levatele confirmate și au exemple cu mai multe fapte simultane. [Exemplele aplicației](../rentz/verification/ATF_TestingStrategy.md#scenarii-ca-documentație-executabilă)

## Documentația executabilă a aplicației

| Prioritate | Lacună observată | Criteriu de închidere |
|---|---|---|
| P3 | Jurnalul comun acoperă trecerea din joc la decontare și reluare prin ambele adaptoare. Alegerea contractului și pasul forțat au încă probe separate. | Refolosiți formatul jurnalului pentru un exemplu scurt numai dacă apare o divergență între adaptoare la aceste tranziții. Asigurați o singură așteptare per stare publică. |

[Harta testelor executabile](../rentz/verification/ATF_ExecutableTests.md) verifică metodele și comenzile JVM pentru mutările mesei, punctaj, Automat și tranzițiile sesiunii.

<a id="atlas-execution-index"></a>

### Indexul de execuție pentru Atlas

Atlas are aceeași cale de execuție în ambele ediții. Indexul publicat trimite direct la ghidurile responsabile. Verificarea edițiilor respinge o ancoră de intrare lipsă, un traseu omis sau o destinație eliminată în ambele ediții. [Indexul de execuție](../testing/execution/README.md#pe-scurt)

<a id="public-replay-coverage"></a>

### Rejucarea stării publice în timpul mâinii

Cazurile unitare refac prima levată și un pas forțat la Rentz în două distribuiri fixe. Ele resping diferențele de actor, cărți legale sau puncte decontate înainte de evaluarea continuării. Probele de componentă existente verifică în continuare distribuirile eșantionate și politica de deschidere a secvențelor. [Cazuri unitare](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionEvaluatorUnitTest.java) · [Probe de componentă](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionMomentsTest.java)

| JaCoCo și JUnit | Înainte | Cu probele unitare |
| --- | ---: | ---: |
| `DecisionEvaluator.restore` | 10/14 | 14/14 |
| Ramuri în motor | 1063/1181 | 1067/1181 |
| Cazuri trecute în motor | 253 | 258 |

Cele 55 de clase compilate de producție au aceleași amprente SHA-256.

<a id="command-admission-coverage"></a>

### Alegerea contractului și pasul forțat în motor

- Primul alegător configurat deschide mâna. O alegere făcută de alt actor sau repetată păstrează observațiile tuturor locurilor. [Alegerea contractului](../rentz/verification/ATF_ExecutableTests.md#contract-choice)
- Un pas forțat legal consemnează actorul și dimensiunea tablei, păstrează numărul cărților și punctele și mută tura. Quick probează și refuzurile după fază, contract și actor. [Pasul forțat](../rentz/verification/ATF_ExecutableTests.md#forced-pass)

| JaCoCo și JUnit | Înainte | Cu probele unitare |
| --- | ---: | ---: |
| Primul alegător în constructor | 4/6 | 6/6 |
| `RentzMatch.choose` | 10/12 | 12/12 |
| `RentzMatch.pass` | 6/8 | 8/8 |
| Ramuri în motor | 1088/1181 | 1094/1181 |
| Cazuri trecute în motor | 285 | 293 |

Comparația folosește aceleași 55 de clase compilate de producție, verificate prin SHA-256.

## Distribuția APK

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|

| P2 | Contractele de transport și arhivă sunt adaptoare locale pentru distribuția produsului; reutilizarea printr-o bibliotecă comună nu este încă împachetată. Această lacună ține de publicare și este separată de adopția UI Card Table închisă în backlogul UI. | Prin ownerul comun, promovați un API generic cu nume de produs configurabil și oracole negative independente. Păstrați în consumator selecția versiunii, regulile Rentz și acceptanța consumatorului. |

<a id="rentz-comparative-review"></a>

## Revizuire comparativă cu J4, J7, J1 și J8

Am reverificat la 2026-12-09 pe revizii Git fixate și pe catalogul Rentz publicat la `3ee3400`. Tabelul păstrează scara de maturitate din comparația anterioară.

Rentz câștigă trei puncte pentru dosarul 0.36.0 complet, verificarea fișierelor și recitirea reușită prin RAG. Notele evaluează dovezile pentru fiecare axă.

| Axă | Rentz / reper, din 100 | Observație | Următoarea dovadă |
|---|---:|---|---|
| J7 · Dovezi de release | 95 / 97 | Rentz 0.36.0 are dosar portabil verificat cu 13 originale. Arhiva J7 include o recipisă API 28 care identifică amprenta APK-ului semnat instalat. Păstrează și rezultatul revizuirii LangGraph. [Manifestul Rentz](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) · [Arhiva J7](https://github.com/crististefanita/chess/blob/0b1fa576686427d69b933db9b7d30694e29f751a/release/0.18.2/reports/README.md) | Identitatea instalată, trecerea observată la configurare și capturile originale închid acest punct. [Proba instalată](../rentz/delivery/ATF_Release.md#installed-signed-apk-smoke) |
| J4 · CI legat de commit | 91 / 91 | Rentz a confruntat rularea găzduită `quick` cu 12 rapoarte XML originale, logul Maven și recipisa. J4 are o rulare reușită pe commit fix, cu lista de artefacte goală la data revizuirii. [Rularea Rentz](https://github.com/crististefanita/rentz/actions/runs/48342679478) · [Rularea J4](https://github.com/crististefanita/whist/actions/runs/44737166014) | Păstrează arhiva și rezultatul verificării la următoarea revizuire bazată pe o rulare găzduită. |
| J1 · Recipise pentru selecții focalizate | 92 / 96 | Rentz fixează revizia, selectorul și XML-urile originale. J1 documentează și identificatorul lansării și leagă fiecare invocare de XML-ul original și de fișierul Extent, când este produs. [Recipisa Rentz](../rentz/verification/ATF_TestingGuide.md#focused-selection-receipt) · [Recipisele J1](https://github.com/crististefanita/atf_j1/blob/e88dca217fd6f9808d975b07a002b70d711eb4f4/docs/testing/ATF_Test_Evidence.md) | Păstrează populația exactă a metodelor observate și rezultatele lor când o regresie focalizată condiționează o schimbare. |
| J8 · Oracol comun între adaptoare | 89 / 92 | Rentz refolosește un jurnal pentru reluare și refuzul avansării duplicate în Android și Web. J8 extrage prin `EngineParity` așteptările normalizate cu nume stabile pentru proprietar și comparație. [Harta executabilă Rentz](../rentz/verification/ATF_ExecutableTests.md#next-hand-after-resume) · [Implementarea J8](https://github.com/crististefanita/atf_j8/blob/e209ab60dc68a02d06d27116bade6a2b88f5a036/atf-governance/src/main/java/com/atf/governance/review/EngineParity.java) | Folosește aceeași intrare și stare publică așteptată pentru alegerea contractului și pasul forțat când o schimbare afectează ambele adaptoare. |

### Dovezile rulării găzduite `quick`

| Rulare | Commit | Rezultat |
|---|---|---|
| [Prima rulare](https://github.com/crististefanita/rentz/actions/runs/48338281791) | `358bef8` | 127 de cazuri · 5 aserțiuni eșuate · 3 erori |
| [După corecții](https://github.com/crististefanita/rentz/actions/runs/48341269283) | `f084d03` | 127 trecute · 12 rapoarte XML originale |
| [După publicarea testului pentru tura delegată](https://github.com/crististefanita/rentz/actions/runs/48342679478) | `ff2c491` | 127 trecute · 12 rapoarte XML originale |

- **Corecții** — lansatorul fixează directorul temporar la pornirea JVM, inclusiv pentru procesele Surefire. Reperul de acoperire folosește un tabel.
- **Verificare** — totalurile Maven și rezultatele XML corespund recipisei. Recipisa identifică sursa și enumeră amprentele celor 15 fișiere verificate după descărcare.
- **Domeniu** — `quick` acoperă selecția Maven pentru reguli, componente și guvernanță. Testele de ciclu de viață Android au propriile rapoarte JVM. [Workflow](../../.github/workflows/rentz-jvm-qualification.yml)

### Auditul de disponibilitate

- **0.36.0.** APK-ul semnat, checksum-ul și cele 13 fișiere originale au trecut verificarea portabilă. Recitirea RAG de după curățare a confirmat toate cele șapte porți locale pentru aceeași sursă. [Manifestul ediției](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) · [Verificarea offline](../rentz/delivery/ATF_Release.md#portable-release-dossier)

- **0.34.0.** Manifestul indică 766 de teste și trei mâini native complete, în ordinea Rentz, Levate și Whist. La audit, cele 11 originale externe lipseau de la căile declarate, iar APK-ul și checksum-ul lipseau din dosarul local. Dosarul de calificare rămâne incomplet. [Manifestul ediției 0.34.0](https://github.com/crististefanita/rentz/blob/47f17e951cb5f47ed0125017ea6b368e5b0528ff/release/0.34.0/release-validation.json)
- **Recuperare 0.34.0.** APK-ul și checksum-ul recuperate din copia arhivată a catalogului public corespund manifestului. Verificarea portabilă returnează `INCOMPLETE` cu toate cele 11 chei ale originalelor lipsă.
- **0.35.0.** APK-ul și checksum-ul au fost confruntate cu manifestul. Cele două originale Android recuperate corespund după dimensiune și SHA-256. Dosarul returnează `INCOMPLETE` cu celelalte 11 chei lipsă. Proba nativă rămâne deschisă și se leagă de SHA-256 al APK-ului semnat instalat. [Indexul dovezilor Android](../rentz/adapters/README.md#native-original-recovery)

### Acoperirea unitară a motorului

**P2 · Contractele motorului.** Suita de punctaj verifică izolat tabelele de premii, limitele numerice exacte și levatele invalide. Suita de seed-uri confruntă refuzul aliasurilor aceluiași generator și păstrarea seed-urilor originale pentru replay. Ambele suite intră în `quick` și `regression`. [Teste de punctaj](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreProfileUnitTest.java) · [Teste pentru seed-uri](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/deal/DealSeedUnitTest.java)

| JaCoCo 0.8.13 · ramuri | Înainte | Cu probele unitare |
| --- | ---: | ---: |
| `ScoreProfile` | 60/83 | 82/83 |
| `DealSeed` | 0/6 | 6/6 |
| `game-core` | 972/1.181 | 1.000/1.181 |

- **Comparație** — Pe sursa `2d19386`, toate cele 55 de fișiere de clasă de producție au același SHA-256. Maven a trecut cu 153 de cazuri înainte și 180 după.
- **Controale negative** — În copii izolate, acceptarea unui premiu nenul pentru ultimul loc face să eșueze testul nou de punctaj. Păstrarea biților superiori ai seed-ului face să eșueze ambele cazuri de alias.
- **Dovezi** — Directorul extern `validation/rentz-unit-coverage-0365` păstrează XML-urile JUnit, logurile, ambele rapoarte JaCoCo, amprentele claselor și controalele eșuate. Chess folosește aceeași comparație a identității claselor pentru persistență. [Revizuirea acoperirii în Chess](https://github.com/crististefanita/chess/blob/3725e81b10b79ff399456662c17d7307f1cbd566/atf-tests/README.md#persistence-coverage)

### Acoperirea decontării și a registrului public

Constructorul public `HandResult` verifică detaliile decontării. `PublicProgress.restore` verifică programul contractelor și fondul de puncte pe înregistrări controlate. Ambele suite intră în `quick` și `regression`. [Teste de decontare](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/HandScoringUnitTest.java) · [Teste pentru registru](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/progress/PublicProgressUnitTest.java)

| JaCoCo 0.8.13 · ramuri | Înainte | După |
| --- | ---: | ---: |
| `HandScoring.verify` | 18/28 | 28/28 |
| Predicatul de limită a locului din `verify` | 2/4 | 4/4 |
| `PublicProgress.restore` | 37/46 | 46/46 |
| `game-core` | 1.000/1.181 | 1.021/1.181 |

- **Comparație** — Reperul `f21740c` a rulat 180 de cazuri ale motorului. Noua selecție a rulat 205 cu același SHA-256 pentru fiecare dintre cele 55 de fișiere de clasă de producție.
- **Controale negative** — Un subtotal care depășește intervalul și un ultim contract ales pe nevăzute fac să eșueze câte un caz țintit în copii izolate.
- **Dovezi** — Directorul extern `validation/rentz-ledger-coverage-0365` păstrează XML-urile JUnit, logurile, recipisele și ambele rapoarte JaCoCo. Rularea de referință de pe GitHub are dovezi separate pentru Maven și Android JVM. [Quick CI de referință](https://github.com/crististefanita/rentz/actions/runs/48870305793)

### Proiecția comună a scorului în Quick

Aceeași proiecție alimentează Android și Web. Suita JVM izolată confruntă în `quick` rezultatele vechi fără detalii, ordinea de sosire invalidă și totalurile confirmate care lipsesc. Probele adaptoarelor continuă să verifice istoricul după repornire, localizarea și aspectul randat. [Suita proiecției](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java)

| JaCoCo 0.8.13 · ramuri | Înainte | După |
| --- | ---: | ---: |
| `ScoreSettlement.project` | 16/18 | 18/18 |
| `ScoreSettlement.isCompleteSeatOrder` | 7/10 | 10/10 |
| `game-core` | 1.021/1.181 | 1.026/1.181 |

- **Dovadă** — Reperul `3086cfc` a rulat 205 cazuri ale motorului. Cu schimbările din suita proiecției au rulat 209 pe aceleași 55 de fișiere de clasă de producție. Recipisele și rapoartele sunt în `validation/rentz-shift-left-3086cfc`.
- **Identitatea jurnalului** — `DealEndingUnitTest` verifică în Quick versiunile V1–V4, scrierea versiunii canonice și refuzul unei versiuni necunoscute. Pe aceleași 55 de fișiere de clasă de producție, JaCoCo arată 0/4 → 4/4 ramuri la `DealEnding.fromJournal` și 1.026/1.181 → 1.030/1.181 la `game-core`. Android verifică lipsa câmpurilor JSON și redă checkpoint-urile vechi. [Teste unitare](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/deal/DealEndingUnitTest.java) · [Redarea checkpoint-urilor vechi](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java)
- **Impact Android** — Publicarea testului ScoreSettlement a rulat toate cele 191 de cazuri ale aplicației cu selectorul vechi. Selectorul nou folosește `:game-core:test` pentru fișierele testelor motorului și păstrează calificarea aplicației pentru intrările acesteia și codul de producție. Comparația și recipisele traseelor sunt în `validation/rentz-android-selector-31319e1`. [Rularea de referință](https://github.com/crististefanita/rentz/actions/runs/48880954031) · [Harta sarcinilor și a dovezilor](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)

### Limitele setărilor de strategie în motor

Cele 19 cazuri unitare verifică limitele bugetului, validitatea coeficienților și opțiunile obligatorii. Componenta AI de joc verifică acțiunile legale, estimările finite și starea inițială a mesei. [Suita unitară](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java) · [Componenta AI de joc](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzAiTest.java)

| JaCoCo 0.8.13 · ramuri | Înainte | După |
| --- | ---: | ---: |
| `PolicySettings` | 17/28 | 28/28 |
| `game-core` | 1.030/1.181 | 1.041/1.181 |

- **Măsurare.** Motorul a rulat 214 cazuri la reperul `d6c9248` și 233 după, cu aceleași amprente pentru cele 55 de fișiere de clasă de producție. Acoperirea s-a păstrat în toate cele 126 de metode măsurate.
- **Traseul pe GitHub.** Comparația a inclus două fișiere de test ale motorului. Gradle a rulat 233 de cazuri prin `:game-core:test`, iar recipisa a consemnat zero cazuri ale aplicației. [Rularea și artefactele originale](https://github.com/crististefanita/rentz/actions/runs/48957232255)

### Shift-left măsurat cu JaCoCo

Ghidul ATF-AI leagă fiecare măsurare de sursă, clasele compilate, selecția executată și verdictul original. În Rentz am aplicat metoda pentru `SessionRepositoryTest`, pe bytecode-ul de producție păstrat din 0.36.0. [Ghidul de acoperire ATF-AI](https://github.com/crististefanita/ATF_AI/blob/edff91b9d9f643280ebdcf37a819def1eb5607fe/docs/quality/Test_Coverage.md)

```mermaid
flowchart LR
    accTitle: Mutarea contractului proprietarului revocat într-o probă JVM
    accDescr: JaCoCo indică ramura lipsă, testul compară proiecția salvată, iar controlul negativ verifică oracolul.
    MEASURE["Același bytecode · ramură lipsă"] -->|selectează| CASE["Publicare de la proprietar revocat"]
    CASE -->|verifică| ORACLE["Rezultat false și proiecție identică"]
    ORACLE -->|validează| VERIFY["Remăsurare și control negativ"]
```

<details>
<summary><strong>Legendă — reper, aserțiune și remăsurare</strong></summary>

- **Reper.** Aceeași clasă compilată stă la baza ambelor măsurători JaCoCo.
- **Aserțiune.** Proprietarul revocat primește un refuz, iar proiecția salvată rămâne identică.
- **Remăsurare.** Controlul negativ verifică dacă noul caz detectează absența gărzii.

</details>

| Selecție | JUnit | Ramuri în `publishIfCurrent` |
|---|---:|---:|
| Suita de componente inițială | 5 trecute | 1/2 |
| Cu regresia pentru proprietarul revocat | 6 trecute | 2/2 |

- **Traseul acceptat și cel refuzat** — proprietarul curent publică. Cel revocat primește `false`, iar octeții proiecției rămân identici.
- **Control negativ** — eliminarea gărzii proprietarului revocat într-o copie izolată face să eșueze cazul nou. Măsurarea folosește clasa de producție originală.
- **Domeniu** — contoarele aparțin unei metode și suitei selectate. Proba pe APK păstrează separat identitatea instalată și dovezile ei. Pentru remăsurare, folosește aceleași fișiere de clasă și același numitor. [Strategia](../rentz/verification/ATF_TestingStrategy.md#rulare-și-dovezi) · [Contoarele JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/counters.html)

Dovezile locale din `validation/rentz-036-comparison/repository-cohort-verified` includ amprentele claselor, logurile JUnit, XML-ul JaCoCo, datele de execuție și verdictul controlului negativ.

**Reper Android JVM pe `3ee3400`** · JaCoCo 0.8.13

| Măsură | Rezultat |
|---|---:|
| Suita normală debug | 185 trecute |
| Linii din aplicația Android | 1.664/2.835 (58,69%) |
| Ramuri din aplicația Android | 1.464/2.184 (67,03%) |

- Raportul modulului este `validation/rentz-036-comparison/android-jvm/jacoco.xml`.
- Suita completă atingea deja indirect ambele ramuri din `publishIfCurrent`. Cazul focalizat verifică refuzul și proiecția identică octet cu octet.

**Starea de ocupare publicată**

| Tura jucătorului | Ecran | Valoare așteptată pentru `busy` |
|---|---|---|
| Manuală | GAME | `false` |
| Delegată | GAME | `true` |
| Delegată | MENU | `false` |
| Pas forțat | GAME | `true` |

- **Probă de componentă** — publicarea păstrează starea salvată și nu programează execuții. Selecția JUnit a crescut de la 17 la 18 cazuri cu tura delegată și apoi la 19 cu pasul forțat. JaCoCo a măsurat 9/20, 13/20 și apoi 14/20 de ramuri în `SessionController.publish(String, boolean)` pe aceeași clasă de producție.
- **Control negativ** — eliminarea oricăreia dintre condiții dintr-o copie izolată face să eșueze cazul corespunzător. Rezultatele sunt în `validation/rentz-036-comparison`, în `controller-cohort` și `forced-pass-cohort`. [Testul controlerului](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java)

**Validarea comenzilor salvate**

| Comandă salvată | Modificări refuzate înainte de reluare |
|---|---|
| Dezvăluirea cărților | O carte sau indicatorul de joc pe nevăzute |
| Alegerea contractului | O carte sau lipsa contractului |
| Jucarea unei cărți | Lipsa cărții, un contract sau indicatorul de joc pe nevăzute |

- **Probă de componentă** — jurnalul original reface aceleași comenzi și aceeași observație. Selecția JUnit a crescut de la 10 la 11 teste trecute. Pe aceeași clasă de producție, JaCoCo a măsurat 14/21 → 21/21 de ramuri în `SessionCheckpoint.requirePayload`.
- **Control negativ** — eliminarea verificării indicatorului pentru PLAY face să eșueze cazul nou. Cele două rapoarte XML JaCoCo și eșecul izolat sunt în `validation/rentz-036-comparison/checkpoint-command-cohort`. [Scenariul executabil](../rentz/verification/ATF_ExecutableTests.md#saved-commands)
