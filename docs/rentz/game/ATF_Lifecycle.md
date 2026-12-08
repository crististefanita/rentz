# Proprietarul sesiunii și calculul de fundal

## Pe scurt

Urmărește comanda de la proprietarul curent al sesiunii până la checkpointul persistent. După suspendare sau înlocuire, proprietarul și revizia stabilesc dacă rezultatul din fundal poate fi aplicat. Folosește [acceptanța Android](../adapters/ATF_Android.md) pentru repornirea reală a procesului.

## Contract

O activitate poate fi suspendată sau înlocuită în timp ce AI-ul calculează. Comanda umană acceptată trebuie să rămână reluabilă, iar rezultatul vechi nu poate modifica sesiunea curentă, fișierul sau interfața noului proprietar.

| Componentă | Responsabilitate |
|---|---|
| `RentzApplication` | Deține un repository pentru procesul aplicației; activitățile nu creează magazine independente pentru același fișier. |
| `SessionRepository.Owner` | Identitate revocabilă; un proprietar nou invalidează scrierile, publicarea și callback-urile celui vechi. |
| `SessionController` | Salvează comanda acceptată și execută, la cererea mesei, o singură tură AI pe o copie separată. |
| `FileSessionStorage` | Scrie și sincronizează un staging unic înaintea înlocuirii atomice; nu decide proprietarul. |
| `MainActivity` | Conectează evenimentele Android și afișajul la aceste contracte, fără calcul AI sau scriere directă. |

## De la comandă la rezultat

Comanda acceptată și continuarea AI au checkpointuri separate. Masa poate relua ultima mutare salvată chiar dacă o tură calculată în fundal își pierde dreptul de a fi aplicată.

```mermaid
sequenceDiagram
    accTitle: Checkpointul precede cadrul și calculul următoarei ture
    accDescr: Controllerul validează comanda pe o copie și o salvează înaintea cadrului. Calculul unei ture primește identitatea sesiunii și o copie din checkpoint.
    participant UI as Masă
    participant CTRL as Controller
    participant STORE as Repository
    participant WORK as Worker
    UI->>CTRL: Trimite comanda
    CTRL->>STORE: Salvează copia validată
    alt Scriere reușită
        STORE-->>CTRL: Confirmă checkpointul
        CTRL-->>UI: Masa poate afișa actorul următor
        UI->>CTRL: Cere tura după pauză
        CTRL->>WORK: Trimite starea salvată și tichetul
        WORK-->>CTRL: Livrează o candidată sau o eroare
    else Scriere eșuată
        STORE-->>CTRL: Raportează eroarea
        CTRL-->>UI: Păstrează sesiunea anterioară
    end
```

<details>
<summary><strong>Legendă — Cine poate modifica starea</strong></summary>

- **Masă** — `MainActivity` evidențiază actorul și programează mutarea după pauza vizuală. Colectarea levatei precede cadrul următor, iar panoul central păstrează spațiu de măsurare și fără controale.
- **Controller** — `apply` restaurează o copie și aplică regula, iar o comandă ilegală se oprește înainte de repository. Controllerul adoptă copia după confirmarea scrierii.
- **Worker** — restaurează `GameSession.Saved` și calculează o singură tură, cu observația actorului pentru Normal și Hard. Scrierea și callbackurile aparțin proprietarului activ.

</details>

### Ce se întâmplă cu o tură deja calculată?

```mermaid
flowchart LR
    accTitle: Admiterea rezultatului din fundal
    accDescr: Un rezultat expirat se abandonează. O schimbare curentă se adoptă după salvare, iar un rezultat neschimbat confirmă finalizarea fără o scriere nouă.
    RESULT["Rezultat"] -->|trece prin| CURRENT{"Încă actual?"}
    CURRENT -->|nu| DROP["Abandon"]
    CURRENT -->|da| OK{"Calcul reușit?"}
    OK -->|nu| FAIL["Anunță eroarea"]
    OK -->|da| CHANGE{"Stare schimbată?"}
    CHANGE -->|da| WRITE["Salvează"]
    CHANGE -->|nu| READY["Anunță finalizarea"]
    WRITE -->|reușește| READY
    WRITE -->|eșuează| FAIL
```

<details>
<summary><strong>Legendă — Ce invalidează o livrare</strong></summary>

- **Încă actual** — la livrare, controllerul verifică generația, sarcina în așteptare, identitatea sesiunii și egalitatea cu `GameSession.Saved`. Repository-ul verifică din nou proprietarul pentru scriere sau callback, inclusiv după programare.
- **Abandon** — pauza invalidează generația, iar un proprietar nou revocă handle-ul vechi. Chiar și o sarcină care ignoră anularea lasă checkpointul intact.
- **Salvează** — doar un rezultat schimbat ajunge la `Owner.commit`. Dacă scrierea eșuează, copia rămâne neadoptată.

</details>

Închiderea vechiului handle păstrează proprietarul nou. Notificările de realizări și detaliile de scor păstrează copii independente ale listelor primite.

