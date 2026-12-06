package ro.rentzlab.app.lifecycle;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumSet;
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
import ro.rentzlab.app.ui.score.RentzScoreDetails;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch.Phase;

@AndroidComponentLayer
public class RentzScoreHistoryJournalTest {
    private static final RentzUiText COPY = new RentzUiText(RentzUiText.Language.RO);
    private static final GameSession.Command NEXT_HAND =
            new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false);

    @Test public void confirmsDeltaTotalAndHistoryAfterResume() throws Exception {
        try (var journal = new Journal(readJournal("score-history-journal.json"))) {
            var closing = journal.closingMove();
            assertTrue(journal.controller.apply(closing));
            assertEquals(2, journal.score().hand());
            journal.assertSettlementAndHistory(2);

            String saved = journal.storage.read();
            journal.controller.deactivate();
            assertTrue(journal.controller.activate());
            journal.assertSettlementAndHistory(2);
            assertFalse("A repeated closing card cannot confirm the hand twice", journal.controller.apply(closing));
            assertEquals(saved, journal.storage.read());
            journal.assertSettlementAndHistory(2);
        }
    }

    @Test public void rejectsEarlyAdvanceWithoutChangingConfirmedHistory() throws Exception {
        try (var journal = new Journal(readJournal("score-history-journal.json"))) {
            journal.assertEarlyAdvanceRefused(2);
        }
    }

    @Test public void nextHandAfterResumeRotatesChooserAndKeepsTotals() throws Exception {
        var fixtures = readJournal("next-hand-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var fixture = fixtures.getJSONObject(Integer.toString(seats));
            try (var journal = new Journal(fixture)) {
                journal.advanceAfterResume(seats - 1);
                journal.assertNextHand(seats, seats, seats - 1);
                assertTrue(journal.controller.session().hasPendingBotTurn());
                journal.reopen();
                journal.assertNextHand(seats, seats, seats - 1);
            }
            try (var journal = Journal.afterLastChooser(fixture)) {
                journal.advanceAfterResume(seats);
                journal.assertWrappedHand(seats);
                journal.reopen();
                journal.assertWrappedHand(seats);
            }
        }
    }

    @Test public void nextHandRejectsDoubleAdvanceAndPreviouslyUsedContract() throws Exception {
        var fixtures = readJournal("next-hand-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var fixture = fixtures.getJSONObject(Integer.toString(seats));
            try (var journal = Journal.afterLastChooser(fixture)) {
                journal.advanceAfterResume(seats);
                journal.reopen();
                journal.assertWrappedHand(seats);
                journal.assertRejectedWithoutCheckpoint(NEXT_HAND);
                var used = Contract.valueOf(fixture.getString("usedContract"));
                journal.assertRejectedWithoutCheckpoint(
                        new GameSession.Command(GameSession.Action.CHOOSE, 0, null, used, true));
                journal.assertWrappedHand(seats);
            }
        }
    }

    @Test public void rentzFinishPreservesPlacesAwardsAndHistoryAfterResume() throws Exception {
        var fixtures = readJournal("rentz-finish-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            try (var journal = new Journal(fixtures.getJSONObject(Integer.toString(seats)))) {
                journal.assertUnsettled(1);
                var closing = journal.closingMove();
                assertTrue("Closing action at " + seats + " seats", journal.controller.apply(closing));
                journal.assertRentzFinish();

                String saved = journal.storage.read();
                journal.controller.deactivate();
                assertTrue(journal.controller.activate());
                assertFalse("A repeated closing card cannot confirm another hand", journal.controller.apply(closing));
                assertEquals(saved, journal.storage.read());
                journal.assertRentzFinish();
            }
        }
    }

    @Test public void rentzFinishRejectsAdvanceBeforeTheLastAction() throws Exception {
        var fixtures = readJournal("rentz-finish-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            try (var journal = new Journal(fixtures.getJSONObject(Integer.toString(seats)))) {
                journal.assertEarlyAdvanceRefused(1);
            }
        }
    }

    @Test public void trickContractsPreserveScoreAndHistoryAfterResume() throws Exception {
        var fixtures = readJournal("trick-contracts-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var table = fixtures.getJSONObject(Integer.toString(seats));
            for (var contract : EnumSet.complementOf(EnumSet.of(Contract.RENTZ))) {
                var fixture = table.getJSONObject(contract.name());
                int hand = fixture.getJSONArray("history").length();
                try (var journal = new Journal(fixture)) {
                    journal.assertPendingTrick(seats, hand, contract);
                    var closing = journal.closingMove();
                    assertTrue("Closing action for " + contract + " at " + seats + " seats", journal.controller.apply(closing));
                    journal.assertTrickSettlement(contract, hand);

                    String saved = journal.storage.read();
                    journal.controller.deactivate();
                    assertTrue(journal.controller.activate());
                    journal.assertTrickSettlement(contract, hand);
                    assertFalse("A repeated closing card cannot confirm the hand twice", journal.controller.apply(closing));
                    assertEquals(saved, journal.storage.read());
                    journal.assertTrickSettlement(contract, hand);
                }
            }
        }
    }

    @Test public void trickContractsRejectAdvanceBeforeTheLastCard() throws Exception {
        var fixtures = readJournal("trick-contracts-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var table = fixtures.getJSONObject(Integer.toString(seats));
            for (var contract : EnumSet.complementOf(EnumSet.of(Contract.RENTZ))) {
                var fixture = table.getJSONObject(contract.name());
                int hand = fixture.getJSONArray("history").length();
                try (var journal = new Journal(fixture)) {
                    journal.assertPendingTrick(seats, hand, contract);
                    journal.assertEarlyAdvanceRefused(hand);
                }
            }
        }
    }

    private static JSONObject readJournal(String name) throws Exception {
        try (var input = RentzScoreHistoryJournalTest.class.getResourceAsStream("/rentz/" + name)) {
            return new JSONObject(new String(Objects.requireNonNull(input).readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static final class Journal implements AutoCloseable {
        private final JSONObject data;
        private final List<String> names;
        private final LifecycleFixture.Memory storage = new LifecycleFixture.Memory();
        private final SessionController controller;

        Journal(JSONObject data) throws Exception {
            this(data, data.getJSONObject("prefix"));
        }

        private Journal(JSONObject data, JSONObject checkpoint) throws Exception {
            this.data = data;
            var players = data.getJSONArray("players");
            var expectedNames = new ArrayList<String>();
            for (int seat = 0; seat < players.length(); seat++) {
                expectedNames.add(players.getString(seat));
            }
            names = List.copyOf(expectedNames);
            storage.saved = checkpoint.toString();
            controller = new SessionController(new SessionRepository(storage), new LifecycleFixture.Worker(),
                    Runnable::run, new LifecycleFixture.Events());
            assertTrue(controller.activate());
        }

        static Journal afterLastChooser(JSONObject fixture) throws Exception {
            var checkpoint = new JSONObject(fixture.getJSONObject("prefix").toString());
            var commands = checkpoint.getJSONArray("commands");
            var lastChooser = fixture.getJSONArray("lastChooserCommands");
            for (int index = 0; index < lastChooser.length(); index++) {
                commands.put(lastChooser.getJSONObject(index));
            }
            return new Journal(fixture, checkpoint);
        }

        GameSession.Command closingMove() throws JSONException {
            var card = data.getJSONObject("closingCard");
            return new GameSession.Command(GameSession.Action.PLAY, 0,
                    new Card(Card.Suit.valueOf(card.getString("suit")), card.getInt("rank")), null, false);
        }

        void reopen() throws Exception {
            controller.deactivate();
            assertTrue(controller.activate());
        }

        void advanceAfterResume(int settledHands) throws Exception {
            reopen();
            assertSettlementAndHistory(settledHands);
            var settledRows = historyContent().rows();
            assertTrue("Advance after " + settledHands + " confirmed hands", controller.apply(NEXT_HAND));
            assertEquals(settledRows, historyContent().rows());
        }

        void assertEarlyAdvanceRefused(int hand) throws Exception {
            assertUnsettled(hand);
            assertRejectedWithoutCheckpoint(NEXT_HAND);
            assertUnsettled(hand);
        }

        void assertRejectedWithoutCheckpoint(GameSession.Command command) throws Exception {
            var prior = controller.session().save();
            var stored = storage.read();
            int writes = storage.writes;
            assertFalse("Rejected action " + command, controller.apply(command));
            assertEquals(prior, controller.session().save());
            assertEquals(stored, storage.read());
            assertEquals(writes, storage.writes);
        }

        void assertNextHand(int nextHand, int seats, int chooser) throws JSONException {
            var view = controller.session().view();
            assertEquals(seats, view.players());
            assertEquals(Phase.CHOOSE, view.phase());
            assertEquals(chooser, view.chooser());
            assertEquals(chooser, view.turn());
            assertNull(view.contract());
            assertTrue(view.trick().isEmpty());
            assertEquals(java.util.Collections.nCopies(names.size(), 0), view.dealPoints());
            assertUnsettled(nextHand);
            var rows = RentzScoreContent.liveContent(view.totals(), displayNames(), COPY).rows();
            assertEquals(names.size(), rows.size());
            for (int seat = 0; seat < names.size(); seat++) {
                assertEquals(List.of(names.get(seat), expectedValues(nextHand - 2, seat).get(1)),
                        rows.get(seat).cells().stream().map(cell -> cell.text()).toList());
            }
        }

        void assertWrappedHand(int seats) throws JSONException {
            assertNextHand(seats + 1, seats, 0);
            var view = controller.session().view();
            var expected = EnumSet.noneOf(Contract.class);
            var remaining = data.getJSONArray("remainingContracts");
            for (int index = 0; index < remaining.length(); index++) {
                expected.add(Contract.valueOf(remaining.getString(index)));
            }
            assertTrue(controller.session().blindChoiceAvailable());
            assertEquals(expected, view.available());
        }

        void assertPendingTrick(int seats, int hand, Contract contract) throws JSONException {
            var view = controller.session().view();
            assertEquals(seats, view.players());
            assertEquals(contract, view.contract());
            assertEquals("Pending trick for " + contract + " at " + seats + " seats", seats - 1, view.trick().size());
            assertUnsettled(hand);
        }

        void assertTrickSettlement(Contract contract, int hand) throws JSONException {
            var row = score();
            var label = data.getJSONObject("labels").getString("ro");
            assertEquals(contract, row.contract());
            assertEquals(hand, row.hand());
            assertEquals(contract.name(), label, row.label());
            assertEquals(contract.name(), data.getInt("completedTricks") * names.size(),
                    controller.session().view().seen().size());
            assertSettlementAndHistory(hand);
            int chooser = controller.session().view().chooser();
            assertEquals(contract.name(), hand + " · " + label + "\n" + names.get(chooser),
                    historyContent().rows().get(hand - 1).label());
        }

        void assertRentzFinish() throws JSONException {
            var historyRow = score();
            String atSeats = "Rentz settlement at " + names.size() + " seats";
            assertEquals(atSeats, Contract.RENTZ, historyRow.contract());
            assertSettlementAndHistory(1);

            var order = data.getJSONArray("finishOrder");
            var places = new ArrayList<Integer>();
            var expectedLines = new ArrayList<String>();
            for (int place = 0; place < order.length(); place++) {
                int seat = order.getInt(place);
                places.add(seat);
                var points = expectedValues(0, seat);
                expectedLines.add((place + 1) + ". " + names.get(seat) + " · Δ: " + points.get(0) + " · Σ: " + points.get(1));
            }
            assertEquals(atSeats, places, historyRow.scoring().finishOrder());
            assertEquals(atSeats, 1L, historyRow.values().stream().filter(value -> value.delta() == 0).count());
            assertEquals(atSeats, 0, historyRow.values().get(places.get(places.size() - 1)).delta());
            var detailLines = new RentzScoreDetails(COPY).present(historyRow, displayNames()).stream()
                    .map(player -> player.heading() + " · " + player.points()).toList();
            assertEquals(atSeats, expectedLines, detailLines);
        }

        RentzScoreContent.Row score() {
            var session = controller.session();
            return RentzScoreContent.currentHand(session.view(), session.history(), COPY).orElseThrow();
        }

        void assertUnsettled(int hand) throws JSONException {
            var session = controller.session();
            assertEquals(hand, session.view().handNumber());
            assertTrue(RentzScoreContent.currentHand(session.view(), session.history(), COPY).isEmpty());
            assertHistory(hand - 1);
        }

        void assertSettlementAndHistory(int handCount) throws JSONException {
            var rows = RentzScoreContent.settlement(score(), displayNames(), COPY);
            assertEquals(List.of("Jucător", "Δ:", "Σ:"), rows.get(0));
            assertEquals(names.size() + 1, rows.size());
            for (int seat = 0; seat < names.size(); seat++) {
                var values = expectedValues(handCount - 1, seat);
                assertEquals(List.of(names.get(seat), values.get(0), values.get(1)), rows.get(seat + 1));
            }
            assertHistory(handCount);
        }

        private void assertHistory(int handCount) throws JSONException {
            var history = historyContent();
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

        private HistoryContent historyContent() {
            return RentzScoreContent.historyContent(
                    RentzScoreContent.rows(controller.session().history(), COPY), displayNames(), COPY);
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
