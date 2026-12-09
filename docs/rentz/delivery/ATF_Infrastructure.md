# Infrastructure inventory and workspaces

## At a glance

Start from the registered checkout and its allocated run directory. The inventory connects the workspace, its purpose and the evidence it produces. Use [retention](ATF_Retention.md) after execution or retirement.

## Contract

The [infrastructure register](../../../config/infrastructure-workspaces.json) declares checkouts, source roots, external collections and workspace types. Each workspace needs a verifiable identity, owner and purpose.

Launch the infrastructure tools from PowerShell 7.

| Area | Role and boundary |
|---|---|
| Checkout group | Holds the ATF projects declared in the register. Staging and results belong outside it. |
| Rentz source | Declared modules, configuration, documentation and scripts. |
| External data store | `rentz_back/.imp` next to the checkout group. Git identifies the primary checkout so all worktrees resolve the same root. `RENTZ_DATA_ROOT` selects that root or a descendant. |
| `distribution` | Published artifacts and download receipts. This directory holds delivered files. |
| `infrastructure/workspaces` | Build copies and fixtures with an `.atf-workspace.json` descriptor that must match the directory identity. |
| `.atf-signing` in the primary checkout | Persistent Rentz signing key and DPAPI credential. The directory uses private ACLs, is ignored by Git and is retained during build cleanup. |
| `infrastructure/cache` | Reusable dependencies, separate from source and test results. |
| `infrastructure/governance` | Immutable governance results, including the negative proof before cleanup. |
| `validation` | External preflight evidence, documentation checks and audit fixtures retained for review. |

<a id="creare-și-verificare"></a>

## Allocation and checks

Git fixes the common root before allocation. Once the physical path is checked, the destination type determines which registry and descriptor apply.

```mermaid
flowchart LR
    accTitle: Admitting a workspace or artifact destination
    accDescr: The primary checkout fixes the data root. The physical path is checked before selecting a workspace kind or product collection.
    GIT["Git common directory"] -->|fixes| ROOT{"Root admitted?"}
    ROOT -->|no| STOP["Reject destination"]
    ROOT -->|yes| ROLE{"What is allocated?"}
    ROLE -->|workspace| WORK["Kind and descriptor"]
    ROLE -->|artifact| ART["Registered collection"]
```

<details>
<summary><strong>Legend — How each destination is checked</strong></summary>

- **Root** — for Git checkouts, `Get-AtfDataRoot` resolves `rentz_back/.imp` from the primary checkout. `RENTZ_DATA_ROOT` can select that root or a descendant, outside source and Windows TEMP.
- **Physical path** — the allocator checks existing path ancestors and rejects junctions and other reparse points. A registered-looking name gives no authority to traverse a link.
- **Workspace** — a declared kind produces a `<kind>-<id>` directory and `.atf-workspace.json`. The inventory compares the name, owner, kind and source root against the descriptor.
- **Artifact** — `Assert-AtfArtifactPath` requires a declared collection under the external root. `infrastructure` has a separate allocator for caches, workspaces and governance.

</details>

[Allocator](../../../scripts/InfrastructureWorkspaces.psm1) · [Infrastructure inventory](../../../scripts/test-infrastructure-governance.ps1)

The live inventory also checks the prohibited legacy build family in system TEMP. Other system directories have separate owners.

| Gate | Behavior |
|---|---|
| Work in progress | Changes and checks stay in a dedicated checkout or worktree. Integrate into `main` after review. |
| Active launchers | Components, Android build, arena and native sanity reject an invalid inventory. |
| Product destination | Must belong to a declared external collection and stay inside its physical boundary. |
| Build cache | Lives under `infrastructure/cache`. Seeding leaves historical evidence at its recorded location. |
| Component JVM | The process uses scratch inside the registered workspace and apart from live source. |
| Offline collections | The [selector](../../../scripts/TestCollections.psm1) reads the registry. The launcher checks the executed population. [Qualification](../verification/ATF_Qualification.md) distinguishes Maven, Android JVM and PowerShell controls. |
| Android JVM | The [dedicated launcher](../../../scripts/test-rentz-android-jvm.ps1) copies the qualified source into an Android workspace for local tests. |
| Browser | The [page build](../../../atf-ui-browser/Build-RentzPages.ps1) and [adapter components](../../../atf-ui-browser/Test-RentzBrowserComponents.ps1) have registered entries. The component snapshot includes `atf-ui-browser`, with TeaVM Java roots and CLI checks subject to source inventory and package limits. |
| Achievement calibration | The [offline launcher](../../../scripts/run-achievement-calibration.ps1) uses the catalog and simulator compiled in an admitted Android JVM run. It writes timelines and match statistics to the `learning` collection. |

