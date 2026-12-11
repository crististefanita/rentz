package ro.rentzlab.core.score;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.HandScoring;
import ro.rentzlab.core.HandScoring.Contribution;
import ro.rentzlab.core.RentzMatch.HandResult;
import ro.rentzlab.testing.RentzUnitLayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RentzUnitLayer
class HandScoringUnitTest {
    private static final List<Integer> RENTZ_POINTS = List.of(300, 200, 100, 0);
    private static final List<List<Contribution>> RENTZ_SEATS = RENTZ_POINTS.stream()
            .map(points -> List.of(new Contribution(Contract.RENTZ, 1, points)))
            .toList();

    @Test
    void acceptsLegacySettlementWithNoBreakdown() {
        var result = new HandResult(1, 0, Contract.RENTZ, false, RENTZ_POINTS, RENTZ_POINTS);

        assertEquals(new HandScoring(List.of(), List.of()), result.scoring());
    }

    @Test
    void acceptsRentzBreakdownIncludingTheZeroPointSeat() {
        var scoring = new HandScoring(RENTZ_SEATS, List.of(0, 1, 2, 3));

        assertEquals(scoring, result(Contract.RENTZ, RENTZ_POINTS, scoring).scoring());
    }

    @Test
    void acceptsAllTotalsCategoriesIncludingZeroContributions() {
        var categories = List.of(new Contribution(Contract.TRICKS, 1, -10),
                new Contribution(Contract.QUEENS, 0, 0), new Contribution(Contract.DIAMONDS, 1, -20),
                new Contribution(Contract.KING_HEARTS, 0, 0));
        var scoring = new HandScoring(List.of(categories), List.of());

        assertEquals(scoring, result(Contract.TOTALS, List.of(-30), scoring).scoring());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidOrders")
    void rejectsMalformedRentzOrder(String label, List<Integer> order) {
        assertRejected("Invalid finishing order", Contract.RENTZ, RENTZ_POINTS,
                new HandScoring(RENTZ_SEATS, order));
    }

    private static Stream<Arguments> invalidOrders() {
        return Stream.of(
                Arguments.of("missing place", List.of(0, 1, 2)),
                Arguments.of("a seat occupies two places", List.of(0, 1, 1, 3)),
                Arguments.of("seat below zero", List.of(0, 1, 2, -1)),
                Arguments.of("seat at the table size", List.of(0, 1, 2, 4)));
    }

    @Test
    void rejectsFinishingOrderWithoutBreakdown() {
        assertRejected("Missing seat breakdown", Contract.RENTZ, RENTZ_POINTS,
                new HandScoring(List.of(), List.of(0, 1, 2, 3)));
    }

    @Test
    void rejectsOnlySomeOfTheSeatsBeingPresent() {
        assertRejected("Missing seat breakdown", Contract.RENTZ, RENTZ_POINTS,
                new HandScoring(RENTZ_SEATS.subList(0, 3), List.of(0, 1, 2, 3)));
    }

    @Test
    void rejectsAnOrderForATrickContract() {
        assertRejected("Unexpected finishing order", Contract.WHIST, List.of(10),
                new HandScoring(List.of(List.of(new Contribution(Contract.WHIST, 1, 10))), List.of(0)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidContributions")
    void rejectsMalformedCategory(String label, List<Contribution> seat, String reason) {
        assertRejected(reason, Contract.WHIST, List.of(10), new HandScoring(List.of(seat), List.of()));
    }

    private static Stream<Arguments> invalidContributions() {
        return Stream.of(
                Arguments.of("missing category", List.of(), "Missing score category"),
                Arguments.of("another category with the same points", List.of(new Contribution(Contract.TRICKS, 1, 10)),
                        "Invalid score category"),
                Arguments.of("negative count with the same points", List.of(new Contribution(Contract.WHIST, -1, 10)),
                        "Invalid score category"));
    }

    @Test
    void rejectsATotalsBreakdownWhoseSumWouldWrapToTheReportedScore() {
        var categories = List.of(new Contribution(Contract.TRICKS, 1, Integer.MIN_VALUE),
                new Contribution(Contract.QUEENS, 0, 0), new Contribution(Contract.DIAMONDS, 0, 0),
                new Contribution(Contract.KING_HEARTS, 1, Integer.MIN_VALUE));

        assertRejected("Breakdown differs from settlement", Contract.TOTALS, List.of(0),
                new HandScoring(List.of(categories), List.of()));
    }

    private static HandResult result(Contract contract, List<Integer> points, HandScoring scoring) {
        return new HandResult(1, 0, contract, false, points, points, scoring);
    }

    private static void assertRejected(String reason, Contract contract, List<Integer> points, HandScoring scoring) {
        assertEquals(reason, assertThrows(IllegalArgumentException.class,
                () -> result(contract, points, scoring)).getMessage());
    }
}
