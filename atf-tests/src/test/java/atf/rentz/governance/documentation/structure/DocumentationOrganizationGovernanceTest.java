package atf.rentz.governance.documentation.structure;

import atf.rentz.RentzRulePublication;
import atf.rentz.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.ComponentAuditExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;

import static atf.rentz.governance.documentation.DocumentationGovernanceSupport.violation;
import static atf.rentz.governance.source.GovernanceProject.locateProjectRoot;
import static atf.testkit.assertions.AuditedAssertions.assertEquals;

@AtfComponentTest
public class DocumentationOrganizationGovernanceTest {
    private static final int MAX_ENTRIES = 8;
    private static final String INDEX = "README.md";

    @RegisterExtension static final ComponentAuditExtension AUDIT = RentzRulePublication.scoped(
            DocumentationOrganizationGovernanceTest.class, "documentation-organization.html",
            "Indexed documentation groups and the eight-entry navigation limit");

    @Test void activeDocumentationHasSmallIndexedGroups() throws Exception {
        assertEquals(List.of(), inspect(locateProjectRoot()),
                "Every Rentz guide group has its own index and at most eight navigation entries");
    }

    @Test void ninthEntryAndMissingIndexRequireAResponsibilitySplit(@TempDir Path root) throws IOException {
        Path docs = Files.createDirectories(root.resolve("docs/rentz"));
        Files.writeString(docs.resolve(INDEX), "# Documentation\n");
        for (int ordinal = 1; ordinal <= 7; ordinal++) {
            Files.writeString(docs.resolve("Guide" + ordinal + ".md"), "# Guide\n");
        }
        Files.writeString(docs.resolve("table.svg"), "<svg/>\n");
        assertEquals(List.of(), inspect(root), "An image does not count as a documentation entry");

        Path game = Files.createDirectory(docs.resolve("game"));
        Files.writeString(game.resolve("Rules.md"), "# Rules\n");
        assertEquals(List.of("DOC-DIRECTORY-SIZE", "DOC-DIRECTORY-INDEX"),
                inspect(root).stream().map(Violation::code).toList(),
                "The index, seven guides and the documented game subgroup exceed the same parent limit");

        Files.move(docs.resolve("Guide7.md"), game.resolve("Guide7.md"));
        Files.writeString(game.resolve(INDEX), "# Game\n");
        assertEquals(List.of(), inspect(root), "Moving the guide under its indexed owner repairs both findings");
    }

    private static List<Violation> inspect(Path root) throws IOException {
        Path docs = root.resolve("docs/rentz");
        var groups = new TreeMap<Path, Set<String>>();
        groups.put(docs, new TreeSet<>());
        try (var files = Files.find(docs, Integer.MAX_VALUE,
                (file, attributes) -> attributes.isRegularFile() && file.getFileName().toString().endsWith(".md"))) {
            for (Path document : files.toList()) {
                for (Path entry = document; !entry.equals(docs); entry = entry.getParent()) {
                    groups.computeIfAbsent(entry.getParent(), unused -> new TreeSet<>()).add(entry.getFileName().toString());
                }
            }
        }
        var findings = new ArrayList<Violation>();
        for (var group : groups.entrySet()) {
            Path index = group.getKey().resolve(INDEX);
            Set<String> entries = group.getValue();
            if (!entries.contains(INDEX)) {
                findings.add(violation("DOC-DIRECTORY-INDEX", root, index, 1, "Missing " + INDEX,
                        "Every documentation group has its own index", "Add links to the group and its parent"));
            }
            if (entries.size() > MAX_ENTRIES) {
                findings.add(violation("DOC-DIRECTORY-SIZE", root, index, 1, entries.size() + " entries: " + entries,
                        "At most eight immediate Markdown files and documented subgroups, including the index",
                        "Split by responsibility and rebase local links"));
            }
        }
        return List.copyOf(findings);
    }
}
