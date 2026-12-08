# Rentz testing guide

Use the [testing strategy](ATF_TestingStrategy.md) to choose the level. Use the matrix below to find the executor and the evidence it produces.

## Test matrix

See the [detailed matrix by module and test level](../../../atf-tests/test-matrix.md) for executable routes, evidence and documentation governance.

| Area | Start with | Evidence |
| --- | --- | --- |
| Game rules and scoring | Maven in `rentz-lab-app/game-core`. Select the rule and its negative case in the [executable test map](ATF_ExecutableTests.md). | Surefire XML for the selected methods. |
| Session, history and shared Web–Android journal | Use Android JVM methods in `:app:testDebugUnitTest` with the Android SDK and the Pages selection `-ScoreHistoryOnly`. [Journal scenarios](ATF_ExecutableTests.md#web-android-score-history) | Gradle XML and the Pages adapter result for the same journal operations. |
| Components, library consumption and governance | The `regression` collection checks domain and release contracts. The `infrastructure` collection targets qualification and governance. [Collection registry](../../../config/test-collections.json) | Manifest, execution receipt, original XML and Extent from the selected run. |
| Android UI on the installed build | Choose a focused journey from [Android acceptance](../adapters/ATF_Android.md). Use its runner and device lease. | Native receipt, observed comparisons and the frame accepted by the oracle. |

## Run a focused check

From the project root, this offline Maven selection exercises confirmed scoring. Prepare the Maven cache first. The PowerShell launcher runs the wider registered collection.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions,ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues' test
.\scripts\run-rentz-components.ps1 -Collection regression
~~~

After the collection, open `component-suite-extent.html` and compare the selected cases with `component-suite-input.json` and `result.json` in the same run. The focused Maven command produces its own Surefire results. [Component evidence](ATF_Components.md) · [Qualification](ATF_Qualification.md)
