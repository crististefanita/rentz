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
    accTitle: Cum ajunge o selecție JVM la recipisă
    accDescr: Lansatorul rulează Maven din sursa fixată. O recipisă PASS cere selecția așteptată și XML-ul original corespunzător. O încercare eșuată își păstrează recipisa de diagnostic dacă directorul de dovezi a fost creat.
    state "Sursă fixată" as GIT
    state "Selecție Maven" as MAVEN
    state "Reconciliază invocările" as CHECK
    state "Recipisă PASS" as PASS
    state "Recipisă FAIL" as FAIL
    GIT --> MAVEN: rulează snapshot-ul
    MAVEN --> CHECK: citește codul și XML-ul
    CHECK --> PASS: trec verificările
    CHECK --> FAIL: rulare sau dovadă invalidă
```

<details>
<summary><strong>Legendă — De la sursa din Git la rezultatul metodelor alese</strong></summary>

- **Commit fixat.** Câmpurile `sourceCommit`, `sourceTree` și `sourceArchiveSha256` identifică sursa din Git folosită de Maven.
- **XML Surefire.** Lansatorul confruntă ID-ul rulării, commitul și selectorul cu valorile din XML. Pentru `PASS` țintit, fiecare selector declarat trebuie să fi rulat, iar toate cazurile observate trebuie să aparțină selecției și să fi trecut.
- **Recipisă JVM.** `evidence/result.json` leagă ID-ul rulării, logul și XML-urile originale prin inventarul SHA-256. Pentru fiecare invocare țintită, păstrează raportul, clasa, numele exact, inclusiv eticheta parametrului, și verdictul.
- **Eșec.** O rulare inițializată scrie o recipisă `FAIL` cu diagnosticul și originalele păstrate. O cerere inițială invalidă se poate opri înainte de crearea directorului de dovezi.

</details>

<details>
<summary><strong>Reverifică offline recipisa selecției</strong></summary>

Verificatorul confruntă inventarul fișierelor, marcajele rulării din XML, numele exacte ale invocărilor și verdictele lor.

~~~powershell
.\scripts\run-rentz-jvm-evidence.ps1 -VerifyReceipt (Join-Path $runRoot 'evidence/result.json')
~~~

</details>

Implicit, lansatorul folosește un cache Maven propriu rulării. Pentru lucru offline, transmite `-Offline` și folosește `-MavenRepository` pentru a indica un cache deja populat. Cache-ul și recipisa de review Quick trebuie să fie în afara directoarelor retrase de la rădăcină, `release/` și `rentz-reference/`. [Lansatorul de dovezi JVM](../../../scripts/run-rentz-jvm-evidence.ps1)

<a id="quick-release-preflight"></a>

### Verificarea preliminară a livrării în Quick

| Selecția sursei | Dovada înainte de Maven |
| --- | --- |
| S-au schimbat fișiere PowerShell, registrul de infrastructură, workflow-ul Quick sau de calificare APK ori declarațiile edițiilor păstrate | Quick scanează arhiva sursei fixate și validează declarațiile rapoartelor cu aceeași regulă ca închiderea release-ului. |
| Alte schimbări cu o bază verificată | Recipisa consemnează `SKIPPED` și căile selectate. |
| Bază indisponibilă sau inutilizabilă | Quick rulează preventiv verificările. |

`evidence/release-checks.json` și `evidence/release-checks.log` păstrează decizia, SHA-ul exact, căile și diagnosticele în artefactul JVM original. Un refuz oprește selecția Maven.

<a id="managed-maven-bootstrap"></a>

### Cache-ul gestionat al bibliotecilor Maven

| JAR și POM la coordonata instalată | Acțiunea Maven |
| --- | --- |
| Ambele amprente coincid, iar instalarea este înregistrată local | Dezactivează execuția `install-file` pentru perechea respectivă. |
| Un fișier lipsește, diferă sau are proveniență neverificată | Instalează perechea fixată. |
| Altă rulare deține rezervarea | Refuză noua operație asupra cache-ului. |

Rezervarea acoperă verificarea amprentelor înainte și după execuția Maven. `maven-bootstrap.json` păstrează amprentele fiecărei perechi. Quick confruntă deciziile cu `maven.log`, iar populația JUnit originală rămâne criteriul de acceptanță al recipisei.

### Impactul Android în Quick CI

- Pull request. Compară SHA-ul de bază cu commitul de integrare testat.
- Rulare manuală. Indică SHA-ul sursei testate și un strămoș verificabil.
- Intrările Android includ sursa aplicației și a nucleului, fișierele Gradle și de dependențe, plus lansatorul și workflow-ul Quick. Schimbările Markdown sunt editoriale.

La închiderea catalogului, folosiți ca bază sursa calificată pentru release și ca sursă testată commitul catalogului publicat. Păstrați împreună logurile joburilor și ZIP-urile artefactelor. Comparați amprentele ZIP, inventarul recipisei și marcajele commitului și execuției din XML. [Dovezile Quick și citirea recipiselor](ATF_Qualification.md#quick-jvm-impact)

```mermaid
flowchart LR
    accTitle: Decizia pentru componentele Android în Quick
    accDescr: Quick compară două commituri. Schimbarea intrărilor Android sau o comparație incertă pornește suita. Un diff fără impact confirmat păstrează o recipisă de omitere.
    SOURCE["SHA-ul sursei și al bazei"] -->|verifică| BASE{"Strămoș verificat?"}
    BASE -->|da| DIFF{"Intrări Android schimbate?"}
    BASE -->|incert| JVM["Rulează Android JVM"]
    DIFF -->|da| JVM
    DIFF -->|nu| SKIP["Recipisă SKIPPED"]
    JVM -->|scrie| REPORT["XML JUnit și log Gradle"]
    JVM -->|măsoară| COVERAGE["JaCoCo XML și HTML"]
    REPORT -->|leagă| RECEIPT["Rezultat și amprente"]
    COVERAGE -->|leagă| RECEIPT
```

<details>
<summary>Legendă</summary>

- Prima decizie verifică dacă baza este un strămoș al commitului testat.
- A doua decizie limitează Gradle la schimbările care pot afecta suita Android.
- O execuție păstrează rapoartele și amprentele. O omitere păstrează aceeași identitate a sursei și decizia.

</details>

| Artefact | Ce verifici împreună |
| --- | --- |
| rentz-jvm-evidence | Recipisa Maven, logul și XML-urile Surefire originale. |
| rentz-android-jvm-evidence | Decizia Android și SHA-urile sursei și bazei. O execuție adaugă logul Gradle, XML-urile JUnit, rapoartele JaCoCo XML și HTML și amprentele fișierelor. O omitere păstrează decizia. |
