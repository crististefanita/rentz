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

Comanda jucătorului și continuarea automatizată se salvează separat. Dacă tura din fundal se întrerupe, masa se poate relua de la ultima mutare salvată.

```mermaid
flowchart LR
    accTitle: Salvarea înainte ca masa să avanseze
    accDescr: Controller-ul verifică proprietatea și pregătește o copie. Masa avansează după ce o comandă legală a fost salvată.
    INPUT["Comanda jucătorului"] -->|pregătește copia| LEGAL{"Proprietar activ și comandă acceptată?"}
    LEGAL -->|nu| HOLD["Păstrează sesiunea curentă"]
    LEGAL -->|da| SAVE{"Checkpoint scris?"}
    SAVE -->|nu| HOLD
    SAVE -->|da| FRAME["Adoptă și afișează următorul actor"]
    FRAME -->|programează la nevoie| TURN["O tură automată"]
```

<details>
<summary><strong>Legendă — Când devine durabilă o comandă</strong></summary>

- **Admitere** — proprietarul curent poate trimite o comandă când nu există altă cerere în așteptare. Motorul o validează pe o sesiune refăcută din `GameSession.Saved`.
- **Salvare** — `Owner.commit` verifică proprietatea și scrie sub lock-ul repository-ului înainte de adoptare. Un refuz al regulii sau o eroare de scriere păstrează checkpoint-ul anterior.
- **Afișare** — masa evidențiază actorul curent înaintea pauzei de 550 ms. Colectarea levatei precedă cadrul următorului actor, iar panoul central păstrează spațiu pentru măsurarea mesei și când nu are controale.

</details>

### Ce se întâmplă cu o tură deja calculată?

Worker-ul primește o stare salvată imuabilă și reface o copie separată. Nivelurile Normal și Hard aleg din observația actorului. O tură poate include dezvăluirea mâinii urmată de alegerea contractului.

```mermaid
flowchart LR
    accTitle: Admiterea rezultatului din fundal
    accDescr: Un rezultat depășit este abandonat. O modificare curentă se salvează înaintea adoptării. Un rezultat fără modificări se poate încheia fără scriere.
    RESULT["Candidat sau eroare"] -->|verifică intrarea capturată| CURRENT{"Proprietarul și intrarea sunt actuale?"}
    CURRENT -->|nu| DROP["Abandonează rezultatul"]
    CURRENT -->|da| OK{"Calcul reușit?"}
    OK -->|nu| FAIL["Anunță proprietarul curent"]
    OK -->|da| CHANGE{"Stare modificată?"}
    CHANGE -->|da| WRITE{"Scriere reușită?"}
    CHANGE -->|nu| READY["Semnalează terminarea"]
    WRITE -->|da și adoptă| READY
    WRITE -->|nu| FAIL
```

<details>
<summary><strong>Legendă — Ce invalidează o livrare</strong></summary>

- **Intrare capturată** — livrarea verifică generația, cererea în așteptare, obiectul sesiunii și egalitatea valorii sale `Saved` cu cea capturată. Repository-ul verifică din nou proprietarul pentru scrieri, publicări și callback-uri.
- **Abandon** — pauza invalidează generația, iar o revendicare nouă revocă handle-ul vechi. Un calcul care ignoră întreruperea poate termina pe copia sa și pierde dreptul de a salva.
- **Terminare** — o tură fără modificări poate semnala direct că s-a încheiat, iar un candidat modificat cere o salvare reușită. Respingerea de către executorul de calcul sau de livrare eliberează starea de așteptare.

</details>

[Testele controller-ului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java) · [Testele repository-ului](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionRepositoryTest.java)

## Joc automat pentru locul tău

Bifa **Joc automat** deleagă deciziile pentru locul tău în mâna curentă. Pornește debifată.

```mermaid
flowchart LR
    accTitle: Alegerea deciziei automatizate
    accDescr: Automatizarea se aplică la alegere sau la joc. Tura adversarului și pasul obligatoriu au traseul lor. Decizia pentru locul uman cere acord activ.
    FRAME["Cadrul curent"] -->|verifică faza| ACTIVE{"Alegere sau joc?"}
    ACTIVE -->|nu| SCORE["Așteaptă la scor"]
    ACTIVE -->|da| TURN{"Adversar sau pas obligatoriu?"}
    TURN -->|da| ADVANCE["Urmează traseul obișnuit"]
    TURN -->|nu| CONSENT{"Joc automat bifat?"}
    CONSENT -->|da| DELEGATE["Deleagă o decizie"]
    CONSENT -->|nu| MANUAL["Așteaptă jucătorul"]
```

