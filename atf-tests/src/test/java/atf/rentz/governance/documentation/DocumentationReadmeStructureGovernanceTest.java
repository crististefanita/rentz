package atf.rentz.governance.documentation;

import atf.governance.documentation.DocumentationGovernance.Rule;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.rentz.governance.source.GovernanceProject.locateProjectRoot;

@AtfComponentTest
public class DocumentationReadmeStructureGovernanceTest {
    @Test
    void ownerReadmesKeepAReadableStableShape() throws Exception {
        var root = locateProjectRoot();
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        for (Path document : DocumentationGovernanceSupport.governedMarkdown(root)) {
            if (!DocumentationGovernanceSupport.isReadme(document)) continue;
            validate(document, root, violations);
        }
        DocumentationGovernanceSupport.assertNoViolations("README structure", violations);
    }

    static void validate(Path path, Path root, List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations, Rule.STRUCTURE);
    }
}
