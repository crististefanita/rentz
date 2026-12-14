package atf.rentz.governance.documentation;

import atf.governance.documentation.DocumentationGovernance.Rule;
import atf.rentz.RentzRulePublication;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.ComponentAuditExtension;
import atf.rentz.governance.documentation.links.DocumentationLinkGovernanceTest;
import atf.rentz.governance.source.GovernanceProject;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
class DocumentationControlsTest {
    @RegisterExtension static final ComponentAuditExtension AUDIT = RentzRulePublication.scoped(
            DocumentationControlsTest.class, "documentation-governance.html", "Portable documentation contracts and negative controls");

    @TempDir Path root;
    private List<DocumentationGovernanceSupport.Violation> inspect(String text) throws Exception {
        Path file = root.resolve("README.md");
        Files.writeString(file, text);
        var result = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationReadmeStructureGovernanceTest.validate(file, root, result);
        DocumentationStyleGovernanceTest.validate(file, root, result);
        DocumentationProseGovernanceTest.validate(file, root, result);
        DocumentationDiagramGovernanceTest.validate(file, root, result);
        DynamicPathDocumentationArchitectureTest.validatePaths(file, root, result);
        DynamicPathDocumentationArchitectureTest.validateGeneratedReportNames(file, root, result);
        DocumentationLinkGovernanceTest.validate(file, root, result);
        return result;
    }
    @Test void independentDefectsFailAndTheHealthyDocumentStaysValid() throws Exception {
        String good = "# Contract\n\n## Pe scurt\n\nMecanism stabil.\n";
        String fence = String.valueOf((char)96).repeat(3);
        assertEquals(List.of(), inspect(good));
        Path module = Files.createDirectories(root.resolve("sample")).resolve("README.md");
        for (String overview : List.of("At a glance", "Pe scurt")) {
            Files.writeString(module, "# Module\n\n## " + overview + "\n\nStable contract.\n");
            var findings = new ArrayList<DocumentationGovernanceSupport.Violation>();
            DocumentationReadmeStructureGovernanceTest.validate(module, root, findings);
            assertEquals(List.of(), findings, overview);
        }
        for (String defect : List.of(
                "# Alt titlu\n", "#### Salt\n",
                "<span>Text</span>\n",
                "Una. Două. Trei. Patru.\n",
                "[Link](absent.md#inexistent)\n",
                fence + "mermaid\nflowchart LR\nA --> B\n" + fence + "\n",
                "C:" + (char)92 + "Users" + (char)92 + "local\n",
                "`ui-atf-extent-report-2026-01-01.html`\n")) {
            assertFalse(inspect(good + "\n" + defect).isEmpty(), defect);
            assertEquals(List.of(), inspect(good));
        }
    }
    @Test void aHeadingRemovedFromTheOwnerFailsAtTheOriginalLinkLine() throws Exception {
        Path target = root.resolve("owner.md");
        String guide = "# Contract\n\n## Pe scurt\n\n[Contract](owner.md#stable-heading)\n";
        Files.writeString(target, "## Stable heading\n");
        assertEquals(List.of(), inspect(guide));
        Files.writeString(target, "~~~md\n## Stable heading\n~~~\n## Renamed heading\n");
        var violations = inspect(guide);
        assertFalse(violations.isEmpty(), "A heading in a fenced example cannot preserve a removed anchor");
        assertTrue(violations.stream().allMatch(issue -> issue.code().equals("DOC-README-ANCHOR")
                && issue.file().equals(Path.of("README.md")) && issue.line() == 5
                && issue.fix().contains("restore the destination heading")), violations::toString);
    }

    @Test void fencedStyleExamplesAreIgnoredButTheSameLiveBulletIsRejected() throws Exception {
        Path readme = root.resolve("README.md");
        Files.writeString(readme, "# Owner\n\n~~~text\n<span>literal</span>\n+ example\n~~~\n\n+ live bullet\n");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationStyleGovernanceTest.validate(readme, root, violations);
        assertEquals(List.of("DOC-STYLE-BULLET"), violations.stream().map(issue -> issue.code()).toList());
        var finding = violations.getFirst();
        assertEquals(Path.of("README.md"), finding.file());
        assertEquals(8, finding.line());
        assertFalse(finding.fix().isBlank());
    }

