# Verification and governance

## At a glance

Choose a check by the behavior that changed. The guides connect the contract, the smallest executable selection, and the evidence required for acceptance. [Rentz guide index](../README.md)

## Guides

| What you need | Owner |
| --- | --- |
| Choose the lowest test level and decide if a device is needed | [Test strategy](ATF_TestingStrategy.md) |
| Find the executable route for a module and read its result | [Module × level matrix](ATF_TestMatrix.md) · [Testing guide](ATF_TestingGuide.md) |
| Run a named case and its negative neighbor | [Executable evidence](ATF_ExecutableTests.md) |
| Inspect the fixture, independent oracle and evidence limits | [Component contracts](ATF_Components.md) |
| Verify the declared inventory, receipt and source identity | [Offline qualification](ATF_Qualification.md) · [Recover after an interruption](ATF_Qualification.md#recovering-qualification) |
| Check whether signed packaging reused Gradle results and resume an evidence review | [LangGraph pilot and receipts](ATF_Qualification.md#langgraph-evidence-review) |
| Check that a guide describes the live implementation | [Documentation standard](ATF_Documentation.md) |
| Trace a platform claim to its code and recorded scope | [Android and Web evidence index](../adapters/README.md#rag-evidence) |

Use the [Android acceptance guide](../adapters/ATF_Android.md) for claims about native interaction and the [release process](../delivery/ATF_Release.md) to qualify an edition.
