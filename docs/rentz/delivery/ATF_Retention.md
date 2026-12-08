# Retenția datelor de lucru

## Pe scurt

Păstrează fișierele necesare pentru diagnostic, calificare sau reluare împreună cu identitatea sursei. [Inventarul infrastructurii](ATF_Infrastructure.md) indică locația înregistrată.

## Frontiera permanentă

Sursele versionate rămân în checkout-ul Git. Datele de lucru necesare continuării au o singură frontieră: `rentz_back/.imp`, calculată față de checkout-ul principal. Alocarea respinge Windows TEMP și directoarele vecine care pot fi șterse.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Calificare, dovezi și curățare
    accDescr: Calificarea produce dovezi originale. Instrumentul de retenție verifică planul și recitește dovezile calificate înaintea eliminării datelor din carantină.
    G["Revizie Git"] -->|materializează| W["Workspace"]
    W -->|execută| Q["Calificare"]
    Q -->|produce| E["Dovezi originale"]
    Q -->|produce| D["APK și Web"]
    E -->|alimentează| R["Recitire RAG"]
    D -->|alimentează| R
    R -->|permite eliminarea| C["Carantină verificată"]
```

<details>
<summary><strong>Legendă — Calificare, dovezi și curățare</strong></summary>

- **Workspace.** Pregătește commitul pentru execuție în afara checkout-ului.
- **Calificare.** Produce dovezi pe sursa fixată și bibliotecile declarate.
- **Curățare.** Planul verificat mută în carantină datele regenerabile. Le elimină după recitirea dovezilor necesare.

</details>

## Ce păstrăm

| Date | Rol | Condiție de eliminare |
|---|---|---|
| `infrastructure/signing` | Copie de recuperare a cheii canonice din `.atf-signing` | După verificarea unei alte copii recuperabile. |
| `learning` | Registru de expunere și corpus selectat pentru învățare | După import verificat; semințele expuse nu se uită. |
| `validation` | Dovezi originale ale livrării, probe relevante roșu/verde și inventarul migrării | După politica explicită de audit, nu ca intermediare. |
| `distribution` | Octeții ediției curente și receipt-urile descărcării | După verificarea succesorului și a recuperării din GitHub. |
| `infrastructure/workspaces` | Surse necomise sau runtime încă referit de o dovadă | După salvarea lucrului și inventarierea dependențelor. |
| `infrastructure/cache` | Dependențe regenerabile | După eliberarea rezervărilor; se poate reface din bibliotecile declarate. |

## Mutare și curățare

1. Inventariați fișierele, worktree-urile și modificările necomise. Nu confundați datele nerecuperabile cu un build repetabil.
2. Copiați datele selectate și verificați SHA-256 la ambele capete. Pentru lucrul paralel păstrați patch-ul binar, fișierele și commitul de bază.
3. Păstrați receipt-urile istorice nemodificate. Căile lor originale descriu execuția trecută; mutarea nu le face automat reluabile.
4. Calificați o rulare nouă direct în `.imp`. Recitiți dovezile cu RAG și verificați descărcarea ediției curente.
5. Ștergeți doar rădăcini fizice verificate, fără reparse points și fără rezervări active. Păstrați cheia, datele unice și dependențele încă referite.

[Infrastructură](ATF_Infrastructure.md#curățare-și-probe) · [Procesul de release](ATF_Release.md)
