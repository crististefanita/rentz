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

| Ce vrei să verifici | Ce rulezi | Ce deschizi întâi |
| --- | --- | --- |
| O regulă de punctaj și cazul ei negativ | Exemplul țintit de mai jos | `evidence/result.json` |
| Populația JVM declarată | Jobul `quick` din [GitHub Actions](../../../.github/workflows/rentz-jvm-qualification.yml) | Artefactul `rentz-jvm-evidence` din workflow |
| Colecția completă de regresie offline | Lansatorul de componente cu `regression` | `result.json` din rularea de componente |

Pentru regresia completă locală, rulează lansatorul de componente din rădăcina proiectului. Pentru calificarea unei livrări, folosește [sursa atestată](ATF_Qualification.md#reproducerea-sursei-atestate).

~~~powershell
.\scripts\run-rentz-components.ps1 -Collection regression
~~~

Compară `component-suite-extent.html` cu `component-suite-input.json` și `result.json` din aceeași rulare. [Dovezile componentelor](ATF_Components.md) · [Calificare](ATF_Qualification.md)

<a id="focused-selection-receipt"></a>

### Recipisa unei selecții JVM

Rulează în PowerShell 7, din rădăcina proiectului. Exemplul verifică ordinea sosirii, punctajul mâinii, totalul și contribuțiile fiecărui loc, apoi verifică respingerea decontării când lipsește o valoare confirmată.

~~~powershell
$commit = (git rev-parse HEAD).Trim()
$runRoot = Join-Path (Split-Path -Parent (Get-Location).Path) "rentz-jvm-$([guid]::NewGuid())"
$cases = @(
    'ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions'
    'ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues'
)
.\scripts\run-rentz-jvm-evidence.ps1 -RunRoot $runRoot -SourceCommit $commit -Module rentz-lab-app/game-core -Selector $cases
~~~

```mermaid
stateDiagram-v2
    direction LR
    accTitle: Ce dovedește recipisa unei selecții JVM
    accDescr: Lansatorul rulează Maven din arhiva commitului, verifică XML-ul Surefire original și consemnează dovezile în recipisă.
    state "Sursă fixată" as GIT
    state "Rulare Maven" as MAVEN
    state "XML verificat" as XML
    state "Recipisă JVM" as RECEIPT
    GIT --> MAVEN: pregătește și rulează
    MAVEN --> XML: verifică originalele
    XML --> RECEIPT: consemnează rezultatul
```

<details>
<summary><strong>Legendă — De la sursa din Git la rezultatul metodelor alese</strong></summary>

- **Commit fixat.** Câmpurile `sourceCommit`, `sourceTree` și `sourceArchiveSha256` identifică sursa din Git folosită de Maven.
- **XML Surefire.** Lansatorul confruntă ID-ul rulării, commitul și selectorul cu valorile din XML. Pentru `PASS` țintit, fiecare selector declarat trebuie să fi rulat, iar toate cazurile observate trebuie să aparțină selecției și să fi trecut.
- **Recipisă JVM.** În `evidence/result.json` găsești `kind: jvm-selection`, `runId`, verdictul și amprentele jurnalului, ale XML-urilor și ale eventualelor rapoarte HTML emise.

</details>

Implicit, lansatorul folosește un cache Maven propriu rulării. Pentru lucru offline, transmite `-Offline` și folosește `-MavenRepository` pentru a indica un cache deja populat. [Lansatorul de dovezi JVM](../../../scripts/run-rentz-jvm-evidence.ps1)

Workflow-ul `quick` verifică populația declarată și încarcă `evidence/`. La pull request folosește SHA-ul commitului din workflow, iar la declanșarea manuală primește SHA-ul complet pe care îl indici.
