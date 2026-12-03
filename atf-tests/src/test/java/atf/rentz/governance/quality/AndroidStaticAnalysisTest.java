package atf.rentz.governance.quality;

import atf.governance.xml.XmlDocuments;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
class AndroidStaticAnalysisTest {
    @Test void androidBuildOwnsAnalysisOfBothAuthoredAndCompiledSourceSets() throws Exception {
        Path root = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (root != null && !Files.isDirectory(root.resolve("rentz-lab-app/app"))) root = root.getParent();
        assertTrue(root != null, "Rentz project root");
        Path application = root.resolve("rentz-lab-app/app");
        assertTrue(Files.readString(application.resolve("build.gradle")).contains("apply from: 'static-analysis.gradle'"),
                "Android must own the static-analysis entry point");
        var localRules = XmlDocuments.parse(application.resolve("android-analysis-pmd.xml"), XmlDocuments.DtdPolicy.REJECT);
        var rules = XmlDocuments.children(localRules.getDocumentElement(), "rule").stream()
                .map(element -> element.getAttribute("ref")).toList();
        assertEquals(6, rules.size(), "Retain the six reviewed Android rules exactly once");
        assertEquals(Set.of("category/java/errorprone.xml/CloseResource", "category/java/errorprone.xml/NullAssignment",
                "category/java/design.xml/CyclomaticComplexity", "category/java/design.xml/NcssCount",
                "category/java/bestpractices.xml/UnusedPrivateMethod", "category/java/bestpractices.xml/UnusedLocalVariable"),
                Set.copyOf(rules));
        String profile = Files.readString(application.resolve("static-analysis.gradle"));
        assertTrue(profile.contains("atf.governance.reports.NativeAnalyzerDocument")
                        && profile.contains("analyzedClasses()") && profile.contains("ANDROID-ANALYSIS-POPULATION"),
                "Decode native facts with the selected library and reconcile the local Android class population");
        assertTrue(profile.contains("compileDebugJavaWithJavac") && profile.contains("compileDebugUnitTestJavaWithJavac"),
                "The task must compile and analyze both Android source sets");
    }
}
