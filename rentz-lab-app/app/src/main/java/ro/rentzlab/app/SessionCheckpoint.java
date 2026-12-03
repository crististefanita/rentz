package ro.rentzlab.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;
import ro.rentzlab.ai.RentzPlayer;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch;
import ro.rentzlab.core.sequence.SequenceOpening;

final class SessionCheckpoint {
    private static final Set<String> REQUIRED = Set.of("schema", "players", "seed", "difficulty", "profile", "policy", "commands");
    private static final Set<String> OPTIONAL = Set.of("rules", "opponents", "achievements", "sequenceOpening");

    private SessionCheckpoint() { }

    static SessionJson.Checkpoint read(String text) throws JSONException {
        var document = SavedJson.read(text);
        SavedJson.fields(document, REQUIRED, OPTIONAL);
        var identity = identity(document);
        var journal = journal(document, identity.players());
        var opponents = opponents(document, identity.players());
        var progress = document.has("achievements") ? CheckpointProgress.read(document.getJSONObject("achievements")) : null;
        var saved = new GameSession.Saved(identity.schema(), identity.players(), identity.seed(), identity.difficulty(),
                journal, opponents, identity.ending(), identity.opening());
        return new SessionJson.Checkpoint(GameSession.restore(saved), progress);
    }

    private record Identity(int schema, int players, long seed, RentzPlayer.Difficulty difficulty,
                            RentzMatch.DealEnding ending, SequenceOpening opening) { }

    private static Identity identity(JSONObject document) throws JSONException {
        int schema = SavedJson.intValue(document, "schema");
        var ending = RentzMatch.DealEnding.fromJournal(document.has("rules")
                ? SavedJson.text(document, "rules") : "RENTZ_RULES_V1");
        var opening = document.has("sequenceOpening")
                ? SequenceOpening.valueOf(SavedJson.text(document, "sequenceOpening")) : SequenceOpening.ACTIVE_MIDDLE;
        if (!SavedJson.text(document, "profile").equals(ending.laboratoryProfileId())
                || !SavedJson.text(document, "policy").equals("RENTZ_PUBLIC_LOOKAHEAD_V1")) {
            throw new IllegalArgumentException("Saved profile identity");
        }
        int players = SavedJson.intValue(document, "players");
        if (players < 3 || players > 6) throw new IllegalArgumentException("Saved table size");
        return new Identity(schema, players, SavedJson.integer(document, "seed"),
                RentzPlayer.Difficulty.valueOf(SavedJson.text(document, "difficulty")), ending, opening);
    }

    private static List<GameSession.Command> journal(JSONObject document, int players) throws JSONException {
        var rows = document.getJSONArray("commands");
        var commands = new ArrayList<GameSession.Command>();
        for (int index = 0; index < rows.length(); index++) commands.add(command(rows.getJSONObject(index), players));
        return commands;
    }

    private static List<String> opponents(JSONObject document, int players) throws JSONException {
        if (!document.has("opponents")) return List.of();
        var rows = document.getJSONArray("opponents");
        if (rows.length() != players - 1) throw new IllegalArgumentException("Saved opponents");
        var names = new ArrayList<String>();
        for (int index = 0; index < rows.length(); index++) {
            if (!(rows.get(index) instanceof String name)) throw new IllegalArgumentException("Saved opponent name");
            names.add(name);
        }
        return names;
    }

    private static GameSession.Command command(JSONObject json, int players) throws JSONException {
        SavedJson.fields(json, Set.of("action", "seat", "card", "contract", "blind"), Set.of("origin"));
        var action = GameSession.Action.valueOf(SavedJson.text(json, "action"));
        int seat = SavedJson.intValue(json, "seat");
        if (seat < 0 || seat >= players) throw new IllegalArgumentException("Saved actor");
        var card = json.isNull("card") ? null : card(json.getJSONObject("card"));
        var contract = json.isNull("contract") ? null : Contract.valueOf(SavedJson.text(json, "contract"));
        boolean blind = SavedJson.bool(json, "blind");
        requirePayload(action, card, contract, blind);
        var origin = json.has("origin") ? GameSession.Origin.valueOf(SavedJson.text(json, "origin")) : GameSession.Origin.UNKNOWN;
        return new GameSession.Command(action, seat, card, contract, blind, origin);
    }

    private static void requirePayload(GameSession.Action action, Card card, Contract contract, boolean blind) {
        boolean valid = switch (action) {
            case PLAY -> card != null && contract == null && !blind;
            case CHOOSE -> card == null && contract != null;
            case REVEAL, PASS, NEXT_HAND -> card == null && contract == null && !blind;
        };
        if (!valid) throw new IllegalArgumentException("Unexpected saved command payload");
    }

    private static Card card(JSONObject card) throws JSONException {
        SavedJson.fields(card, Set.of("suit", "rank"), Set.of());
        return new Card(Card.Suit.valueOf(SavedJson.text(card, "suit")), SavedJson.intValue(card, "rank"));
    }
}
