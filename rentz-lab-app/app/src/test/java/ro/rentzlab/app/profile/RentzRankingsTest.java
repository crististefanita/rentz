package ro.rentzlab.app.profile;

import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.app.testing.UiAuditRule;

@AndroidComponentLayer
public final class RentzRankingsTest {
    @Rule public final UiAuditRule audit = new UiAuditRule();

    @Test public void completedMatchesAreStoredOnceWithStableSeatOwnershipAndSortedLocally() {
        var store = new MemoryStore();
        var rankings = new RentzRankings(store);
        audit.equal("First match adds all players", true,
                rankings.record(4, "HARD", 71L, List.of("Cristi", "AI1", "AI2", "AI3"), List.of(120, 200, -20, 50)));
        audit.equal("Rows sort by score while retaining names and AI flags", List.of(
                new RentzRankings.Entry("4:HARD:71", "AI1", 200, true),
                new RentzRankings.Entry("4:HARD:71", "Cristi", 120, false),
                new RentzRankings.Entry("4:HARD:71", "AI3", 50, true),
                new RentzRankings.Entry("4:HARD:71", "AI2", -20, true)), rankings.entries());
        audit.equal("A repeated completion does not double-count players", false,
                rankings.record(4, "HARD", 71L, List.of("Cristi", "AI1", "AI2", "AI3"), List.of(120, 200, -20, 50)));
        audit.equal("Idempotence survives a recreated adapter", rankings.entries(), new RentzRankings(store).entries());
        audit.rejects("Snapshot cannot be edited", UnsupportedOperationException.class, () -> rankings.entries().clear());
    }

    @Test public void rankingsAreBoundedAndRejectIncompleteMatches() {
        var rankings = new RentzRankings(new MemoryStore());
        for (int match = 0; match < 12; match++) {
            final int seed = match;
            var names = java.util.stream.IntStream.range(0, 6).mapToObj(seat -> "P" + seat).toList();
            var scores = java.util.stream.IntStream.range(0, 6).map(seat -> seed * 10 + seat).boxed().toList();
            rankings.record(6, "NORMAL", seed, names, scores);
        }
        audit.equal("The native and browser adapters keep the shared top-40 cap", RentzRankings.LIMIT, rankings.entries().size());
        audit.equal("Best final score is first", 115, rankings.entries().get(0).score());
        audit.rejects("Every ranking match needs one score per player", IllegalArgumentException.class,
                () -> rankings.record(4, "HARD", 99, List.of("Me", "A", "B", "C"), List.of(1, 2, 3)));
        audit.rejects("Only supported Rentz table sizes are admitted", IllegalArgumentException.class,
                () -> rankings.record(2, "HARD", 99, List.of("Me", "A"), List.of(1, 2)));
    }

    private static final class MemoryStore implements RentzRankings.Store {
        private String value = "";
        @Override public String read() { return value; }
        @Override public void write(String next) { value = next; }
    }
}
