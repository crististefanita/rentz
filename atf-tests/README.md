# Rentz components and integration

## At a glance

This module connects the ATF to the Rentz rule set. It reads the typed profile, verifies domain boundaries and passes evaluated comparisons to the shared reporting library.

## Flow

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: The verdict precedes publication
    accDescr: The component evaluates the behavior, Test Kit records the comparison and Reporting presents the recorded verdict.
    TEST[Rentz component] -->|evaluates with| KIT[Test Kit]
    KIT -->|records| CHECK[Comparisons and verdict]
    CHECK -->|feeds| PUB[Rentz publisher]
    PUB -->|calls| JAR[Reporting library]
```

<details>
<summary><strong>Legend — The verdict precedes publication</strong></summary>

- Test Kit records the outcome of the comparison that actually ran.
- The publisher maps phases and values to the library API. The reporting library owns rendering.

</details>

## Sources and verification

| Source | Contract |
|---|---|
| [RuleProfiles](src/main/java/atf/rentz/RuleProfiles.java) | Strict YAML parsing and an explicit lab profile identity. |
| [RuleCatalog](src/main/java/atf/rentz/RuleCatalog.java) | Partial values and links to the implementation and eligible JUnit declarations. [Syntax analysis](../docs/rentz/verification/ATF_Qualification.md#legăturile-manifestelor-către-teste) checks the binding before execution. |
| [YamlDocuments](src/main/java/atf/rentz/YamlDocuments.java) | Requires exactly one document and rejects duplicate keys or additional documents. |
| [PolicyInputs](src/main/java/atf/rentz/PolicyInputs.java) | A budget, finite weights and links from tactical rules to code and components. |
| [FamilyAnalysis](src/main/java/atf/rentz/arena/FamilyAnalysis.java) | Aggregates rotations, metrics and costs independently of simulation and I/O. |
| [OfflineArena](src/main/java/atf/rentz/OfflineArena.java) | Full CPU games, paired controls, rotated seats and log selection. |
| [OfflineGameAudit](src/main/java/atf/rentz/OfflineGameAudit.java) | Recalculates transitions, move legality, the winner and the score independently of the policy. |
| [EvaluationRegistry](src/main/java/atf/rentz/EvaluationRegistry.java) | Records exposure atomically and rejects reuse of reserved data. |
| [RentzRuleComponentTest](src/test/java/atf/rentz/RentzRuleComponentTest.java) | Checks profiles, cumulative scoring, no-trump play, blind play and permitted observations. |
| [RentzRulePublication](src/test/java/atf/rentz/RentzRulePublication.java) | Publishes the Test Kit result through Extent. |

The [component launcher](../scripts/run-rentz-components.ps1) runs an isolated copy and retains external XML and HTML. These results cover the modeled Rentz rules. Graphics, expert-level play and equivalence with the reference game each have a separate qualification.

**Android and Web evidence.** Follow the [adapter routes](../docs/rentz/adapters/README.md#adapter-routes) from a source change to its test. The [RAG evidence index](../docs/rentz/adapters/README.md#rag-evidence) identifies the retained selection and artifact for each observation.

## Offline arena

The [arena launcher](tools/run-arena.ps1) reuses the compiled snapshot and classpath from a passing component run. The evaluated source stays pinned to that run. The arena runs on the CPU.

```powershell
.\atf-tests\tools\run-arena.ps1 -ComponentRun $env:RENTZ_COMPONENT_RUN -Protocol $env:RENTZ_ARENA_PROTOCOL -RunRoot $env:RENTZ_ARENA_RUN
```

| Input | Contract |
|---|---|
| `RENTZ_COMPONENT_RUN` | External directory containing `result.json`, source identity and test XML. The compiled snapshot must still exist. |
| `RENTZ_ARENA_PROTOCOL` | JSON protocol declaring the phase, players, distinct seeds, families, candidate, budget and retention. |
| `RENTZ_ARENA_RUN` | New external directory. Reports and games retain the lab profile and evaluated source identity. |

The [learning protocol](../docs/rentz/game/ATF_Learning.md) distinguishes development, admission of fresh data, observed progress and E2E qualification. Component XML, strategic results and the narrative report each describe a different population.

<a id="inițializarea-registrului"></a>

### Initialize the registry

The arena uses the shared registry under the data root. Before the first reserved evaluation, initialize it with the reviewed v1 history, reviewer and review reference.

```powershell
.\atf-tests\tools\run-arena.ps1 -ComponentRun $env:RENTZ_COMPONENT_RUN -ReviewedHistory $env:RENTZ_REVIEWED_HISTORY -Reviewer $env:RENTZ_REVIEWER -ReviewReference $env:RENTZ_REVIEW_REFERENCE
```

For an in-place migration, point to the existing v1 registry. Keep the review reference with the documents that establish previous exposures. [Registry contract](../docs/rentz/game/ATF_Learning.md#identitatea-distribuirii-și-expunerea)

## Offline collections and gates

The [Rentz testing strategy](../docs/rentz/verification/ATF_TestingStrategy.md) defines test levels, ownership and the evidence required to move a check from E2E to component level.

[Consumer qualification](../docs/rentz/verification/ATF_Qualification.md) defines the binary contracts, selections and failure controls. The [collection registry](../config/test-collections.json) selects the stages. The launcher reconciles the executed population with the frozen source.

| Entry point | Scope |
|---|---|
| `run-rentz-components.ps1 -Collection regression` | Standard selection covering all Maven tests, Android JVM components and PowerShell controls. |
| `-Collection quick` | Rules and boundaries, binary adoption and Java governance. Omits the Gradle stage. |
| `-Collection learning` | Policies and the arena mechanism. Evaluation against fresh games requires a separate protocol. |
| `-Collection infrastructure` | Libraries, sources, publication and runtime controls. |
| `-Collection android-jvm` | Coordination and codec through Gradle. Runs without building an APK or using a device. |

Run these commands from the project root in PowerShell 7 with JDK 21, Maven and prepared caches. Android JVM checks also require the Android SDK. The XML inventory identifies the executions behind the narrative HTML, and qualification rejects empty or unmatched selectors, missing XML, empty suites and skipped cases.

For a focused JVM run, use the [selection receipt](../docs/rentz/verification/ATF_TestingGuide.md#focused-selection-receipt). For a registered collection, use the [component evidence contract](../docs/rentz/verification/ATF_Components.md#execuție) to reconcile the XML, original report and run receipt.

## Dependency access

Components and the arena hold an exclusive lease on the shared Maven cache while using it. The launcher refuses concurrent access before execution. It releases the lease on failure so a later bootstrap can safely write JARs.

The [lease component](tools/test-cache-lease.ps1) checks rejection of a concurrent lease and reuse after release without Maven or a device. The arena records every JAR, class and resource observed before and after the JUnit plan. The launcher independently verifies the [runtime attestation](../docs/rentz/verification/ATF_Qualification.md#identitatea-runtime-ului-calificat) on both sides of the command.

## Workspace governance

The [infrastructure inventory](../docs/rentz/delivery/ATF_Infrastructure.md) defines the admitted checkouts, evidence collections and workspaces. Active launchers validate the inventory before execution. Compilation uses an isolated copy with a descriptor under the documented external root.

| Check | Contract |
|---|---|
| [Live check](../scripts/test-infrastructure-governance.ps1) | Reports unregistered directories, invalid descriptors, scripts without roles and recognized TEMP-based producer sources. Cleanup is explicit. |
| [Negative controls](tools/test-workspace-governance.ps1) | Independent cases for source, project, artifact, forbidden family, identity, parser and path boundaries. |

Retain the failing result before cleanup and rerun the same criteria after repair. Historical receipts keep their original roots.

## Local Android acceptance

The [isolated build](../scripts/build-rentz-android.ps1) requires a passing component run, verifies the engine source, runs the Gradle tests and records the APK identity. The [shared UI sanity check](tools/run-shared-ui-sanity.ps1) requires this isolated APK qualification. The [prototype launcher](tools/run-android-sanity.ps1) rejects the new UI contract before issuing device commands.

| Mechanism | Contract |
|---|---|
| [Compiled test adapter](src/test/java/atf/rentz/android/RentzNativeFlow.java) | Keeps the independent decision, audit and publication separate. [CLI components](src/test/java/atf/rentz/android/RentzNativeFlowTest.java) verify processes without ADB. |
| `native-runtime.json` descriptor | Identifies the source, compiled class and explicit classpath from the qualified run. The launcher verifies their hashes before use. |
| [Source governance](src/test/java/atf/rentz/governance/SourceLayoutTest.java) | Checks the [declared inventory](../config/java-source-layout.json) for mixed source sets, active-file coverage, cohesion and import boundaries. |
| [Android protocol](../docs/rentz/adapters/ATF_Android.md) | Defines the scope of a full deal, history and replay. A full game and equivalence with the original application require their own evidence. |

**Android release path.** 3 complete hands, with Rentz first.

`-ConsecutiveSubgames` runs the path within a single game. The report retains frame geometry, history after restart and an independent replay of the log. [Compact profile and release gate](../docs/rentz/delivery/ATF_Release.md#ordinea-calificării-android-curente)
