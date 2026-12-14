# Construirea și evaluarea jucătorilor Rentz

## Pe scurt

Folosește o componentă pentru o decizie pe intrări controlate și evaluarea pereche pentru a compara politici pe distribuiri. Păstrează candidatul, bugetul și populația rezervată identificabile în [dovezile evaluării](#paired-evaluation-evidence).

## Domeniu și limite

Jucătorii urmăresc punctele profilului Rentz Lab, cu mâna proprie și informația publică. Regulile și strategia au modele separate.

| Politică | Alegerea sub-jocului | Alegerea cărții |
|---|---|---|
| Reper păstrat, `LabPolicy` | Estimare simplă după rangul propriu. | Rang minim în negative și maxim în pozitive ori secvențe. |
| Normal, `RentzPlayer` | Reperul simplu de alegere, cu limita declarată. | Reguli tactice publice, fără lumi adverse simulate. |
| Hard, `RentzPlayer` | Compară jocurile disponibile pe aceleași lumi ipotetice. | Mutare forțată, regulă publică a asului sau comparație prin continuarea mâinii. |

Hard folosește un buget explicit de lumi și tranziții. [Politica implicită](../../../config/rentz-policy.yaml) declară tactica și bugetul aplicației. Profilurile offline păstrează separat reperul de comparație, dovezile locale, euristicile și evaluarea partidei complete.

| Profil | Mecanism evaluat |
|---|---|
| [Hard cu dovadă publică](../../../config/rentz-hard-policy.yaml) | Păstrează tactica legacy și închide numai captura demonstrabilă a țintei la obiectivul mâinii. |
| [Contextual experimental](../../../config/rentz-contextual-policy.yaml) | Adaugă costul cărții și eliminarea penalității în continuarea proprie; o regulă locală corectă poate avea efect strategic negativ. |
| [Partidă experimentală](../../../config/rentz-match-policy.yaml) | Evaluează obiectivul terminal cu bugete aliniate; nu este implicitul produsului. |
| [Victorie și capturi publice](../../../config/rentz-victory-policy.yaml) | Păstrează marja până la ultima mână, apoi folosește clasamentul final. Adaugă capturi certe și enumerarea finalurilor mici. |

| Obiectiv explicit | Orizont și utilitate | Limită |
|---|---|---|
| `HAND_MARGIN` | Finalul mâinii: puncte proprii minus media adversarilor. | Nu folosește poziția în clasamentul final. |
| `MATCH_POINTS` | Finalul partidei: totalul propriu. | Maximizarea punctelor poate alege alt risc decât câștigarea partidei. |
| `MATCH_WIN_SHARE` | Finalul partidei: unu împărțit între liderii egali, zero pentru ceilalți. | Frecvență condiționată de lumile și continuarea simulate, fără probabilitate reală calibrată. |
| `MATCH_WIN_LAST_HAND` | Marja mâinii până la ultima distribuire. În ultima mână, media creditului de victorie are prioritate, apoi distanța față de cel mai bine clasat rival. | Obiectiv terminal numai când mâna curentă încheie partida. |
| `MATCH_WIN_PROVEN` | Pornește de la alegerea pe marja mâinii. În finalurile scurte de levată, o poate înlocui cu o carte care garantează primul loc. | Cere o dovadă completă în limita bugetului și păstrează alegerea inițială când dovada lipsește. |

## Informația permisă

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Distribuiri ipotetice și cărți private
    accDescr: Dovezile publice restrâng distribuirile simulate. Cărțile adverse reale și seed-ul distribuției rămân la oracolul arenei.
    OBS[Mână proprie și evenimente publice] -->|impune restricții| KNOW[Memorie fezabilă]
    KNOW -->|construiește| WORLDS[Lumi ipotetice comune]
    WORLDS -->|compară alternative la orizontul declarat| ROLL[Continuări ale mâinii sau partidei]
    ROLL -->|măsoară punctele| DECIDE[Decizie legală]
    SECRET[Cărți reale adverse și seed de distribuire] -->|rămân numai în| ORACLE[Oracolul arenei]
```

<details>
<summary><strong>Legendă — Distribuiri ipotetice și cărți private</strong></summary>

- Politica primește `Observation`, nu `RentzMatch`, generatorul sau fișierele arenei.
- Simulatorul poate urmări consecințele unei distribuiri ipotetice; aceasta nu devine observație a cărților reale adverse.

</details>

| Fapt public | Restricția folosită | Limită |
|---|---|---|
| Carte jucată | Este eliminată din necunoscute și atribuită actorului public. | Nu se elimină altă carte de același rang. |
| Aruncare în afara culorii cerute | Actorul nu mai poate avea acea culoare în cărțile rămase. | O culoare pe care nu a fost obligat să o urmeze nu devine automat absentă. |
| Pas în Rentz | Actorul nu putea avea o carte jucabilă la tabla din acel moment. | Continuările deschise ulterior rămân posibile. |
| Dimensiunea mâinii | Limitează capacitatea fiecărui loc. | Nu identifică rangurile singură. |
| Istoric public al mâinilor | Reface totalurile, rotația și sub-jocurile rămase fiecărui alegător. | Nu reconstruiește cărțile reale adverse sau seed-ul real. |

`KnowledgeSampler` validează jurnalul public, amestecă separat cărțile necunoscute și locurile vacante, apoi le potrivește, refăcând atribuiri când e necesar. `DecisionEvaluator` reia fiecare atribuire prin jurnalul public. Căutarea folosește aceste atribuiri ca distribuiri ipotetice.

<a id="sampler-calibration"></a>

### Comparație cu atribuirile exacte

| Verificare | Observație |
| --- | --- |
| Populație | Câte o poziție din finalul mâinii pentru fiecare dintre cele opt contracte, la fiecare dimensiune de masă de la trei la șase locuri. |
| Fezabilitate | Toate cele 4.096 de extrageri din fiecare poziție au aparținut mulțimii exacte permise de jocul public. În cele 32 de mulțimi a apărut fiecare atribuire fezabilă. |
| Frecvențe | Cea mai mare distanță de variație totală față de ponderi egale a fost 0,100206, într-o poziție de Regele de cupă cu șase locuri și 108 atribuiri fezabile. |

<details>
<summary><strong>Legendă — Cum citim frecvențele</strong></summary>

- **Mulțimea exactă** — enumeră toate atribuirile din finalul unei mâini cu cel mult șase cărți necunoscute. Urmează prima acțiune legală din mâini inițiale explicite până la prima poziție cu mai multe atribuiri.
- **Variație totală** — înjumătățește suma diferențelor absolute dintre frecvențele observate și ponderile egale. Probabilitățile adversarilor și pozițiile tipice cer calibrare proprie.

</details>

Profilul de victorie încearcă și enumerarea la cel mult șase cărți necunoscute.

- Construiește atribuiri distincte care respectă mărimea mâinilor și culorile excluse de jocul public.
- Folosește setul complet dacă încape în bugetul de lumi și tranziții pentru toate alternativele. Peste oricare plafon, revine la eșantionare.
- Limitează enumerarea la evaluarea mâinii curente, inclusiv când aceasta încheie partida.

<a id="q08-input-proofs"></a>

### Verificări offline pentru eșantionare și utilitate

| Frontieră | Probă directă |
| --- | --- |
| Jurnalul public și distribuirea fezabilă | Un jurnal valid păstrează pachetul activ, cărțile observatorului și lipsa culorii dedusă din joc. Ordinea invalidă, cărțile invalide și un pas care indică altă stare a tablei sunt respinse înainte de eșantionare. [Probe unitare pentru eșantionare](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/KnowledgeSamplerUnitTest.java) |
| Utilitatea pentru obiectivul declarat | Un vector fix de scoruri distinge marja mâinii, punctele partidei și creditul împărțit de victorie. Diferența cu semn măsoară distanța față de cel mai bun adversar. [Probe unitare pentru utilitate](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/MatchUtilityUnitTest.java) |
| Admiterea în căutare | Politica respinge o observație cu faza, actorul sau acțiunile disponibile greșite. O carte forțată este returnată cu zero simulări. [Probe unitare pentru admitere](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/SearchPolicyUnitTest.java) |

Probele de componentă verifică în continuare deciziile legale și rejucarea stării publice pe mai multe distribuiri. [Eșantionare în timpul jocului](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzAiTest.java) · [Strategia partidei](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzMatchStrategyTest.java)

### Dovada de victorie din ultimele levate

În ultima mână a partidei, dacă fiecare loc are cel mult două cărți și actorul are două mutări legale, Hard poate verifica distribuirea rămasă și toate răspunsurile legale. Pornește de la alegerea pe marjă și o schimbă numai când aceea nu garantează primul loc, iar alternativa câștigă fără egalitate în toate continuările. Motorul existent verifică obligația de culoare, câștigătorul levatei și scorul, inclusiv închiderea la captura țintei.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Dovada înaintea schimbării cărții
    accDescr: Evaluează răspunsurile legale în distribuiri compatibile. Înlocuiește alegerea inițială doar dacă alternativa este demonstrată în bugetul rămas.
    BASE[Alegere pe marja mâinii] -->|declanșează| WORLDS[Distribuiri compatibile]
    WORLDS -->|constrâng| PLAYS[Răspunsuri legale]
    PLAYS -->|determină| RANK[Scor final pentru fiecare continuare]
    RANK -->|certifică alternativa| MOVE[Schimbă cartea]
    RANK -->|păstrează alegerea| BASE
```

<details>
<summary><strong>Legendă — Dovada înaintea schimbării cărții</strong></summary>

- Dovada folosește bugetul rămas după căutare, cu un plafon de 4.096 tranziții.
- Se aplică sub-jocurilor pe levate.
- Profilul de capturi publice rămâne separat pentru evaluare.

</details>

## Reguli tactice și ponderi

| Context | Mecanism | Tip |
|---|---|---|
| Negativ, actor fără culoarea cerută | Elimină penalitatea disponibilă. La penalități egale, protejează ieșirile mici și preferă culorile scurte când adversarii mai au cărți din ele. | Numără cărțile nevăzute mai mari și mai mici din culoare. |
| Negativ, toate cărțile din culoarea cerută pierd | Joacă rangul cel mai mare care pierde sigur. De exemplu, sub damă, joacă valetul și păstrează cartea mai mică. | Normal aplică regula direct, iar Hard închide decizia pe baza levatei publice. |
| Negativ, la deschiderea levatei | Dacă toate cărțile adverse rămase din culoare sunt mai mari, tactica locală folosește cea mai mare ieșire sigur pierzătoare. | Păstrează rangurile mici pentru alte levate. Hard poate compara continuările. |
| Negativ, ultimul actor obligat să câștige | Candidatul minimizează costul propriei cărți, apoi elimină puterea mare la cost egal. | Penalitatea deja pe masă este aceeași pentru toate alternativele. |
| Zece de treflă cu dovadă publică | Fără treflă mai mare necunoscută în afara mâinii, folosește ieșirea câștigătoare și capturează ținta. | În `HAND_MARGIN`, dovada închide decizia fără sampling; nu certifică orizontul complet. |
| Whist pozitiv, ultimul loc | Câștigă cu cel mai mic câștigător disponibil. | Rang verificabil în levata completată. |
| Zece de treflă, levată imposibil de câștigat | Păstrează ținta dacă există altă aruncare legală. | Regulă locală, fără promisiune de captură viitoare. |
| Secvențe | Ponderează cărțile proprii conectate, frontierele eliberate și apropierea actorului sărit de terminare. | Caracteristici recalculate din context. |
| As legal în secvențe | Elimină asul cu tură suplimentară, păstrând celelalte continuări legale. | Scurtătură publică, în varianta laboratorului. |

În profilul de victorie, o carte mai mare rămasă poate amenința levata curentă numai dacă un loc care urmează o poate deține.

- La Whist, câștigătorul sigur cel mai mic departajează estimările egale. Căutarea evaluează și păstrarea câștigătorilor prin cedarea levatei.
- La Zece de treflă, captura sigură închide decizia când ținta este deja în levată sau chiar cartea jucată.

Coeficienții din `PolicySettings` sunt fixați de candidat. Contextul se schimbă după mutări; coeficienții nu se rescriu automat după o victorie sau înfrângere.

| Intrare | Consum efectiv |
|---|---|
| YAML de strategie | `PolicyInputs` verifică schema, parametrii și legăturile către cod/teste. Schema reperului are probă de paritate cu fabrica; schema candidatului declară separat obiectivul complet. |
| Arena JVM | Protocolul fixează fișierul de politică, obiectivul, bugetul și familiile înainte de expunerea datelor. `HARD_REFERENCE` este reper de evaluare păstrat, nu al treilea nivel din meniu. |
| Aplicația Android | Folosește `PolicySettings.defaults()` din APK cu tactica `PUBLIC_VOID_AWARE`. Politica de referință pentru comparații rămâne `handMarginReference()`. |

Schimbarea valorilor implicite cere actualizarea configurației, a fabricii și a verificării lor, apoi reconstruirea candidatului. Un profil diferit transmis explicit motorului are identitate distinctă în evaluare.

```text
utilitate = puncte_proprii − media_punctelor_adverse
estimare  = media_utilităților_lumilor
alegere   = estimare − pondere_risc × abatere_standard
```

Aceeași colecție de lumi este folosită pentru toate alternativele dintr-o decizie. Formula selectează utilitatea obiectivului declarat; numai reperul `HAND_MARGIN` folosește expresia marjei din prima linie.

## Orizontul întregii partide

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Continuări până la finalul partidei
    accDescr: Restaurează totalurile publice și portofoliul rămas, apoi evaluează fiecare alternativă până la final cu același seed ipotetic.
    LEDGER[Rezultate publice imuabile] -->|refac totaluri și alegeri rămase| RESTORE[Stare ipotetică validată]
    SAMPLE[Mână proprie și lume fezabilă] -->|furnizează distribuirea curentă| RESTORE
    RESTORE -->|aplică alternativa și evenimentele publice| FUTURE[Continuare tactică până la terminare]
    SHUFFLE[Seed ipotetic comun alternativelor] -->|distribuie mâinile viitoare| FUTURE
    FUTURE -->|evaluează obiectivul final| UTILITY[Utilitate comparabilă]
```

<details>
<summary><strong>Legendă — Continuări până la finalul partidei</strong></summary>

- `fromPublicProgress` validează rotația, portofoliul, fondul, alocarea pe locuri și cumulul din registrul public.
- `FullMatchRollout.restore` confruntă totalurile și rejucarea mâinii curente.
- Lipsa istoricului complet refuză obiectivul de partidă.
- [Contractul registrului](ATF_Architecture.md#admiterea-scorurilor-din-registru)

</details>

| Mecanism | Contract și limită |
|---|---|
| Alocarea sub-jocurilor | Alegerea curentă dispare din portofoliul alegătorului; continuarea consumă toate alegerile rămase în ordinea legală. |
| Viitor comun | Alternativele primesc aceleași distribuiri ipotetice viitoare, derivate din sampler; seed-ul real nu este intrare. |
| Actorii simulați | Continuarea proprie poate folosi tactica nouă; adversarii păstrează modelul tactic legacy declarat și văd numai mâna ipotetică proprie. Nu există căutare Hard recursivă sau citire a dificultății reale a adversarului. |
| Cost | Număr maxim de lumi și plafon de tranziții pe decizie; timpul și lucrul efectiv sunt păstrate separat. |
| Egalitate de utilitate | Obiectivele complete folosesc marja față de lider numai la egalitate a estimării primare în toleranța numerică. |
| Istoric validat | Se verifică consistența registrului, nu se demonstrează retrospectiv legalitatea fiecărei cărți din mâinile deja încheiate. |
| Eroare de model | O continuare mai lungă poate amplifica o tactică slabă sau variația distribuirilor; nu demonstrează forță mai mare. |

[Regresiile situaționale](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzMatchStrategyTest.java) separă punctele de victorie, avantajul public de cărțile curente și observația permisă de secretele reale. Componentele tactice păstrează separat aruncarea penalității, pasul, asul și frontierele de sosire.

## Buget și comparabilitate

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Plafoane egale și lucru efectiv
    accDescr: Păstrează numai loturile complete pentru toate alternativele. Oprește simetric și folosește tactica explicită dacă niciun lot nu este complet.
    LIMIT[Plafoane declarate] -->|limitează tranzițiile| BATCH[O lume comună tuturor alternativelor]
    BATCH -->|confirmă toate continuările| COMMIT[Estimări comparabile]
    BATCH -->|refuză lotul incomplet| STOP[Oprire simetrică]
    STOP -->|păstrează loturile complete| COMMIT
    STOP -->|fără lot complet| FALLBACK[Tactică publică explicită]
```

<details>
<summary><strong>Legendă — Plafoane egale și lucru efectiv</strong></summary>

- `RolloutBudget` numără alegerea, rejucarea publică și tranzițiile înainte din continuare.
- Sampling-ul, alocarea obiectelor și timpul procesorului nu sunt unități ale acestui plafon; duratele măsurate rămân vizibile separat.

</details>

| Frontieră | Contract |
|---|---|
| Lot comun | O lume contribuie numai după încheierea tuturor alternativelor; un prefix favorabil primei cărți nu intră în medie. |
| Buget epuizat | Se folosesc loturile comune complete; dacă lipsesc, decizia raportează fallback public, fără estimări parțiale. |
| Receipt de decizie | Lumi cerute/completate, alternative, tranziții, plafon și epuizare; mutările forțate și dovezile publice nu inventează sampling. |
| Setări comparabile | Numărul maxim de lumi, plafonul de tranziții și riscul sunt aliniate; raportul arată și consumul efectiv, fallback-urile și timpul în decizii. |
| Orizont lung | Poate consuma mult mai multe tranziții la aceleași plafoane; egalitatea parametrilor nu este egalitate de latență sau precizie. |
| Reproductibilitate | Profilurile vechi păstrează tactica legacy; schema strategiei contextualizează obiectivul, tactica și plafonul. Un candidat nou nu rescrie politica implicită. |

## Îmbunătățire și evaluare

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Fixarea candidatului înaintea evaluării
    accDescr: Distribuirile de dezvoltare orientează regresiile mici. Evaluează candidatul fixat pe distribuiri noi, urmărite de registrul de expunere.
    DEV[Distribuiri de dezvoltare] -->|localizează pierderea| QUESTION[Întrebare despre o decizie]
    QUESTION -->|restrânge| CASE[Regresie mică]
    CASE -->|califică| FREEZE[Surse și protocol înghețate]
    FREEZE -->|admite prin registru| FRESH[Evaluare nouă]
    FRESH -->|arată progres sau regresie| REVIEW[Decizie explicită]
```

<details>
<summary><strong>Legendă — Fixarea candidatului înaintea evaluării</strong></summary>

- Registrul înregistrează expunerea înaintea rulării, inclusiv în caz de întrerupere.
- Modificarea candidatului sau numelui directorului nu redeschide distribuirile deja văzute; ele rămân disponibile pentru diagnostic, cu rolul original păstrat.

</details>

<details>
<summary><strong>Condiții de validare</strong></summary>

Documentul registrului are schemă închisă: cheile duplicate, documentele suplimentare, tipurile coercibile și câmpurile necunoscute sunt refuzate înaintea scrierii. O intrare invalidă păstrează octeții existenți; nu declanșează resetarea registrului. [Regresiile de validare](../../../atf-tests/src/test/java/atf/rentz/EvaluationRegistryValidationTest.java) confruntă fiecare refuz cu vecinul valid și cu memoria expunerilor anterioare.

</details>

| Mecanism | Verificare |
|---|---|
| Corectitudinea jocului | `OfflineGameAudit` recalculează legalitatea publică, capturatorul, punctele și terminarea, separat de politica evaluată. |
| Identitatea datelor | Namespace-ul jocului, versiunea generatorului, numărul de jucători și starea efectivă a generatorului. Protocolul păstrează seed-ul original pentru reproducere, iar sursa candidatului are identitate separată. |
| Retenție | Rezumatul păstrează toate comparațiile. Dacă retenția este activă, se păstrează jurnalele candidatului pentru diferențele de marjă cele mai mici și, dacă nu e deja inclusă, cea mai mare. |
| Diagnostic | O pierdere nu etichetează automat mutarea drept greșită; regresia cere o regulă, o invariantă sau o comparație independentă. |

<a id="paired-evaluation-evidence"></a>

### Cum citești o evaluare pereche

La fiecare poziție, arena compară două partide. În jurul locului evaluat rămân aceiași adversari, cu același seed și profil de scor. Toate rotațiile aceleiași distribuiri intră într-un singur grup statistic pe familie.

```mermaid
flowchart LR
    accTitle: De la partide pereche la grupuri statistice
    accDescr: Două partide la același loc produc o diferență. Arena agregă toate locurile unei distribuiri înainte de bootstrap, separat pentru fiecare familie.
    INPUT["Seed, loc, familie"] -->|joacă| CANDIDATE["Partida candidatului"]
    INPUT -->|rejoacă| CONTROL["Partida de control"]
    CANDIDATE -->|furnizează scorul| PAIR["Diferență la loc"]
    CONTROL -->|furnizează reperul| PAIR
    PAIR -->|grupează rotațiile| DEAL["O medie pe distribuire"]
    DEAL -->|reeșantionează| ESTIMATE["Limită pe familie"]
```

<details>
<summary><strong>Legendă — Ce rămâne fix și ce se măsoară</strong></summary>

- **Control cu căutare** — `HARD_REFERENCE` înlocuiește doar jucătorul evaluat, cu tactica și ponderile legacy. Numărul de lumi, riscul și plafonul de tranziții se aliniază cu candidatul, iar familia stabilește adversarii ambelor brațe.
- **Control fără căutare** — politica familiei ocupă întreaga masă în control. Arena poate reutiliza acea partidă pe toate locurile când politica de control și cea a adversarilor coincid.
- **Diferență la loc** — marja scade media adversarilor din scorul actorului. Creditul este `0` la înfrângere și `1/k` când `k` jucători împart primul loc.
- **Limită pe familie** — patru rotații la o masă de patru dau un singur grup statistic. Bootstrap-ul determinist reeșantionează distribuiri, cu prag de opt grupuri și nivel unilateral `1 − 0,05 / numărul familiilor`.

</details>

De exemplu, la locul cu indicele `1`, scorurile de control `[15, 20, 25]` dau o marjă `0` și credit `0`. Scorurile candidatului `[20, 40, 40]` dau o marjă `10` și credit `0,5`. Diferența de marjă `+10` intră cu celelalte rotații în media distribuirii.

Obiectivul declarat alege metrica familiei. `HAND_MARGIN` folosește diferența de marjă finală, `MATCH_POINTS` diferența de puncte, iar variantele `MATCH_WIN_*` diferența de credit de victorie.

| Dovadă | Ce răspunde |
|---|---|
| `protocol.json` | Ce candidat, familii, distribuiri și plafoane au fost fixate? |
| `summary.json` | Ce s-a măsurat la fiecare loc și ce limită rezultă pentru metrica aleasă înaintea expunerii? |
| `admission.json` | Corespunde rezumatul referințelor de încredere și sunt îndeplinite criteriile strategice? |
| `arena-extent.html` | Cum arată criteriile și valorile fiecărei familii? CLI-ul publică raportul după verificarea coerenței, inclusiv pentru dovezi coerente fără promovare. |

Folosește jurnalul reținut pentru a extrage starea publică a unei decizii. Regresia focalizată confruntă starea cu regula și cu un caz vecin.

[Arena](../../../atf-tests/src/main/java/atf/rentz/OfflineArena.java) · [Testele agregării](../../../atf-tests/src/test/java/atf/rentz/evaluation/ClusteredEvaluationTest.java)

[Calificarea livrării și revizia LangGraph propusă](../verification/ATF_Qualification.md#recovering-qualification) tratează dovezile de release.

<a id="signed-0366-policy"></a>

### Hard în APK-ul semnat 0.36.6

Politica a ratat pragul de admitere offline. Evaluarea se încheie cu decizia de a păstra ediția publicată și de a opri promovarea pe baza acestor rezultate.

Arena a folosit 16 distribuiri noi la patru locuri, toate cele patru rotații și două familii de adversari. Fiecare partidă a candidatului a avut pereche cu reperul Hard, pe aceeași distribuire, în același loc și împotriva acelorași adversari.

| Familie de adversari | Perechi | Credit candidat | Credit reper | Limită inferioară |
| --- | ---: | ---: | ---: | ---: |
| `NORMAL` | 64 | 0,6563 | 0,6094 | -0,0156 |
| `HARD_REFERENCE` | 64 | 0,2969 | 0,2500 | -0,0625 |

Limita este unilaterală, la 97,5% pentru fiecare familie. Promovarea cere o limită strict pozitivă a creditului de victorie în ambele familii.

APK-ul semnat leagă proba de setările livrate `MATCH_WIN_PROVEN` și `PUBLIC_VOID_AWARE`, cu opt lumi și 65.536 de tranziții. Recipisa smoke arhivată pentru Android API 28 identifică același APK prin SHA-256. O schimbare de motor sau de politică cere admitere proprie.

[Dovezile originale ale arenei și samplerului](evidence/rentz-0366-ai-evidence.zip) · [SHA-256](evidence/rentz-0366-ai-evidence.zip.sha256) · [APK-ul publicat](../../../artifacts/README.md)

<details>
<summary><strong>Conținut și reutilizare</strong></summary>

Arhiva păstrează protocolul, scorurile pereche, jurnalele selectate, logurile, XML-urile originale, recipisa smoke pentru APK-ul semnat și extrasul din bytecode. Stările generatorului din lot au fost expuse. Folosește-le pentru reproducere și rezervă un lot nou pentru o altă admitere.

Logul refuzului și `admission.json` sunt originale. `closeout.json` consemnează reluarea independentă a verdictului și verificarea runtime-ului, după ce lansatorul vechi a omis recipisa de execuție. [Lansatorul corectat](../../../atf-tests/tools/run-arena.ps1) păstrează `execution.json` când Java refuză promovarea.

</details>

### Identitatea distribuirii și expunerea

[DealSeed](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/deal/DealSeed.java) definește identitatea pentru generatorul `jvm-shuffle-eight-cards-v1`. Cei 48 de biți inferiori ai seed-ului identifică starea efectivă la inițializarea generatorului. Aceeași stare și același număr de jucători repetă fluxul distribuirilor.

| Frontieră | Regulă |
|---|---|
| Protocol și lot | Două valori cu aceeași stare efectivă refuză lotul înainte de simulare. Aceeași verificare protejează intrarea directă în registru. |
| Istoric | Registrul citește istoricul v1 și păstrează ordinea intrărilor la trecerea în v2. Un refuz păstrează octeții vechi, inclusiv când istoricul conține mai multe etichete ale aceleiași stări. |
| Dezvoltare | Același seed original poate fi reluat în dezvoltare dacă toate expunerile care îi corespund sunt de dezvoltare și folosesc exact acea valoare. Eticheta lotului poate fi diferită. |
| Evaluare rezervată | Arena cere registrul v2 revizuit și asociat căii comune. O stare expusă anterior pentru aceeași masă refuză evaluarea nouă. O stare rezervată refuză reutilizarea ulterioară în dezvoltare. |
| Agregare | `ClusteredEvaluation` refuză aliasurile înainte de bootstrap și grupează toate rotațiile aceleiași stări. Pragul este de opt clustere, cu o corecție pentru numărul familiilor declarate. |

Arena și lansatoarele native folosesc registrul comun din rădăcina de date a instalării. Lansatorul arenei și punctul de intrare Java refuză o cale alternativă. Copierea registrului v2 păstrează asocierea cu destinația originală.

- **Revizie.** Proprietarul verifică expunerile, declară responsabilul și păstrează referința deciziei. Un istoric gol cere o revizie explicită pentru o instalare curată.
- **Migrare.** Inițializarea atomică păstrează ordinea intrărilor existente. Revizia poate adăuga expuneri la finalul istoricului. [Comanda de inițializare](../../../atf-tests/README.md#inițializarea-registrului)

La schimbarea generatorului, definiți întâi echivalența distribuirilor și tratamentul istoricului.

#### Expunerea în calificarea nativă

O distribuire văzută pe dispozitiv devine expunere de dezvoltare. Marcajul din registrul comun ține evaluarea rezervată în așteptare până la asocierea și înregistrarea jurnalului original.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"sequence":{"mirrorActors":false,"actorMargin":35,"width":120,"height":34,"messageMargin":14,"diagramMarginX":8,"diagramMarginY":8,"boxMargin":7,"actorFontSize":15,"messageFontSize":14}}}%%
sequenceDiagram
    accTitle: De la rezervarea nativă la expunerea înregistrată
    accDescr: Lansatorul rezervă tokenul înaintea distribuirii și leagă amprenta jurnalului. Registrul scrie expunerea înainte să elibereze marcajul.
    participant RUN as Lansator nativ
    participant REG as Registru
    participant LOG as Jurnal original
    RUN->>REG: Rezervă înaintea distribuirii
    RUN->>LOG: Păstrează captura
    RUN->>REG: Asociază SHA-256
    RUN->>REG: Cere finalizarea
    REG->>LOG: Verifică seed, locuri și hash
    alt Captură confirmată
        REG-->>RUN: Scrie și eliberează
    else Captură neconfirmată
        REG-->>RUN: Refuză și păstrează marcajul
    end
```

<details>
<summary><strong>Legendă — De unde reiei după o întrerupere</strong></summary>

- **Token fără amprentă** — identifică jurnalul original și folosește `bind-exposure <registru> <token> <sha256>`. Păstrează marcajul cât timp captura lipsește sau identitatea ei rămâne incertă.
- **Captură asociată** — folosește `complete-exposure <jurnal> <registru> <token>` prin classpath-ul calificat. Registrul refuză un jurnal cu alți octeți și păstrează rezervările altor rulări.
- **Expunere scrisă** — o reluare cu același token și aceeași captură recunoaște înregistrarea, inclusiv după eliberarea marcajului. Recuperarea unui marcaj vechi reconfirmă seed-ul și masa dacă există deja o expunere pentru acel token.

</details>

Jurnalul de istoric se înregistrează înainte de încărcare. Traseele care joacă sau încarcă un jurnal folosesc dovada de componente a adaptorului nativ, indicată prin `ComponentRun` când build-ul nu o declară. Traseul dedicat Ajutorului nu expune distribuiri.

Recipisa păstrează numele, SHA-256 și tokenul jurnalului. [Testele registrului](../../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java) verifică jurnalul străin, octeții modificați, refuzul aliasului și reluarea după scriere.

## Admiterea rezultatelor reluate

Admiterea verifică dacă rezultatul poate fi refăcut din perechile declarate și din intrări de încredere. O evaluare coerentă poate păstra reperul dacă progresul strategic rămâne nedovedit.

```mermaid
flowchart LR
    accTitle: Coerența dovezii și eligibilitatea pentru promovare
    accDescr: Contextul independent și rezumatul permit verificarea perechilor și recalcularea. Numai datele coerente intră în evaluarea criteriilor strategice.
    TRUST["Context independent"] -->|fixează| CHECK{"Coerență confirmată?"}
    SUMMARY["Rezumat primit"] -->|oferă perechile| CHECK
    CHECK -->|nu| INVALID["Refuz cu diagnostic"]
    CHECK -->|da| STRATEGY{"Criterii îndeplinite?"}
    STRATEGY -->|nu| KEEP["Păstrează reperul"]
    STRATEGY -->|da| REVIEW["Eligibil pentru promovare"]
```

<details>
<summary><strong>Legendă — Ce poate schimba verdictul</strong></summary>

- **Context independent** — `Expected` fixează identitatea sursei, politica și profilul de scor din snapshot. Protocolul fixează candidatul, familiile, seed-urile, locurile, lumile și retenția.
- **Coerență** — se cere exact o pereche pe familie, seed și loc, cu scoruri, credite și costuri posibile. Evaluatorul reface agregatele, limitele și selecția jurnalelor din acele perechi.
- **Eligibilitate** — `FRESH_EVALUATION` cere familiile `NORMAL` și `HARD_REFERENCE`. Fiecare familie declarată trebuie să aibă suficiente distribuiri, limita inferioară strict pozitivă pentru obiectivul fixat și creditul de victorie cel puțin la nivelul controlului.
- **Reper** — o medie favorabilă cu limită `null`, zero sau negativă lasă rezultatul neeligibil. Bootstrap-ul descrie lotul și protocolul fixat, iar repetarea adaptivă a încercărilor cere propriul control experimental.

</details>

[Evaluatorul de admitere](../../../atf-tests/src/main/java/atf/rentz/arena/PromotionAdmission.java) verifică limitele de scor pentru toate contractele, inclusiv penalitățile repetate din Totale și dublarea. Auditul tranzițiilor stabilește scorul efectiv.

<details>
<summary><strong>Implementare și verificări</strong></summary>

| Actor | Configurație folosită la joc |
|---|---|
| HARD | Profilul solicitat, cu numărul de lumi al protocolului. |
| HARD_REFERENCE | Tactică legacy, obiectiv de căutare HAND_MARGIN și ponderile reperului. Numărul de lumi, riscul și plafonul de tranziții sunt potrivite cu profilul solicitat. |
| NORMAL | Politică euristică, fără căutare pe lumi. |
| BASELINE | Alegerile deterministe ale LabPolicy, fără căutare pe lumi. |

Pentru un candidat cu căutare, controlul folosește HARD_REFERENCE la locul evaluat. Pentru ceilalți candidați, controlul folosește politica familiei la întreaga masă. Raportul Extent afișează profilul cerut separat de actorii efectivi și compară plafoanele când ambii actori evaluați folosesc căutare.

</details>

| Intrare sau etapă | Contract |
|---|---|
| Context independent | Protocolul și sursa calificată provin din receipt-urile verificate. Politica și profilul de scor se citesc din snapshot-ul fixat. Contextul Expected se construiește din aceste intrări. |
| Declarație completă | declaredProtocol păstrează inclusiv candidat, ordine, seed-uri, jucători, lumi, retenție și fișier de politică. Un rezumat istoric fără această declarație rămâne lizibil, fără admitere retrospectivă. |
| Configurație și politică efectivă | Protocolul suprascrie numărul de lumi. [ArenaPolicies](../../../atf-tests/src/main/java/atf/rentz/arena/ArenaPolicies.java) leagă obiectivul evaluării de actorul candidat și, pentru fiecare familie, de adversari și control. Rezumatele fără această declarație rămân lizibile și sunt refuzate la admitere. |
| Profilul de scor executat | Rezumatul, partidele reținute și Extent păstrează profilul tipizat folosit pentru ambele brațe. Admiterea compară penalizările, recompensele și ordinea premiilor cu profilul de încredere. Un rezumat istoric fără profil poate fi citit și este refuzat la admitere. |
| Lansare CLI | Manifestul cu amprente verificate trebuie să includă fișierul de scor. Profilul citit din snapshot configurează rularea și furnizează așteptarea la admitere. |
| Perechi | Exact o pereche pentru fiecare familie, seed și loc. Se verifică actorii, diferența de marjă, creditul și costurile înaintea agregării. |
| Marjă și credit | Marja este scorul locului minus media adversarilor. Creditul este zero la înfrângere și 1/k când k jucători împart primul loc. O marjă pozitivă permite și înfrângerea. Creditul pozitiv la marjă zero cere egalitatea întregii mese. |
| Filtre numerice pentru scor | În fiecare braț, scorul final și suma adversarilor implicată de marjă sunt multipli ai divizorului comun al contribuțiilor profilului de încredere. Suma adversarilor trebuie să fie întreagă. Profilul cu contribuții zero impune egalitatea întregii mese. |
| Deficitul adversarilor | Pentru un lider cu credit pozitiv, fiecare loc aflat sub primul loc contribuie cu minimum un pas de scor la deficitul total. Admiterea calculează deficitul din suma întreagă verificată. |
| Recalculare | [FamilyAnalysis](../../../atf-tests/src/main/java/atf/rentz/arena/FamilyAnalysis.java) reface agregările, costurile, clusterele și bootstrap-ul din perechi. Comparația include întregul rezultat, nu doar flag-ul promotes primit. |
| Retenție | Numele jurnalelor trebuie să corespundă selecției declarate de protocol. Validarea numelor nu verifică octeții fișierelor externe. |

[Componentele de admitere](../../../atf-tests/src/test/java/atf/rentz/ArenaAdmissionTest.java) păstrează vecinul complet și coruperi independente ale identității, populației, bugetului și agregărilor. API-ul public de promovare cere context explicit; forma fără Expected nu mai este disponibilă.

Admiterea verifică structura și coerența perechilor declarate. Nu autentifică un fișier primit și nu rejucă fiecare carte; proveniența artefactului, inventarul runtime-ului și auditul tranzițiilor au contracte separate. Un expeditor care fabrică întregul set de date nu devine de încredere prin simpla coerență aritmetică.

## Trecerea către produs și interfață

| Etapă | Criteriu înaintea extinderii |
|---|---|
| Motor și politici | Componente trecute, observație permisă, limită de cost și jocuri offline validate. |
| Aplicație locală | Android folosește politica implicită prin `RentzPlayer`. [Proiecția debug](ATF_Lifecycle.md#actor-public-ledger) transportă registrul mâinilor decontate. Califică strategia selectată pe APK-ul semnat înaintea promovării. |
| E2E | Scenarii pornite și parcurse prin interfață, rezervare exclusivă, date și afișaj păstrate, capturi native și scor confruntat cu oracolul. |

O partidă offline sau un rezultat injectat nu se raportează ca joc prin interfață. [Transferul](../delivery/ATF_Transfer.md) păstrează lecțiile reutilizabile; [componentele](../verification/ATF_Components.md) și [feedback-ul](../../feedback/ATF_Rentz.md) dețin verificarea și lacunele active.

## Separarea mecanismelor și refactorizarea sigură

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Frontierele evaluării pereche
    accDescr: Restaurează progresul public, simulează distribuiri comune, agregă loturile complete și compară politicile în evaluări pereche.
    LEDGER[Registru public] -->|validează| RESTORE[Progres restaurat]
    RESTORE -->|alimentează| MATCH[Tranziții de joc]
    MATCH -->|simulează| WORLDS[Lumi comune]
    WORLDS -->|agregă atomic| MOMENTS[Estimări]
    MOMENTS -->|alimentează| FAMILY[Evaluare pereche]
```

<details>
<summary><strong>Legendă — Frontierele evaluării pereche</strong></summary>

- Progresul public validează programul și profilul.
- Continuarea jocului și resursele de căutare au responsabilități separate.

</details>

<details>
<summary><strong>Implementare și verificări</strong></summary>

| Responsabilitate | Implementare și invariantă |
|---|---|
| Progres public | [PublicProgress](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/progress/PublicProgress.java) admite numai alocările compatibile cu programul și profilul. Rezultatul copiază datele publice în structuri imuabile. |
| Tranziție | [RentzMatch](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/RentzMatch.java) păstrează fațada; traseele pentru secvențe și levate rămân distincte. |
| Evaluare | [DecisionEvaluator](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/search/DecisionEvaluator.java) păstrează ordinea lume–alternativă, seed-ul ipotetic și consumul plafonului. |
| Estimări | [DecisionMoments](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/search/DecisionMoments.java) admite numai loturi complete; ordinea stabilă, riscul și criteriul de departajare rămân explicite. |
| Experiment | [FamilyAnalysis](../../../atf-tests/src/main/java/atf/rentz/arena/FamilyAnalysis.java) agregă rotațiile, metrica și costurile fără simulare sau I/O. OfflineArena deține execuția, registrul expunerii și retenția. |

</details>

Refactorizarea păstrează un reper compilat înaintea schimbării și compară observațiile publice, mutările, estimările, scorurile, lumile complete, fallback-urile și tranzițiile efective. Timpul este măsurat separat: variația duratei nu dovedește schimbarea strategiei, iar o partidă identică nu înlocuiește regresiile situaționale.

Protocolul, sursa și rezultatele comparației rămân în depozitul extern. Separarea responsabilităților permite schimbarea agregării sau a infrastructurii fără promovarea tacită a unui profil YAML; [transferul către alt joc](../delivery/ATF_Transfer.md) păstrează această limită.
