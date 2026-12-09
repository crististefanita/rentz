# Rentz Lab

## Pe scurt

Rentz Lab este un joc de cărți pentru Android și browser, cu opt sub-jocuri și adversari AI. Cele două interfețe folosesc același motor pentru reguli, mutări legale și scor; profilul și reluarea rămân locale pe dispozitiv.

Proiectul Rentz modelează regulile jocului în Java și verifică motorul folosit de aplicația Android și de adaptorul browser. Verificările offline acoperă regulile, scorul și prezentarea; acceptanțele native verifică numai comportamentele care depind de platformă. Cele două interfețe împart regulile și proiecțiile de domeniu, dar randarea, gesturile și fonturile se califică separat pe fiecare platformă.

[Matricea de testare](docs/rentz/verification/ATF_TestMatrix.md) · [Verificare și livrare](#delivery-verification) · [Harta documentației](docs/README.md)

## Stack tehnologic — execuție, raportare și verificare

<details>
<summary><strong>Tehnologii și surse canonice</strong></summary>

| Tehnologie | Rol și surse |
| --- | --- |
| JDK 21 · ținte Java 17 | Maven și ATF rulează pe JDK 21; motorul Rentz și aplicația Android compilează cu ținta Java 17. <br> [Reactor Maven](pom.xml) · [Build-ul motorului](rentz-lab-app/game-core/build.gradle) · [Build Android](rentz-lab-app/app/build.gradle) |
| Maven · Gradle 9.6.1 | Maven rulează motorul și colecțiile ATF; wrapper-ul Gradle construiește APK-ul și componentele JVM Android. <br> [Reactor Maven](pom.xml) · [Wrapper Gradle](rentz-lab-app/gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin 9.5.0 · Android SDK 36 | Construiește aplicația nativă și testele JVM ale adaptoarelor Android. <br> [Build Android](rentz-lab-app/build.gradle) · [Aplicație](rentz-lab-app/app/build.gradle) |
| TeaVM 0.15.0 | Compilează adaptarea Java pentru ediția statică din browser. <br> [Dependențe TeaVM](atf-ui-browser/pages/teavm-dependencies.xml) · [Adaptorul WEB](atf-ui-browser/README.md) |
| JUnit Jupiter 5.11.0 · JUnit 4.13.2 | Jupiter acoperă motorul și ATF-ul Maven; testele JVM ale aplicației Android folosesc JUnit 4. <br> [Versiuni Maven](pom.xml) · [Motor](rentz-lab-app/game-core/build.gradle) · [Aplicație](rentz-lab-app/app/build.gradle) |
| ATF Reporting 1.0.0-j27 · ExtentReports 5.1.2 | Publică rapoarte HTML auditabile pentru colecțiile selectate; testele unitare individuale nu sunt prezentate automat ca rapoarte Extent. <br> [Contractul Reporting](lib/README.Reporting.md) · [POM-ul bibliotecii](lib/atf-reporting-1.0.0-j27.pom) |
| PowerShell 7 | Coordonează colecțiile izolate, calificarea infrastructurii și RAG-ul de release. <br> [Runner componente](scripts/run-rentz-components.ps1) · [Runner RAG](scripts/run-release-rag.ps1) · [Infrastructură](docs/rentz/delivery/ATF_Infrastructure.md) |

Valorile rezumă declarațiile actuale de build. POM-urile, fișierele Gradle și manifestele legate mai sus rămân sursele de adevăr.

</details>

<a name="jocul"></a>

## Jocul

- [Descarcă Rentz APK 0.36.0](https://github.com/crististefanita/rentz/releases/download/v0.36.0/RentzLab-0.36.0.apk)
- [Joacă Rentz online](https://crististefanita.github.io/rentz/)

## Arhitectura ATF

Cele două interfețe folosesc aceleași reguli. Fiecare își păstrează propria sesiune, starea vizibilă și jurnalul salvat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: De la comanda jucătorului la masă și salvare
    accDescr: Android și Web primesc comenzi în sesiuni distincte. Aceleași reguli se aplică în ambele. Fiecare client actualizează masa și păstrează un jurnal local.
    COMMAND["Comanda jucătorului"]
    CORE["game-core<br/>reguli · punctaj · AI"]
    ANDROID["Sesiune Android"]
    WEB["Sesiune Web<br/>worker TeaVM"]
    AND_TABLE["Masă și scor<br/>pe Android"]
    WEB_TABLE["Masă și scor<br/>în browser"]
    AND_SAVE["Jurnal local<br/>pe Android"]
    WEB_SAVE["Jurnal în browser<br/>localStorage"]
    COMMAND -->|gest nativ| ANDROID
    COMMAND -->|acțiune în pagină| WEB
    CORE -->|furnizează regulile Java| ANDROID
    CORE -->|furnizează regulile compilate| WEB
    ANDROID -->|actualizează afișarea| AND_TABLE
    WEB -->|returnează starea vizibilă| WEB_TABLE
    ANDROID -->|scrie salvarea| AND_SAVE
    WEB -->|returnează salvarea| WEB_SAVE
```

<details>
<summary><strong>Legendă — comenzi, afișare și salvare</strong></summary>

- **Reguli comune.** Motorul decide mutările legale și punctajul. Politicile AI primesc observația jucătorului aflat la mutare.
- **Android.** Controlerul aplică comenzile, persistă schimbările acceptate și expune sesiunea către prezentarea nativă. Repozitoriul de sesiune păstrează jurnalul pentru redeschidere. [Controlerul sesiunii](rentz-lab-app/app/src/main/java/ro/rentzlab/app/lifecycle/SessionController.java)
- **Web.** Workerul întoarce starea vizibilă și salvarea. Pagina păstrează salvarea în `localStorage` și o restaurează la reîncărcare. [Punctul de intrare Pages](atf-ui-browser/pages/src/main/java/ro/cardtable/browser/RentzPage.java)

</details>

| Zonă | Contract și punct de intrare |
|---|---|
| [Motor](rentz-lab-app/game-core/README.md) | Modul Java în Maven și Gradle. Reguli, politici AI și teste de domeniu. |
| [Android](rentz-lab-app/app/README.md) | Modul Gradle. Sesiune, persistență, masă, scor și realizări. |
| [Web](atf-ui-browser/README.md) | Proiectează sesiunea Rentz în shell-ul comun, cu stare locală și playback vizibil al mutărilor. |
| [Verificare](atf-tests/README.md) | Modul Maven. Scenarii Rentz, evaluare offline, guvernanță și adaptoare de acceptanță. |
| [Biblioteci ATF](lib/README.md) | Perechi JAR/POM pentru Core, Reporting, Console, Mock, Test Kit și Governance, cu verificări de proveniență. |
| [Bibliotecă UI](rentz-lab-app/ui-library/README.md) | Repository Maven local folosit de Gradle pentru dependențele de produs. |
| [Aplicația de referință](rentz-reference/README.md) | Observarea aplicației originale și proveniența regulilor. |

`config` declară profilurile de reguli, colecțiile de teste și politicile de guvernanță. `scripts` orchestrează rularea izolată, iar `release` păstrează catalogul ediției. [Configurație și trasabilitate](docs/rentz/game/ATF_Architecture.md#configurație-și-trasabilitate) · [Infrastructură](docs/rentz/delivery/ATF_Infrastructure.md)

<a id="delivery-verification"></a>

## Verificare și livrare

Traseul Android califică APK-ul de test, apoi leagă APK-ul semnat de aceeași sursă și de dovezile admise.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
stateDiagram-v2
    accTitle: Sursa, dovezile și publicarea Android
    accDescr: Regresia offline și acceptanța nativă furnizează dovezile pentru semnare. RAG verifică produsul semnat înaintea revizuirii și publicării. O dovadă lipsă sau neconcordantă trimite operatorul la etapa afectată.
    state "Sursă Git fixată" as SOURCE
    state "Regresie offline · Maven și Android JVM" as HOST
    state "APK UI-sanity · acceptanță nativă" as NATIVE
    state "Revizuire RAG înainte de semnare" as PREBUILD
    state "APK semnat și SHA-256" as PRODUCT
    state "Revizuire RAG înainte de promovare" as PROMOTION
    state "Recuperează dovezile etapei afectate" as REPAIR
    state "GitHub Release și descărcări verificate" as RELEASE
    SOURCE --> HOST: fixează intrările
    HOST --> NATIVE: admite buildul de test
    NATIVE --> PREBUILD: predă originalele JVM și native
    PREBUILD --> PRODUCT: admite semnarea
    PREBUILD --> REPAIR: cere dovezi suplimentare
    PRODUCT --> PROMOTION: adaugă recipisa buildului semnat
    PROMOTION --> REPAIR: cere dovezi suplimentare
    PROMOTION --> RELEASE: operatorul aprobă
```

<details>
<summary><strong>Legendă — sursă, dovezi și decizii de livrare</strong></summary>

- **Regresie.** XML-ul original, raportul Extent și recipisa identifică intrările verificate și selecția executată.
- **Acceptanță nativă.** Pachetul UI-sanity verifică trei mâini complete, cu Rentz prima, și păstrează dovezile de afișare și reluare. APK-ul de produs semnat are pachet și amprentă proprii.
- **RAG.** `readyForProductBuild` permite semnarea, iar `readyForMainPromotionReview` permite revizuirea operatorului după admiterea dovezii buildului semnat. [Ordinea calificării Android](docs/rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente)
- **Publicare.** Operatorul aprobă promovarea. Publicarea consemnează separat verificarea descărcărilor.

</details>

Regresia Maven și Android JVM pornește din rădăcina proiectului, în PowerShell 7 cu JDK 21 și mediul pregătit. Rularea își păstrează dovezile într-un spațiu de lucru dedicat. [Pregătirea mediului](docs/rentz/delivery/ATF_Infrastructure.md#creare-și-verificare)

```powershell
.\scripts\run-rentz-components.ps1
```

- **Componente și guvernanță.** Reguli, scor, cazuri de frontieră, selecția suitelor și integritatea dovezilor. [Strategia de testare](docs/rentz/verification/ATF_TestingStrategy.md) · [Harta testelor executabile](docs/rentz/verification/ATF_ExecutableTests.md) · [Calificarea consumatorului](docs/rentz/verification/ATF_Qualification.md)
- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.
- **Livrare.** Calificarea verifică reluarea sesiunii, iar după publicare se verifică descărcarea. [Procesul de release](docs/rentz/delivery/ATF_Release.md)

<a id="android-web-evidence"></a>

### Dovezi Android și Web pentru RAG

Pentru Android, manifestul ediției 0.36.0 consemnează acceptanța nativă la patru locuri, iar rulările păstrate pe host acoperă comportamente JVM precum reluarea sesiunii și starea profilului. [Rezultate Android](docs/rentz/adapters/ATF_Android.md#observed-android-evidence)

Pentru Web, buildul păstrat și verificările Chromium descriu o revizie locală. Dovezile Pages identifică revizia publicată și reluarea observată după reîncărcare. [Rezultate Web](atf-ui-browser/README.md#observed-web-evidence)

Folosește [indexul dovezilor pentru adaptoare](docs/rentz/adapters/README.md#rag-evidence) ca să urmărești o afirmație de la codul live la ghid, identitatea sursei sau a artefactului și rezultatul arhivat. Pentru calificarea release-ului, folosește originalele cerute de [procesul de livrare](docs/rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente).

[Originale Android 0.35.0 și SHA-256](docs/rentz/adapters/README.md#native-original-recovery)

<a id="host-only-verification"></a>
### Verificare fără emulator

Rularea din 8 decembrie 2026 a folosit commitul `e36f6c3`. Logurile originale, XML-urile și amprentele SHA-256 sunt indexate în `validation/rentz-offline-20261208-e36f6c3/rag-intake.json` din depozitul extern de dovezi.

| Selecție | Rezultat observat |
| --- | --- |
| Maven | 640/640 cazuri consemnate au trecut. 69/69 suite au trecut toate cazurile raportate în rularea inițială și în reluări. |
| Gradle (Android JVM + game-core) | PASS · 338 teste trecute |
| Componente Web | PASS · 10173 verificări de componente · 51 verificări ale contractului de viewport |
| Build Web static | PASS · 927 verificări de componente Pages · 875 verificări ale motorului compilat |
| Controale PowerShell | 6/6 dintre celelalte selecții au trecut. Reverificarea descoperirii testelor a trecut 34/34 controale după expirările inițiale ale parserului. |
| Catalogul APK publicat | PASS · 4 teste trecute într-un snapshot izolat, cu APK-ul și fișierul de checksum din ediția publicată, verificate prin amprentă. |
| Paritatea documentației | PASS · 40 de ghiduri și patru teste ale comparatorului |

Dovezile pot fi folosite la o revizuire RAG ulterioară. Acceptanța nativă și calificarea livrării sunt în afara acestei rulări. Lansatorul de livrare cere un checkout ATF înregistrat. [Ghidul de calificare](docs/rentz/verification/ATF_Qualification.md#recovering-qualification)

[Cum se citesc dovezile rulării fără emulator](docs/rentz/delivery/ATF_Infrastructure.md#host-evidence-handoff)

## Documentație

[Guvernanța comună](docs/governance/Shared_Governance.md) explică mecanismele binare, politica locală și acceptanța nativă originală.

- [Harta documentației Rentz](docs/README.md)
- [Evaluarea offline a jucătorilor AI](docs/rentz/game/ATF_Learning.md)
- [Documentația ediției Rentz Lab 0.36.0](release/0.36.0/README.md)
- [Catalogul edițiilor](release/README.md)
- [Feedback activ](docs/feedback/README.md)

## Prima partidă

Deschide **Partidă nouă**, alege numărul de jucători și dificultatea, apoi selectează un sub-joc când îți vine rândul. **Cum se joacă** explică obiectivele, iar **Continuă partida** redeschide sesiunea salvată. [Reguli și punctaj](docs/rentz/game/ATF_Rules.md)
