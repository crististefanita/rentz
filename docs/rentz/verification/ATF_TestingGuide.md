# Rentz testing guide

## At a glance

Choose the level in the [testing strategy](ATF_TestingStrategy.md). Use this guide to run the smallest selection that answers your question and identify its original result.

## Test matrix

See the [detailed matrix by module and test level](ATF_TestMatrix.md) for executable routes, evidence and documentation governance.

| Area | Start with | Evidence |
| --- | --- | --- |
| Game rules and scoring | Maven in `rentz-lab-app/game-core`. Select the rule and its negative case in the [executable test map](ATF_ExecutableTests.md). | Surefire XML for the selected methods. |
| Session, history and shared Web–Android journal | Use Android JVM methods in `:app:testDebugUnitTest` with the Android SDK and the Pages selection `-ScoreHistoryOnly`. [Journal scenarios](ATF_ExecutableTests.md#web-android-score-history) | Gradle XML and the Pages adapter result for the same journal operations. |
| Components, library consumption and governance | The `regression` collection checks domain and release contracts. The `infrastructure` collection targets qualification and governance. [Collection registry](../../../config/test-collections.json) | Manifest, execution receipt, original XML and Extent from the selected run. |
| Android UI on the installed build | Choose a focused journey from [Android acceptance](../adapters/ATF_Android.md). Use its runner and device lease. | Native receipt, observed comparisons and the frame accepted by the oracle. |
| Web UI in a real browser | Choose the built page and run the [browser acceptance journey](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp). | Build or page identity, observations and original captures from that journey. |

## Run a focused check

The Maven example pairs two scoring cases. One checks finish order, each seat's hand score, total and contributions. The other rejects settlement with a missing confirmed value.

Run from the project root after preparing the Maven cache. Use the separate PowerShell command when the change requires the full regression collection.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions,ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues' test
.\scripts\run-rentz-components.ps1 -Collection regression
~~~

In the focused Surefire XML, confirm both named methods ran and passed. A successful command exit alone does not identify which scenarios ran.

After the collection, open `component-suite-extent.html` and compare the selected cases with `component-suite-input.json` and `result.json` in the same run. The focused Maven command produces its own Surefire results. [Component evidence](ATF_Components.md) · [Qualification](ATF_Qualification.md)

<a id="focused-selection-receipt"></a>

### Focused JVM selection receipt

From the project root, choose a fresh external directory and the methods to verify. The launcher extracts the Git commit and keeps the Maven log, original XML and HTML reports emitted by the selection. Its `evidence/result.json` records the commit, tree, selector, outcome and SHA-256 of each file.

~~~powershell
$commit = (git rev-parse HEAD).Trim()
.\scripts\run-rentz-jvm-evidence.ps1 -RunRoot $evidenceRoot -SourceCommit $commit -Module rentz-lab-app/game-core -Selector 'ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues'
~~~

[GitHub Actions JVM qualification](../../../.github/workflows/rentz-jvm-qualification.yml) runs the `quick` selection at the requested commit and publishes its evidence directory. This selection covers the registered JVM checks.
