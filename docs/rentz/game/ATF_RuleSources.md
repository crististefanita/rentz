# Contractul regulilor Rentz Lab

## Pe scurt

Rentz Lab definește [regulile jocului](ATF_Rules.md) și profilul de punctaj folosit de adaptoare. Manifestul indică implementarea și testul fiecărei reguli. Dovezile din rulare arată cazurile executate.

## De la regulă la dovadă

```mermaid
flowchart LR
    accTitle: De la regulile Rentz Lab la dovezile rulării
    accDescr: Auditul leagă regula de implementare și de testul eligibil. Cazurile independente verifică profilurile locale de punctaj. Runnerul păstrează XML-ul original și recipisa.
    RULE["Manifestul regulilor"] -->|declară legăturile| AUDIT["Auditul surselor"]
    AUDIT -->|identifică testul| CASE["Caz JUnit"]
    PROFILE["Profil de punctaj"] -->|furnizează valorile| CASE
    CASE -->|înregistrează rularea| EVIDENCE["XML și recipisă"]
```

<details>
<summary><strong>Legendă</strong></summary>

- **Manifestul regulilor.** Responsabilul este `RENTZ_LAB`. Fiecare intrare indică implementarea și un test precis.
- **Auditul surselor.** `RuleCatalog` găsește implementarea și verifică eligibilitatea declarației JUnit indicate.
- **Execuție.** Cazul confruntă comportamentul cu o așteptare stabilită independent. XML-ul și recipisa identifică selecția executată.

</details>

## Intrări locale

| Intrare | Responsabilitate |
| --- | --- |
| [Manifestul regulilor](../../../config/rentz-rules.yaml) | `LAB_RULE_IMPLEMENTED` consemnează comportamentul curent. `LAB_RULE_IMPLEMENTED_WITH_LEGACY_REPLAY` acoperă și păstrarea unei reguli la reluarea jurnalelor vechi. |
| [Profilul de punctaj](../../../config/rentz-score-profiles.yaml) | Arena offline citește valorile tipizate. Android și Web folosesc `ScoreProfile.laboratory()`. [Testele de componentă](../../../atf-tests/src/test/java/atf/rentz/RentzRuleComponentTest.java) compară cele două profiluri. |

La schimbarea unei reguli, actualizează API-ul, legătura din manifest și rezultatul așteptat împreună. Alege runnerul din [indexul de execuție](../../testing/execution/README.md) și păstrează rezultatul original. Consultă [admiterea variantelor](../../feedback/ATF_Rentz.md#qualified-match-schedule) când schimbarea afectează programul de joc sau jurnalul.
