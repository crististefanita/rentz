package atf.rentz.governance.documentation.links;

import atf.governance.documentation.DocumentationGovernance.Rule;
import atf.rentz.governance.documentation.DocumentationGovernanceSupport;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.rentz.governance.source.GovernanceProject.locateProjectRoot;

@AtfComponentTest
public class DocumentationLinkGovernanceTest {
    @Test
    void governedMarkdownKeepsResolvableLocalDestinationsAndFragments() throws Exception {
        var root = locateProjectRoot();
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        for (Path document : DocumentationGovernanceSupport.governedMarkdown(root)) {
            validate(document, root, violations);
        }
        DocumentationGovernanceSupport.assertNoViolations("documentation links and fragments", violations);
    }

    public static void validate(Path path, Path root, List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations, Rule.LINKS);
    }
}
