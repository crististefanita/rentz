# Instrumentele de livrare Rentz

## Pe scurt

Semnarea folosește checkout-ul canonic, iar livrarea pornește dintr-un instantaneu calificat al sursei. APK-ul semnat și dovezile păstrate sunt indexate în [catalogul de artefacte](../artifacts/README.md).

## Fluxul de livrare

~~~mermaid
flowchart LR
    accTitle: De la sursa calificată la APK-ul publicat
    accDescr: Regresia offline și acceptanța Android alimentează RAG. Sursa calificată și identitatea locală intră în build. Certificatul APK este confruntat înainte de publicare.
    SOURCE[Sursă calificată] --> REG[Regresie offline]
    REG --> NATIVE[Acceptanță Android]
    NATIVE --> RAG[Admitere la build prin RAG]
    RAG --> APK[APK semnat]
    KEY[Identitate locală de semnare] --> APK
    APK --> CERT[Confruntarea certificatului]
    CERT --> REVIEW[Revizuire pentru promovare]
    REVIEW --> ART[Catalog publicat și dovezi]
~~~

<details>
<summary><strong>Legendă</strong></summary>

- Worktree-ul furnizează sursa calificată. Directorul Git comun identifică checkout-ul canonic pentru semnare.
- Builderul rezolvă cheia și credențiala DPAPI din directorul canonic de semnare. Compară certificatul APK cu amprenta înregistrată.
- Dosarul de livrare consemnează APK-ul și dovezile originale. Directorul de semnare rămâne în afara instantaneelor sursei și a catalogului.

</details>

## Puncte de intrare

| Operație | Punct de intrare |
| --- | --- |
| Migrarea sau inițializarea identității pe gazda de semnare | [Inițializare semnare Rentz](scripts/Initialize-RentzSigning.ps1) |
| Admiterea sursei și build-ul semnat | [RAG](scripts/run-release-rag.ps1) · [Builder Android](scripts/build-rentz-android.ps1) |
| Calificarea completă sau proba APK-ului semnat | [Calificare APK](scripts/run-rentz-apk-qualification.ps1) · [Probă după instalare](scripts/run-rentz-signed-smoke.ps1) |
| Verificarea publicării și a dovezilor păstrate | [Publicare](scripts/verify-release-readme.ps1) · [Dosar](scripts/Test-RentzReleaseDossier.ps1) · [Arhivă de execuție](scripts/Test-RentzExecutionArchive.ps1) |
| Pașii operatorului | [Ghidul de livrare](../docs/rentz/delivery/ATF_Release.md) |

## Custodia semnării

`release-tools/.atf-signing/` este privat și ignorat integral. Pe gazda care deține deja cheia, rulează migrarea o dată din checkout-ul canonic.

~~~powershell
.\release-tools\scripts\Initialize-RentzSigning.ps1 -MigrateExisting
~~~

Migrarea mută directorul existent cu cheia, credențiala DPAPI și fișa certificatului. Refuză să suprascrie o destinație existentă și verifică păstrarea drepturilor de acces. O rerulare verifică identitatea mutată.
