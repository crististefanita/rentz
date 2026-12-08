# Contractele de joc Rentz

## Pe scurt

Folosește profilul Rentz pentru a deduce mutările legale, rezultatul mâinii și punctajul cumulat. [Harta executabilă](../verification/ATF_ExecutableTests.md) asociază fiecărui rezultat documentat un caz de refuz.

## Domeniu și statut

Modelul de bază are opt sub-jocuri și mese de trei până la șase jucători. [Proveniența](ATF_RuleSources.md) distinge declarația autorului de interpretarea laboratorului; profilul provizoriu nu reprezintă un preset original calificat.

| Termen | Unitate în model |
|---|---|
| Partidă | Întregul program de alegeri al tuturor locurilor. |
| Mână | O distribuire de opt cărți pentru fiecare jucător, cu un sub-joc ales. |
| Sub-joc | Obiectivul și punctajul aplicate acelei distribuiri; nu este o licitație de levate. |
| Levată | Câte o carte de la fiecare loc, cu un singur capturator. |
| Secvență | Șir de cărți din aceeași culoare, extins pe tablă; nu formează levată. |

## Pregătirea mesei

| Jucători | Cărți totale | Ranguri modelate | Deschiderea secvențelor |
|---:|---:|---|---|
| 3 | 24 | 9–A | Q |
| 4 | 32 | 7–A | J |
| 5 | 40 | 5–A | 10 |
| 6 | 48 | 3–A | 9 |

- Fiecare jucător primește opt cărți distincte; nu există atu întors sau rest în pachetul activ.
- Jocurile Rentz noi deschid fiecare culoare cu rangul superior dintre cele două centrale ale pachetului activ.
- Jurnalele cu `sequenceOpening` explicit păstrează politica salvată. Când câmpul lipsește, `ACTIVE_MIDDLE` alege rangul central superior al mesei.
- Primul alegător și sensul rotației rămân reguli separate de rangul de deschidere.

## Alegerea și programul

Alegătorul consumă un contract disponibil. Alegerea pe nevăzute adaugă două condiții înainte de înregistrarea comenzii.

```mermaid
flowchart LR
    accTitle: Admiterea alegerii unui sub-joc
    accDescr: Motorul verifică faza, alegătorul și disponibilitatea. Alegerea pe nevăzute mai cere o mână ascunsă și cel puțin două contracte rămase.
    REQUEST["Comandă de alegere"] -->|verifică| OWNER{"Alegere disponibilă?"}
    OWNER -->|nu| REFUSE["Refuz"]
    OWNER -->|da| BLIND{"Pe nevăzute?"}
    BLIND -->|nu| PLAY["Consumă și pornește"]
    BLIND -->|da| HIDDEN{"Ascunsă, cu alternative?"}
    HIDDEN -->|da| PLAY
    HIDDEN -->|nu| REFUSE
```

<details>
<summary><strong>Legendă — Ce poate schimba alegerea</strong></summary>

- **Disponibilă** — faza trebuie să fie `CHOOSE`, comanda să vină de la alegător și contractul să mai fie disponibil acelui loc. Refuzul păstrează lista de contracte și evenimentele.
- **Pe nevăzute** — dezvăluirea sau ultimul contract rămas refuză dublarea. În interfața Android, dezvăluirea deschide alegerea obișnuită.
- **Pornește** — modelul începe mâna cu alegătorul. O eventuală excepție a aplicației originale privind cartea de deschidere cere confirmare proprie.

</details>

Partida are `8 × numărul de jucători` mâini, iar fiecare închidere adaugă o singură înregistrare cu delta și totalurile. `DEAL_END` păstrează mâna confirmată până la comanda „Mâna următoare”, care rotește alegătorul. `MATCH_END` închide programul.

[Motorul partidei](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/RentzMatch.java) · [Testele frontierelor](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java)

## Sub-jocurile cu levate

```mermaid
flowchart LR
    accTitle: De la carte legală la punctarea levatei
    accDescr: Cartea urmează culoarea cerută când este posibil. Abia levata completă stabilește capturatorul, punctele și eventuala închidere a mâinii.
    PLAY["Carte la tură"] -->|verifică| LEGAL{"Carte legală?"}
    LEGAL -->|nu| REFUSE["Refuz"]
    LEGAL -->|da| FULL{"Levată completă?"}
    FULL -->|nu| NEXT["Următorul loc"]
    FULL -->|da| SCORE["Capturator și puncte"]
    SCORE -->|verifică| FINISH{"Condiție terminală?"}
    FINISH -->|da| CLOSE["Închide mâna"]
    FINISH -->|nu| LEAD["Capturatorul deschide"]
```

