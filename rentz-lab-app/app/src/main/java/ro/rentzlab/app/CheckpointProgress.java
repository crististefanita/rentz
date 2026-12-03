package ro.rentzlab.app;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import ro.rentzlab.app.achievements.AchievementCatalog;
import ro.rentzlab.app.achievements.AchievementProgress;
import ro.rentzlab.app.profile.LocalProfile;
import ro.rentzlab.core.Contract;

final class CheckpointProgress {
    private CheckpointProgress() { }

    static AchievementProgress read(JSONObject json) throws JSONException {
        SavedJson.fields(json, Set.of("schema", "profile", "zone", "marks"), Set.of());
        if (SavedJson.intValue(json, "schema") != 1) throw new JSONException("Unknown achievements schema");
        var profile = new LocalProfile(UUID.fromString(SavedJson.text(json, "profile")), ZoneId.of(SavedJson.text(json, "zone")));
        var values = json.getJSONObject("marks");
        var marks = new LinkedHashMap<String, List<AchievementProgress.Mark>>();
        for (var badge : AchievementCatalog.all()) {
            if (values.has(badge.id())) marks.put(badge.id(), marks(values.getJSONArray(badge.id()), badge, profile.zone()));
        }
        if (marks.size() != values.length()) throw new JSONException("Unknown achievement identifier");
        return new AchievementProgress(profile, marks);
    }

    private static List<AchievementProgress.Mark> marks(JSONArray rows, AchievementCatalog.Badge badge, ZoneId zone)
            throws JSONException {
        if (rows.length() > badge.goal()) throw new JSONException("Achievement goal exceeded");
        var parsed = new ArrayList<AchievementProgress.Mark>();
        var keys = new HashSet<String>();
        LocalDate lastDay = null;
        for (int index = 0; index < rows.length(); index++) {
            var mark = mark(rows.getJSONObject(index));
            if (!validKey(badge.unit(), mark.key()) || !keys.add(mark.key())) {
                throw new JSONException("Invalid or repeated achievement evidence");
            }
            if (badge.unit() == AchievementCatalog.Unit.DAY) lastDay = nextDay(lastDay, mark.at(), zone);
            parsed.add(mark);
        }
        return parsed;
    }

    private static AchievementProgress.Mark mark(JSONObject row) throws JSONException {
        SavedJson.fields(row, Set.of("key", "at"), Set.of());
        return new AchievementProgress.Mark(SavedJson.text(row, "key"), Instant.parse(SavedJson.text(row, "at")));
    }

    private static boolean validKey(AchievementCatalog.Unit unit, String key) {
        return switch (unit) {
            case CONTRACT -> Arrays.stream(Contract.values()).anyMatch(contract -> contract.name().equals(key));
            case TABLE -> key.matches("[3-6]");
            case HAND -> key.matches("[3-6]:[0-9]{1,15}:[1-9][0-9]?");
            case MATCH, DAY -> key.matches("[3-6]:[0-9]{1,15}");
        };
    }

    private static LocalDate nextDay(LocalDate lastDay, Instant instant, ZoneId zone) throws JSONException {
        var day = instant.atZone(zone).toLocalDate();
        if (lastDay != null && !day.isAfter(lastDay)) throw new JSONException("Repeated or reversed achievement day");
        return day;
    }
}
