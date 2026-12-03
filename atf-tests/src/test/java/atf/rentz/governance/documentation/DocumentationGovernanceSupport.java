package atf.rentz.governance.documentation;

import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.documentation.links.DocumentationLocalLinks;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shared discovery and diagnostic vocabulary for documentation governance tests. */
public final class DocumentationGovernanceSupport {
    private static final DocumentationProfile ROOT_PROFILE = profile("en", List.of("At a glance", "Pe scurt"));
    private static final DocumentationProfile MODULE_PROFILE = profile("ro", List.of("Pe scurt"));

    private DocumentationGovernanceSupport() {
    }

    public record Violation(String code, Path file, int line, String finding,
                     String rule, String fix) {
        @Override
        public String toString() {
            return "\n[" + code + "] " + file + ":" + line
                    + "\n  found: " + finding
                    + "\n  rule: " + rule
                    + "\n  fix: " + fix;
        }
    }

    public static Violation violation(String code, Path root, Path file, int line,
                               String finding, String rule, String fix) {
        Path relative = root.toAbsolutePath().normalize()
                .relativize(file.toAbsolutePath().normalize());
        return new Violation(code, relative, line, finding, rule, fix);
    }

    public static void assertNoViolations(String area, List<Violation> violations) {
        assertTrue(violations.isEmpty(), () -> {
            String details = violations.stream().map(Violation::toString).reduce("", String::concat);
            return area + " failed with " + violations.size()
                    + " actionable violation(s)." + details;
        });
    }

    public static void validateShared(Path path, Path root, List<Violation> violations, DocumentationGovernance.Rule rule) {
        String relative = root.toAbsolutePath().normalize().relativize(path.toAbsolutePath().normalize()).toString().replace('\\','/');
        var profile = relative.equals("README.md") || relative.equals("lib/README.md") || relative.equals("lib/README.Governance.md")
                || relative.equals("docs/governance/Shared_Governance.md") ? ROOT_PROFILE : MODULE_PROFILE;
        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException error) {
            violations.add(violation("DOC-READ", root, path, 1, "README could not be read: " + error.getMessage(),
                    "every owner README must be readable by the governance scan",
                    "fix the file encoding or filesystem access before changing content"));
            return;
        }
        var findings = new ArrayList<atf.governance.documentation.DocumentationGovernanceSupport.Violation>();
        if (rule == DocumentationGovernance.Rule.LINKS) {
            DocumentationLocalLinks.validate(path, root, lines, DocumentationLocalLinks.Profile.references(), findings);
        } else {
            findings.addAll(DocumentationGovernance.validate(root, path, lines, profile, rule));
        }
        for (var finding : findings) {
            violations.add(new Violation(finding.code(), finding.file(), finding.line(),
                    finding.finding(), finding.rule(), finding.fix()));
        }
    }

    private static DocumentationProfile profile(String language, List<String> headings) {
        return new DocumentationProfile(language, headings, true, true,
                DocumentationProfile.LegendStyle.COMPOSITE, DocumentationProfile.EdgeLabelPolicy.ALL);
    }

    static boolean isReadme(Path path) {
        return Files.isRegularFile(path) && path.getFileName().toString().equalsIgnoreCase("README.md");
    }

    public static List<Path> governedMarkdown(Path root) throws IOException {
        var scope = scope(root);
        try (var files = Files.find(scope.project(), Integer.MAX_VALUE,
                (file, attributes) -> attributes.isRegularFile() && scope.includes(file))) {
            var documents = files.sorted().toList();
            if (documents.isEmpty()) throw new IOException("DOC-INVENTORY: no active Markdown documents");
            return documents;
        }
    }

    public static boolean isGovernedMarkdown(Path root, Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        return Files.isRegularFile(normalized, java.nio.file.LinkOption.NOFOLLOW_LINKS) && scope(root).includes(normalized);
    }

    private static Scope scope(Path root) {
        Path project = root.toAbsolutePath().normalize();
        try {
            var mapper = new ObjectMapper();
            var layout = mapper.readTree(project.resolve("config/java-source-layout.json").toFile());
            var policy = mapper.readTree(project.resolve("config/documentation-policy.json").toFile());
            var exclusions = new ArrayList<String>();
            layout.required("excludedTrees").forEach(value -> exclusions.add(value.asText()));
            var history = new ArrayList<String>();
            policy.required("historical").forEach(value -> history.add(value.required("path").asText()));
            return new Scope(project, List.copyOf(exclusions), List.copyOf(history));
        } catch (IOException missing) {
            throw new IllegalStateException("DOC-INVENTORY: declared scope is unreadable", missing);
        }
    }

    private record Scope(Path project, List<String> exclusions, List<String> history) {
        boolean includes(Path file) {
            if (!file.startsWith(project)) return false;
            String relative = project.relativize(file).toString().replace('\\', '/');
            if (isImmutableReleaseSnapshot(relative) || history.contains(relative)) return false;
            if (exclusions.stream().anyMatch(tree -> relative.equals(tree) || relative.startsWith(tree + "/"))) return false;
            return file.getFileName().toString().equalsIgnoreCase("README.md")
                    || relative.startsWith("lib/README.") && relative.endsWith(".md")
                    || relative.startsWith("docs/") && relative.endsWith(".md");
        }
    }

    static boolean isImmutableReleaseSnapshot(String relative) {
        return relative.replace('\\', '/').matches("release/[0-9]+\\.[0-9]+\\.[0-9]+/.+");
    }
}
