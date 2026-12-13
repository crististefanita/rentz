# Rentz quality and evidence

## At a glance

This register tracks policy admission, adapter behavior and the evidence required before release. Use the [test matrix](../rentz/verification/ATF_TestMatrix.md) to choose a test level. Use the [release register](ATF_Release_RAG.md) to find open delivery criteria.

<a id="q08-forța-ai-se-măsoară-la-obiectivul-declarat"></a>

## AI evaluation evidence

[The 0.36.6 evaluation and decision](../rentz/game/ATF_Learning.md#signed-0366-policy) link the paired results and sampler audit to the signed APK. Follow the [admission contract](../rentz/game/ATF_Learning.md#paired-evaluation-evidence) for a future candidate.

<a id="public-replay-coverage"></a>

## Public replay and component evidence

The engine replays a first trick and a forced Rentz pass in fixed deals. It rejects a mismatch in the actor, legal cards or settled points before evaluating a continuation. The [unit cases](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionEvaluatorUnitTest.java) and [sampling components](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionMomentsTest.java) show both levels.

<a id="evidence-map"></a>

| Change | Where to verify it |
| --- | --- |
| Contract selection or forced pass | Check the actor, accepted action and resulting public state in the [executable cases](../rentz/verification/ATF_ExecutableTests.md#contract-choice). |
| Android or Web resumption | Compare the scores and transition to the next hand using the [shared journal](../rentz/verification/ATF_TestingStrategy.md#next-hand-after-resume). |
| Android checkpoint or screen lifecycle | Exercise malformed commands, stale owners and deferred turns in [checkpoint tests](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) and [controller tests](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java). |
| Android static analysis | Review PMD and SpotBugs findings against the affected source and compiled classes. Use the [Gradle task and evidence contract](../../rentz-lab-app/app/README.md). |
| Coverage change | Compare the same compiled classes, denominator and original XML records. Start with the [JaCoCo procedure](../rentz/verification/ATF_TestingStrategy.md#measure-the-assertion-with-jacoco). |

## Quick CI and APK evidence

| Question | Record |
| --- | --- |
| What did Quick select? | Inspect the changed paths, suite decision and original XML, log and receipt through the [Quick evidence guide](../rentz/verification/ATF_Qualification.md#quick-jvm-impact). |
| Which APK was qualified? | Follow the source, artifact digest and original reports in the [published release catalog](../../release/README.md). |
| Which delivery checks are still open? | Use the [release register](ATF_Release_RAG.md) for private Actions qualification and GitHub permissions. |
