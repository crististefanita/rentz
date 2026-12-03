package ro.rentzlab.app.ui.chrome;

import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.app.testing.UiAuditRule;
import ro.rentzlab.app.ui.copy.RentzUiText;

@AndroidComponentLayer
public final class RentzGameMenuComponentTest {
    @Rule public final UiAuditRule audit = new UiAuditRule();

    @Test public void menuUsesHistoryFirstOrderInBothLanguages() {
        for (var language : RentzUiText.Language.values()) {
            var copy = new RentzUiText(language);
            var entries = RentzGameMenu.entries(copy);
            audit.equal("Whist menu order " + language,
                    List.of("score-history", "score-sheet", "stop-auto", "settings", "rankings", "home"),
                    entries.stream().map(entry -> entry.id()).toList());
            audit.equal("History uses the same localized wording " + language, copy.history(), entries.get(0).label());
            audit.equal("Score sheet uses the localized label " + language, copy.scoreSheet(), entries.get(1).label());
            audit.equal("Name route matches Whist wording " + language, copy.playerSettings(), entries.get(3).label());
            audit.equal("Rankings route matches Whist wording " + language, copy.highestScores(), entries.get(4).label());
            audit.equal("Home remains the final fixed route " + language, copy.mainMenu(), entries.get(5).label());
            audit.rejects("Menu projection is immutable " + language, UnsupportedOperationException.class,
                    () -> entries.clear());
        }
    }

    @Test public void onlyActiveAutoPlayAddsStopBetweenScoreAndProfileActions() {
        for (var language : RentzUiText.Language.values()) for (boolean active : new boolean[]{false, true}) {
            var copy = new RentzUiText(language);
            var calls = new ArrayList<String>();
            var actions = new RentzGameMenu.Actions(() -> calls.add("score-sheet"),
                    () -> calls.add("score-history"), () -> calls.add("settings"),
                    () -> calls.add("rankings"), () -> calls.add("home"),
                    () -> calls.add("stop-auto"), active);
            var menu = RentzGameMenu.items(copy, actions);
            var expected = new ArrayList<>(List.of("score-history", "score-sheet"));
            if (active) expected.add("stop-auto");
            expected.addAll(List.of("settings", "rankings", "home"));
            audit.equal("Native item order " + language + "/auto=" + active, expected,
                    menu.stream().map(item -> item.id()).toList());
            audit.equal("Building a menu does not navigate " + language, List.of(), calls);
            menu.forEach(item -> item.action().run());
            audit.equal("Every visible action reaches its matching adapter callback " + language + "/auto=" + active,
                    expected, calls);
        }
    }

    @Test public void delayedMenuSelectionCannotActOnTheNextTableFrame() {
        var current = new java.util.concurrent.atomic.AtomicBoolean(true);
        var calls = new ArrayList<String>();
        audit.truth("A current menu selection is handled",
                RentzGameMenu.select(current::get, () -> calls.add("history")));
        current.set(false);
        audit.truth("A delayed menu selection from a retired frame is ignored",
                !RentzGameMenu.select(current::get, () -> calls.add("home")));
        audit.equal("Only the current table can navigate", List.of("history"), calls);
    }
}
