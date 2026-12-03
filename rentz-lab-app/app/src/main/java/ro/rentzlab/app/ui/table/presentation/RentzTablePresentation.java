package ro.rentzlab.app.ui.table.presentation;

import ro.rentzlab.app.GameSession;
import ro.rentzlab.core.RentzMatch.Phase;

/** The table frame for one confirmed observation, before creating Android views. */
public record RentzTablePresentation(Phase phase, Turn turn, Transition transition, boolean autoPlayRequested,
        boolean busy, boolean settlementAvailable, boolean reviewRequested) {
    public enum Turn { IDLE, HUMAN, FORCED_PASS, BOT }
    public enum Transition { NONE, ARRIVAL, COLLECTION }
    public enum FollowUp { NONE, ARRIVAL, COLLECTION, PASS, DELEGATE, BOT }

    public static boolean playable(Phase phase) {
        return phase == Phase.CHOOSE || phase == Phase.PLAY;
    }

    public static Turn turn(GameSession session) {
        if (session.hasForcedHumanPass()) return Turn.FORCED_PASS;
        if (session.hasPendingHumanDecision()) return Turn.HUMAN;
        return session.hasPendingBotTurn() ? Turn.BOT : Turn.IDLE;
    }

    public boolean autoPlay() { return autoPlayRequested && playable(phase); }
    public boolean holding() { return transition != Transition.NONE; }

    public boolean reviewTable() { return settlementAvailable && reviewRequested; }
    public boolean showSettlement() { return settlementAvailable && !holding() && !reviewTable(); }
    public boolean nextHandAvailable() { return phase == Phase.DEAL_END; }

    public boolean optionsEnabled() {
        return transition != Transition.ARRIVAL && (autoPlay() || !automaticTurn() && !busy);
    }

    public boolean toggleEnabled() {
        return transition != Transition.ARRIVAL && !automaticTurn() && !busy;
    }

    public boolean inputPaused() { return automaticTurn() || busy || holding(); }

    public FollowUp followUp() {
        if (transition == Transition.ARRIVAL) return FollowUp.ARRIVAL;
        if (transition == Transition.COLLECTION) return FollowUp.COLLECTION;
        return busy ? FollowUp.NONE : automaticAction();
    }

    private boolean automaticTurn() { return automaticAction() != FollowUp.NONE; }

    private FollowUp automaticAction() {
        return switch (turn) {
            case FORCED_PASS -> FollowUp.PASS;
            case BOT -> FollowUp.BOT;
            case HUMAN -> autoPlay() ? FollowUp.DELEGATE : FollowUp.NONE;
            case IDLE -> FollowUp.NONE;
        };
    }
}
