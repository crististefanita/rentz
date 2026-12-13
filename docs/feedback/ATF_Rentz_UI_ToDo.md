# Feedback activ pentru interfața Rentz

## Pe scurt

Probele focalizate pentru 3, 5 și 6 locuri urmăresc selectorul, prima atingere și finalul unei mâini Rentz. Pentru fiecare gol rămas, precizați cadrul sau interacțiunea care trebuie observată pe dispozitiv. [Probe Android](../rentz/adapters/ATF_Android.md#livrabile-și-limite)

## P1 · Geometrie, secvențe și scor

| ID | Criteriu rămas |
|---|---|
| U01, U04, U05, R02 | Extindeți matricea de ferestre scunde la mâna completă, o carte, mâna goală și pasul forțat. Rangul 10 și indicii cărților de margine rămân integral lizibili în evantai; eticheta actorului păstrează cuvintele întregi la text mărit. Urmăriți starea mâinii proprii până la continuarea vizibilă. |
| R03 | Marcați ultima mutare și explicați extensiile legale sau pasul fără a divulga cărți adverse. Testați explicația pentru ambele capete ale secvenței. [Forced-pass JVM check](../rentz/verification/ATF_ExecutableTests.md#forced-pass) |
| U07, S01, S04 | Jocul offline verifică premiile, ordinea locurilor și egalitățile. Pe APK rămân de calificat egalitățile și valorile extreme pe mesele compacte de 3, 5 și 6 locuri. |

Folosiți comparații pe aceeași configurație efectivă și captați doar tranziția relevantă. [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj) · [Istoricul adaptiv](../rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz)

## P1 · Bifa Automat și ritmul turei

Antetul folosește `GameTitleBar` din AAR-ul fixat. Contractul stabil este în [ghidul de integrare](../rentz/adapters/ATF_UiIntegration.md#antetul-mesei-și-autoplay); aici rămân limitele de acceptanță.

| Strat | Contract și verificare |
|---|---|
| Adaptor | [RentzGameHeader](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/chrome/RentzGameHeader.java) păstrează oprirea disponibilă cu AI în așteptare. [Componentele](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/chrome/RentzGameHeaderComponentTest.java) verifică RO/EN, control activ și pornire blocată. |
| Geometrie offline | Profilele Whist 320×599, 360×740, 393×800 (font 2×) și 600×1140 completează profilele Rentz scund și lat. [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#antetul-mesei-și-autoplay) |
| Lifecycle offline | [Componentele AutoPlay](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) refuză răspunsul livrat după oprire și păstrează tura adversarului. |
| Acceptanță Android rămasă | Confirmați la font mărit o singură intenție per atingere, resetarea vizuală la mâna nouă, pauză/navigare și reluarea între două mutări. [Contractul lifecycle](../rentz/game/ATF_Lifecycle.md) |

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
| P1 | Oprirea AutoPlay în ambele adaptoare | Oprirea rămâne accesibilă când AI-ul calculează; livrarea întârziată nu aplică o comandă. În Web, includeți și oprirea între două cadre de playback. |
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

Pagina de punctaj folosește tabelul neutru Jucător/Δ:/Σ:, cu contribuțiile la cerere. Pe mesele APK de 3, 5 și 6 locuri rămân rasterul la font mărit, derularea pe ferestre scunde și detaliile fără pierderea accesului la „Mâna următoare”. [Contractul și testele rapide](../rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser) păstrează separat proiecția comună și observația de platformă.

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
