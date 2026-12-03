package ro.rentzlab.app.ui.score.rankings;

import java.util.List;
import ro.cardtable.ui.score.ScoreTableContent;
import ro.rentzlab.app.profile.RentzRankings;
import ro.rentzlab.app.ui.copy.RentzText;
import ro.rentzlab.app.ui.score.RentzScoreContent;

/** Rentz-owned row labels over the shared score-table widget model. */
public final class RentzRankingsContent {
    private RentzRankingsContent() { }

    public static ScoreTableContent table(List<RentzRankings.Entry> entries, RentzText copy) {
        if (entries.size() > RentzRankings.LIMIT) throw new IllegalArgumentException("Rentz ranking exceeds its local limit");
        var columns = List.of(
                new ScoreTableContent.Column("#", 0.12f, false),
                new ScoreTableContent.Column(copy.text("Player", "Jucător"), 0.64f, false),
                new ScoreTableContent.Column(RentzScoreContent.TOTAL_MARK, 0.24f, true));
        var rows = java.util.stream.IntStream.range(0, entries.size()).mapToObj(index -> {
            var entry = entries.get(index);
            String name = entry.name() + (entry.ai() ? copy.text(" · AI", " · IA") : "");
            return new ScoreTableContent.Row("rank:" + index,
                    List.of(new ScoreTableContent.Cell(Integer.toString(index + 1)),
                            new ScoreTableContent.Cell(name), new ScoreTableContent.Cell(Integer.toString(entry.score()))), false);
        }).toList();
        return new ScoreTableContent(columns, rows);
    }
}
