package ro.rentzlab.ai;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ro.rentzlab.ai.PolicySettings.Objective;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ro.rentzlab.ai.PolicySettings.Objective.HAND_MARGIN;
import static ro.rentzlab.ai.PolicySettings.Objective.MATCH_POINTS;
import static ro.rentzlab.ai.PolicySettings.Objective.MATCH_WIN_LAST_HAND;
import static ro.rentzlab.ai.PolicySettings.Objective.MATCH_WIN_PROVEN;
import static ro.rentzlab.ai.PolicySettings.Objective.MATCH_WIN_SHARE;

@RentzUnitLayer
class MatchUtilityUnitTest {
    private static final List<Integer> SCORES = List.of(10, 10, -10, 3);

    @ParameterizedTest(name = "{0}")
    @MethodSource("objectives")
    void valuesTheSameResultUsingEachDeclaredObjective(Objective objective, double utility) {
        assertEquals(utility, MatchUtility.value(SCORES, 1, objective));
    }

    private static Stream<Arguments> objectives() {
        return Stream.of(
                Arguments.of(HAND_MARGIN, 9.0),
                Arguments.of(MATCH_POINTS, 10.0),
                Arguments.of(MATCH_WIN_SHARE, 0.5),
                Arguments.of(MATCH_WIN_LAST_HAND, 0.5),
                Arguments.of(MATCH_WIN_PROVEN, 0.5));
    }

    @Test
    void measuresTheSignedGapAgainstTheBestRival() {
        assertEquals(-20.0, MatchUtility.leaderGap(SCORES, 2));
        assertEquals(0.0, MatchUtility.leaderGap(SCORES, 1));
        assertEquals(7.0, MatchUtility.leaderGap(List.of(-15, -3, 4), 2));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputs")
    void rejectsInputsOutsideTheScoringContract(String label, List<Integer> scores, int seat, Objective objective) {
        var refusal = assertThrows(IllegalArgumentException.class, () -> MatchUtility.value(scores, seat, objective));
        assertEquals("Score objective", refusal.getMessage());
    }

    private static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of("missing score vector", null, 0, MATCH_POINTS),
                Arguments.of("too few seats", List.of(1, 2), 0, MATCH_POINTS),
                Arguments.of("too many seats", List.of(1, 2, 3, 4, 5, 6, 7), 0, MATCH_POINTS),
                Arguments.of("negative seat", SCORES, -1, MATCH_POINTS),
                Arguments.of("seat outside table", SCORES, SCORES.size(), MATCH_POINTS),
                Arguments.of("missing objective", SCORES, 0, null));
    }

    @Test
    void refusesANullScoreBeforeApplyingAnyObjective() {
        var scores = Arrays.asList(10, null, 5);
        var refusal = assertThrows(IllegalArgumentException.class, () -> MatchUtility.value(scores, 0, MATCH_POINTS));
        assertEquals("Null score", refusal.getMessage());
    }
}
