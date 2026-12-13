package ro.rentzlab.app.achievements;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import ro.rentzlab.app.profile.LocalProfile;
import ro.rentzlab.core.Contract;
import ro.rentzlab.core.deal.DealSeed;

public record AchievementProgress(LocalProfile profile, Map<String, List<Mark>> marks) {
    public record Mark(String key, Instant at) {
        public Mark { Objects.requireNonNull(key); Objects.requireNonNull(at); }
    }

    public AchievementProgress {
        Objects.requireNonNull(profile);
        var copy = new LinkedHashMap<String, List<Mark>>();
        marks.forEach((id, rows) -> copy.put(id, List.copyOf(rows)));
        marks = java.util.Collections.unmodifiableMap(copy);
    }

    public static AchievementProgress empty(LocalProfile profile) {
        return new AchievementProgress(profile, Map.of());
    }

    public static AchievementProgress restore(LocalProfile profile, Map<String, List<Mark>> marks) {
        int known = 0;
        for (var badge : AchievementCatalog.all()) {
            var rows = marks.get(badge.id());
            if (rows == null) continue;
            if (rows.size() > badge.goal()) throw new IllegalArgumentException("Achievement goal exceeded");
            var keys = new HashSet<String>();
            LocalDate lastDay = null;
            for (var mark : rows) {
                if (!validKey(badge.unit(), mark.key()) || !keys.add(mark.key())) {
                    throw new IllegalArgumentException("Invalid or repeated achievement evidence");
                }
                if (badge.unit() == AchievementCatalog.Unit.DAY) {
                    var day = mark.at().atZone(profile.zone()).toLocalDate();
                    if (lastDay != null && !day.isAfter(lastDay)) {
                        throw new IllegalArgumentException("Repeated or reversed achievement day");
                    }
                    lastDay = day;
                }
            }
            known++;
        }
        if (known != marks.size()) throw new IllegalArgumentException("Unknown achievement identifier");
        return new AchievementProgress(profile, marks);
    }

    private static boolean validKey(AchievementCatalog.Unit unit, String key) {
        return switch (unit) {
            case CONTRACT -> Arrays.stream(Contract.values()).anyMatch(contract -> contract.name().equals(key));
            case TABLE -> key.matches("[3-6]");
            case HAND -> key.matches("[3-6]:[0-9]{1,15}:[1-9][0-9]?");
            case MATCH, DAY -> key.matches("[3-6]:[0-9]{1,15}");
        };
    }

    public int count(AchievementCatalog.Badge badge) { return marks.getOrDefault(badge.id(), List.of()).size(); }

    public record Change(AchievementCatalog.Badge badge, int count) {
        public boolean unlocked() { return count >= badge.goal(); }
    }

    public List<Change> gameplayChangesSince(AchievementProgress previous) {
        if (previous == null || !profile.equals(previous.profile())) return List.of();
        var changes = new ArrayList<Change>();
        for (var badge : GameplayAchievementCatalog.badges()) {
            int current = count(badge);
            if (current > previous.count(badge)) changes.add(new Change(badge, current));
        }
        changes.sort(java.util.Comparator.comparing(Change::unlocked).reversed());
        return List.copyOf(changes);
    }

    public AchievementProgress record(int players, long seed, AchievementHand hand, Instant at) {
        return record(players, seed, hand, at, AchievementCatalog.all());
    }

    AchievementProgress recordGameplay(int players, long seed, AchievementHand hand, Instant at) {
        return record(players, seed, hand, at, GameplayAchievementCatalog.badges());
    }

    private AchievementProgress record(int players, long seed, AchievementHand hand, Instant at,
            List<AchievementCatalog.Badge> catalog) {
        String match = players + ":" + DealSeed.effective(seed);
        var next = new LinkedHashMap<>(marks);
        for (var badge : catalog) {
            var before = marks.getOrDefault(badge.id(), List.of());
            if (before.size() >= badge.goal() || !badge.accepts(hand)) continue;
            String key = switch (badge.unit()) {
                case HAND -> match + ":" + hand.result().number();
                case CONTRACT -> hand.result().contract().name();
                case TABLE -> Integer.toString(players);
                case MATCH, DAY -> match;
            };
            if (before.stream().anyMatch(mark -> mark.key().equals(key))) continue;
            if (badge.unit() == AchievementCatalog.Unit.DAY && !before.isEmpty()
                    && !day(at).isAfter(day(before.get(before.size() - 1).at()))) continue;
            var after = new ArrayList<>(before);
            after.add(new Mark(key, at));
            next.put(badge.id(), after);
        }
        return next.equals(marks) ? this : new AchievementProgress(profile, next);
    }

    private java.time.LocalDate day(Instant at) { return at.atZone(profile.zone()).toLocalDate(); }
}
