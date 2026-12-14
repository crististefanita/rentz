# Consumer qualification and offline collections

## At a glance

A qualifying run binds the commit and selected cases to the original results. Use the recovery procedure when the run stops before completion or when the result cannot be traced to its source.

## Contract

Qualification connects frozen inputs, the selected test population and observed results. A published library identifies a delivery, while a process exit and an HTML report each describe a particular execution. Rentz accepts that delivery by exercising its own contracts.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: What binds a qualified offline run
    accDescr: Source, libraries and selection identify the run. The original results support a check of the selected population and its recorded verdicts.
    SOURCE["Source manifest"]
    LIB["Approved JAR and POM pairs"]
    SELECTION["Selected collection"]
    RUN["Offline execution"]
    ORIGINAL["Original results and receipt"]
    RECONCILE["Population and verdict check"]
    SOURCE -->|pins revision| RUN
    LIB -->|pins bytes| RUN
    SELECTION -->|defines cases| RUN
    RUN -->|retains| ORIGINAL
    ORIGINAL -->|grounds| RECONCILE
    SELECTION -->|sets expected cases| RECONCILE
```

<details>
<summary><strong>Legend — Identity and behavior</strong></summary>

- A hash identifies the declared bytes. Producer provenance and consumer behavior have their own checks.
- Behavioral controls execute classes from the actual JAR. Historical documents and results remain bound to their original execution.

- Bind the approved JAR and POM pairs to the source snapshot and selected collection. Run the tests offline and reconcile the receipt and report against that run.

</details>

<a id="poarta-bibliotecilor"></a>

## Binary library gate

| Control | Source and scope |
|---|---|
| Declared surface | The [adoption policy](../../../config/library-adoption.json) requires six libraries and their admitted guides. The [provenance manifest](../../../config/library-provenance.json) owns the identities and origins. |
| Physical pair | The root POM version, published coordinate, JAR and POM hashes and embedded POM must agree. |
| Binary cohesion | Require one version per library. Reject nested repositories, parallel source implementations, Java sources in the JAR and classes owned by another library. |
| Loaded class | `CodeSource` must point to a JAR whose bytes match the declared pair. |
| Consumer contract | [Binary component tests](../../../atf-tests/src/test/java/atf/rentz/libraries/) exercise JSON and URLs, Console policy, the Mock catalog and integrity refusals. |
| Reporting | The test adapter and public inspector reconcile Extent and fallback output with a declared population, verdicts and independent comparisons. |
| Ownership | Rentz consumes Test Kit as a JAR/POM pair. The owner maintains its code, native tests and implementation governance. [Feedback routing](../../feedback/README.md#biblioteci-comune) assigns common defects and consumer inputs to their owners. |

Compare the delivery with the published pair and producer evidence, then qualify it locally. Before promotion, archive the replaced pair and its provenance externally. Use the published binary for consumer tests.

<a id="colecții-și-populații"></a>

## Collections and populations

The [PowerShell selector](../../../scripts/TestCollections.psm1) reads the [collection registry](../../../config/test-collections.json). The standard entry is `regression`. An unknown option, unmatched selector or unexpected XML population stops qualification.

| Collection | Scope and stages |
| --- | --- |
| `quick` | Rules, boundaries and fast integration checks. <br> Declared Maven selection, including binary adoption, common Android–web UI source parity and source governance. Also runs infrastructure and runtime controls. |
| `regression` | Standard offline qualification. <br> Every Maven test class, Android JVM components, infrastructure and runtime controls. |
| `learning` | Policy and evaluation-mechanism regressions. <br> Maven AI and arena selection. Training and admitting fresh data require a separate protocol. |
| `infrastructure` | Adoption, sources, documentation and publishing adapter. <br> Selected Maven gates and PowerShell controls. |
| `android-jvm` | Coordination, codec and persistence without a device. <br> Binary bootstrap and application Gradle tests. APK assembly has a separate gate. |

<details>
<summary><strong>Run the regression collection</strong></summary>

```powershell
.\scripts\run-rentz-components.ps1 -Collection regression
```

</details>

Run from the project root in PowerShell 7 with JDK 21, Maven, the Android SDK and prepared caches. [Infrastructure](../delivery/ATF_Infrastructure.md) allocates staging and external output paths. The [Android JVM launcher](../../../scripts/test-rentz-android-jvm.ps1) receives the frozen source.

- A [shared executable inventory](../../../atf-tests/src/main/java/atf/rentz/discovery/TestSourceInventory.java) feeds classification and selection. It analyzes declared Jupiter forms, including composition, before checking naming conventions. An executable source with an unsupported shape is rejected.
- When a control checks all collections together, the selector builds plans in the requested order from the same Java inventory. Each plan checks its own selection and module membership.
- Executed classes must match the source-derived selection. Duplicates, empty suites, failures and skipped cases reject qualification.
- Android JVM has its own XML population and receipt, distinct from Maven tests and native Android runs.
- APK assembly requires `regression`, including Android JVM. A focused result retains its original scope.
- The arena and native adapter require their compiled class descriptor and qualified component. Each can run independently of unrelated narrative scenarios.

<a id="quick-jvm-impact"></a>
### Quick JVM impact and evidence

[Quick CI](../../../.github/workflows/rentz-jvm-qualification.yml) pins both jobs to the same commit. Maven runs the declared `quick` selection, and Gradle uses the [impact selector](../../../scripts/RentzAndroidQuickPlan.psm1) to choose which suite needs to run.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Quick CI test routes and evidence
    accDescr: Every run starts with a pinned commit. Maven runs Quick, while Gradle selects engine, application, both or receipt only. Each job uploads its own evidence archive.
    SHA["Commit SHA"]
    MAVEN["Maven · quick"]
    IMPACT{"Gradle impact"}
    CORE["Engine JVM"]
    APP["App JVM + JaCoCo"]
    BOTH["Engine + app"]
    SKIP["SKIPPED"]
    MZIP["Maven ZIP"]
    GZIP["Gradle ZIP"]
    SHA -->|pins| MAVEN
    SHA -->|identifies| IMPACT
    MAVEN -->|uploads| MZIP
    IMPACT -->|runs engine tests| CORE
    IMPACT -->|requires app| APP
    IMPACT -->|runs both| BOTH
    IMPACT -->|skips execution| SKIP
    CORE -->|keeps XML| GZIP
    APP -->|keeps coverage| GZIP
    BOTH -->|keeps both suites| GZIP
    SKIP -->|records decision| GZIP
```

