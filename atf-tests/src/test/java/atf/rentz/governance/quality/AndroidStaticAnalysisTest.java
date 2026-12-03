package atf.rentz.governance.quality;

import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
class AndroidStaticAnalysisTest {
    @Test void androidBuildOwnsAnalysisOfBothAuthoredAndCompiledSourceSets() throws Exception {
        Path application = application();
        assertTrue(Files.readString(application.resolve("build.gradle")).contains("apply from: 'static-analysis.gradle'"),
                "Android must own the static-analysis entry point");
        String profile = Files.readString(application.resolve("static-analysis.gradle"));
        assertTrue(profile.contains("compileDebugJavaWithJavac") && profile.contains("compileDebugUnitTestJavaWithJavac"),
                "The task must compile and analyze both Android source sets");
    }

    @Test void androidJvmCoverageUsesTheRealGradleTestAndCompilation() throws Exception {
        Path application = application();
        assertTrue(Files.readString(application.resolve("build.gradle")).contains("apply from: 'jvm-coverage.gradle'"));
        String coverage = Files.readString(application.resolve("jvm-coverage.gradle"));
        assertTrue(coverage.contains("testDebugUnitTest") && coverage.contains("compileDebugJavaWithJavac")
                        && coverage.contains("layout.buildDirectory.set")
                        && coverage.contains("executionData.from") && coverage.contains("xml.required = true"),
                "JaCoCo must read the real Android JVM execution and debug compilation");
    }

    private static Path application() {
        Path root = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (root != null && !Files.isDirectory(root.resolve("rentz-lab-app/app"))) root = root.getParent();
        assertTrue(root != null, "Rentz project root");
        return root.resolve("rentz-lab-app/app");
    }
}