[Testele controllerului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java) fixează ordinea cu executori controlați. [Testele repository-ului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionRepositoryTest.java) verifică revocarea după o nouă revendicare.

## Joc automat pentru locul tău

Bifa **Joc automat** deleagă deciziile pentru mâna curentă și pornește debifată.

- Politica folosește dificultatea partidei și observația locului tău.
- La alegerea contractului, AI-ul dezvăluie mâna și alege un contract disponibil.
- La joc, AI-ul aplică o mutare legală după pauza vizuală obișnuită. Pasul obligatoriu în Rentz se aplică și în modul manual.

| Eveniment | Efect |
|---|---|
| Debifezi jocul automat | O decizie proprie aflată în așteptare își pierde dreptul de a fi salvată. Tura adversarului poate continua. |
| Ieși din masă sau aplicația intră în pauză | Acordul se încheie. La revenire pornești de la ultima mutare salvată, cu bifa oprită. |
| Mâna se punctează | AI-ul se oprește la scor. Jucătorul pornește mâna următoare. |

Comenzile delegate folosesc același jurnal ca mutările manuale. Setarea rămâne în activitate, astfel că formatul salvării este același. [Componentele Joc automat](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) verifică o alegere legală, revocarea unei decizii aflate în livrare și mâini complete de Rentz și Whist până la scor.

## Suspendare, înlocuire și reluare

| Eveniment | Comportament |
|---|---|
| Activare | Revendică proprietatea și citește checkpoint-ul curent. Activează sesiunea după încărcare. Dacă citirea eșuează, eliberează proprietatea și permite reîncercarea pe același controller. |
| Pauză sau oprire | Invalidează cadrul și generația, anulează temporizatorul și cererea, apoi retrage dreptul de scriere. La reluare, masa pornește de la ultima mutare salvată. |
| Distrugere | Închide controller-ul și executorul; un controller închis nu se reactivează. |
| Activitate nouă | Revocă proprietarul anterior prin repository-ul comun; închiderea vechiului handle nu îl poate revoca pe cel nou. |
| Rejecție de executor | Eliberează starea ocupată; candidatul nesalvat nu devine sesiune curentă. |

Întreruperea este o cerere de anulare, nu oprirea forțată a unui thread. Un calcul care o ignoră poate termina, însă generația și proprietarul îi refuză rezultatul. Limitele de acțiuni și bugetul căutării rămân responsabilități distincte ale motorului și politicilor.

## Fișiere și erori

- `session.json` este checkpoint-ul privat. `actor-view.json` publică starea mâinii și scorurile locului observator în varianta debug, fără seed, mâini adverse sau lista mâinilor încheiate. Auditul reface lista din jurnal și o confruntă separat cu istoricul din interfață.
- Staging-ul fiecărei scrieri este unic și se află în cache-ul aplicației, separat de datele canonice; nu se reutilizează un nume comun `.tmp`.
- După eroare se elimină numai staging-ul propriei scrieri; fișierul original și alte fișiere din cache rămân intacte.
- O scriere neatomică nu este fallback implicit; eroarea păstrează checkpoint-ul anterior și ajunge la proprietar.
- Publicarea debug eșuată este diagnosticată separat și nu rescrie sau resetează checkpoint-ul privat.

### Citirea checkpoint-ului

- Decodorul validează identitatea partidei, tipurile din jurnal și proveniența progresului înainte de replay. Reluarea verifică legalitatea deciziilor cu motorul jocului.
- Opțiunile absente din jurnalele istorice își păstrează valorile implicite. Continuarea unei mâini aparține locului uman, iar progresul separat păstrează aceleași chei, praguri și zile locale.
- O eroare de structură sau replay revocă încărcarea și păstrează checkpoint-ul anterior. [Contractul documentului salvat](../../../rentz-lab-app/app/README.md#contractul-documentului-salvat)

## Verificare și reutilizare

[Componentele de lifecycle](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/) folosesc cozi și executori controlați, repository comun și IO injectabil. Testele intercalează explicit pauza, revendicarea, calculul și livrarea, fără `sleep` sau emulator.

| Nivel | Ce confruntă | Limită |
|---|---|---|
| Componente | Checkpoint durabil, rezultat depășit, revizie schimbată, erori IO, executor respins și reluare. | Nu execută lifecycle-ul sistemului Android. |
| Adaptor de fișiere JVM | Staging unic, înlocuire reală și refuz fără pierderea originalului. | Filesystem-ul și performanța Android se calibrează separat. |
| Compilare Android | Tipurile, compoziția aplicației și apelurile către controller. | Nu reprezintă acceptanță pe dispozitiv. |

Mecanismul transferabil este separarea dintre stare, calcul, proprietate și IO. Comenzile, restaurarea și deciziile Rentz rămân adaptoare ale domeniului; nu se mută în bibliotecile comune doar pentru a reutiliza forma coordonatorului.

[Arhitectură](ATF_Architecture.md) · [Contractul salvării](../../../rentz-lab-app/app/README.md) · [Acceptanță Android](../adapters/ATF_Android.md)
