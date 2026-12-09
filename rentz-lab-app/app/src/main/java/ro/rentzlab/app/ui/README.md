# Atlasul prezentării Rentz

## Pe scurt

Aplicația proiectează observația publică Rentz în renderer-ele `card-table-ui`. Regulile, jurnalul și calculul adversarilor rămân în proprietarii existenți; UI-ul nu primește seed sau mâini adverse.

| Pachet | Contract esențial |
|---|---|
| [copy](copy/RentzUiText.java) | RO/EN, implicit EN, etichete și cele opt sub-jocuri Rentz. |
| [profile](profile/ProfileSettings.java) | Nume NFC de 1–10 puncte de cod, preferințe durabile și refuzuri IO vizibile; identitatea locului rămâne stabilă. |
| [navigation](navigation/InputPermit.java) | Alegeri păstrate și o singură comandă pentru revizia și ruta cadrului curent. |
| [table](table/RentzTableContent.java) | Numai mâna dezvăluită, legalitatea curentă, actorul motorului, depuneri publice și sloturile reale de secvențe. |
| [score](score/README.md) | Proiecția confirmată în ordinea locurilor, măsurarea lățimilor și grila adaptivă a istoricului. |
| [screens](screens/RentzMenus.java) | Meniu, configurare, alegerea sub-jocului și [punctajul mâinii](screens/RentzHandScoreScreen.java). Masa păstrează viewportul fix, iar detaliile de scor pot derula. |
| [window](window/WindowContent.java) | Spațiul util și insets furnizate explicit widgeturilor comune. |
| [collection](collection/UiLists.java) | Liste ordonate și imutabile prin API-uri Java 8 disponibile pe Android-ul minim. |

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Randare comună și controlul local al comenzii
    accDescr: Rendererul emite identitatea selecției. Permisul cadrului validează ruta și revizia curentă înainte de aplicarea comenzii Rentz.
    MODEL[Observație Rentz] -->|proiectează public| ADAPTER[Adaptor Rentz]
    ADAPTER -->|alimentează| SHARED[Renderer comun]
    SHARED -->|emite identitate| GUARD[Permis de cadru]
    GUARD -->|validează ruta și revizia| COMMAND[Comandă Rentz]
```

<details>
<summary><strong>Legendă — Randare comună și controlul local al comenzii</strong></summary>

- Rendererul trimite identitatea selectată.
- Adaptorul verifică identitatea selectată printre mutările legale curente. Controlerul salvează starea înainte de a calcula pe o copie separată, iar navigarea sau suspendarea invalidează apelul anterior.

</details>

<a id="continuitate-și-limite"></a>

## Continuitate și limite

```mermaid
flowchart LR
    accTitle: Ce afișează Android la revenirea la masă?
    accDescr: La prima reluare după pornirea rece, Android poate afișa ultima levată confirmată dacă există o levată completă și cea curentă e goală. Celelalte reluări afișează masa curentă.
    OPEN["Reia masa"] -->|verifică| COLD{"Prima reluare la rece?"}
    COLD -->|nu| TABLE["Afișează masa curentă"]
    COLD -->|da| BOUNDARY{"La limita unei levate?"}
    BOUNDARY -->|nu| TABLE
    BOUNDARY -->|da| PREVIEW["Afișează ultima levată"]
```

<details>
<summary><strong>Legendă — Ce afișează Android la revenirea la masă?</strong></summary>

- **Limită.** Previzualizarea cere o levată publică încheiată și o levată curentă goală. O levată parțială sau o secvență Rentz folosește masa curentă.
- **Ceas.** Cele 1.500 ms pornesc la primul cadru pregătit pentru desen, cu deplasare, micșorare și estompare în ultimele 500 ms. Redesenarea folosește același termen. O secvență Rentz tocmai încheiată are propria fereastră de sosire de 1.800 ms.
- **Stare.** Previzualizarea citește jurnalul public. Colectarea din checkpoint ține de prezentare și păstrează mutările și scorul originale.

</details>

| La masă | Contractul prezentării |
| --- | --- |
| Mâna vizibilă | Ordonează ♠ ♥ ♣ ♦ și rangurile crescător. Rezolvă atingerea după identitatea cărții și legalitatea curentă. O atingere manuală respinsă marchează temporar cartea în roșu și alternativele legale în auriu. Rentz păstrează marcajele legale și la delegare. |
| Locuri și scor | Un loc are același nume la masă, pe cărțile depuse și în istoric. Citește Δ și Σ ca puncte și total. După ultima levată, rândul confirmat alimentează ecranul scorului și rutele către următoarea mână, masă și istoric. |
| Sugestie | [Sugestia pentru contract](screens/ContractAdvice.java) folosește mâna vizibilă și opțiunile legale. Închiderea alegerii sau schimbarea ecranului anulează calculul. |
| Secvență Rentz | Folosește rangul de deschidere al motorului pentru numărul ales de locuri. Sloturile goale și ancorele de deschidere arată pozițiile disponibile. Mutarea automată sau pasa forțată așteaptă 550 ms după afișarea locului activ și folosește workerul. |

[TrickPreview](table/TrickPreview.java) deține fereastra de afișare. Selecția păstrată pe host consemnează 13 cazuri trecute pentru previzualizare și permisul de intrare după ce încercarea cu stub-ul SDK s-a oprit la construirea JSON. Selecția a verificat cadrul și termenul de afișare. [Rezultate Android păstrate](../../../../../../../../../docs/rentz/adapters/ATF_Android.md#observed-android-evidence) · [Contractul aplicației](../../../../../../../README.md)
