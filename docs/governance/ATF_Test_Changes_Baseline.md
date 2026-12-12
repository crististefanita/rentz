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

```powershell
$register = Get-Content -LiteralPath 'config/test-change-controls.json' -Raw | ConvertFrom-Json
$register.base
$path = 'rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java'
$matches = @($register.controls | Where-Object path -CEQ $path)
if ($matches.Count -ne 1) { throw 'Expected one control for the exact path.' }
$matches[0] | ConvertTo-Json
```

</details>

## Schema JSON

| Câmp | Rol |
| --- | --- |
| `base` | SHA-ul complet al strămoșului revizuit, comun registrului. |
| `path`, `owner` | Calea exactă din proiect și responsabilul ei. |
| `reason`, `criterion`, `proof` | Motivul, comportamentul verificat și referința către dovada originală. |
| `sha256`, `expires` | Amprenta octeților revizuiți și termenul reviziei. |
| `allowDelete` | Permisiunea explicită de ștergere pentru calea respectivă. |

Când muți un test spre stânga, compară așteptările înainte și după mutare. Gesturile, randarea și reluarea procesului rămân acoperite în [acceptanța Android](../rentz/adapters/ATF_Android.md).

[Indexul de guvernanță](README.md) · [Modelul registrului Chess](https://github.com/crististefanita/chess/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md)
