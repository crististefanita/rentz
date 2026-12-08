# Acceptanța aplicației Android locale

## Pe scurt

Pornește de la un APK identificat și un dispozitiv rezervat. Alege cel mai scurt parcurs care surprinde atingerea, cadrul randat sau repornirea așteptată. [Strategia de testare](../verification/ATF_TestingStrategy.md) indică probele care pot rula pe gazdă.

## Domeniu

Adaptorul nativ folosește motorul și jucătorii offline, cu profilul de laborator declarat. Aplicația locală și aplicația originală au pachete, date și calificări distincte; un succes local nu confirmă preset-urile sau interfața referinței.

## Admitere

Runnerul izolat pune rezervarea înaintea ADB și verifică starea inițială înaintea instalării. Închiderea compară starea restaurată chiar și după eșecul scenariului.

```mermaid
flowchart LR
    accTitle: Admiterea și închiderea probei pe dispozitiv
    accDescr: Un APK calificat intră în probă după rezervare și salvarea stării inițiale. Rezervarea se eliberează după restaurare și verificarea curățării.
    BUILD["APK calificat"] -->|cere| LEASE{"Rezervare proprie?"}
    LEASE -->|nu| STOP["Oprește proba"]
    LEASE -->|da| BEFORE{"Stare inițială verificată?"}
    BEFORE -->|da| RUN["Instalează și testează"]
    BEFORE -->|nu| RESTORE["Închidere și verificare"]
    RUN -->|la succes sau eșec| RESTORE
    RESTORE -->|confirmă starea| RELEASE["Eliberează tokenul"]
    RESTORE -->|găsește abatere| KEEP["Păstrează rezervarea"]
```

<details>
<summary><strong>Legendă — Ce cere fiecare poartă</strong></summary>

- **APK calificat** — snapshotul păstrează identitatea sursei și verifică modificările concurente. Dovada leagă testele de componente, pachetul, versiunea, certificatul și SHA-256 al binarului.
- **Rezervare** — fiecare comandă ADB verifică proprietarul. Înainte de instalare se salvează sesiunea variantei de test, se identifică APK-ul preexistent și se citesc dimensiunea, densitatea și fontul.
- **Închidere** — profilurile focalizate pot modifica explicit afișajul. Runnerul restaurează configurația și sandboxul, confruntă căile pachetelor protejate și eliberează numai tokenul propriu, dacă verificările de curățare trec.

</details>

Poarta de actualizare a produsului are propriul contract, cu predecesor calificat, același certificat și sesiune goală. [Fluxul de livrare](../delivery/ATF_Release.md)

[Build-ul izolat](../../../scripts/build-rentz-android.ps1) se execută în afara surselor, cu SDK-ul și dependențele pregătite. Intrarea Gradle completă include `:game-core:test`, `:app:testDebugUnitTest` și `:app:assembleDebug`; intrarea `algorithm-build` rămâne disponibilă fără SDK.

## Acțiune și verificare

O captură poate fi corectă tehnic și totuși să arate un ecran anterior. Modulul oracol admite cadrul înainte ca runnerul să evalueze comparațiile scenariului.

```mermaid
flowchart LR
    accTitle: De la captura nativă la checkpointul scenariului
    accDescr: Cadrul proaspăt care satisface condiția ecranului ajunge la verificator. Cadrele întârziate sau întrerupte se reîncearcă, iar expirarea oprește verificarea.
    CAPTURE["Ierarhie și PNG"] -->|citește| VALID{"Cadru admis?"}
    VALID -->|da| ASSERT["Evaluează comparațiile"]
    VALID -->|nu| TIME{"Mai este timp?"}
    TIME -->|da| CAPTURE
    TIME -->|nu| FAIL["Eșec fără checkpoint"]
    ASSERT -->|înregistrează| POINT["Dovadă și verdict"]
```

<details>
<summary><strong>Legendă — Ce se păstrează la fiecare rezultat</strong></summary>

- **Cadru admis** — ierarhia trebuie să fie proaspătă și, când scenariul cere o etichetă, să o conțină. O etichetă diferită declanșează recapturarea în bugetul aceluiași checkpoint.
- **Recuperare** — dialogul System UI se tratează cu cel mult două acțiuni **Wait** identificate fără ambiguitate, urmate de o captură proaspătă. Epuizarea recuperării oprește scenariul cu `ANDROID_SYSTEM_UI_ANR` și păstrează dovezile încercărilor.
- **Eroare de captură** — ierarhia nepregătită permite o nouă încercare. Celelalte erori de captură se propagă imediat.
- **Comparații** — o aserțiune evaluată și eșuată păstrează checkpointul, valorile și verdictul. Dacă niciun cadru nu este admis, verificatorul scenariului rămâne neapelat și există numai dovezile disponibile ale încercărilor.
- **Frontiere** — controalele native execută comenzile, iar `actor-view.json` sincronizează ruta și revizia. Decizia externă primește observația actorului, în timp ce auditul reia separat jurnalul privat.

