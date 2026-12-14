# Feedback pentru guvernanța testelor

## Pe scurt

Urmărește valabilitatea registrului, dovada originală a unei schimbări revizuite și o măsurare repetabilă a acoperirii. Pornește de la [registru și comenzile de rulare](../governance/ATF_Test_Changes_Baseline.md#test-change-execution).

<a id="renew-test-change-baseline"></a>

## Reînnoiește baza schimbărilor de teste

| Închide când | Dovadă |
| --- | --- |
| Revizuiești baza fiecărei ramuri înainte de primul termen. Păstrezi un control valabil pentru fiecare diferență protejată și retragi intrările deja cuprinse într-un strămoș revizuit. | Diff-ul Git exact și grupele de valabilitate rămase pentru fiecare ediție. |
| Confirmi refuzul unui control expirat, al unei diferențe fără revizie sau al unor octeți schimbați. | XML, log și recipisă originale pentru ambele ediții reînnoite, plus un refuz într-un caz izolat. |

<a id="seal-test-change-proof"></a>

## Leagă o schimbare protejată de testele originale

Alege o singură schimbare de test din motor, cu un caz acceptat și unul respins. [Revizia Quick pentru RAG](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) confruntă deja rezultatele originale Maven și Gradle pentru acest domeniu.

| Închide când | Dovadă |
| --- | --- |
| Legi calea exactă și amprenta controlului, baza registrului și candidatul de selectorii expliciți și de invocările executate. | O recipisă lizibilă cu legături către XML-urile și logul originale. |
| Cititorul refuză un raport înlocuit și un selector care nu a rulat. | Un verdict valid și ambele refuzuri în teste izolate. |

<a id="checkpoint-coverage-evidence"></a>

## Fă repetabilă măsurarea pentru checkpoint

Folosește `SessionJson.restoreCheckpoint` și [cazurile Android JVM de validare existente](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) pentru pilot.

| Închide când | Dovadă |
| --- | --- |
| Rulezi la cerere o măsurare legată de sursă cu [taskul JaCoCo pentru Android JVM](../../rentz-lab-app/app/jvm-coverage.gradle). | O comandă repetabilă și o recipisă cu selectorii, amprenta clasei, numărul de ramuri și legături către XML-urile originale JaCoCo și JUnit și către log. |
| Demonstrezi refuzul checkpointului modificat din motivul așteptat, iar checkpointul original reface aceeași observație. | Cazul original de refuz și o contraprobă care eșuează când condiția este eliminată dintr-o copie izolată. |

[Strategia de testare](../rentz/verification/ATF_TestingStrategy.md) · [Prioritățile din feedback](README.md)
