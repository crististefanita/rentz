# Regulile și testarea Rentz

## Pe scurt

Rentz combină sub-jocuri cu levate și construirea secvențelor pe culori. Modelul definește explicit profilul de punctaj și interpretările de regulă; fidelitatea față de referință se verifică separat.

## Ghiduri

| Area | Responsibility |
|---|---|
| [Game rules and engine](game/README.md) | Rules, scoring, state, session and offline policies. |
| [Android and Web adapters](adapters/README.md) | Android evidence and the shared card-table boundary. |
| [Verification and governance](verification/README.md) | Test selection, exact selectors, components, documentation and qualifying evidence. |
| [Delivery and retention](delivery/README.md) | Release, workspaces, archival commitments and guidance for consumers. |

## Modificarea unei reguli

1. Identificați regula, varianta și sursa în [manifest](../../config/rentz-rules.yaml).
2. Formulați comportamentul, refuzul relevant și limita domeniului.
3. Modificați componenta și motorul; confruntați independent observația și scorul.
4. Actualizați documentul responsabil și păstrați rezultatele extern.

[Proiect](../../README.md) · [Motor](../../rentz-lab-app/game-core/README.md) · [Feedback](../feedback/ATF_Rentz.md)
