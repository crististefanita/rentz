package ro.rentzlab.ai.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.OpeningDeal;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ro.rentzlab.core.Card.Suit.CLUBS;
import static ro.rentzlab.core.Card.Suit.DIAMONDS;
import static ro.rentzlab.core.Card.Suit.HEARTS;
import static ro.rentzlab.core.Card.Suit.SPADES;

@RentzUnitLayer
class DecisionEvaluatorUnitTest {
    private static final ScoreProfile SCORING = ScoreProfile.laboratory();
    private static final List<Card> DECK = Card.deck(4);
    private static final OpeningDeal WORLD = dealFrom(DECK);
    private static final Card CLUB_ACE = new Card(CLUBS, 14);
    private static final int ACTIONS_THROUGH_FIRST_TRICK = 5;

    @Test
    void reconstructsTheDecisionAfterTheFirstTrick() {
        var budget = new RolloutBudget(ACTIONS_THROUGH_FIRST_TRICK);
        var replay = DecisionEvaluator.restore(afterFirstTrick(), WORLD, Contract.TRICKS, SCORING, budget).observe(0);

        assertEquals(0, replay.turn());
        assertEquals(List.of(-10, 0, 0, 0), replay.dealPoints());
        assertEquals(DECK.subList(0, 7), replay.legal());
        assertEquals(ACTIONS_THROUGH_FIRST_TRICK, budget.used());
    }

    @Test
    void replaysTheForcedPassBeforeTheNextDecision() {
        var deck = new ArrayList<>(DECK);
        var diamondJack = new Card(DIAMONDS, 11);
        Collections.swap(deck, deck.indexOf(diamondJack), deck.indexOf(new Card(HEARTS, 7)));
        var deal = dealFrom(deck);
        var game = RentzMatch.fromOpeningDeal(deal, 0, SCORING, 0);
        var clubJack = new Card(CLUBS, 11);
        game.choose(0, Contract.RENTZ, false);
        game.play(0, clubJack);
        game.pass(1);
        var budget = new RolloutBudget(3);

        var restored = DecisionEvaluator.restore(game.observe(2), deal, Contract.RENTZ, SCORING, budget).observe(2);
        assertEquals(2, restored.turn());
        assertEquals(List.of(clubJack), restored.board());
        assertEquals(game.observe(2).events(), restored.events());
        assertEquals(3, budget.used());
    }

    @ParameterizedTest
    @EnumSource(DifferentFact.class)
    void refusesToContinueWhenOnePublicFactDisagrees(DifferentFact fact) {
        var view = afterFirstTrick();
        var changed = new RentzMatch.Observation(
                view.seat(), view.players(), fact == DifferentFact.TURN ? 1 : view.turn(), view.chooser(),
                view.handNumber(), view.phase(), view.contract(), view.blind(), view.revealed(), view.hand(),
                fact == DifferentFact.LEGAL_CARDS ? List.of() : view.legal(), view.handSizes(),
                fact == DifferentFact.DEAL_POINTS ? List.of(0, 0, 0, 0) : view.dealPoints(),
                view.totals(), view.finishOrder(), view.trick(), view.seen(), view.events(), view.board(),
                view.available(), view.completedHands(), view.sequenceOpening());
        var budget = new RolloutBudget(ACTIONS_THROUGH_FIRST_TRICK);

        var refusal = assertThrows(IllegalArgumentException.class,
                () -> DecisionEvaluator.restore(changed, WORLD, Contract.TRICKS, SCORING, budget));
        assertEquals("Sampled replay differs from public state", refusal.getMessage());
        assertEquals(ACTIONS_THROUGH_FIRST_TRICK, budget.used());
    }

    private static RentzMatch.Observation afterFirstTrick() {
        var match = RentzMatch.fromOpeningDeal(WORLD, 0, SCORING, 0);
        match.choose(0, Contract.TRICKS, false);
        match.play(0, CLUB_ACE);
        match.play(1, new Card(DIAMONDS, 7));
        match.play(2, new Card(HEARTS, 7));
        match.play(3, new Card(SPADES, 7));
        return match.observe(0);
    }

    private static OpeningDeal dealFrom(List<Card> deck) {
        return new OpeningDeal(List.of(deck.subList(0, 8), deck.subList(8, 16),
                deck.subList(16, 24), deck.subList(24, 32)));
    }

    enum DifferentFact { TURN, LEGAL_CARDS, DEAL_POINTS }
}
