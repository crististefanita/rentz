package ro.rentzlab.app.lifecycle;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import ro.cardtable.ui.score.HistoryContent;
import ro.rentzlab.app.GameSession;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.app.ui.copy.RentzUiText;
import ro.rentzlab.app.ui.score.RentzScoreContent;
import ro.rentzlab.core.Card;

@AndroidComponentLayer
public class RentzScoreHistoryJournalTest {
    private static final RentzUiText COPY = new RentzUiText(RentzUiText.Language.RO);

    @Test public void confirmsDeltaTotalAndHistoryAfterResume() throws Exception {
        try (var journal = new Journal()) {
            var card = journal.data.getJSONObject("closingCard");
            var closing = new GameSession.Command(GameSession.Action.PLAY, 0,
                    new Card(Card.Suit.valueOf(card.getString("suit")), card.getInt("rank")), null, false);
            assertTrue(journal.controller.apply(closing));
            assertEquals(2, journal.score().hand());
            journal.assertSettlementAndHistory();

            String saved = journal.storage.read();
            journal.controller.deactivate();
            assertTrue(journal.controller.activate());
            journal.assertSettlementAndHistory();
            assertFalse("A repeated closing card cannot confirm the hand twice", journal.controller.apply(closing));
            assertEquals(saved, journal.storage.read());
            journal.assertSettlementAndHistory();
        }
    }

    @Test public void rejectsEarlyAdvanceWithoutChangingConfirmedHistory() throws Exception {
        try (var journal = new Journal()) {
            journal.assertUnsettled();
            String saved = journal.storage.read();
            var before = journal.controller.session().save();
            var next = new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false);

            assertFalse(journal.controller.apply(next));

            assertEquals(saved, journal.storage.read());
            assertEquals(before, journal.controller.session().save());
            journal.assertUnsettled();
        }
    }

    private static final class Journal implements AutoCloseable {
        private final JSONObject data;
        private final List<String> names;
        private final LifecycleFixture.Memory storage = new LifecycleFixture.Memory();
        private final SessionController controller;

        Journal() throws Exception {
            try (var input = RentzScoreHistoryJournalTest.class.getResourceAsStream("/rentz/score-history-journal.json")) {
                data = new JSONObject(new String(Objects.requireNonNull(input).readAllBytes(), StandardCharsets.UTF_8));
            }
            var players = data.getJSONArray("players");
            var expectedNames = new ArrayList<String>();
            for (int seat = 0; seat < players.length(); seat++) {
                expectedNames.add(players.getString(seat));
            }
            names = List.copyOf(expectedNames);
            storage.saved = data.getJSONObject("prefix").toString();
            controller = new SessionController(new SessionRepository(storage), new LifecycleFixture.Worker(),
                    Runnable::run, new LifecycleFixture.Events());
            assertTrue(controller.activate());
        }

        RentzScoreContent.Row score() {
            var session = controller.session();
            return RentzScoreContent.currentHand(session.view(), session.history(), COPY).orElseThrow();
        }

        void assertUnsettled() throws JSONException {
            var session = controller.session();
            assertEquals(2, session.view().handNumber());
            assertTrue(RentzScoreContent.currentHand(session.view(), session.history(), COPY).isEmpty());
            assertHistory(1);
        }

        void assertSettlementAndHistory() throws JSONException {
            var rows = RentzScoreContent.settlement(score(), displayNames(), COPY);
            assertEquals(List.of("Jucător", "Δ:", "Σ:"), rows.get(0));
            assertEquals(names.size() + 1, rows.size());
            for (int seat = 0; seat < names.size(); seat++) {
                var values = expectedValues(1, seat);
                assertEquals(List.of(names.get(seat), values.get(0), values.get(1)), rows.get(seat + 1));
            }
            assertHistory(2);
        }

        private void assertHistory(int handCount) throws JSONException {
            var history = RentzScoreContent.historyContent(
                    RentzScoreContent.rows(controller.session().history(), COPY), displayNames(), COPY);
            assertEquals(names, history.players().stream().map(HistoryContent.Player::label).toList());
            assertEquals(List.of("Δ", "Σ"), history.columns());
            assertEquals(handCount, history.rows().size());
            for (int hand = 0; hand < handCount; hand++) {
                var row = history.rows().get(hand);
                assertEquals("hand:" + (hand + 1), row.id());
                assertEquals(names.size(), row.values().size());
                for (int seat = 0; seat < names.size(); seat++) {
                    var cells = row.values().get(seat);
                    assertEquals(expectedValues(hand, seat), List.of(cells.get(0).text(), cells.get(1).text()));
                }
            }
        }

        private List<String> displayNames() {
            return controller.session().displayNames(names.get(0));
        }

        private List<String> expectedValues(int hand, int seat) throws JSONException {
            var values = data.getJSONArray("history").getJSONArray(hand).getJSONArray(seat);
            return List.of(Integer.toString(values.getInt(0)), Integer.toString(values.getInt(1)));
        }

        @Override public void close() { controller.close(); }
    }
}
