# Feedback activ pentru interfața Rentz

## Pe scurt

Probele focalizate pentru 3, 5 și 6 locuri urmăresc selectorul, prima atingere și finalul unei mâini Rentz. Pentru fiecare gol rămas, precizați cadrul sau interacțiunea care trebuie observată pe dispozitiv. [Probe Android](../rentz/adapters/ATF_Android.md#livrabile-și-limite)

## P1 · Geometrie, secvențe și scor

| ID | Criteriu rămas |
|---|---|
| R03 | Marcați ultima mutare și explicați extensiile legale sau pasul fără a divulga cărți adverse. Testați explicația pentru ambele capete ale secvenței. [Proba JVM pentru pasul forțat](../rentz/verification/ATF_ExecutableTests.md#forced-pass) |

Folosiți comparații pe aceeași configurație efectivă și captați doar tranziția relevantă. [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj) · [Istoricul adaptiv](../rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz)

<a id="compact-native-table"></a>

### Masa compactă, tura și scorul pe Android

| Probă | Verificat pe API 28 la 720×1040, densitate 360 și text 1,5× |
| --- | --- |
| Mese cu 3, 5 și 6 locuri | La intrare se văd actorul și eticheta turei. Derularea mesei permite accesul la ceilalți jucători. |
| Evantai complet → o carte → mână goală | Evantaiul pornește cu o carte întreagă la margine și se poate derula. Cadrul actorului rămâne stabil între mâna completă și ultima carte. Jurnalul confirmă ultima carte și pasul forțat. |
| Scor confirmat | Jurnalele păstrează egalitățile și valorile extreme după reluare. Tabelul afișează punctele confirmate. La nevoie, derularea duce la **Mâna următoare**. |

[Sursa Android calificată](https://github.com/crististefanita/rentz/commit/3d7c0bf5ccd1d7bd5a8c3200ae264cc3f6875d19) · [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj)

## P1 · Bifa Automat și ritmul turei

Antetul folosește `GameTitleBar` din AAR-ul fixat. Contractul stabil este în [ghidul de integrare](../rentz/adapters/ATF_UiIntegration.md#antetul-mesei-și-autoplay); aici rămân limitele de acceptanță.

| Strat | Contract și verificare |
|---|---|
| Adaptor | [RentzGameHeader](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/chrome/RentzGameHeader.java) păstrează oprirea disponibilă cu AI în așteptare. [Componentele](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/chrome/RentzGameHeaderComponentTest.java) verifică RO/EN, control activ și pornire blocată. |
| Geometrie offline | Profilele Whist 320×599, 360×740, 393×800 (font 2×) și 600×1140 completează profilele Rentz scund și lat. [Matricea de afișaj](../rentz/adapters/ATF_UiIntegration.md#antetul-mesei-și-autoplay) |
| Lifecycle offline | [Componentele AutoPlay](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) refuză răspunsul livrat după oprire și păstrează tura adversarului. |

<a id="android-autoplay-timing"></a>

### Ritmul și anularea verificate pe Android

| Tranziție | Observație pe Android API 28 |
| --- | --- |
| Automat → Înapoi sau pauză de sistem → Reluare | Revizia jurnalului se păstrează, iar Automat revine debifat. |
| Ultima carte → ture adverse → scor | O singură atingere deleagă o mutare a jucătorului. Trasarea asociază fiecărei ture adverse automate observate un cadru eligibil și o singură comandă confirmată. |
| Scor → mâna următoare | Bifa pornește din nou dezactivată. |

[Cazurile de componentă AutoPlay](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) · [Sursa Android calificată](https://github.com/crististefanita/rentz/commit/3d7c0bf5ccd1d7bd5a8c3200ae264cc3f6875d19)

<details>
<summary>Identitatea dovezilor native</summary>

- SHA-256 APK — <code>e02f469210d8cbd379dcda7d463d64681b8c6cd270eb1cf8a4e3c754c64cce25</code>
- SHA-256 recipisă — <code>c7a1f47a437ebf370c649e4f40506ce2f68f2a8304449a4c09fe34bfc363e617</code>
- Recipisa locală <code>candidate-compact</code> identifică ierarhiile XML, capturile PNG, jurnalele și trasarea monotonă a turelor.
- Intervalul este verificat în trasarea cadrelor după temporizarea existentă de 550 ms.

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

| Probă | Verificat pe Android API 28 |
| --- | --- |
| Meniu și nume | La text 1,5×, meniul mesei are text de grosime normală. „Numele tău” focalizează câmpul și deschide tastatura. Închiderea revine la aceeași tură și revizie a jurnalului. [Adaptorul dialogului](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/RentzNameDialog.java) |
| Tabel și gesturi | La 720×1040 și densitate 360, mesele de 3, 4, 5 și 6 locuri au reluat 24, 32, 40 și 48 de mâini. Capturile au confirmat anteturile cu text de grosime normală și separatoarele vizibile. Tragerea și fling-ul pornite din coloana fixă au deplasat rândurile sub antetul ancorat. |
| Detalii și revenire | O atingere a deschis un singur detaliu. Revenirea a readus același rând la aceleași coordonate și a păstrat revizia jurnalului. |

[Aspectul comun și istoricul](../rentz/adapters/ATF_UiIntegration.md#meniul-și-aspectul-istoricului) · [Acceptanța Android](../rentz/adapters/ATF_Android.md#livrabile-și-limite)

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

## Politica verificată pentru nume

AAR-ul Whist fixat acceptă filtrul furnizat de Rentz. Filtrul numără punctele de cod Unicode după eliminarea spațiilor de la capete și normalizarea NFC. Salvarea folosește aceeași formă și verifică setul de caractere permis. [Adaptor](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/RentzNameDialog.java) · [Proveniența AAR-ului](../../rentz-lab-app/ui-library/provenance.json)

| Probă de componentă | Comportament verificat |
| --- | --- |
| Tastare | Încap zece litere din afara planului Unicode de bază. A unsprezecea este respinsă integral. |
| Lipire și selecție | Înlocuirea validă încape. Lipirea peste limită păstrează textul selectat. |
| Normalizare și salvare | Încap zece litere decompozite când forma NFC are zece puncte de cod. Salvarea refuză caracterele nepermise și numele gol. |

[Cazurile originale de test](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/profile/RentzNameInputComponentTest.java) · [Procedura pentru dovezile Quick](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)
