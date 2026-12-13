# Rentz quality and evidence

## At a glance

This register tracks policy admission, adapter behavior and the evidence required before release. Use the [test matrix](../rentz/verification/ATF_TestMatrix.md) to choose a test level. Use the [release register](ATF_Release_RAG.md) to find open delivery criteria.

<a id="q08-forța-ai-se-măsoară-la-obiectivul-declarat"></a>

## Q08 · Admit an AI policy

Pin the candidate and the evaluation protocol before exposing fresh deals. The [paired evaluation guide](../rentz/game/ATF_Learning.md#paired-evaluation-evidence) defines the population, the objectives and the replayable evidence.

```mermaid
flowchart LR
    accTitle: From an AI candidate to the signed APK
    accDescr: Paired evaluation compares pinned policies on reserved deals. A qualifying result moves to Android evidence. An inconclusive or failing result keeps the reference active.
    POLICY["Pinned candidate and reference"] -->|same deals and seats| PAIRS["Paired games"]
    PAIRS -->|rebuilds metrics| DECIDE{"Objective and win credit met?"}
    DECIDE -->|no| KEEP["Retain the reference"]
    DECIDE -->|yes| APK["Qualify the signed APK"]
```

<details>
<summary><strong>Legend</strong></summary>

- **Protocol.** Pin the scoring profile, objective, budget and deal set. Include the Normal and Hard reference opponent families.
- **Decision.** Recalculate the lower confidence bound for the objective by deal and compare win credit in each required family.
- **APK.** Link the chosen policy identity to the signed build and native evidence before making it the default.

</details>

| Open criterion | Evidence required |
| --- | --- |
| Sampling calibration | Record the sampled distribution, feasible worlds, opponent families and simulation cost. Report by contract and table size when those dimensions matter. |
| Candidate comparison | Compare on the same deals and seat rotations. Retain the paired points, win credit and interval for the declared objective. |
| Native policy admission | Verify the selected policy in the signed APK. Link the build and native verdict to the same source. |

The default Android settings are declared in the [policy file](../../config/rentz-policy.yaml). The Android [public ledger](../rentz/game/ATF_Lifecycle.md#actor-public-ledger) has a replay test. A candidate earns promotion eligibility through the [admission contract](../rentz/game/ATF_Learning.md#admit-replayed-results).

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