<details>
<summary><strong>Legend — Gradle routes and original files</strong></summary>

- Each side of a rename is checked against its own source set.
- JaCoCo in the Gradle ZIP measures the application classes. The engine ZIP entries record the original JVM results.

| Change | Gradle task | Originals alongside `result.json` |
| --- | --- | --- |
| Engine tests or their fixtures only | `:game-core:test` | `engine-junit/` and `gradle.log` |
| App, engine production, build inputs or an unavailable Git ancestor | `:app:rentzAndroidJvmCoverage` | `junit/`, `gradle.log` and `coverage/` |
| Engine tests and app inputs | Both tasks in one invocation | Both XML folders, one log and app coverage |
| No affected paths with a verified Git ancestor | `SKIPPED` | The receipt records the decision and zero tests |

</details>

**Read the receipts**

1. **Open the job summaries.** Under **Android and engine impact**, read why Quick selected or skipped Gradle. **Original receipt and evidence** opens the archive for that job.
2. **Match the revision and selection.** Compare `sourceCommit` and `sourceTree`. Read `baseCommit`, `affectedPaths`, `gradleTasks` and `testCounts` in the Gradle receipt.
3. **Check the run.** Match the XML counts and log verdicts to the receipts. Compare each file listed in `files` with its SHA-256.

