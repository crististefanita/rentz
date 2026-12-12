package ro.rentzlab.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import ro.rentzlab.testing.RentzUnitLayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ro.rentzlab.ai.PolicySettings.Objective.HAND_MARGIN;
import static ro.rentzlab.ai.PolicySettings.Tactic.LEGACY;

@RentzUnitLayer
class PolicySettingsUnitTest {
    @ParameterizedTest
    @CsvSource({"1, 1, 0.0, 0.0", "128, 1000000, 1.0, 100.0"})
    void acceptsInclusiveBudgetAndWeightLimits(int worlds, int transitions, double risk, double weight) {
        var settings = new PolicySettings(worlds, risk, weight, weight, weight, HAND_MARGIN, LEGACY, transitions);

        assertEquals(worlds, settings.worlds());
        assertEquals(transitions, settings.maxTransitions());
        assertEquals(risk, settings.riskWeight());
        assertEquals(weight, settings.ownChainWeight());
        assertEquals(weight, settings.releaseWeight());
        assertEquals(weight, settings.skipThreatWeight());
    }

    @ParameterizedTest
    @CsvSource({"0, 65536", "129, 65536", "8, 0", "8, 1000001"})
    void rejectsBudgetsOutsideTheAllowedRange(int worlds, int transitions) {
        assertThrows(IllegalArgumentException.class,
                () -> new PolicySettings(worlds, 0, 0, 0, 0, HAND_MARGIN, LEGACY, transitions));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -0.01, 1.01})
    void rejectsInvalidRiskWeights(double risk) {
        assertThrows(IllegalArgumentException.class, () -> new PolicySettings(8, risk, 3.0, 0.3, 2.0));
    }

    @ParameterizedTest
    @CsvSource({
            "-0.01, 0.3, 2.0", "100.01, 0.3, 2.0",
            "3.0, NaN, 2.0", "3.0, 100.01, 2.0",
            "3.0, 0.3, -0.01", "3.0, 0.3, Infinity"
    })
    void rejectsEachInvalidTacticalWeight(double ownChain, double release, double skipThreat) {
        assertThrows(IllegalArgumentException.class,
                () -> new PolicySettings(8, 0.05, ownChain, release, skipThreat));
    }

    @Test
    void requiresAnObjective() {
        assertThrows(IllegalArgumentException.class,
                () -> new PolicySettings(8, 0.05, 3.0, 0.3, 2.0, null, LEGACY, 65536));
    }

    @Test
    void requiresATactic() {
        assertThrows(IllegalArgumentException.class,
                () -> new PolicySettings(8, 0.05, 3.0, 0.3, 2.0, HAND_MARGIN, null, 65536));
    }
}
