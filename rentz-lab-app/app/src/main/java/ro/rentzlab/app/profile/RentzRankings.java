package ro.rentzlab.app.profile;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

/** Portable local results ledger shared by the Android and browser profile adapters. */
public final class RentzRankings {
    public interface Store { String read(); void write(String value); }
    public record Entry(String match, String name, int score, boolean ai) {
        public Entry {
            if (Objects.requireNonNull(match).isBlank() || Objects.requireNonNull(name).isBlank())
                throw new IllegalArgumentException("A local ranking needs match and player identities");
        }
    }
    public static final int LIMIT = 40;
    private final Store store;

    public RentzRankings(Store store) { this.store = Objects.requireNonNull(store); }

    /** A completed match is recorded once; all seats use the same final-score snapshot. */
    public synchronized boolean record(int players, String difficulty, long seed, List<String> names, List<Integer> totals) {
        if (players < 3 || players > 6 || names.size() != players || totals.size() != players
                || Objects.requireNonNull(difficulty).isBlank()
                || names.stream().anyMatch(name -> name == null || name.isBlank())
                || totals.stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("A ranking needs one final name and score per Rentz seat");
        String match = players + ":" + difficulty + ":" + seed;
        var entries = new ArrayList<>(entries());
        if (entries.stream().anyMatch(entry -> entry.match().equals(match))) return false;
        for (int seat = 0; seat < players; seat++)
            entries.add(new Entry(match, names.get(seat), totals.get(seat), seat != 0));
        entries.sort(java.util.Comparator.comparingInt(Entry::score).reversed().thenComparing(Entry::name));
        write(entries.stream().limit(LIMIT).toList());
        return true;
    }

    public synchronized List<Entry> entries() {
        String encoded = store.read();
        if (encoded == null || encoded.isBlank()) return List.of();
        var result = new ArrayList<Entry>();
        for (String row : encoded.split("\\n")) {
            String[] fields = row.split("\\t", -1);
            if (fields.length != 4) continue;
            try {
                result.add(new Entry(decode(fields[0]), decode(fields[1]), Integer.parseInt(fields[2]),
                        Boolean.parseBoolean(fields[3])));
            } catch (RuntimeException invalid) { /* Retain valid rows when one local row is damaged. */ }
        }
        result.sort(java.util.Comparator.comparingInt(Entry::score).reversed().thenComparing(Entry::name));
        return List.copyOf(result.stream().limit(LIMIT).toList());
    }

    private void write(List<Entry> entries) {
        store.write(entries.stream().map(entry -> encode(entry.match()) + "\t" + encode(entry.name()) + "\t"
                + entry.score() + "\t" + entry.ai()).collect(java.util.stream.Collectors.joining("\n")));
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
    private static String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
