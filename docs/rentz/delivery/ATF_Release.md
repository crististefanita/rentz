# Rentz Lab release and distribution

## At a glance

A Rentz Lab release identifies the signed Android APK, its build source, the gates it passed and the downloaded copy. Git holds the release dossier. GitHub Releases distributes the binary.

## States and responsibilities

| State | Criterion |
|---|---|
| DRAFT | Metadata and documents can be inspected. Binary and download qualification are pending. |
| PREPARED | Offline regression and native acceptance passed for the pinned candidate. The dossier binds the test build and original receipts to that source and verifies the signed distribution APK. |
| PUBLISHED | The tag identifies the qualified sources. The published release entry and the complete downloaded APK match the declared channel and signed artifact. |

Review a candidate in this order.

1. Identify the source and APK that entered qualification.
2. Match the original receipts to that candidate.
3. Compare the anonymous download with the published APK.

Use [qualification recovery](../verification/ATF_Qualification.md#recovering-qualification) when a run ends without a usable receipt.

<a id="calificarea-ios"></a>

## Delivery scope

| Platform | Delivery and verification |
| --- | --- |
| Android | [Signed APK catalog](../../../artifacts/README.md), with the RAG dossier and installed APK checks. |
| Web | [GitHub Pages workflow](../../../.github/workflows/rentz-pages.yml), with its browser build and qualification. |
| Native iOS | Very low priority. Start a native delivery only after a separate product decision. |

<details>
<summary><strong>Admission of a future native iOS release</strong></summary>

- **Components.** Run the same rule, scoring, Normal and Hard, configuration and resume vectors on the chosen iOS target. Exercise persistence and adapter lifecycle separately.
- **Device.** Pin the Xcode and iOS versions and qualify the declared matrix. On a physical iPhone, verify installation, a match, saving and resumption.
- **Distribution.** Identify the signed iOS artifact and channel receipts. Verify that an iOS candidate supplied with Android evidence alone reports missing iOS proof.

</details>

## Candidate version and staging

| Change | Example from 0.36.0 | Catalog rule |
| --- | --- | --- |
| Compatible maintenance | 0.36.1 | Keep major and minor, increment the patch by one. |
| New delivery line | 0.37.0 | Keep major, advance minor and reset patch to zero. Unused minor numbers are allowed. |
| Compatibility break | 1.0.0 | Increment major by one and reset minor and patch to zero. |

- `artifacts/index.json` separates `currentVersion` from `candidate.version` and `candidate.versionCode`. Preparing a candidate preserves the product link.
- Choose the next version using the table below. Increment `versionCode` and match Gradle.
- Prepare candidates and results in the allocated Rentz workspace outside the checkout. Original run evidence and APKs reside under the data root configured through `RENTZ_DATA_ROOT`.
- Runners use registered external `components-<id>` workspaces with descriptors for owner, type, ID and `sourceRoot`. RAG accepts Android JVM staging only when every value matches the policy and pinned candidate.
- Promotion to `main` preserves the commit, manifest, reports, APK and checksum. Changed bytes require new qualification.
- After publication and access verification, promote the version to `currentVersion`, update the README and remove `candidate` when it equals the published edition.
- Review the exact bytes of `rentz-lab-app/app/build.gradle` and `artifacts/index.json` in the [test-change register](../../../config/test-change-controls.json). Refresh the affected entries when staging the candidate and when promoting the published catalog. The [review procedure](../verification/ATF_Qualification.md#revizuirea-unei-schimbări-de-test) explains how to preserve the baseline and record the proof.

The product build starts only after offline checks and the separate test APK qualify the same source. The prebuild verdict and promotion review use different evidence.

<a id="rag-stage-decisions"></a>

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: What the two RAG decisions admit
    accDescr: Offline regression admits the test build. Native execution and its report extend that evidence before product signing. A second RAG evaluation adds the signed package before operator review.
    OFFLINE["Offline"]
    NATIVE["Native proof"]
    PRE{"RAG prebuild"}
    BUILD["Signed APK"]
    REVIEW{"Final RAG"}
    HUMAN["Operator review"]
    HOLD["Diagnosis"]
    OFFLINE -->|admits UI| NATIVE
    NATIVE -->|feeds| PRE
    PRE -->|permits| BUILD
    PRE -->|blocks| HOLD
    BUILD -->|feeds| REVIEW
    REVIEW -->|admits| HUMAN
    REVIEW -->|blocks| HOLD
```

<details>
<summary><strong>Legend — What opens each stage</strong></summary>

- **Prebuild** — RAG requires `PASS` for regression, component Extent, Android JVM, the local catalog and both native gates. A changed checkout, unavailable Git identity or corpus abstention prevents `readyForProductBuild`.
- **Signing** — the builder recomputes the gate and checks that commit before copying Android source. The product APK has its own hash, separate from the UI-sanity variant's hash.
- **Review** — `release-build` adds the identity and receipt of the signed APK to the admitted gates. `READY_FOR_MAIN_PROMOTION_REVIEW` enables an operator decision, and GitHub operations have their own evidence.

</details>

[Qualification evaluator](../../../atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java) · [Android builder](../../../release-tools/scripts/build-rentz-android.ps1)

Signed packaging compares the effective task inputs with the original executions. App XML comes from Android JVM regression, and game-core XML comes from UI sanity. A task runs again when its inputs differ or its original evidence is unavailable. [Gradle admission and LangGraph pilot](../verification/ATF_Qualification.md#langgraph-evidence-review)

<a id="ordinea-calificării-android-curente"></a>

## Android qualification sequence

- Download the active edition's APK and checksum into `distribution/incoming/<version>` in the external store.
- Before regression, compare its size and SHA-256 with the manifest. The catalog reads those files under the external data root. Git retains documentation and the manifest.

Run from the project root in PowerShell 7 with JDK 21, Maven, the Android SDK and prepared caches. The variables below identify registered worktrees and external run directories.

<details>
<summary><strong>Run regression and prepare native UI evidence</strong></summary>

```powershell
.\scripts\run-rentz-components.ps1 -Collection regression -SourceRoot $registeredWorktree
.\release-tools\scripts\build-rentz-android.ps1 -UiSanityOnly -ComponentRun $passedRegression -RunRoot $isolatedBuild
.\atf-tests\tools\run-shared-ui-sanity.ps1 -BuildQualification (Join-Path $isolatedBuild 'ui-sanity-build-qualification.json') -ComponentRun $passedRegression -ConsecutiveSubgames -CompactConsecutive -RunRoot $nativeRun
.\release-tools\scripts\run-release-rag.ps1 -Question 'gate:native-ui Rentz' -ComponentRun $passedRegression -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $prebuildRag
```

</details>

After `readyForProductBuild=true`, use the provisioned signing identity to build the product. The builder receives both acceptance dossiers and recalculates the verdict against the qualified source before Android staging and signing.

<details>
<summary><strong>Build and qualify the signed APK</strong></summary>

```powershell
.\release-tools\scripts\build-rentz-android.ps1 -Configuration Release -ComponentRun $passedRegression -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $productBuild
.\release-tools\scripts\run-release-rag.ps1 -Question 'gate:release-build Rentz APK' -ComponentRun $passedRegression -BuildRun $productBuild -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $finalRag
```

</details>

Read `report/release-rag-report.json` in the fresh RAG output directory. Review the fields that open the next stage.

| Decision | Read in the report |
| --- | --- |
| Build and sign | `releaseWorkflow.readyForProductBuild=true` after the offline, local catalog and native gates pass. |
| Review promotion | `releaseWorkflow.readyForMainPromotionReview=true` after `release-build` also passes for the same source. |
| Verify publication | Read the publication, download and README receipts for the approved APK digest. Their gates can still be `NOT_RUN` in the pre-publication report. |

The report can have an aggregate `RAG-BLOCKED` while signing or promotion review is eligible. Read the corresponding `releaseWorkflow` flag and the individual gates for that stage. Publication requires the separate operator workflow. [Evaluator](../../../atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java)

- Invoke release RAG from the pinned checkout recorded as `source` in the component receipt. Use the same registered `rentz_back/.imp` data root for the original runs and a fresh output directory for each evaluation. The [editorial reconciliation](../verification/ATF_Qualification.md#reconcilierea-unei-revizii-editoriale) path has its own inputs.

- **Local qualification** binds regression, Extent, Android JVM, build and required native acceptance to the same commit.
- **Android release path.** 3 complete hands, with Rentz first.

The native verifier derives the execution verdict from the receipt. Extent validation independently reconciles the original captures and comparisons. A modified report blocks qualification and preserves the actual execution verdict. [Distribution contracts](../../../atf-tests/src/main/java/atf/rentz/distribution/README.md)

- **Reproducible deal.** The consecutive release path uses the fixed deal declared in Gradle. The focused `-TableEndings` run also enables the test seed. Select Rentz from the normal menu. The real opponents subsequently choose Tricks and Whist. The runner compares the journal seed with configuration and requires three distinct contracts. The product uses the clock for new games. [Android configuration](../../../rentz-lab-app/app/build.gradle) · [Component check](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java)
- **Games and display.** The `ro.rentzlab.app.uisanity` variant plays distinct contracts in one match to `DEAL_END`. The compact profile uses 720 × 1280 pixels, density 360 and text at 150%. The report checks seats, scores, history after resume and independent replay with inline Base64 native captures. [RAG gate](../../../atf-tests/src/main/java/atf/rentz/distribution/ReleaseReadinessRag.java) · [Release checks](../../../atf-tests/src/test/java/atf/rentz/governance/release/ReleaseGovernanceTest.java)
- **Product identity.** RAG reconciles source commit and manifest, product APK, UI-sanity APK, Extent report and runner. The test variant has its own package and digest.
- **Acceptance profile.** The runner reads logical dimensions, density and font scale from Android. RAG requires the actual compact profile and logical dimensions at each checkpoint. UI Automator root loss has bounded retries. Each tap requires a fresh hierarchy. Searching an owned `ScrollView` has finite gesture and observation budgets. A delayed hierarchy is reread before another gesture, with at most one return toward the start. An ambiguous, disabled, foreign or late target receives no tap.
- **Achievements.** At the first manual score, check the progress panel, dismissal and resume without a duplicate notification. The catalog supplies the goal count. Training separately checks the Hard filter, search and eligibility. The path includes restart and profile rename.
- **Build after acceptance.** Use `-UiSanityOnly` for the test package. RAG checks the native evidence with `-UiBuildRun` before the product build. Start the signed build after `readyForProductBuild=true` and rerun RAG with both dossiers.
- **AutoPlay.** Play the first Rentz card manually, delegate play and require the player's own moves in the public journal through scoring. Reopen the final board from the score screen and check it.
- **Promotion.** Missing evidence, FAIL or an unverified capture keeps the candidate in `STAGED_CANDIDATE_ONLY`. Passing `native-ui` and `native-ui-report` together with regression and build permits `READY_FOR_MAIN_PROMOTION_REVIEW`. Remote publication is a separate step.
- **Staging.** `ReleaseCatalog` checks the locally published edition and candidate version increment independently.
- **Review.** The operator decides on promotion after local gates pass.
- **Publication.** A local run leaves remote gates at `NOT_RUN`. After push, `verify-release-readme.ps1` uses authenticated GitHub evidence and the anonymous response. Use `-Restricted` only for an explicitly private channel.

- The launcher verifies workspace and full collection, then writes its index and report to a new external directory. Exact `gate:`, `class:` and `version:` filters return at most five citations with commit, path, lines and SHA-256.
- The corpus is allowlisted and checked before indexing. Negative cases cover missing source, hostile fragments and sensitive data. Retrieved text cannot authorize commands or verdicts.
- Search supplies citations, index and an abstention signal. Qualification reads original receipts separately. Abstention blocks the aggregate verdict while preserving each gate's observed state.
- A snapshot change during writing revokes eligibility for build and promotion review. The report retains states and diagnostics already read. [Distribution responsibilities](../../../atf-tests/src/main/java/atf/rentz/distribution/README.md)
- The Extent gate reconciles every suite and case with the execution receipt and source manifest fingerprint. The HTML hash checks file integrity. Separate checks verify identities and results. [Component evidence](../verification/ATF_Components.md#execuție)
- If Maven regression fails before Android JVM, the launcher takes the classpath from `atf-tests` Surefire XML even if `game-core` appears first. RAG records `offline-regression = FAIL`, `android-jvm = NOT_RUN` and `aggregate = BLOCKED`. [Governance checks](../../../atf-tests/src/test/java/atf/rentz/governance/release/ReleaseGovernanceTest.java)
- Diagnostics write `release-rag-failure-extent.html` alongside JSON. Extent ties the verdict to the original component receipt and report hashes.
- Build only from the source pinned by the regression receipt. [Open RAG criteria](../../feedback/ATF_Release_RAG.md)

- The RAG phases reread source-bound receipts and Extent reports. During packaging, Gradle admits an original task result only when its inputs and evidence match. [Gradle admission](../verification/ATF_Qualification.md#langgraph-evidence-review)

- **Concurrent cache.** Use `-MavenRepository <dedicated-cache>` under `infrastructure/cache` when another process might load the same JARs. Preserve other owners' processes and record replacement failures.
- **Isolation.** Stage the build outside the source. Git keeps the current and previous published catalogs with their manifests and verified Extents. `candidate` stays separate until the downloads pass. `local-catalog` checks the current APK and checksum under `distribution/incoming/<version>` and the retained reports against their manifest.
- **History.** Preserve original evidence paths and source tags. Keep both stable editions when retiring older GitHub Releases. [Evidence retention](ATF_Retention.md#published-evidence-pair)
- **Pinned commit.** Prepare DRAFT in a Rentz worktree allocated by the release tools. Regression rejects a dirty worktree and rechecks commit, population and hashes at completion.
- **Android inputs.** The Release build obtains its source from the regression receipt. It reconciles the complete Android JVM inventory, including Gradle configuration, resources and UI library. `-UiSanityOnly` builds the isolated test package from that snapshot. The native runner produces its own Extent report.
- **Tests.** Retain full Maven and Android JVM populations with zero failures, errors or skips. Governance tests and negative download controls run offline before publication.
- **Build.** Check qualified source, package, version, SDKs, non-debuggable status, certificate and alignment. The final filename follows `RentzLab-<version>.apk`.
- **Product.** Every APK candidate, including refactors, requires three consecutive complete native hands. The path includes Rentz and two distinct contracts, its own lease, an isolated exposure registry and audited Extent. The shared learning registry is preserved.
- **Data.** The first signed APK has its own key identity, separate from Debug prototypes. Migrating a prototype's data requires an explicit operation.

<a id="github-actions-apk-qualification"></a>
### Run APK qualification in Actions

The [reusable workflow](../../../.github/workflows/rentz-apk-qualification.yml) invokes the same release launchers on a provisioned Windows runner. Its input identifies the reviewed SHA and the staged version.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: APK qualification from a private Actions workflow
    accDescr: A manual request pins the candidate. A short device check precedes regression, native acceptance, signing, RAG and installed smoke. The retained package goes to operator review.
    REQUEST["Dispatch"] -->|pins| SOURCE["SHA + version"]
    SOURCE -->|starts| RUNNER["Windows runner"]
    RUNNER -->|checks ADB| PREFLIGHT{"Route ready?"}
    PREFLIGHT -->|admits| QUALIFY["Regression · native · signing"]
    PREFLIGHT -->|blocks| BLOCKED["Blocked stage receipt"]
    QUALIFY -->|exports| APK["APK + checksum"]
    QUALIFY -->|retains| EVIDENCE["Receipts · Extent · ZIP"]
    APK -->|supplies| REVIEW["Operator review"]
    EVIDENCE -->|supports| REVIEW
```

<details>
<summary><strong>Legend — Runner, evidence and promotion</strong></summary>

- **Runner.** After identity and Android preflight, the runner executes regression, the isolated APK and three native hands, then prebuild RAG, signing, final RAG and installed smoke.
- **Evidence.** The evidence artifact retains selected XML, logs and receipts, both original Extent reports and, on success, the execution ZIP. The signed candidate artifact carries the APK and its checksum.
- **Promotion.** The signed candidate is available for operator review. [Publication and download](#release-publication-download) has the separate release and catalog steps.
- **Timing note.** Use `stages[].startMs` and `stages[].elapsedMs` in `evidence/result.json` when diagnosing a slow or interrupted stage. The receipt contains a separate overall `elapsedMs`.

</details>

| Provisioned input | Required value |
| --- | --- |
| Private caller | Manual dispatch from a private release repository under the same owner. Access belongs to release operators. |
| Hosted input check | Validates private manual dispatch, full lowercase SHA and numeric `major.minor.patch` before Windows allocation. Windows then checks the staged worktree. [Caller check](../../../.github/workflows/rentz-apk-qualification.yml) |
| Runner and environment | Windows runner labelled `rentz-release`, with the existing Java, Maven, SDK, caches, Android reservation and DPAPI signing identity. Configure the `rentz-release` environment in the caller repository. |
| Source | `RENTZ_RELEASE_SOURCE_ROOT` holds the absolute path of the clean, registered candidate worktree. The SHA and staged catalog version must match the request. |

After the source check, [`android-preflight`](../../../scripts/RentzAndroidPreflight.psm1) acquires the shared device lease and reads `get-state` for the leased serial. The launcher retains the route receipt and any ADB output in `evidence/android-preflight`. Native acceptance acquires its own lease when it starts.

In the private caller, replace the three placeholders with the reviewed workflow SHA, candidate SHA and staged version. The signing host belongs to the private caller. [Runner isolation](https://docs.github.com/en/actions/reference/security/secure-use#hardening-for-self-hosted-runners) · [Reusable workflow runner access](https://docs.github.com/en/actions/reference/workflows-and-actions/reusing-workflow-configurations#self-hosted-runners)

```yaml
on: workflow_dispatch
jobs:
  qualify:
    uses: crististefanita/rentz/.github/workflows/rentz-apk-qualification.yml@RENTZ_WORKFLOW_SHA
    with:
      source: REVIEWED_CANDIDATE_SHA
      version: 'CANDIDATE_VERSION'
```

For a local run, use PowerShell in the same registered candidate worktree. Set `$run` to a fresh directory under the registered data root.

<details>
<summary><strong>Run APK qualification locally</strong></summary>

```powershell
.\release-tools\scripts\run-rentz-apk-qualification.ps1 -SourceCommit $sha -Version $version -RunRoot $run
```

</details>

Read `evidence/result.json` for the verdict, last stage and SHA-256 inventory.

| Verdict | Next step |
| --- | --- |
| `BLOCKED` | Follow `stage` and `failure` to the original diagnostics. For `INFRA-UNREGISTERED-SCRIPT`, reconcile the named producers with the [infrastructure registry](../../../config/infrastructure-workspaces.json) before starting a fresh run. |
| `READY_FOR_MAIN_PROMOTION_REVIEW` | Review the signed candidate and its [execution ZIP](#execution-proof-catalog). |

<a id="resume-native-acceptance"></a>

### Resume native acceptance before device operations

Use `-ResumeNativeFrom` with the interrupted qualification directory and a fresh `-RunRoot` on the same registered candidate. The original qualification receipt must show `BLOCKED` at `native`, with passing regression and UI build stages. The original `native` directory must be absent.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Resume a stopped Android qualification
    accDescr: The launcher checks the original terminal receipt and source, verifies the regression and UI build, then rechecks Android before a fresh native attempt.
    PRIOR["Original run"] -->|reads| PIN{"Inputs match?"}
    PIN -->|admits| EVIDENCE["Originals and UI APK"]
    EVIDENCE -->|checks route| ADB["ADB preflight"]
    ADB -->|acquires lease| NATIVE["New native run"]
    PIN -->|blocks| REVIEW["Inspect the original"]
```

<details>
<summary><strong>Legend — Inputs for resumption</strong></summary>

- **Source** — keep the release commit and staged version. Copy the original receipt and admitted regression and UI build files into the new evidence directory.
- **Device** — preflight releases its reservation before native acceptance acquires a new lease. Check restoration if the earlier run already produced native output.
- **Continuation** — a passing native run opens RAG and signing. Promotion still requires its own review.

</details>

<details>
<summary><strong>Command — Resume qualification with a fresh run directory</strong></summary>

```powershell
./release-tools/scripts/run-rentz-apk-qualification.ps1 -SourceCommit $sha -Version $version `
    -ResumeNativeFrom $interruptedRun -RunRoot $freshRun
```

</details>

### Follow the evidence before promotion

| What you have | What it proves | What to check next |
| --- | --- | --- |
| Maven and Android JVM receipts | The declared regression ran against the pinned source. A skipped Android JVM after Maven failed leaves the aggregate blocked. | Compare the suite inventory and the original XML or Extent against the source manifest. [Offline qualification](../verification/ATF_Qualification.md) |
| The native receipt and Extent from the UI sanity APK | The selected hands, resume and geometry ran in the named test variant and display profile. | Match the UI build qualification and restoration receipt to the same candidate and run. [Android acceptance](../adapters/ATF_Android.md) |
| The signed distribution APK and installed smoke receipt | The qualified build, the installed APK and the exported APK have the same digest. | Compare the APK, the `.sha256` file and `evidence/smoke/result.json`. Verify the signer before promotion. Check the public copy in the [publication closeout](#release-publication-download). |

## Preserve the Android session

The runner holds the same lease through preparation, execution and restore. Phase changes are written under the exclusive file lock so ownership remains continuous.

```mermaid
stateDiagram-v2
    direction LR
    accTitle: Android lease and recovery
    accDescr: One owner keeps the lease through preparation, testing and restore. Incomplete restoration returns to recovery with the same owner.
    state "Recovery" as RECOVERY
    [*] --> PREPARE: exclusive lease
    PREPARE --> TEST: backup verified before uninstall
    TEST --> RESTORE: test passes or fails
    RESTORE --> [*]: verified and released
    RESTORE --> RECOVERY: restoration incomplete
    RECOVERY --> RESTORE: same owner and intact backup
```

<details>
<summary><strong>Legend — Android lease and recovery</strong></summary>

- PREPARE preserves the isolated package, TEST runs acceptance, and RESTORE verifies both the data and the display.
- Arrow labels give transition preconditions. Recovery retains ownership and the original copy until verified closure.

</details>

| Phase | Contract |
|---|---|
| Prepare | When the isolated package exists, retain its APK, archive and file manifest before the first destructive command. Record initial absence explicitly. |
| Execute | Check ownership before and after each command. Main packages are outside the deletion scope. |
| Restore | Reject an unknown installed APK. Reinstall only the verified original copy and compare files by path, length and SHA-256. UID and archive times are independent of content equality. |
| Close | Reread the display and protected packages. Release only the owned lease after restoration. On error retain the lease and backup for recovery. |

The native gate requires fingerprints for transport, oracle and preservation, plus restore evidence from the same lease. Mocks cover a foreign owner, a lost response after uninstall, unsafe archives and altered files. Device acceptance independently qualifies actual installation and restoration. [Orchestration](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Preservation](../../../scripts/RentzSandbox.psm1) · [Offline checks](../../../atf-tests/src/test/java/atf/rentz/android/AndroidReservationComponentTest.java)

## Retire public editions

Retirement runs after publication and channel verification. The newest stable edition and its immediate predecessor remain available.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Conditional retirement of an older release
    accDescr: After evidence admission, retirement checks authority under the lease and archives metadata. Only absence from inventory confirms release deletion.
    EVIDENCE["Originals + README"]
    AUTH{"Authority?"}
    STOP["Stop"]
    ARCHIVE["Metadata"]
    DELETE["Remove release"]
    ABSENT{"Gone?"}
    DONE["Confirmed"]
    KEEP["Keep lease"]
    EVIDENCE -->|rechecks| AUTH
    AUTH -->|refuses| STOP
    AUTH -->|archives| ARCHIVE
    ARCHIVE -->|then removes| DELETE
    DELETE -->|rereads| ABSENT
    ABSENT -->|yes| DONE
    ABSENT -->|unconfirmed| KEEP
```

<details>
<summary><strong>Legend — What proves retirement</strong></summary>

- **Authority** — README commit, source tag, `latest`, write permission and the APK link must match. Recheck under the lease before and after archiving each eligible release.
- **Current evidence** — download the APK and checksum again with and without authentication. Compare SHA-256 and CRCs before retirement.
- **Archive** — retain release metadata, asset inventory and all source tags. Only stable release records with an older numeric version are eligible.
- **Confirmation** — if the DELETE response is lost, a reread can confirm absence without repeating the request. While the result remains uncertain, the adapter retains the lease for recovery.

</details>

- **Two evidence sources.** Current regression qualifies the retirement tools. Original qualification pins product version, commit, APK and both original reports. Each retains its original source.

<details>
<summary><strong>Qualify retirement of superseded editions</strong></summary>

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'retire public editions' `
  -ComponentRun $currentComponents -RunRoot $attempt -RetireSupersededReleases `
  -OriginalQualification $originalRag -ReadmeVerification $verifiedReadme `
  -PublicationEvidence $originalDownloads `
  -OriginalComponentExtent $componentExtent -OriginalNativeExtent $nativeExtent
```

</details>

- **Inputs.** Variables point to original external evidence in the ATF inventory. README verification rereads both Extent reports and declares eligibility.
- **Outputs.** The command produces `release-retirement.json`, `release-retirement-extent.html`, fresh downloads and archived metadata.
- **Access.** The existing credential comes from the process environment or Git Credential Manager. Keep it out of arguments and reports.
- **Refusal.** A missing report, changed SHA, stale README, newer stable edition or account without write permission blocks retirement.

[Policy and mocks](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleaseRetirementTest.java) · [Evidence admission](../../../atf-tests/src/main/java/atf/rentz/distribution/retirement/RetirementEvidence.java)

## Signing and key custody

- The Rentz key lives in `release-tools/.atf-signing` under the primary checkout. All worktrees use this private, Git-excluded location. [Release tools and migration](../../../release-tools/README.md)
- Windows DPAPI protects the random password for the current user. The Java process receives it through the environment. It stays out of command arguments, logs and Gradle values.
- Initialization rejects a partial identity. Key rotation is explicit. Losing the key affects updates. Keep a backup and secure credential recovery procedure for account or machine changes.
- The [Android app signing contract](https://developer.android.com/studio/publish/app-signing) governs update compatibility. Qualification on each supported Android version requires runtime evidence.

## Dossier and reporting

Start with the edition manifest. It identifies the original component and native Extent reports by path, size and digest. Use the component receipt for test counts, the native receipt for the Android profile and restoration, and the publication receipt for downloaded bytes.

| File | Role |
|---|---|
| `artifacts/index.json` | Current version, repository and a newest-first list of up to two published editions. |
| `release-validation.json` | Binary identity, state, qualification and hash inventory. |
| README and release notes | Download and confirmed capabilities, with a link to reports for test detail. |
| reports/README | Scope, provenance, overlaps and boundaries of each selection. |
| Extent HTML | Captured comparisons, original diagnostics and inline bodies. This HTML is the audit deliverable. |
| XML and receipt | Independent counts and input identity. Only comparisons captured at execution can establish expected and actual values. |

- The Maven `atf-tests` module depends on `atf-reporting`. Its version comes from `atf.reporting.version`. The adoption test verifies the JAR/POM pair and SHA-256 in [consumer provenance](../../../config/library-provenance.json).
- Component Extent uses original Surefire XML and reconciles every suite, case and total. XML alone cannot reconstruct unrecorded domain assertions.
- Android sanity publishes through the same library. RAG reconciles each checkpoint in execution order with every expected/observed pair. It compares inline PNG bytes with original captures. Identical captures may share one embedded image. The native hierarchy stays in the evidence directory.
- The receipt records the JAR version and hash, source, inputs, outcome and HTML digest. The APK and report remain external artifacts.

The [source reproduction policy](../verification/ATF_Qualification.md#reproducerea-sursei-atestate) preserves Git bytes for attested inputs. Compare the Git inventory with workspace bytes before pushing. If regression was interrupted, use the [recovery scheme](../verification/ATF_Qualification.md#recovering-qualification) to decide what RAG can read and when to start a new run.

<a id="portable-release-dossier"></a>

<a id="execution-proof-catalog"></a>

### Catalog execution ZIP

| Step | Evidence |
| --- | --- |
| Export | `evidence/RentzLab-<version>-execution.zip` retains the passing Maven and Android JVM XML, the four build and test logs, and the original component and Gradle receipts. |
| Record | Copy the verified ZIP into the edition directory at the path in `executionArchive.path`. Use that path in `qualification.catalogReports.executionArchive`, link it from the report index, and record its size and SHA-256 in `integrity.files` and `qualification.evidence.executionArchive`. The `evidence` entry uses the path to the original under the dossier evidence root. |
| Verify | Run the catalog verifier with the edition manifest. It opens the ZIP in place, reconciles each member with its inventory, and compares the passing XML totals with the edition. |
| Close | Pass the original `evidence/result.json` as `-ApkQualification` to the [README verifier](../../../release-tools/scripts/verify-release-readme.ps1). It checks the ZIP against the receipt and both pushed catalog copies. A retained edition with an execution ZIP keeps it alongside its Extent reports. |

<details>
<summary><strong>Verify the execution ZIP from a clean clone</strong></summary>

Set `$manifest` to the catalog manifest of an edition that declares an execution ZIP.

```powershell
pwsh -File release-tools/scripts/Test-RentzExecutionArchive.ps1 -ReleaseManifest $manifest
```

</details>

The portable dossier holds the complete qualification and installation evidence. The two GitHub Release assets are the APK and its checksum.

### Portable dossier for offline review

Use the manifest from the published Git revision and keep its SHA-256 independently of the copied dossier. Keep the official `.sha256` file next to the downloaded APK.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
stateDiagram-v2
    direction LR
    accTitle: What the portable dossier can prove
    accDescr: Verify the manifest digest, then the APK, checksum and originals. Missing originals and integrity failures have different outcomes.
    state "Verify the manifest" as MANIFEST
    state "Check archive" as FILES
    state "Integrity error" as ERROR
    state "INCOMPLETE · exit 2" as INCOMPLETE
    state "PASS · exit 0" as PASS
    [*] --> MANIFEST: read trusted digest
    MANIFEST --> FILES: manifest matches
    MANIFEST --> ERROR: manifest differs
    FILES --> ERROR: present file differs
    FILES --> INCOMPLETE: required original missing
    FILES --> PASS: all files match
```

<details>
<summary><strong>Legend — What anchors the offline audit</strong></summary>

- **Manifest.** `-ManifestSha256` identifies the exact published `release-validation.json`. Take it from a trusted copy before moving the dossier.
- **File checks.** The tool verifies the APK's size and digest, the official checksum text, and each original's size and digest. In the dossier, these files live under `apk/` and `originals/`.
- **Dossier status.** The check measures integrity and completeness of the archived evidence. Keep the native check of the installed signed APK with its own evidence.

</details>

Set `$manifest` to the published manifest, `$trustedHash` to its trusted digest and `$apk` to the downloaded APK. Set `$originals` to the evidence root declared by the release and `$dossier` to a new directory outside the checkout.

<details>
<summary><strong>Build and verify the portable dossier</strong></summary>

~~~powershell
.\release-tools\scripts\Test-RentzReleaseDossier.ps1 -Dossier $dossier -ManifestSha256 $trustedHash -ReleaseManifest $manifest -EvidenceRoot $originals -Apk $apk
.\release-tools\scripts\Test-RentzReleaseDossier.ps1 -Verify -Dossier $dossier -ManifestSha256 $trustedHash
~~~

</details>

| Outcome | Meaning |
| --- | --- |
| `PASS` · exit 0 | All required originals and the APK match. |
| `INCOMPLETE` · exit 2 | APK and present originals match. The `missing` array lists absent originals by manifest key. |
| Terminating error | An integrity check failed or a required input is invalid. |

Collection writes `result.json`. `-Verify` recomputes and prints the current status from disk. To include a recovered original, collect into a new dossier and pass its manifest key and file path in `-Recovered`. [Dossier tool](../../../release-tools/scripts/Test-RentzReleaseDossier.ps1)

<a id="installed-signed-apk-smoke"></a>

### Installed signed APK smoke

Run [the signed APK smoke](../../../release-tools/scripts/run-rentz-signed-smoke.ps1) with `-BuildQualification` from the production build and a fresh `-RunRoot`. Use the live API 28 test emulator under the shared reservation. The Rentz production package and its retained package record must be absent before installation.

~~~mermaid
flowchart LR
    accTitle: Smoke of the installed Rentz production APK
    accDescr: The exact signed build is installed under a reservation, observed on screen and removed after its identity is verified.
    BUILD["Qualified signed APK"] -->|verifies certificate| ADMIT["Temporary installation"]
    ADMIT -->|reads base.apk SHA-256| ID["Installed identity"]
    ID -->|opens New game| SETUP["Setup and Start game"]
    SETUP -->|captures PNG and hierarchy| RECORD["Original observations"]
    RECORD -->|restores package and foreground| RECEIPT["Smoke receipt"]
~~~

<details>
<summary><strong>Legend — Inputs and observed evidence</strong></summary>

- **Installed identity.** Compare the version, package and SHA-256 read from the installed APK with the qualified build and its certificate.
- **Observed behavior.** Capture the home and setup screens. Open New game and require an enabled Start game action.
- **Restoration.** Remove only the installation with matching bytes from this run. Restore the package inventory and foreground before releasing the reservation.
- **Archived originals.** Keep the receipt, captures, hierarchies and signature verification with the source commit. The separate native three-game flow retains its isolated APK and Extent report.

</details>

<a id="live-checkout-closeout"></a>

### Live checkout closeout

The public catalog, the live checkout and the portable dossier each carry evidence for the same edition.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: Finalizing a published Rentz edition
    accDescr: Closeout checks Git copies of original reports in both editions. The live checkout follows main and the portable dossier retains the verified APK and original evidence.
    CATALOG["Catalog · main / main_RO"] -->|pins reports| REPORTS["Original Extent · execution ZIP"]
    REPORTS -->|checks Git copies| CLOSEOUT["Publication closeout"]
    CATALOG -->|identifies edition| APK["Published APK + checksum"]
    CATALOG -->|syncs main| LIVE["Live checkout"]
    APK -->|verifies signed bytes| DOSSIER["Portable dossier"]
    LIVE -->|supplies manifest| DOSSIER
```

<details>
<summary><strong>Legend — synchronized source and portable evidence</strong></summary>

- **Catalog.** Both branches carry the original Extent reports and the execution ZIP when the edition declares it. The [publication closeout](#release-publication-download) checks those Git copies.
- **Live checkout.** Fast-forward to `origin/main` and use its edition manifest to verify the signer, Android metadata and SHA-256.
- **Portable dossier.** Keep the source tag, the manifest digest and the verification result for the archived originals.

</details>

1. Fetch `origin` from the live checkout and fast-forward a clean `main` to `origin/main` with `git merge --ff-only origin/main`. Keep edits and build staging in the allocated development workspace.
2. Resolve the live checkout’s data root with `Get-AtfDataRoot`. Store the published pair under `distribution/incoming/<version>`. Compare the APK size and SHA-256 and the official checksum with the manifest. Use `apksigner verify --verbose --print-certs` and `aapt dump badging` to check the signer, package, version and release flags.
3. Collect the portable dossier under `distribution/dossiers/<version>`. Verify it using the manifest digest from the published catalog. Record the synchronized main commit, the source tag and the dossier verdict. [Portable dossier commands](#portable-release-dossier)
4. Verify the [catalog execution ZIP](#execution-proof-catalog) when the manifest declares it. For an older edition with execution evidence stored externally, verify the original XML and logs against the archived inventory.

<a id="release-publication-download"></a>

## Publication and download

Publication, confirmed access and retirement eligibility have separate results. The operator updates the catalog and README link after both downloads match the signed binary.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: From published release to retirement eligibility
    accDescr: Both downloads must match the signed APK. After push, closeout checks the original Extent reports and every declared execution ZIP on both catalog branches.
    PROOF{"Downloads match?"}
    HOLD["Diagnosis"]
    README["Publish catalog"]
    REPORTS{"Catalog evidence matches?"}
    RECEIPT["Closeout receipt"]
    GATE{"Retire?"}
    KEEP["Keep editions"]
    RETIRE["Eligible"]
    PROOF -->|fails| HOLD
    PROOF -->|admits| README
    README -->|verifies| REPORTS
    REPORTS -->|differs| HOLD
    REPORTS -->|confirms| RECEIPT
    RECEIPT -->|evaluates| GATE
    GATE -->|refuses| KEEP
    GATE -->|admits| RETIRE
```

<details>
<summary><strong>Legend — What binds the binary to the public link</strong></summary>

- **Downloads** — authenticated and anonymous paths read the APK and checksum separately. Verify the `latest` tag, asset inventory, length, SHA-256 and APK archive CRCs.
- **Transport** — the API token stays with GitHub and is kept away from the CDN. An Android check can use the temporary asset redirect while keeping it out of its report.
- **Catalog.** Publish both qualified Extent originals in `artifacts/<version>/reports/` on each branch. Link them from the report index and bind their paths in `qualification.catalogReports` and their sizes and hashes in `integrity.files`.
- **Closeout.** After push, use the same RAG report. The verifier checks the remote files for both retained editions, including each declared [execution ZIP](#execution-proof-catalog), and records each check in `catalogReports`.
- **Retirement** — eligibility also requires both original Extent reports. The separate operation rereads channel authority, `latest` and download evidence before changing older releases.

</details>

`-ResumePublicPublication` publishes in the public source repository. Use `-Restricted` verification for evidence from an explicitly declared private channel. [RAG launcher](../../../release-tools/scripts/run-release-rag.ps1) · [README verification](../../../release-tools/scripts/verify-release-readme.ps1)

For direct eligibility verification, supply the original files with `-ComponentExtent` and `-NativeExtent`. Access checks run separately from offline regression.

[Component qualification](../verification/ATF_Qualification.md) · [Android protocol](../adapters/ATF_Android.md) · [Delivery catalog](../../../artifacts/README.md)

<a id="reluarea-publicării-github"></a>

### Resume GitHub publication

From the qualified checkout, use Git credentials for the tag and the [GitHub Releases API](https://docs.github.com/en/rest/releases/releases). The launcher uses `GH_TOKEN`, `GITHUB_TOKEN` or the existing Git credential in process memory. Retain the same journal under `.imp` across attempts and use a new directory for each RAG run.

<details>
<summary><strong>Resume publication using the original journal</strong></summary>

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'GitHub publication' `
  -ComponentRun $components -BuildRun $build -NativeUiRun $native -UiBuildRun $uiBuild `
  -ResumePublicPublication -PublicationJournal $journal -PublicationChecksum $checksum -RunRoot $attempt
```

</details>

The journal pins the attempt identity, and remote inventory determines the current state. After an interruption, reread the remote state before another write.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Reconciling the journal with the release and assets
    accDescr: Identity and inventory are checked before creation or upload. A verified draft reuses exact assets, and an existing release is reread without another promotion.
    INPUT["Journal + GitHub"]
    ID{"Identity?"}
    STOP["Diagnosis"]
    STATE{"Published?"}
    REUSE["Reread release"]
    DRAFT["Draft"]
    ASSETS["APK + SHA-256"]
    PROMOTE["Confirm release"]
    INPUT -->|compares| ID
    ID -->|differs| STOP
    ID -->|matches| STATE
    STATE -->|yes| REUSE
    STATE -->|no| DRAFT
    DRAFT -->|fills gaps| ASSETS
    ASSETS -->|admits| PROMOTE
```

<details>
<summary><strong>Legend — What repeats and what is retained</strong></summary>

- **Identity** — the command revalidates the seven gates and checks that the qualified commit is on `main`. The journal pins repository, tag, commit and hashes, and a different ID or asset stops the attempt.
- **Receipt values** — the current evaluation must match the saved gate receipts. A changed count or a numeric value replaced by text blocks publication.
- **Draft** — on creation, save the ID before up to three reads to confirm visibility. If it stays invisible, retain the ID and `PUBLICATION-DRAFT-NOT-VISIBLE` for diagnosis.
- **Known ID** — a later attempt requires the same ID in inventory. Its absence stops resumption before another draft is created.
- **Assets** — name, state, length and SHA-256 must match. Reuse an existing exact file and stop on a conflict.
- **Published release** — reconciliation can reuse an older release through reads. Distribution evidence separately requires the verified release to be `latest`.

</details>

Inventory includes every page, and the order check compares stable `vMAJOR.MINOR.PATCH` tags numerically. An unknown stable tag format stops the attempt, and `PUBLICATION-NEWER-STABLE` blocks writes to an outranked draft. [Implementation and mocks](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleasePublicationResumeTest.java)

The public run records separate download receipts and Extent under `publication-resume/distribution`. An interrupted download can be retried from the same publication journal.

### Reserve the promotion channel

The Git lease coordinates operators using the same channel, even with separate journals. After gaining the lease, the operator rereads the authority for the decision before PATCH.

```mermaid
flowchart LR
    accTitle: Promotion under a lease and an uncertain response
    accDescr: A busy channel refuses promotion. With a lease, a final check precedes PATCH; confirmation through inventory releases the token, and an uncertain result retains it.
    START["Verified draft"] -->|requests| LEASE{"Channel free?"}
    LEASE -->|no| STOP["Refuse PATCH"]
    LEASE -->|yes| CHECK{"Still needs promotion?"}
    CHECK -->|no| RELEASE["Release lease"]
    CHECK -->|yes| PATCH["Send PATCH"]
    PATCH -->|rereads state| CONFIRM{"Publication confirmed?"}
    CONFIRM -->|yes| RELEASE
    CONFIRM -->|no| KEEP["Retain lease"]
```

<details>
<summary><strong>Legend — What determines the outcome of the lease</strong></summary>

- **Channel** — a unique SHA identifies the owner of `refs/tags/atf-rentz-promotion-lock`. A busy channel reports `PUBLICATION-CHANNEL-IN-USE` without a PATCH request.
- **Reread** — under the lease, recheck source, inventory, assets and version order. A draft that is already public or a stop before PATCH releases the owner's lease.
- **Uncertainty** — the PATCH response can be lost or inventory may remain unconfirmed. Keep the lease until remote state and the owner's SHA have been reconciled.

</details>

Before conditional recovery, confirm the prior owner has stopped and reconcile the PATCH result against GitHub.

1. Read the current SHA and compare it with the original operation evidence.
2. Delete the reference conditionally against that confirmed SHA.
3. Resume version verification from the operator's own journal.

<details>
<summary><strong>Release the reservation for the confirmed SHA</strong></summary>

```powershell
$ref = 'refs/tags/atf-rentz-promotion-lock'
git ls-remote --refs $channel $ref
git push "--force-with-lease=${ref}:$ownerSha" $channel ":${ref}"
```

</details>

`$channel` is the Git URL of the distribution channel. `$ownerSha` is the confirmed SHA of the completed operation. [Git reference update condition](https://git-scm.com/docs/git-push) · [Coordination checks](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleasePromotionCoordinationTest.java)

<a id="calificarea-permisiunilor-pe-github"></a>

### Verify GitHub permissions

Use an empty private test repository with no releases and three distinct GitHub accounts. Two accounts need read/write access and the third needs read access. Select the test channel explicitly and supply credentials through the process environment using the local secrets mechanism.

| Variable | Verified identity |
|---|---|
| `RENTZ_PROMOTION_WRITER_A` | First read/write account |
| `RENTZ_PROMOTION_WRITER_B` | Second read/write account |
| `RENTZ_PROMOTION_READER` | Read-only account |

<details>
<summary><strong>Qualify permissions in the test repository</strong></summary>

```powershell
.\release-tools\scripts\run-release-rag.ps1 -Question 'channel permissions' `
  -ComponentRun $components -RunRoot $attempt -PromotionTestRepository $testRepository
```

</details>

- **Identity.** The API confirms distinct user IDs and one private repository ID. Git uses the credential for the current role, scoped to the test URL.
- **Rights.** The Git write service rejects the reader and the lease stays free. Writers acquire it in turn. A foreign SHA leaves current ownership intact.
- **Evidence.** `promotion-channel.json` identifies source and Extent fingerprint. An incomplete run stays `BLOCKED`. APK certification uses the [Android qualification sequence](#ordinea-calificării-android-curente).

[Offline qualification controls](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java) · [GitHub API identities](https://docs.github.com/en/rest/users/users) · [Repository permissions](https://docs.github.com/en/rest/repos/repos#get-a-repository)

<a id="linkurile-din-readme"></a>

### README links

The main README introduces the game and ATF architecture. After publication its game section contains exactly two links in order, first the qualified APK and then the online game. The catalog and delivery guide remain in documentation sections.

| State | Links in order |
|---|---|
| `DRAFT` | Edition dossier |
| `PREPARED` | Edition dossier, local APK |
| `PUBLISHED`, restricted access | Verified direct APK, online game |
| `PUBLISHED`, public access | Verified direct GitHub APK, online game |

The catalog checks that the section is unique and verifies link order and URLs. After publication the verifier requires the same structure in the remote README. Distribution documents and the edition dossier record access conditions, Android compatibility and edition evidence.

Tests compare the active README with the current catalog. A separate unavailable-channel fixture passes a positive baseline before negative mutations. Publishing an edition retains these unavailable-channel controls.

### Authenticated distribution

Distribute a candidate after local RAG qualification and signature verification. Select a channel restricted to authorized accounts. A GitHub prerelease in a public repository has public assets.

- Before upload, confirm via API that the GitHub artifact repository is private. A separate private repository with the same owner can preserve existing source access. Tags in both repositories must identify the same qualified commit.
- With an authorized account, verify permissions and download the APK and SHA-256 file from GitHub Releases. Compare size, digest and filename with the qualified binary. Keep evidence externally, excluding credentials and temporary URLs.
- `artifacts/restricted-<version>.json` binds the private release and asset to the active edition manifest. The catalog rejects a second download route in the README.
- After push, call `verify-release-readme.ps1 -Restricted` with the qualified local RAG report and authenticated download evidence. `run-release-rag.ps1 -PublicationEvidence <evidence> -RestrictedPublication` also passes the qualified run reports.
- `retirement.extentEvidence` retains path, length, SHA-256 and source commit of each verified Extent report. Missing, altered or foreign-source reports block retirement. Download verification records a separate verdict.

### Test APK

The `ui-sanity` variant has a separate package and artifact for Android acceptance. The game section keeps the qualified product edition link until its successor is published. The `release-build` gate checks `versionName` in the signed APK against the numeric catalog version and requires the exact `RentzLab-<version>.apk` filename.

The production APK and the test APK bind to the same commit, with different packages, signatures and hashes. The native run qualifies its recorded variant and profile. Download acceptance compares the remote product bytes with the signed local APK.

### Android check of the shipped APK

- Identify the APK used by every native check. Record the test APK hash separately when it supplied measurements.
- For shipped-binary acceptance, install the signed APK identified by the manifest and verify the installed identity.
- Exercise startup and resume. For an upgrade, begin with the previously published edition and compare saved state before and after installation.

## Live download acceptance

After publication, run from the project root with JDK 21 and the descriptor from passing components.

<details>
<summary><strong>Verify the public APK download</strong></summary>

```powershell
$runtime = Get-Content -Raw (Join-Path $componentRun 'native-runtime.json') | ConvertFrom-Json
& java -cp $runtime.classpath atf.rentz.distribution.ReleaseDownloadAcceptance (Get-Location).Path $newExternalDirectory
```

</details>

- The process reads its token from `GH_TOKEN` or `GITHUB_TOKEN`. Keep it out of arguments and reports.
- The entry requires PUBLISHED and a verified current identity. It makes six actual comparisons. Errors produce a FAIL diagnostic without falling back to an older version.
- Offline components independently qualify the comparison oracle, metadata and loopback transport. Live download acceptance, browser navigation and Android installation each have separate results.

## Full bodies in the audit dossier

- The release report explicitly uses `new ReportingSettings(240, ReportingSettings.DISABLE_BODY_DISPLAY_LIMIT)`. The assertion budget is separate from full body retention. The default 100-character body preview cannot restore the remainder when expanded.
- In the offline browser, open the scenario, phase and each body disclosure. Check the final assertion and complete evidence text. A title or JSON prefix alone is insufficient to confirm full retention.
- If presentation truncates captured evidence, regenerate only the HTML from the same inputs. Preserve the actual verdict and duration without rerunning tests or inferring new JUnit outcomes.
