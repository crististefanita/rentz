package ro.rentzlab.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.OpeningDeal;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.RentzMatch.Observation;
import ro.rentzlab.core.RentzMatch.TurnEvent;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ro.rentzlab.core.Card.Suit.CLUBS;
import static ro.rentzlab.core.Card.Suit.DIAMONDS;
import static ro.rentzlab.core.RentzMatch.Action.PASS;
import static ro.rentzlab.core.RentzMatch.Action.PLAY;

@RentzUnitLayer
class KnowledgeSamplerUnitTest {
    private static final List<Card> DECK = Card.deck(4);
    private static final Card CLUB_SEVEN = new Card(CLUBS, 7);
    private static final Card DIAMOND_SEVEN = new Card(DIAMONDS, 7);
    private static final OpeningDeal DEAL = new OpeningDeal(List.of(
            DECK.subList(0, 8), DECK.subList(8, 16), DECK.subList(16, 24), DECK.subList(24, 32)));

    @Test
    void samplesAFeasibleWorldFromThePublicTrick() {
        var view = afterTwoPlays().observe(2);
        var sampler = new KnowledgeSampler(view);
        var world = sampler.sample(17);

        assertEquals(world, sampler.sample(17));
        assertEquals(new HashSet<>(view.hand()), new HashSet<>(world.hands().get(2)));
        assertEquals(new HashSet<>(DECK), new HashSet<>(world.hands().stream().flatMap(List::stream).toList()));
        assertEquals(22, sampler.unknownCards().size());
        assertFalse(world.hands().get(1).stream().anyMatch(card -> card.suit() == CLUBS));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidEvents")
    void refusesAnInvalidPublicEvent(String reason, TurnEvent changed, String diagnostic) {
        var view = afterTwoPlays().observe(1);
        var events = new ArrayList<>(view.events());
        events.set(events.size() - 1, changed);

        assertRejected(diagnostic, copy(view, events, view.seen(), view.hand(), view.handSizes()));
    }

    private static Stream<Arguments> invalidEvents() {
        return Stream.of(
                Arguments.of("sequence gap", new TurnEvent(4, 1, PLAY, DIAMOND_SEVEN, 0), "Public event sequence"),
                Arguments.of("negative seat", new TurnEvent(3, -1, PLAY, DIAMOND_SEVEN, 0), "Public event sequence"),
                Arguments.of("seat outside table", new TurnEvent(3, 4, PLAY, DIAMOND_SEVEN, 0), "Public event sequence"),
                Arguments.of("duplicate play", new TurnEvent(3, 1, PLAY, CLUB_SEVEN, 0), "Public card duplicate or outside deck"),
                Arguments.of("card outside deck", new TurnEvent(3, 1, PLAY, new Card(CLUBS, 6), 0), "Public card duplicate or outside deck"),
                Arguments.of("pass during a trick", new TurnEvent(3, 1, PASS, null, 0), "Pass frontier"));
    }

    @Test
    void refusesAPassThatNamesTheWrongRentzBoardFrontier() {
        var game = RentzMatch.fromOpeningDeal(DEAL, 17, ScoreProfile.laboratory(), 0);
        game.choose(0, Contract.RENTZ, false);
        game.play(0, new Card(CLUBS, 11));
        var view = game.observe(1);
        var events = new ArrayList<>(view.events());
        events.add(new TurnEvent(3, 1, PASS, null, 0));

        assertRejected("Pass frontier", copy(view, events, view.seen(), view.hand(), view.handSizes()));
    }

    @Test
    void refusesASeenListInconsistentWithTheJournal() {
        var view = afterTwoPlays().observe(1);
        assertRejected("Public memory mismatch",
                copy(view, view.events(), List.of(CLUB_SEVEN), view.hand(), view.handSizes()));
    }

    @Test
    void refusesCapacityInconsistentWithAnOpponentsPlayedCards() {
        var view = afterTwoPlays().observe(1);
        assertRejected("Seat card conservation",
                copy(view, view.events(), view.seen(), view.hand(), List.of(8, 7, 8, 8)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidOwnCards")
    void refusesAnInvalidOwnHand(String reason, Card replacement, String diagnostic) {
        var view = afterTwoPlays().observe(1);
        var hand = new ArrayList<>(view.hand());
        hand.set(0, replacement);

        assertRejected(diagnostic, copy(view, view.events(), view.seen(), hand, view.handSizes()));
    }

    private static Stream<Arguments> invalidOwnCards() {
        return Stream.of(
                Arguments.of("repeated card", new Card(DIAMONDS, 9), "Own card conservation"),
                Arguments.of("outside deck", new Card(CLUBS, 6), "Own card conservation"),
                Arguments.of("already seen", DIAMOND_SEVEN, "Own card conservation"),
                Arguments.of("suit publicly shown void", new Card(CLUBS, 8), "Own hand contradicts public constraints"));
    }

    private static RentzMatch afterTwoPlays() {
        var game = RentzMatch.fromOpeningDeal(DEAL, 17, ScoreProfile.laboratory(), 0);
        game.choose(0, Contract.WHIST, false);
        game.play(0, CLUB_SEVEN);
        game.play(1, DIAMOND_SEVEN);
        return game;
    }

    private static void assertRejected(String diagnostic, Observation view) {
        var exception = assertThrows(IllegalArgumentException.class, () -> new KnowledgeSampler(view));
        assertEquals(diagnostic, exception.getMessage());
    }

    private static Observation copy(Observation view, List<TurnEvent> events, List<Card> seen,
                                    List<Card> hand, List<Integer> sizes) {
        return new Observation(view.seat(), view.players(), view.turn(), view.chooser(), view.handNumber(),
                view.phase(), view.contract(), view.blind(), view.revealed(), hand, view.legal(), sizes,
                view.dealPoints(), view.totals(), view.finishOrder(), view.trick(), seen, events, view.board(),
                view.available(), view.completedHands(), view.sequenceOpening());
    }
}
