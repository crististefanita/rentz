# Rentz Lab Android acceptance tooling

## At a glance

The tools here support the [Rentz Lab Android acceptance runner](../docs/rentz/adapters/ATF_Android.md). Device acceptance follows the APK, the selected scenario and the evidence captured in that attempt.

| Tool | Responsibility |
| --- | --- |
| [ADB transport](tools/RentzAndroid.psm1) | Checks the shared device lease and captures a fresh UI hierarchy and original PNG. |
| [UI oracle](tools/RentzUiOracle.psm1) | Resolves controls from the current hierarchy and waits for the expected state. |
| [Device sandbox](tools/RentzSandbox.psm1) | Protects existing application data and restores the verified backup after the probe. |

Use the [adapter evidence index](../docs/rentz/adapters/README.md#rag-evidence) to locate the run evidence for each scenario.
