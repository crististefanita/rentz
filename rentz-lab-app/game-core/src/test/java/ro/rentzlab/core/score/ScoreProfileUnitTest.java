package ro.rentzlab.core.score;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RentzUnitLayer
final class ScoreProfileUnitTest {
    private static final List<Integer> LEGACY_PLACES = List.of(300, 200, 100, 0, 0, 0);

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "trick penalty,   -1, 25, 20, 100, 10, 100",
            "queen penalty,   10, -1, 20, 100, 10, 100",
            "diamond penalty, 10, 25, -1, 100, 10, 100",
            "king penalty,    10, 25, 20,  -1, 10, 100",
            "trick reward,    10, 25, 20, 100, -1, 100",
            "ten reward,      10, 25, 20, 100, 10,  -1"
    })
    void rejectsNegativeScoringWeights(String field, int trick, int queen, int diamond, int king, int whist, int ten) {
        assertThrows(IllegalArgumentException.class,
                () -> new ScoreProfile(trick, queen, diamond, king, whist, ten, LEGACY_PLACES), field);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidLegacyPlaces")
    void rejectsInvalidLegacyPlaces(String reason, List<Integer> places) {
        assertThrows(IllegalArgumentException.class, () -> new ScoreProfile(10, 25, 20, 100, 10, 100, places), reason);
    }

    private static Stream<Arguments> invalidLegacyPlaces() {
        return Stream.of(
                Arguments.of("fewer than six places", List.of(300, 200, 100, 0, 0)),
                Arguments.of("null award", Arrays.asList(300, 200, 100, 0, null, 0)),
                Arguments.of("negative award", List.of(300, 200, 100, 0, 0, -1)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidTableAwards")
    void rejectsInvalidTableAwards(String reason, Map<Integer, List<Integer>> awards) {
        assertThrows(IllegalArgumentException.class, () -> withTableAwards(awards), reason);
    }

    private static Stream<Arguments> invalidTableAwards() {
        var missingRow = awardsByTable();
        missingRow.remove(3);
        var unexpectedTable = awardsByTable();
        unexpectedTable.put(7, unexpectedTable.remove(3));
        return Stream.of(
                Arguments.of("missing table row", missingRow),
                Arguments.of("out-of-range table", unexpectedTable),
                Arguments.of("wrong number of places", replaceThreePlayerAwards(List.of(300, 0))),
                Arguments.of("null place award", replaceThreePlayerAwards(Arrays.asList(300, null, 0))),
                Arguments.of("nonzero last place", replaceThreePlayerAwards(List.of(300, 200, 20))),
                Arguments.of("tied awards", replaceThreePlayerAwards(List.of(300, 300, 0))),
                Arguments.of("increasing awards", replaceThreePlayerAwards(List.of(200, 300, 0))));
    }

    @Test
    void snapshotsTableAwardsAndKeepsLegacyPlacesSeparate() {
        var awards = awardsByTable();
        var fivePlayers = new ArrayList<>(awards.get(5));
        awards.put(5, fivePlayers);
        var profile = withTableAwards(awards);

        fivePlayers.set(0, 500);
        awards.clear();

        assertEquals(List.of(300, 175, 100, 25, 0), profile.finishRewardsFor(5));
        assertEquals(List.of(300, 150, 75, 50, 25, 0), profile.finishRewardsFor(6));
        assertEquals(List.of(300, 200, 100, 0, 0), ScoreProfile.legacyLaboratory().finishRewardsFor(5));
        assertEquals(List.of(300, 200, 100), withTableAwards(null).finishRewardsFor(3));
        assertThrows(UnsupportedOperationException.class, () -> profile.finishRewardsFor(5).set(0, 500));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 7})
    void refusesFinishAwardsOutsideSupportedTableSizes(int players) {
        var profile = ScoreProfile.laboratory();
        assertThrows(IllegalArgumentException.class, () -> profile.finishRewardsFor(players));
    }

    @Test
    void checksScoreRangeAcrossAFullFourSeatMatch() {
        // Eight contracts, four seats and the blind multiplier give a factor of 64.
        int maxTenReward = Integer.MAX_VALUE / 64;
        var safe = new ScoreProfile(0, 0, 0, 0, 0, maxTenReward, List.of(0, 0, 0, 0, 0, 0));
        var unsafe = new ScoreProfile(0, 0, 0, 0, 0, maxTenReward + 1, List.of(0, 0, 0, 0, 0, 0));

        assertDoesNotThrow(() -> safe.assertMatchSafe(4));
        assertThrows(IllegalArgumentException.class, () -> unsafe.assertMatchSafe(4));
    }

    @Test
    void awardsOnlyTheTenOfClubsAndPenalizesOnlyTheKingOfHearts() {
        var profile = ScoreProfile.laboratory();
        var targets = List.of(new Card(Card.Suit.CLUBS, 10), new Card(Card.Suit.HEARTS, 13),
                new Card(Card.Suit.SPADES, 9));
        var sameRanks = List.of(new Card(Card.Suit.DIAMONDS, 10), new Card(Card.Suit.SPADES, 13),
                new Card(Card.Suit.SPADES, 9));

        assertEquals(100, profile.trickPoints(Contract.TEN_CLUBS, targets, false));
        assertEquals(200, profile.trickPoints(Contract.TEN_CLUBS, targets, true));
        assertEquals(-100, profile.trickPoints(Contract.KING_HEARTS, targets, false));
        assertEquals(0, profile.trickPoints(Contract.TEN_CLUBS, sameRanks, true));
        assertEquals(0, profile.trickPoints(Contract.KING_HEARTS, sameRanks, false));
    }

    @Test
    void rejectsTricksWithTooFewTooManyOrRepeatedCards() {
        var profile = ScoreProfile.laboratory();
        var deck = Card.deck(4);
        var repeated = List.of(deck.get(0), deck.get(1), deck.get(0));
        List<List<Card>> invalidTricks = List.of(deck.subList(0, 2), deck.subList(0, 7), repeated);
        for (var trick : invalidTricks) {
            assertThrows(IllegalArgumentException.class, () -> profile.trickPoints(Contract.WHIST, trick, false));
        }
        assertEquals(10, profile.trickPoints(Contract.WHIST, deck.subList(0, 6), false));
    }

    private static ScoreProfile withTableAwards(Map<Integer, List<Integer>> awards) {
        return new ScoreProfile(10, 25, 20, 100, 10, 100, LEGACY_PLACES, awards);
    }

    private static Map<Integer, List<Integer>> replaceThreePlayerAwards(List<Integer> threePlayers) {
        var awards = awardsByTable();
        awards.put(3, threePlayers);
        return awards;
    }

    private static Map<Integer, List<Integer>> awardsByTable() {
        return new HashMap<>(Map.of(
                3, List.of(300, 200, 0),
                4, List.of(300, 200, 100, 0),
                5, List.of(300, 175, 100, 25, 0),
                6, List.of(300, 150, 75, 50, 25, 0)));
    }
}
