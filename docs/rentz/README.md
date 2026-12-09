# Regulile și testarea Rentz

## Pe scurt

Rentz combină sub-jocuri cu levate și construirea secvențelor pe culori. Modelul definește explicit profilul de punctaj și interpretările de regulă; fidelitatea față de referință se verifică separat.

## Ghiduri

| Zonă | Responsabilitate |
|---|---|
| [Reguli și motor](game/README.md) | Reguli, punctaj, stare, sesiune și politici offline. |
| [Adaptoare Android și Web](adapters/README.md) | Reluarea sesiunii, prezentarea comună și traseele de la codul live la [dovezile păstrate](adapters/README.md#rag-evidence). |
| [Verificare și guvernanță](verification/README.md) | Niveluri, selectori exacți, componente, documentație și dovezi de calificare. |
| [Livrare și retenție](delivery/README.md) | Ediții, workspace-uri, arhive și transfer către consumatori. |

## Modificarea unei reguli

1. Identificați regula, varianta și sursa în [manifest](../../config/rentz-rules.yaml).
2. Formulați comportamentul, refuzul relevant și limita domeniului.
3. Modificați componenta și motorul; confruntați independent observația și scorul.
4. Actualizați documentul responsabil și păstrați rezultatele extern.

Folosește [matricea de testare](verification/ATF_TestMatrix.md) ca să alegi runnerul. Păstrează cazul și rezultatul original lângă schimbarea regulii, astfel încât un alt revizor să poată reproduce comparația.

[Proiect](../../README.md) · [Motor](../../rentz-lab-app/game-core/README.md) · [Feedback](../feedback/ATF_Rentz.md)
