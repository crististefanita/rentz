package ro.rentzlab.app.ui.table;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import ro.cardtable.browser.RentzPage;
import ro.cardtable.testing.SurfaceContinuity;
import ro.cardtable.testing.SurfaceObservation;
import ro.cardtable.testing.SurfaceObservation.Bounds;
import ro.cardtable.ui.table.TableGeometry;
import ro.cardtable.ui.table.TableSizing;
import ro.cardtable.ui.table.TableViewportPolicy;
import ro.rentzlab.core.Contract;

/** Exercises both layout adapters with the same measured inputs and Whist test-fixture oracle. */
public final class RentzSeatContinuityTest {
    private record Window(int width, int height, int viewport, int seatHeight, float fontScale) { }

    private record Frame(String name, int handCards, boolean sequence, int footer) { }

    private static final List<Window> WINDOWS = List.of(
            new Window(280, 344, 568, 54, 1),
            new Window(360, 440, 740, 66, 1.5f),
            new Window(600, 720, 1140, 76, 2));

    private RentzSeatContinuityTest() { }

    public static void main(String[] args) {
        RentzPage.initialize(0, 31);
        int traces = 0;
        int rejected = 0;
        for (int players = 3; players <= 6; players++) {
            for (Window window : WINDOWS) {
                for (Contract contract : List.of(Contract.RENTZ, Contract.TRICKS)) {
                    var terminal = contract == Contract.RENTZ
                            ? new Frame("rentz-arrival", 0, true, choiceRow())
                            : new Frame("trick-collection", 0, false, 0);
                    var choosing = new Frame("choosing", 0, false, 0);
                    var ai = new Frame("ai-turn", 8, contract == Contract.RENTZ, 0);
                    var human = new Frame("human-turn", 7, contract == Contract.RENTZ, 0);
                    String context = contract + "/" + players + "/" + window;
                    rejected += checkTrace("Android " + context, players,
                            List.of(nativeFrame(window, players, choosing), nativeFrame(window, players, ai),
                                    nativeFrame(window, players, human), nativeFrame(window, players, terminal)));
                    rejected += checkTrace("Web " + context, players,
                            List.of(browserFrame(window, players, contract, choosing), browserFrame(window, players, contract, ai),
                                    browserFrame(window, players, contract, human), browserFrame(window, players, contract, terminal)));
                    traces += 2;
                }
            }
        }
        System.out.printf("PASS: %d paired-adapter traces; %d deliberate drift or missing-seat rejections%n",
                traces, rejected);
    }

    private static int choiceRow() {
        return RentzCardSpace.CHOICE_HEIGHT_DP + RentzCardSpace.CHOICE_MARGIN_DP;
    }

    private static SurfaceObservation nativeFrame(Window window, int players, Frame frame) {
        var policy = new TableViewportPolicy(window.viewport(), window.fontScale());
        var profile = RentzCardSpace.profile(players, window.width(), window.fontScale(), policy);
        var trick = profile.playedCards();
        int gap = policy.regionGapDp();
        int minimum = RentzCardSpace.boardMinimumHeight(players, window.seatHeight(), gap,
                2 * choiceRow(), RentzCardSpace.minimumTrickHeightPx(1, trick.rows()), frame.footer());
        var plan = RentzCardSpace.plan(window.width(), Math.max(window.height(), minimum), players,
                TableSizing.seatWidthDp(window.width(), policy.isCompact()), window.seatHeight(), gap,
                Math.max(2 * choiceRow(), RentzCardSpace.trickHeightPx(1, trick)), profile.handClearance());
        var regions = new LinkedHashMap<String, Bounds>();
        for (int seat = 0; seat < plan.seats().size(); seat++) {
            TableGeometry.Rect rect = plan.seats().get(seat);
            regions.put(seatId(seat), layoutBounds(rect.left(), rect.top(), rect.right(), rect.bottom()));
        }
        return new SurfaceObservation(regions);
    }

    private static SurfaceObservation browserFrame(Window window, int players, Contract contract, Frame frame) {
        // The layout transport serializes URLSearchParams, so every submitted value is a string.
        var input = new JSONObject(Map.of(
                "players", Integer.toString(players), "mode", contract.name(),
                "rentzSequence", Boolean.toString(frame.sequence()), "width", Integer.toString(window.width()),
                "handWidth", Integer.toString(window.width()), "height", Integer.toString(window.height()),
                "viewport", Integer.toString(window.viewport()), "fontScale", Float.toString(window.fontScale()),
                "seatHeight", Integer.toString(window.seatHeight()), "cards", Integer.toString(frame.handCards())));
        var response = new JSONObject(RentzPage.commandLocal("/api/layout", input.toString(), null, null, null, null));
        if (response.has("status")) throw new AssertionError(frame.name() + " browser layout: " + response);
        var seats = response.getJSONObject("result").getJSONObject("board").getJSONArray("seats");
        var regions = new LinkedHashMap<String, Bounds>();
        for (int seat = 0; seat < seats.length(); seat++) {
            var rect = seats.getJSONObject(seat);
            regions.put(seatId(seat), layoutBounds(rect.getInt("left"), rect.getInt("top"),
                    rect.getInt("right"), rect.getInt("bottom")));
        }
        return new SurfaceObservation(regions);
    }

    private static Bounds layoutBounds(int left, int top, int right, int bottom) {
        return new Bounds(left, top, right - left, bottom - top);
    }

    private static int checkTrace(String context, int players, List<SurfaceObservation> trace) {
        var baseline = trace.get(0);
        if (baseline.regions().size() != players) throw new AssertionError(context + ": incorrect seat population");
        for (int frame = 1; frame < trace.size(); frame++) {
            try {
                SurfaceContinuity.verify(baseline, trace.get(frame), 0);
            } catch (AssertionError failure) {
                throw new AssertionError(context + ", frame " + frame + ": " + failure.getMessage(), failure);
            }
        }
        var last = trace.get(trace.size() - 1);
        for (var entry : last.regions().entrySet()) {
            var drift = new LinkedHashMap<>(last.regions());
            var rectangle = entry.getValue();
            drift.put(entry.getKey(), new Bounds(rectangle.left(), rectangle.top() + 1,
                    rectangle.width(), rectangle.height()));
            verifyRejection(baseline, drift, "REGION_DRIFT: " + entry.getKey());
        }
        var missing = new LinkedHashMap<>(last.regions());
        missing.remove(seatId(players - 1));
        verifyRejection(baseline, missing, "REGION_IDENTITY_OR_ORDER");
        return players + 1;
    }

    private static void verifyRejection(SurfaceObservation baseline, Map<String, Bounds> actual, String diagnostic) {
        try {
            SurfaceContinuity.verify(baseline, new SurfaceObservation(actual), 0);
        } catch (AssertionError failure) {
            if (failure.getMessage().contains(diagnostic)) return;
            throw new AssertionError("Unexpected continuity diagnostic: " + failure.getMessage(), failure);
        }
        throw new AssertionError("Expected continuity rejection: " + diagnostic);
    }

    private static String seatId(int seat) {
        return "seat-" + seat;
    }
}
