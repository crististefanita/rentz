package ro.rentzlab.app.lifecycle;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;
import org.json.JSONObject;
import org.junit.Test;
import ro.rentzlab.app.GameSession;
import ro.rentzlab.app.SessionJson;
import ro.rentzlab.app.achievements.AchievementTactics.Fact;
import ro.rentzlab.app.profile.LocalProfile;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.app.ui.copy.RentzUiText;
import ro.rentzlab.app.ui.score.RentzScoreContent;
import ro.rentzlab.app.ui.screens.AchievementBrowser;
import ro.rentzlab.app.ui.table.presentation.RentzTablePresentation;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.RentzMatch.Phase;

@AndroidComponentLayer
public class RentzPublicJournalTest {
    private static final RentzUiText COPY = new RentzUiText(RentzUiText.Language.RO);

    @Test public void manualCaptureReachesScoreAndOneSavedVisibleTactic() throws Exception {
        try (var fixture = new Fixture()) {
            var controller = fixture.controller;
            var before = controller.session().save();
            var initial = controller.session().view();
            assertEquals(Phase.PLAY, initial.phase());
            assertEquals(0, initial.turn());
            assertFalse(visibleScore(controller).isPresent());
            assertEquals(AchievementBrowser.Status.LOCKED, fixture.goal().status());
            assertFalse("Next hand is rejected while a trick is still in play", controller.apply(
                    new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false)));
            assertEquals(before, controller.session().save());
            assertEquals(before, fixture.storage.restored().save());
            assertNull(controller.takeAchievementNotice(1));

            assertTrue(initial.legal().contains(fixture.closingCard));
            assertTrue(controller.apply(fixture.play(GameSession.Origin.MANUAL)));
            var session = controller.session();
            assertEquals(Phase.DEAL_END, session.view().phase());
            var score = visibleScore(controller).orElseThrow();
            var frame = new RentzTablePresentation(session.view().phase(), RentzTablePresentation.turn(session),
                    RentzTablePresentation.Transition.NONE, false, controller.isBusy(), true, false);
            assertTrue(frame.showSettlement());
            var names = session.displayNames("Ana");
            var settledRows = RentzScoreContent.settlement(score, names, COPY);
            var history = RentzScoreContent.historyContent(RentzScoreContent.rows(session.history(), COPY), names, COPY);
            assertEquals(1, history.rows().size());
            assertEquals(fixture.score.length() + 1, settledRows.size());
            for (int seat = 0; seat < fixture.score.length(); seat++) {
                var expected = fixture.score.getJSONArray(seat);
                var value = settledRows.get(seat + 1);
                var cells = history.rows().get(0).values().get(seat);
                assertEquals(expected.getInt(0), Integer.parseInt(value.get(1)));
                assertEquals(expected.getInt(1), Integer.parseInt(value.get(2)));
                assertEquals(value.get(1), cells.get(0).text());
                assertEquals(value.get(2), cells.get(1).text());
            }
            assertTrue(fixture.capturedOpponentsTen());
            assertEquals(1, SessionJson.restoreCheckpoint(fixture.storage.read()).progress().marks().get(fixture.goalId).size());
            assertEquals(AchievementBrowser.Status.UNLOCKED, fixture.goal().status());
            assertEquals("Mediu · Deblocată 1/1", fixture.goal().subtitle());

            var notice = controller.takeAchievementNotice(1);
            assertNotNull(notice);
            assertTrue(notice.changes().stream().anyMatch(change -> change.badge().id().equals(fixture.goalId)));
            String settledCheckpoint = fixture.storage.read();
            controller.deactivate();
            assertTrue(controller.activate());
            assertEquals(score, visibleScore(controller).orElseThrow());
            assertFalse("A repeated action cannot recapture a settled card", controller.apply(fixture.play(GameSession.Origin.MANUAL)));
            assertEquals(settledCheckpoint, fixture.storage.read());
            assertEquals(1, fixture.goal().count());
            assertNull(controller.takeAchievementNotice(1));
        }
    }

    @Test public void delegatedCaptureRetainsTheTacticButDoesNotUnlockTheManualGoal() throws Exception {
        try (var fixture = new Fixture()) {
            assertTrue(fixture.controller.apply(fixture.play(GameSession.Origin.DELEGATED)));
            assertTrue(fixture.capturedOpponentsTen());
            assertEquals(Phase.DEAL_END, fixture.controller.session().view().phase());
            assertFalse(SessionJson.restoreCheckpoint(fixture.storage.read()).progress().marks().containsKey(fixture.goalId));
            assertEquals(AchievementBrowser.Status.LOCKED, fixture.goal().status());
            assertEquals("Mediu · Blocată 0/1", fixture.goal().subtitle());
        }
    }

    private static java.util.Optional<RentzScoreContent.Row> visibleScore(SessionController controller) {
        var session = controller.session();
        return RentzScoreContent.currentHand(session.view(), session.history(), COPY);
    }

    private static final class Fixture implements AutoCloseable {
        private final LifecycleFixture.Memory storage = new LifecycleFixture.Memory();
        private final SessionController controller;
        private final Card closingCard;
        private final org.json.JSONArray score;
        private final String goalId;

        Fixture() throws Exception {
            JSONObject data;
            try (var stream = RentzPublicJournalTest.class.getResourceAsStream("/rentz/ten-clubs-journal.json")) {
                data = new JSONObject(new String(Objects.requireNonNull(stream).readAllBytes(), StandardCharsets.UTF_8));
            }
            storage.saved = data.getJSONObject("prefix").toString();
            var card = data.getJSONObject("closingCard");
            closingCard = new Card(Card.Suit.valueOf(card.getString("suit")), card.getInt("rank"));
            score = data.getJSONArray("score");
            goalId = data.getString("achievement");
            var profile = new LocalProfile(new UUID(0, 7), ZoneId.of("UTC"));
            var repository = new SessionRepository(storage, profile, Clock.systemUTC());
            controller = new SessionController(repository, new LifecycleFixture.Worker(), Runnable::run,
                    new LifecycleFixture.Events());
            controller.activate();
        }

        GameSession.Command play(GameSession.Origin origin) {
            return new GameSession.Command(GameSession.Action.PLAY, 0, closingCard, null, false, origin);
        }

        boolean capturedOpponentsTen() {
            return controller.session().achievementHands().get(0).tactics().has(Fact.OPPONENT_TEN);
        }

        AchievementBrowser.Row goal() {
            var hands = controller.session().achievementHands();
            var latest = hands.isEmpty() ? null : hands.get(0);
            var screen = new AchievementBrowser(COPY, controller.achievements(), latest, AchievementBrowser.Collection.GAMEPLAY);
            return screen.rows(AchievementBrowser.Query.empty()).stream()
                    .filter(row -> row.badge() != null && goalId.equals(row.badge().id())).findFirst().orElseThrow();
        }

        @Override public void close() { controller.close(); }
    }
}
