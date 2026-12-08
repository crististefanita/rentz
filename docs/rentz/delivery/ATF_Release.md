# Rentz Lab release and distribution

## At a glance

A Rentz Lab release identifies the signed Android APK, its build source, the gates it passed and the downloaded copy. Git holds the release dossier. GitHub Releases distributes the binary.

## States and responsibilities

| State | Criterion |
|---|---|
| DRAFT | Metadata and documents can be inspected. Binary and download qualification are pending. |
| PREPARED | Offline regression and native acceptance passed for the pinned candidate. The dossier binds the test build and original receipts to that source and verifies the signed distribution APK. |
| PUBLISHED | The tag identifies the qualified sources. The published release entry and the complete downloaded APK match the declared channel and signed artifact. |

<a id="calificarea-ios"></a>

Review a candidate in this order.

1. Identify the source and APK that entered qualification.
2. Match the original receipts to that candidate.
3. Compare the anonymous download with the published APK.

Use [qualification recovery](../verification/ATF_Qualification.md#recovering-qualification) when a run ends without a usable receipt.

## iOS qualification

The current catalog and RAG gates qualify the Android APK. An iOS delivery would require a native target, its own signed artifact and explicit qualification and distribution gates. [Extension criteria](../../feedback/ATF_Rentz.md#platforma-ios)

## Candidate version and staging

- `release/index.json` separates `currentVersion` from `candidate.version` and `candidate.versionCode`. Preparing a candidate preserves the product link.
- A release-worthy change, including a refactor, increments the minor version. The catalog permits unused minor versions. A compatibility break warrants the next major version. Increment `versionCode` and match Gradle.
- Prepare candidates and results in the allocated Rentz workspace outside the checkout. Reports and APKs reside under the data root configured through `RENTZ_DATA_ROOT`.
- Runners use registered external `components-<id>` workspaces with descriptors for owner, type, ID and `sourceRoot`. RAG accepts Android JVM staging only when every value matches the policy and pinned candidate.
- Promotion to `main` preserves the commit, manifest, reports, APK and checksum. Changed bytes require new qualification.
- After publication and access verification, promote the version to `currentVersion`, update the README and remove `candidate` when it equals the published edition.
- Review the exact bytes of `rentz-lab-app/app/build.gradle` and `release/index.json` in the [test-change register](../../../config/test-change-controls.json). Refresh the affected entries when staging the candidate and when promoting the published catalog. The [review procedure](../verification/ATF_Qualification.md#revizuirea-unei-schimbări-de-test) explains how to preserve the baseline and record the proof.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: From fixed source to a signed APK
    accDescr: The offline suite qualifies a pinned source. A separate Android test build supplies native evidence. RAG checks both before allowing the product build.
    GATES{"RAG verdict"} -->|admits| SIGNED["Sign APK"]
    GATES -->|blocks| BLOCKED["Keep diagnosis"]
```

<details>
<summary><strong>Legend — From fixed source to a signed APK</strong></summary>

- The same source identifies the regression, the test APK and the native receipt.
- Search supplies citations. Gate decisions read the original receipts and reports.
- A blocked gate preserves its diagnosis. A signed APK still needs publication and verified download.

- Run offline regression from the pinned source, then qualify the separate UI sanity APK by native execution. RAG checks both results before admitting the product build.

</details>

<a id="ordinea-calificării-android-curente"></a>

## Android qualification sequence

- Download the active edition's APK and checksum into `distribution/incoming/<version>` in the external store.
- Before regression, compare its size and SHA-256 with the manifest. The catalog reads those files under the external data root. Git retains documentation and the manifest.

Run from the project root in PowerShell 7 with JDK 21, Maven, the Android SDK and prepared caches. The variables below identify registered worktrees and external run directories.

```powershell
.\scripts\run-rentz-components.ps1 -Collection regression -SourceRoot $registeredWorktree
.\scripts\build-rentz-android.ps1 -UiSanityOnly -ComponentRun $passedRegression -RunRoot $isolatedBuild
.\atf-tests\tools\run-shared-ui-sanity.ps1 -BuildQualification (Join-Path $isolatedBuild 'ui-sanity-build-qualification.json') -ComponentRun $passedRegression -ConsecutiveSubgames -CompactConsecutive -RunRoot $nativeRun
.\scripts\run-release-rag.ps1 -Question 'gate:native-ui Rentz' -ComponentRun $passedRegression -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $prebuildRag
```

After `readyForProductBuild=true`, use the provisioned signing identity to build the product. The builder receives both acceptance dossiers and recalculates the verdict against the qualified source before Android staging and signing.

```powershell
.\scripts\build-rentz-android.ps1 -Configuration Release -ComponentRun $passedRegression -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $productBuild
.\scripts\run-release-rag.ps1 -Question 'gate:release-build Rentz APK' -ComponentRun $passedRegression -BuildRun $productBuild -UiBuildRun $isolatedBuild -NativeUiRun $nativeRun -RunRoot $finalRag
```

RAG reads the original evidence, applies the qualification checks and records its verdict.

- The Java evaluator receives the permanent `rentz_back/.imp` root derived from the Git common directory. `RENTZ_DATA_ROOT` may select this root or a descendant. Register the component workspace against the tested source. RAG checks the same root when reading Android JVM evidence, including invocations from another checkout.
- `READY_FOR_MAIN_PROMOTION_REVIEW` permits operator review.
- Publication and download checks have their own gates.

- **Local qualification** binds regression, Extent, Android JVM, build and required native acceptance to the same commit.
- **Android release path.** 3 complete hands, with Rentz first.

The native verifier derives the execution verdict from the receipt. Extent validation independently reconciles the original captures and comparisons. A modified report blocks qualification and preserves the actual execution verdict. [Distribution contracts](../../../atf-tests/src/main/java/atf/rentz/distribution/README.md)

- **Reproducible deal.** Only the consecutive path starts the test variant with the fixed deal declared in Gradle. Select Rentz from the normal menu. The real opponents subsequently choose Tricks and Whist. The runner compares the journal seed with configuration and requires three distinct contracts. The product uses the clock for new games. [Android configuration](../../../rentz-lab-app/app/build.gradle) · [Component check](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java)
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

- **Concurrent cache.** Use `-MavenRepository <dedicated-cache>` under `infrastructure/cache` when another process might load the same JARs. Preserve other owners' processes and record replacement failures.
- **Isolation.** Release tools register staging outside source and Windows TEMP. Keep APK, reports and original proof in the external store. Publish the active edition's documents and manifest under `release/<version>`. The catalog retains one published edition with the candidate in its own index field. `local-catalog` rejects APKs or checksums under `release` and verifies the binary under external `distribution/incoming/<version>`. Update the index and README links after verifying the download.
- **History.** Retain original evidence paths and source tags. Verify the new edition before retiring an older GitHub Release. [Post-cleanup check](ATF_Infrastructure.md#verificare-după-curățare)
- **Pinned commit.** Prepare DRAFT in a Rentz worktree allocated by the release tools. Regression rejects a dirty worktree and rechecks commit, population and hashes at completion.
- **Android inputs.** The Release build obtains its source from the regression receipt. It reconciles the complete Android JVM inventory, including Gradle configuration, resources and UI library. `-UiSanityOnly` builds the isolated test package from that snapshot. The native runner produces its own Extent report.
- **Tests.** Retain full Maven and Android JVM populations with zero failures, errors or skips. Governance tests and negative download controls run offline before publication.
- **Build.** Check qualified source, package, version, SDKs, non-debuggable status, certificate and alignment. The final filename follows `RentzLab-<version>.apk`.
- **Product.** Every APK candidate, including refactors, requires three consecutive complete native hands. The path includes Rentz and two distinct contracts, its own lease, an isolated exposure registry and audited Extent. The shared learning registry is preserved.
- **Data.** The first signed APK has its own key identity, separate from Debug prototypes. Migrating a prototype's data requires an explicit operation.

### Follow the evidence before promotion

| What you have | What it proves | What to check next |
| --- | --- | --- |
| Maven and Android JVM receipts | The declared regression ran against the pinned source. A skipped Android JVM after Maven failed leaves the aggregate blocked. | Compare the suite inventory and the original XML or Extent against the source manifest. [Offline qualification](../verification/ATF_Qualification.md) |
| The native receipt and Extent from the UI sanity APK | The selected hands, resume and geometry ran in the named test variant and display profile. | Match the UI build qualification and restoration receipt to the same candidate and run. [Android acceptance](../adapters/ATF_Android.md) |
| The signed distribution APK | The qualified candidate produced the specified bytes. | Follow the tag and release entry to the complete download, then compare size, hash, and signing identity. |

## Preserve the Android session

The runner holds the same lease through preparation, execution and restore. Phase changes are written under the exclusive file lock so ownership remains continuous.

```mermaid
stateDiagram-v2
    accTitle: Android lease and recovery
    accDescr: One owner keeps the lease through preparation, testing and restore. Incomplete restoration returns to recovery with the same owner.
    state "Recovery" as RECOVERY
    [*] --> PREPARE: exclusive lease
    PREPARE --> TEST: backup verified before uninstall
    TEST --> RESTORE: test passes or fails
    RESTORE --> [*]: data and display verified, owned lease released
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

The native gate requires fingerprints for transport, oracle and preservation, plus restore evidence from the same lease. Mocks cover a foreign owner, a lost response after uninstall, unsafe archives and altered files. Device acceptance independently qualifies actual installation and restoration. [Orchestration](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Preservation](../../../rentz-reference/tools/RentzSandbox.psm1) · [Offline checks](../../../atf-tests/src/test/java/atf/rentz/android/AndroidReservationComponentTest.java)

## Retire public editions

Retirement is an explicit post-publication operation. It requires both original qualification and current channel verification.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Retirement of older editions
    accDescr: Verify the original qualification and current downloads, then recheck authority under the promotion lease before removing older stable editions.
    Q[Original qualification: seven gates] -->|pins| E[Two original Extent reports and downloaded bytes]
    E -->|qualifies| R[Remote README and fresh downloads]
    R -->|precedes| L[Shared promotion lease]
    L -->|protects| A[Recheck authority and archive metadata]
    A -->|authorizes| D[DELETE older stable editions only]
    D -->|requires| C[Confirm in remote inventory]
    C -->|supports| P[Separate receipt and Extent]
```

<details>
<summary><strong>Legend — Retirement of older editions</strong></summary>

- Original qualification identifies the published product. Current verification identifies the channel and retirement tools.
- Each arrow marks a precondition. An edition is reported as retired only after inventory confirmation.

</details>

- **Two evidence sources.** Current regression qualifies the retirement tools. Original qualification pins product version, commit, APK and both original reports. Each retains its original source.
- **Current authority.** Verify write access, `main`, exact tag, `latest` and the single APK link in the README. Download the APK and checksum again with and without authentication. Verify SHA-256 and CRC. Recheck authority under the promotion lease before each DELETE.
- **Bounded scope.** Compare stable versions numerically. Retain the current edition, drafts, prereleases, non-version labels and every source tag. Archive release and asset metadata before deletion. The retirement adapter has read-only operations for tags.
- **Uncertain response.** After a DELETE, reread the inventory. Keep the lease for recovery if the result cannot be confirmed. A new attempt has its own audit dossier and rereads the remote state.

```powershell
.\scripts\run-release-rag.ps1 -Question 'retire public editions' `
  -ComponentRun $currentComponents -RunRoot $attempt -RetireSupersededReleases `
  -OriginalQualification $originalRag -ReadmeVerification $verifiedReadme `
  -PublicationEvidence $originalDownloads `
  -OriginalComponentExtent $componentExtent -OriginalNativeExtent $nativeExtent
```

- **Inputs.** Variables point to original external evidence in the ATF inventory. README verification rereads both Extent reports and declares eligibility.
- **Outputs.** The command produces `release-retirement.json`, `release-retirement-extent.html`, fresh downloads and archived metadata.
- **Access.** The existing credential comes from the process environment or Git Credential Manager. Keep it out of arguments and reports.
- **Refusal.** A missing report, changed SHA, stale README, newer stable edition or account without write permission blocks retirement.

[Policy and mocks](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleaseRetirementTest.java) · [Evidence admission](../../../atf-tests/src/main/java/atf/rentz/distribution/retirement/RetirementEvidence.java)

## Signing and key custody

- The Rentz key lives in `.atf-signing` under the primary checkout. All worktrees use this private, Git-excluded location.
- Windows DPAPI protects the random password for the current user. The Java process receives it through the environment. It stays out of command arguments, logs and Gradle values.
- Initialization rejects a partial identity. Key rotation is explicit. Losing the key affects updates. Keep a backup and secure credential recovery procedure for account or machine changes.
- The [Android app signing contract](https://developer.android.com/studio/publish/app-signing) governs update compatibility. Qualification on each supported Android version requires runtime evidence.

## Dossier and reporting

Start with the edition manifest. It identifies the original component and native Extent reports by path, size and digest. Use the component receipt for test counts, the native receipt for the Android profile and restoration, and the publication receipt for downloaded bytes.

| File | Role |
|---|---|
| `release/index.json` | Current version and repository. The source retains only the active edition's dossier. |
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

## Publication and download

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    accTitle: From the signed APK to the README link
    accDescr: GitHub publishes the signed APK and checksum. The download checks compare both access paths before the catalog and README are updated.
    TAG["Qualified tag"] -->|pins the draft| RELEASE["Verified release"]
    RELEASE -->|provides both assets| DOWNLOAD["Downloaded bytes"]
    DOWNLOAD -->|confirm the edition| CATALOG["Current catalog and README"]
```

<details>
<summary><strong>Legend — From the signed APK to the README link</strong></summary>

- The tag points to the exact qualified source. The draft identifies the APK and checksum.
- Authenticated and anonymous downloads have separate receipts. Both must match the signed binary.
- The catalog and README advertise the verified edition. Original evidence remains in the external store.

</details>

| Contract | Application |
|---|---|
| Channel | Public GitHub Releases in the Rentz repository. |
| Identity | The URL pins the repository, numeric tag and `RentzLab-<version>.apk`. |
| Download | Separate authenticated and anonymous receipts, reconciled with the signed APK. |
| Private channel | Restricted flows are infrastructure checks for an explicitly selected channel. Their evidence is separate from current public distribution. |

1. Promote the qualified commit to `main`, tag the qualified source and publish the signed APK and checksum in the Rentz repository. For an explicitly private channel, start [publication recovery](#reluarea-publicării-github) with the signed artifact and checksum.
2. Read the publication receipt before preparing the catalog. After interruption retain the same journal and reread the remote state.
3. Follow README → current release → asset. Verify actual bytes, SHA-256 and all CRCs. A saved 404 response with an APK extension fails.
4. Distinguish authenticated access, anonymous access and browser blocking. Keep the API token away from CDN origins. An Android check can use the temporary asset redirect while keeping it out of reports.
5. Run the explicit distribution acceptance entry with the qualified classpath and token in the environment. This check is separate from offline regression.
6. Update the catalog and the README's game section under the [navigation contract](#linkurile-din-readme).
7. After push, run `scripts/verify-release-readme.ps1` with the qualified RAG report and distribution evidence directory. Add `-Restricted` only for an explicitly private channel. The verifier reads the remote commit's README, reconciles links and downloaded bytes and saves `readme-publication` in the external store.
8. Retire earlier editions when `readme-publication.retirement.allowed` is `true`. In addition to verifying `latest` and the authenticated download, the verifier rereads component and native Extent. Direct calls use `-ComponentExtent` and `-NativeExtent` with the original file paths.
9. Retain Git tags and audit evidence. After retirement, recheck inventory and download of the current edition.

[Component qualification](../verification/ATF_Qualification.md) · [Android protocol](../adapters/ATF_Android.md) · [Delivery catalog](../../../release/README.md)

<a id="reluarea-publicării-github"></a>

### Resume GitHub publication

From the qualified checkout, use Git credentials for the tag and the [GitHub Releases API](https://docs.github.com/en/rest/releases/releases). The launcher uses `GH_TOKEN`, `GITHUB_TOKEN` or the existing Git credential in process memory. Retain the same journal under `.imp` across attempts and use a new directory for each RAG run.

```powershell
.\scripts\run-release-rag.ps1 -Question 'GitHub publication' `
  -ComponentRun $components -BuildRun $build -NativeUiRun $native -UiBuildRun $uiBuild `
  -ResumePublicPublication -PublicationJournal $journal -PublicationChecksum $checksum -RunRoot $attempt
```

| Observed state | Effect |
|---|---|
| Qualified source on `main`, public writable source repository | Reread all seven gates and reconcile one tag in the same repository. |
| Unique draft for the tag | Confirm the release ID, save the identity before upload and verify the full draft inventory. |
| GitHub confirms creation but the draft is absent from inventory | Record the ID and read the inventory up to three times. A different ID, duplicate, different source or newer stable edition stops publication. |
| APK or checksum has identical name, state, size and SHA-256 | Reuse that file and upload only missing assets. |
| Distribution repository has a newer stable edition | Refuse promotion with `PUBLICATION-NEWER-STABLE` and zero `PATCH` requests. |
| Publication inventory incomplete or stable tag format unknown | Stop promotion. Check API access and channel tags before resuming. |
| Draft has both exact artifacts and the version is admitted | Publish the verified draft and reread its state. |
| Requested edition already published and verified | Reuse ID and artifacts through reads, including after another edition has been published. |
| Tag, draft or asset differs, or the write response is lost | Stop and reread remote state and the journal on the next attempt before deciding on a write. |

- If the draft remains invisible, record `PUBLICATION-DRAFT-NOT-VISIBLE` and keep the ID for resume. Upload begins after identity confirmation.
- **Inventory.** Read all channel pages. Compare stable `vMAJOR.MINOR.PATCH` tags numerically. Exclude drafts and prereleases.
- **Timing.** Verify order before GitHub writes and immediately before promotion.
- **Gate reread.** Integer values must match exactly between the report and the current evaluation. Replacing a count with text or changing its value blocks publication.
- **Journal and report.** The journal pins repositories, tag, commit, hashes and observed ID. Extent records confirmed steps and the latest attempt diagnostic. [Implementation and mocks](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleasePublicationResumeTest.java)

- **Independent download.** Download APK and checksum with and without authentication. Verify exact tag, `latest`, inventory, SHA-256 and every archive CRC.
- **Evidence and navigation.** Retain receipts and Extent in `publication-resume/distribution`. Verify the remote README separately after updating its link.
- **Resume.** A failed download preserves the journal. The next attempt reconciles the existing release through reads before any additional upload or promotion.

### Reserve the promotion channel

Each channel has a shared Git reference, `refs/tags/atf-rentz-promotion-lock`. The process creates it only when available and records the owner's SHA in Extent. This requires permission to create and delete the reference.

| State | Effect |
|---|---|
| Free channel | Take the lease with a unique SHA. Reread the draft, assets and stable editions after acquisition. |
| Occupied channel | Return `PUBLICATION-CHANNEL-IN-USE`. The blocked attempt sends zero `PATCH` requests. |
| Confirmed promotion or stop before PATCH | Release the reference only when the owner SHA matches. |
| PATCH sent with uncertain result | Retain the lease. The administrator reconciles the reported identity with the actual GitHub state. |

The lease coordinates publishers that use RAG. Before taking over, confirm the owner has stopped and determine the outcome of its PATCH request.

1. Read the current SHA and compare it with the original operation evidence.
2. Delete the reference conditionally against that confirmed SHA.
3. Resume version verification from the operator's own journal.

```powershell
$ref = 'refs/tags/atf-rentz-promotion-lock'
git ls-remote --refs $channel $ref
git push "--force-with-lease=${ref}:$ownerSha" $channel ":${ref}"
```

`$channel` is the Git URL of the distribution channel. `$ownerSha` is the confirmed SHA of the completed operation. [Git reference update condition](https://git-scm.com/docs/git-push) · [Coordination checks](../../../atf-tests/src/test/java/atf/rentz/distribution/publication/ReleasePromotionCoordinationTest.java)

<a id="calificarea-permisiunilor-pe-github"></a>

### Verify GitHub permissions

Use an empty private test repository with no releases and three distinct GitHub accounts. Two accounts need read/write access and the third needs read access. Select the test channel explicitly and supply credentials through the process environment using the local secrets mechanism.

| Variable | Verified identity |
|---|---|
| `RENTZ_PROMOTION_WRITER_A` | First read/write account |
| `RENTZ_PROMOTION_WRITER_B` | Second read/write account |
| `RENTZ_PROMOTION_READER` | Read-only account |

```powershell
.\scripts\run-release-rag.ps1 -Question 'channel permissions' `
  -ComponentRun $components -RunRoot $attempt -PromotionTestRepository $testRepository
```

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
- `release/restricted-<version>.json` binds the private release and asset to the active edition manifest. The catalog rejects a second download route in the README.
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

```powershell
$runtime = Get-Content -Raw (Join-Path $componentRun 'native-runtime.json') | ConvertFrom-Json
& java -cp $runtime.classpath atf.rentz.distribution.ReleaseDownloadAcceptance (Get-Location).Path $newExternalDirectory
```

- The process reads its token from `GH_TOKEN` or `GITHUB_TOKEN`. Keep it out of arguments and reports.
- The entry requires PUBLISHED and a verified current identity. It makes six actual comparisons. Errors produce a FAIL diagnostic without falling back to an older version.
- Offline components independently qualify the comparison oracle, metadata and loopback transport. Live download acceptance, browser navigation and Android installation each have separate results.

## Full bodies in the audit dossier

- The release report explicitly uses `new ReportingSettings(240, ReportingSettings.DISABLE_BODY_DISPLAY_LIMIT)`. The assertion budget is separate from full body retention. The default 100-character body preview cannot restore the remainder when expanded.
- In the offline browser, open the scenario, phase and each body disclosure. Check the final assertion and complete evidence text. A title or JSON prefix alone is insufficient to confirm full retention.
- If presentation truncates captured evidence, regenerate only the HTML from the same inputs. Preserve the actual verdict and duration without rerunning tests or inferring new JUnit outcomes.
