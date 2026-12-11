# Verificare și guvernanță

## Pe scurt

Alege proba după comportamentul afectat. Ghidurile leagă contractul, selecția executabilă minimă și dovada cerută pentru acceptanță. [Indexul Rentz](../README.md)

## Ghiduri

| Ce ai nevoie | Document responsabil |
| --- | --- |
| Alegi nivelul minim și decizi dacă este nevoie de dispozitiv | [Strategia de testare](ATF_TestingStrategy.md) |
| Găsești calea executabilă a unui modul și citești rezultatul | [Matricea modul × nivel](ATF_TestMatrix.md) · [Ghidul de testare](ATF_TestingGuide.md) |
| Rulezi cazul identificat și proba sa negativă | [Harta dovezilor executabile](ATF_ExecutableTests.md) |
| Verifici datele de test, oracolul independent și limitele dovezii | [Contractele componentelor](ATF_Components.md) |
| Confrunți inventarul, recepția și identitatea sursei | [Calificarea offline](ATF_Qualification.md) · [Reluarea după o întrerupere](ATF_Qualification.md#recovering-qualification) |
| Verifici reutilizarea testelor Gradle din buildul semnat și reiei inspecția dovezilor | [Pilotul LangGraph și recipisele](ATF_Qualification.md#langgraph-evidence-review) |
| Confirmi că un ghid descrie implementarea curentă | [Standardul documentației](ATF_Documentation.md) |
| Urmărești o afirmație despre o platformă până la cod și domeniul verificat | [Indexul dovezilor Android și Web](../adapters/README.md#rag-evidence) |

Folosește [ghidul Android](../adapters/ATF_Android.md) pentru interacțiunea nativă și [procesul de release](../delivery/ATF_Release.md) pentru calificarea ediției.
