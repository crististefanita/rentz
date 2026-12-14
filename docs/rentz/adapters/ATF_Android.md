# Acceptanța aplicației Android locale

## Pe scurt

Pornește de la un APK identificat și un dispozitiv rezervat. Alege cel mai scurt parcurs care surprinde atingerea, cadrul randat sau repornirea așteptată. [Strategia de testare](../verification/ATF_TestingStrategy.md) indică probele care pot rula pe gazdă.

- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.

## Domeniu

Adaptorul nativ folosește motorul Rentz Lab, jucătorii offline și profilul de punctaj declarat. Runnerul califică APK-ul de test identificat în recipisă pentru dispozitivul și traseele selectate. APK-ul semnat pentru distribuție are o [probă separată de instalare](../delivery/ATF_Release.md#installed-signed-apk-smoke).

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

[Build-ul izolat](../../../release-tools/scripts/build-rentz-android.ps1) se execută în afara surselor, cu SDK-ul și dependențele pregătite. Intrarea Gradle completă include `:game-core:test`, `:app:testDebugUnitTest` și `:app:assembleDebug`; intrarea `algorithm-build` rămâne disponibilă fără SDK.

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

<a id="native-tools"></a>

Recipisa leagă runnerul și cele trei module prin SHA-256. Testele offline verifică și istoricul indexat, inclusiv dublarea contractelor, paginile suprapuse și numărarea mâinilor confirmate. [Probe offline](../../../atf-tests/tools/test-ui-selectors.ps1) · [Alegerea probelor](../verification/ATF_TestingStrategy.md#alegerea-probelor-android)

| Componentă | Responsabilitate |
|---|---|
| [Transport ADB](../../../scripts/RentzAndroid.psm1) | Verifică rezervarea și țintește `127.0.0.1:5555`. Serverul implicit este `tcp:192.168.56.1:5038`. Într-un VM VirtualBox poți seta `RENTZ_ADB_SERVER_SOCKET` la `tcp:10.0.2.2:5038`. Ierarhia și captura vin din aceeași încercare. |
| [Oracolul UI](../../../scripts/RentzUiOracle.psm1) | Așteaptă eticheta sau revizia cerută, alege controalele și respinge observația întârziată. Primește observații prin porturi care pot fi simulate offline. |
| [Izolarea pe dispozitiv](../../../scripts/RentzSandbox.psm1) | Protejează pachetul de test izolat și restaurează copia verificată după probă. |
| [Runnerul nativ](../../../atf-tests/tools/run-shared-ui-sanity.ps1) | Leagă acțiunile de porturile concrete și publică în Extent doar cadrul admis de oracol, cu comparațiile scenariului. |

`productFixtures/ui-selectors/assertions.json` păstrează comparațiile din observațiile simulate. [Porțile RAG](../delivery/ATF_Release.md) confruntă identitatea modulelor cu recipisa de execuție.

## Livrabile și limite

Alege scenariul nativ după observația pe care trebuie să o dovedească. Pachetul executat, profilul de afișaj și populația checkpoint-urilor stabilesc domeniul recipisei.

```mermaid
flowchart LR
    accTitle: Alegerea unei probe Android focalizate
    accDescr: O verificare de istoric folosește un fixture calificat. Traseul de release cere mâini consecutive, iar un gest sau un aranjament folosește scenariul focalizat.
    QUESTION["Observația de dovedit"] -->|clasifică| HISTORY{"Istoric restaurat?"}
    HISTORY -->|da| FIXTURE["Fixture de istoric calificat"]
    HISTORY -->|nu| RELEASE{"Traseu de release?"}
    RELEASE -->|da| THREE["Trei mâini consecutive"]
    RELEASE -->|nu| FOCUS["Probă nativă focalizată"]
```

<details>
<summary><strong>Legendă — Ce poate dovedi fiecare traseu</strong></summary>

- **Istoric** — `-HistoryOnly` leagă prin hash fixture-ul de șase locuri și 48 de mâini de jurnalul lui. Gesturile și detaliile califică grila, iar partidele din jurnal aparțin rulării de componente.
- **Release** — `-ConsecutiveSubgames` încheie Rentz și două contracte standard distincte în aceeași partidă la patru locuri. Replay-ul confruntă totalurile, istoricul și revizia confirmată înainte și după repornire.
- **Probă focalizată** — alege scenariul care exercită gestul sau fereastra vizată. Admiterea verifică pachetul izolat și combinația de opțiuni înainte de ADB.

</details>

| Domeniu | Comportament observat |
|---|---|
| Implicit, opțional cu `-CompactScores` | O mână, meniu, nume, limbi, istoric și repornire. Continuarea compactă verifică punctajul pe două rânduri la font 1,5 și schimbarea limbii. |
| `-SeatExtremes` | La 3, 5 și 6 locuri, confruntă selectorul, eticheta locului activ și prima atingere legală în Rentz și Levate. Folosește 720 × 1280, 360 dpi și font 1,5. |
| `-TableEndings`, opțional cu `-ShortTables` | La 3, 5 și 6 locuri, confruntă cadrele automate, reviziile comenzilor, sosirea și scorul. PNG-ul măsoară indexul până la următoarea carte suprapusă. Profilul 720 × 1040 verifică și colectarea primei levate de către câștigătorul calculat din cărțile publice. |
| `-RentzCardMarksOnly` | Verifică evidențierea cărților legale și acțiunile accesibile la joc manual, delegare și pas. |
| `-HistoryOnly` cu `-HistoryMatrix` sau `-HistoryDetails` | Parcurge ambele axe până la ultimul jucător și ultima mână. Matricea redimensionează dialogul deschis între 720 × 1280 și 720 × 740 la 360 dpi și font 1,5. Detaliile verifică premiile restaurate și profilul. |
| `-HelpAwardsOnly` | Verifică ajutorul bilingv și premii reprezentative fără pornirea unei partide. În acest traseu nu se înregistrează expunerea unei distribuiri. |

[Lansatorul nativ](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Protocolul de integrare](ATF_UiIntegration.md) · [Dispunerea istoricului](ATF_UiIntegration.md#istoricul-adaptiv-rentz)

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

Acțiunea UI comandă aplicația. Un observator separat citește revizia actorului, iar auditul recitește jurnalul privat ca să reconstruiască același deznodământ.

```mermaid
flowchart LR
    accTitle: Închiderea unei execuții native cu dovezi trasabile
    accDescr: Cadrul proaspăt și comparațiile evaluate rămân împreună cu rezultatul. Verdictul final cere și populația declarată de checkpoint-uri și curățarea reușită.
    CAPTURE["Checkpoint admis și comparații evaluate"] -->|leagă| RESULT["Rezultat UI brut"]
    RESULT -->|verifică populația și curățarea| CLOSE{"Închidere completă?"}
    CLOSE -->|nu| FAIL["Păstrează eșecul"]
    CLOSE -->|da| PUBLISH["Publică intrările păstrate prin Extent"]
    FAIL -->|când există checkpoint-uri| PUBLISH
```

<details>
<summary><strong>Legendă — Cum citim recipisa nativă</strong></summary>

- **Runtime** — `native-runtime.json` fixează numele clasei, classpath-ul explicit, sursa și identitatea compilată a adaptorului din testele Maven. CLI-ul rulează din octeții calificați.
- **Dovezi** — păstrează valorile așteptate și observate, acțiunile, PNG-ul original, ierarhia și hash-urile jurnalelor aplicabile. Publicatorul consumă comparațiile evaluate și verifică dovada expunerii native.
- **Închidere** — verifică populația de comparații, restaurarea pachetelor protejate și a afișajului, precum și identitatea tokenului eliberat. Recipisa finală păstrează diagnosticul curățării și leagă raportul generat prin hash.

</details>

Traseele care joacă o partidă sau încarcă un fixture cer un `ComponentRun` calificat. Lansatorul curent înregistrează expunerea într-o copie izolată a registrului și verifică registrul comun la traseele declarate de release și la probele focalizate. [Oracolul calificat](../../../atf-tests/src/test/java/atf/rentz/android/RentzNativeFlow.java) · [Publicatorul Extent nativ](../../../atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java) · [Transfer și expunere](../delivery/ATF_Transfer.md#data-transfer-boundaries)

Jurnalul numește versiunea regulilor separat de profilul numeric și politica jucătorului. Formatul vechi cunoscut poate fi reluat numai dacă toate comenzile rămân valide; o alegere incompatibilă oprește restaurarea și păstrează fișierul original.

<a id="platform-observations"></a>

## Ce observi pe dispozitiv

| Traseu | Ce păstrezi cu rezultatul |
| --- | --- |
| Masă și rezultat compact | Numărul de locuri, afișajul și fontul, evantaiul complet și ultima carte, plus același chenar de actor la tranziție. Verifică scorul confirmat și accesul la „Mâna următoare”. |
| Ture automate | Timpul cadrelor și comenzile acceptate pentru jocul delegat și turele adverse. Verifică Înapoi sau pauza de sistem la aceeași revizie a jurnalului, apoi bifa la mâna nouă. |
| Meniu și istoric | Focusul și tastatura numelui, mișcarea sub antetul fix și revenirea la același rând și aceeași poziție după detaliu. Păstrează profilul și gestul folosit. |

<a id="observed-android-evidence"></a>

## Unde găsești originalele

Folosește [catalogul edițiilor](../../../artifacts/README.md) pentru APK-ul acceptat, manifest și rapoartele originale. Confruntă hash-ul APK-ului observat, scenariul și profilul de afișaj cu întrebarea. Consultă [recuperarea din arhive](README.md#native-original-recovery) pentru edițiile istorice.
