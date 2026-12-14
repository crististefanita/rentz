# Test governance feedback

## At a glance

Track the original proof of a reviewed change and one repeatable coverage measurement. Start with the [register and run commands](../governance/ATF_Test_Changes_Baseline.md#test-change-execution).

<a id="seal-test-change-proof"></a>

## Bind one protected change to its original tests

Pilot one engine test change with an accepted and a rejected case. The [RAG Quick review](../rentz/verification/ATF_Qualification.md#quick-engine-rag-review) already reconciles the original Maven and Gradle results for that scope.

| Close when | Evidence |
| --- | --- |
| Bind the exact path and control digest, register base and candidate to literal method selectors and their actual invocations. | One readable receipt pointing to the original XML and log. |
| The reader refuses a swapped report and an unexecuted selector. | One valid verdict and both refusal cases in isolated tests. |

<a id="checkpoint-coverage-evidence"></a>

## Make checkpoint coverage reproducible

Use `SessionJson.restoreCheckpoint` and the [existing Android JVM validation cases](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) for the pilot.

| Close when | Evidence |
| --- | --- |
| Run a source-bound, opt-in measurement with the [Android JVM JaCoCo task](../../rentz-lab-app/app/jvm-coverage.gradle). | A repeatable command and one receipt with selectors, class digest, branch counts, and links to the original JaCoCo and JUnit XML and the log. |
| Show that the malformed checkpoint is refused for the intended reason and the original checkpoint still restores the same observation. | The original refusal case and a counter-check that fails when the guard is removed in an isolated copy. |

[Testing strategy](../rentz/verification/ATF_TestingStrategy.md) · [Feedback priorities](README.md)
