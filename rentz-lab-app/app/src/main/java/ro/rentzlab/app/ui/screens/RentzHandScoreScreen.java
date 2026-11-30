package ro.rentzlab.app.ui.screens;

import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.InsetDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import java.util.List;
import ro.cardtable.ui.screens.ScreenViews;
import ro.rentzlab.app.ui.copy.RentzUiText;
import ro.rentzlab.app.ui.score.RentzHandDetails;
import ro.rentzlab.app.ui.score.RentzScoreContent;
import ro.rentzlab.app.ui.score.RentzSettlementTable;
import ro.rentzlab.app.ui.table.RentzCardSpace;

/** A completed hand gets its own score page, using the same facts as the history dialog. */
public final class RentzHandScoreScreen {
    private final ScreenViews views;

    public RentzHandScoreScreen(ScreenViews views) { this.views = views; }

    public FrameLayout show(RentzUiText copy, RentzScoreContent.Row row, List<String> names, int hands,
            List<RentzScoreContent.Standing> standings,
            Runnable next, boolean canContinue, Runnable history, Runnable table, Runnable menu) {
        views.applyStandardWindowChrome();
        var page = views.page(null, null);
        page.setBackgroundColor(ScreenViews.BACKGROUND);
        views.addText(page, copy.handProgress(row.hand(), hands), 13, ScreenViews.ACCENT, false, 12, 0);
        views.addText(page, row.label(), 13, ScreenViews.ACCENT, false, 0, 4);
        views.addText(page, copy.text("Hand score", "Punctajul mâinii"), 24, ScreenViews.PINE, false, 0, 8);
        var progress = new FrameLayout(views.activity());
        page.addView(progress, views.matchWrap());
        var content = new LinearLayout(views.activity());
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(new RentzSettlementTable(views.activity(), row, names, copy), views.matchWrap());
        views.addText(content, RentzScoreContent.legend(copy), 12, ScreenViews.PINE, false, 6, 8);
        page.addView(content, views.matchWrap());
        var details = views.scoreActionButton(copy.text("Scoring details", "Detalii de punctaj"),
                "hand-score-details", true, () -> new AlertDialog.Builder(views.activity())
                        .setTitle(copy.text("Scoring details", "Detalii de punctaj"))
                        .setView(new RentzHandDetails(views.activity(), row, names, copy, null, standings))
                        .setPositiveButton(copy.text("Close", "Închide"), null).show(), false);
        page.addView(details, views.matchWrap());
        if (next != null) addNextHand(page, copy.text("Next hand", "Mâna următoare"), canContinue, next);
        var actions = new LinearLayout(views.activity());
        actions.setOrientation(LinearLayout.VERTICAL);
        addAction(actions, copy.history(), history);
        addAction(actions, copy.text("View table", "Vezi masa"), table);
        addAction(actions, copy.mainMenu(), menu);
        page.addView(actions, views.matchWrap());
        return progress;
    }

    private void addAction(LinearLayout actions, String label, Runnable action) {
        var button = views.scoreActionButton(label, label, true, action, false);
        actions.addView(button, views.matchWrap());
    }

    private void addNextHand(LinearLayout page, String label, boolean enabled, Runnable action) {
        var display = views.activity().getResources().getDisplayMetrics();
        float density = display.density;
        int screenWidthDp = Math.round(display.widthPixels / density);
        var metrics = RentzCardSpace.nextHandAction(Math.max(1, screenWidthDp - 44));
        Button button = views.scoreActionButton(label, label, enabled, action, true);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, metrics.labelSp());
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setSingleLine(true);
        button.setPadding(views.dp(8), 0, views.dp(8), 0);
        button.setMinHeight(views.dp(metrics.touchHeightDp()));
        button.setMinimumHeight(views.dp(metrics.touchHeightDp()));
        button.setBackground(new InsetDrawable(button.getBackground(), views.dp(metrics.visualInsetDp()),
                views.dp(metrics.visualInsetDp()), views.dp(metrics.visualInsetDp()),
                views.dp(metrics.visualInsetDp())));
        button.setClickable(false);
        button.setFocusable(false);
        button.setOnClickListener(null);
        button.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        var target = new FrameLayout(views.activity());
        target.setContentDescription(label);
        target.setFocusable(true);
        target.setClickable(true);
        target.setEnabled(enabled);
        target.setOnClickListener(view -> action.run());
        target.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        target.addView(button, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        var params = new LinearLayout.LayoutParams(views.dp(metrics.widthDp()), views.dp(metrics.touchHeightDp()));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.setMargins(0, views.dp(8), 0, views.dp(3));
        page.addView(target, params);
    }
}
