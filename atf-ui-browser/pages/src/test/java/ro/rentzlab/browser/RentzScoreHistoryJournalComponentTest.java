package ro.rentzlab.browser;

import static ro.rentzlab.browser.RentzPublicJournalComponentTest.action;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.checkpoint;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.expect;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.state;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.json.JSONObject;
import ro.cardtable.browser.RentzPage;
import ro.rentzlab.core.Contract;

/** Exercises the Pages adapter with the same journals and expectations as Android. */
public final class RentzScoreHistoryJournalComponentTest {
    private RentzScoreHistoryJournalComponentTest() { }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            var fixture = readJournal("score-history-journal.json");
            rejectsEarlyAdvanceWithoutChangingConfirmedHistory(fixture, 1);
            confirmsDeltaTotalAndHistoryAfterResume(fixture, view -> assertSettlementAndHistory(fixture, view, 2));
            System.out.println("Shared Rentz score history: early advance rejected, two settlements preserved after resume.");
            return;
        }
        if (args.length != 1) throw new IllegalArgumentException("Expected one journal scenario");
        switch (args[0]) {
            case "rentz-finish" -> verifyRentzFinish();
            case "trick-contracts" -> verifyTrickContracts();
            default -> throw new IllegalArgumentException("Unrecognized journal scenario");
        }
    }

    private static void verifyTrickContracts() throws Exception {
        var fixtures = readJournal("trick-contracts-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var table = fixtures.getJSONObject(Integer.toString(seats));
            for (var contract : EnumSet.complementOf(EnumSet.of(Contract.RENTZ))) {
                var fixture = table.getJSONObject(contract.name());
                int hands = fixture.getJSONArray("history").length();
                String scenario = contract + " at " + seats + " seats";
                expect("Fixture seats for " + scenario, seats, fixture.getJSONArray("players").length());
                var pending = rejectsEarlyAdvanceWithoutChangingConfirmedHistory(fixture, hands - 1);
                expect("Pending trick for " + scenario, seats - 1, pending.getJSONArray("played").length());
                confirmsDeltaTotalAndHistoryAfterResume(fixture, view -> {
                    assertSettlementAndHistory(fixture, view, hands);
                    var row = view.getJSONObject("history").getJSONObject("grid").getJSONArray("rows").getJSONObject(hands - 1);
                    var labels = fixture.getJSONObject("labels");
                    expect("History contract label for " + scenario, true,
                            List.of(labels.getString("en"), labels.getString("ro")).contains(row.getString("status")));
                });
                System.out.println("Trick journal " + scenario + ": early advance refused, score and history preserved after resume.");
            }
        }
    }

    private static void verifyRentzFinish() throws Exception {
        var fixtures = readJournal("rentz-finish-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var fixture = fixtures.getJSONObject(Integer.toString(seats));
            rejectsEarlyAdvanceWithoutChangingConfirmedHistory(fixture, 0);
            confirmsDeltaTotalAndHistoryAfterResume(fixture, view -> {
                assertSettlementAndHistory(fixture, view, 1);
                assertRentzFinish(fixture, view);
            });
            System.out.println("Rentz finish: " + seats + " seats, finish order, one zero and restored history verified.");
        }
    }

    private static JSONObject readJournal(String name) throws Exception {
        try (var input = RentzScoreHistoryJournalComponentTest.class.getResourceAsStream("/rentz/" + name)) {
            return new JSONObject(new String(Objects.requireNonNull(input).readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static JSONObject rejectsEarlyAdvanceWithoutChangingConfirmedHistory(JSONObject fixture, int priorHands) {
        RentzPage.initialize(0, 10);
        var prefix = checkpoint(fixture.getJSONObject("prefix"));
        var before = state(prefix, null);
        var snapshot = view(before);
        long revision = revision(before);
        expect("The current hand has no settlement yet", true, snapshot.isNull("score"));
        assertHistory(fixture, snapshot, priorHands);

        var rejected = action(prefix, before.getString("progress"), revision, "next");

        expect("A premature next hand is rejected", 400, rejected.getInt("status"));
        expect("Rejection emits no new checkpoint", false, rejected.has("checkpoint"));
        var after = state(prefix, before.getString("progress"));
        expect("Rejection keeps the revision", revision, revision(after));
        expect("Rejection keeps the score and confirmed history", true, snapshot.similar(view(after)));
        return snapshot;
    }

    private static void confirmsDeltaTotalAndHistoryAfterResume(JSONObject fixture, Consumer<JSONObject> assertView) {
        RentzPage.initialize(0, 10);
        var prefix = checkpoint(fixture.getJSONObject("prefix"));
        var before = state(prefix, null);
        var card = fixture.getJSONObject("closingCard");
        String play = "card:" + card.getString("suit") + ":" + card.getInt("rank");
        var finished = action(prefix, before.getString("progress"), revision(before), play);
        assertView.accept(view(finished));

        var saved = finished.getString("checkpoint");
        var progress = finished.getString("progress");
        var duplicate = action(saved, progress, revision(before), play);
        expect("A stale closing card cannot confirm the hand twice", 409, duplicate.getInt("status"));
        expect("A stale action emits no new checkpoint", false, duplicate.has("checkpoint"));
        RentzPage.initialize(0, 10);
        assertView.accept(view(state(saved, progress)));
    }

    private static void assertSettlementAndHistory(JSONObject fixture, JSONObject view, int handCount) {
        var table = view.getJSONObject("score").getJSONObject("table");
        var headings = table.getJSONArray("headings");
        expect("Settlement columns", List.of("Δ:", "Σ:"), headings.toList().subList(1, headings.length()));
        var rows = table.getJSONArray("rows");
        var names = fixture.getJSONArray("players");
        expect("Settlement has one row per seat", names.length(), rows.length());
        for (int seat = 0; seat < names.length(); seat++) {
            var values = expectedValues(fixture, handCount - 1, seat);
            expect("Settlement row for seat " + seat, List.of(names.getString(seat), values.get(0), values.get(1)),
                    rows.getJSONArray(seat).toList());
        }
        assertHistory(fixture, view, handCount);
    }

    private static void assertRentzFinish(JSONObject fixture, JSONObject view) {
        var names = fixture.getJSONArray("players");
        var order = fixture.getJSONArray("finishOrder");
        var expectedLines = new java.util.ArrayList<String>();
        for (int place = 0; place < order.length(); place++) {
            int seat = order.getInt(place);
            var points = expectedValues(fixture, 0, seat);
            expectedLines.add((place + 1) + ". " + names.getString(seat) + " · Δ: " + points.get(0) + " · Σ: " + points.get(1));
        }
        var detailLines = view.getJSONObject("scoreDetails").getString("awards").lines()
                .filter(line -> !line.isBlank() && !line.startsWith(" ")).toList();
        expect("Rentz finish order at " + names.length() + " seats", expectedLines, detailLines);

        var rows = view.getJSONObject("score").getJSONObject("table").getJSONArray("rows");
        int zeroAwards = 0;
        for (int seat = 0; seat < names.length(); seat++) {
            if (rows.getJSONArray(seat).getString(1).equals("0")) zeroAwards++;
        }
        expect("Exactly one zero at " + names.length() + " seats", 1, zeroAwards);
        expect("The last seat in finish order gets zero", "0", rows.getJSONArray(order.getInt(order.length() - 1)).getString(1));
    }

    private static void assertHistory(JSONObject fixture, JSONObject view, int handCount) {
        var grid = view.getJSONObject("history").getJSONObject("grid");
        var names = fixture.getJSONArray("players");
        expect("History seat order", names.toList(), grid.getJSONArray("players").toList());
        expect("History columns", List.of("Δ", "Σ"), List.of(grid.getString("bidLabel"), grid.getString("pointsLabel")));
        var rows = grid.getJSONArray("rows");
        expect("Only confirmed hands appear in history", handCount, rows.length());
        for (int hand = 0; hand < handCount; hand++) {
            var row = rows.getJSONObject(hand);
            expect("History hand order", hand + 1, row.getInt("cards"));
            var cells = row.getJSONArray("cells");
            expect("History has one cell group per seat", names.length(), cells.length());
            for (int seat = 0; seat < cells.length(); seat++) {
                var cell = cells.getJSONObject(seat);
                expect("History hand " + (hand + 1) + ", seat " + seat, expectedValues(fixture, hand, seat),
                        List.of(cell.getString("bid"), cell.getString("total")));
            }
        }
    }

    private static List<String> expectedValues(JSONObject fixture, int hand, int seat) {
        var values = fixture.getJSONArray("history").getJSONArray(hand).getJSONArray(seat);
        return List.of(Integer.toString(values.getInt(0)), Integer.toString(values.getInt(1)));
    }

    private static long revision(JSONObject response) { return response.getJSONObject("result").getLong("revision"); }

    private static JSONObject view(JSONObject response) { return response.getJSONObject("result").getJSONObject("view"); }
}
