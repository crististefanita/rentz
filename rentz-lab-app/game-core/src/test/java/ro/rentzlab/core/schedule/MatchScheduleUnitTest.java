package ro.rentzlab.core.schedule;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import ro.rentzlab.ai.FullMatchRollout;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.OpeningDeal;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.core.progress.PublicProgress;
import ro.rentzlab.core.sequence.SequenceOpening;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.*;

@RentzUnitLayer
class MatchScheduleUnitTest {
    private static final ScoreProfile SCORING = ScoreProfile.laboratory();
    private static final MatchSchedule TWO_CONTRACTS = new MatchSchedule(EnumSet.of(Contract.TRICKS, Contract.WHIST));

    @Test void defaultRemainsEightAndPortfolioIsImmutable() {
        var source = EnumSet.of(Contract.WHIST);
        var schedule = new MatchSchedule(source);
        source.add(Contract.RENTZ);
        assertEquals(Set.of(Contract.WHIST), schedule.contracts());
        assertThrows(UnsupportedOperationException.class, () -> schedule.contracts().clear());
        assertThrows(IllegalArgumentException.class, () -> new MatchSchedule(Set.of()));
        for (int players = 3; players <= 6; players++) {
            assertEquals(8 * players, new RentzMatch(players, 42, SCORING).observe(0).matchHands());
        }
    }

    @Test void everySeatChoosesOnlyItsPortfolioAndTheMatchEndsOnTheLastEnabledHand() {
        for (int players = 3; players <= 6; players++) {
            var game = begin(players, players - 1, TWO_CONTRACTS);
            var chosen = new ArrayList<Set<Contract>>();
            for (int seat = 0; seat < players; seat++) chosen.add(new HashSet<>());
            for (int index = 0; index < 2 * players; index++) {
                var choice = game.observe((players - 1 + index) % players);
                assertEquals(choice.seat(), choice.chooser());
                assertEquals(2 * players, choice.matchHands());
                assertFalse(choice.available().contains(Contract.TOTALS));
                assertThrows(IllegalStateException.class, () -> game.choose(choice.seat(), Contract.TOTALS, false));
                assertEquals(choice, game.observe(choice.seat()));
                var contract = choice.available().iterator().next();
                if (choice.available().size() == 1) {
                    assertThrows(IllegalStateException.class, () -> game.choose(choice.seat(), contract, true));
                }
                assertTrue(chosen.get(choice.seat()).add(contract));
                game.choose(choice.seat(), contract, false);
                playTricks(game);
                var phase = game.observe(0).phase();
                if (index + 1 == 2 * players) {
                    assertEquals(RentzMatch.Phase.MATCH_END, phase);
                    assertThrows(IllegalStateException.class, game::nextHand);
                } else {
                    assertEquals(RentzMatch.Phase.DEAL_END, phase);
                    game.nextHand();
                }
            }
            assertEquals(2 * players, game.history().size());
            chosen.forEach(picks -> assertEquals(TWO_CONTRACTS.contracts(), picks));
        }
    }

    @Test void continuationReusesThePortfolioAndRejectsAnIncompatiblePublicLedger() {
        var game = begin(3, 0, TWO_CONTRACTS);
        game.choose(0, Contract.TRICKS, true);
        playTricks(game);
        game.nextHand();
        var view = game.observe(1);
        var deck = Card.deck(3);
        var sampled = new OpeningDeal(List.of(deck.subList(0, 8), deck.subList(8, 16), deck.subList(16, 24)));
        var continuation = FullMatchRollout.restore(view, sampled, 81, SCORING, Contract.WHIST);
        assertEquals(view.matchHands(), continuation.observe(1).matchHands());
        assertEquals(Set.of(Contract.WHIST), continuation.observe(0).available());
        assertEquals(view.totals(), continuation.observe(1).totals());
        assertThrows(IllegalArgumentException.class, () -> PublicProgress.restore(3, SCORING, 1, game.history(),
                new MatchSchedule(Set.of(Contract.WHIST))));
    }

    private static RentzMatch begin(int players, int first, MatchSchedule schedule) {
        return new RentzMatch(players, 42, SCORING, first, RentzMatch.DealEnding.UNIQUE_LAST,
                SequenceOpening.ACTIVE_MIDDLE, schedule);
    }

    private static void playTricks(RentzMatch game) {
        var view = game.observe(0);
        while (view.phase() == RentzMatch.Phase.PLAY) {
            var actor = game.observe(view.turn());
            game.play(actor.seat(), actor.legal().get(0));
            view = game.observe(0);
        }
    }
}
