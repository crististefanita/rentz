# Standardul de documentație Rentz

## Pe scurt

Un README orientează cititorul către contractul care deține comportamentul. Primul ecran explică scopul, intrarea uzuală și limita de responsabilitate. Toate ghidurile active se pot citi dintr-un checkout Rentz.

## Organizare și stil

| Material | Ce conține | Unde se păstrează |
|---|---|---|
| README de modul | Scop, graniță, puncte de intrare și verificare | Lângă modul |
| Ghid normativ | Mecanism, invariante, excepții și testul care le verifică | [Ghidurile Rentz](../README.md) |
| Feedback | Lacună deschisă, efect, responsabil și criteriu observabil de închidere | [Registrul activ](../../feedback/README.md) |
| Dovezi ale unei rulări | Commit, selecție, rezultat, raport și amprente | [Depozitul extern](../delivery/ATF_Infrastructure.md) |
| Snapshot versionat de release | Dovezile unei ediții publicate, legate de payload prin hash | `artifacts/<versiune>/` |

Folosește un titlu principal, secțiuni în ordine și blocuri de cod tipizate. Păstrează detaliile secundare în tabele scurte sau în `<details>`.

README-ul principal oferă linkurile de joc, harta modulelor și accesul la ghiduri. Rezultatele rulărilor și artefactele originale se păstrează în depozitul de dovezi sau în dosarul ediției. Ghidul relevant trimite la înregistrare și explică ce afirmație poate susține.

### Diagrame și legende

Pornește de la o singură întrebare. Arată pașii sau responsabilii, fiecare decizie care schimbă rezultatul și ce poți observa la final. Alege numărul de noduri și gruparea după aceste relații. Pentru o căutare simplă, folosește o propoziție sau un tabel. Folosește un verb scurt pe fiecare muchie a fluxului. Dă diagramei un titlu și o descriere accesibile și pune imediat dedesubt o singură legendă pliabilă.

| Întrebare | Formă | Ce rămâne vizibil |
| --- | --- | --- |
| Cum devin intrările un rezultat? | `flowchart LR` | Citește de la stânga la dreapta intrarea, transformarea și ieșirea. Păstrează ramurile lângă decizia de care aparțin. |
| Cum sunt grupate verificările pe granițe? | `flowchart LR` sau tabel de decizie | Așază deciziile lângă dovezile folosite. Separă întrebările independente când diagrama devine prea lată. |
| În ce ordine acționează participanții? | `sequenceDiagram` | Păstrează participanții responsabili de pași și arată ordinea cererilor și a observațiilor. |
| Ce se schimbă după o comandă sau un refuz? | `stateDiagram-v2` cu `direction LR` | Citește stările de la stânga la dreapta, cu condițiile pe tranziții. |

