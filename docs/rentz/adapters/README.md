# Android and Web adapters

## At a glance

Start with the behavior you want to explain. The guide states the contract, the code implements it and the retained result identifies the scope that was observed. [Rentz guide index](../README.md)

<a id="adapter-routes"></a>

## Routes from behavior to code

| Question | Code and verification |
| --- | --- |
| What restores the Android session? | [MainActivity](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/MainActivity.java) owns the route. [SavedJson](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/SavedJson.java) and [SessionJson](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/SessionJson.java) validate the save. See the [app contract](../../../rentz-lab-app/app/README.md) and [session validation cases](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java). |
| What proves a native gesture, frame or restart? | The [native runner](../../../atf-tests/tools/run-shared-ui-sanity.ps1) selects the scenario. The [Extent publisher](../../../atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java) presents its observations. [Android acceptance guide](ATF_Android.md) |
| How does Web reopen the saved hand? | [Local transport](../../../atf-ui-browser/pages/web/local-transport.mjs) reads the browser profile. The [worker](../../../atf-ui-browser/pages/web/engine-worker.mjs) passes the checkpoint to [RentzPage](../../../atf-ui-browser/pages/src/main/java/ro/cardtable/browser/RentzPage.java). [Browser resumption](../../../atf-ui-browser/README.md#browser-resumption) |
| Who owns table, score and history presentation? | See [shared UI integration](ATF_UiIntegration.md) and the [Web table](../../../atf-ui-browser/pages/web/rentz-ui.mjs) and [score](../../../atf-ui-browser/pages/web/rentz-score.mjs) adapters. [Browser menu and history checks](../../../atf-ui-browser/pages/verify-menu-history.mjs) |
| Where do achievements and local identity live? | See the [profile and achievements guide](ATF_AchievementsProfile.md) for eligibility and storage on each client. |

<a id="rag-evidence"></a>

## Retained results for the next RAG

```mermaid
flowchart LR
    accTitle: How does a retained result support a claim?
    accDescr: Identify the observed scope, match the source or artifact and check the original before citing a result.
    CLAIM["Claim"] -->|selects| SCOPE["Observed scope"]
    SCOPE -->|matches| ID["Source or artifact"]
    ID -->|locates| ORIGINAL{"Original verified?"}
    ORIGINAL -->|yes| CITE["Cite the result"]
    ORIGINAL -->|no| LIMIT["Record the gap"]
```

<details>
<summary><strong>Legend — How does a retained result support a claim?</strong></summary>

- **Scope.** Choose host, native Android, local Web build or public Pages according to the claim.
- **Identity.** Match the source or artifact revision and the device, browser or test selection recorded with the result.
- **Original.** Check the path, size and SHA-256. If only a manifest survives at the recorded location, cite the manifest and state that the original is unavailable there.

</details>

| Evidence | What it supports |
| --- | --- |
| Android JVM, 8–9 Dec 2026 | The isolated Gradle run recorded 60 cases in 9 suites. Separate host selections recorded 50 lifecycle and persistence cases and 30 achievements, profile and ranking cases. The populations may overlap. [Host selections](ATF_Android.md#observed-android-evidence) |
| Android 0.35.0, source `f75a6c3` | Native acceptance passed for Rentz, Tricks and Whist at four seats on API 28. The published manifest records 101 audited transitions. The native receipt and Extent report were unavailable at their recorded local paths during this review. [Published manifest](../../../release/0.35.0/release-validation.json) |
| Local Web, 9 Dec 2026, revision `3a1202bcc26cd2dbcbc1` | The retained package checks include 56 completed trick hands, 96 Chromium menu and history cases, and 19 score-action profiles. [Local build results](../../../atf-ui-browser/README.md#observed-web-evidence) |
| Public Pages, 9 Dec 2026, revision `d39c652476e5f0d2e199` | The deployment delivered 25 manifest entries. The saved four-seat Tricks hand reopened after reload at 2/32. [Deployment](https://github.com/crististefanita/rentz/actions/runs/48189677266) · [Resume result](../../../atf-ui-browser/README.md#observed-web-evidence) |

### Locate the originals

Paths in the table are relative to the external `validation` directory. The handoff `rentz-readme-rag-20261209/rag-intake.json` records sizes and SHA-256 digests, the live source reference and the limits of each claim. [Evidence-store contract](../delivery/ATF_Infrastructure.md#host-evidence-handoff)

| Evidence | Archive location |
| --- | --- |
| Android host | `rentz-content-depth-20261208/android-jvm-direct-result.json`, `rentz-lifecycle-transfer-20261209/lifecycle-junit.log`, `rentz-achievements-profile-20261209/achievement-profile-junit.log` |
| Android release | Resolve `qualification.evidenceRoot` with the paths for `nativeReceipt` and `nativeExtent` in the [published manifest](../../../release/0.35.0/release-validation.json). |
| Local Web | `rentz-ui-browser-20261209/browser-components.log` and `rentz-ui-browser-20261209/pages-build.log` |
| Public Pages | `rentz-achievements-profile-20261209/public-asset-revision.json` and `rentz-achievements-profile-20261209/public-pages-resume.json` |

For retrieval, start with the [root README evidence summary](../../../README.md#android-web-evidence), indexed as `product-navigation` in the [release corpus](../../../config/release-rag-corpus.json). Follow its links and use the originals to check a claim. The [release launcher](../../../scripts/run-release-rag.ps1) evaluates qualification separately and requires receipts bound to the candidate source. [Qualification sequence](../delivery/ATF_Release.md#ordinea-calificării-android-curente)
