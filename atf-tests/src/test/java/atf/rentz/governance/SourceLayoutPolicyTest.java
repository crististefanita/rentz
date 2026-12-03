package atf.rentz.governance;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.packages.PackageCohesionRules;
import atf.testkit.AtfUnitTest;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class SourceLayoutPolicyTest {
    @Test
    void mapsPackageImportAndRealDependencyFindingsToRentzDiagnostics() {
        assertEquals(List.of("GOV-PACKAGE-MISSING"), inspect("C.java", "class C {}"));
        assertEquals(List.of("GOV-PACKAGE-PATH"), inspect("a/C.java", "package b; class C {}"));
        assertEquals(List.of("GOV-DUPLICATE-IMPORT: java.util.List"),
                inspect("a/C.java", "package a; import java.util.List; import java . util . List; class C {}"));
        assertEquals(List.of("GOV-BOUNDARY:ro.rentzlab.ai"),
                inspect("a/C.java", "package a; import ro.rentzlab.ai.Policy; class C {}"));
        assertTrue(inspect("a/C.java",
                "package a; class C { String example = \"ro.rentzlab.ai.Policy\"; } // ro.rentzlab.ai.Policy").isEmpty());
    }

    @Test
    void legalCommentsAndWhitespaceDoNotChangeTheDeclaredPackage() {
        assertEquals(List.of(), inspect("rentz/cards/C.java", "package rentz /* owner */ . cards; class C {}"));
    }

    @Test
    void theNinthFileFailsAndTheRentzLimitCannotBeRaised() {
        var files = IntStream.range(0, 9).mapToObj(index -> "Type" + index + ".java").toList();
        assertTrue(SourceLayoutRules.cohesion(Map.of("a", files.subList(0, 8)), 8).isEmpty());
        assertEquals(List.of(new PackageCohesionRules.Finding(PackageCohesionRules.Kind.UNREVIEWED, "a", files)),
                SourceLayoutRules.cohesion(Map.of("a", files), 8));
        assertThrows(IllegalArgumentException.class, () -> SourceLayoutRules.cohesion(Map.of("a", files), 9));
    }

    @Test
    void androidCoreRejectsNewerCollectionFactoriesAndIgnoresExamples() {
        assertTrue(unsupportedFactory("List.copyOf(values)"));
        assertTrue(unsupportedFactory("java.util.Set.of(value)"));
        assertFalse(unsupportedFactory("EnumSet.copyOf(values)"));
        assertFalse(unsupportedFactory("\"List.copyOf(values)\""));
    }

    private static List<String> inspect(String relative, String text) {
        return SourceLayoutRules.inspect(Path.of(relative), JavaSourceFacts.parse(text), List.of("ro.rentzlab.ai"));
    }

    private static boolean unsupportedFactory(String expression) {
        return SourceLayoutRules.usesUnsupportedCollectionFactory(
                JavaSourceFacts.parse("class C { Object result = " + expression + "; }"));
    }
}
