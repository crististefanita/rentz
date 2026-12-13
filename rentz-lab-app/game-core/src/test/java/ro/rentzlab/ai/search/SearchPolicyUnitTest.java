package ro.rentzlab.ai.search;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ro.rentzlab.ai.PolicySettings;
import ro.rentzlab.ai.SearchPolicy;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.OpeningDeal;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.RentzMatch.Observation;
import ro.rentzlab.core.RentzMatch.Phase;
import ro.rentzlab.core.ScoreProfile;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ro.rentzlab.core.Card.Suit.CLUBS;

@RentzUnitLayer
class SearchPolicyUnitTest {
    private static final ScoreProfile SCORING = ScoreProfile.laboratory();
    private static final List<Card> DECK = Card.deck(4);
    private static final OpeningDeal DEAL = new OpeningDeal(List.of(
            DECK.subList(0, 8), DECK.subList(8, 16), DECK.subList(16, 24), DECK.subList(24, 32)));
    private static final Card CLUB_JACK = new Card(CLUBS, 11);

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidChoices")
    void refusesAnObservationThatCannotChooseAContract(String reason, Observation view) {
        var rejection = assertThrows(IllegalArgumentException.class, () -> policy().choose(view));
        assertEquals("Choice observation", rejection.getMessage());
    }

    private static Stream<Arguments> invalidChoices() {
        var game = match();
        var hidden = game.observe(0);
        game.reveal(0);
        game.reveal(1);
        var chooser = game.observe(0);
        var otherSeat = game.observe(1);
        game.choose(0, Contract.RENTZ, false);
        return Stream.of(
                Arguments.of("play already started", game.observe(0)),
                Arguments.of("different chooser", otherSeat),
                Arguments.of("cards are hidden", hidden),
                Arguments.of("no offered contract",
                        withDecisionFields(chooser, chooser.phase(), chooser.seat(), chooser.legal(), Set.of())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPlays")
    void refusesAnObservationThatCannotPlayACard(String reason, Observation view) {
        var rejection = assertThrows(IllegalArgumentException.class, () -> policy().card(view));
        assertEquals("Card observation", rejection.getMessage());
    }

    private static Stream<Arguments> invalidPlays() {
        var game = match();
        game.choose(0, Contract.RENTZ, false);
        var playable = game.observe(0);
        return Stream.of(
                Arguments.of("wrong phase",
                        withDecisionFields(playable, Phase.CHOOSE, playable.seat(), playable.legal(), playable.available())),
                Arguments.of("different actor",
                        withDecisionFields(playable, playable.phase(), 1, playable.legal(), playable.available())),
                Arguments.of("no legal move",
                        withDecisionFields(playable, playable.phase(), playable.seat(), List.of(), playable.available())));
    }

    @Test
    void returnsTheOnlyLegalCardWithoutSimulatingADeal() {
        var game = match();
        game.choose(0, Contract.RENTZ, false);
        var before = game.observe(0);

        var decision = policy().card(before);

        assertEquals(List.of(CLUB_JACK), before.legal());
        assertEquals(CLUB_JACK, decision.selected());
        assertEquals("FORCED_LEGAL_CARD", decision.method());
        assertEquals(0, decision.worlds());
        assertEquals(0, decision.work().transitions());
        assertEquals(List.of(), decision.estimates());
        assertEquals(before, game.observe(0));
    }

    private static SearchPolicy policy() {
        return new SearchPolicy(SCORING, PolicySettings.defaults());
    }

    private static RentzMatch match() {
        return RentzMatch.fromOpeningDeal(DEAL, 17, SCORING, 0);
    }

    private static Observation withDecisionFields(Observation view, Phase phase, int seat, List<Card> legal,
                                                   Set<Contract> available) {
        return new Observation(seat, view.players(), view.turn(), view.chooser(), view.handNumber(), phase,
                view.contract(), view.blind(), view.revealed(), view.hand(), legal, view.handSizes(),
                view.dealPoints(), view.totals(), view.finishOrder(), view.trick(), view.seen(), view.events(),
                view.board(), available, view.completedHands(), view.sequenceOpening());
    }
}
