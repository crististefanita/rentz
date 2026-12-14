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

- [Descarcă Rentz APK 0.36.6](https://github.com/crististefanita/rentz/releases/download/v0.36.6/RentzLab-0.36.6.apk)
- [Joacă Rentz online](https://crististefanita.github.io/rentz/)

## Harta modulelor

<a id="arhitectura-atf"></a>

Cele două interfețe folosesc aceleași reguli. Fiecare își păstrează propria sesiune, starea vizibilă și jurnalul salvat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: De la comanda jucătorului la masă și jurnal
    accDescr: Android și Web aplică regulile comune în sesiuni separate. Fiecare sesiune actualizează masa și păstrează propriul jurnal de joc.
    COMMAND["Comandă jucător"]
    CORE["Reguli de joc"]
    ANDROID["Sesiune Android"]
    WEB["Sesiune Web"]
    NATIVE["Masă Android"]
    ANDROID_SAVE["Salvare Android"]
    BROWSER["Masă Web"]
    WEB_SAVE["Salvare Web"]
    COMMAND -->|trimite| ANDROID
    COMMAND -->|trimite| WEB
    CORE -->|guvernează| ANDROID
    CORE -->|guvernează| WEB
    ANDROID -->|actualizează| NATIVE
    ANDROID -->|salvează| ANDROID_SAVE
    WEB -->|actualizează| BROWSER
    WEB -->|salvează| WEB_SAVE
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
| [Instrumente de acceptanță Android](rentz-reference/README.md) | Transport, verificări UI și dovezi originale. |

`config` declară profilurile de reguli, colecțiile de teste și politicile de guvernanță. `scripts` orchestrează rularea izolată, iar `artifacts` păstrează catalogul ediției. [Configurație și trasabilitate](docs/rentz/game/ATF_Architecture.md#configurație-și-trasabilitate) · [Infrastructură](docs/rentz/delivery/ATF_Infrastructure.md)

<a id="delivery-verification"></a>

## Verificare și livrare

Ambele decizii RAG se raportează la aceeași revizie Git. Prima permite semnarea, iar a doua permite revizuirea de către operator.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: Deciziile de la sursa fixată la revizuirea promovării
    accDescr: Verificările offline și acceptanța nativă susțin decizia de semnare. APK-ul semnat adaugă dovada pentru revizuirea promovării. O poartă blocată întoarce constatările către operator.
    SOURCE["Revizie Git"]
    EVIDENCE["Offline + nativ"]
    BUILD{"Semnare admisă?"}
    PRODUCT["APK semnat"]
    CHECK{"Revizuire admisă?"}
    REVIEW["Revizuire operator"]
    FIX["Constatări"]
    SOURCE -->|fixează| EVIDENCE
    EVIDENCE -->|intră în RAG| BUILD
    BUILD -->|admite| PRODUCT
    BUILD -.->|raportează| FIX
    PRODUCT -->|intră în RAG| CHECK
    CHECK -->|admite| REVIEW
    CHECK -.->|raportează| FIX
```

<details>
<summary><strong>Legendă — sursă, dovezi și decizii de livrare</strong></summary>

- **Înainte de semnare.** Verificările offline și acceptanța nativă califică sursa fixată. Proba nativă folosește un APK de test separat. [Ordinea calificării Android](docs/rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente)
- **Înainte de promovare.** A doua decizie include buildul semnat, apoi operatorul decide promovarea. Publicarea și verificarea descărcării au loc separat. [Publicare și descărcare](docs/rentz/delivery/ATF_Release.md#release-publication-download)
- **Blocaj.** Urmărește constatarea până la etapa afectată și verifică dovada ei. [Calificare și recuperarea dovezilor](docs/rentz/verification/ATF_Qualification.md#recovering-qualification)

</details>

- **Traseul Android de release.** 3 mâini complete, cu Rentz prima.

<a id="android-web-evidence"></a>

| Întrebare | Ghid |
| --- | --- |
| Ce verificări aleg? | [Strategia de testare](docs/rentz/verification/ATF_TestingStrategy.md) · [Cazuri executabile](docs/rentz/verification/ATF_ExecutableTests.md) |
| Cum le rulez? | [Ghidul de testare](docs/rentz/verification/ATF_TestingGuide.md) · [Pregătirea mediului](docs/rentz/delivery/ATF_Infrastructure.md#creare-și-verificare) |
| Unde sunt artefactele originale? | [Indexul dovezilor pentru adaptoare](docs/rentz/adapters/README.md#rag-evidence) · [Citirea dovezilor păstrate](docs/rentz/delivery/ATF_Infrastructure.md#host-evidence-handoff) |
| Cum se califică o ediție? | [Calificarea consumatorului](docs/rentz/verification/ATF_Qualification.md) · [Procesul de livrare](docs/rentz/delivery/ATF_Release.md) |

## Documentație

[Guvernanța comună](docs/governance/Shared_Governance.md) explică mecanismele binare, politica locală și acceptanța nativă originală.

- [Harta documentației Rentz](docs/README.md)
- [Evaluarea offline a jucătorilor AI](docs/rentz/game/ATF_Learning.md)
- [Documentația ediției Rentz Lab 0.36.6](artifacts/0.36.6/README.md)
- [Catalogul edițiilor](artifacts/README.md)
- [Feedback activ](docs/feedback/README.md)

## Prima partidă

Deschide **Partidă nouă**, alege numărul de jucători și dificultatea, apoi selectează un sub-joc când îți vine rândul. **Cum se joacă** explică obiectivele, iar **Continuă partida** redeschide sesiunea salvată. [Reguli și punctaj](docs/rentz/game/ATF_Rules.md)
