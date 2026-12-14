# Retenția datelor de lucru

## Pe scurt

Păstrează fișierele necesare pentru diagnostic, calificare sau reluare împreună cu identitatea sursei. [Inventarul infrastructurii](ATF_Infrastructure.md) indică locația înregistrată.

## Frontiera permanentă

Sursele versionate rămân în Git, iar dovezile rulării în depozitul extern `rentz_back/.imp`. Pentru o recitire, păstrează și runtime-ul indicat de recipise, nu doar copia raportului.

```mermaid
flowchart LR
    accTitle: Ce păstrează o dovadă reluabilă
    accDescr: Recitirea răspunde de identitatea sursei, fișierelor originale și runtime-ului referit. Când o intrare lipsește, originalele rămân dovezi istorice și concluzia se oprește la diagnosticul verificabil.
    SRC["Identitatea sursei"] -->|fixează| RECEIPT["Recipisa rulării"]
    RECEIPT -->|trimite la| ORIGINAL["Dovezi și runtime originale"]
    ORIGINAL -->|confruntă pe disc| MATCH{"Identitate confirmată?"}
    MATCH -->|da| RAG["Recitire calificată"]
    MATCH -->|nu| KEEP["Diagnostic și căutarea originalului"]
```

<details>
<summary><strong>Legendă — Când rămâne valabilă o dovadă</strong></summary>

- **Identitate** — commitul, arborele și manifestul descriu intrările executate. Recipisa, XML-urile, Extent și capturile provin din aceeași încercare sau din reluări legate explicit.
- **Referință** — o cale către un director `target` sau către un JAR de pe classpath poate fi necesară la recitire chiar dacă buildul se poate repeta. Copia de conservare se confruntă prin hash, iar recipisa păstrează calea și identitatea istorice.
- **Dovadă reluabilă** — confirmă originalele la frontiera cerută de evaluator. Un build nou la altă cale primește propria calificare și propriile recipise.

</details>

