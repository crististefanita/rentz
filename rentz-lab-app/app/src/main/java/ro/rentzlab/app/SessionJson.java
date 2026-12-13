package ro.rentzlab.app;

import ro.rentzlab.ai.*;
import ro.rentzlab.app.achievements.AchievementProgress;

import org.json.*;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.RentzMatch.HandResult;
import java.util.List;

/** Explicit Android/JVM JSON contract; public actor view and private replay data are different objects. */
public final class SessionJson {
    public record Checkpoint(GameSession session, AchievementProgress progress) { }
    private SessionJson() { }
    private static Object card(Card card)throws JSONException{return card==null?JSONObject.NULL:new JSONObject().put("suit",card.suit().name()).put("rank",card.rank());}
    private static JSONArray cards(List<Card> cards)throws JSONException{var array=new JSONArray();for(var card:cards)array.put(card(card));return array;}
    private static JSONArray completedHands(List<HandResult> history) throws JSONException {
        var result = new JSONArray();
        for (var hand : history) {
            result.put(new JSONObject().put("number", hand.number()).put("chooser", hand.chooser())
                    .put("contract", hand.contract().name()).put("blind", hand.blind())
                    .put("points", new JSONArray(hand.points())).put("totals", new JSONArray(hand.totals())));
        }
        return result;
    }
    public static JSONObject actor(GameSession session,String screen,boolean busy)throws JSONException{
        var v=session.view();var trick=new JSONArray();for(var play:v.trick())trick.put(new JSONObject().put("seat",play.seat()).put("card",card(play.card())));
        var events=new JSONArray();for(var event:v.events())events.put(new JSONObject().put("sequence",event.sequence()).put("seat",event.seat()).put("action",event.action().name()).put("card",card(event.card())).put("boardCardCount",event.boardCardCount()));
        var available=new JSONArray();for(var contract:Contract.values())if(v.available().contains(contract))available.put(contract.name());
        var view=new JSONObject().put("seat",v.seat()).put("players",v.players()).put("turn",v.turn()).put("chooser",v.chooser()).put("handNumber",v.handNumber()).put("phase",v.phase().name()).put("contract",v.contract()==null?JSONObject.NULL:v.contract().name()).put("blind",v.blind()).put("revealed",v.revealed())
                .put("hand",cards(v.hand())).put("legal",cards(v.legal())).put("handSizes",new JSONArray(v.handSizes())).put("dealPoints",new JSONArray(v.dealPoints())).put("totals",new JSONArray(v.totals())).put("finishOrder",new JSONArray(v.finishOrder())).put("trick",trick).put("seen",cards(v.seen())).put("events",events).put("board",cards(v.board())).put("available",available).put("sequenceOpening",v.sequenceOpening().name())
                .put("completedHands", completedHands(v.completedHands()));
        return new JSONObject().put("schema",1).put("screen",screen).put("busy",busy).put("revision",session.save().commands().size()).put("difficulty",session.difficulty().name())
                .put("opponents",new JSONArray(session.opponentNames())).put("view",view);
    }
    public static JSONObject saved(GameSession session)throws JSONException{
        var saved=session.save();var commands=new JSONArray();for(var command:saved.commands()){
            var row=new JSONObject().put("action",command.action().name()).put("seat",command.seat()).put("card",card(command.card())).put("contract",command.contract()==null?JSONObject.NULL:command.contract().name()).put("blind",command.blind());
            if(command.origin()!=GameSession.Origin.UNKNOWN)row.put("origin",command.origin().name());
            commands.put(row);
        }
        var json = new JSONObject().put("schema",saved.schema()).put("players",saved.players()).put("seed",saved.seed()).put("difficulty",saved.difficulty().name()).put("profile",saved.dealEnding().laboratoryProfileId()).put("policy","RENTZ_PUBLIC_LOOKAHEAD_V1").put("rules",saved.dealEnding().journalVersion()).put("sequenceOpening",saved.sequenceOpening().name()).put("commands",commands);
        if (!saved.opponents().equals(GameSession.defaultOpponents(saved.players(),saved.seed()))) json.put("opponents",new JSONArray(saved.opponents()));
        return json;
    }
    public static JSONObject saved(GameSession session, AchievementProgress progress) throws JSONException {
        var json = saved(session);
        if (progress == null) return json;
        var marks = new JSONObject();
        for (var entry : progress.marks().entrySet()) {
            var rows = new JSONArray();
            for (var mark : entry.getValue()) {
                rows.put(new JSONObject().put("key", mark.key()).put("at", mark.at().toString()));
            }
            marks.put(entry.getKey(), rows);
        }
        return json.put("achievements", new JSONObject().put("schema", 1)
                .put("profile", progress.profile().id().toString()).put("zone", progress.profile().zone().getId())
                .put("marks", marks));
    }
    public static GameSession restore(String text)throws JSONException{
        return restoreCheckpoint(text).session();
    }
    public static Checkpoint restoreCheckpoint(String text) throws JSONException {
        return SessionCheckpoint.read(text);
    }
}