<details>
<summary><strong>Legendă — Ce decide ultima carte</strong></summary>

- **Legalitate** — dacă actorul are culoarea cerută, trebuie să o urmeze. Altfel poate arunca orice carte din mână, iar numai culoarea cerută participă la calculul câștigătorului.
- **Capturator** — rangul maxim din culoarea cerută ia toate cărțile levatei. În Totale, Q♦ contribuie ca damă și caro, iar K♥ contribuie separat, pe lângă penalizarea levatei.
- **Închidere** — verifică ținta după punctarea levatei complete. Cărțile rămase sunt păstrate în mâini, iar reluarea unui jurnal mai vechi menține politica sa pentru Dame și Carouri.

</details>

[Legalitate și capturator](../../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/TrickRules.java)

Modelul aplică regulile instrucțiunilor pentru culoarea cerută și capturator. Nu include atu, licitație de levate sau tăiere obligatorie din Whistul românesc.

| Sub-joc | Obiectiv și punctare | Închiderea modelată |
|---|---|---|
| Levate | Evită levatele; fiecare se penalizează. | După cele opt levate. |
| Dame | Evită cele patru dame; fiecare damă capturată se penalizează. | După levata în care este capturată ultima damă. |
| Carouri | Evită cărțile de caro; fiecare se penalizează. | După levata în care este capturat ultimul caro din pachetul mesei. |
| Regele de cupă | Evită K♥; câștigătorul levatei îl capturează și primește penalizarea. | După stabilirea câștigătorului acelei levate. |
| Totale | Cumulează levatele, damele, carourile și K♥. | După toate cărțile. |
| Whist | Câștigă levate; fiecare aduce recompensa configurată. | După cele opt levate. |
| Zece de treflă | Capturează 10♣ pentru recompensa configurată. | După levata cu 10♣, conform instrucțiunii din APK. |

## Rentz: secvențe fără levate

Fiecare culoare pornește la rangul de deschidere al mesei și se extinde cu un singur rang la unul dintre capete. După o carte acceptată, sosirea și condiția de final au prioritate față de efectul rangului.

```mermaid
flowchart LR
    accTitle: Pas, sosire și efectul rangului în secvența Rentz
    accDescr: Pasul este obligatoriu când nu există carte legală. O carte acceptată înregistrează sosirea și poate închide mâna înainte de orice efect de rang.
    TURN{"Există carte legală?"} -->|nu| PASS["Pas obligatoriu"]
    TURN -->|da| PLAY["Extinde secvența"]
    PASS -->|avansează| NEXT["Următorul eligibil"]
    PLAY -->|actualizează sosirea| END{"Un singur loc rămas?"}
    END -->|da| SCORE["Închide și punctează"]
    END -->|nu| ACE{"As și cărți rămase?"}
    ACE -->|da| SAME["Păstrează tura"]
    ACE -->|nu| MIN{"Rang minim?"}
    MIN -->|da| SKIP["Sare un eligibil"]
    MIN -->|nu| NEXT
```

<details>
<summary><strong>Legendă — Cine mai intră în rotație</strong></summary>

- **Extindere** — o culoare nedeschisă acceptă doar rangul de deschidere, iar un șir deschis acceptă doar un vecin imediat. O carte ilegală sau un pas în prezența unei mutări legale păstrează starea.
- **Sosire** — o mână golită scoate actorul din rotație. Când rămâne un singur loc cu cărți, acesta completează clasamentul, iar premiile se acordă imediat.
- **Rang** — asul păstrează tura doar cât timp actorul mai are cărți, iar regula pasului rămâne activă. Rangul minim sare un singur eligibil și, cu doi eligibili, poate întoarce tura la actorul care a jucat.

</details>

[Testele secvențelor](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java)

Sesiunile salvate cu regula J deschid în continuare culoarea cu valetul.

Profilul de laborator acordă 300 de puncte câștigătorului. La mesele de 4–6 jucători, bugetul rămâne 600 de puncte. Doar ultimul loc primește zero.

| Jucători | Premii în ordinea sosirii |
|---|---|
| 3 | 300 · 200 · 0 |
| 4 | 300 · 200 · 100 · 0 |
| 5 | 300 · 175 · 100 · 25 · 0 |
| 6 | 300 · 150 · 75 · 50 · 25 · 0 |

Alegerea pe nevăzute dublează premiile. Sesiunile cu profil istoric își păstrează punctajul la reluare.

Efectele asului, cărții minime și pasul fără continuare sunt declarate de autor. Eliminarea actorilor terminați și prioritățile frontierelor rămân interpretări explicite ale modelului; declarația nu califică automat execuția originală.

