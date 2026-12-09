# Transferul mecanismelor de testare și învățare

## Pe scurt

Ghidul explică ce a preluat Rentz și ce poate reutiliza un joc nou. Echipa jocului deține regulile, oracolele și promovarea politicilor; bibliotecile comune oferă infrastructura de verificare și publicare.

## Ce reutilizăm

| Mecanism | Reutilizare | Limită |
|---|---|---|
| Biblioteci comune | Perechi fizice JAR/POM și proveniență păstrate. | API JVM de testare; nu se introduce în runtime-ul Android al jocului. |
| Test Kit | Clasificare, comparații evaluate, lifecycle și port de publicare. | Așteptarea și semantica domeniului aparțin testului Rentz. |
| Publicare | Același API și stil Extent. | Publicator nou, fără tipuri de licitație sau scor Whist. |
| Izolare | Copie temporară, cache și rezultate externe. | Identități și spațiu de date Rentz proprii. |
| Prezentare | Coordonare, accesibilitate și separarea modelului de controale. | Un consumator validează separat modelul ecranului și dispozitivele sale. |

Proiectul nu copiază motorul Whist, algoritmul aplicației originale sau activele ei. Cartela de punctaj, atuul, licitația și seriile sunt concepte ale altui domeniu și nu intră implicit în modelul Rentz.

<a id="data-transfer-boundaries"></a>

## Ce date trec între procese?

Traseul datelor depinde de procesul care le citește. Rentz declară `android:allowBackup="false"`. Încărcarea sesiunii este locală, iar testele Android controlate au propriul traseu de captură și replay.

```mermaid
flowchart LR
    accTitle: Datele potrivite pentru reluare, diagnostic și calificare
    accDescr: Reluarea citește checkpoint-ul privat. Diagnosticul citește proiecția actorului. Calificarea păstrează capturile originale cu recipisele lor.
    NEED{"Ce trebuie să facă cititorul?"}
    NEED -->|reia partida| PRIVATE["Checkpoint privat și replay"]
    NEED -->|observă tura| DEBUG["Proiecție debug"]
    NEED -->|califică rularea| EVIDENCE["Originale și recipisă"]
    EVIDENCE -->|citează identitatea capturii| REVIEW["Recitire independentă"]
```

<details>
<summary><strong>Legendă — Ce poate deduce fiecare cititor</strong></summary>

- **Checkpoint privat** — restaurarea cere schema acceptată, identitate validă și replay legal. Seed-ul, comenzile acceptate și progresul profilului aparțin acestei frontiere.
- **Proiecție debug** — starea publică și vederea locului uman sincronizează testul. Acționează controalele prin interfață și citește separat jurnalul privat pentru oracolul de replay.
- **Captură originală** — păstrează sursa, identitatea încercării, calea originală și SHA-256 împreună cu recipisa. Observația din aplicația de referință rămâne dovadă pentru rularea și formatul ei.

</details>

