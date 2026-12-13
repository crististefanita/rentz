# Calitatea Rentz și dovezile de verificare

## Pe scurt

Registrul urmărește admiterea politicilor AI, comportamentul adaptoarelor și dovezile cerute la livrare. Alege nivelul de testare din [matricea de teste](../rentz/verification/ATF_TestMatrix.md). Consultă [registrul de livrare](ATF_Release_RAG.md) pentru criteriile încă deschise.

<a id="q08-forța-ai-se-măsoară-la-obiectivul-declarat"></a>

## Dovezile evaluării AI

[Evaluarea și decizia 0.36.6](../rentz/game/ATF_Learning.md#signed-0366-policy) leagă rezultatele pereche și verificarea samplerului de APK-ul semnat. Urmează [contractul de admitere](../rentz/game/ATF_Learning.md#paired-evaluation-evidence) pentru un candidat viitor.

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
