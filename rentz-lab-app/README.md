# Rentz application lab

## At a glance

The lab owns the game model, Normal and Hard players and the [Android presentation](app/README.md). The [engine](game-core/README.md) is testable without a device and is shared with the [Web adapter](../atf-ui-browser/README.md). The private replay log and the player observation are separate inputs.

For a session or presentation change, follow the [Android and Web routes](../docs/rentz/adapters/README.md#adapter-routes) from implementation to verification. The [retained results](../docs/rentz/adapters/README.md#rag-evidence) identify the source or artifact and the scope observed.

## Entry points

| Entry | Purpose |
|---|---|
| Root Maven project | Engine, Test Kit integration and publication of test evidence. |
| `algorithm-build` | JVM-only Gradle configuration for the engine. |
| `settings.gradle` | Engine and native Android application. This entry needs the SDK. |

From the project root, use PowerShell 7, JDK 21, Maven and the prepared cache.

```powershell
.\scripts\run-rentz-components.ps1 -Collection quick
```

The launcher allocates a registered workspace and external results, then verifies source identity and the executed population. The `quick` collection runs without the Android SDK. [Workspace and cache contract](../docs/rentz/delivery/ATF_Infrastructure.md)

- The result covers the selected model and profile. [Rule provenance](../docs/rentz/game/ATF_RuleSources.md) defines the scope of comparison with the reference app.

- [Android acceptance](../docs/rentz/adapters/ATF_Android.md) covers the isolated build, APK identity and native controls. [Offline evaluation](../docs/rentz/game/ATF_Learning.md) measures the players independently of installation.
