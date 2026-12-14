# Criteriu deschis de guvernanță comună

## Exemple de comenzi în secțiuni pliate

Adaptorul Rentz apelează două controale ale Governance Kit. `ReadabilityRules.inspect` verifică exemplele de comenzi și rezumatele. `MarkdownChecks.disclosures` semnalează o secțiune rămasă neînchisă.

| Responsabil | Acceptanță rămasă |
| --- | --- |
| Producătorul Governance Kit | Oferă o regulă comună pentru exemplele de comenzi, cu limbaje shell și profil de rezumat configurabile de consumator. |
| Consumatorul Rentz | Păstrează inventarul local de ghiduri și verifică dacă regula comună prinde închiderea lipsă și `open="false"`. Exemplele JSON și Mermaid vizibile rămân valide. [Controale existente](../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationControlsTest.java) |

<a id="remaining-reuse-boundary"></a>

[Contractele de guvernanță comună](../governance/Shared_Governance.md#typed-jupiter-inheritance)
