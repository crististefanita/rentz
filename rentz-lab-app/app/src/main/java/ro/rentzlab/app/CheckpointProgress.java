package ro.rentzlab.app;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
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

final class CheckpointProgress {
    private CheckpointProgress() { }

    static AchievementProgress read(JSONObject json) throws JSONException {
        SavedJson.fields(json, Set.of("schema", "profile", "zone", "marks"), Set.of());
        if (SavedJson.intValue(json, "schema") != 1) throw new JSONException("Unknown achievements schema");
        var profile = new LocalProfile(UUID.fromString(SavedJson.text(json, "profile")), ZoneId.of(SavedJson.text(json, "zone")));
        var values = json.getJSONObject("marks");
        var marks = new LinkedHashMap<String, List<AchievementProgress.Mark>>();
        for (var badge : AchievementCatalog.all()) {
            if (values.has(badge.id())) marks.put(badge.id(), marks(values.getJSONArray(badge.id()), badge));
        }
        if (marks.size() != values.length()) throw new JSONException("Unknown achievement identifier");
        try {
            return AchievementProgress.restore(profile, marks);
        } catch (IllegalArgumentException invalid) {
            throw new JSONException(invalid.getMessage());
        }
    }

    private static List<AchievementProgress.Mark> marks(JSONArray rows, AchievementCatalog.Badge badge)
            throws JSONException {
        if (rows.length() > badge.goal()) throw new JSONException("Achievement goal exceeded");
        var parsed = new ArrayList<AchievementProgress.Mark>();
        for (int index = 0; index < rows.length(); index++) {
            parsed.add(mark(rows.getJSONObject(index)));
        }
        return parsed;
    }

    private static AchievementProgress.Mark mark(JSONObject row) throws JSONException {
        SavedJson.fields(row, Set.of("key", "at"), Set.of());
        return new AchievementProgress.Mark(SavedJson.text(row, "key"), Instant.parse(SavedJson.text(row, "at")));
    }

}
