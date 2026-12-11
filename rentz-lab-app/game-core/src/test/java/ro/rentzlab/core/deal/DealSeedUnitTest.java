package ro.rentzlab.core.deal;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RentzUnitLayer
final class DealSeedUnitTest {
    @Test
    void indexesDistinctGeneratorStatesAndPreservesOriginalReplayLabels() {
        var result = DealSeed.requireDistinct(List.of(-1L, 0L, 281_474_976_710_663L));
        assertEquals(Map.of(281_474_976_710_655L, -1L, 0L, 0L, 7L, 281_474_976_710_663L), result);
        assertEquals(Map.of(), DealSeed.requireDistinct(List.of()));
    }

    @ParameterizedTest
    @CsvSource({"7, 7", "7, 281474976710663", "-1, 281474976710655"})
    void rejectsRepeatedGeneratorStatesEvenWithDifferentLabels(long first, long second) {
        assertThrows(IllegalArgumentException.class, () -> DealSeed.requireDistinct(List.of(first, second)));
    }

    @Test
    void refusesAnAbsentSeedInABatch() {
        assertThrows(IllegalArgumentException.class, () -> DealSeed.requireDistinct(Arrays.asList(7L, null)));
    }
}