Scurtează etichetele și separă ramurile fără legătură înainte să schimbi orientarea. Păstrează aranjarea aprobată a unei diagrame când întrebarea și lizibilitatea ei rămân valabile. Menține aceleași ID-uri, topologie, ordine de citire și orientare în ambele ediții. Tradu etichetele și descrierea accesibilă. [Bune practici ATF pentru documentație](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/practices/README_Atf_DocumentationBestPractices.md#diagrams-one-question-one-perspective)

Governance Kit verifică fluxurile de la stânga la dreapta și aplică profilul compact al hărții de module din README-ul principal. Limita este de 18 caractere vizibile per nod și 12 per etichetă de săgeată, cu detaliile în legendă. Testul Rentz folosește același parser pentru a verifica declarația inițială `direction LR` din diagramele de stare. [Verificarea Mermaid din Rentz](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationDiagramGovernanceTest.java)

În previzualizarea GitHub, verifică diagrama și deschide legenda la zoom implicit și la lățime mică. Măsoară lățimea articolului și a tabelului, deoarece marginile GitHub reduc spațiul util. Păstrează axele comparației în tabel și mută descrierile lungi sub el.

La lățime mică, verifică decuparea etichetelor, lizibilitatea verbelor de pe săgeți și mărirea în dialogul diagramei. Legenda explică responsabilitatea fiecărui pas, sensul ramurilor sau al săgeților punctate și ce stabilește dovada.

## Grupuri de documente

Grupați ghidurile după responsabilitate. Fiecare folder din `docs/rentz` are cel mult opt intrări imediate, incluzând `README.md`, ghidurile Markdown și subgrupurile care conțin documentație. Un element grafic stă lângă ghid și nu ocupă o intrare de navigare.

Folosiți [indexul Rentz](../README.md) și `README.md` din grup pentru a găsi documentul responsabil. La mutare păstrați titlurile și ID-urile de ancoră și actualizați rutele curente. Dosarul ediției păstrează dovezile istorice.

[Guvernanța organizării](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/structure/DocumentationOrganizationGovernanceTest.java) verifică limita, subgrupul fără index și reorganizarea după responsabilitate.

## Revizuire și guvernanță

1. Confruntă regula și comanda documentată cu sursa și verificarea responsabilă.
2. Leagă codul, exemplele și ancorele prin căi relative din proiect. Adresele web pot identifica surse publicate.
3. Păstrează mecanismele stabilizate în ghidul responsabil. Închide feedbackul după ce proba identifică sursa și criteriul.
4. Rulează regresia offline. Validatorii locali verifică inventarul, structura, diagramele, densitatea textului, căile și ancorele. [Calificarea offline](ATF_Qualification.md#guvernanța-permanentă)

Guvernanța refuză căile care ies din checkout, inclusiv când ținta există pe mașina autorului. Ghidurile retrase se consultă la revizia Git a sursei. Documentele edițiilor publicate se verifică prin manifestul ediției. Probele mutante verifică și un document valid în aceeași rulare. [Politica documentelor](../../../config/documentation-policy.json) · [Controalele](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationControlsTest.java)

Validatorii de stil și relocabilitate acoperă ghidurile active. Snapshot-urile din `artifacts/<versiune>/` rămân imuabile după publicare și sunt validate prin hash-ul payloadului din catalogul release-ului; nu se rescriu pentru a satisface reguli editoriale introduse ulterior.

<a id="feedback-closeout"></a>

### De la observație la ghidul responsabil

~~~mermaid
flowchart LR
    accTitle: Revizuirea unui punct din feedbackul Rentz
    accDescr: Confruntă sursa și testul responsabil. Criteriul demonstrat lasă regula în ghid și recipisa la rulare. Lucrul rămas stă în registru.
    SOURCE["Cod live și test"] -->|verifică| EVIDENCE{"Criteriu îndeplinit?"}
    EVIDENCE -->|rămas| BACKLOG["Criteriu deschis"]
    EVIDENCE -->|probat| CONTRACT["Ghid responsabil"]
    CONTRACT -->|leagă| ORIGINAL["Dovada originală"]
~~~

<details>
<summary><strong>Legendă — Închidere și dovezi</strong></summary>

- **Criteriu deschis** — precizează responsabilul, impactul și observația rămasă. Păstrează criteriul activ când doar o parte este verificată.
- **Ghid responsabil** — pune regula stabilă și testele la proprietarul lor. Elimină punctul închis din feedback și păstrează traseul pentru ancorele publicate încă folosite.
- **Rulare** — păstrează XML-urile native, logurile și recipisele lângă execuție. Originalele de livrare versionate rămân în catalog.

</details>

## Verificarea afirmațiilor

| Afirmație | Sursă de adevăr | Control local |
|---|---|---|
| Module și dependențe | [Reactorul Maven](../../../pom.xml) și [modulele Gradle](../../../rentz-lab-app/settings.gradle) | Inventarul sursei și verificările de adopție binară. |
| Comandă și selecție offline | [Colecțiile declarate](../../../config/test-collections.json) și [lansatorul](../../../scripts/run-rentz-components.ps1) | Contractul documentar verifică lansatoarele declarate. |
| Numărul mâinilor și ordinea nativă | [Runnerul Android](../../../atf-tests/tools/run-shared-ui-sanity.ps1) și [verificatorul nativ](../../../atf-tests/src/main/java/atf/rentz/distribution/evidence/NativeUiEvidence.java) | [Verificarea factuală](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) confruntă afirmația din README și ghiduri cu numărul și primul contract din sursă. |
| Linkul APK și ediția activă | [Catalogul ediției](../../../artifacts/index.json) și [verificatorul README](../../../release-tools/scripts/verify-release-readme.ps1) | Catalogul verifică forma locală, iar poarta post-publicare confruntă README-ul remote și descărcarea. |

Folosește o singură afirmație vizibilă cu eticheta **Traseul Android de release** în README-ul principal, README-ul testelor și ghidurile Android, release și strategie. Celelalte explicații trimit la contractul de release. Probele resping o afirmație absentă, duplicată, greșită sau ascunsă într-un exemplu de cod.

### Paritatea edițiilor

Verifică împreună commiturile Git în engleză și română. Controlul compară inventarul ghidurilor, nivelurile titlurilor, exemplele executabile, destinațiile linkurilor și topologia Mermaid. Confruntă sensul traducerii cu sursa înainte să înregistrezi cele două amprente.

~~~mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: De la ediții la revizia pereche
    accDescr: Compară cele două commituri Git, revizuiește traducerea pe sursă și fixează amprentele rezultate.
    EN["Commit EN"] -->|aduce| REVIEW["Revizie pereche"]
    RO["Commit RO"] -->|aduce| REVIEW
~~~

<details>
<summary><strong>Legendă — De la ediții la revizia pereche</strong></summary>

- Comparația citește fișierele comise din ambele obiecte Git. Editările locale și rezultatele generate au circuit separat.
- O schimbare de text poate păstra structura. Amprenta se schimbă și cere o nouă revizie pereche.
- Snapshoturile edițiilor, feedbackul și ghidurile importate ale bibliotecilor au propriile reguli de validare și retenție.

- Compară structura tehnică și revizuiește sensul traducerii înainte să înregistrezi cele două amprente. Verificarea publicată le recalculează.

</details>

Rulează din rădăcina proiectului cu Git și Node.js 24.

~~~powershell
node --test atf-tests/tools/documentation-editions.test.mjs
git fetch --no-tags origin main main_RO
node atf-tests/tools/documentation-editions.mjs check origin/main origin/main_RO
~~~

Pentru candidați, transmite cele două referințe Git către `inspect`. Rezolvă diferențele, revizuiește ambele texte și copiază obiectul `review` rezultat în [registrul comun](../../../config/documentation-editions.json), pe ambele ramuri. Reverifică perechea comisă înainte de push atomic. [Comparatorul](../../../atf-tests/tools/documentation-editions.mjs) · [Workflow GitHub](../../../.github/workflows/rentz-documentation-editions.yml)
