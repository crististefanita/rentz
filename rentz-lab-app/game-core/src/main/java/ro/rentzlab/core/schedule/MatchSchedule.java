package ro.rentzlab.core.schedule;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import ro.rentzlab.core.Contract;

/** Every seat receives the same nonempty portfolio for the lifetime of a match. */
public record MatchSchedule(Set<Contract> contracts) {
    private static final MatchSchedule STANDARD = new MatchSchedule(EnumSet.of(Contract.TRICKS, Contract.QUEENS,
            Contract.DIAMONDS, Contract.KING_HEARTS, Contract.TOTALS, Contract.WHIST, Contract.TEN_CLUBS, Contract.RENTZ));

    public MatchSchedule {
        Objects.requireNonNull(contracts, "Contract portfolio");
        if (contracts.isEmpty()) throw new IllegalArgumentException("Select at least one contract");
        contracts = Collections.unmodifiableSet(EnumSet.copyOf(contracts));
    }

    public static MatchSchedule standard() { return STANDARD; }

    public int handsFor(int players) {
        if (players < 3 || players > 6) throw new IllegalArgumentException("Rentz requires 3 to 6 players");
        return players * contracts.size();
    }
}
