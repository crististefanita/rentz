# Harta testelor executabile Rentz

## Pe scurt

Fiecare scenariu leagă metode executabile de rezultate observabile și oferă o comandă focalizată pentru fiecare runner implicat. Cazul negativ verifică un refuz, un rezultat care trebuie amânat sau o acțiune neeligibilă și precizează ce stare se păstrează.

## Scenarii

Rulează fiecare comandă PowerShell din rădăcina proiectului, cu dependențele disponibile local. Maven selectează metode din `game-core`. Gradle selectează metode din `:app:testDebugUnitTest` și folosește SDK-ul Android pentru compilare, iar testele rulează pe JVM locală.

| Zonă | De unde pornești |
|---|---|
| Motor și reguli | [Alegerea contractului](#contract-choice) · [Pasul forțat](#forced-pass) · [Închiderea levatei](#closing-the-trick) · [Punctajul confirmat](#confirmed-scoring) · [Mutarea ilegală](#illegal-move) |
| Sesiune | [Reluarea progresului la realizări](#resuming-achievements) · [Jocul Automat](#automatic-play) · [Mâna următoare](#next-hand) · [Comenzile salvate](#saved-commands) |
| Jurnale comune Web–Android | [Punctaj și istoric](#web-android-score-history) · [Finalul Rentz](#rentz-finish-journal) · [Contracte cu levate](#trick-contract-journals) · [Mâna următoare după reluare](#next-hand-after-resume) |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: De la cazul selectat la dovada originală
    accDescr: Cazul selectat exercită API-ul public. Aserțiunea urmărește tranziția confirmată sau refuzul, iar runnerul consemnează rezultatul original.
    CASE["Caz selectat"]
    API["API public"]
    ACCEPTED["Tranziție"]
    REFUSED["Refuz + stare"]
    ASSERT["Aserțiune"]
    ORIGINAL["Rezultat original"]
    CASE -->|aplică| API
    API -->|acceptă| ACCEPTED
    API -->|refuză| REFUSED
    ACCEPTED -->|compară| ASSERT
    REFUSED -->|compară| ASSERT
    ASSERT -->|consemnează| ORIGINAL
```

<details>
<summary><strong>Legendă — Cum verifici un caz selectat</strong></summary>

- **Caz de test.** Stabilește starea așteptată înainte de a exercita API-ul. Compară tranziția confirmată sau refuzul și starea observată după acesta.
- **Runner.** Verifică numele metodelor și verdictele în rezultatul original. O metodă cu jurnal poate acoperi mai multe mărimi de masă, deci numărul cazurilor poate diferi de numărul metodelor.

</details>

<a id="contract-choice"></a>
### Alegerea contractului

- **Pozitiv.** [`RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · Jucătorul care alege deschide jocul pentru fiecare contract, la mese de 3–6 locuri.
- **Negativ.** [`RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzRulesTest.java) · După ce cărțile au fost arătate, alegerea pe nevăzute este refuzată și observația rămâne identică.

- **Admiterea comenzii.** [Probele unitare](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/command/RentzCommandUnitTest.java) verifică locul inițial invalid, alegerea făcută de alt jucător și a doua alegere după începerea jocului. Refuzul păstrează observațiile tuturor locurilor.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize,ro.rentzlab.core.RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState' test
~~~

<a id="forced-pass"></a>
### Pasul forțat

- **Pozitiv.** [`RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · După as, dacă lista de cărți jucabile este goală, pasul schimbă jucătorul și păstrează masa și punctajul.
- **Negativ.** [`RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · Dacă există o carte jucabilă, pasul este refuzat și observația rămâne identică.

- **Admiterea comenzii.** [Probele unitare](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/command/RentzCommandUnitTest.java) verifică actorul, faza și contractul. Pasul forțat consemnează dimensiunea tablei și mută tura fără să mute cărți.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation,ro.rentzlab.core.RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard' test
~~~

Folosește un singur selector unitar pentru ambele comenzi.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=RentzCommandUnitTest' test
~~~

<a id="closing-trick"></a>
<a id="closing-the-trick"></a>
### Închiderea levatei

- **Pozitiv.** [`RentzSequenceTest#publicEventsKeepActorAndBoardContextAfterACompletedTrick`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · După a patra carte, levata se eliberează, iar jurnalul păstrează actorii și cărțile.
- **Negativ.** [`RentzSequenceTest#incompleteWhistTrickKeepsItsCardsAndAwardsNothing`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · După trei cărți, levata rămâne pe masă și punctajul este încă zero.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzSequenceTest#publicEventsKeepActorAndBoardContextAfterACompletedTrick,ro.rentzlab.core.RentzSequenceTest#incompleteWhistTrickKeepsItsCardsAndAwardsNothing' test
~~~

<a id="confirmed-scoring"></a>
### Punctajul confirmat

- **Pozitiv.** [`ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java) · Rândurile urmează ordinea sosirii și păstrează punctele mâinii, totalul și contribuțiile fiecărui loc.
- **Negativ.** [`ScoreSettlementTest#eachSeatRequiresBothConfirmedValues`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java) · Punctajul este refuzat când lipsește o valoare confirmată pentru un loc.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions,ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues' test
~~~

<a id="saved-commands"></a>
### Comenzile salvate

- **Pozitiv.** [`SessionJsonValidationTest#commandFieldsAreTypedAndIrrelevantPayloadIsRefused`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · Restaurarea jurnalului WHIST original reproduce observația de după cartea de deschidere.
- **Negativ.** [`SessionJsonValidationTest#rejectsWrongPayloadForOtherwiseLegalSavedCommands`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · În fiecare dintre cele șapte variante, un singur câmp schimbat provoacă un refuz la citirea salvării, înainte de reluare. Originalul reface același jurnal și aceeași observație.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.SessionJsonValidationTest.commandFieldsAreTypedAndIrrelevantPayloadIsRefused' --tests 'ro.rentzlab.app.SessionJsonValidationTest.rejectsWrongPayloadForOtherwiseLegalSavedCommands'
~~~

<a id="resuming-achievements"></a>
### Reluarea cu progresul realizărilor

- **Pozitiv.** [`RentzPublicJournalTest#manualCaptureReachesScoreAndOneSavedVisibleTactic`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzPublicJournalTest.java) · Captura manuală afișează 1/1. Reluarea și repetarea comenzii păstrează un singur credit.
- **Negativ.** [`RentzPublicJournalTest#delegatedCaptureRetainsTheTacticButDoesNotUnlockTheManualGoal`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzPublicJournalTest.java) · Captura delegată păstrează tactica și lasă obiectivul manual la 0/1.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzPublicJournalTest.manualCaptureReachesScoreAndOneSavedVisibleTactic' --tests 'ro.rentzlab.app.lifecycle.RentzPublicJournalTest.delegatedCaptureRetainsTheTacticButDoesNotUnlockTheManualGoal'
~~~

<a id="illegal-move"></a>
### Mutarea ilegală

- **Pozitiv.** [`RentzBoundaryTest#followingLeadSuitAdvancesWithoutClosingTrick`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · Cartea de culoarea cerută intră în levată și mută tura la următorul loc.
- **Negativ.** [`RentzBoundaryTest#offSuitOwnedForeignAndOutOfDeckCardsAreRefusedBeforeMutation`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · Cartea de altă culoare, a altui jucător sau din afara pachetului este refuzată fără schimbarea observației ori a istoricului.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#followingLeadSuitAdvancesWithoutClosingTrick,ro.rentzlab.core.RentzBoundaryTest#offSuitOwnedForeignAndOutOfDeckCardsAreRefusedBeforeMutation' test
~~~

<a id="automatic-play"></a>
### Jocul Automat

- **Pozitiv.** [`AutoPlayComponentTest#optInMakesOneLegalChoiceAtTheSelectedDifficulty`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) · Activarea salvează o singură alegere legală la dificultatea selectată.
- **Negativ.** [`AutoPlayComponentTest#switchingOffRejectsAQueuedChoiceAndReturnsTheSameTurnToThePlayer`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) · Oprirea înainte de livrare refuză alegerea programată și redă aceeași tură jucătorului.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.AutoPlayComponentTest.optInMakesOneLegalChoiceAtTheSelectedDifficulty' --tests 'ro.rentzlab.app.lifecycle.AutoPlayComponentTest.switchingOffRejectsAQueuedChoiceAndReturnsTheSameTurnToThePlayer'
~~~

<a id="next-hand"></a>
### Mâna următoare

- **Pozitiv.** [`RentzBoundaryTest#nextHandAfterOneSettledTrickPreservesScoreAndHistory`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · După decontare, mâna a doua începe cu următorul jucător la alegere și păstrează totalul și istoricul.
- **Negativ.** [`RentzBoundaryTest#nextHandBeforeSettlementPreservesTheCurrentTrick`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · Cererea făcută în timpul levatei este refuzată. Observațiile și istoricul rămân identice.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#nextHandAfterOneSettledTrickPreservesScoreAndHistory,ro.rentzlab.core.RentzBoundaryTest#nextHandBeforeSettlementPreservesTheCurrentTrick' test
~~~

<a id="web-android-score-history"></a>
### Punctaj și istoric Web–Android

- **Pozitiv.** [`RentzScoreHistoryJournalTest#confirmsDeltaTotalAndHistoryAfterResume`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Închiderea mâinii a doua afișează separat punctele mâinii și totalul, în ordinea locurilor. Reluarea păstrează cele două rânduri din istoric, iar repetarea ultimei cărți nu adaugă un rând.
- **Negativ.** [`RentzScoreHistoryJournalTest#rejectsEarlyAdvanceWithoutChangingConfirmedHistory`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Cererea de a avansa prea devreme păstrează starea salvată și primul rând din istoric. Mâna a doua rămâne fără punctaj confirmat.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · Adaptorul Pages verifică aceleași valori și aceeași ordine a rândurilor. Verifică și HTTP 400 la avans prematur și 409 la repetarea unei mutări cu revizie veche, fără checkpoint nou în ambele răspunsuri.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.confirmsDeltaTotalAndHistoryAfterResume' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.rejectsEarlyAdvanceWithoutChangingConfirmedHistory'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -ScoreHistoryOnly
~~~

Pentru comanda Web, setează `$browserWork` la o cale absolută de ieșire în afara surselor.

<a id="rentz-finish-journal"></a>
### Finalul Rentz la 3–6 jucători

- **Pozitiv.** [`RentzScoreHistoryJournalTest#rentzFinishPreservesPlacesAwardsAndHistoryAfterResume`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Ultima acțiune confirmă ordinea așteptată a sosirii. Numai ultimul jucător primește zero puncte pe mână. După reluare, detaliile păstrează ordinea sosirii, iar singurul rând din istoric rămâne în ordinea locurilor.
- **Negativ.** [`RentzScoreHistoryJournalTest#rentzFinishRejectsAdvanceBeforeTheLastAction`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Cererea de a începe următoarea mână înaintea ultimei mutări lasă punctajul neconfirmat, istoricul gol și jurnalul salvat neschimbat.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · Adaptorul Pages verifică aceleași patru jurnale, inclusiv refuzul avansării premature și al unei comenzi de închidere cu revizie veche, fără checkpoint nou.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.rentzFinishPreservesPlacesAwardsAndHistoryAfterResume' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.rentzFinishRejectsAdvanceBeforeTheLastAction'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -RentzFinishOnly
~~~

<a id="trick-contract-journals"></a>
### Cele șapte contracte cu levate

- **Pozitiv.** [`RentzScoreHistoryJournalTest#trickContractsPreserveScoreAndHistoryAfterResume`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Cele 28 de jurnale acoperă șapte contracte la patru mărimi de masă. Ultima carte legală confirmă scorul. Reluarea păstrează punctele mâinii și totalul fiecărui loc, eticheta contractului și ordinea mâinilor în istoric.
- **Negativ.** [`RentzScoreHistoryJournalTest#trickContractsRejectAdvanceBeforeTheLastCard`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Încercarea de a avansa când mai rămâne o carte de jucat păstrează checkpoint-ul și rândurile anterioare, fără să confirme punctajul. Repetarea cărții finale după decontare nu adaugă un al doilea rezultat.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · Adaptorul Pages verifică aceleași 28 de jurnale, inclusiv răspunsul HTTP 400 la avansarea prematură și 409 la o mutare finală cu revizie veche. Niciun răspuns nu furnizează un checkpoint nou.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.trickContractsPreserveScoreAndHistoryAfterResume' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.trickContractsRejectAdvanceBeforeTheLastCard'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -TrickContractsOnly
~~~

<a id="next-hand-after-resume"></a>
### Mâna următoare după reluare

- **Pozitiv.** [`RentzScoreHistoryJournalTest#nextHandAfterResumeRotatesChooserAndKeepsTotals`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · La 3–6 jucători, reia jocul de la punctajul confirmat și pornește mâna următoare. Verifică rândul ultimului bot și revenirea la locul 0, contractele rămase pentru jucător și păstrarea totalurilor și istoricului în ordinea locurilor.
- **Negativ.** [`RentzScoreHistoryJournalTest#nextHandRejectsDoubleAdvanceAndPreviouslyUsedContract`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · La fiecare mărime de masă, o a doua avansare sau refolosirea unui contract consumat de jucător este respinsă. Mâna curentă, opțiunile, totalurile, istoricul confirmat și checkpoint-ul rămân neschimbate.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · Pages verifică alegerea salvată a botului și opțiunile jucătorului după reluare. O avansare cu revizie veche primește HTTP 409. O avansare repetată cu revizia curentă sau o alegere consumată primește HTTP 400 fără checkpoint nou.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.nextHandAfterResumeRotatesChooserAndKeepsTotals' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.nextHandRejectsDoubleAdvanceAndPreviouslyUsedContract'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -NextHandOnly
~~~

## Citirea rezultatului

| Runner | Rezultatul original | Ce verifici |
|---|---|---|
| Maven | `rentz-lab-app/game-core/target/surefire-reports/` | Metodele indicate au rulat fără eșecuri ori omisiuni. Alegerea contractului produce cinci invocări, inclusiv refuzul. |
| Gradle Android JVM | `rentz-lab-app/app/build/test-results/testDebugUnitTest/` | Ambele metode selectate au rulat fără eșecuri ori omisiuni. O metodă poate parcurge mai multe cazuri din jurnal. |
| Pages pe JVM | Ieșirea comenzii PowerShell focalizate și codul de ieșire | Selectorul a rulat jurnalul dorit și a afișat toate cazurile acoperite. Pentru mâna următoare după reluare, verifică mesele cu 3, 4, 5 și 6 locuri. |

Consultă [dovezile din strategie](ATF_TestingStrategy.md#rulare-și-dovezi) când schimbarea cere și o probă de platformă sau de release.

## Întreținere

- Păstrează rezultatele observabile lângă metodele legate și folosește un singur selector exact și copiabil pentru fiecare scenariu.
- [Guvernanța hărții](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) verifică sursa și declarația JUnit a ambelor metode. Verifică și că selecția Maven sau Gradle conține exact metodele afișate.
- [Strategia de testare](ATF_TestingStrategy.md) arată când merită adăugată o probă la nivel de adaptor sau de platformă.