## Punctaj și siguranță numerică

[Profilul tipizat](../../../config/rentz-score-profiles.yaml) declară penalizările, recompensele și câte o grilă de sosire pentru fiecare mărime a mesei. Profilul este `LABORATORY_ONLY`. Valorile preset-urilor originale „Classic” și „Traditional” rămân neconfirmate.

[Observațiile parțiale](../../../config/rentz-reference-observations.yaml) păstrează separat magnitudinile vizibile în capturile oficiale pentru patru jucători:

| Contribuție | Valoare afișată | Limită |
|---|---:|---|
| Levată negativă | −50 | Preset-ul nu este identificat în captură. |
| Damă | −40 | Unitate pe damă capturată. |
| Caro | −30 | Unitate pe carte de caro. |
| K♥ | −200 | Penalizarea cărții țintă. |
| 10♣ | +200 | Recompensa cărții țintă. |
| Prima sosire Rentz | +400 | Eticheta identifică explicit primul loc. |

Foaia publicată arată și mulțimea premiilor `0, 100, 200, 400`, fără eticheta fiecărui loc de sosire. Aceste valori nu identifică automat „Classic”, „Traditional”, punctajul Whist pe levată sau premiile meselor de alte dimensiuni.

Catalogul parțial refuză numele de preset, folosirea ca profil runtime și înlocuirea necunoscutului cu zero. Scorurile sale nu înlocuiesc implicit profilul de laborator; [proveniența](ATF_RuleSources.md) deține această frontieră.

```text
Totale = −penalizare_levată
         −număr_dame × penalizare_damă
         −număr_carouri × penalizare_caro
         −indicator_K_cupă × penalizare_rege

Delta_pe_nevăzute = 2 × Delta_normală
Total_nou = Total_anterior + Delta_mână
```

Dublarea se aplică fiecărui jucător o singură dată, inclusiv premiilor de sosire. Motorul respinge înaintea partidei profilul care poate depăși domeniul întregului; calculul pur verifică și operațiile numerice individuale.

| Fapt public | Momentul actualizării în laborator |
|---|---|
| Punctele mâinii cu levate | După completarea levatei; cartea penalizată nu identifică singură capturatorul penalizat. |
| Totalurile partidei | La închiderea mâinii. |
| Sosiri și puncte în secvențe | Sosirile apar pe parcurs; punctele se acordă când ultimul loc este determinat. |

Aceste frontiere sunt contracte ale laboratorului, distincte de prezentarea aplicației originale.

## Informație și obiectivul deciziei

| Context | Informație permisă și obiectiv |
|---|---|
| Alegere | Numai sub-jocurile rămase; mâna proprie devine disponibilă după dezvăluire. Pe nevăzute, alegerea precede accesul la ea. |
| Joc negativ | Evitarea contribuțiilor penalizate, nu evitarea abstractă a oricărei cărți mari. Obiectul capturat și câștigătorul levatei sunt lucruri distincte. |
| Whist și zece de treflă | Capturarea recompenselor declarate; nu există obiectiv licitat și nici bonus de serie importat. |
| Secvențe | Terminarea înaintea adversarilor, în limitele continuărilor legale și ale efectelor de rang. Culoarea cerută de o levată nu există aici. |
| Inferență | Cărți proprii, mutări publice, pas la frontiera respectivă, dimensiuni, puncte și sosiri. Nu mâini adverse ori ordinea viitoare a pachetului. |

Manifestul YAML descrie regulile și certitudinea lor; profilul de scor conține puncte, **nu ponderi de strategie învățate**. [Jucătorii Normal/Hard](ATF_Learning.md) au mecanisme și bugete distincte, cu un reper păstrat pentru comparație. Calificarea se separă pe sub-joc, poziție și număr de jucători; câștigul agregat nu dovedește înțelegerea tuturor regulilor.

## Conservare și limite

Invarianta este `cărți rămase în mâini + cărți jucate = pachet activ`. O mână închisă anticipat păstrează cărți nejucate; acestea nu primesc automat puncte și nu intră artificial în levata câștigătoare.

Profilul de bază nu implementează Totale plus, sub-jocuri dezactivate, refuzul distribuirii sau o alegere finală obligatoriu pe nevăzute. [Feedback-ul](../../feedback/ATF_Rentz.md) păstrează aceste diferențe, fără import implicit din altă variantă.

[Componente](../verification/ATF_Components.md) · [Surse](ATF_RuleSources.md) · [Motor](../../../rentz-lab-app/game-core/README.md) · [Transferul mecanismului](../delivery/ATF_Transfer.md#aplicare-la-holdem)
