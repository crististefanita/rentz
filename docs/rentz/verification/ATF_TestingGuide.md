# Ghid de testare Rentz

## Pe scurt

Alege nivelul în [strategia de testare](ATF_TestingStrategy.md). Folosește ghidul ca să rulezi selecția minimă care răspunde la întrebare și să identifici rezultatul original.

## Matricea de testare

Consultă [matricea detaliată modul × nivel de testare](ATF_TestMatrix.md) pentru căile de rulare, dovezi și guvernanța documentației.

| Zonă | Cu ce începi | Dovadă |
| --- | --- | --- |
| Reguli de joc și punctaj | Maven în `rentz-lab-app/game-core`. Alege regula și cazul negativ din [harta testelor executabile](ATF_ExecutableTests.md). | XML Surefire pentru metodele selectate. |
| Sesiune, istoric și jurnal comun Web–Android | Folosește metodele JVM din `:app:testDebugUnitTest` cu SDK-ul Android și selecția Pages `-ScoreHistoryOnly`. [Scenarii de jurnal](ATF_ExecutableTests.md#web-android-score-history) | XML Gradle și rezultatul adaptorului Pages pentru aceleași operații de jurnal. |
| Componente, biblioteci și guvernanță | Colecția `regression` verifică domeniul și contractele de livrare. Colecția `infrastructure` acoperă calificarea și guvernanța. [Registrul colecțiilor](../../../config/test-collections.json) | Manifest, recepție de execuție, XML original și Extent din rularea selectată. |
| Interfața Android instalată | Alege un flux scurt din [acceptanța Android](../adapters/ATF_Android.md). Folosește runnerul și rezervarea dispozitivului. | Recepția nativă, comparațiile observate și cadrul acceptat de oracol. |
| Interfața Web într-un browser real | Alege pagina construită și rulează [parcursul de acceptanță în browser](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp). | Identitatea buildului sau a paginii, observațiile și capturile originale din parcurs. |

## Rulează o probă țintită

Exemplul Maven leagă două cazuri de punctaj. Primul verifică ordinea sosirii, punctajul mâinii, totalul și contribuțiile fiecărui loc. Al doilea respinge decontarea când lipsește o valoare confirmată.

Rulează din rădăcina proiectului după pregătirea cache-ului Maven. Folosește comanda PowerShell separată când schimbarea cere colecția completă de regresie.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions,ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues' test
.\scripts\run-rentz-components.ps1 -Collection regression
~~~

În XML-ul Surefire al selecției țintite, confirmă că ambele metode indicate au rulat și au trecut. Codul de terminare nu identifică singur scenariile executate.

După colecție, deschide `component-suite-extent.html` și verifică selecția față de `component-suite-input.json` și `result.json` din aceeași rulare. Selecția Maven țintită produce propriile rezultate Surefire. [Dovezile componentelor](ATF_Components.md) · [Calificare](ATF_Qualification.md)

<a id="focused-selection-receipt"></a>

### Recepisa unei selecții JVM

Din rădăcina proiectului, alege un director extern nou și metodele pe care vrei să le verifici. Lansatorul extrage sursa din commitul Git și păstrează logul Maven, XML-ul original și rapoartele HTML emise de selecție. Recepisa `evidence/result.json` consemnează commitul, arborele, selecția, verdictul și SHA-256 pentru fiecare fișier.

~~~powershell
$commit = (git rev-parse HEAD).Trim()
.\scripts\run-rentz-jvm-evidence.ps1 -RunRoot $evidenceRoot -SourceCommit $commit -Module rentz-lab-app/game-core -Selector 'ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues'
~~~

[Calificarea JVM în GitHub Actions](../../../.github/workflows/rentz-jvm-qualification.yml) rulează selecția `quick` pe commitul cerut și publică directorul de dovezi. Această selecție acoperă testele JVM declarate.
