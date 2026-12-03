package ro.rentzlab.app.ui.screens;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import ro.rentzlab.app.achievements.AchievementCatalog;
import ro.rentzlab.app.testing.AndroidComponentLayer;

import static org.junit.Assert.assertEquals;

@AndroidComponentLayer
public class RentzAchievementFiltersTest {
    @Test public void delayedApplyAndResetCannotChangeTheReconstructedScreen() {
        var state = new RentzAchievementsScreen.State();
        var frame = new AtomicInteger(1);
        var rendered = new ArrayList<AchievementBrowser.Query>();
        var stale = state.filterSubmission(() -> frame.get() == 1, () -> rendered.add(state.query()));
        var first = query("first");
        stale.accept(first);
        assertEquals(first, state.query());

        frame.incrementAndGet();
        var current = state.filterSubmission(() -> frame.get() == 2, () -> rendered.add(state.query()));
        var next = query("second");
        current.accept(next);
        stale.accept(query("stale"));
        stale.accept(AchievementBrowser.Query.empty());

        assertEquals(next, state.query());
        assertEquals(List.of(first, next), rendered);
        current.accept(AchievementBrowser.Query.empty());
        assertEquals(AchievementBrowser.Query.empty(), state.query());
        assertEquals(List.of(first, next, AchievementBrowser.Query.empty()), rendered);
    }

    private static AchievementBrowser.Query query(String text) {
        return new AchievementBrowser.Query(text, AchievementCatalog.Level.HARD, null, null, null);
    }
}
