package atf.rentz.governance.documentation;

import atf.governance.documentation.DocumentationGovernance.Rule;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.rentz.governance.source.GovernanceProject.locateProjectRoot;

/** Runs the shared prose rule over the active Rentz documentation inventory. */
@AtfComponentTest
public class DocumentationProseGovernanceTest {
    @Test
    void ownerReadmesKeepRapidScanProseWithinTheDocumentedLimit() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new ArrayList<>();
        for (Path document : DocumentationGovernanceSupport.governedMarkdown(root)) {
            validate(document, root, violations);
        }
        DocumentationGovernanceSupport.assertNoViolations("README prose density governance", violations);
    }

    static void validate(Path path, Path root, List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations, Rule.PROSE);
    }
}
