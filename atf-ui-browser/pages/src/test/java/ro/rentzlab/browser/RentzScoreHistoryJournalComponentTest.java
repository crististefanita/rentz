package ro.rentzlab.browser;

import static ro.rentzlab.browser.RentzPublicJournalComponentTest.action;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.checkpoint;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.expect;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.state;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.json.JSONObject;
import ro.cardtable.browser.RentzPage;

/** Exercises the Pages adapter with the same two-hand journal and expectations as Android. */
public final class RentzScoreHistoryJournalComponentTest {
    private RentzScoreHistoryJournalComponentTest() { }

    public static void main(String[] args) throws Exception {
        JSONObject fixture;
        try (var input = RentzScoreHistoryJournalComponentTest.class.getResourceAsStream("/rentz/score-history-journal.json")) {
            fixture = new JSONObject(new String(Objects.requireNonNull(input).readAllBytes(), StandardCharsets.UTF_8));
        }
        rejectsEarlyAdvanceWithoutChangingConfirmedHistory(fixture);
        confirmsDeltaTotalAndHistoryAfterResume(fixture);
        System.out.println("Shared Rentz score history: early advance rejected, two settlements preserved after resume.");
    }

    private static void rejectsEarlyAdvanceWithoutChangingConfirmedHistory(JSONObject fixture) {
        RentzPage.initialize(0, 10);
        var prefix = checkpoint(fixture.getJSONObject("prefix"));
        var before = state(prefix, null);
        var snapshot = view(before);
        long revision = revision(before);
        expect("The current hand has no settlement yet", true, snapshot.isNull("score"));
        assertHistory(fixture, snapshot, 1);

        var rejected = action(prefix, before.getString("progress"), revision, "next");

        expect("A premature next hand is rejected", 400, rejected.getInt("status"));
        expect("Rejection emits no new checkpoint", false, rejected.has("checkpoint"));
        var after = state(prefix, before.getString("progress"));
        expect("Rejection keeps the revision", revision, revision(after));
        expect("Rejection keeps the score and confirmed history", true, snapshot.similar(view(after)));
    }

    private static void confirmsDeltaTotalAndHistoryAfterResume(JSONObject fixture) {
        RentzPage.initialize(0, 10);
        var prefix = checkpoint(fixture.getJSONObject("prefix"));
        var before = state(prefix, null);
        var card = fixture.getJSONObject("closingCard");
        String play = "card:" + card.getString("suit") + ":" + card.getInt("rank");
        var finished = action(prefix, before.getString("progress"), revision(before), play);
        assertSettlementAndHistory(fixture, view(finished));

        var saved = finished.getString("checkpoint");
        var progress = finished.getString("progress");
        var duplicate = action(saved, progress, revision(before), play);
        expect("A stale closing card cannot confirm the hand twice", 409, duplicate.getInt("status"));
        expect("A stale action emits no new checkpoint", false, duplicate.has("checkpoint"));
        RentzPage.initialize(0, 10);
        assertSettlementAndHistory(fixture, view(state(saved, progress)));
    }

    private static void assertSettlementAndHistory(JSONObject fixture, JSONObject view) {
        var table = view.getJSONObject("score").getJSONObject("table");
        var headings = table.getJSONArray("headings");
        expect("Settlement columns", List.of("Δ:", "Σ:"), headings.toList().subList(1, headings.length()));
        var rows = table.getJSONArray("rows");
        var names = fixture.getJSONArray("players");
        expect("Settlement has one row per seat", names.length(), rows.length());
        for (int seat = 0; seat < names.length(); seat++) {
            var values = expectedValues(fixture, 1, seat);
            expect("Settlement row for seat " + seat, List.of(names.getString(seat), values.get(0), values.get(1)),
                    rows.getJSONArray(seat).toList());
        }
        assertHistory(fixture, view, 2);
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
