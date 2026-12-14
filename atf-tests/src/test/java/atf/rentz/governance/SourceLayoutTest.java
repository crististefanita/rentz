package atf.rentz.governance;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.ownership.LegacyImplementationRules;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import atf.governance.packages.PackageCohesionRules;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static atf.rentz.governance.source.GovernanceProject.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
class SourceLayoutTest {
    private static final String ANDROID_CORE = "rentz-lab-app/game-core/src/main/java";
    private static final LegacyImplementationRules.Profile DOCUMENTATION_OWNERSHIP = documentationOwnership();

    @Test
    void everyDeclaredJavaSourceHasAPackageAndACompiledSourceSet() throws Exception {
        Path root = locateProjectRoot().toRealPath();
        var policy = policy(root);
        var inventories = new ArrayList<Inventory>();
        for (var entry : policy.required("roots")) {
            Path directory = SourceRoot.resolveDirectory(root, entry.required("path").asText());
            inventories.add(new Inventory(entry, directory, SourceInventory.files(directory)));
        }
        var sources = inventories.stream().flatMap(inventory -> inventory.files().stream()).distinct().toList();
        var findings = new ArrayList<String>();
        try (var analysis = JavaSourceContext.analyze(root, sources)) {
            assertEquals(1, analysis.taskCount(), "Analyze the declared source sets in one compiler task");
            for (var inventory : inventories) {
                inspect(root, policy, inventory, analysis, findings);
            }
            LegacyImplementationRules.inspect(analysis, DOCUMENTATION_OWNERSHIP).stream()
                    .map(finding -> "%s %s:%d · %s · %s · %s".formatted(finding.code(), finding.file(), finding.line(),
                            finding.observed(), finding.rule(), finding.hint()))
                    .forEach(findings::add);
        }
        assertTrue(findings.isEmpty(), () -> String.join("\n", findings));
    }

    @Test
    void androidCoreCannotCallCollectionFactoriesUnavailableWithoutDesugaring() throws Exception {
        assertTrue(factory("List.copyOf(values)"));
        assertTrue(factory("java.util.Set.of(value)"));
        assertFalse(factory("EnumSet.copyOf(values)"));
        assertFalse(factory("\"List.copyOf(values)\""));
        Path root=locateProjectRoot().toRealPath();
        var files=SourceInventory.files(SourceRoot.resolveDirectory(root,ANDROID_CORE));
        assertFalse(files.isEmpty(),"Android Core source admission cannot be empty");
        try(var analysis=JavaSourceContext.analyze(root,files)){
            assertEquals(1,analysis.taskCount());
            assertEquals(List.of(),analysis.sources().stream().filter(source->SourceLayoutRules.usesUnsupportedCollectionFactory(source.facts()))
                    .map(source->source.relativePath().toString()).toList(),"Collection factories exceed minSdk without desugaring");
        }
    }

    @Test
    void everySourceSetRespectsTheEightFileCohesionLimitWithoutWaivers() throws Exception {
        Path root=locateProjectRoot().toRealPath();var policy=policy(root);
        var inventories=new ArrayList<Inventory>();
        for(var entry:policy.required("roots")){
            Path directory=SourceRoot.resolveDirectory(root,entry.required("path").asText());
            inventories.add(new Inventory(entry,directory,SourceInventory.files(directory)));
        }
        var sources=inventories.stream().flatMap(inventory->inventory.files().stream()).distinct().toList();
        assertFalse(sources.isEmpty(),"Cohesion cannot qualify an empty source population");
        try(var analysis=JavaSourceContext.analyze(root,sources)){
            var findings=new ArrayList<PackageCohesionRules.Finding>();
            for(var inventory:inventories){
                var packages=new LinkedHashMap<String,List<String>>();
                for(Path file:inventory.files())packages.computeIfAbsent(analysis.source(file).facts().packageName(),ignored->new ArrayList<>()).add(root.relativize(file).toString());
                findings.addAll(SourceLayoutRules.cohesion(packages,policy.required("packageLimit").intValue()));
            }
            assertEquals(List.of(),findings,"Every declared source set retains the eight-file limit without waivers");
        }
    }

    @Test
    void lexicalControlsRejectMissingOrWrongPackagesDuplicateImportsAndRealDependencies() {
        assertEquals(List.of("GOV-PACKAGE-MISSING"),fixture("C.java","class C {}"));
        assertEquals(List.of("GOV-PACKAGE-PATH"),fixture("a/C.java","package b; class C {}"));
        assertEquals(List.of("GOV-DUPLICATE-IMPORT: java.util.List"),fixture("a/C.java","package a; import java.util.List; import java . util . List; class C {}"));
        assertEquals(List.of("GOV-BOUNDARY:ro.rentzlab.ai"),fixture("a/C.java","package a; import ro.rentzlab.ai.Policy; class C {}"));
        assertEquals(List.of(),fixture("a/C.java","package a; class C { String example=\"ro.rentzlab.ai.Policy\"; } // ro.rentzlab.ai.Policy"));
    }

