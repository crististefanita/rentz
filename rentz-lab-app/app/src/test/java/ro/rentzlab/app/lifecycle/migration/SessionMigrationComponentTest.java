package ro.rentzlab.app.lifecycle.migration;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import ro.rentzlab.ai.RentzPlayer;
import ro.rentzlab.app.GameSession;
import ro.rentzlab.app.SessionJson;
import ro.rentzlab.app.achievements.AchievementProgress;
import ro.rentzlab.app.achievements.AchievementProgress.Mark;
import ro.rentzlab.app.lifecycle.FileSessionStorage;
import ro.rentzlab.app.lifecycle.SessionRepository;
import ro.rentzlab.app.profile.LocalProfile;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.sequence.SequenceOpening;

import static org.junit.Assert.*;

@AndroidComponentLayer
public final class SessionMigrationComponentTest {
    // Seed 31, five seats, one completed sequence. Entries are actor:card or actor:- for a pass.
    private static final String MIDDLE_HAND = """
            0:S10 1:H10 2:S9 3:- 4:D10 0:S11 1:H11 2:H12 3:- 4:C10 0:D11 1:C9 2:H13 3:- 4:C8
            0:S8 1:C7 2:H14 2:H9 3:C6 4:S12 0:D12 1:D13 2:C11 3:C5 0:D14 0:- 1:- 2:- 3:C12
            4:D9 0:D8 1:C13 2:- 3:H8 4:C14 4:S13 0:D7 1:H7 2:- 3:S14 3:D6 4:S7 1:- 2:D5
            1:- 2:S6 3:H6 1:S5
            """;
    private static final String JACK_HAND = """
            0:S11 1:H11 2:H12 3:- 4:S12 0:S10 1:H10 2:S9 3:- 4:S13 0:D11 1:- 2:H13 3:S14
            3:- 4:D10 0:S8 1:- 2:H14 2:H9 3:H8 4:D9 0:D8 1:H7 2:C11 3:C12 4:C10 0:D7 1:C13
            2:- 3:D6 4:C14 4:S7 0:D12 1:D13 2:D5 4:- 0:D14 1:C9 2:S6 3:H6 4:C8 1:C7 3:H5
            3:C6 1:S5
            """;
    private static final LocalProfile PROFILE = new LocalProfile(
            UUID.fromString("00000000-0000-0000-0000-00000000002a"), ZoneId.of("Europe/Bucharest"));

    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test public void legacyAliasesAndScoringCardRulesKeepTheOriginalScoreThroughContinuation() throws Exception {
        var inputRules = new String[]{"", "RENTZ_RULES_V1", "RENTZ_RULES_V2", "RENTZ_RULES_V3"};
        for (String rules : inputRules) {
            var input = checkpoint("LABORATORY_V1", MIDDLE_HAND);
            if (!rules.isEmpty()) input.put("rules", rules);
            var expectedRules = rules.equals("RENTZ_RULES_V3") ? "RENTZ_RULES_V3" : "RENTZ_RULES_V2";
            var files = files(input);
            var repository = new SessionRepository(files.storage(), PROFILE, Clock.systemUTC());

            try (var owner = repository.claim()) {
                var game = owner.load();
                assertArrayEquals(rules, files.original(), Files.readAllBytes(files.session()));
                assertEquals(SequenceOpening.ACTIVE_MIDDLE, game.view().sequenceOpening());
                assertEquals(List.of(0, 4, 2, 1, 3), game.view().finishOrder());
                assertEquals(new GameSession(5, 31, RentzPlayer.Difficulty.NORMAL).opponentNames(), game.opponentNames());
                assertTrue(game.save().commands().stream().allMatch(move -> move.origin() == GameSession.Origin.UNKNOWN));
                assertEquals(AchievementProgress.empty(PROFILE), owner.progress());
                assertScore(game, List.of(300, 0, 100, 0, 200));

                game.apply(new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false));
                owner.commit(game);
                var stored = new JSONObject(files.storage().read());
                assertEquals(1, stored.getInt("schema"));
                assertEquals("LABORATORY_V1", stored.getString("profile"));
                assertEquals(expectedRules, stored.getString("rules"));
                assertEquals("ACTIVE_MIDDLE", stored.getString("sequenceOpening"));
                assertFalse(stored.has("opponents"));
                assertFalse(stored.getJSONArray("commands").getJSONObject(0).has("origin"));
                var resumed = owner.load();
                assertEquals(2, resumed.view().handNumber());
                assertScore(resumed, List.of(300, 0, 100, 0, 200));
                assertEquals(AchievementProgress.empty(PROFILE), owner.progress());
            }
        }
    }

    @Test public void explicitOpeningRosterAndProfileProgressSurviveAnAtomicSave() throws Exception {
        var input = checkpoint("LABORATORY_V2", JACK_HAND)
                .put("rules", "RENTZ_RULES_V4").put("sequenceOpening", "JACK")
                .put("opponents", new JSONArray(List.of("Ștefan", "Mara", "Luca", "Iris")));
        input.getJSONArray("commands").getJSONObject(0).put("origin", "MANUAL");
        String at = "2026-12-01T22:30:00Z";
        var mark = new JSONObject().put("key", "5:31:1").put("at", at);
        input.put("achievements", new JSONObject().put("schema", 1).put("profile", PROFILE.id().toString())
                .put("zone", PROFILE.zone().getId())
                .put("marks", new JSONObject().put("first-choice", new JSONArray().put(mark))));
        var files = files(input);
        var repository = new SessionRepository(files.storage(), PROFILE, Clock.systemUTC());
        var progress = new AchievementProgress(PROFILE, Map.of("first-choice", List.of(new Mark("5:31:1", Instant.parse(at)))));

        try (var owner = repository.claim()) {
            var game = owner.load();
            assertArrayEquals(files.original(), Files.readAllBytes(files.session()));
            assertEquals(SequenceOpening.JACK, game.view().sequenceOpening());
            assertEquals(RentzMatch.DealEnding.UNIQUE_LAST, game.save().dealEnding());
            assertEquals(List.of(0, 2, 4, 1, 3), game.view().finishOrder());
            assertEquals(List.of("Ștefan", "Mara", "Luca", "Iris"), game.opponentNames());
            assertEquals(GameSession.Origin.MANUAL, game.save().commands().get(0).origin());
            assertEquals(progress, owner.progress());
            assertScore(game, List.of(300, 25, 175, 0, 100));

            assertEquals(progress, owner.commit(game));
            var stored = SessionJson.restoreCheckpoint(files.storage().read());
            assertEquals(progress, stored.progress());
            assertEquals(game.save(), stored.session().save());
            assertScore(stored.session(), List.of(300, 25, 175, 0, 100));
        }
    }

    @Test public void incompatibleIdentityCannotBeReplacedByReadOrFirstCommit() throws Exception {
        Map<String, Object> mismatches = Map.of("schema", 2, "rules", "RENTZ_RULES_V5",
                "profile", "LABORATORY_V2", "policy", "RENTZ_PUBLIC_LOOKAHEAD_V2", "sequenceOpening", "QUEEN");
        var replacement = new GameSession(5, 32, RentzPlayer.Difficulty.NORMAL);
        for (var mismatch : mismatches.entrySet()) {
            var input = checkpoint("LABORATORY_V1", MIDDLE_HAND).put("rules", "RENTZ_RULES_V2")
                    .put(mismatch.getKey(), mismatch.getValue());
            var files = files(input);
            try (var owner = new SessionRepository(files.storage()).claim()) {
                assertThrows(mismatch.getKey(), IllegalArgumentException.class, owner::load);
                assertArrayEquals(mismatch.getKey(), files.original(), Files.readAllBytes(files.session()));
                assertThrows(mismatch.getKey(), IllegalArgumentException.class, () -> owner.commit(replacement));
                assertArrayEquals(mismatch.getKey(), files.original(), Files.readAllBytes(files.session()));
                assertFalse(Files.exists(files.session().resolveSibling("actor-view.json")));
                try (var staged = Files.list(files.staging())) {
                    assertEquals(0, staged.count());
                }
            }
        }
    }

    private static void assertScore(GameSession game, List<Integer> score) {
        assertEquals(1, game.history().size());
        assertEquals(score, game.history().get(0).points());
        assertEquals(score, game.history().get(0).totals());
        assertEquals(score, game.view().totals());
    }

    private static JSONObject checkpoint(String profile, String moves) throws JSONException {
        var commands = new JSONArray().put(command("CHOOSE", 0).put("contract", "RENTZ"));
        var suits = Map.of('C', "CLUBS", 'D', "DIAMONDS", 'H', "HEARTS", 'S', "SPADES");
        for (String move : moves.strip().split("\\s+")) {
            int seat = Character.digit(move.charAt(0), 10);
            if (move.endsWith("-")) {
                commands.put(command("PASS", seat));
            } else {
                var card = new JSONObject().put("suit", suits.get(move.charAt(2)))
                        .put("rank", Integer.parseInt(move.substring(3)));
                commands.put(command("PLAY", seat).put("card", card));
            }
        }
        return new JSONObject().put("schema", 1).put("players", 5).put("seed", 31).put("difficulty", "NORMAL")
                .put("profile", profile).put("policy", "RENTZ_PUBLIC_LOOKAHEAD_V1").put("commands", commands);
    }

    private static JSONObject command(String action, int seat) throws JSONException {
        return new JSONObject().put("action", action).put("seat", seat).put("blind", false)
                .put("card", JSONObject.NULL).put("contract", JSONObject.NULL);
    }

    private Fixture files(JSONObject input) throws Exception {
        var directory = folder.newFolder().toPath();
        var staging = folder.newFolder().toPath();
        var session = directory.resolve("session.json");
        byte[] original = (" \n" + input.toString(2) + "\n").getBytes(StandardCharsets.UTF_8);
        Files.write(session, original);
        return new Fixture(new FileSessionStorage(directory, staging), session, staging, original);
    }

    private record Fixture(FileSessionStorage storage, Path session, Path staging, byte[] original) { }
}
