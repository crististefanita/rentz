# Calitatea Rentz și dovezile de verificare

## Pe scurt

Registrul urmărește admiterea politicilor AI, comportamentul adaptoarelor și dovezile cerute la livrare. Alege nivelul de testare din [matricea de teste](../rentz/verification/ATF_TestMatrix.md). Consultă [registrul de livrare](ATF_Release_RAG.md) pentru criteriile încă deschise.

<a id="q08-forța-ai-se-măsoară-la-obiectivul-declarat"></a>

## Q08 · Admiterea unei politici AI

Fixează candidatul și protocolul înainte de expunerea distribuirilor noi. [Ghidul evaluării pereche](../rentz/game/ATF_Learning.md#paired-evaluation-evidence) definește populația, obiectivele și dovezile care se pot reproduce.

```mermaid
flowchart LR
    accTitle: De la candidatul AI la APK-ul semnat
    accDescr: Evaluarea pereche compară politicile fixate pe distribuiri rezervate. Rezultatul eligibil trece la calificarea Android. Rezultatul neconcludent sau slab păstrează reperul activ.
    POLICY["Candidat și reper fixate"] -->|aceleași distribuiri și locuri| PAIRS["Partide pereche"]
    PAIRS -->|recalculează indicatorii| DECIDE{"Obiectiv și credit de victorie atinse?"}
    DECIDE -->|nu| KEEP["Păstrează reperul"]
    DECIDE -->|da| APK["Califică APK-ul semnat"]
```

<details>
<summary><strong>Legendă</strong></summary>

- **Protocol.** Fixează profilul de punctaj, obiectivul, bugetul și lotul. Include familiile de adversari Normal și Hard de referință.
- **Decizie.** Recalculează limita inferioară a intervalului pentru obiectiv, pe distribuiri. Compară creditul de victorie în fiecare familie obligatorie.
- **APK.** Leagă identitatea politicii de buildul semnat și de dovezile native înainte de a o activa implicit.

</details>

| Criteriu deschis | Dovadă cerută |
| --- | --- |
| Calibrarea eșantionării | Consemnează distribuția eșantionată, lumile fezabile, familiile de adversari și costul simulării. Raportează pe contract și număr de locuri când aceste dimensiuni contează. |
| Compararea candidatului | Compară pe aceleași distribuiri și rotații ale locurilor. Păstrează punctele pereche, creditul de victorie și intervalul pentru obiectivul declarat. |
| Admiterea nativă | Verifică politica selectată în APK-ul semnat. Leagă buildul și verdictul nativ de aceeași sursă. |

Setările Android implicite se află în [fișierul politicii](../../config/rentz-policy.yaml). [Registrul public](../rentz/game/ATF_Lifecycle.md#actor-public-ledger) exportat de Android are probă de reluare. Eligibilitatea candidatului se decide prin [contractul de admitere](../rentz/game/ATF_Learning.md#admiterea-rezultatelor-reluate).

<a id="public-replay-coverage"></a>

## Rejucarea publică și dovezile de componentă

Motorul reface prima levată și un pas forțat la Rentz pe distribuiri fixe. El refuză diferențele de actor, cărți legale sau puncte decontate înainte de evaluarea continuării. [Probele unitare](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionEvaluatorUnitTest.java) și [componentele de eșantionare](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionMomentsTest.java) ilustrează cele două niveluri.

<a id="evidence-map"></a>

| Schimbare | Unde o verifici |
| --- | --- |
| Alegerea contractului sau pasul forțat | Verifică actorul, acțiunea admisă și starea publică rezultată în [cazurile executabile](../rentz/verification/ATF_ExecutableTests.md#contract-choice). |
| Reluarea în Android sau Web | Confruntă scorul și trecerea la mâna următoare prin [jurnalul comun](../rentz/verification/ATF_TestingStrategy.md#next-hand-after-resume). |
| Checkpoint sau ciclu de viață Android | Exercită comenzile invalide, proprietarii revocați și turele delegate în [testele checkpoint-ului](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) și [testele controlerului](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java). |
| Analiză statică Android | Confruntă semnalele PMD și SpotBugs cu sursele și clasele afectate. Consultă [sarcina Gradle și contractul dovezilor](../../rentz-lab-app/app/README.md). |
| Schimbarea acoperirii | Compară aceleași clase compilate, același numitor și XML-urile originale. Folosește [procedura JaCoCo](../rentz/verification/ATF_TestingStrategy.md#măsoară-aserțiunea-cu-jacoco). |

## Dovezile din Quick CI și din APK

| Întrebare | Evidență |
| --- | --- |
| Ce a selectat Quick? | Consultă căile schimbate, decizia de selecție și XML-ul, logul și recipisa originale în [ghidul dovezilor Quick](../rentz/verification/ATF_Qualification.md#quick-jvm-impact). |
| Ce APK a fost calificat? | Urmărește sursa, amprenta artefactului și rapoartele originale în [catalogul edițiilor publicate](../../release/README.md). |
| Ce verificări de livrare sunt deschise? | Consultă [registrul de livrare](ATF_Release_RAG.md) pentru calificarea în Actions privat și permisiunile pe GitHub. |
