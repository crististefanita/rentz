package ro.rentzlab.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ro.rentzlab.ai.search.RolloutBudget;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.OpeningDeal;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ro.rentzlab.core.Card.Suit.CLUBS;
import static ro.rentzlab.core.Card.Suit.DIAMONDS;
import static ro.rentzlab.core.Card.Suit.HEARTS;

@RentzUnitLayer
class FullMatchRolloutUnitTest {
    private static final ScoreProfile SCORING = ScoreProfile.laboratory();
    private static final Card CLUB_JACK = new Card(CLUBS, 11);
    private static final Card DIAMOND_JACK = new Card(DIAMONDS, 11);
    private static final OpeningDeal WORLD = openingWithForcedPass();

    @Test
    void opensAContractFromThePublicChoice() {
        var choice = RentzMatch.fromOpeningDeal(WORLD, 17, SCORING, 0).observe(0);
        var budget = new RolloutBudget(1);

        var restored = FullMatchRollout.restore(choice, WORLD, 23, SCORING, Contract.WHIST, budget).observe(0);

        assertEquals(Contract.WHIST, restored.contract());
        assertEquals(RentzMatch.Phase.PLAY, restored.phase());
        assertEquals(0, restored.turn());
        assertEquals(List.of(0, 0, 0, 0), restored.totals());
        assertEquals(1, budget.used());
    }

    @Test
    void replaysACardAndForcedPassInOrder() {
        var observation = afterForcedPass();
        var budget = new RolloutBudget(3);

        var restored = FullMatchRollout.restore(observation, WORLD, 23, SCORING, Contract.RENTZ, budget).observe(2);

        assertEquals(observation.events(), restored.events());
        assertEquals(List.of(RentzMatch.Action.CHOOSE, RentzMatch.Action.PLAY, RentzMatch.Action.PASS),
                restored.events().stream().map(RentzMatch.TurnEvent::action).toList());
        assertEquals(2, restored.turn());
        assertEquals(List.of(CLUB_JACK), restored.board());
        assertEquals(Set.of(DIAMOND_JACK, new Card(HEARTS, 11)), new HashSet<>(restored.legal()));
        assertEquals(3, budget.used());
    }

    @ParameterizedTest
    @EnumSource(Divergence.class)
    void rejectsDivergentPublicState(Divergence divergence) {
        var observation = diverge(afterForcedPass(), divergence);
        var budget = new RolloutBudget(3);

        var failure = assertThrows(IllegalArgumentException.class,
                () -> FullMatchRollout.restore(observation, WORLD, 23, SCORING, Contract.RENTZ, budget));

        assertEquals(divergence.diagnostic, failure.getMessage());
        assertEquals(divergence.spent, budget.used());
    }

    private static RentzMatch.Observation afterForcedPass() {
        var game = RentzMatch.fromOpeningDeal(WORLD, 17, SCORING, 0);
        game.choose(0, Contract.RENTZ, false);
        game.play(0, CLUB_JACK);
        game.pass(1);
        return game.observe(2);
    }

    private static OpeningDeal openingWithForcedPass() {
        var deck = new ArrayList<>(Card.deck(4));
        // Seat 1 has neither an opener nor a card adjacent to the club jack.
        Collections.swap(deck, deck.indexOf(DIAMOND_JACK), deck.indexOf(new Card(HEARTS, 7)));
        return new OpeningDeal(List.of(deck.subList(0, 8), deck.subList(8, 16),
                deck.subList(16, 24), deck.subList(24, 32)));
    }

    private static RentzMatch.Observation diverge(RentzMatch.Observation view, Divergence change) {
        return new RentzMatch.Observation(
                view.seat(), view.players(), change == Divergence.TURN ? 1 : view.turn(), view.chooser(),
                change == Divergence.HAND_NUMBER ? 2 : view.handNumber(), view.phase(), view.contract(),
                view.blind(), view.revealed(), view.hand(), change == Divergence.LEGAL_CARDS ? List.of() : view.legal(),
                view.handSizes(), change == Divergence.DEAL_POINTS ? List.of(1, 0, 0, 0) : view.dealPoints(),
                change == Divergence.TOTALS ? List.of(1, 0, 0, 0) : view.totals(),
                view.finishOrder(), view.trick(), view.seen(), view.events(), view.board(), view.available(),
                view.completedHands(), view.sequenceOpening());
    }

    enum Divergence {
        HAND_NUMBER("Complete public match progress required", 0),
        TOTALS("Public score ledger differs from totals", 0),
        TURN("Sampled replay differs from public state", 3),
        LEGAL_CARDS("Sampled replay differs from public state", 3),
        DEAL_POINTS("Sampled replay differs from public state", 3);

        final String diagnostic;
        final int spent;

        Divergence(String diagnostic, int spent) {
            this.diagnostic = diagnostic;
            this.spent = spent;
        }
    }
}
