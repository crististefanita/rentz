package ro.rentzlab.app.ui.table;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.Rule;
import org.junit.Test;
import ro.cardtable.ui.table.PlayedCardMetrics;
import ro.cardtable.ui.table.TableGeometry;
import ro.cardtable.ui.table.TableSizing;
import ro.cardtable.ui.table.TableViewportPolicy;
import ro.rentzlab.app.testing.AndroidComponentLayer;
import ro.rentzlab.app.testing.UiAuditRule;

/** Evaluated adoption comparisons, kept separate from the legacy geometry assertions. */
@AndroidComponentLayer
public final class RentzSharedPresentationTest {
    @Rule public final UiAuditRule audit = new UiAuditRule();

    @Test public void historyUsesRegularTextAndTheWhistReferenceGroupDividers() {
        var policy = ro.cardtable.ui.score.HistoryAppearance.REGULAR_GROUPS;
        audit.equal("History does not use bold names or headings", false, policy.boldPlayerNames());
        audit.equal("Native history uses the exported separator width", policy.separatorDp(), ro.rentzlab.app.ui.score.RentzScoreLayout.HISTORY_SEPARATOR_DP);
        audit.equal("Browser and native divider color match Whist", "#71846c", policy.cssTokens().get("--history-divider-color"));
        audit.equal("Native regular typeface maps to browser 400", "400", policy.cssTokens().get("--history-heading-weight"));
    }

    @Test public void scoreActionsUseTheSharedReadableRolesAndOneAccessibleScale() {
        float commandSp = ro.cardtable.ui.menu.ActionTypography.COMMAND.logicalPixels();
        float supportingSp = ro.cardtable.ui.menu.ActionTypography.SUPPORTING.logicalPixels();
        for (float scale : new float[]{1f, 1.5f, 2f}) {
            audit.equal("Shared primary result action at scale " + scale, commandSp * scale,
                    ro.cardtable.ui.score.ScoreTypography.ACTION_PRIMARY.sp() * scale);
            audit.equal("Shared secondary result action at scale " + scale, commandSp * scale,
                    ro.cardtable.ui.score.ScoreTypography.ACTION_SECONDARY.sp() * scale);
            audit.equal("Shared result explanation at scale " + scale, supportingSp * scale,
                    ro.cardtable.ui.score.ScoreTypography.ACTION_EXPLANATION.sp() * scale);
        }
        audit.equal("Dense numeric cells retain their size", 13, ro.cardtable.ui.score.ScoreTypography.VALUE.sp());
        audit.equal("Generic quiet dialogs retain their size", 14, ro.cardtable.ui.score.ScoreTypography.QUIET.sp());
    }

    @Test public void setupAndHandScoreUseTheSameSharedPrimaryButton() throws IOException {
        var screens = Path.of(System.getProperty("rentz.uiRepository")).resolveSibling("app")
                .resolve("src/main/java/ro/rentzlab/app/ui/screens");
        var setup = new String(Files.readAllBytes(screens.resolve("RentzMenus.java")), StandardCharsets.UTF_8);
        var score = new String(Files.readAllBytes(screens.resolve("RentzHandScoreScreen.java")), StandardCharsets.UTF_8);
        var primary = "views\\.addButton\\s*\\(\\s*page\\s*,\\s*copy\\.text\\([^)]*\\)\\s*,\\s*";
        var defaultStyle = "\\s*,\\s*true\\s*\\)\\s*;";
        var startBinding = primary + "\"btn_start_game\"\\s*,\\s*true\\s*,\\s*\\(\\)\\s*->\\s*\\{.*?\\}" + defaultStyle;
        var continuationBinding = primary + "\"hand-score-next\"\\s*,\\s*canContinue\\s*,\\s*next" + defaultStyle;

        audit.equal("Setup uses the shared primary button with default metrics", true,
                Pattern.compile(startBinding, Pattern.DOTALL).matcher(setup).find());
        var continuation = Pattern.compile(continuationBinding).matcher(score);
        audit.equal("Continuation uses the same primary button with default metrics", true, continuation.find());
        int details = score.indexOf("page.addView(details, views.matchWrap());", continuation.end());
        audit.equal("Primary score action comes before the secondary details row", true, details >= 0);
    }

    @Test public void everyTrickUsesTheUnchangedSharedFaceAndTheMeasuredCenter() {
        for (int viewportHeight : new int[]{520, 599, 740, 896, 1140}) {
            for (float font : new float[]{1f, 1.5f, 2f}) {
                var viewport = new TableViewportPolicy(viewportHeight, font);
                var reference = PlayedCardMetrics.forTable(3, 360, font, viewport);
                for (int players = 3; players <= 6; players++) {
                    var profile = RentzCardSpace.profile(players, 360, font, viewport);
                    String context = players + "/" + viewportHeight + "/" + font;
                    audit.equal("Constant shared face width " + context, reference.cardWidthDp(), profile.playedCards().cardWidthDp());
                    audit.equal("Constant shared face height " + context, reference.cardHeightDp(), profile.playedCards().cardHeightDp());
                    audit.equal("Shared card slots " + context, PlayedCardMetrics.forTable(players, 360, font, viewport), profile.playedCards());
                    int seatWidth = TableSizing.seatWidthDp(360, viewport.isCompact());
                    var spec = new TableGeometry.BoardSpec(players, seatWidth, 66, profile.center(),
                            viewport.regionGapDp(), 0, profile.handClearance(), true);
                    var shared = spec.plan(360, 640, 0);
                    var actual = RentzCardSpace.plan(360, 640, players, seatWidth, 66,
                            viewport.regionGapDp(), profile.center().reservedHeight(), profile.handClearance());
                    audit.equal("Shared seat anchors " + context, shared.seats(), actual.seats());
                    audit.equal("Shared trick center " + context, shared.center(), actual.center());
                    audit.equal("Trick uses the reserved center " + context, actual.center().top(), actual.contentTop(profile.center().reservedHeight(), false));
                    audit.equal("Only sequence uses the free band " + context, actual.band().centeredTop(160), actual.contentTop(160, true));
                    audit.equal("Shared hand clearance " + context, 612, actual.seats().get(0).bottom());
                }
            }
        }
    }
}
