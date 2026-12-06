package ro.rentzlab.browser;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Objects;
import org.json.JSONObject;
import ro.cardtable.browser.RentzPage;
import ro.rentzlab.ai.RentzPlayer.Difficulty;
import ro.rentzlab.app.GameSession;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch.DealEnding;
import ro.rentzlab.core.sequence.SequenceOpening;

/** The local Pages adapter's acceptance, settlement and profile projection for a seven-command prefix. */
public final class RentzPublicJournalComponentTest {
    private RentzPublicJournalComponentTest() { }

    public static void main(String[] args) throws Exception {
        JSONObject fixture;
        try (var stream = RentzPublicJournalComponentTest.class.getResourceAsStream("/rentz/ten-clubs-journal.json")) {
            fixture = new JSONObject(new String(Objects.requireNonNull(stream).readAllBytes(), StandardCharsets.UTF_8));
        }

        String prefix = checkpoint(fixture.getJSONObject("prefix"));
        String goalId = fixture.getString("achievement");
        RentzPage.initialize(0, 10);
        var before = state(prefix, null);
        long revision = before.getJSONObject("result").getLong("revision");
        var beforeView = before.getJSONObject("result").getJSONObject("view");
        expect("A partial hand has no confirmed history", 0,
                beforeView.getJSONObject("history").getJSONArray("rows").length());
        expect("A partial hand has no settled score", true, beforeView.isNull("score"));
        expect("The tactic is locked before the capture", "0/1", goal(before.getJSONObject("result"), goalId).getString("progress"));
        var rejected = action(prefix, before.getString("progress"), revision, "next");
        expect("A premature next hand is a rejected user action", 400, rejected.optInt("status"));
        var preserved = state(prefix, before.getString("progress"));
        expect("Rejection keeps the same visible table", true,
                beforeView.similar(preserved.getJSONObject("result").getJSONObject("view")));
        expect("Rejection keeps the revision", revision, preserved.getJSONObject("result").getLong("revision"));

        var card = fixture.getJSONObject("closingCard");
        var finished = action(prefix, before.getString("progress"), revision,
                "card:" + card.getString("suit") + ":" + card.getInt("rank"));
        var result = finished.getJSONObject("result");
        var view = result.getJSONObject("view");
        var rows = view.getJSONObject("history").getJSONObject("grid").getJSONArray("rows");
        expect("One hand is confirmed", 1, rows.length());
        var cells = rows.getJSONObject(0).getJSONArray("cells");
        var rulesScore = fixture.getJSONArray("score");
        var scoreRows = view.getJSONObject("score").getJSONObject("table").getJSONArray("rows");
        expect("All three seats have a confirmed score and an historic score", rulesScore.length(), cells.length());
        expect("All three seats are rendered in the score table", rulesScore.length(), scoreRows.length());
        for (int seat = 0; seat < cells.length(); seat++) {
            var expected = rulesScore.getJSONArray(seat);
            var history = cells.getJSONObject(seat);
            var score = scoreRows.getJSONArray(seat);
            expect("History delta for seat " + seat, expected.getInt(0), Integer.parseInt(history.getString("bid")));
            expect("History total for seat " + seat, expected.getInt(1), Integer.parseInt(history.getString("total")));
            expect("Visible score delta for seat " + seat, expected.getInt(0), Integer.parseInt(score.getString(1)));
            expect("Visible score total for seat " + seat, expected.getInt(1), Integer.parseInt(score.getString(2)));
        }
        expect("Tactical progress is unlocked at settlement", true, goal(result, goalId).getBoolean("complete"));
        expect("Visible tactical progress at settlement", "1/1", goal(result, goalId).getString("progress"));

        var duplicate = action(finished.getString("checkpoint"), finished.getString("progress"), revision,
                "card:" + card.getString("suit") + ":" + card.getInt("rank"));
        expect("Replaying an old action cannot credit the hand twice", 409, duplicate.optInt("status"));
        RentzPage.initialize(0, 10);
        var resumed = state(finished.getString("checkpoint"), finished.getString("progress")).getJSONObject("result");
        expect("Resuming keeps one identical history row", true,
                view.getJSONObject("history").similar(resumed.getJSONObject("view").getJSONObject("history")));
        expect("Resuming keeps exactly one credit", "1/1", goal(resumed, goalId).getString("progress"));
        System.out.println("Shared Rentz journal: negative action, settlement, visible tactic, and resume passed.");
    }

    static String checkpoint(JSONObject prefix) {
        var rows = prefix.getJSONArray("commands");
        var journal = new ArrayList<GameSession.Command>();
        for (int index = 0; index < rows.length(); index++) {
            var row = rows.getJSONObject(index);
            var held = row.optJSONObject("card");
            Card card = held == null ? null : new Card(Card.Suit.valueOf(held.getString("suit")), held.getInt("rank"));
            Contract contract = row.isNull("contract") ? null : Contract.valueOf(row.getString("contract"));
            journal.add(new GameSession.Command(GameSession.Action.valueOf(row.getString("action")), row.getInt("seat"),
                    card, contract, row.getBoolean("blind"), GameSession.Origin.valueOf(row.getString("origin"))));
        }
        int players = prefix.getInt("players");
        long seed = prefix.getLong("seed");
        var difficulty = Difficulty.valueOf(prefix.getString("difficulty"));
        var opponents = prefix.has("opponents")
                ? prefix.getJSONArray("opponents").toList().stream().map(String.class::cast).toList()
                : new GameSession(players, seed, difficulty).opponentNames();
        var snapshot = new GameSession.Saved(prefix.getInt("schema"), players, seed,
                difficulty, journal, opponents,
                DealEnding.fromJournal(prefix.getString("rules")), SequenceOpening.valueOf(prefix.getString("sequenceOpening")));
        return RentzCheckpoint.encode(snapshot);
    }

    static JSONObject state(String checkpoint, String progress) {
        return new JSONObject(RentzPage.commandLocal("/api/state", "{}", "Ana", progress, checkpoint, null));
    }

    static JSONObject action(String checkpoint, String progress, long revision, String action) {
        var input = new JSONObject().put("revision", Long.toString(revision)).put("action", action);
        return new JSONObject(RentzPage.commandLocal("/api/action", input.toString(), "Ana", progress, checkpoint, null));
    }

    private static JSONObject goal(JSONObject result, String goalId) {
        var groups = result.getJSONObject("profile").getJSONObject("catalogue").getJSONArray("groups");
        for (int i = 0; i < groups.length(); i++) {
            var goals = groups.getJSONObject(i).getJSONArray("goals");
            for (int j = 0; j < goals.length(); j++) {
                var goal = goals.getJSONObject(j);
                if (goalId.equals(goal.getString("id"))) return goal;
            }
        }
        throw new AssertionError("Missing visible achievement: " + goalId);
    }

    static void expect(String step, Object expected, Object actual) {
        if (!expected.equals(actual))
            throw new AssertionError(step + " | expected " + expected + " | actual " + actual);
    }
}
