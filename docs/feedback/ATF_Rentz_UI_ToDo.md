# Feedback activ pentru interfața Rentz

## Pe scurt

Probele focalizate pentru 3, 5 și 6 locuri urmăresc selectorul, prima atingere și finalul unei mâini Rentz. Pentru fiecare gol rămas, precizați cadrul sau interacțiunea care trebuie observată pe dispozitiv. [Probe Android](../rentz/adapters/ATF_Android.md#livrabile-și-limite)

## P1 · Geometrie, secvențe și scor

| ID | Criteriu rămas |
|---|---|
| R03 | Marcați ultima mutare și explicați extensiile legale sau pasul fără a divulga cărți adverse. Testați explicația pentru ambele capete ale secvenței. [Forced-pass JVM check](../rentz/verification/ATF_ExecutableTests.md#forced-pass) |

Folosiți comparații pe aceeași configurație efectivă și captați doar tranziția relevantă. [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj) · [Istoricul adaptiv](../rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz)

<a id="compact-native-table"></a>

### Compact Android table, turn and score

| Check | Verified on API 28 at 720×1040, density 360 and 1.5× text |
| --- | --- |
| 3, 5 and 6 seats | The active player and turn badge appear on entry. Scroll the board to reach the other seats. |
| Full fan → one card → empty | The fan starts at a complete card and can be panned. The actor frame stays in place between the full fan and last card. The journal confirms the last play and forced pass. |
| Confirmed score | Each fixture preserves tied and extreme values through restore. The score screen renders the confirmed values. Scroll when needed to reach **Next hand**. |

[Qualified Android source](https://github.com/crististefanita/rentz/commit/3d7c0bf5ccd1d7bd5a8c3200ae264cc3f6875d19) · [Display matrix](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj)

## P1 · Bifa Automat și ritmul turei

Antetul folosește `GameTitleBar` din AAR-ul fixat. Contractul stabil este în [ghidul de integrare](../rentz/adapters/ATF_UiIntegration.md#antetul-mesei-și-autoplay); aici rămân limitele de acceptanță.

| Strat | Contract și verificare |
|---|---|
| Adaptor | [RentzGameHeader](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/chrome/RentzGameHeader.java) păstrează oprirea disponibilă cu AI în așteptare. [Componentele](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/chrome/RentzGameHeaderComponentTest.java) verifică RO/EN, control activ și pornire blocată. |
| Geometrie offline | Profilele Whist 320×599, 360×740, 393×800 (font 2×) și 600×1140 completează profilele Rentz scund și lat. [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#antetul-mesei-și-autoplay) |
| Lifecycle offline | [Componentele AutoPlay](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) refuză răspunsul livrat după oprire și păstrează tura adversarului. |

<a id="android-autoplay-timing"></a>

### Verified Android timing and cancellation

| Transition | Android API 28 observation |
| --- | --- |
| AutoPlay → Back or system pause → Resume | The journal revision stays the same and AutoPlay returns off. |
| Last card → opposing turns → score | A tap delegates one human play. The trace binds each observed automatic opposing turn to one eligible frame and one subsequent journal command. |
| Score → next hand | The checkbox starts off again. |

[AutoPlay component cases](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) · [Qualified Android source](https://github.com/crististefanita/rentz/commit/3d7c0bf5ccd1d7bd5a8c3200ae264cc3f6875d19)

<details>
<summary>Native evidence identity</summary>

- APK SHA-256 — <code>e02f469210d8cbd379dcda7d463d64681b8c6cd270eb1cf8a4e3c754c64cce25</code>
- Receipt SHA-256 — <code>c7a1f47a437ebf370c649e4f40506ce2f68f2a8304449a4c09fe34bfc363e617</code>
- The local <code>candidate-compact</code> receipt identifies the original XML hierarchies, PNG captures, journals and monotonic turn trace.
- The delay is verified from the frame trace against the existing 550 ms schedule.

</details>

## P1 · Calificarea WEB–APK pe baza bibliotecii Card Table

Adopția binară este închisă și descrisă în [contractul bibliotecii](../../rentz-lab-app/ui-library/README.md).

- Android folosește `card-table-ui:0.3` și `card-table-core:0.3`.
- WEB folosește Browser `0.6` și JAR-ul său de teste.
- [Proveniența](../../rentz-lab-app/ui-library/provenance.json) fixează octeții și receipt-urile; `PortableUiBuildTest` cere același commit producător și confruntă toate căile/hash-urile comune cu arhiva core fixată.
- Schimbările specifice adaptorului Rentz nu justifică reconstruirea bibliotecii.
- Dimensiunile acțiunilor de scor se iau din rolurile `ActionTypography` comune; componenta măsoară factorii de scalare din aceste valori, fără praguri locale care să contrazică J4.

Restanțele de mai jos sunt verificări vizuale și de interacțiune ale adaptoarelor. Paritatea surselor și a modelelor nu pretinde identitate de pixeli: randarea Android și DOM/CSS rămân calibrate separat, prin componente și acceptanță de platformă selectivă. [Matricea WEB–APK](../rentz/adapters/ATF_UiIntegration.md#admiterea-bibliotecilor-de-produs) · [Pașii de adoptare](../../rentz-lab-app/ui-library/README.md#regresie-și-livrare-către-rentz)

| Prioritate | Cerință rămasă | Criteriu de închidere |
|---|---|---|
| P1 | Paritatea pe profile dinamice | Componentele confruntă sloturile și dreptunghiurile AAR–TeaVM și păstrează identitatea elementelor WEB între AI și jucător; pe platformă confirmați după redimensionare și font mărit stabilitatea vizuală a chenarelor între alegere, joc și colectare. O egalitate de coordonate nu închide singură observația de mișcare percepută. Proba nativă identifică profilul, APK-ul și regiunea observată. |
| P1 | Rasterul APK al secvenței la 3, 5 și 6 jucători | Adaptorul centrează acum atât punctul `·`, cât și rangul de deschidere ne jucat (Q/J/10/9); cărțile depuse păstrează rangul și simbolul în colț. Componentele Android și WEB verifică aceeași regulă la 3–6 locuri și profile compacte. Pe profil compact cu font mărit, confirmați încă indicii suprapuși, ultima carte, punctele libere, rangul de deschidere și pasul forțat în rasterul APK; calificarea Chrome nu închide rasterul APK. Păstrați geometria comună a locurilor. |
| P1 | Oprirea AutoPlay în Web | Confirmați oprirea cât timp AI-ul calculează și între două cadre de redare. [Acceptanța Android](#android-autoplay-timing) acoperă navigarea și pauza sistemului. |
| P2 | Continuitatea pe suprafața randată | [Contractul de componentă](../../atf-ui-browser/pages/src/test/java/ro/rentzlab/app/ui/table/RentzSeatContinuityTest.java) folosește oracolul Card Table pentru planul Android și endpointul Web. Confirmați vizual păstrarea chenarelor pe aceeași fereastră la schimbarea actorului și până la sosire sau colectare. Păstrați profilul, regiunea și cadrul observat. |
| P2 | Fereastra Chrome și barele browserului | La text mărit, antetul, oprirea Automat și mâna proprie rămân integral accesibile când bara de adresă își schimbă înălțimea. Comparați viewport-ul vizual și captura nativă; dreptunghiurile DOM valide nu certifică singure lipsa decupării. |
| P2 | Meniuri și fonturi comune | Contractele livrate de meniu și proporțiile tipografice sunt verificate fără emulator. Calificați rasterul la font mărit, focusul tastaturii și clickul în exterior pe platformă; nu repetați calculele pure prin E2E. |

Pentru contractele cu levate, păstrați matricea completă în [componente](../rentz/verification/ATF_Components.md): motor compilat, renderer comun, ceas controlat și oracol separat de punctare. Contractul DOM și criteriul copiilor animate sunt în [integrare](../rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser). Acceptanța Chrome Android nu închide rasterul APK-ului; păstrați separat profilul și rendererul observat, fără câte un E2E pentru fiecare combinație deja calificată prin componente.

## P2 · Meniu și istoric

<a id="native-menu-history"></a>

### U10–U11 · Acceptanța nativă a meniului și istoricului

| Probe | Verified on Android API 28 |
| --- | --- |
| Menu and name | At 1.5× text, the game menu uses regular text. Your name focuses the editor and opens the keyboard. Closing returns to the same turn and journal revision. [Dialog adapter](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/RentzNameDialog.java) |
| Table and gestures | At 720×1040 and density 360, the 3-, 4-, 5- and 6-seat tables restored 24, 32, 40 and 48 hands. The regular-weight headings and visible group separators were checked in captures. Dragging and flinging from the fixed column moved the rows under the pinned header. |
| Details and return | One tap opened one hand detail. Back to history returned the same row to the same coordinates and preserved the journal revision. |

[Shared appearance and history](../rentz/adapters/ATF_UiIntegration.md#meniul-și-aspectul-istoricului) · [Android acceptance](../rentz/adapters/ATF_Android.md#livrabile-și-limite)

| ID | Criteriu rămas |
|---|---|
| U02, U03 | Calificați rutele negative la font mărit: anularea, resetarea numelui, refuzul de salvare și confirmarea înlocuirii sesiunii. |
| U09 | Widgeturile `ScoreTableView` și `ScoreHistoryView` sunt comune. Rentz furnizează `Δ`/`Σ` în istoric și `Δ:`/`Σ:` la rezultat, identitățile mâinilor și callback-ul detaliilor. Proba U10–U11 acoperă navigarea verticală și revenirea. Urmăriți separat sincronizarea orizontală într-un profil nou de afișaj. |

[Strategia de testare](../rentz/verification/ATF_TestingStrategy.md) · [Admiterea bibliotecilor](../rentz/adapters/ATF_UiIntegration.md#admiterea-bibliotecilor-de-produs)

## P2 · Acceptanța nativă a rezultatului compact

Pagina de punctaj folosește tabelul neutru Jucător/Δ:/Σ:, cu contribuțiile la cerere. [Proba nativă compactă](#compact-native-table) acoperă scorul și accesul la „Mâna următoare” pentru 3, 5 și 6 locuri. Calificați separat deschiderea contribuțiilor și revenirea la acțiune după derulare. [Contractul și testele rapide](../rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser) păstrează separat proiecția comună și observația de platformă.

## Acceptanța acțiunilor mărite

Păstrați separat acceptanța raster a APK-ului: etichete complete și derulare până la ultima acțiune, în RO/EN cu text mărit. Componentele califică rolurile și callback-urile comune, iar pixelii Android cer observația unui APK identificat.

<a id="name-dialog-policy"></a>

## Verified name policy

The pinned Whist AAR accepts a Rentz input filter. The filter counts Unicode code points after trimming and NFC normalization. Save uses the same canonical form and checks the permitted characters. [Adapter](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/RentzNameDialog.java) · [AAR provenance](../../rentz-lab-app/ui-library/provenance.json)

| Component case | Verified behavior |
| --- | --- |
| Typing | Ten supplementary letters fit. The eleventh is refused as a whole. |
| Paste and selection | A valid replacement fits. An over-limit paste preserves the selection. |
| Normalization and save | Ten decomposed letters fit when their NFC form has ten code points. Invalid characters and blank names are refused when saved. |

[Original test cases](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/profile/RentzNameInputComponentTest.java) · [Quick evidence procedure](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)