<a id="host-evidence-handoff"></a>
## Host evidence for a RAG review

For review, bind every result to the command, selection and tested source identity. A retry adds its own observation and original files.

```mermaid
flowchart LR
    accTitle: Admitting evidence in a RAG review
    accDescr: The review identifies the attempt and compares original artifacts. Evidence with uncertain identity remains diagnostic, and verified evidence supports only the claim within its scope.
    SOURCE["Commit and tree"] -->|identifies| ATTEMPT["Attempt and selection"]
    ATTEMPT -->|points to originals| CHECK{"Identity confirmed?"}
    CHECK -->|no| HOLD["Retain diagnosis"]
    CHECK -->|yes| CLAIM["Support verified claim"]
```

<details>
<summary><strong>Legend — What an attempt can support</strong></summary>

- **Attempt** — retain the log, process exit code, population and results, including failures and interruptions. Match a partial retry to the original XML by suite, class and case.
- **Identity** — resolve the path against the declared dossier and compare byte count and SHA-256. A missing, changed or differently bound file requires the original or a fresh run.
- **Claim** — a direct host check supports the selection it exercised. Release gates reread the receipts from the registered workflow and the original Extent reports separately.

</details>

[Qualification and evidence recovery](../verification/ATF_Qualification.md#recovering-qualification) · [Proposed LangGraph evidence review](../verification/ATF_Qualification.md#langgraph-evidence-review)

**Archived example.** For the 8 December 2026 run on commit `e36f6c3`, start from `validation/rentz-offline-20261208-e36f6c3/rag-intake.json` in the external evidence store. Follow its references to the original results, including the attempts used for recovery.

| Review question | Start with | Confirm against |
| --- | --- | --- |
| What ran, and on which source? | `source-identity.json` and `rag-intake.json` | `host-result.json` and the command log for that attempt. |
| Which Maven cases changed on retry? | `maven-case-summary.json` | Surefire XML from the original and recovery attempts, matched by suite, class and case. |
| What did the browser or a control observe? | The attempt selected in `rag-intake.json` | Browser comparison JSON, screenshots or the PowerShell `controls.json`. |
| Which evidence can qualify a release? | The [qualification guide](../verification/ATF_Qualification.md#recovering-qualification) | Original receipts from the registered workflow and the Extent reports required by its gates. |

Keep failures and interruptions alongside later passes. A recovery claim covers the cases it ran.

The published APK fixture can confirm catalog identity and integrity. Native behavior requires its own execution receipt.

## Documentation inventory

The [documentation policy](../../../config/documentation-policy.json) declares active roots and indexes. The [executable contract](../../../atf-tests/src/test/java/atf/rentz/governance/DocumentationContractTest.java) checks classification, reintroduced archives and module routes to registered launchers and collections.

| Boundary | Responsibility |
|---|---|
| Pinned corpus | The component producer copies `docs` and module READMEs. |
| Active guide | Verify style, links, diagrams and claims against source. Run results belong in the external store. |
| Git history | Read retired material at the revision that contains it. The edition manifest indexes published evidence. |
| Retention | External evidence stays at its recorded location until a reviewed operation approves removal or movement. |

<a id="rolurile-scripturilor-și-citirea-temp"></a>

## Script roles and TEMP reads

The inventory discovers PowerShell files recursively and checks role and syntax before analyzing access to TEMP.

```mermaid
flowchart LR
    accTitle: Admitting a script and a TEMP read
    accDescr: A discovered script requires a declared role and valid syntax. Identified TEMP reads are admitted only for explicitly reviewed functions.
    SCRIPT["Discovered script"] -->|checks| ROLE{"Valid role and syntax?"}
    ROLE -->|no| STOP["Report finding"]
    ROLE -->|yes| TEMP{"Reads TEMP?"}
    TEMP -->|no| OK["Pass this check"]
    TEMP -->|yes or ambiguous| REVIEW{"Reviewed function?"}
    REVIEW -->|yes| OK
    REVIEW -->|no| STOP
```

<details>
<summary><strong>Legend — What the AST check examines</strong></summary>

- **Role** — producers and reviewed readers have distinct entries. A discovered file without a role, a declaration pointing to a missing file or invalid syntax produces a finding.
- **Read** — analysis detects `TEMP` and `TMP`, temporary APIs and dynamic environment names it cannot resolve. A loop over constant non-temporary names is accepted if its variable is never reassigned.
- **Review** — `reviewedTempReaders` fixes path, role, reason and allowed functions. A new function needs its own review scope, and permission to read TEMP gives no allocation rights there.

</details>

Discovery exclusions apply to exact generated roots. A source package named `target` remains in scope, and the inventory reports links without traversing them.

[Fixture controls](../../../atf-tests/tools/test-workspace-governance.ps1) cover omissions, environment APIs, permitted reads, unapproved functions and nested links. The component launcher runs them before Maven. A failure stops execution and retains an external diagnostic.

- **Git fixture.** A nested worktree has a short root within the registered workspace. The fixture separates metadata creation from checkout materialization for the older Windows `GIT_DIR` limit. [Git for Windows](https://gitforwindows.org/git-cannot-create-a-file-or-directory-with-a-long-path.html)
- **Long paths.** Relevant commands set `core.longpaths=true` for their own process. The fixture verifies bytes above 260 characters, the common data root and signing location under a configured artifact boundary.

The AST check covers declared and recognized forms. Physical destination, ownership and the write-time check also apply.

<a id="curățare-și-probe"></a>

## Cleanup and checks

Source contains maintained inputs, including code, configuration, documentation and declared libraries. The allocator sends generated data outside the checkout. The [inventory check](../../../atf-tests/tools/test-workspace-governance.ps1) rejects the historical `.atf-data` directory and verifies that the accepted inventory returns after removal.

| Signing input | Contract |
|---|---|
| `rentz-release.p12` | Persistent key in `.atf-signing`. Keep it during build cleanup. |
| `password.dpapi` | Credential that opens the existing key. |
| `identity.json` | Alias, locations and certificate digest used to check the APK signature. |
| Recovery copy | Same essential bytes. Archive historical identities separately from the active key. |
| DER export and logs | Regenerable external run outputs, removed under retention policy. |

1. Run the check on actual state and retain the failing result before cleanup.
2. Identify owner, contents, live references and absolute paths.
3. Remove authorized, validated targets. Use non-recursive removal for an empty directory and stop if a new file appears.
4. Rerun the same positive and negative checks and retain the passing result.

Keep the original paths recorded by historical receipts. Other owners' data and processes remain outside the cleanup boundary.

- Regression and Android builds compile in `infrastructure/workspaces`. A `target` may hold classes from an attested report or Android runtime. Check receipts, runtimes, Git worktrees and signing before retirement. [Cache and fixture retention](#retenția-cache-urilor-și-a-fixture-urilor)
- The RAG launcher uses `java-scratch` under the run directory. It attempts cleanup on exit and writes `scratch-cleanup.json`, with its own status even if evaluation fails. [RAG launcher](../../../scripts/run-release-rag.ps1) · [Runtime controls](../../../atf-tests/tools/test-qualified-runtime.ps1)

<a id="verificare-după-curățare"></a>

### Recheck after cleanup

Rerun RAG from the qualified commit with original component, build and native receipts. Reconfirm component and Android Extent gates, then verify the remote README with a fresh authenticated download. A published edition retains its original manifest and evidence. [Release gates](ATF_Release.md#ordinea-calificării-android-curente)

### Maven target inventory

`Get-RentzBuildRetention` inventories through reads. `REVIEW` hands the target to an operator for review within the scanned scope.

```mermaid
flowchart LR
    accTitle: Inventorying a Maven target before review
    accDescr: Scan the exact target and evidence roots. Retained output, an active reference or an incomplete scan keeps the target.
    TARGET["Target and scope"] -->|inventories| COMPLETE{"Complete scan?"}
    COMPLETE -->|no| KEEP["KEEP"]
    COMPLETE -->|yes| DEP{"Dependency or evidence?"}
    DEP -->|yes| KEEP
    DEP -->|no| REVIEW["REVIEW"]
```

<details>
<summary><strong>Legend — Why a directory can remain necessary</strong></summary>

- **Inputs** — supply the exact `target` path, evidence roots, process commands and Git worktrees. `WorkspaceByTarget` identifies the enclosing workspace for a target in a staged module.
- **KEEP** — can indicate XML, Extent, receipts or binaries in the target itself, a reference in evidence, an active process or a worktree. An unreadable or linked evidence file makes the census incomplete.
- **REVIEW** — no dependency was found in the supplied inputs. The operator rereads paths, processes and references before making a separate cleanup decision.

</details>

[Read-only inventory](../../../scripts/BuildRetention.psm1) · [Independent reference controls](../../../atf-tests/tools/test-workspace-governance.ps1)

Keep the inventory and the outcome of any subsequent cleanup with the run.

<a id="retenția-cache-urilor-și-a-fixture-urilor"></a>

### Cache and fixture retention

A build cache and a synthetic fixture cache have different contracts. Selecting a Maven cache checks its location, then the run obtains exclusive access before using it.

```mermaid
flowchart LR
    accTitle: Selecting and reserving the Maven cache
    accDescr: An explicit cache is checked at its registered path. The default cache needs a completion marker or initial seeding, and a run refuses an already held lock.
    INPUT{"Explicit cache?"} -->|yes| PATH["Validate directory"]
    INPUT -->|no| MANAGED["Check cache marker"]
    PATH -->|supplies path| READY{"Cache ready?"}
    MANAGED -->|checks state| READY
    READY -->|no| STOP["Refuse access"]
    READY -->|yes| LEASE{"Lock available?"}
    LEASE -->|yes| USE["Use cache"]
    LEASE -->|no| STOP
```

<details>
<summary><strong>Legend — What persists after the run</strong></summary>

- **Explicit** — `-MavenRepository` requires an existing physical directory under `infrastructure/cache`. The normal build cache retains dependencies for later runs.
- **Default** — if the directory is absent, seed it from the user's Maven repository and write the readiness marker after copying. An existing unmarked directory is held for inspection.
- **Lease** — The lease file persists after the run, and closing the exclusive handle allows the next run. Eligible synthetic caches follow the separate retention plan.

</details>

[Cache management](../../../scripts/AtfMavenCache.psm1) · [Fixture and cache plan](ATF_Retention.md#planul-pentru-grupul-runtime)

## Selected delivery dossier

The `release` directory retains the catalog, edition documents and digest manifests. Download the APK and checksum to `distribution/incoming/<version>`. Reports, XML, captures and attested inputs stay in the external run locations. [APK process](ATF_Release.md)

## Bootstrap and runtime qualification

| Mechanism | Contract |
|---|---|
| Source parser | The test module compiles the parser separately with JDK 21 in a registered workspace and bounded process. Application sources are analyzed with annotation processing disabled. |
| [Collection plan](../../../scripts/TestCollections.psm1) | Derived from the copied snapshot. Source and compiled bytes identify the bootstrap. Cache changes are rejected without rebuilding the expected identity from the observed cache. |
| [Runtime qualification](../verification/ATF_Qualification.md#identitatea-runtime-ului-calificat) | Pins binaries and resources on the classpath separately. Controls own their fixtures and require neither a device nor training data. |
