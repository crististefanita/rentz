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
| Android 0.36.0, source `0d681b8` | The native run completed Rentz, Tricks and Whist at four seats on API 28. RAG accepted the 101 audited transitions and the original Extent. [Edition manifest](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) |
| Android 0.35.0, source `f75a6c3` | The published manifest records native acceptance for Rentz, Tricks and Whist at four seats on API 28 and 101 audited transitions. [Published manifest](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json) · [Originals and SHA-256](#native-original-recovery) |

<a id="web-evidence-records"></a>

### Recorded Web evidence

| Evidence | Recorded scope and verification route |
| --- | --- |
| Local Web, 9 Dec 2026, revision `3a1202bcc26cd2dbcbc1` | This run recorded 10,173 JVM comparisons, 51 viewport cases and 875 compiled-engine comparisons in separate suites. Use the build log to distinguish playback, measured collection, 56 complete trick hands, 96 Chromium menu/history cases and 19 score-action profiles. [Build protocol](../../../atf-ui-browser/README.md#compilare-și-verificări-locale) |
| Public Pages, 9 Dec 2026, revision `d39c652476e5f0d2e199` | Deployment from `cfa0f1f` and an availability observation of HTTP 200 with 25 manifest entries. [GitHub Pages workflow](https://github.com/crististefanita/rentz/actions/runs/48189677266) |
| Public resume, 9 Dec 2026 | One four-seat Tricks game reopened at hand 2/32 after reload, with the same own hand, played cards and running totals. [Browser acceptance protocol](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) |

### Locate the originals

Paths in the table are relative to the external `validation` directory. The handoff `rentz-readme-rag-20261209/rag-intake.json` records sizes and SHA-256 digests, the live source reference and the limits of each claim. [Evidence-store contract](../delivery/ATF_Infrastructure.md#host-evidence-handoff)

| Evidence | Archive location |
| --- | --- |
| Android host | `rentz-content-depth-20261208/android-jvm-direct-result.json`, `rentz-lifecycle-transfer-20261209/lifecycle-junit.log`, `rentz-achievements-profile-20261209/achievement-profile-junit.log` |
| Android release | [Recovered originals and manifest digests](#native-original-recovery). The edition manifest records the original paths as `qualification.evidenceRoot` plus each item's `path`. |
| Local Web | `rentz-ui-browser-20261209/browser-components.log` and `rentz-ui-browser-20261209/pages-build.log` |
| Public Pages | `rentz-achievements-profile-20261209/public-asset-revision.json` and `rentz-achievements-profile-20261209/public-pages-resume.json` |

<a id="native-original-recovery"></a>

### Recovering the Android 0.35.0 originals

| Manifest item | Expected bytes | Expected SHA-256 | Search outcome |
| --- | ---: | --- | --- |
| `nativeReceipt` | 126,308 | `27161fbb1cfcb3cb52dddf90e9c8e1d91267613196b9ae890798c29c34a40973` | SHA-256 verified · `rentz-native-archive-20261209/verified-originals/result.json` |
| `nativeExtent` | 13,497,744 | `83fffc3e5840e31e56f30f9c22a2e538107a91ffb09bbe526549be04bda2b57c` | SHA-256 verified · `rentz-native-archive-20261209/verified-originals/android-extent.html` |

- The local backup retained the files at the paths recorded in the manifest. Each recovered file matched the expected size and SHA-256 before and after copying it to the external evidence store. The `PASS` receipt also names the same Extent digest in `extentReportSha256`.
- Use the [edition manifest](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json) for the recorded acceptance outcome. The external `validation/rentz-native-archive-20261209/native-original-recovery.json` records the search scope, candidate digests and availability of both originals for the next RAG.
- For retrieval, start with the [guide index in the root README](../../../README.md#android-web-evidence), indexed as `product-navigation` in the [release corpus](../../../config/release-rag-corpus.json). Follow its links and use the originals to check a claim. The [release launcher](../../../scripts/run-release-rag.ps1) evaluates qualification separately and requires receipts bound to the candidate source. [Qualification sequence](../delivery/ATF_Release.md#ordinea-calificării-android-curente)
