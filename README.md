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

- [Descarcă Rentz APK 0.35.0](https://github.com/crististefanita/rentz/releases/download/v0.35.0/RentzLab-0.35.0.apk)
- [Joacă Rentz online](https://crististefanita.github.io/rentz/)

## Arhitectura ATF

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":14,"padding":6}}}%%
flowchart LR
    accTitle: Ce clienți folosesc motorul jocului?
    accDescr: Android și browserul trimit comenzile jucătorului către motorul Java comun și afișează starea rezultată prin interfețele lor.
    APP["Android"] -->|apelează| CORE["Motor"]
    WEB["Web"] -->|apelează| CORE
```

<details>
<summary><strong>Legendă — Ce clienți folosesc motorul jocului?</strong></summary>

- **Android.** Gestionează sesiunea nativă, navigarea, profilul și persistența. Biblioteca UI comună furnizează componentele vizuale.
- **Web.** Proiectează starea publică în interfața comună de browser și păstrează profilul local.
- **Motor.** Deține mutările legale, punctajul și starea. Politicile AI primesc observația jucătorului aflat la mutare.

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

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":14,"padding":6}}}%%
flowchart LR
    accTitle: Ce dovezi precedă publicarea?
    accDescr: Sursa fixată trece prin regresie offline, acceptanță Android nativă și verificările de publicare.
    HOST["Offline"] -->|furnizează| RELEASE["Livrare"]
    NATIVE["Nativ"] -->|atestează| RELEASE
```

<details>
<summary><strong>Legendă — Ce dovezi precedă publicarea?</strong></summary>

- **Offline.** Maven și Android JVM verifică motorul, prezentarea comună, persistența și contractele ATF.
- **Nativ.** APK-ul de test furnizează dovezi de joc, afișare și repornire pentru buildul identificat.
- **Livrare.** RAG verifică originalele înainte de semnare și APK-ul semnat înainte de promovare. Publicarea verifică descărcarea completă.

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

Pentru Android, manifestul ediției 0.35.0 consemnează acceptanța nativă la patru locuri, iar rulările păstrate pe host acoperă comportamente JVM precum reluarea sesiunii și starea profilului. [Rezultate Android](docs/rentz/adapters/ATF_Android.md#observed-android-evidence)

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
- [Documentația ediției Rentz Lab 0.35.0](release/0.35.0/README.md)
- [Catalogul edițiilor](release/README.md)
- [Feedback activ](docs/feedback/README.md)

## Prima partidă

Deschide **Partidă nouă**, alege numărul de jucători și dificultatea, apoi selectează un sub-joc când îți vine rândul. **Cum se joacă** explică obiectivele, iar **Continuă partida** redeschide sesiunea salvată. [Reguli și punctaj](docs/rentz/game/ATF_Rules.md)
