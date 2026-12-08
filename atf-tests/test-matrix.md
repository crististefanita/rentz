# Rentz test matrix

## At a glance

Use the matrix to choose a runner for the boundary you changed and find the evidence to read after it runs.

[Test levels](#module-level-matrix) · [Runners and evidence](#runners-and-evidence) · [LangGraph review proposal](#langgraph-review) · [Documentation governance](#documentation-governance)

<a id="module-level-matrix"></a>

## Detailed matrix by module and test level

| Module | Unit | Comp | Int | E2E |
| --- | :---: | :---: | :---: | :---: |
| [game-core](../rentz-lab-app/game-core/README.md) | — | M / G | — | — |
| [atf-tests](README.md) | M | M | M | — |
| [Android](../rentz-lab-app/app/README.md) | — | G | — | A |
| [Web](../atf-ui-browser/README.md) | — | W | W | B |

Comp means component, Int means integration and E2E means end to end. An em dash marks a level with no separate route. See [runners and evidence](#runners-and-evidence) for the codes.

<details>
<summary><strong>What each module verifies</strong></summary>

- **game-core.** Engine rules, legal moves and confirmed scores. Maven and Gradle discover the same component sources.
- **atf-tests.** Isolated checks, rule and adapter contracts, the offline arena, evidence reconciliation and governance.
- **Android.** Session, journal and UI projections on the host. Gestures, geometry, scoring and restart on the installed APK.
- **Web.** Adapter and shared journal on the JVM, compiled engine and adapter through Node, then a journey in a real browser.

</details>


Both `game-core` and the Android app declare build-specific component layers. Host JVM checks are classified by what they exercise, including when a Gradle task is named `testDebugUnitTest`. Web `W` uses the real compiled engine for integration and a controlled environment for component checks. [Testing strategy](../docs/rentz/verification/ATF_TestingStrategy.md) · [Source inventory](../config/java-source-layout.json)

<a id="runners-and-evidence"></a>

## Runners and evidence

| Runner | Evidence |
| --- | --- |
| **M** · [Maven](../pom.xml) | Surefire XML. For a registered collection, read the receipt and Extent report as well. |
| **G** · [Gradle](../rentz-lab-app/settings.gradle) | Gradle XML from `:game-core:test` or `:app:testDebugUnitTest`. The app task needs the Android SDK and runs without a device. |
| **W** · [Web build](../atf-ui-browser/README.md#compilare-și-verificări-locale) | JVM or Node exit code and the cases printed by the selected runner. |
| **A** · [Android](../docs/rentz/adapters/ATF_Android.md) | APK identity, device execution receipt, original captures and comparisons. |
| **B** · [Browser](../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) | Build or page identity, observations and original captures from the browser journey. |

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Choose evidence for the changed boundary
    accDescr: A changed behavior leads to a focused runner. Add a platform run when the risk depends on the real device or browser.
    NEED{"Platform needed?"}
    NEED -->|can isolate| HOST["M / G / W"]
    NEED -->|needs runtime| PLATFORM["A / B"]
```

<details>
<summary><strong>Legend — Choose evidence for the changed boundary</strong></summary>

- For deterministic outcomes, start with the narrowest executor that can observe the effect. For touch, actual rendering or restart, use the corresponding platform.
- A focused result covers the selected cases. A release draws on its full set of qualification gates.

</details>

Find exact method selectors in the [executable test map](../docs/rentz/verification/ATF_ExecutableTests.md). Use the [collection registry](../config/test-collections.json) for `regression` or `infrastructure` and the [qualification guide](../docs/rentz/verification/ATF_Qualification.md) to interpret the receipts.

<a id="langgraph-review"></a>

## Proposed LangGraph evidence review

The proposed advisory flow starts after a failed or interrupted run. PowerShell owns execution and RAG owns the qualification decision. [Recovery contract](../docs/rentz/verification/ATF_Qualification.md#langgraph-evidence-review)

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: From a run to a recommendation
    accDescr: The proposed review connects a run with the evidence it can verify and records a recommendation for the operator.
    RUN["Run"] -->|links| EVIDENCE["Evidence"]
    EVIDENCE -->|supports| ACTION["Next step"]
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
| [Source layers](src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) | Each executable JVM class declares one layer allowed by its build. Compare the inventory before changing a marker in the matrix. |
| [Documented selectors](src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) | The executable map identifies real JUnit methods and selects the positive case and its negative counterpart. |
| [Native claims](src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) | The documented release path agrees with the configured hand count and first contract. |
| [Documentation validators](../config/documentation-validators.json) | Read the registered checks for structure, prose, diagrams, links and artifact paths. |
| [Edition parity](tools/documentation-editions.mjs) | Compare both Git revisions for guide inventory, heading levels, commands, link destinations and Mermaid topology. Review translations and table cells together. |

When a row changes, verify its owner and runnable selector, state the expected observation and link to the original evidence. Keep one question per diagram, accessible titles and descriptions, and a collapsible legend immediately below each diagram. Use stable relative links and run the offline documentation checks. [Documentation standard](../docs/rentz/verification/ATF_Documentation.md)