<details>
<summary><strong>Legendă — Când expiră delegarea</strong></summary>

- **Alegere sau joc** — folosește dificultatea curentă și observația actorului pentru dezvăluire și alegerea contractului disponibil ori pentru o carte legală. Pasul obligatoriu din Rentz se aplică și în modul manual.
- **Debifare** — dezactivarea bifei invalidează decizia delegată în așteptare, chiar dacă e deja pusă în coada de livrare. Tura adversarului poate continua.
- **Limita mâinii** — ieșirea din masă, pauza sau afișarea scorului încheie delegarea, iar jucătorul pornește mâna următoare. Comenzile delegate acceptate folosesc același jurnal ca acțiunile manuale și consemnează originea.

</details>

[Componentele pentru Joc automat](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java)

## Suspendare, înlocuire și reluare

Activitățile din proces folosesc același repository. Fiecare activitate primește propriul handle revocabil.

```mermaid
flowchart LR
    accTitle: Proprietatea la activare, pauză și înlocuire
    accDescr: Activarea revendică proprietatea înainte de citire. O citire eșuată eliberează handle-ul. Pauza sau înlocuirea retrage dreptul proprietarului curent.
    START["Reia sau redeschide masa"] -->|revendică proprietatea| READ{"Citire reușită?"}
    READ -->|nu| RETRY["Eliberează și permite reîncercarea"]
    READ -->|da| ACTIVE["Activează sesiunea"]
    ACTIVE -->|pune pauză sau părăsește masa| REVOKE["Invalidează și eliberează"]
    ACTIVE -->|o activitate nouă revendică| REPLACE["Revocă handle-ul vechi"]
```

<details>
<summary><strong>Legendă — Ce supraviețuiește unei schimbări de activitate</strong></summary>

- **Citire reușită** — restaurează sesiunea salvată sau deschide meniul când lipsește checkpoint-ul. O eroare de citire lasă fișierul disponibil pentru diagnostic și permite reîncercarea pe același controller.
- **Pauză sau ieșire** — anulează callback-urile afișajului și cererea în lucru, invalidează generațiile și revocă handle-ul. Masa se reia de pe disc după revendicarea proprietății.
- **Înlocuire sau distrugere** — o revendicare nouă revocă handle-ul vechi, a cărui închidere ulterioară îl lasă valid pe cel nou. Distrugerea închide definitiv controller-ul și executorul.

</details>

Bundle-ul Android păstrează starea de afișare, de exemplu ruta și configurația mesei. Mutările acceptate se citesc din fișierul checkpoint-ului.

## Fișiere și erori

`RentzApplication` furnizează directorul de fișiere al aplicației și `cache/session-writes` aceluiași adaptor. Fiecare fișier se înlocuiește independent.

```mermaid
flowchart LR
    accTitle: Înlocuirea atomică a unui fișier de sesiune
    accDescr: Adaptorul scrie într-un fișier intermediar unic și îi sincronizează octeții înainte de înlocuire. Un eșec păstrează fișierul canonic anterior.
    DATA["Document UTF-8"] -->|scrie și sincronizează| STAGE["Fișier intermediar unic"]
    STAGE -->|încearcă| MOVE{"Înlocuire atomică reușită?"}
    MOVE -->|da| COMMIT["Fișier canonic nou"]
    STAGE -->|scriere sau sincronizare eșuată| FAIL["Raportează eroarea și curăță copia"]
    MOVE -->|nu| FAIL
```

<details>
<summary><strong>Legendă — Două fișiere cu autoritate diferită</strong></summary>

