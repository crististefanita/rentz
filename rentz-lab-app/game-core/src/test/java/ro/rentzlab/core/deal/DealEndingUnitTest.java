package ro.rentzlab.core.deal;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ro.rentzlab.core.RentzMatch.DealEnding;
import ro.rentzlab.testing.RentzUnitLayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RentzUnitLayer
class DealEndingUnitTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("journalVersions")
    void restoresTheRecordedEndingAndWritesItsCanonicalVersion(String version, DealEnding ending, String canonical) {
        var restored = DealEnding.fromJournal(version);

        assertSame(ending, restored);
        assertEquals(canonical, restored.journalVersion());
    }

    private static Stream<Arguments> journalVersions() {
        return Stream.of(
                Arguments.of("RENTZ_RULES_V1", DealEnding.LEGACY, "RENTZ_RULES_V2"),
                Arguments.of("RENTZ_RULES_V2", DealEnding.LEGACY, "RENTZ_RULES_V2"),
                Arguments.of("RENTZ_RULES_V3", DealEnding.SCORING_CARDS, "RENTZ_RULES_V3"),
                Arguments.of("RENTZ_RULES_V4", DealEnding.UNIQUE_LAST, "RENTZ_RULES_V4"));
    }

    @Test
    void rejectsAnUnknownVersionBeforeRestoringAHand() {
        var rejection = assertThrows(IllegalArgumentException.class,
                () -> DealEnding.fromJournal("RENTZ_RULES_V5"));

        assertEquals("Saved rules identity", rejection.getMessage());
    }
}
