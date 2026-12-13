# Rentz executable test map

## At a glance

Each scenario links executable methods to observable outcomes and gives a focused command for each runner involved. The negative case exercises a refusal, withheld outcome or ineligible action and states what should remain unchanged.

## Scenarios

Run each PowerShell command from the project root with cached dependencies. Maven selects methods in `game-core`. Gradle selects methods in `:app:testDebugUnitTest` and needs the Android SDK, but runs on the host JVM.

| Scope | Start here |
|---|---|
| Engine and rules | [Contract choice](#contract-choice) · [Forced pass](#forced-pass) · [Closing the trick](#closing-the-trick) · [Confirmed scoring](#confirmed-scoring) · [Illegal move](#illegal-move) |
| Session | [Resuming achievement progress](#resuming-achievements) · [Automatic play](#automatic-play) · [Next hand](#next-hand) · [Saved commands](#saved-commands) |
| Shared Web–Android journals | [Score and history](#web-android-score-history) · [Rentz finish](#rentz-finish-journal) · [Trick-taking contracts](#trick-contract-journals) · [Next hand after resuming](#next-hand-after-resume) |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: From a selected case to its original evidence
    accDescr: Run the named case against the public API. The assertion follows either a confirmed transition or a refusal, and the runner records the original outcome.
    CASE["Selected case"]
    API["Public API"]
    ACCEPTED["Transition"]
    REFUSED["Refusal + state"]
    ASSERT["Assertion"]
    ORIGINAL["Original result"]
    CASE -->|applies| API
    API -->|accepts| ACCEPTED
    API -->|refuses| REFUSED
    ACCEPTED -->|compares| ASSERT
    REFUSED -->|compares| ASSERT
    ASSERT -->|records| ORIGINAL
```

<details>
<summary><strong>Legend — How to verify a selected case</strong></summary>

- **Test case.** Record the expected state before exercising the API. Compare the confirmed transition or the refusal and the state observed after it.
- **Runner.** Check the method names and verdicts in the original result. A journal method can cover multiple table sizes, with a different case count from its method count.

</details>

<a id="contract-choice"></a>
### Contract choice

- **Positive.** [`RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · The chooser leads each base contract at tables of three to six players.
- **Negative.** [`RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzRulesTest.java) · After the cards are revealed, the game rejects a blind choice and preserves the observed state.

- **Command admission.** [Unit cases](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/command/RentzCommandUnitTest.java) exercise an invalid opening seat, a different player choosing, and a second choice after play starts. The refusal preserves every seat observation.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize,ro.rentzlab.core.RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState' test
~~~

<a id="forced-pass"></a>
### Forced pass

- **Positive.** [`RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · After an ace leaves no playable card, passing advances the turn and preserves the board and score.
- **Negative.** [`RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · When a card is playable, the game rejects a pass and preserves the observed state.

- **Command admission.** [Unit cases](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/command/RentzCommandUnitTest.java) check turn ownership, phase and contract. A forced pass records the board size and advances the actor without moving cards.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation,ro.rentzlab.core.RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard' test
~~~

Use one unit selector for both command boundaries.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=RentzCommandUnitTest' test
~~~

<a id="closing-trick"></a>
### Closing the trick

- **Positive.** [`RentzSequenceTest#publicEventsKeepActorAndBoardContextAfterACompletedTrick`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · After the fourth card, the board clears and the journal retains the players and their cards.
- **Negative.** [`RentzSequenceTest#incompleteWhistTrickKeepsItsCardsAndAwardsNothing`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · After three cards, the trick stays on the board and the score is still zero.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzSequenceTest#publicEventsKeepActorAndBoardContextAfterACompletedTrick,ro.rentzlab.core.RentzSequenceTest#incompleteWhistTrickKeepsItsCardsAndAwardsNothing' test
~~~

<a id="confirmed-scoring"></a>
### Confirmed scoring

- **Positive.** [`ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java) · The rows follow finishing order and retain the hand score, total and contributions for every seat.
- **Negative.** [`ScoreSettlementTest#eachSeatRequiresBothConfirmedValues`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java) · Scoring is rejected when a seat lacks a confirmed value.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.score.ScoreSettlementTest#rentzRowsFollowFinishOrderAndPreserveSeatLedgerAndContributions,ro.rentzlab.core.score.ScoreSettlementTest#eachSeatRequiresBothConfirmedValues' test
~~~

<a id="saved-commands"></a>
### Saved commands

- **Positive.** [`SessionJsonValidationTest#commandFieldsAreTypedAndIrrelevantPayloadIsRefused`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · Restoring the original Whist journal reproduces the observation after the opening card.
- **Negative.** [`SessionJsonValidationTest#rejectsWrongPayloadForOtherwiseLegalSavedCommands`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · Changing a single command field in each of seven variants produces the checkpoint decoder's rejection before replay. The original restores the same journal and observation.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.SessionJsonValidationTest.commandFieldsAreTypedAndIrrelevantPayloadIsRefused' --tests 'ro.rentzlab.app.SessionJsonValidationTest.rejectsWrongPayloadForOtherwiseLegalSavedCommands'
~~~

<a id="resuming-achievements"></a>
### Resuming achievement progress

- **Positive.** [`RentzPublicJournalTest#manualCaptureReachesScoreAndOneSavedVisibleTactic`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzPublicJournalTest.java) · A manual capture shows 1/1. Resuming the game and repeating the command preserve a single credit.
- **Negative.** [`RentzPublicJournalTest#delegatedCaptureRetainsTheTacticButDoesNotUnlockTheManualGoal`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzPublicJournalTest.java) · A delegated capture preserves the tactic and leaves the manual target at 0/1.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzPublicJournalTest.manualCaptureReachesScoreAndOneSavedVisibleTactic' --tests 'ro.rentzlab.app.lifecycle.RentzPublicJournalTest.delegatedCaptureRetainsTheTacticButDoesNotUnlockTheManualGoal'
~~~

<a id="illegal-move"></a>
### Illegal move

- **Positive.** [`RentzBoundaryTest#followingLeadSuitAdvancesWithoutClosingTrick`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · A card of the required suit joins the trick and advances the turn to the next seat.
- **Negative.** [`RentzBoundaryTest#offSuitOwnedForeignAndOutOfDeckCardsAreRefusedBeforeMutation`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · A card of the wrong suit, another player’s card or a card outside the deck is rejected. The observed state and history stay intact.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#followingLeadSuitAdvancesWithoutClosingTrick,ro.rentzlab.core.RentzBoundaryTest#offSuitOwnedForeignAndOutOfDeckCardsAreRefusedBeforeMutation' test
~~~

<a id="automatic-play"></a>
### Automatic play

- **Positive.** [`AutoPlayComponentTest#optInMakesOneLegalChoiceAtTheSelectedDifficulty`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) · Enabling automatic play saves one legal choice at the selected difficulty.
- **Negative.** [`AutoPlayComponentTest#switchingOffRejectsAQueuedChoiceAndReturnsTheSameTurnToThePlayer`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) · Disabling it before delivery rejects the scheduled choice and returns the same turn to the player.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.AutoPlayComponentTest.optInMakesOneLegalChoiceAtTheSelectedDifficulty' --tests 'ro.rentzlab.app.lifecycle.AutoPlayComponentTest.switchingOffRejectsAQueuedChoiceAndReturnsTheSameTurnToThePlayer'
~~~

<a id="next-hand"></a>
### Next hand

- **Positive.** [`RentzBoundaryTest#nextHandAfterOneSettledTrickPreservesScoreAndHistory`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · After settlement, the next chooser starts the second hand. The total and history carry over.
- **Negative.** [`RentzBoundaryTest#nextHandBeforeSettlementPreservesTheCurrentTrick`](../../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · A next-hand request during a trick is rejected. The observed state and history stay intact.

~~~powershell
mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#nextHandAfterOneSettledTrickPreservesScoreAndHistory,ro.rentzlab.core.RentzBoundaryTest#nextHandBeforeSettlementPreservesTheCurrentTrick' test
~~~

<a id="web-android-score-history"></a>
### Web–Android score and history

- **Positive.** [`RentzScoreHistoryJournalTest#confirmsDeltaTotalAndHistoryAfterResume`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Closing the second hand shows separate hand points and running totals in seat order. Resuming preserves both history rows and replaying the closing card adds no row.
- **Negative.** [`RentzScoreHistoryJournalTest#rejectsEarlyAdvanceWithoutChangingConfirmedHistory`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Trying to advance early keeps the saved state and the first history row. The second hand still has no confirmed score.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · The Pages adapter checks the same values and row order. It also checks HTTP 400 for early advance and 409 for a stale closing action, with no new checkpoint in either response.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.confirmsDeltaTotalAndHistoryAfterResume' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.rejectsEarlyAdvanceWithoutChangingConfirmedHistory'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -ScoreHistoryOnly
~~~

For the Web command, set `$browserWork` to an absolute output path outside the source tree.

<a id="rentz-finish-journal"></a>
### Rentz finish at 3–6 seats

- **Positive.** [`RentzScoreHistoryJournalTest#rentzFinishPreservesPlacesAwardsAndHistoryAfterResume`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · The last action confirms the expected arrival order. Only the last finisher receives zero hand points. After resuming, the details preserve the arrival order and the single history row remains in seat order.
- **Negative.** [`RentzScoreHistoryJournalTest#rentzFinishRejectsAdvanceBeforeTheLastAction`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Trying to start the next hand before the closing action leaves the score unconfirmed, history empty and the saved journal unchanged.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · The Pages adapter checks the same four journals, including failure to advance early and rejection of an old closing command without a new checkpoint.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.rentzFinishPreservesPlacesAwardsAndHistoryAfterResume' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.rentzFinishRejectsAdvanceBeforeTheLastAction'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -RentzFinishOnly
~~~

<a id="trick-contract-journals"></a>
### Seven trick-taking contracts

- **Positive.** [`RentzScoreHistoryJournalTest#trickContractsPreserveScoreAndHistoryAfterResume`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · The same 28 journals cover seven contracts at four table sizes. A legal closing card confirms the score. Resuming preserves each seat’s hand points and running total, the contract label and the history in hand order.
- **Negative.** [`RentzScoreHistoryJournalTest#trickContractsRejectAdvanceBeforeTheLastCard`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · Advancing with one card still to play preserves the checkpoint and earlier rows without confirming a score. Replaying a closing card after settlement adds no second result.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · The Pages adapter checks the same 28 journals, including HTTP 400 for early advance and 409 for a stale closing action. Neither response supplies a replacement checkpoint.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.trickContractsPreserveScoreAndHistoryAfterResume' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.trickContractsRejectAdvanceBeforeTheLastCard'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -TrickContractsOnly
~~~

<a id="next-hand-after-resume"></a>
### Next hand after resuming

- **Positive.** [`RentzScoreHistoryJournalTest#nextHandAfterResumeRotatesChooserAndKeepsTotals`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · At 3–6 seats, resume a confirmed score and start the next hand. Verify the turn at the last bot and the return to seat 0, the player’s remaining contracts, and the same running totals and history in seat order.
- **Negative.** [`RentzScoreHistoryJournalTest#nextHandRejectsDoubleAdvanceAndPreviouslyUsedContract`](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/RentzScoreHistoryJournalTest.java) · At every table size, a second advance or reuse of the player’s consumed contract is refused. The current hand, available choices, totals, confirmed history and checkpoint stay unchanged.
- **Web.** [RentzScoreHistoryJournalComponentTest](../../../atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java) · Pages checks the bot’s saved choice and the player’s available choices after resuming. A stale advance returns HTTP 409. A fresh duplicate advance or an already-used choice returns HTTP 400 without a replacement checkpoint.

~~~powershell
.\rentz-lab-app\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.nextHandAfterResumeRotatesChooserAndKeepsTotals' --tests 'ro.rentzlab.app.lifecycle.RentzScoreHistoryJournalTest.nextHandRejectsDoubleAdvanceAndPreviouslyUsedContract'
.\atf-ui-browser\Build-RentzPages.ps1 -WorkRoot $browserWork -NextHandOnly
~~~

## Reading the result

| Runner | Original result | What to verify |
|---|---|---|
| Maven | `rentz-lab-app/game-core/target/surefire-reports/` | The named methods ran with no failures or skips. Contract choice produces five invocations, including the refusal. |
| Gradle Android JVM | `rentz-lab-app/app/build/test-results/testDebugUnitTest/` | Both selected methods ran with no failures or skips. A method can loop over several fixture cases. |
| Pages on JVM | Focused PowerShell output and exit code | The selector ran the intended journal and printed all cases it covers. For next-hand resumption, check the 3, 4, 5 and 6 seat cases. |

Use the [strategy’s evidence guide](ATF_TestingStrategy.md#rulare-și-dovezi) to decide when the change also needs platform or release evidence.

## Maintenance

- Keep both observable outcomes beside the linked methods and use one exact, copyable selector per scenario.
- [Map governance](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) checks the source and JUnit declaration of both methods and verifies that the Maven or Gradle selector runs exactly those methods.
- [The testing strategy](ATF_TestingStrategy.md) explains when a transition also needs an adapter or platform check.
