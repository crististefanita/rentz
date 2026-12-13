package ro.rentzlab.core.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import static ro.rentzlab.core.Card.Suit.HEARTS;
import static ro.rentzlab.core.RentzMatch.Action.CHOOSE;
import static ro.rentzlab.core.RentzMatch.Action.PASS;
import static ro.rentzlab.core.RentzMatch.Action.PLAY;

@RentzUnitLayer
class RentzCommandUnitTest {
    private static final int PLAYERS = 4;
    private static final Card CLUB_JACK = new Card(CLUBS, 11);
    private static final ScoreProfile SCORING = ScoreProfile.laboratory();
    private static final OpeningDeal DEAL = openingWithBlockedSecondSeat();

    @ParameterizedTest
    @ValueSource(ints = {-1, PLAYERS})
    void rejectsAFirstChooserOutsideTheTable(int seat) {
        var rejection = assertThrows(IllegalArgumentException.class,
                () -> RentzMatch.fromOpeningDeal(DEAL, 17, SCORING, seat));
        assertEquals("First chooser", rejection.getMessage());
    }

    @Test
    void onlyTheConfiguredFirstChooserCanOpenTheHand() {
        var game = match(2);
        var opening = game.observe(2);
        assertEquals(RentzMatch.Phase.CHOOSE, opening.phase());
        assertEquals(2, opening.chooser());
        assertEquals(2, opening.turn());

        assertRefusedWithoutMutation(game, "Contract choice is not legal",
                () -> game.choose(0, Contract.WHIST, false));

        game.choose(2, Contract.WHIST, false);
        var accepted = game.observe(2);
        assertEquals(RentzMatch.Phase.PLAY, accepted.phase());
        assertEquals(2, accepted.turn());
        assertEquals(Contract.WHIST, accepted.contract());
        assertEquals(List.of(new TurnEvent(1, 2, CHOOSE, null, 0)), accepted.events());
        assertFalse(accepted.available().contains(Contract.WHIST));
    }

    @Test
    void rejectsASecondChoiceAfterPlayHasStarted() {
        var game = started(Contract.WHIST);
        assertRefusedWithoutMutation(game, "Contract choice is not legal",
                () -> game.choose(0, Contract.QUEENS, false));
    }

    @Test
    void rejectsAPassBeforeThereIsAnActiveContract() {
        var game = match(0);
        assertRefusedWithoutMutation(game, "Pass is not legal", () -> game.pass(0));
    }

    @Test
    void rejectsAPassDuringATrickContract() {
        var game = started(Contract.WHIST);
        assertRefusedWithoutMutation(game, "Pass is not legal", () -> game.pass(0));
    }

    @Test
    void rejectsAPassFromAnInactiveSeatEvenWhenThatSeatIsBlocked() {
        var game = started(Contract.RENTZ);
        assertRefusedWithoutMutation(game, "Pass is not legal", () -> game.pass(1));
    }

    @Test
    void recordsOneForcedPassAndTransfersTheTurnWithoutMovingCards() {
        var game = started(Contract.RENTZ);
        game.play(0, CLUB_JACK);
        var blocked = game.observe(1);
        assertEquals(1, blocked.turn());
        assertEquals(List.of(), blocked.legal());

        game.pass(1);

        var after = game.observe(1);
        assertEquals(2, after.turn());
        assertEquals(List.of(CLUB_JACK), after.board());
        assertEquals(blocked.handSizes(), after.handSizes());
        assertEquals(blocked.dealPoints(), after.dealPoints());
        assertEquals(blocked.totals(), after.totals());
        assertEquals(List.of(new TurnEvent(1, 0, CHOOSE, null, 0),
                new TurnEvent(2, 0, PLAY, CLUB_JACK, 0), new TurnEvent(3, 1, PASS, null, 1)), after.events());
    }

    private static RentzMatch started(Contract contract) {
        var game = match(0);
        game.choose(0, contract, false);
        return game;
    }

    private static RentzMatch match(int firstChooser) {
        return RentzMatch.fromOpeningDeal(DEAL, 17, SCORING, firstChooser);
    }

    private static OpeningDeal openingWithBlockedSecondSeat() {
        var deck = new ArrayList<>(Card.deck(PLAYERS));
        // Seat 1 has neither an opener nor a card adjacent to the club jack.
        Collections.swap(deck, deck.indexOf(new Card(DIAMONDS, 11)), deck.indexOf(new Card(HEARTS, 7)));
        return new OpeningDeal(IntStream.range(0, PLAYERS)
                .mapToObj(seat -> deck.subList(seat * 8, (seat + 1) * 8)).toList());
    }

    private static void assertRefusedWithoutMutation(RentzMatch game, String diagnostic, Runnable command) {
        var before = observations(game);
        var rejection = assertThrows(IllegalStateException.class, command::run);
        assertEquals(diagnostic, rejection.getMessage());
        assertEquals(before, observations(game));
    }

    private static List<Observation> observations(RentzMatch game) {
        return IntStream.range(0, PLAYERS).mapToObj(game::observe).toList();
    }
}
