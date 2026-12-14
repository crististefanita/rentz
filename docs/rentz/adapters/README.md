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

## Evidence for Android and Web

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

| Claim | Match it to the original |
| --- | --- |
| Android behavior on the JVM | Read `rentz-android-jvm-evidence` from the exact Quick run. The decision explains whether Gradle ran. Open the XML, log and receipt for the executed suite. [Quick JVM evidence](../verification/ATF_Qualification.md#quick-jvm-impact) |
| Android behavior on the device | Match the APK SHA-256, API, scenario and display profile to the native receipt and original Android Extent. [Release catalog](../../../artifacts/README.md) · [Android acceptance](ATF_Android.md#observed-android-evidence) |

<a id="web-evidence-records"></a>

### Web evidence

Use the local component or packaged build log for adapter behavior. For the public site, match the deployment commit to the served `asset-revision.json`. To verify public resumption, compare the pre-reload and resumed state in the same profile. [Choosing Web evidence](../../../atf-ui-browser/README.md#observed-web-evidence) · [Pages workflow](../../../.github/workflows/rentz-pages.yml)

For archived runs, resolve the entry's `path` against `qualification.evidenceRoot`, or against `originals/` in a portable dossier. [Evidence-store contract](../delivery/ATF_Infrastructure.md#host-evidence-handoff)

<a id="native-original-recovery"></a>

### Historical Android recovery

For 0.35.0, use `nativeReceipt` and `nativeExtent` from the [edition manifest](https://github.com/crististefanita/rentz/blob/6269ce60be4e66d7652979ce6bba40a3fc4fe86a/release/0.35.0/release-validation.json). The [archived recovery record](https://github.com/crististefanita/rentz/blob/bdf207faa36151113af5dba694fb26040d3323da/docs/rentz/adapters/README.md#native-original-recovery) identifies the external inventory and the digests observed at recovery.
