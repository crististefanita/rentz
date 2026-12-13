package ro.rentzlab.ai.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import ro.rentzlab.ai.KnowledgeSampler;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.OpeningDeal;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static ro.rentzlab.core.Card.Suit.CLUBS;
import static ro.rentzlab.core.Card.Suit.DIAMONDS;
import static ro.rentzlab.core.Card.Suit.HEARTS;
import static ro.rentzlab.core.Card.Suit.SPADES;

@RentzUnitLayer
class LastTricksWinProofUnitTest {
    private static final Card JACK = new Card(HEARTS, 11);
    private static final Card ACE = new Card(HEARTS, 14);
    private static final ScoreProfile SCORING = ScoreProfile.laboratory();

    private static final List<List<Card>> HISTORY = List.of(
            List.of(new Card(CLUBS, 14), new Card(DIAMONDS, 12), new Card(CLUBS, 10)),
            List.of(new Card(CLUBS, 13), new Card(HEARTS, 9), new Card(CLUBS, 11)),
            List.of(new Card(DIAMONDS, 14), new Card(DIAMONDS, 10), new Card(CLUBS, 12)),
            List.of(new Card(DIAMONDS, 13), new Card(DIAMONDS, 11), new Card(HEARTS, 10)),
            List.of(new Card(SPADES, 14), new Card(SPADES, 9), new Card(SPADES, 10)),
            List.of(new Card(SPADES, 13), new Card(SPADES, 11), new Card(SPADES, 12)));
    private static final List<List<Card>> UNPLAYED = List.of(
            List.of(JACK, ACE),
            List.of(new Card(DIAMONDS, 9), new Card(HEARTS, 13)),
            List.of(new Card(CLUBS, 9), new Card(HEARTS, 12)));

    @Test
    void replacesAReferenceThatWinsOnlyOneFeasibleDeal() {
        var endgame = endgameWithTotals(List.of(0, 50, 0));
        var sampler = new KnowledgeSampler(endgame);
        // Both replies must follow hearts. The king's seat can vary, and only the ace wins both tricks.
        assertEquals(2, sampler.exactSmallWorlds(2).size());
        assertEquals(ACE, LastTricksWinProof.alternative(endgame, sampler, JACK, 2, SCORING, new RolloutBudget(4096)));
        assertNull(LastTricksWinProof.alternative(endgame, sampler, ACE, 2, SCORING, new RolloutBudget(4096)));
    }

    @Test
    void keepsTheReferenceWhenTheAlternativeOnlyTiesForFirst() {
        var endgame = endgameWithTotals(List.of(0, 80, 0));

        assertNull(LastTricksWinProof.alternative(
                endgame, new KnowledgeSampler(endgame), JACK, 2, SCORING, new RolloutBudget(4096)));
    }

    @Test
    void refusesToCertifyAPrefixOfTheFeasibleDeals() {
        var endgame = endgameWithTotals(List.of(0, 50, 0));
        var budget = new RolloutBudget(4096);

        assertNull(LastTricksWinProof.alternative(endgame, new KnowledgeSampler(endgame), JACK, 1, SCORING, budget));
        assertEquals(0, budget.used());
    }

    @Test
    void refusesToCertifyWhenReplayExhaustsTheTransitionBudget() {
        var endgame = endgameWithTotals(List.of(0, 50, 0));
        var budget = new RolloutBudget(1);

        assertNull(LastTricksWinProof.alternative(endgame, new KnowledgeSampler(endgame), JACK, 2, SCORING, budget));
        assertEquals(1, budget.used());
    }

    private static RentzMatch.Observation endgameWithTotals(List<Integer> totals) {
        var hands = new ArrayList<List<Card>>();
        for (int seat = 0; seat < UNPLAYED.size(); seat++) {
            var hand = new ArrayList<>(UNPLAYED.get(seat));
            for (var trick : HISTORY) {
                hand.add(trick.get(seat));
            }
            hands.add(hand);
        }
        var game = RentzMatch.fromOpeningDeal(new OpeningDeal(hands), 0, SCORING, 0);
        game.choose(0, Contract.WHIST, false);
        for (var trick : HISTORY) {
            for (int seat = 0; seat < trick.size(); seat++) {
                game.play(seat, trick.get(seat));
            }
        }
        var view = game.observe(0);
        assertEquals(0, view.turn());
        assertEquals(List.of(60, 0, 0), view.dealPoints());
        assertEquals(Set.of(JACK, ACE), Set.copyOf(view.legal()));
        return new RentzMatch.Observation(
                view.seat(), view.players(), view.turn(), view.chooser(), view.handNumber(), view.phase(), view.contract(),
                view.blind(), view.revealed(), view.hand(), view.legal(), view.handSizes(), view.dealPoints(), totals,
                view.finishOrder(), view.trick(), view.seen(), view.events(), view.board(), view.available(),
                view.completedHands(), view.sequenceOpening());
    }
}