APK qualification uses the separate [Android JVM launcher](../../../scripts/test-rentz-android-jvm.ps1). The [LangGraph pilot](#langgraph-evidence-review) reads signed evidence after the RAG `release-build` gate passes.

### Read the Quick review

The advisory job downloads both original Quick artifacts and recomputes Android impact from the requested Git comparison. It verifies source and tree, receipt hashes, XML populations and log verdicts.

| Receipt status | Meaning |
| --- | --- |
| `RECEIPTS_MATCHED` | Both original artifacts agree on the source. The Gradle decision and native XML populations match the selected tasks. |
| `NEEDS_REVIEW` | Read the diagnostic for the missing or different source, receipt, log or XML. |

The EN/RO workflow retains `verdict.json`, `diagnostics.txt` and `exit-code.txt` in the same edition-check artifact. Read the actual edition SHAs in the verdict.


<a id="quick-engine-rag-review"></a>

### Use Quick evidence in RAG for one engine test change

Use the original Maven and Gradle artifacts from the same [Quick run](#quick-jvm-impact). The pilot accepts one Java test added, edited or moved in the engine, with a verified Git ancestor and an engine-only Gradle plan.

```mermaid
flowchart LR
    accTitle: Advisory RAG review of an engine test change
    accDescr: The source pair identifies the changed test. The pilot reconciles both Quick artifacts before retaining the original files and an advisory receipt.
    DIFF["Base + tested SHA"] -->|selects| SCOPE{"One engine test suite?"}
    QUICK["Original Maven + Gradle"] -->|supplies XML and logs| CHECK["Reconcile receipts"]
    SCOPE -->|admits| CHECK
    SCOPE -->|refuses| HOLD["Needs review"]
    CHECK -->|matches| BUNDLE["Advisory bundle"]
    CHECK -->|differs| HOLD
```

<details>
<summary><strong>Legend — Scope, verdict and originals</strong></summary>

- **Scope.** The base must be an ancestor. The review matches the loaded impact policy and Maven selector list to the tested Git tree.
- **Proof.** Each runner must contain the changed suite’s original XML. The Gradle plan selects `:game-core:test` and records zero app cases.
- **Output.** `report/quick-engine-review.json` binds the source pair, selection, scope and original receipts by SHA-256. `report/originals/` keeps the XML, logs and receipts.
- **Authority.** The review reads existing results and returns `RECEIPTS_MATCHED` or `NEEDS_REVIEW`. APK qualification continues through the full regression and release gates.

</details>

<details>
<summary><strong>Reconcile a Quick run from the registered data root</strong></summary>

Use the tested SHA and base from the Gradle receipt. Set `$maven` and `$gradle` to the extracted original artifacts and `$reviewRun` to a fresh directory in the registered data root.

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'gate:quick-engine-review' -SourceCommit $sha -BaseCommit $base -QuickMavenEvidence $maven -QuickAndroidEvidence $gradle -RunRoot $reviewRun
```

</details>

[RAG launcher](../../../release-tools/scripts/run-release-rag.ps1) · [Evidence reconciliation](../../../scripts/review-rentz-quick-evidence.ps1)

<a id="reproducerea-sursei-atestate"></a>

## Reproduce the attested source

[Git attributes](../../../.gitattributes) disable text conversion for repository inputs. The same tag delivers identical bytes under either `core.autocrlf` setting. The `source-identity.json` manifest and RAG gates compare actual files by SHA-256. [Two-worktree check](../../../atf-tests/src/test/java/atf/rentz/governance/release/ReleaseGitPolicyTest.java)

For a tag that predates this policy, start with the original manifest and verify the receipt hash. Create two isolated worktrees from the tag.

<details>
<summary><strong>Compare checkout settings against the release tag</strong></summary>

```powershell
git -c core.autocrlf=false worktree add --detach $rawWorktree $tag
git -c core.autocrlf=true worktree add --detach $convertedWorktree $tag
```

</details>

- For each path, use the copy whose hash matches the manifest. Recheck the entire inventory in the verification worktree.
- If neither copy matches, use the original snapshot. Keep qualification open while an exact copy is unavailable. The tag and original evidence remain authoritative.

<a id="reconcilierea-unei-revizii-editoriale"></a>

## Reconcile a documentation revision

Keep the clean checkout and `regression` run that produced the original evidence. Run `infrastructure` on the editorial commit in a second registered worktree. The composer requires the documentation controls and verifies each receipt against its own source.

<details>
<summary><strong>Verify the editorial reconciliation</strong></summary>

```powershell
.\scripts\run-rentz-components.ps1 -Collection infrastructure -SourceRoot $candidate -RunRoot $documentationRun
.\release-tools\scripts\run-release-rag.ps1 -Question "editorial reconciliation" -ComponentRun $originalRegression -DocumentationRun $documentationRun -RunRoot $reviewRun
```

</details>

Run the second command from the editorial worktree. Use the same artifact store and separate run directories.

| Check | Evidence |
|---|---|
| Clean commits in the same repository | The tested commit must be an ancestor of the editorial revision. |
| Native flow | The `infrastructure` collection includes a passing [native flow test](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java). It checks three complete hands with Rentz first. A missing or failing test blocks reconciliation. |
| Git difference | Changed, added and removed paths are regular Markdown files in `docs/rentz` or `docs/feedback`, or the files `docs/README.md` and `README.md`. |
| Frozen inputs | Differences between the two manifest path sets and their bytes must match the Git difference. An aggregate SHA-256 identifies all common inputs in path order. |
| Retained evidence | The composition records paths and hashes for receipts, per-suite execution, manifests and original Extent reports. Changed documents retain before and after hashes. |

- Outputs are `documentation-reconciliation.json` and `documentation-reconciliation.html`.
- A failed original run or an executable change blocks composition. Archives that predate per-suite receipts retain their historical scope. A new qualification runs its collection on the pinned source.
- This evidence covers equivalent offline inputs and documentation governance. APK, native Android and promotion each require their exact-commit gate. [Release process](../delivery/ATF_Release.md)

<a id="engine-editorial-reuse"></a>

### Reuse the engine JVM collection after an editorial diff

The [engine launcher](../../../scripts/run-rentz-engine-evidence.ps1) runs `:game-core:test` from the pinned Git snapshot. Supply an original receipt and its SHA-256 to request reuse across a documentation revision.

| Gate | Decision |
| --- | --- |
| Source | The previous source is an ancestor, the diff changes only Markdown under `docs/` and the Android project tree agrees. |
| Evidence | The previous run actually executed the task. Its receipt, Gradle seal, task record, log and all XML must match their digests. |
| Gradle | Gradle compares effective inputs, including classes, resources, dependencies and the toolchain. Matching inputs preserve the original XML. A mismatch runs the task. |

<details>
<summary><strong>Verify reuse of the original engine JVM evidence</strong></summary>

~~~powershell
./scripts/run-rentz-engine-evidence.ps1 -SourceCommit $base -RunRoot $original -Offline
$receipt = Join-Path $original 'engine-qualification.json'
$digest = (Get-FileHash -LiteralPath $receipt).Hash.ToLowerInvariant()
./scripts/run-rentz-engine-evidence.ps1 -SourceCommit $head -RunRoot $review `
  -PreviousRun $original -PreviousReceiptSha256 $digest -Offline
~~~

</details>

- **Storage.** Keep both run directories under the registered data root.
- **Receipt.** Read the two commits, changed paths, decision and timings for snapshot, admission, Gradle and sealing.
- **Originals.** The current log reports the task verdict. For reuse, `previous/` retains the verified original log, receipt and XML.

The receipt qualifies the engine JVM population. APK release promotion still requires the [full regression and native gates](../delivery/ATF_Release.md).


<a id="legăturile-manifestelor-către-teste"></a>

## Bind manifests to tests

The [rule catalog](../../../atf-tests/src/main/java/atf/rentz/RuleCatalog.java) binds each rule to its implementation and an eligible test declaration. A method reference names its class and method. The method must be declared directly in the expected class and package, with no ambiguous overload.

The [syntax verifier](../../../atf-tests/src/main/java/atf/rentz/bindings/TestVerification.java) delegates Java parsing to J0’s `JavaSourceParser`.

- **Source handling** reads each file once per batch, closes the file manager on failure and rereads the file on the next call. Parsing performs no class generation, annotation processing or test execution.
- **Rentz policy** checks the two JUnit engines and identifies the rule, file and method in its diagnostic. A syntax error also identifies the source line.

| Boundary | Contract |
|---|---|
| Owner | A concrete class and one directly declared instance method with a body and `void` return. |
| Marker | Jupiter `Test` or `ParameterizedTest`, qualified or resolved unambiguously through imports. Foreign or shadowed names are rejected. |
| Text and syntax | Comments, literals and text blocks do not declare methods. A syntax error identifies the rule, file and method. |
| Scope | Inheritance, composed annotations and other Jupiter forms require an explicit extension to this catalog contract. |

An explicit import takes precedence over wildcard imports. When a simple marker is ambiguous across unknown packages, use an explicit import or qualified name. The method binding must resolve its own marker.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: From a rule declaration to an executed case
    accDescr: Source binding checks the declaration and can reject it. JUnit discovers and executes the selected cases and records their population and outcomes.
    DECL["Rule manifest"]
    BIND{"Valid source binding?"}
    PLAN["Selected JUnit plan"]
    FINDING["Rule, file and method diagnostic"]
    RUN["Discovered execution"]
    RESULT["Original population and outcomes"]
    DECL -->|names method| BIND
    BIND -->|admits declaration| PLAN
    BIND -->|reports rejection| FINDING
    PLAN -->|discovers cases| RUN
    RUN -->|records outcomes| RESULT
```

<details>
<summary><strong>Legend — Declaration and execution</strong></summary>

- The catalog verifies the first relationship.
- JUnit discovers tests, and the launcher checks the selected population and its outcomes. A declaration still needs evidence of execution, parameter resolution and fidelity to the original product.

</details>

The infrastructure collection owns the [binding regressions](../../../atf-tests/src/test/java/atf/rentz/governance/RuleBindingGovernanceTest.java), which also verify the current rule and policy manifests. The verifier requires JDK 21. The Android engine has no dependency on it.

## Process ownership and fresh captures

| Boundary | Invariant |
|---|---|
| Before a command | Verify the owner and reject evidence names already in use. |
| Owned process | Use explicit UTF‑8, an execution timeout and bounded waits for termination and stream draining. Termination applies only to the owned process. |
| After a command | Verify ownership again. Reject results returned after revocation. |
| Semantic result | A zero exit status alone cannot validate a dump. An error message, missing file or invalid XML rejects the observation. |
| Capture | Require fresh XML, a unique remote name and a PNG signature. Retain the native bytes. Visual acceptance has its own evidence. |
| Secondary error | Keep the primary cause and record cleanup diagnostics separately. |

[Runtime controls](../../../atf-tests/tools/test-runtime-controls.ps1) inject the process and lease files. Their test interfaces issue no ADB commands. The [native protocol](../adapters/ATF_Android.md) describes separate device qualification.

## Publish and interpret results

A regression run yields three separate verdicts. A valid Extent report can document a failed execution, and a passing Maven result can precede the Android JVM receipt.

```mermaid
flowchart LR
    accTitle: Source identity and the three offline verdicts
    accDescr: Invalid identity blocks all three gates. For admitted evidence, RAG reads the report, Maven verdict and Android JVM receipt separately.
    RUN["Original evidence"] -->|checks source and report| ID{"Bundle admitted?"}
    ID -->|invalid bundle| BLOCK["Three blocked gates"]
    ID -->|admits HTML and XML| REPORT["Extent evidence"]
    ID -->|evaluates original cases| MAVEN["Maven verdict"]
    ID -->|checks task receipt| GRADLE["Android JVM verdict"]
```

<details>
<summary><strong>Legend — How to read each verdict</strong></summary>

- **Identity** — `ReleaseQualification` checks `result.json`, the collection, the commit and the source manifest, then rereads the suite input, original XML and `component-suite-extent.html`. An invalid bundle can block all three gates.
- **Maven** — a nonzero exit code, a skip or a zero-test suite means `FAIL`. `PASS` requires a present population, no runtime or selection drift, and zero failures, errors and skips.
- **Maven without a complete population** — the outcome can be `NOT_RUN` when no error explains its absence.
- **Android JVM.** A missing stage receipt yields `NOT_RUN`. An admitted receipt supports `PASS` or `FAIL` according to execution, while an inconsistent receipt or one bound to a different source yields `BLOCKED`.
- **Extent.** The report confirms that the population and results match the originals. If Maven and Android JVM pass but the producer's declared verdict contradicts them, the Extent gate remains blocked.

</details>

[Qualification evaluator](../../../atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java) · [Qualification tests](../../../atf-tests/src/test/java/atf/rentz/distribution/qualification/ReleaseQualificationTest.java)

The [Reporting adapter](../../../atf-tests/src/test/java/atf/rentz/RentzRulePublication.java) passes evaluated comparisons and the Test Kit verdict to the publisher. Each phase retains its diagnostic and execution duration. The renderer measures publication independently.

| Case | Required record |
|---|---|
| Setup, body and teardown | Record the actual failing phase and JUnit verdict. Failed setup cannot produce a passing invocation. |
| Combined errors | Retain the primary cause and each teardown, publication and close error. |
| Controlled interruption | Record the skip separately from PASS. A skipped case rejects standard collection qualification. |
| Physical artifact | The public inspector checks population, expected and actual values, verdicts and resources. A modified report with an external resource must be rejected. |

XML and receipts describe all executed cases. The narrative HTML presents an explicit selection of audited contracts. It does not enumerate every infrastructure probe or simulated deal.

[Components](ATF_Components.md) · [Application lifecycle](../game/ATF_Lifecycle.md) · [Learning](../game/ATF_Learning.md)

<a id="recovering-qualification"></a>

### Recover after an interruption

For an APK stopped before device operations, follow [native acceptance resume](../delivery/ATF_Release.md#resume-native-acceptance).

Start with `result.json` in the component run directory. The [RAG launcher](../../../release-tools/scripts/run-release-rag.ps1) evaluates completed regression receipts. For a partial execution, preserve the originals before retrying.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Recovering evidence after an interruption
    accDescr: Without a final receipt, rerun the collection in a fresh directory. With a final receipt, decisions use the originals checked by RAG.
    RECEIPT{"result.json?"}
    NEW["New run"]
    VERIFY{"RAG admits?"}
    ORIGINAL["Find originals"]
    RAG["Gate verdicts"]
    RECEIPT -->|missing| NEW
    RECEIPT -->|exists| VERIFY
    VERIFY -->|blocks| ORIGINAL
    VERIFY -->|admits| RAG
```

<details>
<summary><strong>Legend — What to do with the existing attempt</strong></summary>

- **New run.** Preserve logs and partial XML. Rerun the same collection from pinned source in a fresh directory so the first results remain attributable to their attempt.
- **Find originals.** Follow the RAG finding to the receipt, source manifest or Extent from the same run. Reevaluate after recovering the original.
- **Gate verdicts** — use a `FAIL` receipt for diagnosis and confirm identity and population before using a `PASS`. Qualify any repair as new source.

</details>

<a id="langgraph-evidence-review"></a>

#### LangGraph evidence review pilot

The LangGraph pilot reviews the signed Gradle evidence after RAG passes `release-build`. It writes an advisory checkpoint. PowerShell selects the tasks, RAG decides qualification, and the operator reviews promotion.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: LangGraph evidence review pilot
    accDescr: The launcher verifies the candidate binding. LangGraph inspects both tasks and classifies their evidence for an advisory checkpoint. Replaying a checkpoint checks the same binding.
    RAG["RAG · build · Gradle seal"] -->|checks binding| BIND{"Same candidate?"}
    PRIOR["Prior checkpoint"] -.->|checks resume| BIND
    BIND -->|admits| INSPECT["Inspect task evidence"]
    BIND -->|rejects| ERROR["Input error"]
    INSPECT -->|observes XML and logs| CLASSIFY["Classify receipts"]
    INSPECT -.->|rejects unsupported origin| ERROR
    CLASSIFY -->|records verdict| CHECKPOINT["Advisory checkpoint"]
```

<details>
<summary><strong>Legend — Reading the pilot verdict</strong></summary>

- **Admission.** The launcher binds the APK digest, source commit, signed receipt and Gradle seal before running the graph. Replay requires the same binding and a fresh output.
- **Evidence.** The graph inspects the two Gradle task decisions, logs and XML. Reused tasks also point to the original producer receipts and XML.
- **Producer directories.** The seal names the original task directory in the same attempt. An unsupported directory or a linked producer fails input validation.

| Verdict | Action |
| --- | --- |
| `RECEIPTS_MATCHED` | The recorded task decisions, build log and XML hashes match. Reused tasks also match their original producer evidence. |
| `WAITING_EVIDENCE` | Use the recorded file names to recover the original bytes. Resume with the prior checkpoint and a fresh output file. |
| `INVALID_EVIDENCE` | Investigate the changed bytes or receipt. The checkpoint preserves the findings. |
| Input error | Missing binding receipts, a different candidate or an unsupported producer path stop the invocation. Recover the qualifying inputs before running the pilot again. |

</details>

Set `$attempt` to the original qualification directory. The receipt and report paths below are relative to that directory. The example uses the Actions layout.

| Qualification | RAG report | Signed build | Original game-core run | Original app run |
| --- | --- | --- | --- | --- |
| Manual dossier | `rag-signed/report/release-rag-report.json` | `signed` | `ui-sanity` | `regression/android-jvm` |
| Actions | `rag/report/release-rag-report.json` | `signed-build` | `ui-build` | `regression/android-jvm` |

<details>
<summary><strong>Run the LangGraph evidence review pilot</strong></summary>

```powershell
$pilot = 'atf-tests/tools/langgraph-evidence'
npm ci --prefix $pilot --ignore-scripts
$rag = Join-Path $attempt 'rag/report/release-rag-report.json'
$signed = Join-Path $attempt 'signed-build'
$first = Join-Path $attempt 'gradle-review.json'
node "$pilot/pilot.mjs" $rag $signed $first
node "$pilot/pilot.mjs" $rag $signed (Join-Path $attempt 'gradle-review-resumed.json') $first
```

</details>

The checkpoint records the prior checkpoint SHA-256 on replay. The scripts use Node.js 20 or later and the locked dependency tree.

The pilot fixtures verify both layouts and replay after an original is restored. They also cover altered XML, a receipt from another source and an unregistered or linked producer.

[Pilot implementation](../../../atf-tests/tools/langgraph-evidence/pilot.mjs) · [Chess pilot](https://github.com/crististefanita/chess/blob/main_RO/docs/release/README.md#pilotul-langgraph)

[Restore the Android device](../adapters/ATF_Android.md) · [Resume GitHub publication](../delivery/ATF_Release.md#reluarea-publicării-github)

<a id="guvernanța-permanentă"></a>

## Ongoing governance

The infrastructure collection runs these gates on the frozen copy. The [source inventory](../../../config/java-source-layout.json) owns exact roots and exclusions. The [document retention policy](../../../config/documentation-policy.json) declares the active guides and records Git as the home for retired material.

| Gate | Check and boundary |
| --- | --- |
| Layer | [Annotation resolution](../../../atf-tests/src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) requires one allowed layer per build. It follows qualified forms, composition, ambiguities, cycles and nested Jupiter classes. <br> **Boundary.** The source graph resolves known ancestors, substituted signatures and composed metadata. An unknown external base requires explicit refusal. Jupiter supplies an independent discovery result. |
| Maven ATF | Unit, Component, Integration and E2E markers come from Test Kit. Helpers without executable tests need no marker. <br> **Boundary.** A same-name marker in a different namespace rejects the source. |
| Gradle JVM | The engine uses `RentzUnitLayer` and `RentzComponentLayer` as Jupiter test markers. The application uses `AndroidComponentLayer` as JUnit 4 metadata. <br> **Boundary.** Markers belong in test sources. Production code has no ATF or test-classification imports. |
| Guides | [Rentz tests](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/) apply shared rules for structure, prose, diagrams and links. <br> **Boundary.** The project selects its active documents and preserves snapshot retention rules. |
| Rule ownership | The [validator manifest](../../../config/documentation-validators.json) maps each local test to its declared rules. <br> **Boundary.** The [J0 governance library](../../governance/Shared_Governance.md) executes the shared checks. Rentz retains the negative cases and verifies each repair. |
| Changes | The [Git control](../../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) compares actual differences with an explicit base and [exact controls](../../../config/test-change-controls.json). <br> **Boundary.** A change-control decision qualifies the change itself. Product behavior requires separate acceptance. |

The [Governance Kit](../../../lib/README.Governance.md) admits Maven roots and the declared Android and web roots after the launcher verifies the physical JAR/POM pairs. One syntax-analysis batch per build supplies hierarchy, annotations and collection rows. Separate controls exercise overlapping roots, invalid source and successful recovery after repair.

<a id="revizuirea-unei-schimbări-de-test"></a>

### Review a test change

Start with the [register, exact selectors and focused evidence commands](../../governance/ATF_Test_Changes_Baseline.md#test-change-execution).

1. Pin an existing base commit that is an ancestor of HEAD. Use the commit identity for the review.
2. Read committed, staged and unstaged differences and new files, including ignored tests.
3. For each protected path, retain the reason, independent criterion, owner, evidence, expiry and hash of the reviewed bytes. After publication, replace the staging control for `artifacts/index.json` with the published catalog rationale, criterion, download receipt and tag/evidence retention. Recompute the exact hash. Deletion requires explicit permission in the control.
4. Reproduce the target defect before repair. Record compilation and infrastructure errors separately.
5. Qualify the frozen source. A concurrent change or a change after review invalidates the result and requires reconciliation.

The launcher passes the original root explicitly and checks internal links in the snapshot. It uses the original checkout for external local links only when the copied document has identical bytes, and missing links remain findings. Git reads the checkout, while tests that write to a repository use isolated fixtures.

<a id="identitatea-runtime-ului-calificat"></a>

## Qualified runtime identity

The [classpath inventory](../../../atf-tests/src/main/java/atf/rentz/runtime/ClasspathInventory.java) retains entry order and the hashes of each JAR, class and resource in directory entries. A timestamp change leaves byte identity intact. Additions and deletions change the population.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: Which runtime did the tests qualify?
    accDescr: Compare full ordered inventories before and after the JUnit plan. Evidence of matching bytes anchors the descriptor, which the launcher checks independently.
    BEFORE["Classpath at plan start"]
    AFTER["Classpath at plan finish"]
    COMPARE{"Same ordered bytes?"}
    PROOF["Runtime attestation"]
    BLOCK["Qualification blocked"]
    DESCRIPTOR["Qualified descriptor"]
    LAUNCH["Launcher byte checks"]
    BEFORE -->|captures| COMPARE
    AFTER -->|captures| COMPARE
    COMPARE -->|attests match| PROOF
    COMPARE -->|rejects drift| BLOCK
    PROOF -->|anchors| DESCRIPTOR
    DESCRIPTOR -->|guides recheck| LAUNCH
```

<details>
<summary><strong>Legend — Qualified runtime bytes</strong></summary>

- The [listener](../../../atf-tests/src/test/java/atf/rentz/governance/runtime/QualifiedRuntimeListener.java) observes the beginning and end of the outer JUnit plan.
- A nested execution recorder cannot replace the plan attestation. Test outcomes and binary stability are separate acceptance conditions.

- The manifest binds the observed classpath and the descriptor identifies the executed runtime.

</details>

| Boundary | Contract |
|---|---|
| JUnit start and finish | The complete inventories must match. A passing test that changes the classpath invalidates qualification. |
| Descriptor | References and hashes for the inventory and attestation, a unique token and explicit executable classpath. Missing attestation or an obsolete descriptor requires requalification. |
| Launch | The [PowerShell verifier](../../../scripts/RuntimeQualification.psm1) independently checks bytes and population before the command and after execution. It uses the previously recorded expectation. |
| Paths | Require absolute entries, preserve order and reject empty entries, duplicates, missing resources or linked paths. |
| Surefire metadata | Remove the reported trailing separator only after checking the actual classloader roots. An extra implicit working directory rejects qualification. The runtime command has no empty entries. |
| Scope | Checks run at protocol boundaries in an owned workspace with a leased cache. They do not isolate files from a hostile process that rewrites them. |

The [components](../../../atf-tests/src/test/java/atf/rentz/governance/runtime/) exercise capture and the listener in a separate JVM. [Launcher controls](../../../atf-tests/tools/test-qualified-runtime.ps1) retain a valid neighbor while varying a helper, resource, JAR, population, order and references. They require no game or emulator.

## Executable source inventory

The test module owns the [JDK parser](../../../atf-tests/src/main/java/atf/rentz/discovery/), whose bootstrap requires no JUnit or Android runtime. The [PowerShell bridge](../../../scripts/TestSourceInventory.psm1) compiles its local entry point and helpers against the pinned Governance Kit and Core in a registered workspace. It verifies their bytes before reuse and queries the selected frozen sources.

- Declared Maven modules determine Maven membership. Hard-coded Android paths cannot define Maven exclusions.
- Helpers, comments, literals and annotation types do not become suites.
- Declared executable classes follow the file and naming conventions. Unsupported Jupiter forms reject selection explicitly.
- The graph follows available bases and interfaces, overrides, overloads and generic substitutions. Abstract classes are ineligible as standalone suites. Their methods can make descendants executable.
- Java visibility and Jupiter discovery have different rules. A same-name declaration in a subclass cannot erase a package-private method in another package by name alone.
- Composed metadata follows declared inheritance. Interfaces follow the contract checked against Jupiter. Unknown external bases require an explicit decision before a class can be treated as a helper.
- Reconcile the selected population with actual XML. Missing, extra, empty or skipped cases cannot qualify a run.

The [discovery controls](../../../atf-tests/tools/test-test-discovery.ps1) and the [layer gate](../../../atf-tests/src/test/java/atf/rentz/governance/source/TestLayerGovernanceTest.java) use the same source inventory.

### Explicit hierarchy boundaries

| Boundary | Contract and check |
|---|---|
| Sources and roles | The [layout](../../../config/java-source-layout.json) separates main, test and build ownership. Production sources may have external ancestors. A suite that depends on their hierarchy requires a resolved model. |
| External non-test interfaces | `externalNonTestBases` is an exact, reviewed declaration. The [qualified JAR check](../../../atf-tests/src/test/java/atf/rentz/governance/source/InheritedTestInventoryTest.java) requires interfaces with no test methods and verifies the external marker contract. |
| Platform | Resolution can read JDK metadata through the platform classloader without initializing or loading application classes. |
| Overrides and composition | The same fixture sources are analyzed, compiled in an isolated workspace and discovered independently by Jupiter. |
| Unknown type or cycle | Reject before selection. The compiler checks semantic type validity. The actual XML population verifies execution. Other test engines require an adapter and their own evidence. |

### Nested Jupiter containers

```text
Selected class → superclass chain → executable Nested containers
       ↓                                       ↓
 Maven selector                       expected binary classes
                                               ↓
                         Surefire XML → suites and case owners
```

The [inventory](../../../atf-tests/src/main/java/atf/rentz/discovery/TestSourceInventory.java) keeps the selected class name separate from the binary names of containers. Jupiter executes inherited instance containers even when the declaring ancestor is abstract. A static class annotated with `Nested` is outside this projection.

The [population gate](../../../scripts/TestCollections.psm1) checks suite lists and the case owners in `testcase` elements for nested groups. The outer class XML may contain zero cases while an inner container XML holds the cases. A binary class shared by multiple selected roots blocks qualification because Surefire cannot attribute each case independently to its root.

| Report | Validation |
|---|---|
| Simple suite | Check counters and attribute cases to the header class. Every full invocation name must be unique within the class. Surefire distinguishes parameterized, repeated and dynamic cases through invocation identifiers. |
| Nested group | The inventory defines allowed classes. Match each class and full invocation name, including across reports. Surefire can consolidate cases in one container and leave others without case nodes. |
| XML structure | Accept known Surefire element names without an element namespace. A case outcome must be a direct child of its case. Authentic schema declarations remain valid. |
| Rejected report | Retain the original XML and diagnostic for unreadable files, inconsistent names and invalid cases. Eligible runtime attestation follows population validation. |
