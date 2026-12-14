# Strategia de testare Rentz

## Pe scurt

Alege cea mai restrânsă graniță de test care face vizibil comportamentul modificat. Extinde proba când cerința depinde de mediul real de execuție, de randare sau de artefactul instalat. Fiecare rezultat trebuie să identifice cazul, observația și rularea din care provine.

[Matricea modul × nivel](ATF_TestMatrix.md) · [Ghidul de testare](ATF_TestingGuide.md) · [Harta testelor executabile](ATF_ExecutableTests.md) · [Colecții și guvernanță](ATF_Qualification.md) · [Acceptanță Android](../adapters/ATF_Android.md) · [Ediția publicată și dovezile ei](../../../artifacts/README.md)

## Alegerea nivelului

| Nivel | Contract și punct de intrare |
| --- | --- |
| Unitar | Un calcul izolat sau o decizie pe intrări controlate. <br> Folosește suita JVM a modulului responsabil. [Motorul de joc](../../../rentz-lab-app/game-core/README.md) verifică profilurile de punctaj, seed-urile distribuției, detaliile decontării și refacerea registrului public prin cazuri unitare izolate. |
| Componentă | O graniță publică, cum ar fi o comandă legală, o proiecție a stării, un codec sau un adaptor de randare, cu intrări controlate și rezultat observabil. <br> Folosește [colecția de regresie](ATF_Qualification.md#colecții-și-populații) pentru Maven și Android JVM sau selecția de componente JVM a [adaptorului Web](../../../atf-ui-browser/README.md). |
| Integrare | Colaboratori reali sau o graniță de împachetare, cum ar fi redarea prin motor, reconcilierea rapoartelor sau pachetul Web compilat. <br> Folosește [arena offline](../game/ATF_Learning.md), [calificarea](ATF_Qualification.md) sau [verificările buildului Web](../../../atf-ui-browser/README.md#compilare-și-verificări-locale). |
| E2E | O acțiune a utilizatorului și efectul ei vizibil pe un APK identificat sau pe pagina construită. <br> Pentru Android, folosește [parcursul de livrare](../delivery/ATF_Release.md#ordinea-calificării-android-curente) sau o [probă țintită pe dispozitiv](../adapters/ATF_Android.md). Pentru Web, folosește [parcursul într-un browser real](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp). |

Un caz focalizat se oprește la prima stare care dovedește regula sau refuzul. Selecția nativă de release rulează pe un build UI de test cu identitate verificată.

<a id="change-to-evidence"></a>
### De la schimbare la dovadă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: De la schimbarea observabilă la dovadă
    accDescr: Prima verificare folosește cea mai restrânsă frontieră care poate observa rezultatul. Adaugă o probă pe dispozitiv sau în browser pentru comportamentele de platformă.
    CHANGE["Schimbare de comportament"]
    OWNER{"Ce frontieră o poate dovedi?"}
    HOST["Test unitar sau de componentă"]
    PLATFORM["Atingere, randare sau relansare"]
    PROOF["Rezultat așteptat și observație originală"]
    CHANGE -->|definește observația| OWNER
    OWNER -->|izolează contractul| HOST
    OWNER -->|cere runtime real| PLATFORM
    HOST -->|verifică contractul| PROOF
    PLATFORM -->|consemnează proba| PROOF
```

<details>
<summary><strong>Legendă — Când cere o schimbare dovezi de pe platformă?</strong></summary>

- **Probe pe gazdă.** Pornește de la un test unitar pentru un calcul izolat, de la o componentă pentru un contract API sau de la integrare pentru colaboratori reali ori intrări împachetate.
- **Probă pe platformă.** Adaugă o rulare țintită pentru atingere, rasterizare, repornirea procesului sau persistența în browser. Păstrează identitatea artefactului și observația originală.
- **Ambele căi.** Notează rezultatul așteptat și prima observație care îl dovedește. Asociază un caz legal cu un caz de refuz când contractul poate respinge acțiunea.

</details>

[Punctajul confirmat](ATF_ExecutableTests.md#confirmed-scoring) · [Mâna următoare după reluare](ATF_ExecutableTests.md#next-hand-after-resume) · [Acceptanța Android](../adapters/ATF_Android.md#livrabile-și-limite)

### Alege proba minimă pentru o schimbare

| Schimbare | Prima verificare și continuarea |
| --- | --- |
| Reguli, pas forțat sau scor | Rulează cazul legal și cazul respins din [harta executabilă](ATF_ExecutableTests.md). Verifică scorul și starea care trebuie păstrată la refuz. <br> **Extinde când.** Schimbarea afectează și rezultatul văzut de jucător sau restaurarea lui. |
| Masă, meniu sau gesturi | Verifică geometria sau tranziția în componentă. Folosește aceeași intrare și același oracol independent pentru Android și Web când au același contract. [Jurnalul comun](#același-jurnal-în-android-și-web) <br> **Extinde când.** Cerința depinde de randare, atingere, focus, font sau ritm. Observă profilul afectat în rendererul său. |
| Formatul salvării, reluare sau realizări | La o schimbare de format, restaurează un jurnal valid și modifică un singur câmp pe rând. Verifică refuzul la citire și starea refăcută din original. [Comenzile salvate](ATF_ExecutableTests.md#saved-commands) Pentru reluare și realizări, verifică avansarea prematură sau creditul duplicat prin adaptorul de producție. <br> **Extinde când.** Cerința depinde de repornirea procesului, stocarea Android sau persistența în browser. |
| Documentație sau raport | Rulează guvernanța factuală pentru afirmații. La schimbarea raportării, verifică identitatea recepției și rezultatele originale. [Reconciliere editorială](ATF_Qualification.md#reconcilierea-unei-revizii-editoriale) <br> **Extinde când.** S-au schimbat intrările testate sau artefactul. Califică perimetrul executabil afectat pe candidat. |

Notează cazul selectat, observația așteptată și motivul pentru care granița aleasă o poate produce. Pentru comportamentul comun Android și Web, compară ambele adaptoare cu aceleași așteptări independente. Adaugă o observație din renderer când schimbarea afectează modul în care se vede rezultatul.

## Când mutăm o verificare

Pornește de la aserțiune. Separă calculul rezultatului de gestul, randarea sau reluarea prin care îl observă utilizatorul.

```mermaid
flowchart LR
    accTitle: Alegerea probei pentru o aserțiune
    accDescr: O aserțiune care depinde de Android rămâne pe dispozitiv. Pe gazdă alegem între regulă izolată, contract de componentă și colaborare reală.
    CLAIM["Aserțiune"] -->|cere| DEVICE{"Efect nativ?"}
    DEVICE -->|da| NATIVE["Probă pe dispozitiv"]
    DEVICE -->|nu| RULE{"Regulă izolată?"}
    RULE -->|da| UNIT["Unitar"]
    RULE -->|nu| JOINT{"Colaborare între module?"}
    JOINT -->|contract izolat| COMPONENT["Componentă"]
    JOINT -->|colaborare| INTEGRATION["Integrare"]
```

<details>
<summary><strong>Legendă — Ce mutăm și ce păstrăm</strong></summary>

- **Aserțiune.** Notează invariantul, intrarea, calea exercitată și oracolul. Pentru proba mutată, păstrează un caz care ar eșua dacă regula dispare și un caz valid vecin.
- **Frontieră exercitată.** Verifică rezultatul pur în memorie, contractul cu fișier sau proiecție într-o componentă și acordul dintre participanți reali într-o integrare. De exemplu, comparația unei valori este o probă locală, iar reconcilierea suitei cu XML și Extent exercită lanțul de dovezi.
- **Probă pe dispozitiv.** Păstrează traseul reprezentativ pentru atingere, afișare, navigare și reluare după repornire. Pentru o cerință mixtă, verifică valorile și cazurile de margine offline, apoi efectul nativ pe APK-ul candidat.

</details>

Actualizează împreună selecția, fixture-ul RAG și [controlul schimbării testelor](ATF_Qualification.md#revizuirea-unei-schimbări-de-test). Compară apoi ce dovedește fiecare probă înaintea calificării.

| Invariant | Componentă și Android |
| --- | --- |
| Catalogul Greu conține obiectivele corecte în ordine | [Test catalog](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementFullCatalogComponentTest.java) confruntă populația, ordinea, etichetele RO/EN și identitățile rândurilor cu catalogul. <br> **Android.** Traseul deschide Antrenament, aplică filtre prin dialog, verifică starea goală, deschide un rezultat și revine după resetare. |
| Help prezintă premiile Rentz pentru locurile reale | [Test premii](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) verifică matricea de premiere pentru 3–6 jucători și descrierile RO și EN. <br> **Android.** Sanity-ul focalizat verifică deschiderea, afișarea și accesibilitatea unor premii reprezentative, apoi revenirea în meniu. |
| Titlul se acordă numai după o partidă confirmată | [Test credit](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java) confruntă cheia salvată pentru o partidă în curs și pentru locul întâi confirmat. [Test reluare](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java) verifică refuzul și după reluarea unei mâini jucate. <br> **Android.** Traseul dovedește creditul manual, progresul asistat și păstrarea progresului după repornire. |

### Măsoară aserțiunea cu JaCoCo

| Pas | Dovada de păstrat |
| --- | --- |
| Identifică ramura | Numește metoda de producție și rezultatul observabil pe care cazul trebuie să-l verifice direct. |
| Repetă măsurarea | Folosește aceleași fișiere de clasă și aceeași versiune JaCoCo. Notează pentru metodă ramurile acoperite și totalul, apoi cazurile trecute înainte și după schimbarea testului. |
| Verifică aserțiunea | Rulează cazul nou pe o copie izolată din care ai eliminat condiția. Păstrează eșecul așteptat alături de logurile JUnit și de XML-ul JaCoCo original. |

<a id="rentz-component-evidence"></a>

| Schimbare | Dovadă directă |
| --- | --- |
| Rejucarea publică | Reia prima levată și un pas forțat la Rentz. Refuză alt actor, alt set de cărți legale sau alte puncte decontate. [Probe unitare de evaluare](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionEvaluatorUnitTest.java) · [Componente de eșantionare](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionMomentsTest.java) |
| Reluarea mesei | Confruntă scorul și trecerea la mâna următoare prin [jurnalul comun](#next-hand-after-resume). Exercită comenzile invalide și proprietarii revocați în [testele checkpoint-ului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) și [testele controlerului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java). |

## Alegerea probelor Android

- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.

Runnerul respinge repetarea unui contract în această secvență.

| Scenariu | Verificare pe gazdă și probă Android |
| --- | --- |
| Trei contracte consecutive | Tranzițiile de actor și punctajul se verifică prin observații simulate. Replay-ul independent verifică comenzile și rezultatele. <br> **Android.** Calificarea obligatorie înaintea release-ului verifică gesturile, geometria și reluarea în același APK. |
| Mese de 3, 5 și 6 locuri | JVM verifică geometria și leagă premiile de ordinea observabilă a terminării. Ierarhiile simulate verifică poziția marcajului și resping chenare suprapuse sau locuri duplicate la decontare. <br> **Android.** `-SeatExtremes` verifică poziția randată și prima atingere în Rentz și Levate. [Controale cu mock-uri](../../../atf-tests/tools/test-ui-selectors.ps1) |
| Final de mână Rentz la 3, 5 și 6 locuri | Mock-urile resping un actor grăbit, o comandă dublă, o continuare duplicată și scorul afișat înainte de decontare. Proiecția limitează indicele la banda vizibilă. <br> **Android.** `-TableEndings` măsoară pauza reală, verifică prezența rangului și culorii în PNG și compară ruta de scor cu tabla terminală. |
| Sosire, colectare și ecran scund | Ceasul controlat verifică durata, păstrarea premiilor în așteptare și lipsa reluării la redesenare. Un oracol după culoarea de plecare verifică locul de colectare. <br> **Android.** `-TableEndings -ShortTables` verifică ordinea cadrelor și geometria efectivă la 3, 5 și 6 locuri. |
| Scor compact | Proiecția verifică spațiul, ordinea locurilor și valorile cu semn. <br> **Android.** O schimbare a poziționării, a textului sau a densității cere proba nativă focalizată. |
| Istoric, detalii și schimbarea înălțimii | Componentele acoperă modelul, punctajele, totalurile, jurnalul de 48 de mâini și rândurile din pagini suprapuse. <br> **Android.** Modificări la scroll, atingere, schimbarea ferestrei sau integrarea antetului fix. |
| Ajutor, catalog și profil | Conținutul, filtrele, eligibilitatea și persistența au probe offline. <br> **Android.** Modificări la navigare, tastatură, accesibilitate sau afișarea dialogului. |
| Marcaje Rentz și colectarea levatei | Motorul și proiecția verifică legalitatea, marcajele și starea salvată. <br> **Android.** Modificări la raster, ritm, reatașarea după relansare sau așezarea cărților. |

Probele focalizate se aleg după interacțiunea afectată. Nativul păstrează gesturile, capturile și dovada reluării procesului. [Opțiunile runnerului](../adapters/ATF_Android.md#livrabile-și-limite)

## Anatomia unui test auditabil

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: De unde vine verdictul unui caz auditabil
    accDescr: Acțiunea produce observația, iar o regulă independentă furnizează așteptarea. Runnerul consemnează rezultatul aserțiunii înainte de reconcilierea raportului.
    ACTION["Scenariu și acțiune"]
    OBSERVED["Valoare sau stare observată"]
    ORACLE["Așteptare independentă"]
    ASSERT["Aserțiunea cazului"]
    ORIGINAL["XML sau recipisă originală"]
    EXTENT["Reconciliere Extent la publicare"]
    ACTION -->|produce| OBSERVED
    OBSERVED -->|furnizează observația| ASSERT
    ORACLE -->|furnizează așteptarea| ASSERT
    ASSERT -->|consemnează cazul| ORIGINAL
    ORIGINAL -->|fundamentează reconcilierea| EXTENT
```

<details>
<summary><strong>Legendă — De la valorile observate la rezultatul original</strong></summary>

- **Aserțiune.** Datele de test și acțiunea produc observația. Oracolul independent furnizează așteptarea.
- **Rezultat original.** Citește XML-ul Maven sau Gradle, ieșirea probei Pages ori receipt-ul Android, în funcție de runner.
- **Extent.** Când publici raportul, reconcilierea confruntă cazurile și verdictele cu rularea originală.

</details>

- Folosește același contract de verificare când rulezi cazul singur și când îl descoperă suita.
- Folosește mock-uri la frontierele procesului, stocării sau UI. Pentru reguli de joc, exercită motorul și păstrează oracolul independent.
- Păstrează în raport intrarea relevantă, așteptarea și valoarea observată. Confruntă raportul cu XML-ul sau receipt-ul Android al acelei rulări.

## Scenarii ca documentație executabilă

Un scenariu explică precondiția, acțiunea și rezultatul pe care utilizatorul îl poate observa. Testele de domeniu explică punctajul, iar testele de componentă explică deciziile aplicației și starea proiectată.

| Parcurs | Verificare executabilă și limită |
| --- | --- |
| Alege un contract, joacă manual sau automat și ajungi la scor | [Cadrul mesei](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/table/presentation/RentzTablePresentationTest.java) verifică blocarea intrării, pasul forțat, tranziția la scor și revenirea la masă. <br> **Limită.** Efectul randat și gesturile țin de acceptanța Android. |
| Reconstruiești istoricul după reluare | [Testul de replay](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/score/RentzHistoryReplayTest.java) urmărește mâinile din jurnal și confruntă scorul și istoricul cu rezultatul reconstituit. <br> **Limită.** Persistența reală și reluarea după restart au probele dedicate Android. |
| Acorzi credit unei tactici și arăți progresul | [Faptele din levate](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementTacticsTest.java) pornesc din cărți și ordine de joc. [Testele progresului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java) verifică eligibilitatea și păstrarea creditului. <br> **Limită.** Un exemplu bazat pe fapte injectate califică eligibilitatea, iar extracția faptelor are propria probă. |

[Harta testelor executabile](ATF_ExecutableTests.md) leagă alegerea contractului, mutările, levata, punctajul și tranzițiile sesiunii de metode exacte și de comenzi JVM.

### Același jurnal în Android și Web

[Jurnalul comun](../../../rentz-lab-app/app/src/test/resources/rentz/ten-clubs-journal.json) conține doar comenzi confirmate și așteptările scenariului. Ambele adaptoare pornesc înaintea ultimei cărți a levatei. Verifică refuzul trecerii premature, apoi câștigarea levatei cu zecele adversarului, punctajul în ordinea locurilor, istoricul și creditul păstrat după reluare.

În Android, aceeași carte cu origine delegată păstrează faptul tactic, iar obiectivul manual rămâne blocat.

| Platformă | Test | Intrare |
|---|---|---|
| Android | [Test jurnal Android](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzPublicJournalTest.java) | Controllerul, checkpointul și modelele folosite la scor și Realizări, cu un depozit în memorie. |
| Web | [Test jurnal Web](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzPublicJournalComponentTest.java) | Comenzile locale Pages, checkpointul Web și datele efectiv trimise către istoricul și catalogul paginii. |

Rulează verificarea Android din `rentz-lab-app/`, unde se află wrapperul Gradle.

~~~powershell
.\gradlew.bat :app:testDebugUnitTest --tests '*RentzPublicJournalTest'
~~~

Rulează verificarea Web din rădăcina proiectului. Setează `$browserWork` la o cale absolută de ieșire în afara surselor.

~~~powershell
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -ComponentsOnly
~~~

<a id="shared-score-history"></a>
### Un jurnal pentru punctaj și istoric

Scenariul începe înaintea ultimei cărți din mâna a doua.

Ana câștigă 100 în prima mână. În mâna a doua, Alex ia regele de cupă și pierde 100. Ana are atunci 0 puncte pe mână și totalul rămâne 100, astfel încât inversarea coloanelor este detectată.

[Jurnal comun de punctaj și istoric](../../../rentz-lab-app/app/src/test/resources/rentz/score-history-journal.json) · [Selectori exacți și cazuri negative](ATF_ExecutableTests.md#web-android-score-history)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Cum verifică două reluări același scor și istoric
    accDescr: Android și Web reiau același jurnal și proiectează separat scorul și istoricul. Fiecare rezultat se compară cu rândurile fixe, inclusiv după reluare și la repetarea acțiunii.
    FIXTURE["Jurnal salvat comun"]
    ANDROID["Reluare Android"]
    WEB["Reluare Web"]
    ACTUAL["Proiecții de scor și istoric"]
    EXPECTED["Puncte cu semn și totaluri fixe"]
    CHECK["Aserțiuni la finalizare și reluare"]
    FIXTURE -->|alimentează| ANDROID
    FIXTURE -->|alimentează| WEB
    ANDROID -->|proiectează| ACTUAL
    WEB -->|proiectează| ACTUAL
    ACTUAL -->|furnizează ambele rezultate| CHECK
    EXPECTED -->|definește rândurile| CHECK
```

<details>
<summary><strong>Legendă — Un jurnal pentru punctaj și istoric</strong></summary>

- **Înainte de decontare.** Avansarea prematură păstrează primul rând, iar punctajul mâinii curente rămâne ascuns.
- **După decontare și reluare.** Ambele adaptoare păstrează aceleași două rânduri, ordinea jucătorilor, punctele cu semn și totalurile. O comandă repetată nu adaugă un rând.

- Ambele adaptoare compară rezultatul cu aceleași rânduri stabilite independent.

</details>

<a id="rentz-finish-evidence"></a>
### Ordinea sosirii în Rentz și istoricul restaurat

Pentru fiecare masă de trei până la șase jucători, reia un jurnal fix de Rentz până la ultima mutare. Fixture-ul consemnează ordinea așteptată a sosirii și premiile profilului curent. Ordinea premiilor este distinctă de ordinea locurilor din tabelul de scor și din istoric.

[Jurnale comune pentru 3–6 jucători](../../../rentz-lab-app/app/src/test/resources/rentz/rentz-finish-journal.json) · [Selectori focalizați pentru Android și Web](ATF_ExecutableTests.md#rentz-finish-journal)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Ce confirmă încheierea unei mâini de Rentz
    accDescr: Avansarea prematură lasă mâna deschisă. Ultima acțiune confirmă premiile în ordinea sosirii, iar istoricul păstrează ordinea locurilor și un singur rând după reluare.
    FIXTURE["Prefix salvat · 3–6 locuri"]
    EARLY["Avansare prematură"]
    CLOSE["Ultima acțiune legală"]
    HIDDEN["Puncte încă neconfirmate"]
    AWARDS["Premii în ordinea sosirii"]
    HISTORY["Un rând în ordinea locurilor"]
    RESUME["Același istoric după reluare"]
    FIXTURE -->|fixează mâna deschisă| EARLY
    FIXTURE -->|alimentează ultima acțiune| CLOSE
    EARLY -->|păstrează mâna deschisă| HIDDEN
    CLOSE -->|confirmă ordinea sosirii| AWARDS
    CLOSE -->|înregistrează pe locuri| HISTORY
    HISTORY -->|reia o singură dată| RESUME
```

<details>
<summary><strong>Legendă — Ordinea sosirii în Rentz și istoricul restaurat</strong></summary>

- **Înainte de ultima mutare.** Cererea de mână nouă este refuzată. Punctajul și rândul din istoric așteaptă confirmarea.
- **La decontare.** Detaliile urmează ordinea sosirii. Singurul zero apare la punctele mâinii pentru ultimul clasat.
- **După reluare.** Istoricul păstrează un rând în ordinea locurilor. Repetarea mutării finale nu creează un rezultat suplimentar.

</details>

<a id="trick-contract-evidence"></a>
### De la ultima levată la istoricul restaurat

Jurnalul acoperă fiecare dintre cele șapte contracte la fiecare mărime de masă, de la trei la șase jucători. Fiecare salvare se oprește cu o carte legală înainte de decontare. Ambele adaptoare JVM reiau aceleași comenzi și compară rezultatele cu valorile așteptate, fixate pentru fiecare loc la masă.

La șase jucători, Totale urmează după o mână de Whist deja confirmată. Cazul verifică ambele rânduri din istoric și situații în care totalul diferă de punctele mâinii curente.

[Jurnale comune pentru contractele cu levate](../../../rentz-lab-app/app/src/test/resources/rentz/trick-contracts-journal.json) · [Selectori focalizați pentru Android și Web](ATF_ExecutableTests.md#trick-contract-journals)

| Contract | Puncte pentru câștigătorul levatei | Închiderea din jurnal |
|---|---|---|
| Levate | −10 pentru fiecare levată | Opt levate complete |
| Dame | −25 pentru fiecare damă capturată | Ultima damă, după închiderea levatei |
| Carouri | −20 pentru fiecare carou capturat | Ultimul carou, după închiderea levatei |
| Regele de cupă | −100 la capturarea lui K♥ | Levata în care este capturat K♥ |
| Totale | Suma penalizărilor pentru levate, dame, carouri și K♥. La trei și cinci jucători, alegerea pe nevăzute dublează această sumă. | Opt levate complete |
| Whist | +10 pentru fiecare levată. Folosește aceleași mutări ca Levate. | Opt levate complete |
| Zece de treflă | +100 la capturarea lui 10♣ | Levata în care este capturat 10♣ |

```mermaid
stateDiagram-v2
    direction LR
    accTitle: De la ultima carte la istoricul restaurat
    accDescr: Ambele adaptoare deschid aceeași salvare. Avansarea prematură o păstrează. Ultima carte legală adaugă un rând, iar reluarea păstrează toate rândurile confirmate.
    state "Salvare" as PENDING
    state "Scor" as CONFIRMED
    state "Istoric" as RESTORED
    state "Neschimbat" as UNCHANGED
    state "Fără dubluri" as UNCHANGED_HISTORY
    PENDING --> CONFIRMED: ultima carte
    PENDING --> UNCHANGED: avans prematur
    CONFIRMED --> RESTORED: reluare
    CONFIRMED --> UNCHANGED_HISTORY: repetă cartea
```

<details>
<summary><strong>Legendă — De la ultima carte la istoricul restaurat</strong></summary>

- **Înainte de decontare.** Cererea pentru mâna următoare este refuzată când mai rămâne o carte în levată. Checkpoint-ul și rândurile anterioare rămân intacte.
- **La decontare.** Δ este punctajul mâinii, iar Σ este totalul curent al jucătorului. În istoric apare un rând nou.
- **După reluare.** Istoricul păstrează ordinea mâinilor și a locurilor. Repetarea ultimei cărți nu adaugă alt rând.

</details>

<a id="next-hand-after-resume"></a>
### Mâna următoare după reluare

Pentru fiecare masă de trei până la șase jucători, reia un jurnal fix la decontarea dinaintea ultimului alegător și la cea imediat după el. La fiecare checkpoint, redeschide jocul, avansează o dată și redeschide mâna nouă ca să verifici alegătorul și punctajul păstrat.

| Jucători | Avansare la ultimul bot | Revenire la jucător |
|---|---|---|
| 3 | Mâna 3 · locul 2 | Mâna 4 · locul 0 |
| 4 | Mâna 4 · locul 3 | Mâna 5 · locul 0 |
| 5 | Mâna 5 · locul 4 | Mâna 6 · locul 0 |
| 6 | Mâna 6 · locul 5 | Mâna 7 · locul 0 |

Android JVM se oprește la rândul alegătorului. Pages execută alegerea botului înainte de a răspunde, așa că identifică botul în comanda acceptată și verifică totalurile reportate în tabel. Când alege jucătorul, interfața expune lista exactă a contractelor rămase.

[Jurnalele comune pentru mâna următoare](../../../rentz-lab-app/app/src/test/resources/rentz/next-hand-journal.json) · [Selectoarele Android și Web](ATF_ExecutableTests.md#next-hand-after-resume)

```mermaid
stateDiagram-v2
    direction LR
    accTitle: Reluare înainte și după ultimul alegător
    accDescr: Redeschide o mână confirmată și avansează o singură dată. Ultimul bot alege după penultima decontare, iar jucătorul alege după ultima decontare din rotație. Istoricul se păstrează la reluare, iar refuzurile lasă mâna nouă neschimbată.
    state "Scor salvat" as SETTLED
    state "Încărcat" as LOADED
    state "Ultimul bot" as BOT
    state "Jucător" as HUMAN
    state "Mână nouă" as RESTORED
    SETTLED --> LOADED: reluare
    LOADED --> BOT: înainte de final
    LOADED --> HUMAN: după final
    BOT --> RESTORED: reluare
    HUMAN --> RESTORED: reluare
    RESTORED --> RESTORED: refuză repetarea
```

<details>
<summary><strong>Legendă — Reluare înainte și după ultimul alegător</strong></summary>

- **Alegător.** Locurile se numără de la zero. Cele două adaptoare folosesc aceeași salvare pentru fiecare tranziție din tabel.
- **Contracte.** La revenire, doar contractul ales deja de jucător e indisponibil. Un contract folosit de altcineva rămâne disponibil.
- **Total și istoric.** Ambele adaptoare reportează Σ în ordinea locurilor și păstrează rândurile confirmate. Acțiunile respinse păstrează ultima salvare.

</details>

## Rulare și dovezi

Arhivați fiecare ediție publicată cu tagul de sursă și execuția ei. Dosarele edițiilor curentă și precedentă păstrează XML-urile, logurile, rapoartele Extent originale și APK-ul semnat cu checksum. [Perechea de dovezi publicate](../delivery/ATF_Retention.md#published-evidence-pair)

| Scop | Punct de intrare și dovezi |
| --- | --- |
| O regulă sau o tranziție pe Android JVM | [Harta executabilă](ATF_ExecutableTests.md) indică probele și selectorul exact. <br> **Dovezi.** Citește XML-ul runnerului și confirmă că metodele selectate au rulat și au trecut. |
| Paritatea adaptorului Web | Folosește selectorul Pages focalizat, de exemplu [mâna următoare după reluare](ATF_ExecutableTests.md#next-hand-after-resume). <br> **Dovezi.** Verifică rezultatul comenzii și cazurile afișate de runner, inclusiv numărul de locuri când jurnalul acoperă mai multe mărimi de masă. |
| Maven quick în CI | Rulează [workflow-ul quick](../../../.github/workflows/rentz-jvm-qualification.yml) pe commitul complet din `main`. <br> **Dovezi.** Confruntă rularea și recipisa cu acel commit, compară XML-urile Surefire originale cu totalurile Maven și verifică inventarul recipisei. |
| Regresie offline | [Colecțiile ATF](ATF_Qualification.md#colecții-și-populații) aleg Maven și Android JVM. <br> **Dovezi.** [Extent-ul suitei și receipt-ul de execuție](ATF_Components.md#execuție) leagă manifestul sursei de inventarul XML și de verdict. |
| Efect vizibil pe dispozitiv | [Acceptanța Android](../adapters/ATF_Android.md#livrabile-și-limite) fixează APK-ul și profilul verificat. <br> **Dovezi.** Raportul Extent nativ, capturile originale și receipt-ul cu acțiunile, rezultatele și restaurarea. |
| Probă manuală pe dispozitiv sau în browser | Notează amprenta artefactului sau revizia publicată, platforma și profilul, pașii, rezultatul așteptat și cel observat, plus captura sau logul original. Atașează dovada la scenariul verificat. Verdictul acoperă observația respectivă. |
| Ediție deja publicată | [Catalogul de release](../../../artifacts/README.md) duce la manifestul ediției. <br> **Dovezi.** APK-ul și checksum-ul din GitHub, plus rapoartele și receipt-urile originale identificate de manifest. |

O rulare focalizată dovedește scenariile selectate. Probele manuale sprijină revizuirea operatorului. Decizia de release folosește recipisele legate de sursă și rapoartele originale din [procesul de livrare](../delivery/ATF_Release.md#ordinea-calificării-android-curente).

### Limba rapoartelor

Rapoartele Extent publică în engleză titlurile, descrierile, fazele, numele comparațiilor și etichetele câmpurilor scrise de adaptoarele Rentz. Documentația proiectului și limba interfeței jocului au contracte separate.

| Intrare | Regula de publicare |
|---|---|
| Text explicativ al adaptorului | Engleză, inclusiv limitările acceptanței și diagnosticul porților RAG. |
| Valoare observată sau așteptată în UI | Limba originală; compararea nu traduce valorile. |
| Captură, ierarhie, jurnal și comandă executată | Dovezi originale; fără rescriere pentru uniformizarea limbii. |
| Raport regenerat dintr-o rulare salvată | Director nou, hash-uri ale intrărilor, sursa execuției și sursa adaptorului distincte; nu reprezintă o nouă rulare E2E. |

Guvernanța verifică textele deținute de publicatori, iar componentele confruntă raportul efectiv cu valorile Unicode și verdictul capturate. Probe pentru Android, WEB și arena offline rulează fără emulator. Biblioteca Reporting păstrează textele primite; traducerea explicativă aparține adaptorului, iar originalele rămân recitibile pentru RAG.

- Pentru o revizie editorială, rulează guvernanța pe noul commit și verifică identitatea intrărilor testate. [Reconcilierea editorială](ATF_Qualification.md#reconcilierea-unei-revizii-editoriale) păstrează rapoartele la sursa care le-a produs.
- Păstrează constatările deschise în [feedback](../../feedback/README.md) și rapoartele datate în [depozitul de dovezi](../delivery/ATF_Infrastructure.md).
