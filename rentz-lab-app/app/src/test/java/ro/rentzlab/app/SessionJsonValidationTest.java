package ro.rentzlab.app;

import ro.rentzlab.app.testing.AndroidComponentLayer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import ro.rentzlab.app.achievements.AchievementCatalog;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.progress.PublicProgress;
import ro.rentzlab.ai.RentzPlayer;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@AndroidComponentLayer
public class SessionJsonValidationTest {
    private static String saved(long seed) throws JSONException {
        return SessionJson.saved(new GameSession(4, seed, RentzPlayer.Difficulty.NORMAL)).toString();
    }

    private static void refused(String input) throws Exception {
        try {
            SessionJson.restore(input);
            fail("Invalid saved input was accepted: " + input);
        } catch (JSONException | IllegalArgumentException expected) {
            // Only parse/domain refusals count; unrelated failures must escape the test.
        }
    }

    @Test public void integerFieldsRejectFractionsStringsBooleansNullAndOverflow() throws Exception {
        String original = saved(31);
        for (String field : List.of("schema", "players", "seed")) {
            for (Object invalid : List.of(1.5, "1", true, JSONObject.NULL)) {
                var json = new JSONObject(original).put(field, invalid);
                refused(json.toString());
            }
        }
        refused(original.replace("\"seed\":31", "\"seed\":9223372036854775808"));
        refused(original.replace("\"players\":4", "\"players\":4294967300"));
        refused(original.replace("\"seed\":31", "\"seed\":31.0"));
        refused(original.replace("\"seed\":31", "\"seed\":3.1e1"));
    }

    @Test public void oneStrictDocumentRejectsTrailingTextDuplicatesAndLenientSyntax() throws Exception {
        String original = saved(31);
        for (String suffix : List.of(" trailing", " {}", " null", " // comment")) refused(original + suffix);
        refused(original.replace("\"seed\":31", "\"seed\":31,\"seed\":31"));
        refused(original.replace("\"schema\":1", "\"schema\":1,\"sch\\u0065ma\":1"));
        refused(original.replace("\"seed\":31", "\"seed\":+31"));
        refused(original.replace("\"seed\":31", "\"seed\":031"));
        refused(original.replace('"', '\''));
        refused("/* comment */" + original);
        refused(original.substring(0, original.length() - 1) + ",}");
    }

    @Test public void shapeAndIdentityTypesAreExactButMissingLegacyRulesRemainSupported() throws Exception {
        String original = saved(31);
        for (String required : List.of("schema", "players", "seed", "difficulty", "profile", "policy", "commands")) {
            var json = new JSONObject(original); json.remove(required); refused(json.toString());
        }
        refused(new JSONObject(original).put("unknown", 1).toString());
        refused(new JSONObject(original).put("rules", JSONObject.NULL).toString());
        refused(new JSONObject(original).put("commands", new JSONObject()).toString());
        var withoutRules = new JSONObject(original);
        withoutRules.remove("rules");
        refused(withoutRules.toString());

        var historical = GameSession.restore(new GameSession.Saved(1, 4, 31, RentzPlayer.Difficulty.NORMAL,
                List.of(), List.of(), RentzMatch.DealEnding.LEGACY));
        var legacy = SessionJson.saved(historical);
        assertEquals("LABORATORY_V1", legacy.getString("profile"));
        legacy.remove("rules");
        assertEquals(historical.view(), SessionJson.restore(legacy.toString()).view());
    }

    @Test public void commandFieldsAreTypedAndIrrelevantPayloadIsRefused() throws Exception {
        var session = whistAfterOpeningPlay();
        String original = SessionJson.saved(session).toString();
        for (Object invalid : List.of(0.5, "0", true, JSONObject.NULL, 4294967296L)) {
            var json = new JSONObject(original); json.getJSONArray("commands").getJSONObject(0).put("seat", invalid);
            refused(json.toString());
        }
        var booleanString = new JSONObject(original); booleanString.getJSONArray("commands").getJSONObject(0).put("blind", "false"); refused(booleanString.toString());
        var missing = new JSONObject(original); missing.getJSONArray("commands").getJSONObject(0).remove("card"); refused(missing.toString());
        var extra = new JSONObject(original); extra.getJSONArray("commands").getJSONObject(0).put("unknown", 1); refused(extra.toString());
        var irrelevant = new JSONObject(original); irrelevant.getJSONArray("commands").getJSONObject(0).put("contract", "WHIST"); refused(irrelevant.toString());
        var rank = new JSONObject(original); rank.getJSONArray("commands").getJSONObject(2).getJSONObject("card").put("rank", session.save().commands().get(2).card().rank() + 0.5); refused(rank.toString());
        var duplicate = original.replace("\"seat\":0", "\"seat\":0,\"seat\":0"); refused(duplicate);
        assertEquals(session.view(), SessionJson.restore(original).view());
    }

