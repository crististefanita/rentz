# Rentz test matrix

## At a glance

Use the matrix to choose a runner for the boundary you changed and find the evidence to read after it runs.

[Test levels](#module-level-matrix) · [Runners and evidence](#runners-and-evidence) · [LangGraph](#langgraph-review) · [Documentation governance](#documentation-governance)

<a id="module-level-matrix"></a>

## Detailed matrix by module and test level

| Module | U | C | I | E2E |
| --- | :---: | :---: | :---: | :---: |
| [game-core](../../../rentz-lab-app/game-core/README.md) | M / G | M / G | — | — |
| [atf-tests](../../../atf-tests/README.md) | M | M | M | — |
| [Android](../../../rentz-lab-app/app/README.md) | — | G | — | A |
| [Web](../../../atf-ui-browser/README.md) | — | W | W | B |

U means unit, C component, I integration and E2E end to end. An em dash marks a level with no separate route. See [runners and evidence](#runners-and-evidence) for the codes.

<details>
<summary><strong>What each module verifies</strong></summary>

- **game-core.** Unit tests check scoring profiles, deal seeds, settlement breakdowns and public-ledger restoration in isolation. Components exercise moves, legal transitions and confirmed scores. Maven and Gradle discover both test layers.
- **atf-tests.** Isolated checks, rule and adapter contracts, the offline arena, evidence reconciliation and governance.
- **Android.** Session, journal and UI projections on the host. Gestures, geometry, scoring and restart on the installed APK.
- **Web.** Adapter and shared journal on the JVM, compiled engine and adapter through Node, then a journey in a real browser.

</details>


`game-core` declares unit and component layers, and the Android app declares a component layer. Host JVM checks are classified by what they exercise, including when a Gradle task is named `testDebugUnitTest`. Web `W` uses the real compiled engine for integration and a controlled environment for component checks. [Testing strategy](ATF_TestingStrategy.md) · [Source inventory](../../../config/java-source-layout.json)

<a id="runners-and-evidence"></a>

## Runners and evidence

| Runner | Evidence |
| --- | --- |
| **M** · [Maven](../../../pom.xml) | Surefire XML. For a registered collection, read the receipt and Extent report as well. |
| **G** · [Gradle](../../../rentz-lab-app/settings.gradle) | JVM XML from the engine or application. The app task uses the Android SDK on the host. |
| **W** · [Web build](../../../atf-ui-browser/README.md#compilare-și-verificări-locale) | JVM or Node exit code and the cases printed by the selected runner. |
| **A** · [Android](../adapters/ATF_Android.md) | APK identity, device execution receipt, original captures and comparisons. |
| **B** · [Browser](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) | Build or page identity, observations and original captures from the browser journey. |

Gradle tasks are `:game-core:test` for the engine and `:app:testDebugUnitTest` for the app. [Quick CI impact and receipts](ATF_Qualification.md#quick-jvm-impact)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Choose a runner by what it can observe
    accDescr: Select a focused host, Android or browser check based on the changed boundary. Retain the identity and original observations from each selected runner.
    CHANGE["Changed behavior"]
    NEED{"Which boundary can observe it?"}
    HOST["Host runners · M / G / W"]
    ANDROID["Installed Android · A"]
    WEB["Browser journey · B"]
    PROOF["Run identity and original evidence"]
    CHANGE -->|identifies boundary| NEED
    NEED -->|isolates behavior| HOST
    NEED -->|requires device| ANDROID
    NEED -->|requires browser| WEB
    HOST -->|retains result| PROOF
    ANDROID -->|retains native capture| PROOF
    WEB -->|retains observations| PROOF
```

<details>
<summary><strong>Legend — Choose evidence for the changed boundary</strong></summary>

- For deterministic outcomes, start with the narrowest executor that can observe the effect. For touch, actual rendering or restart, use the corresponding platform.
- A focused result covers the selected cases. A release draws on its full set of qualification gates.

</details>

Find exact method selectors in the [executable test map](ATF_ExecutableTests.md). Use the [collection registry](../../../config/test-collections.json) for `regression` or `infrastructure` and the [qualification guide](ATF_Qualification.md) to interpret the receipts.

<a id="langgraph-review"></a>

## LangGraph evidence review pilot

The pilot checks the signed Gradle receipt and its original XML after RAG qualifies the build. Its checkpoint records the candidate and the files that matched, were missing or differed. [Run and resume the pilot](ATF_Qualification.md#langgraph-evidence-review)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
stateDiagram-v2
    direction LR
    accTitle: Proposed review of matching, missing or different originals
    accDescr: The proposed review pins the final receipt. It pauses for missing originals, blocks on a digest mismatch and presents verified evidence to the operator.
    state "Final receipt" as RECEIPT
    state "Check digests" as CHECK
    state "Ask for missing original" as WAIT
    state "Record mismatch" as BLOCK
    state "Propose a next step" as ADVICE
    state "Operator decision" as OPERATOR
    RECEIPT --> CHECK: pins run identity
    CHECK --> WAIT: original missing
    WAIT --> CHECK: same run
    CHECK --> BLOCK: digest differs
    CHECK --> ADVICE: originals match
    ADVICE --> OPERATOR: records decision
```

<details>
<summary><strong>Legend — From a run to a recommendation</strong></summary>

- **Run.** Start from the commit, collection and run ID.
- **Evidence.** Record the original files that are present and their digests.
- **Next step.** The operator can inspect logs, locate originals or consult RAG with matching evidence.

</details>

<a id="documentation-governance"></a>

## Documentation governance

| Control | What to verify |
| --- | --- |
| [Source layers](../../../atf-tests/src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) | Each executable JVM class declares one layer allowed by its build. Compare the inventory before changing a marker in the matrix. |
| [Documented selectors](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) | The executable map identifies real JUnit methods and selects the positive case and its negative counterpart. |
| [Native claims](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) | The documented release path agrees with the configured hand count and first contract. |
| [Documentation validators](../../../config/documentation-validators.json) | Read the registered checks for structure, prose, diagrams, links and artifact paths. |
| [Edition parity](../../../atf-tests/tools/documentation-editions.mjs) | Compare both Git revisions for guide inventory, heading levels, commands, link destinations and Mermaid topology. Review translations and table cells together. |

When a row changes, verify its owner and runnable selector, state the expected observation and link to the original evidence. Keep one question per diagram, accessible titles and descriptions, and a collapsible legend immediately below each diagram. Use stable relative links and run the offline documentation checks. [Documentation standard](ATF_Documentation.md)
