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

The [allocator](../../../scripts/InfrastructureWorkspaces.psm1) validates category and physical boundaries before creation. It rejects linked roots, locations inside source and locations in system TEMP.

The [live check](../../../scripts/test-infrastructure-governance.ps1) inventories declared directories, descriptors and discovered PowerShell scripts. It separately checks the prohibited legacy build family in system TEMP. Other Windows directories and applications have separate owners.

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

A direct run of Maven, Gradle, PowerShell or the browser produces supporting evidence. Record the source commit and tree, the selection and exit code, and the original files with their SHA-256 digests. The [README](../../../README.md#host-only-verification) records the observed outcome and the external manifest path.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: From a source commit to retrievable evidence
    accDescr: The source identifies the test input, each attempt retains its original output, and the manifest connects results with their artifacts.
    SOURCE["Source"] -->|identifies| ATTEMPT["Attempt"] -->|produces| PROOF["Evidence"]
```

<details>
<summary><strong>Legend — From a source commit to retrievable evidence</strong></summary>

- **Source.** Use the tested commit and tree. The paired editorial commits identify the versions of the guides.
- **Attempt.** Read the original verdict and its scope. Follow the recovery chain when a process was interrupted or a case was rerun.
- **Evidence.** Resolve each path against the bundle root and verify its byte length and SHA-256 before citing the result.

</details>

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

- Recursive discovery covers PowerShell entry points beyond the producers list and `scripts` directory. Every new script needs a declared role.
- Generated Maven and Gradle paths and checkout metadata have distinct boundaries. A source package named `target` remains in scope.
- The inventory rejects links without traversing them.

| Declaration | Check |
|---|---|
| `producerScripts` | Declared script must exist and be analyzable. Direct TEMP/TMP access, temporary APIs and ambiguous environment names are rejected. |
| `reviewedTempReaders` | Name the path, role, allowed functions and reason for reading TEMP. Adding a function needs its own review. |
| Constant environment name | Non-temporary settings are allowed. A loop over a constant list requires non-temporary names and no reassignment of its variable. |
| Unregistered or missing script | Reject a new entry point without a role or a declaration without source. |

[Fixture controls](../../../atf-tests/tools/test-workspace-governance.ps1) cover omissions, environment APIs, permitted reads, unapproved functions and nested links. The component launcher runs them before Maven. A failure stops execution and retains an external diagnostic.

- **Git fixture.** A nested worktree has a short root within the registered workspace. The fixture separates metadata creation from checkout materialization for the older Windows `GIT_DIR` limit. [Git for Windows](https://gitforwindows.org/git-cannot-create-a-file-or-directory-with-a-long-path.html)
- **Long paths.** Relevant commands set `core.longpaths=true` for their own process. The fixture verifies bytes above 260 characters, the common data root and signing location under a configured artifact boundary.

AST analysis checks declared and recognized forms. Physical destination, ownership and the write-time check also apply. A declared TEMP read does not authorize creating a workspace there.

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

- Supply exact `target` paths, evidence roots, active process commands and Git worktrees. For a registered workspace also give its root through `WorkspaceByTarget`.
- `KEEP` means a dependency, evidence in the target or incomplete scope. `REVIEW` means the inventory finished without finding a dependency.
- Recheck paths, references and processes before deletion. Retain the inventory and cleanup result with the run. [Read-only inventory](../../../scripts/BuildRetention.psm1) · [Controls](../../../atf-tests/tools/test-workspace-governance.ps1)

<a id="retenția-cache-urilor-și-a-fixture-urilor"></a>

### Cache and fixture retention

The runtime control groups fixture identity, synthetic output and caches from the same run. An external reference to any path retains the entire group.

Files with an APK extension are retained. The download checks use a narrow exception for text fixtures identified by position and a known SHA-256.

| Verdict | Criterion |
|---|---|
| `REGENERABLE` | Accepted control receipt, valid descriptor, inventoried files and no references in declared scope. |
| `KEEP` | Evidence reference, process, worktree, reusable cache, signed binary, linked path or incomplete scan. |

Supply roots containing receipts, captures, reports and descriptors of active stages. Keep the plan in a separate audit directory.

~~~powershell
.\scripts\run-runtime-retention.ps1 -ControlReceipt $controls -EvidenceRoot $evidenceRoots -PlanFile $plan
.\scripts\run-runtime-retention.ps1 -Apply -PlanFile $plan -RunRoot $audit -VerifyEvidence $readQualifiedRag
~~~

- The launcher rereads processes, worktrees and dependencies. It compares the receipt hash and inventories before moving files.
- Quarantine records an explicit mapping. A failed verification restores original locations, with each blocked restore recorded separately.
- `$readQualifiedRag` rereads the same evidence and returns `$true` after both Extent gates pass. `VERIFIED` allows quarantine retirement. [Release recheck](#verificare-după-curățare) · [Offline tests](../../../atf-tests/tools/test-runtime-retention.ps1)

## Selected delivery dossier

The `release` directory retains the catalog, edition documents and digest manifests. Download the APK and checksum to `distribution/incoming/<version>`. Reports, XML, captures and attested inputs stay in the external run locations. [APK process](ATF_Release.md)

## Bootstrap and runtime qualification

| Mechanism | Contract |
|---|---|
| Source parser | The test module compiles the parser separately with JDK 21 in a registered workspace and bounded process. Application sources are analyzed with annotation processing disabled. |
| [Collection plan](../../../scripts/TestCollections.psm1) | Derived from the copied snapshot. Source and compiled bytes identify the bootstrap. Cache changes are rejected without rebuilding the expected identity from the observed cache. |
| [Runtime qualification](../verification/ATF_Qualification.md#identitatea-runtime-ului-calificat) | Pins binaries and resources on the classpath separately. Controls own their fixtures and require neither a device nor training data. |