    @Test
    void theNinthFileFailsAndTheLimitCannotBeRaised() {
        var files=java.util.stream.IntStream.range(0,9).mapToObj(index->"Type"+index+".java").toList();
        assertTrue(SourceLayoutRules.cohesion(Map.of("a",files.subList(0,8)),8).isEmpty());
        assertFalse(SourceLayoutRules.cohesion(Map.of("a",files),8).isEmpty());
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,()->SourceLayoutRules.cohesion(Map.of("a",files),9));
    }

    private static boolean factory(String expression) {
        return SourceLayoutRules.usesUnsupportedCollectionFactory(atf.governance.jvm.JavaSourceFacts.parse("class Case { Object value="+expression+"; }"));
    }

    private static List<String> fixture(String file,String source) {
        return SourceLayoutRules.inspect(Path.of(file),atf.governance.jvm.JavaSourceFacts.parse(source),List.of("ro.rentzlab.ai"));
    }

    @Test
    void aCopiedDocumentationEngineFailsAtItsPhysicalSource(@TempDir Path root) throws Exception {
        Path file = Files.writeString(root.resolve("LocalRules.java"), "package local; class MarkdownAnchorIndex {}\n");
        try (var analysis = JavaSourceContext.analyze(root, List.of(file))) {
            var findings = LegacyImplementationRules.inspect(analysis, DOCUMENTATION_OWNERSHIP);
            assertEquals(List.of("GOV-LEGACY-TYPE"), findings.stream().map(LegacyImplementationRules.Finding::code).toList());
            assertEquals(Path.of("LocalRules.java"), findings.getFirst().file());
            assertEquals(1, findings.getFirst().line());
        }
        Files.writeString(file, "package local; class RentzDocumentPolicy {}\n");
        try (var analysis = JavaSourceContext.analyze(root, List.of(file))) {
            assertTrue(LegacyImplementationRules.inspect(analysis, DOCUMENTATION_OWNERSHIP).isEmpty());
        }

        Path binding = root.resolve("atf-tests/src/main/java/atf/rentz/bindings/TestVerification.java");
        Files.createDirectories(binding.getParent());
        Files.writeString(binding, """
                package atf.rentz.bindings;
                class TestVerification {
                    Object parser() { return javax.tools.ToolProvider.getSystemJavaCompiler(); }
                }
                """);
        try (var analysis = JavaSourceContext.analyze(root, List.of(binding))) {
            var findings = LegacyImplementationRules.inspect(analysis, DOCUMENTATION_OWNERSHIP);
            assertEquals(List.of("GOV-LEGACY-FACADE"), findings.stream().map(LegacyImplementationRules.Finding::code).toList());
            assertEquals(root.relativize(binding), findings.getFirst().file());
            assertFalse(findings.getFirst().hint().isBlank());
        }
    }

    private static LegacyImplementationRules.Profile documentationOwnership() {
        return LegacyImplementationRules.Profile.consumer(List.of(
                facade("atf-tests/src/main/java/atf/rentz/bindings/TestVerification.java", "atf.rentz.bindings.TestVerification",
                        "atf.governance.jvm.JavaSourceParser"),
                facade("atf-tests/src/main/java/atf/rentz/discovery/JavaTestDeclarations.java", "atf.rentz.discovery.JavaTestDeclarations",
                        "atf.governance.jvm.JavaSourceParser", "atf.governance.jvm.JavaTestDeclarations"),
                facade("atf-tests/src/main/java/atf/rentz/discovery/TestSourceInventory.java", "atf.rentz.discovery.TestSourceInventory",
                        "atf.governance.sources.SourceInventory", "atf.governance.sources.SourceRoot"),
                facade("atf-tests/src/test/java/atf/rentz/governance/SourceLayoutRules.java", "atf.rentz.governance.SourceLayoutRules",
                        "atf.governance.jvm.JavaSourceRules", "atf.governance.packages.PackageCohesionRules"),
                facade("atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationGovernanceSupport.java", "atf.rentz.governance.documentation.DocumentationGovernanceSupport",
                        "atf.governance.documentation.DocumentationGovernance", "atf.governance.documentation.links.DocumentationLocalLinks"),
                facade("atf-tests/src/test/java/atf/rentz/libraries/LibraryAdoption.java", "atf.rentz.libraries.LibraryAdoption",
                        "atf.governance.publication.PublishedLibrary", "atf.governance.xml.XmlDocuments")));
    }

    private static LegacyImplementationRules.Facade facade(String file, String type, String... targets) {
        return new LegacyImplementationRules.Facade(Path.of(file), type, Set.of(targets));
    }

    private static void inspect(Path root, JsonNode policy, Inventory inventory, JavaSourceContext analysis,
                                List<String> findings) {
        var entry = inventory.policy();
        String role = entry.required("role").asText();
        boolean androidCore = inventory.directory().equals(root.resolve(ANDROID_CORE));
        Map<String, List<String>> packages = new LinkedHashMap<>();
        for (Path file : inventory.files()) {
            var source = analysis.source(file);
            var facts = source.facts();
            var relative = inventory.directory().relativize(file);
            packages.computeIfAbsent(facts.packageName(), name -> new ArrayList<>()).add(relative.toString());
            var forbidden = new ArrayList<>(strings(entry.required("forbidden")));
            if (role.equals("main")) {
                for (var boundary : policy.required("productionBoundaries")) {
                    if (boundary.required("package").asText().equals(facts.packageName())) {
                        forbidden.addAll(strings(boundary.required("forbidden")));
                    }
                }
            }
            for (String finding : SourceLayoutRules.inspect(relative, facts, forbidden)) {
                findings.add(source.relativePath() + ": " + finding);
            }
            if (role.equals("tools")) findings.add("GOV-UNCOMPILED-SOURCE: " + source.relativePath());
            if (androidCore && SourceLayoutRules.usesUnsupportedCollectionFactory(facts)) {
                findings.add(source.relativePath() + ": collection factory exceeds minSdk without desugaring");
            }
        }
        for (var finding : SourceLayoutRules.cohesion(packages, policy.required("packageLimit").intValue())) {
            findings.add(inventory.directory() + ": " + finding);
        }
    }

    @Test
    void reactorAndBinaryOwnershipMatchTheDeclaredPerimeter() throws Exception {
        Path root = locateProjectRoot();
        var layout = policy(root);
        var maven = SourceInventory.maven(root, Set.of(".git", ".idea", ".gradle", "target", "build", "artifacts", "lib", "ui-library"));
        var modules = SourceInventory.reactorModules(root, maven.poms());
        assertEquals(strings(layout.required("mavenModules")), modules);
        assertEquals(modules.size() + 1, maven.poms().size(), "All discovered POMs must have reactor ownership");
        var declared = new ArrayList<SourceRoot>();
        var declaredMaven = new java.util.HashSet<SourceRoot>();
        for (var entry : layout.required("roots")) {
            String owner = entry.required("module").asText();
            Path module = SourceRoot.resolveDirectory(root, owner);
            Path directory = SourceRoot.resolveDirectory(root, entry.required("path").asText());
            var selected = SourceRoot.admit(root, module, module.relativize(directory).toString(),
                    entry.required("role").asText().equals("test"));
            declared.add(selected);
            if (modules.contains(owner) && !entry.required("role").asText().equals("tools")) declaredMaven.add(selected);
        }
        assertEquals(declaredMaven, Set.copyOf(maven.roots()), "Maven main and test roots must match the mixed-source registry");
        SourceInventory.requireDistinctRoots(root, declared);
        assertFalse(SourceInventory.requireFiles(root, declared).isEmpty());
        for (String name : List.of("atf-core", "atf-governance-kit", "atf-reporting", "atf-console", "atf-mock",
                "atf-test-kit", "atf-reporting-tests")) assertFalse(Files.exists(root.resolve(name)), name);
    }

    @Test
    void javaFilesCannotHideOutsideTheDeclaredSourceRoots() throws Exception {
        Path root = locateProjectRoot().toRealPath();
        var policy = policy(root);
        var roots = new ArrayList<Path>();
        for (var entry : policy.required("roots")) {
            roots.add(SourceRoot.resolveDirectory(root, entry.required("path").asText()));
        }
        var excluded = strings(policy.required("excludedTrees")).stream().map(root::resolve).toList();
        var uncovered = SourceLayoutRules.uncovered(root, roots, excluded);
        assertTrue(uncovered.isEmpty(), () -> "Every active Java file needs a declared source set: " + uncovered);
    }

    @Test
    void coverageControlIgnoresOnlyTheExactOutputTreeAndFindsUnregisteredSources(@TempDir Path root)
            throws Exception {
        Path source = root.resolve("module/src/main/java");
        Path output = root.resolve("module/target");
        Path unregistered = root.resolve("tools/Loose.java");
        Files.createDirectories(source.resolve("legal/target"));
        Files.createDirectories(output);
        Files.createDirectories(unregistered.getParent());
        Files.writeString(source.resolve("legal/target/C.java"), "package legal.target; class C {}");
        Files.writeString(output.resolve("Generated.java"), "generated");
        Files.writeString(unregistered, "class Loose {}");
        assertEquals(List.of(unregistered), SourceLayoutRules.uncovered(root, List.of(source), List.of(output)));
        assertTrue(SourceLayoutRules.uncovered(root, List.of(source, unregistered.getParent()), List.of(output)).isEmpty());
    }

    private static JsonNode policy(Path root) throws Exception {
        return new ObjectMapper().readTree(root.resolve("config/java-source-layout.json").toFile());
    }

    private static List<String> strings(JsonNode values) {
        var result = new ArrayList<String>();
        values.forEach(value -> result.add(value.asText()));
        return result;
    }

    private record Inventory(JsonNode policy, Path directory, List<Path> files) {
    }
}
