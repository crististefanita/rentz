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

## Lecții aplicate

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Infrastructură comună și reguli ale jocului
    accDescr: Consemnează certitudinea observației, dovedește regula independent și apoi adaptează la produs modelul verificat.
    OBS[Observație] -->|primește statut| CLAIM[Afirmație]
    CLAIM -->|definește| CASE[Componentă independentă]
    CASE -->|califică| MODEL[Model de domeniu]
    MODEL -->|permite| ADAPTER[Adaptor de produs]
```

<details>
<summary><strong>Legendă — Infrastructură comună și reguli ale jocului</strong></summary>

- Kitul și biblioteca păstrează comparația evaluată.
- Regula și oracolul se definesc în noul domeniu; aceeași prezentare HTML nu implică aceeași legalitate sau aceeași semnificație a scorului.

</details>

- Declarația autorului, observația și ipoteza au stări separate înaintea implementării.
- Profilul YAML executabil, manifestul regulilor și catalogul observațiilor parțiale au consumatori și limite distincte; necunoscutul nu devine implicit zero sau valoare de preset.
- Politica primește observație, nu obiectul sesiunii cu mâinile adverse.
- Istoricul public păstrează actorul și contextul acțiunii, astfel încât inferența să nu piardă informația după închiderea levatei.
- O comandă refuzată păstrează starea; închiderea și următoarea distribuire sunt operații distincte.
- O distribuire controlată validează întregul pachet și înlocuiește numai distribuirea declarată; datele oracolului nu intră în observația politicii.
- Rezolvarea unei referințe din manifest nu echivalează cu execuția testului sau confirmarea semantică a regulii; fiecare are calificare proprie.
- Testele JVM și API-urile Android se califică separat; versiunea limbajului nu stabilește disponibilitatea metodei pe dispozitiv.
- Captura folosește cale nouă și confirmarea producerii ei; codul de ieșire zero nu autorizează reutilizarea unui XML anterior.
- Identitatea dependenței și accesul concurent sunt contracte distincte: un cache comun nu se rescrie cât timp un proces folosește JAR-urile sale, iar classpath-ul exclude intrările goale implicite.
- O sesiune reproductibilă poate folosi seed și comenzi acceptate, fără ca aceste informații private să intre în decizia actorului. Restaurarea cere aceeași identitate de schemă, profil și politică; compatibilitatea nu se presupune după o schimbare de reguli.
- Observarea stării debug poate sincroniza un test, dar nu înlocuiește interacțiunea: butoanele și cărțile sunt acționate prin interfață, iar oracolul citește separat jurnalul privat.
- Protocolul dintre procese păstrează caracterele Unicode independent de consola gazdei. Etichetele transportate în JSON folosesc escape-uri Unicode și sunt confruntate după decodare înainte de controlul interfeței.
- Progresul monitorizat folosește checkpointuri numerotate și imuabile. Cititorii nu concurează cu rescrierea unui singur fișier, iar datele de monitorizare nu înlocuiesc receipt-ul final al testului.

## Ce cere un consumator nou

Decide ce întrebare trebuie să susțină consumatorul nou. Același fixture poate verifica o regulă și reproduce o decizie, dar evaluarea unei politici are nevoie și de distribuiri rezervate.

```mermaid
flowchart LR
    accTitle: Trei probe distincte pentru mecanismele transferate
    accDescr: Contractul jocului fixează observația și oracolul. O probă controlată verifică decizia, iar arena măsoară efectul politicii pe date rezervate înaintea revizuirii.
    RULES["Reguli ale jocului"] -->|definesc| ORACLE["Oracol independent"]
    RULES -->|limitează| OBS["Observație permisă"]
    ORACLE -->|verifică rezultatul| CASE["Caz controlat"]
    OBS -->|alimentează| POLICY["Politică și buget"]
    CASE -->|califică mecanismul| ARENA["Evaluare pereche"]
    POLICY -->|este măsurată în| ARENA
```

<details>
<summary><strong>Legendă — Ce păstrează fiecare probă</strong></summary>

- **Reguli și oracol** — definește pachetul, rolurile, acțiunile, terminarea și unitățile scorului. Pentru aceeași decizie, oracolul pornește din datele fixture-ului, iar politica primește proiecția actorului.
- **Caz controlat** — reface progresul din registrul public și verifică separat calitatea continuării. O dovadă publică poate închide decizia înainte de sampling, cât timp premisa se poate demonstra.
- **Politică și buget** — compară alternativele pe aceleași lumi fezabile și contabilizează doar lumile finalizate pentru toate alternativele. Separă resursele consumate de plafon și declară modelul propriu, adversarii și orizontul.
- **Evaluare pereche** — schimbă politica numai la locul evaluat și grupează rotațiile după distribuire. Păstrează reperul, datele rezervate și verdictul negativ când criteriul strategic rămâne neîndeplinit.

</details>

Configurația testării primește rădăcina și inventarul consumatorului. [Exemplul Rentz pentru perechi și grupuri](../game/ATF_Learning.md#paired-evaluation-evidence) arată ce se păstrează în protocol, rezumat și verdict.

| Regim | Identitate și limită |
|---|---|
| Generare | Joc, variantă, generator, profil, seed și poziții; același seed din alt joc nu identifică aceeași distribuție. |
| Primă distribuire explicită | Identitatea fixture-ului și seed-ul continuării se păstrează separat; comparația politicilor nu editează rezultatele. |
| Evaluare rezervată | O partidă văzută nu devine rezervată prin schimbarea numelui directorului. |
| Progres strategic | O stare controlată permite comparație reproductibilă; calificarea cere și evaluare pe date noi. |

Înainte să transferi un mecanism, identifică noul responsabil și folosește datele de test, oracolul de reguli și probele de acceptanță ale consumatorului. Folosește [matricea de testare](../../../atf-tests/test-matrix.md) ca model pentru localizarea cazurilor executabile și a dovezilor originale.

## Aplicare la Hold’em

Folosiți regulile Hold’em pentru a defini observația actorului și oracolul de decontare. Începeți cu verificări mici înaintea partidelor pereche.

- Observația actorului expune mâna proprie, masa, stivele, acțiunile și istoricul textual.
- Arena locală invocă politica actorului din observația lui, cu seed și buget controlate.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Responsabilitatea fiecărei frontiere
    accDescr: Regulile confirmate definesc motorul și oracolul. Arena compară politicile pe populații de distribuiri separate înaintea promovării.
    RULES[Reguli confirmate] -->|definesc| ENGINE[Motor și oracol independent]
    ENGINE -->|proiectează| VIEW[Observația actorului]
    VIEW -->|alimentează| POLICY[Politică și buget]
    POLICY -->|se compară în| ARENA[Arena cu loturi separate]
    ARENA -->|decide| GATE[Promovare sau păstrarea reperului]
```

<details>
<summary><strong>Legendă — Responsabilitatea fiecărei frontiere</strong></summary>

- Motorul aplică regula; oracolul confruntă rezultatul.
- Arena poate vedea distribuirea pentru replay, dar politica vede numai observația.
- Lotul de reglaj permite reluare și ajustări; lotul de evaluare califică un candidat înghețat.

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
