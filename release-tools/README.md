# Rentz release tools

## At a glance

Use the canonical checkout for signing custody and a qualified source snapshot for the release. The signed APK and its retained evidence are indexed in the [artifact catalog](../artifacts/README.md).

## Delivery flow

~~~mermaid
flowchart LR
    accTitle: From qualified source to published APK
    accDescr: Offline regression and native acceptance feed RAG. The qualified source and local signing identity feed the builder. The produced certificate is matched before publication.
    SOURCE[Qualified source] --> REG[Offline regression]
    REG --> NATIVE[Android acceptance]
    NATIVE --> RAG[RAG build admission]
    RAG --> APK[Signed APK]
    KEY[Local signing identity] --> APK
    APK --> CERT[Certificate match]
    CERT --> REVIEW[Promotion review]
    REVIEW --> ART[Published catalog and evidence]
~~~

<details>
<summary><strong>Legend</strong></summary>

- The worktree supplies the qualified source. Its common Git directory identifies the canonical signing checkout.
- The builder resolves the keystore and DPAPI credential from the canonical signing directory. It compares the produced certificate with the recorded fingerprint.
- The release dossier records the APK and the original evidence. The signing directory stays outside source snapshots and the artifact catalog.

</details>

## Entry points

| Operation | Entry point |
| --- | --- |
| Migrate or initialize signing on the signing host | [Initialize Rentz signing](scripts/Initialize-RentzSigning.ps1) |
| Admit the source and build the signed APK | [RAG](scripts/run-release-rag.ps1) · [Android builder](scripts/build-rentz-android.ps1) |
| Run the full qualification or signed APK smoke | [APK qualification](scripts/run-rentz-apk-qualification.ps1) · [Installed smoke](scripts/run-rentz-signed-smoke.ps1) |
| Verify publication and retained evidence | [Publication](scripts/verify-release-readme.ps1) · [Dossier](scripts/Test-RentzReleaseDossier.ps1) · [Execution archive](scripts/Test-RentzExecutionArchive.ps1) |
| Follow the operator workflow | [Release guide](../docs/rentz/delivery/ATF_Release.md) |

## Signing custody

`release-tools/.atf-signing/` is private and ignored in its entirety. On the existing signing host, run the migration once from the canonical checkout.

~~~powershell
.\release-tools\scripts\Initialize-RentzSigning.ps1 -MigrateExisting
~~~

The migration moves the existing directory with its keystore, DPAPI credential and certificate record. It refuses to overwrite an existing destination and checks that access rules stayed the same. Re-running it verifies the relocated identity.
