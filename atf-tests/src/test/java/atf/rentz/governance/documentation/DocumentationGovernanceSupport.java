package atf.rentz.governance.documentation;

import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.readability.ReadabilityRules;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shared discovery and diagnostic vocabulary for documentation governance tests. */
public final class DocumentationGovernanceSupport {
    private static final DocumentationProfile GUIDE_PROFILE = profile("en", List.of("At a glance", "Pe scurt"));
    private static final Set<Path> RELEASE_COMMAND_GUIDES = Set.of(
            Path.of("rentz/delivery/ATF_Release.md"), Path.of("rentz/verification/ATF_Qualification.md"));
    private static final ReadabilityRules.Profile GOVERNANCE_COMMANDS = new ReadabilityRules.Profile(
            3, 100, 45, Set.of("bash", "sh", "shell", "zsh", "fish", "powershell", "pwsh", "ps1", "cmd", "bat", "batch"),
            Pattern.compile("^\\s*[^#\\s]"), 2, Pattern.compile("(?i)(?:more (?:details|commands)|mai multe detalii)"),
            "Governance guide overview");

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
            findings.addAll(DocumentationGovernance.validate(root, path, lines, GUIDE_PROFILE, rule));
        }
        for (var finding : findings) {
            violations.add(new Violation(finding.code(), finding.file(), finding.line(),
                    finding.finding(), finding.rule(), finding.fix()));
        }
        if (rule == DocumentationGovernance.Rule.DIAGRAM) {
            validateStateOrientations(path, root, lines, violations);
        }
        if (rule == DocumentationGovernance.Rule.STYLE && requiresCommandDisclosures(path, root)) {
            validateGovernanceCommands(path, root, lines, violations);
        }
    }

    private static boolean requiresCommandDisclosures(Path path, Path root) {
        Path docs = root.toAbsolutePath().normalize().resolve("docs");
        Path document = path.toAbsolutePath().normalize();
        if (!document.startsWith(docs)) return false;
        Path relative = docs.relativize(document);
        return relative.startsWith("governance") || RELEASE_COMMAND_GUIDES.contains(relative);
    }

    private static void validateGovernanceCommands(Path path, Path root, List<String> lines, List<Violation> violations) {
        var findings = new ArrayList<>(MarkdownChecks.disclosures(MarkdownSource.parse(String.join("\n", lines))));
        findings.addAll(ReadabilityRules.inspect(lines, GOVERNANCE_COMMANDS, false, false));
        for (var finding : findings) {
            violations.add(violation(finding.code(), root, path, finding.line(), finding.observed(),
                    "selected governance and release guides put shell examples in named disclosures closed by default",
                    finding.hint()));
        }
    }

    private static void validateStateOrientations(Path path, Path root, List<String> lines, List<Violation> violations) {
        for (var block : MarkdownSource.parse(String.join("\n", lines)).blocks()) {
            if (!block.closed() || !block.language().equals("mermaid")) continue;
            var statements = MermaidGraph.statements(block.body());
            if (statements.isEmpty() || !statements.getFirst().text().matches("stateDiagram-v2;?")) continue;
            if (statements.size() < 2 || !statements.get(1).text().matches("direction\\s+LR;?")) {
                violations.add(violation("DOC-DIAG-STATE-ORIENTATION", root, path, block.start(),
                        "state diagram has no opening left-to-right direction",
                        "Rentz state diagrams read from left to right",
                        "declare direction LR immediately after stateDiagram-v2"));
            }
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
            var exclusions = new ArrayList<String>();
            layout.required("excludedTrees").forEach(value -> exclusions.add(value.asText()));
            return new Scope(project, List.copyOf(exclusions));
        } catch (IOException missing) {
            throw new IllegalStateException("DOC-INVENTORY: declared scope is unreadable", missing);
        }
    }

    private record Scope(Path project, List<String> exclusions) {
        boolean includes(Path file) {
            if (!file.startsWith(project)) return false;
            String relative = project.relativize(file).toString().replace('\\', '/');
            if (isImmutableReleaseSnapshot(relative)) return false;
            if (exclusions.stream().anyMatch(tree -> relative.equals(tree) || relative.startsWith(tree + "/"))) return false;
            return file.getFileName().toString().equalsIgnoreCase("README.md")
                    || relative.startsWith("lib/README.") && relative.endsWith(".md")
                    || relative.startsWith("docs/") && relative.endsWith(".md");
        }
    }

    static boolean isImmutableReleaseSnapshot(String relative) {
        return relative.replace('\\', '/').matches("artifacts/[0-9]+\\.[0-9]+\\.[0-9]+/.+");
    }
}