[Manifest Android](../../../rentz-lab-app/app/src/main/AndroidManifest.xml) · [Contractul checkpoint-ului](../game/ATF_Lifecycle.md#citirea-checkpoint-ului) · [Retenția dovezilor](ATF_Retention.md) · [Propunerea LangGraph pentru revizuirea dovezilor](../verification/ATF_Qualification.md#langgraph-evidence-review)

### Încărcarea unui fixture de istoric izolat

Testul de istoric încarcă un jurnal calificat în pachetul izolat `ro.rentzlab.app.uisanity`. Recitește fișierul instalat înainte de verificările din interfață.

```mermaid
flowchart LR
    accTitle: Încărcarea unui fixture de istoric izolat
    accDescr: Testul de istoric înregistrează expunerea înainte de copiere. Octeții instalați trebuie să corespundă hash-ului calificat înaintea verificărilor de replay în interfață.
    FIXTURE["Jurnal de istoric calificat"] -->|înregistrează expunerea| EXPOSE["Intrare confirmată în registru"]
    EXPOSE -->|pregătește în pachetul izolat| COPY["Checkpoint instalat"]
    COPY -->|recitește| SAME{"SHA-256 coincide?"}
    SAME -->|nu| STOP["Oprește rularea cu eroare"]
    SAME -->|da| UI["Reia și verifică istoricul vizibil"]
```

<details>
<summary><strong>Legendă — Ce dovedește fiecare recipisă</strong></summary>

- **Expunere** — lansatorul înregistrează jurnalul ca dovadă de dezvoltare înainte de încărcare. Identitatea fixture-ului vine din componentele calificate.
- **Recitire** — testul oprește pachetul izolat înainte de copiere și confruntă jurnalul instalat cu SHA-256 al fixture-ului. Coincidența confirmă octeții ajunși în pachet.
- **Replay** — aplicația folosește în continuare decoderul obișnuit. Verificările de interfață confirmă istoricul vizibil separat de hash-ul fișierului recitit.

</details>

Driverul prototipului verifică separat cazul unei aplicații deja instalate. Confirmă că arhiva directorului `files` poate fi reprodusă și verifică arhiva restaurată prin SHA-256. Dacă directorul conține deja fișiere, actualizarea cere calificarea separată a migrării. [Lansatorul de istoric izolat](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Lansatorul sanity al prototipului](../../../atf-tests/tools/run-android-sanity.ps1)

### Când se înregistrează o captură ca expunere?

O copie a jurnalului permite reproducerea unei mâini observate. O distribuire deja expusă nu mai poate intra într-un lot rezervat sub alt nume sau alias de seed.

```mermaid
flowchart LR
    accTitle: Transferul jurnalului nativ în registrul expunerii
    accDescr: Lansatorul rezervă expunerea înaintea jocului sau replay-ului controlat. Marcajul rămâne activ când captura este incertă. Captura verificată se înregistrează înainte de eliberare.
    NATIVE["Rulare nativă sau replay controlat"] -->|rezervă înaintea expunerii| PENDING["Token în așteptare"]
    PENDING -->|verifică octeții originali| CAPTURE{"SHA-256 asociat și verificat?"}
    CAPTURE -->|nu| HOLD["Păstrează marcajul și blochează lotul rezervat"]
    CAPTURE -->|da| ENTRY["Înregistrează identitatea distribuirii"]
    ENTRY -->|scrie înainte de deblocare| DONE["Eliberează tokenul"]
```

<details>
<summary><strong>Legendă — Ce rămâne după transfer</strong></summary>

- **În așteptare** — calificarea unei partide native sau a reluării controlate a unui istoric folosește registrul comun. Arena refuză rularea pe lot rezervat cât timp există o expunere nativă nerezolvată.
- **Captură asociată** — `bind-exposure` asociază SHA-256 cu tokenul, iar `complete-exposure` verifică octeții și înregistrează seed-ul, numărul de jucători și hash-ul. Același token și aceeași captură pot fi retrimise după scrierea atomică.
- **Identitate** — Rentz compară starea efectivă de 48 de biți a generatorului pentru aceeași dimensiune a mesei. Păstrează registrul revizuit la calea canonică, cu expunerile anterioare, înaintea evaluării rezervate.

</details>

[Protocolul expunerii](../game/ATF_Learning.md#identitatea-distribuirii-și-expunerea) · [Controalele registrului](../../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

## Lecții aplicate

Transferă afirmația împreună cu sursa care o susține și cu un test capabil să o respingă.

```mermaid
flowchart LR
    accTitle: De la observație la verificarea executabilă
    accDescr: O afirmație cere o bază explicită și un control negativ independent. Dacă probele confirmă regula, noul domeniu o poate adopta.
    OBS["Observație sau declarație"] -->|clasifică| CLAIM{"Bază pentru o regulă executabilă?"}
    CLAIM -->|nu| PENDING["Păstrează afirmația deschisă"]
    CLAIM -->|da| CASE{"Probe pozitive și negative independente?"}
    CASE -->|nu| PENDING
    CASE -->|da| ADAPT["Califică regula și adaptorul local"]
```

<details>
<summary><strong>Legendă — Ce însoțește afirmația</strong></summary>

- **Bază** — păstrează diferența dintre declarația autorului, observație și ipoteză. Profilul YAML, manifestul regulilor și catalogul observațiilor parțiale au fiecare propriul consumator.
- **Probe** — rezolvarea unei referințe din manifest, execuția testului și confirmarea sensului regulii sunt verificări distincte. Test Kit păstrează comparația evaluată, iar jocul nou furnizează oracolul.
- **Adaptor** — verifică păstrarea stării după o comandă refuzată, folosește o cale nouă pentru fiecare captură și confruntă originalele. Califică separat JVM și API-urile dispozitivului.

</details>

| Frontieră | Contract de preluat |
|---|---|
| Replay și observație | Istoricul public reține actorul și contextul acțiunii după închiderea levatei. Păstrează seed-ul și comenzile acceptate în replay-ul privat. La o distribuire controlată, validează întregul pachet și înlocuiește doar distribuirea declarată. |
| Procese și fișiere | Păstrează etichetele Unicode independent de consolă și compară valorile decodate înainte de a acționa interfața. Checkpoint-urile numerotate și imuabile arată progresul, iar recipisa finală dă verdictul. |
| Runtime și cache | Fixează identitatea dependențelor și refuză intrările implicite goale din classpath. Protejează separat cache-ul cât timp un proces îi folosește JAR-urile. |

## Ce cere un consumator nou

Alege dovezile potrivite pentru întrebarea noului consumator. Un caz controlat califică o regulă sau o decizie. Progresul strategic cere și comparație pe un lot rezervat.

```mermaid
flowchart LR
    accTitle: Decizia de promovare pe baza experimentului
    accDescr: Întâi se verifică independent mecanismul, apoi identitatea distribuirilor din lotul rezervat. Un rezultat care trece criteriul strategic admite candidatul. O probă întreruptă sau neconcludentă păstrează reperul.
    RULE["Reguli și oracol local"] -->|testează cazul controlat| VALID{"Mecanism verificat?"}
    VALID -->|nu| RETAIN["Păstrează reperul și dovezile"]
    VALID -->|da| FRESH{"Lot rezervat admis?"}
    FRESH -->|nu| RETAIN
    FRESH -->|da| PAIR{"Comparația pereche trece criteriul?"}
    PAIR -->|nu sau neconcludent| RETAIN
    PAIR -->|da| ADMIT["Admite candidatul la revizie"]
```

<details>
<summary><strong>Legendă — Ce verifică fiecare poartă</strong></summary>

- **Mecanism** — definește pachetul, rolurile, acțiunile, terminarea și unitățile scorului, apoi verifică separat reluarea și continuarea. Oracolul citește fixture-ul controlat, iar politica primește observația permisă.
- **Lot rezervat** — îngheață generatorul, profilul de punctaj, politicile, rolurile adversarilor, bugetul, orizontul și obiectivul. Verifică expunerea după identitatea efectivă a distribuirii înainte de joc.
- **Comparație pereche** — schimbă politica doar la locul evaluat, grupează rotațiile după distribuire și compară alternativele pe aceleași lumi fezabile, numărând doar comparațiile terminate. Păstrează reperul și rezultatul negativ când pragul rămâne neatins.

</details>

Măsoară separat lucrul consumat și plafonul. Raportează obiectivul declarat înaintea expunerii și păstrează rezultatul împreună cu protocolul și incertitudinea. Folosește rădăcina și inventarul de testare ale consumatorului. [Evaluarea pereche Rentz](../game/ATF_Learning.md#paired-evaluation-evidence)

| Regim | Identitate și limită |
|---|---|
| Generare | Joc, variantă, generator, profil, seed și poziții; același seed din alt joc nu identifică aceeași distribuție. |
| Primă distribuire explicită | Identitatea fixture-ului și seed-ul continuării se păstrează separat; comparația politicilor nu editează rezultatele. |
| Evaluare rezervată | O partidă văzută nu devine rezervată prin schimbarea numelui directorului. |
| Progres strategic | O stare controlată permite comparație reproductibilă; calificarea cere și evaluare pe date noi. |

Înainte de transferul unui mecanism, numește responsabilul și folosește fixture-urile, oracolul de reguli și verificările de acceptanță ale consumatorului. Folosește [matricea de teste](../verification/ATF_TestMatrix.md) pentru a lega cazurile executabile de dovezile originale.

## Aplicare la Hold’em

Folosiți regulile Hold’em pentru a defini observația actorului și oracolul de decontare. Începeți cu verificări mici înaintea partidelor pereche.

- Observația actorului expune mâna proprie, masa, stivele, acțiunile și istoricul textual.
- Arena locală invocă politica actorului din observația lui, cu seed și buget controlate.

```mermaid
flowchart LR
    accTitle: Adaptarea observației și oracolului la Hold’em
    accDescr: Adaptorul propus verifică decontarea și frontiera observației înaintea comparației între politici pe lotul rezervat.
    RULES["Contractul regulilor Hold’em"] -->|definește poturile și rezultatele| ORACLE{"Oracolul confirmă decontarea?"}
    ORACLE -->|nu| FIX["Clarifică regula locală"]
    ORACLE -->|da| VIEW{"Intrările ascunse păstrează decizia?"}
    VIEW -->|nu| FIX
    VIEW -->|da| ARENA["Compară politicile înghețate"]
```

<details>
<summary><strong>Legendă — Ce aparține adaptorului local</strong></summary>

- **Decontare** — evaluează aceeași acțiune cu regulile consumatorului pentru pot și eligibilitate. Verifică printr-un oracol separat conservarea jetoanelor și egalitățile.
- **Observație** — schimbă intrările ascunse păstrând vederea actorului, acțiunile legale și seed-ul politicii. Arena poate păstra intrările private pentru replay, iar politica folosește vederea permisă.
- **Comparație** — pornește de la cazurile locale de mai jos. Păstrează separarea loturilor de reglaj și de evaluare rezervată când treci la partide pereche.

</details>

| Ordine | Preluăm mecanismul | Definim și verificăm în Hold’em |
|---|---|---|
| 1. Reguli și oracol | [Statutul regulii](../game/ATF_Rules.md#domeniu-și-statut), profil separat de strategie, comandă refuzată fără efect. | Stive, blinduri și ordine heads-up, sumă de call și unitatea de raise. Distingeți all-in sub minim de redeschiderea acțiunii. La decontare verificați eligibilitatea pe fiecare pot, egalitățile și regula jetonului impar. Confirmați variantele înainte de implementare. |
| 2. Observație și replay | [Proiecție proprie și jurnal separat](../game/ATF_Learning.md#informația-permisă), aceleași acțiuni acceptate la reluare. | Copiați colecțiile din observație și tipizați actorul, strada, acțiunea, suma și convenția sumei. Schimbați numai cărțile adverse, pachetul ascuns sau seed-ul dealerului: aceeași vedere și același seed separat al politicii trebuie să dea aceeași decizie. |
| 3. Componente | [Fixture mic și control negativ](../verification/ATF_Components.md#oracol-și-control-negativ), proprietăți și evaluator separat de AI. | Verificați conservarea jetoanelor la fiecare tranziție, refuzul fără schimbarea stării, clasarea celor mai bune cinci cărți cu un oracol independent și decontarea poturilor. Verificați invarianța la redenumirea culorilor și digestul replay-ului. |
| 4. Politică | [Ponderi contextualizate](../game/ATF_Learning.md#reguli-tactice-și-ponderi), limite explicite, rezervă legală și reper fix. | Porniți de la decizii legale și deterministe. Separați clasificarea mâinii, pot odds, textură și poziție de estimarea equity și de distribuția ponderată a mâinilor adverse. Pe stări mici, confruntați samplingul cu enumerarea exactă. |
| 5. Evaluare | [Separarea distribuirilor](../game/ATF_Learning.md#identitatea-distribuirii-și-expunerea), comparație pereche și refuz înainte de execuție. | Înghețați regulile, generatorul, politica, bugetul și metrica. Rejucați aceeași distribuire la poziții echivalente cu aceiași adversari; agregați întâi la nivelul distribuirii sau al sesiunii dacă stivele trec între mâini. Raportați big blinds la 100 de mâini, incertitudinea, drawdown-ul și costul. |

Transferați prin bibliotecile comune și adaptoare locale. Pragurile, ponderile, scorurile, seed-urile, replay-urile, codul Android și regulile Rentz rămân în jocul lor. Începeți local; eventualul transport se verifică separat cu mock-uri.

## Responsabilități rămase

[Feedback-ul Rentz](../../feedback/ATF_Rentz.md) deține confirmarea regulilor și integrarea viitoare. Cerințele generice pentru biblioteci sau API-ul guvernanței urmează responsabilul comun indicat în [feedback](../../feedback/README.md), cu probe și identitate de binar.