[Recitirea dovezilor după curățare](ATF_Infrastructure.md#verificare-după-curățare)

## Ce păstrăm

| Date | Rol | Condiție de eliminare |
|---|---|---|
| `infrastructure/signing` | Copie de recuperare a cheii canonice din `release-tools/.atf-signing` | După verificarea unei alte copii recuperabile. |
| `learning` | Registru de expunere și corpus selectat pentru învățare | După import verificat; semințele expuse nu se uită. |
| `validation` | Dovezi originale ale livrării, probe relevante roșu/verde și inventarul migrării | După politica explicită de audit, nu ca intermediare. |
| `distribution` | APK-uri semnate și dosare portabile pentru edițiile curentă și precedentă | Mutarea unui dosar mai vechi urmează politica de audit, după verificarea perechii păstrate. |
| `infrastructure/workspaces` | Surse necomise sau runtime încă referit de o dovadă | După salvarea lucrului și inventarierea dependențelor. |
| `infrastructure/cache` | Dependențe regenerabile | După eliberarea rezervărilor; se poate reface din bibliotecile declarate. |

<a id="published-evidence-pair"></a>

## Perechea de ediții publicate

[Catalogul edițiilor](../../../artifacts/README.md) păstrează edițiile calificate curentă și precedentă. Câmpul `qualification.catalogReports` identifică fișierele publicate în Git.

Verifică ambele dosare portabile înainte de închiderea publicării. Fiecare tag fixează sursa calificată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Rotația celor două dosare Rentz publicate
    accDescr: Publicarea urmează verificării descărcărilor semnate. Ediția nouă devine curentă, iar cea curentă devine precedentă. Verificați ambele dosare înainte de a evalua retragerea edițiilor mai vechi.
    DOWNLOAD{"Descărcări valide?"}
    HOLD["Păstrează perechea"]
    CATALOG["Două ediții"]
    CURRENT["Ediție nouă"]
    PREVIOUS["Ediția precedentă"]
    VERIFY{"Ambele trec?"}
    RECOVER["Recuperează dovezi"]
    DONE["Închidere"]
    DOWNLOAD -->|eșuează| HOLD
    DOWNLOAD -->|admite| CATALOG
    CATALOG -->|promovează| CURRENT
    CATALOG -->|păstrează| PREVIOUS
    CURRENT -->|alimentează| VERIFY
    PREVIOUS -->|alimentează| VERIFY
    VERIFY -->|blochează| RECOVER
    VERIFY -->|confirmă| DONE
```

<details>
<summary><strong>Legendă — Ce păstrează perechea publicată</strong></summary>

- **Catalog** — `artifacts/index.json` ordonează versiunile publicate de la nouă la veche. Candidatul ocupă un câmp separat până la publicare.
- **Dovezi** — Păstrați rapoartele Extent originale lângă manifest, APK, checksum, XML și loguri. Verificați dosarul cu amprenta manifestului publicat.
- **Rotație** — O ediție mai veche poate ieși din catalogul activ conform politicii de retenție. Tagul de sursă și dovezile originale de audit rămân disponibile.

</details>

[Verificarea dosarului portabil](ATF_Release.md#portable-release-dossier)

## Mutare și curățare

Inventariază modificările necomise, worktree-urile și dependențele runtime înainte de mutarea datelor de lucru. Pentru lucrul paralel, păstrează commitul de bază, patch-ul binar și fișierele modificate. Verifică prin SHA-256 copiile păstrate și lasă recipisele istorice cu identitățile și căile consemnate inițial.

Califică o rulare nouă în depozitul extern dacă originalul nu mai poate fi recitit. Verifică descărcarea ediției curente cu controalele de calificare.

| Ce trebuie să poți face | Fișiere necesare |
| --- | --- |
| Audit offline | Manifestul publicat, APK-ul semnat, checksum-ul oficial și toate originalele din dosarul portabil. [Verificarea dosarului](ATF_Release.md#portable-release-dossier) |
| Recitire RAG | Checkout-ul fixat, runtime-ul și classpath-ul, XML-ul și Extent-ul suitei, recipisele Android și dovezile brute la căile citate. Verifică din nou etapa după mutarea fișierelor temporare. [Calificare](../verification/ATF_Qualification.md#recovering-qualification) |
| Curățarea workspace-ului | Probe reproductibile, copii de catalog materializate și grupuri de fixture-uri sintetice cu plan de retenție admis. Păstrează planul și verdictul de după curățare. |

<a id="planul-pentru-grupul-runtime"></a>

### Planul pentru grupul runtime

Planul privește grupul sintetic al unei rulări de controale runtime. `REGENERABLE` descrie numai setul de căi inventariat și perimetrul declarat.

```mermaid
flowchart LR
    accTitle: Decizia planului pentru grupul de controale runtime
    accDescr: Planul cere o recipisă de control admisă și un grup fizic verificabil. Orice dependență ori scanare incompletă păstrează toate căile din grup.
    INPUT["Recipisă și descriptor"] -->|verifică| OWNER{"Grup propriu și inventariat?"}
    OWNER -->|nu| KEEP["KEEP"]
    OWNER -->|da| REF{"Referință sau scanare incompletă?"}
    REF -->|da| KEEP
    REF -->|nu| PLAN["REGENERABLE"]
```

<details>
<summary><strong>Legendă — Ce intră în grup și ce îl blochează</strong></summary>

- **Identitate** — o recipisă `PASS` a controalelor sintetice leagă fixture-ul, ieșirea de probă și cache-urile consumabile. Descriptorul și locațiile declarate trebuie să corespundă exact.
- **Protecție** — semnarea, metadatele Git, APK/AAB, legăturile fizice și cache-urile reutilizabile blochează planul. Excepția APK privește doar textele-martor din fixture la calea așteptată, cu SHA-256 cunoscut.
- **Dependențe** — o referință din dovezi, un proces sau un worktree care atinge una dintre căi păstrează întregul grup. O rădăcină lipsă, legată ori imposibil de recitit se tratează ca inventar incomplet.

</details>

Un cache sintetic eligibil este gol sau conține doar fișierul de rezervare de zero octeți, fără rezervare activă. Controalele vechi pot indica aceste căi în recipisele fiecărui caz. Declară rădăcinile recipiselor și ale dovezilor active, apoi salvează planul în afara lor. [Planul runtime](../../../scripts/BuildRetention.psm1)

Construiește planul din recipisa de control și rădăcinile dovezilor.

~~~powershell
.\scripts\run-runtime-retention.ps1 -ControlReceipt $controls -EvidenceRoot $evidenceRoots -PlanFile $plan
~~~

<a id="aplicarea-planului"></a>

### Aplicarea planului

Aplicarea recontrolează planul înainte de prima mutare. `VERIFIED` înseamnă carantină verificată, cu căile mutate încă prezente acolo.

```mermaid
flowchart LR
    accTitle: Aplicare reversibilă și recitirea dovezilor
    accDescr: Un plan cu modificări este refuzat înainte de mutare. Confirmarea dovezilor păstrează carantina verificată. La eroare se încearcă restaurarea în ordine inversă.
    PLAN["Plan revizuit"] -->|recalculează| FRESH{"Planul încă coincide?"}
    FRESH -->|nu| STOP["Refuz înainte de mutare"]
    FRESH -->|da| MOVE["Mută în carantină"]
    MOVE -->|verifică octeții mutați| CHECK{"Recitire confirmată?"}
    MOVE -->|mutare sau inventar eșuat| ROLLBACK{"Restaurare completă?"}
    CHECK -->|da| VERIFIED["VERIFIED"]
    CHECK -->|nu sau eroare| ROLLBACK
    ROLLBACK -->|da| BACK["ROLLED_BACK"]
    ROLLBACK -->|nu| PARTIAL["ROLLBACK_FAILED"]
```

<details>
<summary><strong>Legendă — Ce se poate schimba între plan și aplicare</strong></summary>

- **Revalidare** — `-Apply` recitește procesele, worktree-urile și dependențele, apoi compară SHA-256 al recipisei și inventarul căilor. Verificarea înainte și după mutare confruntă inventarul fiecărei căi.
- **Confirmare** — aplicarea cere valoarea booleană `$true` de la blocul `-VerifyEvidence` furnizat de operator. `plan.json` și `result.json` păstrează harta căilor și inventarele.
- **Restaurare** — la eroare, directoarele deja mutate se readuc în ordine inversă. Dacă o cale originală a reapărut, se păstrează atât calea reapărută cât și copia din carantină, iar `rollbackFailures` indică restaurarea blocată.

</details>

[Lansatorul de retenție](../../../scripts/run-runtime-retention.ps1) · [Probele offline](../../../atf-tests/tools/test-runtime-retention.ps1)

Folosește un director nou de audit sub `validation`. Operatorul furnizează `$readQualifiedRag` ca bloc PowerShell care recitește dovezile originale și întoarce valoarea booleană `$true` după confirmarea porților Extent pentru componente și Android.

~~~powershell
.\scripts\run-runtime-retention.ps1 -Apply -PlanFile $plan -RunRoot $audit -VerifyEvidence $readQualifiedRag
~~~

Consultă `result.json` înainte de următoarea decizie. Carantina verificată rămâne disponibilă pentru o decizie separată și autorizată de eliminare.

[Infrastructură](ATF_Infrastructure.md#curățare-și-probe) · [Procesul de release](ATF_Release.md)
