package atf.rentz.distribution;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class ReleaseCatalogCandidateVersionTest {
    @Test void acceptsTheNextPatchNewMinorCandidatesAndTheNextMajorBoundary() {
        assertAll(
                () -> assertTrue(ReleaseCatalog.isCandidateVersionStep("0.3.0", "0.3.1")),
                () -> assertTrue(ReleaseCatalog.isCandidateVersionStep("0.3.0", "0.4.0")),
                () -> assertTrue(ReleaseCatalog.isCandidateVersionStep("0.3.0", "0.5.0")),
                () -> assertTrue(ReleaseCatalog.isCandidateVersionStep("1.2.8", "1.3.0")),
                () -> assertTrue(ReleaseCatalog.isCandidateVersionStep("0.9.7", "1.0.0")),
                () -> assertTrue(ReleaseCatalog.isCandidateVersionStep("1.8.4", "2.0.0")));
    }

    @Test void rejectsSkippedPatchesSkippedMajorsAndNonForwardCandidates() {
        assertAll(
                () -> assertFalse(ReleaseCatalog.isCandidateVersionStep("0.3.0", "0.3.2")),
                () -> assertFalse(ReleaseCatalog.isCandidateVersionStep("1.2.0", "1.4.1")),
                () -> assertFalse(ReleaseCatalog.isCandidateVersionStep("1.2.0", "3.0.0")),
                () -> assertFalse(ReleaseCatalog.isCandidateVersionStep("1.2.0", "1.2.0")),
                () -> assertFalse(ReleaseCatalog.isCandidateVersionStep("1.2.0", "1.1.0")),
                () -> assertFalse(ReleaseCatalog.isCandidateVersionStep("invalid", "1.0.0")));
    }
}