    @Test public void rejectsWrongPayloadForOtherwiseLegalSavedCommands() throws JSONException {
        var session = whistAfterOpeningPlay();
        var checkpoint = SessionJson.saved(session);
        String original = checkpoint.toString();
        var openingCard = checkpoint.getJSONArray("commands").getJSONObject(2).getJSONObject("card");

        record PayloadChange(int commandIndex, String field, Object value) { }
        var changes = List.of(
                new PayloadChange(0, "card", openingCard),
                new PayloadChange(0, "blind", true),
                new PayloadChange(1, "card", openingCard),
                new PayloadChange(1, "contract", JSONObject.NULL),
                new PayloadChange(2, "card", JSONObject.NULL),
                new PayloadChange(2, "contract", Contract.WHIST.name()),
                new PayloadChange(2, "blind", true));

        for (var change : changes) {
            var damaged = new JSONObject(original);
            var row = damaged.getJSONArray("commands").getJSONObject(change.commandIndex());
            row.put(change.field(), change.value());
            String label = row.getString("action") + "." + change.field();
            var refusal = assertThrows(label, IllegalArgumentException.class,
                    () -> SessionJson.restore(damaged.toString()));
            assertEquals(label, "Unexpected saved command payload", refusal.getMessage());
        }

        var restored = SessionJson.restore(original);
        assertEquals(session.save(), restored.save());
        assertEquals(session.view(), restored.view());
    }

    private static GameSession whistAfterOpeningPlay() {
        var session = new GameSession(4, 31, RentzPlayer.Difficulty.NORMAL);
        session.apply(new GameSession.Command(GameSession.Action.REVEAL, 0, null, null, false));
        session.apply(new GameSession.Command(GameSession.Action.CHOOSE, 0, null, Contract.WHIST, false));
        session.apply(new GameSession.Command(GameSession.Action.PLAY, 0, session.view().legal().get(0), null, false));
        return session;
    }

    @Test public void exactLongSeedsCanonicalCommandsAndWhitespaceRoundTrip() throws Exception {
        for (long seed : new long[]{Long.MIN_VALUE, -1, 0, Long.MAX_VALUE}) {
            String original = saved(seed);
            var restored = SessionJson.restore(" \n\t" + original + "\r\n");
            assertEquals(seed, restored.save().seed());
            assertEquals(original, SessionJson.saved(restored).toString());
        }
    }

    @Test public void continuationMustBelongToTheHumanSeatBeforeReplay() throws JSONException {
        var session = new GameSession(4, 31, RentzPlayer.Difficulty.NORMAL);
        session.apply(new GameSession.Command(GameSession.Action.CHOOSE, 0, null, Contract.WHIST, true));
        playToDealEnd(session);
        session.apply(new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false));
        var json = SessionJson.saved(session);
        assertEquals(session.view(), SessionJson.restore(json.toString()).view());