    @Test void governanceCommandsUseTypedFencesInsideNamedDisclosuresClosedByDefault() throws Exception {
        Path guide = Files.createDirectories(root.resolve("docs/governance")).resolve("Controls.md");
        String header = "# Test controls\n\n## Look up a control\n\n";
        String command = "~~~powershell\n$register = Get-Content -Raw 'config/test-change-controls.json'\n~~~\n";
        String folded = "<details>\n<summary><strong>Run the PowerShell lookup</strong></summary>\n\n"
                + command + "\n</details>\n";
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        Files.writeString(guide, header + folded + "\n" + command.replace("powershell", "text"));
        DocumentationStyleGovernanceTest.validate(guide, root, violations);
        assertEquals(List.of(), violations);

        for (String visible : List.of(command, folded.replace("<details>", "<details open=\"false\">"),
                folded.replace("Run the PowerShell lookup", "More details"))) {
            Files.writeString(guide, header + visible);
            violations.clear();
            DocumentationStyleGovernanceTest.validate(guide, root, violations);
            var finding = violations.stream().filter(issue -> issue.code().equals("DOC-COMMAND-DISCLOSURE"))
                    .findFirst().orElseThrow(() -> new AssertionError(violations + "\n" + visible));
            assertEquals(root.relativize(guide), finding.file());
            assertTrue(finding.line() > 4);
        }

        Files.writeString(guide, header + folded.replace("</details>\n", ""));
        violations.clear();
        DocumentationStyleGovernanceTest.validate(guide, root, violations);
        assertTrue(violations.stream().anyMatch(issue -> issue.code().equals("DOC-DISCLOSURE")), violations::toString);
    }

    @Test void releaseAndQualificationGuidesUseTheSameCommandRule() throws Exception {
        String command = "~~~powershell\n.\\release-tools\\scripts\\run-release-rag.ps1\n~~~\n";
        String folded = "<details>\n<summary>Run release qualification</summary>\n\n"
                + command + "\n</details>\n";
        for (String relative : List.of("docs/rentz/delivery/ATF_Release.md",
                "docs/rentz/verification/ATF_Qualification.md")) {
            Path guide = root.resolve(relative);
            Files.createDirectories(guide.getParent());
            var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
            Files.writeString(guide, command);
            DocumentationStyleGovernanceTest.validate(guide, root, violations);
            assertEquals(List.of("DOC-COMMAND-DISCLOSURE"),
                    violations.stream().map(DocumentationGovernanceSupport.Violation::code).toList());
            Files.writeString(guide, folded);
            violations.clear();
            DocumentationStyleGovernanceTest.validate(guide, root, violations);
            assertEquals(List.of(), violations);
        }
    }

    @Test void aReferencedOwnerMustResolveInsideTheCheckout() throws Exception {
        Files.writeString(root.resolve("owner.md"), "## Stable heading\n");
        String guide = "# Contract\n\n## Pe scurt\n\n[Contract][owner]\n\n";
        assertEquals(List.of(), inspect(guide + "[owner]: owner.md#stable-heading\n"));
        var violations = inspect(guide + "[owner]: %2e%2e/owner.md\n");
        assertEquals(List.of("DOC-LINK-PORTABILITY"), violations.stream().map(issue -> issue.code()).toList());
        assertEquals(Path.of("README.md"), violations.getFirst().file());
        assertFalse(violations.getFirst().fix().isBlank());
    }

    @Test void aDiagramLegendNeedsAnExplanationAsWellAsASummary() throws Exception {
        Path guide = root.resolve("README.md");
        String diagram = "```mermaid\nflowchart LR\nA -->|citește| B\n```\n\n";
        String legend = "<details>\n<summary>Legendă</summary>\n\n";
        Files.writeString(guide, diagram + legend + "</details>\n");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationDiagramGovernanceTest.validate(guide, root, violations);
        assertEquals(List.of("DOC-LEGEND-BULLETS"), violations.stream().map(issue -> issue.code()).toList());
        Files.writeString(guide, diagram + legend + "- Săgeata indică citirea din sursă.\n\n</details>\n");
        violations.clear();
        DocumentationDiagramGovernanceTest.validate(guide, root, violations);
        assertEquals(List.of(), violations);
    }

