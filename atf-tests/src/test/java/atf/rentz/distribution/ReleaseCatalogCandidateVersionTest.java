package atf.rentz.distribution;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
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

    @Test void retainedPairStartsWithCurrentAndKeepsCandidateSeparate() throws Exception {
        var json = new ObjectMapper();
        var catalog = json.readTree("""
                {"schemaVersion":1,"versions":["0.36.10","0.36.9"],"candidate":{"version":"0.36.11","versionCode":51}}
                """);
        assertEquals(List.of("0.36.10", "0.36.9"), ReleaseCatalog.retainedVersions(catalog, "0.36.10"));
        for (String invalid : List.of("[]", "[\"0.36.9\",\"0.36.10\"]", "[\"0.36.10\",\"0.36.10\"]",
                "[\"0.36.10\",\"0.36.8\"]", "[\"0.36.10\",\"0.36.9\",\"0.36.8\"]")) {
            var changed = json.createObjectNode().put("schemaVersion", 1);
            changed.set("versions", json.readTree(invalid));
            assertThrows(IOException.class, () -> ReleaseCatalog.retainedVersions(changed, "0.36.10"), invalid);
        }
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
