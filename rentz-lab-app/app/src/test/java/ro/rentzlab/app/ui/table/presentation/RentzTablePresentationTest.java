package ro.rentzlab.app.ui.table.presentation;

import org.junit.Test;
import ro.rentzlab.ai.RentzPlayer;
import ro.rentzlab.app.GameSession;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch.Phase;

import static org.junit.Assert.*;
import static ro.rentzlab.app.ui.table.presentation.RentzTablePresentation.Turn.*;
import static ro.rentzlab.app.ui.table.presentation.RentzTablePresentation.Transition.*;

@AndroidComponentLayer
public class RentzTablePresentationTest {
    @Test public void manualDelegatedBotAndForcedPassFramesExposeDifferentControls() {
        var manual = frame(Phase.CHOOSE, HUMAN, NONE, false, false, false, false);
        assertTrue(RentzTablePresentation.playable(Phase.CHOOSE));
        assertTrue(manual.optionsEnabled());
        assertTrue(manual.toggleEnabled());
        assertFalse(manual.inputPaused());
        assertEquals(RentzTablePresentation.FollowUp.NONE, manual.followUp());

        var delegated = frame(Phase.PLAY, HUMAN, NONE, true, false, false, false);
        assertTrue(delegated.optionsEnabled());
        assertFalse(delegated.toggleEnabled());
        assertTrue(delegated.inputPaused());
        assertEquals(RentzTablePresentation.FollowUp.DELEGATE, delegated.followUp());

        var bot = frame(Phase.PLAY, BOT, NONE, false, false, false, false);
        assertFalse(bot.optionsEnabled());
        assertFalse(bot.toggleEnabled());
        assertTrue(bot.inputPaused());
        assertEquals(RentzTablePresentation.FollowUp.BOT, bot.followUp());
        var pass = frame(Phase.PLAY, FORCED_PASS, NONE, false, false, false, false);
        assertEquals(RentzTablePresentation.FollowUp.PASS, pass.followUp());

        var busyManual = frame(Phase.PLAY, HUMAN, NONE, false, true, false, false);
        assertFalse(busyManual.optionsEnabled());
        assertFalse(busyManual.toggleEnabled());
        assertTrue(busyManual.inputPaused());
        var busyAuto = frame(Phase.PLAY, BOT, NONE, true, true, false, false);
        assertTrue("Stop AutoPlay stays accessible while the worker is busy", busyAuto.optionsEnabled());
        assertEquals("A busy worker must not be queued again", RentzTablePresentation.FollowUp.NONE, busyAuto.followUp());
    }

    @Test public void arrivalAndCollectionKeepTheTableBeforeTheConfirmedScore() {
        var arrival = frame(Phase.DEAL_END, IDLE, ARRIVAL, true, false, true, false);
        assertFalse(arrival.showSettlement());
        assertFalse(arrival.autoPlay());
        assertFalse(arrival.optionsEnabled());
        assertFalse(arrival.toggleEnabled());
        assertTrue(arrival.inputPaused());
        assertEquals(RentzTablePresentation.FollowUp.ARRIVAL, arrival.followUp());

        var collection = frame(Phase.PLAY, BOT, COLLECTION, false, false, false, false);
        assertTrue(collection.inputPaused());
        assertFalse(collection.showSettlement());
        assertEquals("Collection precedes the bot's next move",
                RentzTablePresentation.FollowUp.COLLECTION, collection.followUp());
        var lastCollection = frame(Phase.DEAL_END, IDLE, COLLECTION, false, false, true, false);
        assertFalse(lastCollection.showSettlement());
        var settled = frame(Phase.DEAL_END, IDLE, NONE, false, false, true, false);
        assertTrue(settled.showSettlement());
        assertTrue(settled.nextHandAvailable());
    }

    @Test public void reviewingASettledTableDoesNotOpenTheScoreOrCarryReviewIntoTheNextHand() {
        var finished = frame(Phase.MATCH_END, IDLE, NONE, true, false, true, false);
        assertFalse(RentzTablePresentation.playable(Phase.MATCH_END));
        assertTrue(finished.showSettlement());
        assertFalse(finished.nextHandAvailable());
        assertFalse(finished.autoPlay());

        var review = frame(Phase.DEAL_END, IDLE, NONE, false, false, true, true);
        assertTrue(review.reviewTable());
        assertFalse(review.showSettlement());
        var fresh = frame(Phase.CHOOSE, HUMAN, NONE, false, false, false, true);
        assertFalse(fresh.reviewTable());
        assertFalse(fresh.showSettlement());
    }

    @Test public void realSequenceRoutesBotAndForcedPassWithoutTreatingThemAsHumanInput() {
        boolean sawBot = false;
        for (long seed : new long[]{31, 32, 33, 34, 35, 36}) {
            var session = new GameSession(4, seed, RentzPlayer.Difficulty.NORMAL);
            assertEquals(HUMAN, RentzTablePresentation.turn(session));
            session.apply(new GameSession.Command(GameSession.Action.CHOOSE, 0, null, Contract.RENTZ, true));

            for (int step = 0; step < 100; step++) {
                switch (RentzTablePresentation.turn(session)) {
                    case HUMAN -> session.apply(new GameSession.Command(GameSession.Action.PLAY, 0,
                            session.view().legal().get(0), null, false));
                    case BOT -> { sawBot = true; session.advanceBotTurn(); }
                    case FORCED_PASS -> {
                        assertTrue(sawBot);
                        assertTrue(session.view().legal().isEmpty());
                        return;
                    }
                    case IDLE -> { }
                }
                if (session.view().phase() != Phase.PLAY) break;
            }
        }
        fail("No forced human pass in the selected public sequences");
    }

    private static RentzTablePresentation frame(Phase phase, RentzTablePresentation.Turn turn,
            RentzTablePresentation.Transition transition, boolean autoPlay, boolean busy,
            boolean settled, boolean review) {
        return new RentzTablePresentation(phase, turn, transition, autoPlay, busy, settled, review);
    }
}