    @Test void stateDiagramDirectionMustBeExplicitAndHorizontal() throws Exception {
        Path guide = root.resolve("README.md");
        String diagram = "~~~mermaid\nstateDiagram-v2\n%sREADY --> RUNNING: start\n~~~\n\n"
                + "<details>\n<summary>Legend — Run state</summary>\n\n"
                + "- The launch moves the suite from ready to running.\n\n</details>\n";
        Files.writeString(guide, diagram.formatted("direction LR\n"));
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationDiagramGovernanceTest.validate(guide, root, violations);
        assertEquals(List.of(), violations);

        for (String direction : List.of("", "direction TB\n", "%% direction LR\n")) {
            Files.writeString(guide, diagram.formatted(direction));
            violations.clear();
            DocumentationDiagramGovernanceTest.validate(guide, root, violations);
            assertEquals(List.of("DOC-DIAG-STATE-ORIENTATION"),
                    violations.stream().map(DocumentationGovernanceSupport.Violation::code).toList(), direction);
        }
    }

    @Test void existingFilesOutsideTheCheckoutCannotSatisfyTheDocumentationContract() throws Exception {
        Path project = Files.createDirectory(root.resolve("project"));
        Path guide = project.resolve("README.md");
        Path owner = Files.writeString(project.resolve("owner.md"), "## Stable heading\n");
        Path external = Files.writeString(root.resolve("sibling.md"), "## Stable heading\n");
        for (String target : List.of("../sibling.md#stable-heading", "%2e%2e/sibling.md",
                external.toString().replace('\\', '/'), external.toUri().toString())) {
            Files.writeString(guide, "# Contract\n\n[External](" + target + ")\n");
            var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
            DocumentationLinkGovernanceTest.validate(guide, project, violations);
            assertEquals(1, violations.size(), target);
            assertEquals("DOC-LINK-PORTABILITY", violations.getFirst().code(), target);
            assertEquals(3, violations.getFirst().line(), target);
        }

        Files.writeString(guide, "# Contract\n\n[Owner](" + owner.getFileName() + "#stable-heading)\n"
                + "~~~md\n[Example](../sibling.md)\n~~~\n");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationLinkGovernanceTest.validate(guide, project, violations);
        assertTrue(violations.isEmpty(), violations::toString);
    }

    @Test void adaptedValidatorsKeepTheirDeclaredSourceIdentity() throws Exception {
        Path project = GovernanceProject.root();
        var manifest = new ObjectMapper().readTree(project.resolve("config/documentation-validators.json").toFile());
        assertEquals(3, manifest.required("schemaVersion").intValue());
        assertEquals("documentation-governance-consumer-v3", manifest.required("sourceContract").asText());
        assertEquals("atf_j0",manifest.required("owner").asText());
        var role=new ObjectMapper().readTree(project.resolve("config/library-provenance.json").toFile()).required("governanceLibrary");
        var identity=atf.governance.LibraryIdentity.loaded(atf.governance.documentation.DocumentationGovernance.class);
        atf.governance.publication.PublishedLibrary.verifyPair(project,new atf.governance.publication.PublishedLibrary.Pair(
                role.required("coordinate").asText(),role.required("jar").asText(),role.required("pom").asText(),
                role.required("jarSha256").asText(),role.required("pomSha256").asText()),identity);
        assertTrue(identity.archive(),"Documentation source identity belongs to the selected shared archive");
        var binaryRules = new java.util.EnumMap<Rule, String>(Rule.class);
        for (var row : manifest.required("sharedRules")) {
            String adapter = row.required("adapter").asText();
            for (var rule : row.required("rules")) {
                assertNull(binaryRules.put(Rule.valueOf(rule.asText()), adapter), adapter);
            }
        }
        assertEquals(java.util.Map.of(
                Rule.STRUCTURE, "DocumentationReadmeStructureGovernanceTest.java",
                Rule.STYLE, "DocumentationStyleGovernanceTest.java",
                Rule.PROSE, "DocumentationProseGovernanceTest.java",
                Rule.DIAGRAM, "DocumentationDiagramGovernanceTest.java",
                Rule.LINKS, "links/DocumentationLinkGovernanceTest.java",
                Rule.PATHS, "DynamicPathDocumentationArchitectureTest.java",
                Rule.ARTIFACT_NAMES, "DynamicPathDocumentationArchitectureTest.java"), binaryRules);
        assertEquals(java.util.EnumSet.allOf(Rule.class), binaryRules.keySet());
    }
    @Test void rootReadmeIntroducesArchitectureAndEvidenceBeforeTheFirstGame() throws Exception {
        String readme = Files.readString(GovernanceProject.root().resolve("README.md"));
        boolean romanian = readme.contains("## Pe scurt");
        int architecture = readme.indexOf(romanian ? "## Harta modulelor" : "## Module map");
        int evidence = readme.indexOf(romanian ? "## Verificare și livrare" : "## Verification and delivery");
        int firstGame = readme.indexOf(romanian ? "## Prima partidă" : "## First game");
        assertTrue(architecture >= 0 && evidence > architecture && firstGame > evidence,
                "Architecture and verification orient the reader before the gameplay tutorial");
    }

