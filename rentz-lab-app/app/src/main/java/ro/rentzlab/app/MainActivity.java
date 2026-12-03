package ro.rentzlab.app;

import static ro.rentzlab.app.ui.collection.UiLists.immutable;

import android.app.*;
import android.os.*;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.*;
import ro.cardtable.ui.menu.HomeMenuContent;
import ro.cardtable.ui.score.ScoreTableView;
import ro.cardtable.ui.profile.PlayerNameDialog;
import ro.cardtable.ui.screens.ScreenViews;
import ro.rentzlab.app.lifecycle.SessionController;
import ro.rentzlab.app.lifecycle.TurnTrace;
import ro.rentzlab.app.ui.copy.RentzUiText;
import ro.rentzlab.app.ui.chrome.RentzGameHeader;
import ro.rentzlab.app.ui.chrome.RentzGameMenu;
import ro.rentzlab.app.ui.navigation.*;
import ro.rentzlab.app.ui.profile.*;
import ro.rentzlab.app.ui.screens.*;
import ro.rentzlab.app.ui.score.RentzScoreContent;
import ro.rentzlab.app.ui.score.rankings.RentzRankingsContent;
import ro.rentzlab.app.profile.RentzRankings;
import ro.rentzlab.app.ui.table.*;
import ro.rentzlab.app.ui.table.presentation.RentzTablePresentation;
import ro.rentzlab.app.ui.window.WindowContent;
import ro.rentzlab.app.ui.window.BackNavigation;
import ro.rentzlab.core.*;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/** Lifecycle and commands stay in Rentz; neutral widgets receive only public presentation data. */
public final class MainActivity extends Activity {
    private SessionController controller;
    private ProfileSettings profile;
    private RentzRankings rankings;
    private ScreenViews views;
    private RentzContractPicker picker;
    private final SetupSelection setup = new SetupSelection();
    private final TrickPreview preview = new TrickPreview();
    private final Handler display = new Handler(Looper.getMainLooper());
    private String screen = "MENU", historyReturn = "MENU";
    private RentzAchievementsScreen achievementScreen;
    private final RentzAchievementsScreen.State achievements = new RentzAchievementsScreen.State();
    private final RentzAchievementsScreen.State training = new RentzAchievementsScreen.State();
    private long generation;
    private boolean active;
    private boolean restorePreviewPending;
    private boolean showSettledTable;
    private boolean autoPlay;
    private AlertDialog historyDialog;
    private AlertDialog profileDialog;
    private View achievementPopup;
    private Exception pendingProblem;
    private Runnable unregisterBack = () -> { };

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (BuildConfig.DEBUG) TurnTrace.install(message -> android.util.Log.d("RentzTurn", message));
        var preferences = new AndroidPreferences(this);
        profile = new ProfileSettings(preferences);
        rankings = new RentzRankings(new RentzRankings.Store() {
            @Override public String read() { return preferences.get("rentz-rankings-v1", ""); }
            @Override public void write(String value) { preferences.put("rentz-rankings-v1", value); }
        });
        views = new ScreenViews(this, id -> copy().selector(id), WindowContent::protect);
        picker = new RentzContractPicker(this);
        achievementScreen = new RentzAchievementsScreen(views);
        var app = (RentzApplication) getApplication();
        boolean coldPresentation = app.claimColdPresentation();
        controller = new SessionController(app.sessions(), Executors.newSingleThreadExecutor(), this::runOnUiThread,
                new SessionController.Listener() {
                    public void ready() { if (active) redraw(); }
                    public void failed(Exception error) { showFailure(error); }
                });
        if (saved != null) {
            screen = saved.getString("route", "MENU");
            if (!java.util.Set.of("MENU", "SETUP", "HELP", "GAME", "HISTORY", "ACHIEVEMENTS", "TRAINING").contains(screen))
                screen = "MENU";
            var achievementState = saved.getBundle("gameplayAchievements");
            if (achievementState != null) achievements.restore(achievementState);
            var trainingState = saved.getBundle("trainingAchievements");
            training.restore(trainingState == null ? saved : trainingState);
            setup.players(saved.getInt("players", 4));
            setup.difficulty(ro.rentzlab.ai.RentzPlayer.Difficulty.valueOf(saved.getString("difficulty", "HARD")));
            historyReturn = saved.getString("historyReturn", "MENU");
        }
        try {
            controller.activate();
            restorePreviewPending = coldPresentation && controller.session() != null;
        } catch (Exception error) { showFailure(error); }
        unregisterBack = BackNavigation.register(this, this::back);
    }
    private RentzUiText copy() { return new RentzUiText(profile.language()); }
    private void route(String value) {
        if (screen.equals("GAME") && !value.equals("GAME")) {
            stopAutoPlay();
            if (controller.session() != null) preview.reset(controller.session().view());
        }
        if (value.equals("MENU")) showSettledTable = false;
        screen = value; redraw();
    }
    private void redraw() {
        if (!active || isFinishing() || isDestroyed()) return;
        if (profileDialog != null && profileDialog.isShowing()) return;
        display.removeCallbacksAndMessages(null);
        dismissAchievementPopup();
        long frame = ++generation;
        achievementScreen.dismissFilters();
        var copy = copy(); var menus = new RentzMenus(views);
        java.util.function.IntConsumer language = index -> { if (frame == generation) language(index); };
        switch (screen) {
            case "SETUP" -> menus.setup(copy, setup, controller.session() != null, language, this::start, () -> route("MENU"), () -> frame == generation);
            case "HELP" -> menus.help(copy, GameSession.scoringProfile(), () -> route("MENU"));
            case "GAME" -> game(frame);
            case "HISTORY" -> history(frame);
            case "ACHIEVEMENTS" -> showAchievements(copy, AchievementBrowser.Collection.GAMEPLAY, frame);
            case "TRAINING" -> showAchievements(copy, AchievementBrowser.Collection.TRAINING, frame);
            default -> menus.home(copy, profile.preferredName(), controller.session() != null, new HomeMenuContent.Actions(
                    this::profile, () -> route("SETUP"), this::resume, this::openHistory,
                    () -> route("ACHIEVEMENTS"), () -> route("HELP")), language);
        }
        publish();
    }
    private void showAchievements(RentzUiText copy, AchievementBrowser.Collection collection, long frame) {
        var session = controller.session();
        var latest = session == null ? null : session.latestAchievementHand();
        var table = session == null ? null : new AchievementBrowser.Table(session.view().players(), session.difficulty());
        boolean isTraining = collection == AchievementBrowser.Collection.TRAINING;
        achievementScreen.show(copy, copy.humanName(profile.preferredName()), controller.achievements(),
                latest, isTraining ? training : achievements, collection, table, this::profile,
                () -> route("TRAINING"), this::back, () -> active && frame == generation);
    }
    private void language(int index) {
        var next = index == 0 ? RentzUiText.Language.EN : RentzUiText.Language.RO;
        if (next == profile.language()) return;
        try { profile.language(next); redraw(); } catch (IllegalStateException error) { showFailure(error); }
    }
    private void profile() {
        if (profileDialog != null && profileDialog.isShowing()) return;
        boolean game = screen.equals("GAME");
        if (game) { generation++; display.removeCallbacksAndMessages(null); controller.deactivate(); }
        profileDialog = PlayerNameDialog.show(this, copy().profile(), profile.preferredName(), DisplayName.MAX_LENGTH, DisplayName::normalize,
                value -> {
                    var session = controller.session();
                    if (session != null && session.opponentNames().stream().anyMatch(value::equalsIgnoreCase))
                        throw new IllegalArgumentException(copy().text("That name is already used at this table.", "Numele este deja folosit la această masă."));
                    profile.name(value);
                });
        profileDialog.setOnDismissListener(ignored -> {
            profileDialog = null;
            if (!active) return;
            try { if (game) controller.activate(); redraw(); }
            catch (Exception error) { showFailure(error); }
        });
    }
    private void start() {
        try {
            if (controller.activate() && controller.session() != null) {
                redraw();
                return;
            }
        } catch (Exception error) {
            showFailure(error);
            return;
        }
        String name = copy().humanName(profile.preferredName());
        long seed = BuildConfig.NATIVE_ACCEPTANCE_SEED != 0L
                && getIntent().getBooleanExtra("rentz.nativeAcceptance", false)
                ? BuildConfig.NATIVE_ACCEPTANCE_SEED : System.currentTimeMillis();
        if (controller.newGame(setup.players(), seed, setup.difficulty(), name)) {
            restorePreviewPending = false;
            preview.reset(controller.session().view()); route("GAME");
        }
    }
    private void resume() {
        var session = controller.session();
        if (session == null || controller.isBusy()) return;
        preparePreview(); route("GAME");
    }
    private void preparePreview() {
        var view = controller.session().view();
        if (restorePreviewPending) preview.restoreLast(view);
        else preview.reset(view);
        restorePreviewPending = false;
    }
    private void game(long frame) {
        var session = controller.session();
        if (session == null) { route("MENU"); return; }
        var view = session.view();
        var copy = copy();
        if (!RentzTablePresentation.playable(view.phase())) stopAutoPlay();

        long now = SystemClock.uptimeMillis();
        var visible = preview.display(view, now);
        var transition = preview.arrival(now) ? RentzTablePresentation.Transition.ARRIVAL
                : preview.remaining(now) > 0 ? RentzTablePresentation.Transition.COLLECTION
                        : RentzTablePresentation.Transition.NONE;
        var settlement = RentzScoreContent.currentHand(view, session.history(), copy);
        var presentation = new RentzTablePresentation(view.phase(), RentzTablePresentation.turn(session), transition,
                autoPlay, controller.isBusy(), settlement.isPresent(), showSettledTable);
        showSettledTable = presentation.reviewTable();

        var permit = new InputPermit(session.save().commands().size(), frame);
        Runnable next = () -> command(permit, () -> new GameSession.Command(GameSession.Action.NEXT_HAND, 0, null, null, false));
        var names = session.displayNames(copy.humanName(profile.preferredName()));
        if (view.phase() == RentzMatch.Phase.MATCH_END) {
            var saved = session.save();
            rankings.record(saved.players(), saved.difficulty().name(), saved.seed(), names, view.totals());
        }
        if (presentation.showSettlement()) {
            renderSettlement(frame, view, copy, names, settlement.orElseThrow(), presentation, next);
        } else {
            renderTable(frame, view, copy, names, visible, presentation, permit, next);
        }
    }

    private void renderSettlement(long frame, RentzMatch.Observation view, RentzUiText copy, List<String> names,
            RentzScoreContent.Row row, RentzTablePresentation presentation, Runnable next) {
        var progressSlot = new RentzHandScoreScreen(views).show(copy, row, names, view.players() * 8,
                RentzScoreContent.finalStandings(view), presentation.nextHandAvailable() ? next : null, !presentation.busy(),
                this::openHistory, () -> { showSettledTable = true; redraw(); }, () -> route("MENU"));
        var notice = controller.takeAchievementNotice(view.handNumber());
        if (notice != null) {
            achievementPopup = AchievementPopup.show(views, progressSlot, copy, notice, this::dismissAchievementPopup);
            display.postDelayed(this::dismissAchievementPopup, 8000);
        }
        if (BuildConfig.DEBUG && view.contract() == Contract.RENTZ) {
            afterFirstFrame(progressSlot, frame, () -> traceTurn("rentz-score-visible", frame));
        }
    }

    private void renderTable(long frame, RentzMatch.Observation view, RentzUiText copy, List<String> names,
            List<TrickRules.Play> visible, RentzTablePresentation presentation, InputPermit permit, Runnable next) {
        var page = views.gamePage(); views.applyTableWindowChrome();
        var options = new Button(this); options.setText("☰"); options.setTextSize(20); options.setAllCaps(false);
        options.setBackgroundColor(android.graphics.Color.TRANSPARENT); options.setTextColor(android.graphics.Color.WHITE);
        options.setContentDescription(copy.text("Options", "Opțiuni"));
        options.setEnabled(presentation.optionsEnabled());
        options.setOnClickListener(ignored -> {
            if (!gameFrame(frame) || controller.isBusy() && !autoPlay) return;
            var menu = new PopupMenu(this, options);
            for (var entry : RentzGameMenu.items(copy,
                    new RentzGameMenu.Actions(this::openLiveScoreboard, this::openHistory, this::profile,
                    this::openRankings, () -> route("MENU"), () -> { stopAutoPlay(); redraw(); }, autoPlay))) {
                menu.getMenu().add(entry.label()).setOnMenuItemClickListener(item ->
                        RentzGameMenu.select(() -> gameFrame(frame) && (!controller.isBusy() || autoPlay), entry.action()));
            }
            menu.show();
        });
        var header = RentzGameHeader.content(copy, view.handNumber(), view.players() * 8,
                view.contract(), view.blind(), presentation.autoPlay(), RentzTablePresentation.playable(view.phase()),
                presentation.toggleEnabled());
        page.addView(RentzGameHeader.build(views, copy, header, options, checked -> {
            if (!gameFrame(frame)) return;
            if (checked) autoPlay = true;
            else stopAutoPlay();
            redraw();
        }), views.matchWrap());
        var actions = new RentzTablePanel.Actions(
                () -> command(permit, () -> new GameSession.Command(GameSession.Action.REVEAL, 0, null, null, false)),
                () -> choose(permit, frame, false), () -> choose(permit, frame, true),
                next,
                id -> command(permit, () -> new GameSession.Command(GameSession.Action.PLAY, 0, RentzTableContent.selected(controller.session().view(), id), null, false)));
        var panel = new RentzTablePanel(this, view, copy, names, presentation.inputPaused(),
                presentation.holding(), presentation.transition() == RentzTablePresentation.Transition.ARRIVAL,
                presentation.turn() == RentzTablePresentation.Turn.FORCED_PASS, visible, actions);
        page.addView(panel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        switch (presentation.followUp()) {
            case ARRIVAL -> renderArrival(panel, frame);
            case COLLECTION -> renderCollection(panel, frame);
            case PASS, DELEGATE, BOT -> scheduleTurn(panel, frame, permit, presentation.followUp());
            case NONE -> { }
        }
    }

    private void renderArrival(RentzTablePanel panel, long frame) {
        if (preview.awaitingFirstFrame()) afterFirstFrame(panel, frame, () -> {
            preview.markVisible(SystemClock.uptimeMillis());
            traceTurn("rentz-arrival-visible", frame);
            finishArrivalAfterDeadline(frame);
        });
        else finishArrivalAfterDeadline(frame);
    }

    private void renderCollection(RentzTablePanel panel, long frame) {
        if (preview.awaitingFirstFrame()) afterFirstFrame(panel, frame, () -> {
            preview.markVisible(SystemClock.uptimeMillis());
            preview.collection(SystemClock.uptimeMillis()).ifPresent(target ->
                    traceTurn("collection-visible-seat-" + target.winner(), frame));
            animateCollection(panel, frame);
        });
        else animateCollection(panel, frame);
    }

    private void scheduleTurn(RentzTablePanel panel, long frame, InputPermit permit, RentzTablePresentation.FollowUp action) {
        Runnable move = switch (action) {
            case PASS -> () -> command(permit, () -> new GameSession.Command(GameSession.Action.PASS, 0, null, null, false));
            case DELEGATE -> controller::resumeHumanTurn;
            case BOT -> controller::resume;
            default -> throw new IllegalArgumentException("Expected an automatic table action");
        };
        traceTurn("schedule-request", frame);
        TurnPacing.afterVisibleFrame(true, preview.remaining(SystemClock.uptimeMillis()) > 0,
                callback -> afterFirstFrame(panel, frame, callback),
                () -> gameFrame(frame) && !controller.isBusy(),
                (callback, delay) -> {
                    traceTurn("delay-scheduled-" + delay, frame);
                    display.postDelayed(() -> {
                        traceTurn("delay-fired", frame);
                        callback.run();
                    }, delay);
                },
                () -> {
                    traceTurn("automatic-action-start", frame);
                    move.run();
                    traceTurn("automatic-action-return", frame);
                });
    }

    private void stopAutoPlay() {
        autoPlay = false;
        controller.cancelHumanAutomation();
    }
    private void afterFirstFrame(View panel, long frame, Runnable action) {
        var observer = panel.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                (observer.isAlive() ? observer : panel.getViewTreeObserver()).removeOnPreDrawListener(this);
                traceTurn("first-frame", frame);
                if (gameFrame(frame)) action.run();
                return true;
            }
        });
    }
    private void finishArrivalAfterDeadline(long frame) {
        display.postDelayed(() -> {
            if (gameFrame(frame)) redraw();
        }, preview.remaining(SystemClock.uptimeMillis()));
    }
    private boolean gameFrame(long frame) { return active && generation == frame && screen.equals("GAME"); }
    private void traceTurn(String stage, long frame) {
        if (!BuildConfig.DEBUG) return;
        var current = controller == null ? null : controller.session();
        var view = current == null ? null : current.view();
        TurnTrace.record(stage + " frame=" + frame + " current=" + gameFrame(frame)
                + " controllerBusy=" + (controller != null && controller.isBusy())
                + " phase=" + (view == null ? "none" : view.phase())
                + " turn=" + (view == null ? -1 : view.turn()));
    }
    private void animateCollection(RentzTablePanel panel, long frame) {
        Runnable refresh = () -> {
            if (!gameFrame(frame)) return;
            traceTurn("collection-cleared", frame);
            redraw();
        };
        long attachedAt = SystemClock.uptimeMillis();
        long remaining = preview.remaining(attachedAt);
        long deadline = attachedAt + remaining;
        preview.collection(attachedAt).ifPresent(target -> panel.collect(target, deadline, () -> display.post(refresh)));
        panel.clearCollectionBeforeDraw(deadline, refresh);
        Message expiry = Message.obtain(display, () -> {
            if (gameFrame(frame)) panel.finishCollection(refresh);
        });
        expiry.setAsynchronous(true);
        display.sendMessageAtTime(expiry, deadline);
    }
    private void choose(InputPermit permit, long frame, boolean blind) {
        if (!gameFrame(frame) || controller.isBusy()) return;
        var session = controller.session(); var state = session.view(); var copy = copy();
        var available = Arrays.stream(Contract.values()).filter(state.available()::contains).collect(immutable());
        picker.show(copy, state, session.difficulty(), available, blind, () -> gameFrame(frame),
                contract -> command(permit, () -> new GameSession.Command(GameSession.Action.CHOOSE, 0, null, contract, blind)));
    }
    private void command(InputPermit permit, Supplier<GameSession.Command> command) {
        var session = controller.session();
        if (!active || !screen.equals("GAME") || session == null
                || !permit.consume(session.save().commands().size(), generation, controller.isBusy())) return;
        try {
            preview.display(session.view(), SystemClock.uptimeMillis());
            var move = command.get();
            var origin = move.action() == GameSession.Action.PASS ? GameSession.Origin.AUTOMATIC : GameSession.Origin.MANUAL;
            if (controller.apply(move.from(origin))) redraw();
        } catch (Exception error) { showFailure(error); }
    }
    private void openHistory() { historyReturn = screen.equals("GAME") ? "GAME" : "MENU"; route("HISTORY"); }
    private void openLiveScoreboard() {
        var session = controller.session();
        if (session == null) return;
        var copy = copy();
        var state = session.view();
        var names = session.displayNames(copy.humanName(profile.preferredName()));
        var content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8), dp(4), dp(8), 0);
        var summary = new TextView(this);
        summary.setText(copy.currentScores(state.handNumber()));
        summary.setTextSize(14);
        summary.setTextColor(0xff65746b);
        summary.setPadding(dp(8), dp(4), dp(8), dp(8));
        content.addView(summary, new LinearLayout.LayoutParams(-1, -2));
        var table = new ScrollView(this);
        table.setFillViewport(false);
        table.addView(new ScoreTableView(this, RentzScoreContent.liveContent(state.totals(), names, copy)));
        content.addView(table, new LinearLayout.LayoutParams(-1,
                Math.min(dp(420), Math.max(dp(160), getResources().getDisplayMetrics().heightPixels / 2))));
        var builder = new AlertDialog.Builder(this).setTitle(copy.scoreSheet()).setView(content)
                .setPositiveButton(copy.close(), null);
        if (!session.history().isEmpty()) builder.setNeutralButton(copy.history(), null);
        var dialog = builder.create();
        dialog.show();
        if (!session.history().isEmpty()) dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(ignored -> {
            dialog.dismiss();
            openHistory();
        });
    }
    private void openRankings() {
        var copy = copy();
        var entries = rankings.entries();
        var content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8), dp(4), dp(8), 0);
        if (entries.isEmpty()) {
            var empty = new TextView(this);
            empty.setText(copy.text("Complete a match to add local results.", "Încheie o partidă pentru a adăuga rezultate locale."));
            empty.setTextSize(14);
            empty.setTextColor(0xff65746b);
            empty.setPadding(dp(16), dp(16), dp(16), dp(16));
            content.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        } else {
            var scroll = new ScrollView(this);
            scroll.setFillViewport(false);
            scroll.addView(new ScoreTableView(this, RentzRankingsContent.table(entries, copy)));
            content.addView(scroll, new LinearLayout.LayoutParams(-1,
                    Math.min(dp(520), Math.max(dp(180), getResources().getDisplayMetrics().heightPixels * 2 / 3))));
        }
        new AlertDialog.Builder(this).setTitle(copy.highestScores()).setView(content)
                .setPositiveButton(copy.close(), null).show();
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void history(long frame) {
        if (historyDialog != null && historyDialog.isShowing()) return;
        historyDialog = RentzHistoryView.show(this, controller.session(), copy(), profile.preferredName(), () -> {
            historyDialog = null;
            if (active && generation == frame && screen.equals("HISTORY")) route(historyReturn);
        });
    }
    private void showFailure(Exception error) {
        android.util.Log.e("RentzLab", "UI action failed; checkpoint retained", error);
        stopAutoPlay();
        screen = "MENU";
        pendingProblem = active ? null : error;
        if (active) {
            redraw();
            new AlertDialog.Builder(this).setMessage(copy().text("The action could not be completed. Saved data was kept.", "Acțiunea nu a putut fi încheiată. Datele salvate au fost păstrate."))
                    .setPositiveButton(copy().close(), null).show();
        }
    }
    private void publish() {
        if (BuildConfig.DEBUG) try { controller.publish(screen, autoPlay); }
        catch (Exception error) { android.util.Log.e("RentzLab", "Debug projection failed", error); }
    }
    private void back() { if (!controller.isBusy()) route(screen.equals("TRAINING") ? "ACHIEVEMENTS" : "MENU"); }
    private void dismissAchievementPopup() {
        if (achievementPopup != null && achievementPopup.getParent() instanceof android.view.ViewGroup parent) {
            parent.removeView(achievementPopup);
        }
        achievementPopup = null;
    }
    @Override public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (Build.VERSION.SDK_INT < 33 && keyCode == android.view.KeyEvent.KEYCODE_BACK && !event.isCanceled()) {
            back(); return true;
        }
        return super.onKeyUp(keyCode, event);
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (screen.equals("GAME")) redraw();
    }
    @Override protected void onResume() {
        super.onResume(); active = true;
        try {
            controller.activate();
            var session = controller.session();
            if (screen.equals("GAME") && session != null) preparePreview();
            redraw();
            if (pendingProblem != null) showFailure(pendingProblem);
        } catch (Exception error) { showFailure(error); }
    }
    @Override protected void onPause() {
        active = false; generation++; display.removeCallbacksAndMessages(null);
        achievementScreen.dismissFilters();
        dismissAchievementPopup();
        stopAutoPlay();
        picker.dismiss();
        if (historyDialog != null) { historyDialog.setOnDismissListener(null); historyDialog.dismiss(); historyDialog = null; }
        if (profileDialog != null) { profileDialog.setOnDismissListener(null); profileDialog.dismiss(); profileDialog = null; }
        controller.deactivate(); super.onPause();
    }
    @Override protected void onSaveInstanceState(Bundle saved) {
        saved.putString("route", screen); saved.putString("historyReturn", historyReturn);
        var achievementState = new Bundle();
        achievements.save(achievementState);
        saved.putBundle("gameplayAchievements", achievementState);
        var trainingState = new Bundle();
        training.save(trainingState);
        saved.putBundle("trainingAchievements", trainingState);
        saved.putInt("players", setup.players()); saved.putString("difficulty", setup.difficulty().name()); super.onSaveInstanceState(saved);
    }
    @Override protected void onDestroy() { unregisterBack.run(); picker.close(); controller.close(); super.onDestroy(); }
}
