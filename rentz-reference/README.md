# Observing the Rentz reference app

## At a glance

This directory owns observations and tools for the official `com.boonwiz.rentz` package. The APK, instructions and screenshots are evidence. The lab engine is implemented independently of the reference code and assets.

## Tool contract

[RentzAndroid](tools/RentzAndroid.psm1) verifies the shared lease before every command. An observation requires a new XML hierarchy and confirmation that it was written, then retains the original PNG. A failed capture stops admission of the observation.

| Level | Meaning |
|---|---|
| Installed identity | Package, version, installer, splits and signatures. |
| Native observation | State and capture from the identified device. |
| Published declaration | `PUBLISHER_DECLARED` identifies the publisher's description. Runtime behavior requires a device observation. |
| APK declaration | `PUBLISHER_APK_DECLARED` identifies the resource by hash and key. Reading it establishes its contents. |
| Runtime observation | Action, state, capture and identity qualify the observed boundary and configuration. |
| Lab interpretation | Explicit modeling decision. Confirm separately where the manifest requires reference evidence. |

The [rules manifest](../config/rentz-rules.yaml) links declarations to resources, code and components. The [provenance guide](../docs/rentz/game/ATF_RuleSources.md) records unknown preset and scoring details. A linked test describes the lab contract at its test boundary.

The [active criteria](../docs/feedback/ATF_Rentz.md) own compatibility questions, unconfirmed rules and tool qualification. Reference UI exploration runs separately from component verification.