    @Test void projectDocumentationUsesRentzAndHidesTheInternalWorkspaceAlias() throws Exception {
        Path project = GovernanceProject.root();
        Pattern internalAlias = Pattern.compile("(?i)(?<![\\p{Alnum}])(?:atf[-_]j5|j5)(?![\\p{Alnum}])");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        for (Path file : DocumentationGovernanceSupport.governedMarkdown(project)) {
            var lines = Files.readAllLines(file);
            for (int index = 0; index < lines.size(); index++) {
                if (internalAlias.matcher(lines.get(index)).find()) {
                    violations.add(DocumentationGovernanceSupport.violation("DOC-PRODUCT-NAME", project,
                            file, index + 1, lines.get(index).trim(),
                            "user-facing documentation names the product Rentz and does not expose its internal workspace alias",
                            "replace the internal alias with Rentz or a product-neutral description"));
                }
            }
        }
        assertTrue(violations.isEmpty(), () -> "Rentz documentation identity governance: " + violations);
    }

    @Test void configuredInventoryIncludesEveryActiveGuideAndKeepsRetentionSeparate() throws Exception {
        Path project = GovernanceProject.root();
        var expected = new java.util.TreeSet<Path>();
        var actual = new java.util.TreeSet<>(DocumentationGovernanceSupport.governedMarkdown(project));
        var layout = new ObjectMapper().readTree(project.resolve("config/java-source-layout.json").toFile());
        try (var walk = Files.walk(project)) {
            for (var file : walk.filter(Files::isRegularFile).toList()) {
                String relative = project.relativize(file).toString().replace('\\', '/');
                boolean excluded = false;
                for (var entry : layout.required("excludedTrees")) {
                    if (relative.equals(entry.asText()) || relative.startsWith(entry.asText() + "/")) excluded = true;
                }
                boolean active = file.getFileName().toString().equalsIgnoreCase("README.md")
                        || relative.startsWith("docs/") && relative.endsWith(".md")
                        || relative.startsWith("lib/README.") && relative.endsWith(".md");
                if (active && !excluded && !DocumentationGovernanceSupport.isImmutableReleaseSnapshot(relative)) expected.add(file);
            }
        }
        assertFalse(expected.isEmpty());
        assertEquals(expected, actual, "All active guides must enter the permanent validators");
        assertTrue(DocumentationGovernanceSupport.isGovernedMarkdown(project, project.resolve("lib/README.TestKit.md")));
        assertTrue(DocumentationGovernanceSupport.isGovernedMarkdown(project, project.resolve("docs/rentz/game/ATF_Learning.md")));
    }

    @Test void immutableVersionedReleaseSnapshotsAreCheckedByTheReleaseCatalogInsteadOfActiveDocLint() throws Exception {
        Path project = Files.createDirectory(root.resolve("release-snapshot-scope"));
        Files.createDirectories(project.resolve("config"));
        Files.writeString(project.resolve("config/java-source-layout.json"), "{\"excludedTrees\":[]}\n");
        Path snapshot = project.resolve("artifacts/0.21.0/reports/README.md");
        Path releaseGuide = project.resolve("artifacts/README.md");
        Path ownerGuide = project.resolve("docs/rentz/delivery/ATF_Release.md");
        Files.createDirectories(snapshot.getParent());
        Files.createDirectories(ownerGuide.getParent());
        Files.writeString(snapshot, "# Immutable release receipt\n\nC:\\work\\rentz_back\n");
        Files.writeString(releaseGuide, "# Active release guide\n");
        Files.writeString(ownerGuide, "# Release owner guide\n");

        assertFalse(DocumentationGovernanceSupport.isGovernedMarkdown(project, snapshot));
        assertTrue(DocumentationGovernanceSupport.isGovernedMarkdown(project, releaseGuide));
        assertTrue(DocumentationGovernanceSupport.isGovernedMarkdown(project, ownerGuide));
    }
}