- **Checkpoint** — `session.json` păstrează seed-ul privat, comenzile acceptate și progresul opțional al realizărilor. Sesiunea și progresul actualizat se înlocuiesc împreună.
- **Proiecție debug** — `actor-view.json` publică mâna vizibilă, revizia curentă și [registrul public decontat](#actor-public-ledger). Auditul reface independent checkpoint-ul privat.
- **Eșec** — scrierea implicită cere `ATOMIC_MOVE` și curăță doar propriul fișier intermediar. Erorile de publicare debug au diagnostic separat de scrierea checkpoint-ului.

</details>

<a id="actor-public-ledger"></a>

### Registrul public al mâinilor încheiate

| Câmp | Semnificație |
| --- | --- |
| `view.completedHands` | Mâinile decontate în ordine. Lista pornește goală. Fiecare rând conține `number`, `chooser`, `contract`, `blind`, `points` și `totals`. |
| `view.chooser` într-o mână deschisă | Combină alegătorul curent cu rândurile pentru a verifica rotația și a reface punctele cumulate prin `PublicProgress.restore`. |
| Checkpoint privat | `session.json` păstrează seed-ul și comenzile acceptate pentru replay. Reluarea regenerează aceeași proiecție publică. |

[Proba Android de componentă](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) verifică o mână pe nevăzute și una la vedere, reface punctele cumulate din rândurile exportate și confruntă proiecția după reluare.

[Aplicația și persistența](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/RentzApplication.java) · [Testele adaptorului de fișiere](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/FileSessionStorageTest.java)

### Citirea checkpoint-ului

Reluarea reconstruiește masa din jurnalul comenzilor acceptate, prin aplicarea deciziilor consemnate.

```mermaid
flowchart LR
    accTitle: Citirea și validarea unui checkpoint privat
    accDescr: Documentul strict trebuie să aibă identitate acceptată și comenzi legale. Marcajele realizărilor se validează înainte de returnarea checkpoint-ului.
    DOC["JSON privat"] -->|parsează| VALID{"Formă și identitate valide?"}
    VALID -->|nu| STOP["Refuză și păstrează fișierul"]
    VALID -->|da| MARKS{"Progres absent sau valid?"}
    MARKS -->|nu| STOP
    MARKS -->|da| REPLAY{"Comenzi legale la replay?"}
    REPLAY -->|nu| STOP
    REPLAY -->|da| LOAD["Încarcă checkpoint-ul"]
```

<details>
<summary><strong>Legendă — Compatibilitate și progres local</strong></summary>

- **Document** — `SavedJson` citește un obiect JSON strict, cu câmpuri cunoscute și unice și cu seed întreg exact. Codec-ul cere schema acceptată, profilul regulilor consemnate și `RENTZ_PUBLIC_LOOKAHEAD_V1`.
- **Salvări vechi** — fără `rules` se alege `RENTZ_RULES_V1`, fără `sequenceOpening` se alege `ACTIVE_MIDDLE`, iar originea omisă devine `UNKNOWN`. Fiecare comandă se reaplică opțiunilor salvate sau implicite.
- **Progres** — codec-ul validează UUID-ul profilului, fusul și marcajele, inclusiv cheile, pragurile și zilele locale. Repository-ul local reutilizează progresul pentru același profil și fus, iar în celelalte cazuri pornește gol.

</details>

[Contractul documentului salvat](../../../rentz-lab-app/app/README.md#contractul-documentului-salvat) · [Componentele JSON](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java)

<a id="session-compatibility"></a>

| Intrare salvată | Compatibilitate |
| --- | --- |
| Reguli omise, V1 sau V2 | Păstrează finalurile vechi și premiile `LABORATORY_V1`. Următoarea scriere reușită consemnează V2 explicit. |
| V3 | Păstrează finalul la capturarea cărții care decide și `LABORATORY_V1`. |
| V4 | Păstrează ultimul loc unic și premiile `LABORATORY_V2`. |
| Câmpuri opționale | Folosește `ACTIVE_MIDDLE` fără deschidere explicită și derivă adversarii lipsă din seed. Salvează opțiunile explicite, originea și marcajele profilului potrivit. |
| Identitate incompatibilă | Refuză citirea și prima scriere. Fișierul original rămâne intact. |

[Cazuri de migrare pe fișiere](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/migration/SessionMigrationComponentTest.java)

## Verificare și reutilizare

[Componentele de lifecycle](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/) folosesc cozi și executori controlați, repository comun și IO injectabil. Testele intercalează explicit pauza, revendicarea, calculul și livrarea, fără `sleep` sau emulator.

| Nivel | Ce confruntă | Limită |
|---|---|---|
| Componente | Checkpoint durabil, rezultat depășit, revizie schimbată, erori IO, executor respins și reluare. | Nu execută lifecycle-ul sistemului Android. |
| Adaptor de fișiere JVM | Staging unic, înlocuire reală și refuz fără pierderea originalului. | Filesystem-ul și performanța Android se calibrează separat. |
| Compilare Android | Tipurile, compoziția aplicației și apelurile către controller. | Nu reprezintă acceptanță pe dispozitiv. |

Mecanismul transferabil este separarea dintre stare, calcul, proprietate și IO. Comenzile, restaurarea și deciziile Rentz rămân adaptoare ale domeniului; nu se mută în bibliotecile comune doar pentru a reutiliza forma coordonatorului.

[Arhitectură](ATF_Architecture.md) · [Contractul salvării](../../../rentz-lab-app/app/README.md) · [Acceptanță Android](../adapters/ATF_Android.md)
