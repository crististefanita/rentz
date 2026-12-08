# Rentz Lab

## Pe scurt

Rentz Lab este un joc de cărți pentru Android și browser, cu opt sub-jocuri și adversari AI. Cele două interfețe folosesc același motor pentru reguli, mutări legale și scor; profilul și reluarea rămân locale pe dispozitiv.

Proiectul Rentz modelează regulile jocului în Java și verifică motorul folosit de aplicația Android și de adaptorul browser. Verificările offline acoperă regulile, scorul și prezentarea; acceptanțele native verifică numai comportamentele care depind de platformă. Cele două interfețe împart regulile și proiecțiile de domeniu, dar randarea, gesturile și fonturile se califică separat pe fiecare platformă.

## Stack tehnologic — execuție, raportare și verificare

<details>
<summary><strong>Tehnologii și surse canonice</strong></summary>

| Tehnologie | Rol în Rentz | Sursa canonică |
|---|---|---|
| JDK 21 · ținte Java 17 | Maven și ATF rulează pe JDK 21; motorul Rentz și aplicația Android compilează cu ținta Java 17. | [Reactor Maven](pom.xml) · [Build-ul motorului](rentz-lab-app/game-core/build.gradle) · [Build Android](rentz-lab-app/app/build.gradle) |
| Maven · Gradle 9.6.1 | Maven rulează motorul și colecțiile ATF; wrapper-ul Gradle construiește APK-ul și componentele JVM Android. | [Reactor Maven](pom.xml) · [Wrapper Gradle](rentz-lab-app/gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin 9.5.0 · Android SDK 36 | Construiește aplicația nativă și testele JVM ale adaptoarelor Android. | [Build Android](rentz-lab-app/build.gradle) · [Aplicație](rentz-lab-app/app/build.gradle) |
| TeaVM 0.15.0 | Compilează adaptarea Java pentru ediția statică din browser. | [Dependențe TeaVM](atf-ui-browser/pages/teavm-dependencies.xml) · [Adaptorul WEB](atf-ui-browser/README.md) |
| JUnit Jupiter 5.11.0 · JUnit 4.13.2 | Jupiter acoperă motorul și ATF-ul Maven; testele JVM ale aplicației Android folosesc JUnit 4. | [Versiuni Maven](pom.xml) · [Motor](rentz-lab-app/game-core/build.gradle) · [Aplicație](rentz-lab-app/app/build.gradle) |
| ATF Reporting 1.0.0-j27 · ExtentReports 5.1.2 | Publică rapoarte HTML auditabile pentru colecțiile selectate; testele unitare individuale nu sunt prezentate automat ca rapoarte Extent. | [Contractul Reporting](lib/README.Reporting.md) · [POM-ul bibliotecii](lib/atf-reporting-1.0.0-j27.pom) |
| PowerShell 7 | Coordonează colecțiile izolate, calificarea infrastructurii și RAG-ul de release. | [Runner componente](scripts/run-rentz-components.ps1) · [Runner RAG](scripts/run-release-rag.ps1) · [Infrastructură](docs/rentz/delivery/ATF_Infrastructure.md) |

Valorile rezumă declarațiile actuale de build. POM-urile, fișierele Gradle și manifestele legate mai sus rămân sursele de adevăr.

</details>

<a name="jocul"></a>

## Jocul

- [Descarcă Rentz APK 0.35.0](https://github.com/crististefanita/rentz/releases/download/v0.35.0/RentzLab-0.35.0.apk)
- [Joacă Rentz online](https://crististefanita.github.io/rentz/)

## Arhitectura ATF

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Dependențele aplicației și ale testelor
    accDescr: Android și Web folosesc același motor Rentz. Fiecare are propriul renderer. ATF verifică motorul și ambele adaptoare.
    APP["Aplicație Android"] -->|apelează| CORE["Motor Rentz"]
    APP -->|integrează| UI["Bibliotecă UI"]
    WEB["Adaptor browser"] -->|apelează aceeași sesiune| CORE
    WEB -->|randează prin| SHELL["Card Table Browser comun"]
    ATF["atf-tests"] -->|verifică| CORE
    ATF -->|observă| APP
    ATF -->|verifică| WEB
    ATF -->|consumă| LIB["Biblioteci ATF"]
```

<details>
<summary><strong>Legendă — Dependențele aplicației și ale testelor</strong></summary>

- **Aplicație Android.** Traduce comenzile utilizatorului și gestionează sesiunea și profilul. Biblioteca UI comună furnizează componentele vizuale.
- **Adaptor browser.** Conectează pagina locală la aceeași sesiune Java, proiectează numai informația publică și păstrează profilul în stocarea locală a browserului.
- **Card Table Browser comun.** Oferă shell-ul adaptiv, dialogurile și controalele reutilizate de adaptor.
- **Motor Rentz.** Deține starea, mutările legale și scorul. Politicile AI primesc observația permisă jucătorului.
- **atf-tests** rulează scenarii pe motor și observă aplicația prin controalele Android native. Test Kit verifică rezultate așteptate independente, iar Reporting înregistrează rezultatele observate.

</details>

| Zonă | Contract și punct de intrare |
|---|---|
| [Motor · `rentz-lab-app/game-core`](rentz-lab-app/game-core/README.md) | Modul Java în Maven și Gradle. Reguli, politici AI și teste de domeniu. |
| [Aplicație · `rentz-lab-app/app`](rentz-lab-app/app/README.md) | Modul Gradle. Sesiune, persistență, masă, scor și realizări. |
| [Adaptor browser · `atf-ui-browser`](atf-ui-browser/README.md) | Proiectează sesiunea Rentz în shell-ul comun, cu stare locală și playback vizibil al mutărilor. |
| [Verificare · `atf-tests`](atf-tests/README.md) | Modul Maven. Scenarii Rentz, evaluare offline, guvernanță și adaptoare de acceptanță. |
| [Biblioteci ATF · `lib`](lib/README.md) | Perechi JAR/POM pentru Core, Reporting, Console, Mock, Test Kit și Governance, cu verificări de proveniență. |
| [Bibliotecă UI · `rentz-lab-app/ui-library`](rentz-lab-app/ui-library/README.md) | Repository Maven local folosit de Gradle pentru dependențele de produs. |
| [Aplicația de referință](rentz-reference/README.md) | Observarea aplicației originale și proveniența regulilor. |

`config` declară profilurile de reguli, colecțiile de teste și politicile de guvernanță. `scripts` orchestrează rularea izolată, iar `release` păstrează catalogul ediției. [Configurație și trasabilitate](docs/rentz/game/ATF_Architecture.md#configurație-și-trasabilitate) · [Infrastructură](docs/rentz/delivery/ATF_Infrastructure.md)

## Verificare și livrare

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: De la sursă la livrare
    accDescr: Regresia offline califică sursa. Android rulează APK-ul de test înainte de semnarea produsului. Publicarea verifică descărcarea.
    SRC["Sursă fixată"] -->|alimentează| COMP["Regresie offline"]
    COMP -->|admite| AND["Nativ · APK de test"]
    AND -->|RAG înainte de build| BIN["APK semnat"]
    BIN -->|RAG pentru promovare| REL["Publicare și verificare"]
```

<details>
<summary><strong>Legendă — De la sursă la livrare</strong></summary>

- **Regresie offline.** Maven și Android JVM verifică regulile, prezentarea și persistența. Rularea leagă receipt-urile și raportul Extent de sursa fixată.
- **Nativ · APK de test.** Android verifică jocul, reluarea și afișarea în varianta izolată. Buildul și probele native au aceeași sursă și o amprentă binară distinctă.
- **APK semnat.** RAG verifică probele native înaintea semnării și APK-ul semnat înaintea promovării. Publicarea verifică dacă descărcarea completă corespunde artefactului calificat.

</details>

Regresia Maven și Android JVM pornește din rădăcina proiectului, în PowerShell 7 cu JDK 21 și mediul pregătit. Rularea își păstrează dovezile într-un spațiu de lucru dedicat. [Pregătirea mediului](docs/rentz/delivery/ATF_Infrastructure.md#creare-și-verificare)

```powershell
.\scripts\run-rentz-components.ps1
```

- **Componente și guvernanță.** Reguli, scor, cazuri de frontieră, selecția suitelor și integritatea dovezilor. [Strategia de testare](docs/rentz/verification/ATF_TestingStrategy.md) · [Harta testelor executabile](docs/rentz/verification/ATF_ExecutableTests.md) · [Calificarea consumatorului](docs/rentz/verification/ATF_Qualification.md)
- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.
- **Livrare.** Calificarea verifică reluarea sesiunii, iar după publicare se verifică descărcarea. [Procesul de release](docs/rentz/delivery/ATF_Release.md)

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
