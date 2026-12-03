package ro.rentzlab.app.achievements;

import java.util.List;
import java.util.Set;
import org.junit.Test;
import ro.rentzlab.app.GameSession;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch;

import static org.junit.Assert.assertEquals;
import static ro.rentzlab.app.achievements.AchievementTactics.Fact.*;
import static ro.rentzlab.core.Card.Suit.*;

@AndroidComponentLayer
public class AchievementTacticsTest {
    @Test public void lostOpeningTrickAndTwoWinsGiveIndependentFactsAcrossCardFamilies() {
        var evidence = facts(Contract.TOTALS,
                play(1, CLUBS, 9), play(2, CLUBS, 14), play(3, DIAMONDS, 8), play(0, DIAMONDS, 12),
                play(2, HEARTS, 8), play(3, HEARTS, 13), play(0, HEARTS, 14), play(1, HEARTS, 9),
                play(0, CLUBS, 13), play(1, CLUBS, 10), play(2, CLUBS, 12), play(3, DIAMONDS, 9));

        assertEquals(Set.of(LOSE_FIRST, WIN_LAST, RUN_OF_TWO, AT_MOST_TWO, WIN_ANY,
                SAFE_DISCARD, QUEEN_PASSED, QUEEN_DISCARDED, FIRST_DIAMOND_PASSED, DIAMOND_DISCARDED,
                FOLLOWED_SUIT, AT_MOST_ONE_QUEEN, AT_MOST_TWO_DIAMONDS,
                TEN_CAPTURED, OPPONENT_TEN, TEN_ON_LEAD, TEN_AFTER_LOSS), evidence);
    }

    @Test public void ownTenOnTheLeadAndKingPassedAfterAWinDoNotGetOpponentOrFollowCredit() {
        var evidence = facts(Contract.KING_HEARTS,
                play(0, CLUBS, 10), play(1, CLUBS, 7), play(2, CLUBS, 8), play(3, CLUBS, 9),
                play(0, HEARTS, 7), play(1, HEARTS, 14), play(2, HEARTS, 8), play(3, HEARTS, 13));

        assertEquals(Set.of(WIN_FIRST, LOSE_LAST, WIN_ANY, AT_MOST_TWO, NO_RUN_OF_TWO,
                NO_EARLY_QUEENS, AT_MOST_ONE_QUEEN, NO_QUEENS,
                NO_EARLY_DIAMONDS, AT_MOST_TWO_DIAMONDS, NO_DIAMONDS, NO_KING,
                TEN_CAPTURED, OWN_TEN, TEN_ON_LEAD, KING_PASSED, KING_LEAD_PASSED,
                KING_PASSED_AFTER_WIN), evidence);
    }

    private static Set<AchievementTactics.Fact> facts(Contract contract, GameSession.Command... moves) {
        var points = List.of(0, 0, 0, 0);
        var result = new RentzMatch.HandResult(1, 0, contract, false, points, points);
        return AchievementTactics.from(result, List.of(moves), 11).facts();
    }

    private static GameSession.Command play(int seat, Card.Suit suit, int rank) {
        return new GameSession.Command(GameSession.Action.PLAY, seat, new Card(suit, rank), null, false);
    }
}
