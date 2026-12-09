# Rentz Lab

## At a glance

Rentz Lab is an Android and browser card game with eight Rentz sub-games and offline AI opponents. Both clients use the same Java engine for game state, legal moves, and scoring; player profiles and saved games stay local to each device.

The ATF verifies the game engine and its platform adapters in separate layers: offline component suites cover rules, scoring, and shared presentation contracts, while Android and browser acceptance cover platform-dependent behavior. Shared game logic does not imply identical rendering, so each interface is qualified against its own display and input behavior.

[Test matrix](docs/rentz/verification/ATF_TestMatrix.md) · [Verification and delivery](#delivery-verification) · [Documentation map](docs/README.md)

## Technology stack — execution, reporting, and verification

<details>
<summary><strong>Technologies and canonical sources</strong></summary>

| Technology | Role and sources |
| --- | --- |
| JDK 21 · Java 17 targets | Maven and ATF run on JDK 21; the Rentz engine and Android app compile for Java 17. <br> [Maven reactor](pom.xml) · [Engine build](rentz-lab-app/game-core/build.gradle) · [Android build](rentz-lab-app/app/build.gradle) |
| Maven · Gradle 9.6.1 | Maven runs the engine and ATF collections; the Gradle wrapper builds the APK and Android JVM components. <br> [Maven reactor](pom.xml) · [Gradle wrapper](rentz-lab-app/gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin 9.5.0 · Android SDK 36 | Builds the native app and JVM tests for Android adapters. <br> [Android build](rentz-lab-app/build.gradle) · [App module](rentz-lab-app/app/build.gradle) |
| TeaVM 0.15.0 | Compiles the Java adapter for the static browser edition. <br> [TeaVM dependencies](atf-ui-browser/pages/teavm-dependencies.xml) · [Browser adapter](atf-ui-browser/README.md) |
| JUnit Jupiter 5.11.0 · JUnit 4.13.2 | Jupiter covers the engine and Maven ATF; Android app JVM tests use JUnit 4. <br> [Maven versions](pom.xml) · [Engine](rentz-lab-app/game-core/build.gradle) · [App](rentz-lab-app/app/build.gradle) |
| ATF Reporting 1.0.0-j27 · ExtentReports 5.1.2 | Publishes auditable HTML reports for selected collections; individual unit tests are not automatically presented as Extent reports. <br> [Reporting contract](lib/README.Reporting.md) · [Library POM](lib/atf-reporting-1.0.0-j27.pom) |
| PowerShell 7 | Coordinates isolated collections, infrastructure qualification, and the release RAG. <br> [Component runner](scripts/run-rentz-components.ps1) · [Release RAG runner](scripts/run-release-rag.ps1) · [Infrastructure](docs/rentz/delivery/ATF_Infrastructure.md) |

These values summarize the current build declarations. The linked POMs, Gradle files, and manifests remain the sources of truth.

</details>

<a name="jocul"></a>

## The game

- [Download Rentz APK 0.36.0](https://github.com/crististefanita/rentz/releases/download/v0.36.0/RentzLab-0.36.0.apk)
- [Play Rentz online](https://crististefanita.github.io/rentz/)

## Module map

<a id="atf-architecture"></a>

The two clients share the game rules. Each keeps its own session, visible state and saved journal.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: From player command to table and saved journal
    accDescr: Android and Web apply shared rules in separate sessions. Each publishes its view and keeps a local journal.
    COMMAND["Player command"]
    CORE["Game rules"]
    ANDROID["Android session"]
    WEB["Web session"]
    NATIVE["Screen and save"]
    BROWSER["Page and save"]
    COMMAND -->|dispatches| ANDROID
    COMMAND -->|dispatches| WEB
    CORE -->|governs| ANDROID
    CORE -->|governs| WEB
    ANDROID -->|publishes| NATIVE
    WEB -->|publishes| BROWSER
```

<details>
<summary><strong>Legend — commands, display and saved state</strong></summary>

- **Shared rules.** The engine owns legal moves and scoring. AI policies receive the acting player's observation.
- **Android.** The controller applies commands, commits accepted changes and exposes the session to the native presentation. The repository owns the journal used after reopening. [Session controller](rentz-lab-app/app/src/main/java/ro/rentzlab/app/lifecycle/SessionController.java)
- **Web.** The worker responds with the visible state and a checkpoint. The page stores the checkpoint in `localStorage` and restores it after reload. [Pages entry point](atf-ui-browser/pages/src/main/java/ro/cardtable/browser/RentzPage.java)

</details>

| Area | Contract and entry point |
|---|---|
| [Engine](rentz-lab-app/game-core/README.md) | Java module in Maven and Gradle. Rules, AI policies, and domain tests. |
| [Android](rentz-lab-app/app/README.md) | Gradle module. Session, persistence, table, scores, and achievements. |
| [Web](atf-ui-browser/README.md) | Projects the Rentz session into the shared shell, with local state and visible move playback. |
| [Verification](atf-tests/README.md) | Maven module. Rentz scenarios, offline evaluation, governance, and acceptance adapters. |
| [ATF libraries](lib/README.md) | Binary Core, Reporting, Console, Mock, Test Kit and Governance pairs, with local provenance checks. |
| [UI library](rentz-lab-app/ui-library/README.md) | Local Maven repository used by Gradle for product dependencies. |
| [Reference app](rentz-reference/README.md) | Observation of the original app and provenance of the rules. |

`config` declares rule profiles, test collections, and governance policies. `scripts` orchestrates isolated runs, while `release` keeps the current edition catalog. [Configuration and traceability](docs/rentz/game/ATF_Architecture.md#configurație-și-trasabilitate) · [Infrastructure](docs/rentz/delivery/ATF_Infrastructure.md)

<a id="delivery-verification"></a>

## Verification and delivery

The Git revision pins the source for offline regression, native qualification and the signed product. Two RAG checks qualify signing and operator review.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: From pinned source to verified release
    accDescr: Offline and native evidence qualify signing. RAG checks the signed APK before operator review, and publication verifies the download.
    SOURCE["Git revision"]
    EVIDENCE["JVM + native"]
    PRODUCT["Signed APK"]
    REVIEW["Operator review"]
    RELEASE["Verified release"]
    SOURCE -->|pins| EVIDENCE
    EVIDENCE -->|RAG admits| PRODUCT
    PRODUCT -->|RAG admits| REVIEW
    REVIEW -->|approves| RELEASE
```

<details>
<summary><strong>Legend — source, evidence and release decisions</strong></summary>

- **Regression.** The original XML, Extent report and receipt identify the tested inputs and the executed selection.
- **Native acceptance.** The UI-sanity package exercises three complete hands, starting with Rentz, with display and resumption evidence. The signed product has a separate package identity and digest.
- **RAG.** `readyForProductBuild` admits signing and `readyForMainPromotionReview` admits operator review once the signed build proof is present. [Android qualification sequence](docs/rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente)
- **Recovery.** If either RAG check requests more evidence, return to the affected stage and verify its original output.
- **Publication.** An operator approves promotion. Publication records its own download evidence.

</details>

- **Android release path.** 3 complete hands, with Rentz first.

<a id="android-web-evidence"></a>

| Question | Guide |
| --- | --- |
| Which checks should run? | [Test strategy](docs/rentz/verification/ATF_TestingStrategy.md) · [Executable cases](docs/rentz/verification/ATF_ExecutableTests.md) |
| How do I run them? | [Testing guide](docs/rentz/verification/ATF_TestingGuide.md) · [Environment setup](docs/rentz/delivery/ATF_Infrastructure.md#creare-și-verificare) |
| Where are the original artifacts? | [Adapter evidence index](docs/rentz/adapters/README.md#rag-evidence) · [Reading retained evidence](docs/rentz/delivery/ATF_Infrastructure.md#host-evidence-handoff) |
| How is an edition qualified? | [Consumer qualification](docs/rentz/verification/ATF_Qualification.md) · [Release process](docs/rentz/delivery/ATF_Release.md) |

## Documentation

[Shared governance](docs/governance/Shared_Governance.md) explains the binary mechanisms, local policy and original native acceptance.

- [Rentz documentation map](docs/README.md)
- [Offline evaluation of AI players](docs/rentz/game/ATF_Learning.md)
- [Rentz Lab 0.36.0 edition documentation](release/0.36.0/README.md)
- [Edition catalog](release/README.md)
- [Active feedback](docs/feedback/README.md)

## First game

Open **New game**, choose the number of players and difficulty, then select a sub-game when your turn comes. **How to play** explains the objectives, and **Continue game** reopens the saved session. [Rules and scoring](docs/rentz/game/ATF_Rules.md)
