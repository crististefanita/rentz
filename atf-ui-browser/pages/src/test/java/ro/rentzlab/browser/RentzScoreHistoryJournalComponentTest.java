package ro.rentzlab.browser;

import static ro.rentzlab.browser.RentzPublicJournalComponentTest.action;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.checkpoint;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.expect;
import static ro.rentzlab.browser.RentzPublicJournalComponentTest.state;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import org.json.JSONObject;
import ro.cardtable.browser.RentzPage;
import ro.rentzlab.app.GameSession.Action;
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
            case "next-hand" -> verifyNextHandAfterResume();
            default -> throw new IllegalArgumentException("Unrecognized journal scenario");
        }
    }

    private static void verifyNextHandAfterResume() throws Exception {
        var fixtures = readJournal("next-hand-journal.json");
        for (int seats = 3; seats <= 6; seats++) {
            var fixture = fixtures.getJSONObject(Integer.toString(seats));
            expect("Fixture seats", seats, fixture.getJSONArray("players").length());
            verifyRotationToLastChooser(fixture, seats);
            verifyWrapToHuman(fixture, seats);
            System.out.println("Shared next hand at " + seats
                    + " seats: bot rotation, human wrap, remaining contracts, totals and rejected actions verified.");
        }
    }

    private static void verifyRotationToLastChooser(JSONObject fixture, int seats) {
        var prefix = checkpoint(fixture.getJSONObject("prefix"));
        var advanced = nextAfterResume(fixture, prefix, seats - 1);
        String saved = advanced.getString("checkpoint");
        String progress = advanced.getString("progress");
        var botHand = RentzCheckpoint.restore(saved);
        expect("The hand is assigned to the last seat", seats - 1, botHand.view().chooser());
        var commands = botHand.save().commands();
        int nextIndex = fixture.getJSONObject("prefix").getJSONArray("commands").length();
        expect("Advancing appends a next-hand command", Action.NEXT_HAND, commands.get(nextIndex).action());
        var choice = commands.subList(nextIndex + 1, commands.size()).stream()
                .filter(command -> command.action() == Action.CHOOSE).findFirst().orElseThrow();
        expect("The first new contract is chosen by the last seat", seats - 1, choice.seat());
        RentzPage.initialize(0, 10);
        assertNextHand(fixture, view(state(saved, progress)), seats - 1);
    }

    private static void verifyWrapToHuman(JSONObject fixture, int seats) {
        var prefix = new JSONObject(fixture.getJSONObject("prefix").toString());
        var commands = prefix.getJSONArray("commands");
        var lastChooser = fixture.getJSONArray("lastChooserCommands");
        for (Object command : lastChooser) {
            commands.put(command);
        }
        var wrapped = nextAfterResume(fixture, checkpoint(prefix), seats);
        assertWrappedHand(fixture, view(wrapped), seats);
        String wrapCheckpoint = wrapped.getString("checkpoint");
        String wrapProgress = wrapped.getString("progress");
        RentzPage.initialize(0, 10);
        var resumed = state(wrapCheckpoint, wrapProgress);
        assertWrappedHand(fixture, view(resumed), seats);
        assertNextActionRefused(resumed, "next");
        assertNextActionRefused(resumed, "blind:" + fixture.getString("usedContract"));
    }

    private static JSONObject nextAfterResume(JSONObject fixture, String checkpoint, int settledHands) {
        RentzPage.initialize(0, 10);
        var resumed = state(checkpoint, null);
        assertSettlementAndHistory(fixture, view(resumed), settledHands);
        var advanced = action(checkpoint, resumed.getString("progress"), revision(resumed), "next");
        assertNextHand(fixture, view(advanced), settledHands);
        expect("Advancing preserves the complete history projection", true,
                view(resumed).getJSONObject("history").similar(view(advanced).getJSONObject("history")));
        var duplicate = action(advanced.getString("checkpoint"), advanced.getString("progress"), revision(resumed), "next");
        expect("A stale next-hand request is rejected", 409, duplicate.getInt("status"));
        expect("A stale request creates no new checkpoint", false, duplicate.has("checkpoint"));
        return advanced;
    }

    private static void assertNextHand(JSONObject fixture, JSONObject view, int settledHands) {
        int hand = settledHands + 1;
        expect("Next hand number", true, Set.of("Hand " + hand, "Mâna " + hand).contains(view.getString("heading")));
        expect("The new hand has no confirmed score", true, view.isNull("score"));
        assertHistory(fixture, view, settledHands);
        var names = fixture.getJSONArray("players");
        var totals = view.getJSONObject("scoreDetails").getJSONObject("liveTable").getJSONArray("rows");
        expect("Live totals have one row per seat", names.length(), totals.length());
        for (int seat = 0; seat < names.length(); seat++) {
            expect("Carried total for seat " + seat, List.of(names.getString(seat), expectedValues(fixture, settledHands - 1, seat).get(1)),
                    totals.getJSONArray(seat).toList());
        }
    }

    private static void assertWrappedHand(JSONObject fixture, JSONObject view, int seats) {
        assertNextHand(fixture, view, seats);
        var heading = view.getJSONObject("header").getString("progress");
        expect("The full schedule still matches the table size", true, heading.endsWith("/" + (seats * Contract.values().length)));
        var seatViews = view.getJSONArray("seats");
        expect("The resumed table preserves its seats", seats, seatViews.length());
        for (int seat = 0; seat < seats; seat++) {
            expect("Only the human is choosing", seat == 0, seatViews.getJSONObject(seat).getBoolean("active"));
        }
        var choices = new HashSet<String>();
        for (Object option : view.getJSONArray("actions")) {
            String key = ((JSONObject) option).getString("key");
            if (key.startsWith("blind:")) choices.add(key.substring("blind:".length()));
        }
        expect("Only the human's remaining contracts are offered", Set.copyOf(fixture.getJSONArray("remainingContracts").toList()), choices);
    }

    private static void assertNextActionRefused(JSONObject before, String command) {
        String checkpoint = before.getString("checkpoint");
        String progress = before.getString("progress");
        long revision = revision(before);
        var rejected = action(checkpoint, progress, revision, command);
        expect("An illegal action in the new hand is rejected", 400, rejected.getInt("status"));
        expect("A rejected action creates no checkpoint", false, rejected.has("checkpoint"));
        var after = state(checkpoint, progress);
        expect("Rejection keeps the revision", revision, revision(after));
        expect("Rejection keeps the same choices, history and totals", true, view(before).similar(view(after)));
    }

    private static String closingAction(JSONObject fixture) {
        var card = fixture.getJSONObject("closingCard");
        return "card:" + card.getString("suit") + ":" + card.getInt("rank");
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
        String play = closingAction(fixture);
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