</details>

Receipt-ul leagă runnerul, transportul și oracolul prin SHA-256. Testele offline verifică și istoricul indexat, inclusiv dublarea contractelor, paginile suprapuse și numărarea mâinilor confirmate. [Probe offline](../../../atf-tests/tools/test-ui-selectors.ps1) · [Alegerea probelor](../verification/ATF_TestingStrategy.md#alegerea-probelor-android)

| Componentă | Responsabilitate |
|---|---|
| [Transport ADB](../../../rentz-reference/tools/RentzAndroid.psm1) | Verifică rezervarea, execută comenzi și extrage ierarhia și captura asociate aceleiași încercări. |
| [Oracolul UI](../../../rentz-reference/tools/RentzUiOracle.psm1) | Așteaptă eticheta sau revizia cerută, alege controalele și respinge observația întârziată. Primește observații prin porturi care pot fi simulate offline. |
| [Runnerul nativ](../../../atf-tests/tools/run-shared-ui-sanity.ps1) | Leagă acțiunile de porturile concrete și publică în Extent doar cadrul admis de oracol, cu comparațiile scenariului. |

`productFixtures/ui-selectors/assertions.json` păstrează comparațiile din observațiile simulate. [Porțile RAG](../delivery/ATF_Release.md) confruntă identitatea modulelor cu recipisa de execuție.

## Livrabile și limite

- Sanity-ul UI comun instalează varianta izolată `ro.rentzlab.app.uisanity` și verifică meniul, profilul, limbile, o mână, istoricul și restart-ul. [Lansatorul](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Protocolul integrării](ATF_UiIntegration.md)
- `-SeatExtremes` rulează separat la 3, 5 și 6 locuri. Compară chenarele din selector cu chenarele după prima atingere legală în Rentz și Levate, la 720 × 1280, 360 dpi și font 1,5. Verifică marcajul actorului și încadrarea secvențelor, cu capturi native în Extent.
- `-TableEndings` rulează câte o mână Rentz la 3, 5 și 6 locuri pe același profil compact. Corelează logul monoton al actorului cu o comandă confirmată pe cadru. Capturile arată jocul, scorul confirmat și tabla terminală redeschisă.
- `-TableEndings -ShortTables` folosește 720 × 1040, 360 dpi și font 1,5. Măsoară cadrul sosirii și primul scor Rentz, apoi colectarea primei levate către câștigătorul calculat din cărțile publice. Evaluează locurile, mâna, continuarea și secvența față de spațiul Android efectiv.
- Proba indicilor folosește numai zona vizibilă până la următoarea carte jucată. Compară identitatea cărților cu tabla publică și măsoară prezența cernelii rangului și culorii în PNG-ul real. [Separarea verificărilor](../verification/ATF_TestingStrategy.md#alegerea-probelor-android)
- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.

- `-ConsecutiveSubgames` rulează traseul în aceeași partidă. Capturile compară chenarele la fiecare limită de mână, iar auditul verifică grila, istoricul după restart și jurnalul prin replay independent. Extent păstrează capturile native inline. Componentele acoperă 3–6 locuri, iar proba de release folosește patru locuri la profilul compact.
- Opțiunea `-HistoryOnly` verifică istoricul gol și încărcarea unui jurnal de 48 de mâini produs de componente. Gesturile urmăresc lățimea completă a ultimei coloane, apoi ultima mână, cu verificări de aliniere și de conservare a reviziei. Android califică gesturile și afișarea pe profilul executat, iar jocul din jurnal provine din execuția de componentă. [Contractul istoricului](ATF_UiIntegration.md#istoricul-adaptiv-rentz)
- `-HistoryOnly -HistoryMatrix` folosește fontul 1,5 la 360 dpi. Proba scurtează dialogul deschis, verifică schimbarea containerului derulabil și readuce fereastra la înălțimea inițială. Lansatorul salvează și restaurează dimensiunea, densitatea și fontul emulatorului în cadrul aceleiași rezervări. [Lansatorul](../../../atf-tests/tools/run-shared-ui-sanity.ps1)
- Dialogul Android System UI permite cel mult două acțiuni **Wait** identificate din ierarhia de sistem. Fiecare acțiune păstrează captura și ierarhia, iar runnerul cere o observație proaspătă înainte de a evalua aplicația. Un dialog persistent oprește rularea cu `ANDROID_SYSTEM_UI_ANR` și dovezile capturate.
- Rezervarea reîncearcă un conflict de partajare pentru cel mult patru secunde. Eliberarea confruntă identificatorul și dispozitivul sub același lock exclusiv, iar erorile de curățare se păstrează separat.
- `-HistoryOnly -HistoryDetails` deschide două mâini din jurnalul restaurat pentru detaliile punctajului și revenirea în grilă. Receipt-ul buildului leagă jurnalul calificat de fixture prin SHA-256. Proba verifică profilul și premiile înregistrate. [Contractul detaliului](ATF_UiIntegration.md#detaliul-unei-mâini)

### Așteptarea comenzilor UI

Comanda ADB pentru o ierarhie are un plafon de 45 s. Așteptarea unei acțiuni vizibile (`Tap`) este de 50 s: include o marjă de 5 s pentru întoarcerea procesului și validarea cadrului, fără a transforma căutarea într-o așteptare nelimitată. Testul de selectori verifică acest raport; plafonul transportului ADB rămâne neschimbat.

| Ce se verifică | Nivelul potrivit |
|---|---|
| Încadrarea levatei și a cărților în centru, pentru 3–6 locuri, fonturi și densități | Componente JVM cu dimensiuni măsurate controlat. Oracolul compară limita în pixeli cu dimensiunea din formula folosită de randare. |
| Cărțile rămase după finalul secvenței | Componenta confruntă sloturile afișate cu evenimentele publice de joc ale motorului. |
| Tranzițiile între contracte și reluarea sesiunii | Componentele acoperă tranzițiile și replay-ul. Traseul de release verifică efectele la atingere, geometria și reluarea efectivă a procesului. |
| Raster, fonturi și gesturi | Probe native focalizate pe tabla Rentz sau istoricul compact, după zona modificată. |

- [Lansatorul prototipului](../../../atf-tests/tools/run-android-sanity.ps1) acceptă contractul UI istoric și refuză `card-table-ui-v1` înainte de ADB. [Controlul de preflight](../../../atf-tests/tools/test-qualified-runtime.ps1)
- Decizia externă cere observația locului aflat la tură. Proba JVM verifică alegerea și cartea legală, iar CLI exercită contractul JSON și Unicode. [Testul deciziei](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlowTest.java)
- Traseul curent folosește alegeri scriptate pentru reproductibilitate. [Oracolul Java](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlow.java) confruntă proiecția publică după replay-ul independent al jurnalului.

| Livrabil sau limită | Contract |
|---|---|
| Compilare Maven | Adaptorul aparține source-set-ului de test; nu se compilează manual o copie Java din `tools`. |
| [Publicatorul UI](../../../atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java) | Comparațiile componentelor sunt capturate când se evaluează. Pașii nativi includ acțiuni măsurate, assert-uri, PNG original și ierarhie inline; eticheta generică UI nu atribuie controlul Android către Playwright. |
| Descriptorul `native-runtime.json` | Numele complet al clasei, classpath explicit și identitatea sursei și clasei compilate; lansatorul verifică descriptorul și păstrează snapshot-ul calificat. |
| [Lifecycle](../game/ATF_Lifecycle.md) | Checkpoint, proprietate și calcul de fundal; probele JVM preced calibrarea nativă pentru pauză, relansare și erori de filesystem. |
| Calificare | Compilarea și testarea CLI nu constituie execuție pe dispozitiv. |
| Dovezi externe | Comparații evaluate, acțiuni, capturi originale și identitatea binarului. |
| Populație | O distribuire nu califică toate sub-jocurile, partida completă, toate rezoluțiile sau fidelitatea față de referință. |
| Eroare | Dovezile sunt păstrate și verdictul rămâne eșuat. |
| Închidere | Eliberează numai tokenul propriu; nu suprascrie alt proprietar și nu resetează datele altor produse. |

Jurnalul numește versiunea regulilor separat de profilul numeric și politica jucătorului. Formatul vechi cunoscut poate fi reluat numai dacă toate comenzile rămân valide; o alegere incompatibilă oprește restaurarea și păstrează fișierul original.