        var commands = json.getJSONArray("commands");
        commands.getJSONObject(commands.length() - 1).put("seat", 1);
        assertThrows(IllegalArgumentException.class, () -> SessionJson.restore(json.toString()));
    }

    @Test public void actorProjectionCarriesEverySettledHandAcrossCheckpointReplay() throws JSONException {
        var session = new GameSession(4, 31, RentzPlayer.Difficulty.NORMAL);
        assertEquals(0, actorView(session).getJSONArray("completedHands").length());

        session.apply(new GameSession.Command(GameSession.Action.CHOOSE, 0, null, Contract.WHIST, true));
        playToDealEnd(session);
        session.apply(new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false));
        session.apply(new GameSession.Command(GameSession.Action.REVEAL, 1, null, null, false));
        session.apply(new GameSession.Command(GameSession.Action.CHOOSE, 1, null, Contract.TRICKS, false));
        assertEquals(1, actorView(session).getJSONArray("completedHands").length());
        playToDealEnd(session);
        session.apply(new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false));

        var actor = SessionJson.actor(session, "GAME", false);
        assertFalse(actor.has("seed"));
        assertFalse(actor.has("commands"));
        var view = actor.getJSONObject("view");
        assertFalse(view.has("opponentHands"));
        var rows = view.getJSONArray("completedHands");
        assertEquals(2, rows.length());
        assertTrue(rows.getJSONObject(0).getBoolean("blind"));
        assertFalse(rows.getJSONObject(1).getBoolean("blind"));
        var decoded = new ArrayList<RentzMatch.HandResult>();
        for (int index = 0; index < rows.length(); index++) {
            var row = rows.getJSONObject(index);
            assertEquals("Only the six public fields belong in a ledger row", 6, row.length());
            decoded.add(new RentzMatch.HandResult(row.getInt("number"), row.getInt("chooser"),
                    Contract.valueOf(row.getString("contract")), row.getBoolean("blind"),
                    points(row.getJSONArray("points")), points(row.getJSONArray("totals"))));
        }
        assertEquals(List.of(Contract.WHIST, Contract.TRICKS), decoded.stream().map(RentzMatch.HandResult::contract).toList());
        var expected = session.view().completedHands();
        assertEquals(expected.stream().map(RentzMatch.HandResult::points).toList(),
                decoded.stream().map(RentzMatch.HandResult::points).toList());
        assertEquals(expected.stream().map(RentzMatch.HandResult::totals).toList(),
                decoded.stream().map(RentzMatch.HandResult::totals).toList());
        var ledger = PublicProgress.restore(view.getInt("players"), GameSession.scoringProfile(),
                view.getInt("chooser"), decoded);
        assertEquals(session.view().totals(), ledger.totals());

        var checkpoint = SessionJson.saved(session);
        assertFalse(checkpoint.has("completedHands"));
        assertFalse(checkpoint.has("view"));
        var restored = SessionJson.restore(checkpoint.toString());
        assertEquals(session.view(), restored.view());
        assertEquals(rows.toString(), actorView(restored).getJSONArray("completedHands").toString());
    }

    private static JSONObject actorView(GameSession session) throws JSONException {
        return SessionJson.actor(session, "GAME", false).getJSONObject("view");
    }

    private static List<Integer> points(JSONArray array) throws JSONException {
        var result = new ArrayList<Integer>();
        for (int index = 0; index < array.length(); index++) result.add(array.getInt(index));
        return result;
    }

    private static void playToDealEnd(GameSession session) {
        for (int moves = 0; moves < 32 && session.view().phase() == RentzMatch.Phase.PLAY; moves++) {
            var view = session.view();
            if (view.turn() == view.seat()) {
                session.apply(new GameSession.Command(GameSession.Action.PLAY, view.seat(), view.legal().get(0), null, false));
            } else {
                session.advanceBotTurn();
            }
        }
        assertEquals(RentzMatch.Phase.DEAL_END, session.view().phase());
    }

    @Test public void invalidProgressIsRejectedBeforeReplayingTheJournal() throws JSONException {
        var session = new GameSession(4, 31, RentzPlayer.Difficulty.NORMAL);
        var json = SessionJson.saved(session);
        var card = new JSONObject().put("suit", "CLUBS").put("rank", 14);
        var impossibleWhileChoosing = new JSONObject().put("action", "PLAY").put("seat", 0)
                .put("card", card).put("contract", JSONObject.NULL).put("blind", false);
        json.getJSONArray("commands").put(impossibleWhileChoosing);
        json.put("achievements", new JSONObject());

        var error = assertThrows(JSONException.class, () -> SessionJson.restoreCheckpoint(json.toString()));
        assertEquals("Missing saved field", error.getMessage().split(":")[0]);
    }

    @Test public void progressRejectsUnknownSchemaBadgesAndCountsOverTheirGoal() throws JSONException {
        var unknownSchema = progress(new JSONObject()).put("schema", 2);
        refuseProgress(unknownSchema, "Unknown achievements schema");

        var unknownBadge = progress(new JSONObject().put("unregistered-badge", new JSONArray()));
        refuseProgress(unknownBadge, "Unknown achievement identifier");

        var rows = new JSONArray()
                .put(mark("4:31:1", "2026-12-01T20:30:00Z"))
                .put(mark("4:32:1", "2026-12-02T20:30:00Z"));
        refuseProgress(progress(new JSONObject().put("first-choice", rows)), "Achievement goal exceeded");
    }

    @Test public void dayProgressRequiresDistinctDealsAndIncreasingLocalDates() throws JSONException {
        var daily = AchievementCatalog.all().stream()
                .filter(badge -> badge.unit() == AchievementCatalog.Unit.DAY && badge.goal() >= 2)
                .findFirst().orElseThrow();
        String firstAt = "2026-12-01T22:30:00Z";
        String nextAt = "2026-12-02T22:30:00Z";
        var first = mark("4:31", firstAt);
        var next = mark("4:32", nextAt);
        var validRows = new JSONArray().put(first).put(next);
        var valid = restoreProgress(progress(new JSONObject().put(daily.id(), validRows)));
        assertEquals(2, valid.count(daily));
        assertEquals("Europe/Bucharest", valid.profile().zone().getId());

        refuseProgress(progress(new JSONObject().put(daily.id(),
                new JSONArray().put(mark("not-a-deal", firstAt)))), "Invalid or repeated achievement evidence");
        refuseProgress(progress(new JSONObject().put(daily.id(),
                new JSONArray().put(first).put(mark("4:31", nextAt)))), "Invalid or repeated achievement evidence");
        refuseProgress(progress(new JSONObject().put(daily.id(),
                new JSONArray().put(first).put(mark("4:32", "2026-12-02T10:00:00Z")))), "Repeated or reversed achievement day");
        refuseProgress(progress(new JSONObject().put(daily.id(),
                new JSONArray().put(next).put(first))), "Repeated or reversed achievement day");
    }

    @Test public void checkpointBoundsRejectWrongTableSizeRosterAndActor() throws JSONException {
        String original = saved(31);
        for (int players : List.of(2, 7)) {
            var json = new JSONObject(original).put("players", players);
            assertThrows(IllegalArgumentException.class, () -> SessionJson.restore(json.toString()));
        }
        var wrongRoster = new JSONObject(original).put("opponents", new JSONArray(List.of("Ana", "Paul")));
        assertThrows(IllegalArgumentException.class, () -> SessionJson.restore(wrongRoster.toString()));

        var accepted = new JSONObject(original);
        var legal = new JSONObject().put("action", "REVEAL").put("seat", 0)
                .put("card", JSONObject.NULL).put("contract", JSONObject.NULL).put("blind", false);
        accepted.getJSONArray("commands").put(legal);
        assertEquals(RentzMatch.Phase.CHOOSE, SessionJson.restore(accepted.toString()).view().phase());
        for (int seat : List.of(-1, 4)) {
            legal.put("seat", seat);
            assertThrows(IllegalArgumentException.class, () -> SessionJson.restore(accepted.toString()));
        }
    }

    private static JSONObject progress(JSONObject marks) throws JSONException {
        return new JSONObject().put("schema", 1).put("profile", "00000000-0000-0000-0000-00000000002a")
                .put("zone", "Europe/Bucharest").put("marks", marks);
    }

    private static JSONObject mark(String key, String at) throws JSONException {
        return new JSONObject().put("key", key).put("at", at);
    }

    private static ro.rentzlab.app.achievements.AchievementProgress restoreProgress(JSONObject value) throws JSONException {
        var json = new JSONObject(saved(31)).put("achievements", value);
        return SessionJson.restoreCheckpoint(json.toString()).progress();
    }

    private static void refuseProgress(JSONObject value, String message) {
        var error = assertThrows(JSONException.class, () -> restoreProgress(value));
        assertEquals(message, error.getMessage());
    }
}
