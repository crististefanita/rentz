package ro.rentzlab.core.progress;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch.HandResult;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RentzUnitLayer
class PublicProgressUnitTest {
    private static final int PLAYERS = 3;
    private static final List<Integer> ZERO = List.of(0, 0, 0);
    private static final ScoreProfile ZERO_PROFILE = new ScoreProfile(0, 0, 0, 0, 0, 0,
            List.of(0, 0, 0, 0, 0, 0));

    @Test
    void seedsEveryPortfolioAtTheSelectedOpeningSeat() {
        var restored = PublicProgress.restore(PLAYERS, ZERO_PROFILE, 2, List.of());

        assertEquals(2, restored.firstChooser());
        assertEquals(ZERO, restored.totals());
        var portfolio = EnumSet.allOf(Contract.class);
        assertEquals(List.of(portfolio, portfolio, portfolio), restored.remaining());
        assertEquals(List.of(), restored.completed());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, PLAYERS})
    void rejectsAnOpeningSeatOutsideTheTable(int openingSeat) {
        assertRejected("First chooser", ZERO_PROFILE, openingSeat, List.of());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRows")
    void rejectsAScheduleDefectBeforeCountingTheRow(String label, HandResult row) {
        var valid = zeroRow(1, 0, Contract.TRICKS, false);

        assertRejected("Public contract schedule", ZERO_PROFILE, 2, List.of(valid, row));
    }

    private static Stream<Arguments> invalidRows() {
        return Stream.of(
                Arguments.of("chooser skips a seat", zeroRow(2, 2, Contract.TRICKS, false)),
                Arguments.of("missing contract", zeroRow(2, 1, null, false)),
                Arguments.of("missing hand score", new HandResult(2, 1, Contract.TRICKS, false, List.of(0, 0), ZERO)),
                Arguments.of("extra cumulative score",
                        new HandResult(2, 1, Contract.TRICKS, false, ZERO, List.of(0, 0, 0, 0))));
    }

    @Test
    void refusesAContractOnlyAfterItsChooserHasUsedIt() {
        var ledger = new ArrayList<>(zeroRounds().subList(0, 3));
        var restored = PublicProgress.restore(PLAYERS, ZERO_PROFILE, 0, ledger);
        assertEquals(List.of(false, false, false), restored.remaining().stream()
                .map(contracts -> contracts.contains(Contract.TRICKS)).toList());

        ledger.add(zeroRow(4, 0, Contract.TRICKS, false));
        assertRejected("Public contract schedule", ZERO_PROFILE, 1, ledger);
    }

    @Test
    void admitsTheLastContractOnlyWhenItIsExposed() {
        var ledger = new ArrayList<>(zeroRounds().subList(0, 7 * PLAYERS));
        ledger.add(zeroRow(22, 0, Contract.RENTZ, true));

        assertRejected("Public contract schedule", ZERO_PROFILE, 1, ledger);

        ledger.set(21, zeroRow(22, 0, Contract.RENTZ, false));
        var restored = PublicProgress.restore(PLAYERS, ZERO_PROFILE, 1, ledger);
        assertEquals(List.of(Set.of(), Set.of(Contract.RENTZ), Set.of(Contract.RENTZ)), restored.remaining());
    }

    @Test
    void restoresThePenultimateLedgerAndRejectsAnAlreadyCompletedMatch() {
        var finished = zeroRounds();
        var penultimate = finished.subList(0, finished.size() - 1);
        var restored = PublicProgress.restore(PLAYERS, ZERO_PROFILE, 2, penultimate);

        assertEquals(penultimate, restored.completed());
        assertEquals(List.of(Set.of(), Set.of(), Set.of(Contract.RENTZ)), restored.remaining());
        assertRejected("No unplayed hand in public progress", ZERO_PROFILE, 0, finished);
    }

    @Test
    void rejectsAPenaltyBelowTheWholeHandFundEvenIfTheRowBalances() {
        var points = List.of(-81, 1, 0);
        var row = new HandResult(1, 0, Contract.TRICKS, false, points, points);

        assertRejected("Public hand score range", ScoreProfile.laboratory(), 1, List.of(row));
    }

    private static List<HandResult> zeroRounds() {
        var rows = new ArrayList<HandResult>();
        for (var contract : Contract.values()) {
            for (int chooser = 0; chooser < PLAYERS; chooser++) {
                rows.add(zeroRow(rows.size() + 1, chooser, contract, false));
            }
        }
        return rows;
    }

    private static HandResult zeroRow(int number, int chooser, Contract contract, boolean blind) {
        return new HandResult(number, chooser, contract, blind, ZERO, ZERO);
    }

    private static void assertRejected(String reason, ScoreProfile profile, int next, List<HandResult> ledger) {
        assertEquals(reason, assertThrows(IllegalArgumentException.class,
                () -> PublicProgress.restore(PLAYERS, profile, next, ledger)).getMessage());
    }
}
