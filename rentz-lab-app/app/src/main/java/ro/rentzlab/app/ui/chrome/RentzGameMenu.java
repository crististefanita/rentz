package ro.rentzlab.app.ui.chrome;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import ro.cardtable.ui.menu.TableMenuContent;
import ro.rentzlab.app.ui.copy.RentzText;

/** Rentz callbacks plug into the same history-first menu contract as Whist. */
public final class RentzGameMenu {
    public record Actions(Runnable scoreboard, Runnable history, Runnable settings, Runnable scores,
            Runnable home, Runnable stopAutoPlay, boolean autoPlayActive) {
        public Actions {
            Objects.requireNonNull(scoreboard);
            Objects.requireNonNull(history);
            Objects.requireNonNull(settings);
            Objects.requireNonNull(scores);
            Objects.requireNonNull(home);
            Objects.requireNonNull(stopAutoPlay);
        }
    }

    /** Browser projection includes the conditional route; the shared shell hides it unless AutoPlay is active. */
    public static List<TableMenuContent.Entry> entries(RentzText copy) {
        var actions = new Actions(() -> { }, () -> { }, () -> { }, () -> { }, () -> { }, () -> { }, true);
        return items(copy, actions).stream().map(item -> new TableMenuContent.Entry(item.id(), item.label())).toList();
    }

    /** Native menu uses the exact Whist ordering and only adds Stop AutoPlay while it is active. */
    public static List<TableMenuContent.Item> items(RentzText copy, Actions actions) {
        Objects.requireNonNull(copy);
        Objects.requireNonNull(actions);
        var others = new ArrayList<TableMenuContent.Item>();
        others.add(new TableMenuContent.Item("score-sheet", copy.scoreSheet(), actions.scoreboard()));
        if (actions.autoPlayActive()) {
            others.add(new TableMenuContent.Item("stop-auto", copy.stopAutoPlayHand(), actions.stopAutoPlay()));
        }
        others.add(new TableMenuContent.Item("settings", copy.playerSettings(), actions.settings()));
        others.add(new TableMenuContent.Item("rankings", copy.highestScores(), actions.scores()));
        others.add(new TableMenuContent.Item("home", copy.mainMenu(), actions.home()));
        return TableMenuContent.historyFirst(copy.history(), actions.history(), others);
    }

    public static boolean select(BooleanSupplier current, Runnable action) {
        if (!current.getAsBoolean()) return false;
        action.run();
        return true;
    }

    private RentzGameMenu() { }
}
