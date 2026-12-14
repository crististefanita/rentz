# Registrul schimbărilor de teste

## Pe scurt

Folosește [registrul JSON Rentz](../../config/test-change-controls.json) pentru schimbările protejate ale testelor și calificării. J0 deține biblioteca partajată și testele ei. [Biblioteca de guvernanță J0](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Governance_Library.md) · [Registrul de teste J0](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md)

## Revizuirea unei schimbări

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Revizuirea unei schimbări de test protejate în Rentz
    accDescr: Baza fixează diff-ul. Calea selectează controlul JSON, iar proba țintită furnizează dovezile originale ale reviziei.
    BASE["SHA de bază"] -->|delimitează| DIFF["Diff Git"]
    DIFF -->|caută calea| RECORD["Control JSON"]
    DIFF -->|selectează| CHECK["Probă țintită"]
    CHECK -->|păstrează| EVIDENCE["XML · log · recipisă"]
    RECORD -->|fixează criteriul| REVIEW["Revizie"]
    EVIDENCE -->|susține| REVIEW
```

<details>
<summary><strong>Legendă — Diff, revizie și dovezi</strong></summary>

- **Bază.** `base` este strămoșul Git înregistrat. Verificarea cuprinde schimbările din commituri și din fișierele de lucru, plus fișiere noi și surse de test sau POM-uri ignorate.
- **Control.** Fiecare cale protejată cere o singură intrare. Git tratează redenumirea ca ștergere și adăugare.
- **Dovadă.** Rulează cazul cel mai restrâns care demonstrează contractul. Păstrează originalele în afara checkout-ului și consemnează cazul ales în revizie.

</details>

| Pas | Ce se verifică | Sursă |
| --- | --- | --- |
| Citește diff-ul | Compară candidatul cu strămoșul înregistrat și identifică fiecare cale protejată. | [Comparația Git](../../atf-tests/src/test/java/atf/rentz/governance/changes/GitTestChanges.java) |
| Revizuiește octeții | Verifică responsabilul, criteriul, termenul și SHA-256 pentru fiecare adăugare sau modificare protejată. | [Validatorul executabil](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) |
| Consemnează dovada | Rulează cazul țintit, apoi califică sursa înghețată cu selecția cerută de schimbare. | [Execuția testelor](../testing/execution/README.md) · [Calificarea](../rentz/verification/ATF_Qualification.md#revizuirea-unei-schimbări-de-test) |

<a id="control-lookup"></a>

## Caută un control

<details>
<summary><strong>Caută un control cu PowerShell</strong></summary>

Rulează din rădăcina proiectului. Comanda afișează baza activă din registru și revizuirea pentru o cale exactă.

Validatorul verifică termenul fiecărei declarații din registrul activ. Consultă [criteriul de reînnoire a bazei](../feedback/ATF_Test_Governance.md#renew-test-change-baseline) înainte de următorul termen.

```powershell
$register = Get-Content -LiteralPath 'config/test-change-controls.json' -Raw | ConvertFrom-Json
$register.base
$path = 'rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java'
$matches = @($register.controls | Where-Object path -CEQ $path)
if ($matches.Count -ne 1) { throw 'Expected one control for the exact path.' }
$matches[0] | ConvertTo-Json
```

</details>

<a id="test-change-execution"></a>

## Rulează verificările

| Când | Cum rulezi | Ce dovedește rezultatul |
| --- | --- | --- |
| Se schimbă un fișier protejat | Rulează rețeta registrului de mai jos pentru candidatul real sau folosește colecția offline `infrastructure` ori `regression`. | Baza înregistrată, valabilitatea reviziei și octeții curenți ai fișierelor trec validatorul. |
| Se schimbă comportamentul verificat | Rulează metodele explicite, inclusiv cazurile acceptate și respinse, cu runnerul potrivit de mai jos. | Comportamentul cerut a fost verificat. Câmpul JSON `proof` indică dovada reviziei. Validatorul registrului verifică dacă acest câmp este completat. |
| Candidatul intră în calificare | Folosește [colecția offline declarată](../rentz/verification/ATF_Qualification.md#colecții-și-populații). | Calificarea citește rezultatele mai largi pentru sursa înghețată. Quick CI execută selecția proprie. |

| Schimbare | Test și selector | Dovada așteptată |
| --- | --- | --- |
| Registru, bază sau căi protejate | Maven · `atf-tests` · [`TestChangeGovernanceTest`](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) | `protectedTestDifferencesNeedExactReviewedControlsAgainstActualGit` verifică ediția candidată. `realRepositoryTracksStagedUnstagedUntrackedAndDeletedTests` verifică validatorul într-un depozit de test, inclusiv pentru schimbări fără revizie. |
| Motor · limitele configurării | Maven · `rentz-lab-app/game-core` · [`PolicySettingsUnitTest`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java) | `acceptsInclusiveBudgetAndWeightLimits` acceptă ambele limite. `rejectsBudgetsOutsideTheAllowedRange` așteaptă o excepție pentru fiecare buget din afara intervalului. |
| Comportament Android pe gazdă | Gradle · `:app:testDebugUnitTest` · [Lansatorul Android JVM](../../scripts/test-rentz-android-jvm.ps1) | Păstrează XML-urile Gradle, logul și recipisa. Folosește acceptanța pe dispozitiv pentru gesturi, randare sau reluarea procesului. |
| Comportamentul adaptorului Web | [Lansatorul de componente Web](../../atf-ui-browser/README.md#compilare-și-verificări-locale) · `Test-RentzBrowserComponents.ps1 -WorkRoot` | Salvează ieșirea lansatorului într-un log din directorul extern. Folosește probele pachetului pentru resursele compilate sau proba în browser pentru ediția publicată. |

Rulează rețetele din rădăcina checkout-ului candidat curat, cu PowerShell 7, JDK 21 și Maven în PATH. Setează `$workRoot` la un director absolut în afara checkout-ului. Lansatorul creează o rulare nouă pentru fiecare rețetă.

<details>
<summary><strong>Rulează validatorul registrului pentru candidat</strong></summary>

Lansatorul execută testele din copia fixată a sursei. Transmite validatorului checkout-ul Git original ca să poată rezolva strămoșul înregistrat.

```powershell
$source = (Get-Location).Path
$commit = (git rev-parse --verify HEAD).Trim()
$run = Join-Path $workRoot ("test-change-governance-" + [guid]::NewGuid().ToString("N"))
$savedOptions = $env:JAVA_TOOL_OPTIONS
try {
    $sourceOption = '-Drentz.governance.sourceRoot="{0}"' -f $source
    $env:JAVA_TOOL_OPTIONS = "$savedOptions $sourceOption".Trim()
    ./scripts/run-rentz-jvm-evidence.ps1 -RunRoot $run -SourceCommit $commit `
        -Module atf-tests -Selector 'TestChangeGovernanceTest'
} finally {
    $env:JAVA_TOOL_OPTIONS = $savedOptions
}
./scripts/run-rentz-jvm-evidence.ps1 -VerifyReceipt (Join-Path $run "evidence/result.json")
```

</details>

<details>
<summary><strong>Rulează cazurile cu setări acceptate și respinse</strong></summary>

Cei doi selectori expliciți acoperă ambele laturi ale contractului pentru buget.

```powershell
$commit = (git rev-parse --verify HEAD).Trim()
$run = Join-Path $workRoot ("policy-settings-" + [guid]::NewGuid().ToString("N"))
$cases = @('PolicySettingsUnitTest#acceptsInclusiveBudgetAndWeightLimits',
           'PolicySettingsUnitTest#rejectsBudgetsOutsideTheAllowedRange')
./scripts/run-rentz-jvm-evidence.ps1 -RunRoot $run -SourceCommit $commit `
    -Module 'rentz-lab-app/game-core' -Selector $cases
./scripts/run-rentz-jvm-evidence.ps1 -VerifyReceipt (Join-Path $run "evidence/result.json")
```

</details>

Ambele rulări JVM păstrează XML-urile originale în `evidence/junit/`, logul Maven în `evidence/maven.log` și recipisa în `evidence/result.json`. Verificarea recipisei confruntă sursa, selectorii, numărul de rezultate și amprentele fișierelor.

Consemnează în revizie cazurile alese și locul dovezilor originale. Folosește [colecția de calificare](../rentz/verification/ATF_Qualification.md#colecții-și-populații) pentru verdictul cu acoperire mai largă.

## Schema JSON

| Câmp | Rol |
| --- | --- |
| `base` | SHA-ul complet al strămoșului revizuit, comun registrului. |
| `path`, `owner` | Calea exactă din proiect și responsabilul ei. |
| `reason`, `criterion`, `proof` | Motivul, comportamentul verificat și referința către dovada originală. |
| `sha256`, `expires` | Amprenta octeților revizuiți și ultima zi de valabilitate a reviziei. |
| `allowDelete` | Permisiunea explicită de ștergere pentru calea respectivă. |

Când muți un test spre stânga, compară așteptările înainte și după mutare. Gesturile, randarea și reluarea procesului rămân acoperite în [acceptanța Android](../rentz/adapters/ATF_Android.md).

[Indexul de guvernanță](README.md)
