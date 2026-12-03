# Rentz executable test map

## At a glance

Each row links a game rule to an accepted move, a rejected move and the command that runs those two checks. Both checks run in the JVM and stop at the transition under review.

## Scenarios

Run the commands from the project root with the Maven dependencies available locally.

| Scenario | Positive method | Negative case | Minimal command |
|---|---|---|---|
| Contract choice | [`RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · The chooser leads each base contract at tables of three to six players. | [`RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzRulesTest.java) · After the cards are revealed, the game rejects a blind choice and preserves the observed state. | `mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize,ro.rentzlab.core.RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState' test` |
| Forced pass | [`RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · After an ace leaves no playable card, passing advances the turn and preserves the board and score. | [`RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · When a card is playable, the game rejects a pass and preserves the observed state. | `mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation,ro.rentzlab.core.RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard' test` |

## Maintenance

- Keep the observable outcome beside each method, including the state preserved after a refusal.
- [Map governance](../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) checks the source and JUnit declaration of both methods and verifies that the Maven selector runs exactly those methods.
- [The testing strategy](ATF_TestingStrategy.md) explains when a transition also needs an adapter or platform check.
