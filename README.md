# Rentz Lab

## At a glance

Rentz Lab is an Android and browser card game with eight Rentz sub-games and offline AI opponents. Both clients use the same Java engine for game state, legal moves, and scoring; player profiles and saved games stay local to each device.

The ATF verifies the game engine and its platform adapters in separate layers: offline component suites cover rules, scoring, and shared presentation contracts, while Android and browser acceptance cover platform-dependent behavior. Shared game logic does not imply identical rendering, so each interface is qualified against its own display and input behavior.

## Technology stack — execution, reporting, and verification

<details>
<summary><strong>Technologies and canonical sources</strong></summary>

| Technology | Role in Rentz | Canonical source |
|---|---|---|
| JDK 21 · Java 17 targets | Maven and ATF run on JDK 21; the Rentz engine and Android app compile for Java 17. | [Maven reactor](pom.xml) · [Engine build](rentz-lab-app/game-core/build.gradle) · [Android build](rentz-lab-app/app/build.gradle) |
| Maven · Gradle 9.6.1 | Maven runs the engine and ATF collections; the Gradle wrapper builds the APK and Android JVM components. | [Maven reactor](pom.xml) · [Gradle wrapper](rentz-lab-app/gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin 9.5.0 · Android SDK 36 | Builds the native app and JVM tests for Android adapters. | [Android build](rentz-lab-app/build.gradle) · [App module](rentz-lab-app/app/build.gradle) |
| TeaVM 0.15.0 | Compiles the Java adapter for the static browser edition. | [TeaVM dependencies](atf-ui-browser/pages/teavm-dependencies.xml) · [Browser adapter](atf-ui-browser/README.md) |
| JUnit Jupiter 5.11.0 · JUnit 4.13.2 | Jupiter covers the engine and Maven ATF; Android app JVM tests use JUnit 4. | [Maven versions](pom.xml) · [Engine](rentz-lab-app/game-core/build.gradle) · [App](rentz-lab-app/app/build.gradle) |
| ATF Reporting 1.0.0-j27 · ExtentReports 5.1.2 | Publishes auditable HTML reports for selected collections; individual unit tests are not automatically presented as Extent reports. | [Reporting contract](lib/README.Reporting.md) · [Library POM](lib/atf-reporting-1.0.0-j27.pom) |
| PowerShell 7 | Coordinates isolated collections, infrastructure qualification, and the release RAG. | [Component runner](scripts/run-rentz-components.ps1) · [Release RAG runner](scripts/run-release-rag.ps1) · [Infrastructure](docs/rentz/delivery/ATF_Infrastructure.md) |

These values summarize the current build declarations. The linked POMs, Gradle files, and manifests remain the sources of truth.

</details>

<a name="jocul"></a>

## The game

- [Download Rentz APK 0.35.0](https://github.com/crististefanita/rentz/releases/download/v0.35.0/RentzLab-0.35.0.apk)
- [Play Rentz online](https://crististefanita.github.io/rentz/)

## ATF architecture

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Application and test dependencies
    accDescr: Android and Web share the Rentz engine. Each uses its own renderer. ATF verifies the engine and both adapters.
    APP["Android app"] -->|calls| CORE["Rentz engine"]
    APP -->|integrates| UI["UI library"]
    WEB["Browser adapter"] -->|calls the same session| CORE
    WEB -->|renders through| SHELL["Shared Card Table Browser"]
    ATF["atf-tests"] -->|verifies| CORE
    ATF -->|observes| APP
    ATF -->|verifies| WEB
    ATF -->|consumes| LIB["ATF libraries"]
```

<details>
<summary><strong>Legend — Application and test dependencies</strong></summary>

- **Android app.** Translates user commands and manages the session and profile. The shared UI library supplies visual components.
- **Browser adapter.** Connects the page to the same Java session, projects public information only, and keeps the profile in the browser's local storage.
- **Shared Card Table Browser.** Provides the adaptive shell, dialogs, and controls reused by the adapter.
- **Rentz engine.** Owns state, legal moves, and scoring. AI policies receive only the observation allowed to the player.
- **atf-tests** runs engine scenarios and observes the app through native Android controls. Test Kit evaluates independent expectations, and Reporting records outcomes.

</details>

| Area | Contract and entry point |
|---|---|
| [Engine · `rentz-lab-app/game-core`](rentz-lab-app/game-core/README.md) | Java module in Maven and Gradle. Rules, AI policies, and domain tests. |
| [App · `rentz-lab-app/app`](rentz-lab-app/app/README.md) | Gradle module. Session, persistence, table, scores, and achievements. |
| [Browser adapter · `atf-ui-browser`](atf-ui-browser/README.md) | Projects the Rentz session into the shared shell, with local state and visible move playback. |
| [Verification · `atf-tests`](atf-tests/README.md) | Maven module. Rentz scenarios, offline evaluation, governance, and acceptance adapters. |
| [ATF libraries · `lib`](lib/README.md) | Binary Core, Reporting, Console, Mock, Test Kit and Governance pairs, with local provenance checks. |
| [UI library · `rentz-lab-app/ui-library`](rentz-lab-app/ui-library/README.md) | Local Maven repository used by Gradle for product dependencies. |
| [Reference app](rentz-reference/README.md) | Observation of the original app and provenance of the rules. |

`config` declares rule profiles, test collections, and governance policies. `scripts` orchestrates isolated runs, while `release` keeps the current edition catalog. [Configuration and traceability](docs/rentz/game/ATF_Architecture.md#configurație-și-trasabilitate) · [Infrastructure](docs/rentz/delivery/ATF_Infrastructure.md)

## Verification and delivery

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: From source to delivery
    accDescr: Offline regression qualifies the source. Native Android runs the test APK before product signing. Publication verifies the download.
    SRC["Pinned source"] -->|feeds| COMP["Offline regression"]
    COMP -->|admits| AND["Native · test APK"]
    AND -->|RAG prebuild| BIN["Signed APK"]
    BIN -->|RAG promotion| REL["Publish and verify"]
```

<details>
<summary><strong>Legend — From source to delivery</strong></summary>

- **Offline regression.** Maven and Android JVM verify rules, presentation and persistence. The run ties the receipts and Extent report to the pinned source.
- **Native · test APK.** Android verifies gameplay, resume and display using the isolated variant. Its build and native evidence carry the same source identity and a separate binary hash.
- **Signed APK.** RAG checks native evidence before signing and the signed APK before promotion. Publication verifies that the complete download matches the qualified artifact.

</details>

Maven regression and Android JVM checks run from the project root in PowerShell 7 with JDK 21 and the prepared environment. Each run keeps its evidence in a dedicated workspace. [Environment setup](docs/rentz/delivery/ATF_Infrastructure.md#creare-și-verificare)

```powershell
.\scripts\run-rentz-components.ps1
```

- **Components and governance.** Rules, scoring, edge cases, suite selection, and evidence integrity. [Test strategy](docs/rentz/verification/ATF_TestingStrategy.md) · [Executable test map](docs/rentz/verification/ATF_ExecutableTests.md) · [Consumer qualification](docs/rentz/verification/ATF_Qualification.md)
- **Android release path.** 3 complete hands, with Rentz first.
- **Delivery.** Qualification checks session resume, and the download is verified after publication. [Release process](docs/rentz/delivery/ATF_Release.md)

<a id="host-only-verification"></a>
### Host-only verification

The 8 December 2026 run used commit `e36f6c3`. Original logs, XML and SHA-256 digests are indexed in `validation/rentz-offline-20261208-e36f6c3/rag-intake.json` under the external evidence store.

| Selection | Observed result |
| --- | --- |
| Maven | 640/640 recorded cases passed. 69/69 suites passed all reported cases across the initial and recovery runs. |
| Gradle (Android JVM + game-core) | PASS · 338 tests passed |
| Web components | PASS · 10173 component checks · 51 viewport contract checks |
| Static Web build | PASS · 927 Pages component checks · 875 compiled engine checks |
| PowerShell controls | 6/6 other selections passed. Discovery recheck passed 34/34 controls after the earlier parser timeouts. |
| Published APK catalog | PASS · 4 tests passed in an isolated snapshot using the published APK and checksum, verified by digest. |
| Documentation parity | PASS · 40 guides and four comparator tests |

The evidence supports a future RAG review. Native acceptance and release qualification are outside this run. The release launcher requires a registered ATF checkout. [Qualification guide](docs/rentz/verification/ATF_Qualification.md#recovering-qualification)

[Reading the host evidence](docs/rentz/delivery/ATF_Infrastructure.md#host-evidence-handoff)

## Documentation

[Shared governance](docs/governance/Shared_Governance.md) explains the binary mechanisms, local policy and original native acceptance.

- [Rentz documentation map](docs/README.md)
- [Offline evaluation of AI players](docs/rentz/game/ATF_Learning.md)
- [Rentz Lab 0.35.0 edition documentation](release/0.35.0/README.md)
- [Edition catalog](release/README.md)
- [Active feedback](docs/feedback/README.md)

## First game

Open **New game**, choose the number of players and difficulty, then select a sub-game when your turn comes. **How to play** explains the objectives, and **Continue game** reopens the saved session. [Rules and scoring](docs/rentz/game/ATF_Rules.md)
