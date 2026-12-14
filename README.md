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

- [Download Rentz APK 0.36.6](https://github.com/crististefanita/rentz/releases/download/v0.36.6/RentzLab-0.36.6.apk)
- [Play Rentz online](https://crististefanita.github.io/rentz/)

## Module map

<a id="atf-architecture"></a>

The two clients share the game rules. Each keeps its own session, visible state and saved journal.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: From player command to table and saved journal
    accDescr: Android and Web apply shared rules in separate sessions. Each session updates its table and stores its own game journal.
    COMMAND["Player command"]
    CORE["Game rules"]
    ANDROID["Android session"]
    WEB["Web session"]
    NATIVE["Android table"]
    ANDROID_SAVE["Android save"]
    BROWSER["Browser table"]
    WEB_SAVE["Browser save"]
    COMMAND -->|dispatches| ANDROID
    COMMAND -->|dispatches| WEB
    CORE -->|governs| ANDROID
    CORE -->|governs| WEB
    ANDROID -->|updates| NATIVE
    ANDROID -->|stores| ANDROID_SAVE
    WEB -->|updates| BROWSER
    WEB -->|stores| WEB_SAVE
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
| [Android acceptance tooling](rentz-reference/README.md) | Device transport, UI checks and original evidence. |

`config` declares rule profiles, test collections, and governance policies. `scripts` orchestrates isolated runs, while `artifacts` keeps the current edition catalog. [Configuration and traceability](docs/rentz/game/ATF_Architecture.md#configurație-și-trasabilitate) · [Infrastructure](docs/rentz/delivery/ATF_Infrastructure.md)

<a id="delivery-verification"></a>

## Verification and delivery

Both RAG decisions refer to the same Git revision. The first opens signing and the second opens operator review.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6}}}%%
flowchart LR
    accTitle: Decisions from pinned source to promotion review
    accDescr: Offline checks and native acceptance feed the signing decision. The signed APK supplies the additional evidence for promotion review. A failed gate returns findings to the operator.
    SOURCE["Git revision"]
    EVIDENCE["Offline + native"]
    BUILD{"Signing allowed?"}
    PRODUCT["Signed APK"]
    CHECK{"Review allowed?"}
    REVIEW["Operator review"]
    FIX["Findings"]
    SOURCE -->|pins| EVIDENCE
    EVIDENCE -->|feeds RAG| BUILD
    BUILD -->|admits| PRODUCT
    BUILD -.->|returns| FIX
    PRODUCT -->|feeds RAG| CHECK
    CHECK -->|admits| REVIEW
    CHECK -.->|returns| FIX
```

<details>
<summary><strong>Legend — source, evidence and release decisions</strong></summary>

- **Before signing.** Offline checks and native acceptance qualify the pinned source. The native run uses a separate test APK. [Android qualification sequence](docs/rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente)
- **Before promotion.** The second decision includes the signed build, then an operator decides whether to promote. Publication and download verification follow separately. [Publication and download](docs/rentz/delivery/ATF_Release.md#release-publication-download)
- **Blocked.** Follow the finding to the affected stage and verify its evidence. [Qualification and evidence recovery](docs/rentz/verification/ATF_Qualification.md#recovering-qualification)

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
- [Rentz Lab 0.36.6 edition documentation](artifacts/0.36.6/README.md)
- [Edition catalog](artifacts/README.md)
- [Active feedback](docs/feedback/README.md)

## First game

Open **New game**, choose the number of players and difficulty, then select a sub-game when your turn comes. **How to play** explains the objectives, and **Continue game** reopens the saved session. [Rules and scoring](docs/rentz/game/ATF_Rules.md)
