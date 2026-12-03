package atf.rentz.governance.documentation;

import atf.governance.documentation.DocumentationGovernance.Rule;
import atf.testkit.AtfComponentTest;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.rentz.governance.source.GovernanceProject.locateProjectRoot;

/** Keeps project documentation relocatable and free of machine-specific paths. */
@AtfComponentTest
public class DynamicPathDocumentationArchitectureTest {
    @Test
    void markdownAndReadmesDoNotPublishMachineSpecificAbsolutePaths() throws Exception {
        check(Rule.PATHS);
    }

    @Test
    void markdownAndReadmesDoNotPublishConcreteGeneratedReportNames() throws Exception {
        check(Rule.ARTIFACT_NAMES);
    }

    private static void check(Rule rule) throws Exception {
        var root = locateProjectRoot();
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        for (Path document : DocumentationGovernanceSupport.governedMarkdown(root)) {
            DocumentationGovernanceSupport.validateShared(document, root, violations, rule);
        }
        DocumentationGovernanceSupport.assertNoViolations("documentation " + rule, violations);
    }

    static void validatePaths(Path path, Path root, List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations, Rule.PATHS);
    }

    static void validateGeneratedReportNames(Path path, Path root,
                                             List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations, Rule.ARTIFACT_NAMES);
    }
}
