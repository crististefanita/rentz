package atf.rentz.governance.documentation.factual;

import atf.rentz.governance.source.GovernanceProject;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class DocumentationExecutableTestsTest {
    private static final String RESUME = "Reluarea cu progresul realizărilor";
    private static final String ANDROID_NEGATIVE = "@Test public void rejectsDelegation() {}";

    @TempDir Path project;

    @Test void liveMapBindsTheScenariosToExactJvmMethods() throws Exception {
        DocumentationExecutableTests.verify(GovernanceProject.root());
    }

    @Test void exactSelectorsAndIndependentCasesAreAccepted() throws Exception {
        writeMap(table());
        writeFixtures();
        assertDoesNotThrow(() -> DocumentationExecutableTests.verify(project));

        writeMap(englishTable());
        assertDoesNotThrow(() -> DocumentationExecutableTests.verify(project));
        writeMap(englishTable().replace("Forced pass", "Pasul forțat"));
        assertFinding("Forced pass", "missing", () -> DocumentationExecutableTests.verify(project));
        writeMap(table() + englishTable());
        assertFinding("DOC-EXECUTABLE-MAP", "one executable scenario table", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void widerSelectorAndReusedNegativeCaseAreRefused() throws Exception {
        writeFixtures();
        writeMap(table().replace("ExampleTest#refusesChoice' test", "ExampleTest#*' test"));
        assertFinding("Alegerea contractului", "exact", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("ExampleTest#refusesPass", "ExampleTest#passes"));
        assertFinding("Pasul forțat", "distinct", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void aMissingCaseAndAHelperMasqueradingAsATestAreRefused() throws Exception {
        writeMap(table());
        writeCore("");
        writeAndroid(ANDROID_NEGATIVE);
        assertFinding("ExampleTest.java#refusesPass", "Jupiter", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("refusesPass", "missing"));
        assertFinding("ExampleTest.java#missing", "method is missing", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void missingScenarioAndAnOutOfScopeLinkAreRefused() throws Exception {
        writeFixtures();
        writeMap(table().replace(coreRow("Pasul forțat", "passes", "refusesPass"), ""));
        assertFinding("Pasul forțat", "missing", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("/game-core/src/test/", "/app/src/androidTest/"));
        assertFinding("Alegerea contractului", "game-core", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void androidResumeMustKeepAnExactLocalJvmSelector() throws Exception {
        writeFixtures();
        writeMap(table().replace(":app:testDebugUnitTest", ":app:connectedDebugAndroidTest"));
        assertFinding(RESUME, "exact", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("/app/src/test/java/demo/AndroidExample", "/game-core/src/test/java/demo/AndroidExample"));
        assertFinding(RESUME, "documented JVM layer", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void jupiterNonPublicAndIgnoredAndroidMethodsAreRefused() throws Exception {
        writeMap(table());
        writeCore("@Test ");
        writeAndroid("@org.junit.jupiter.api.Test public void rejectsDelegation() {}");
        assertFinding("AndroidExample.java#rejectsDelegation", "JUnit 4 @Test", () -> DocumentationExecutableTests.verify(project));

        writeAndroid("@Test void rejectsDelegation() {}");
        assertFinding("AndroidExample.java#rejectsDelegation", "public no-argument", () -> DocumentationExecutableTests.verify(project));

        writeAndroid("@org.junit.Ignore @Test public void rejectsDelegation() {}");
        assertFinding("AndroidExample.java#rejectsDelegation", "ignored", () -> DocumentationExecutableTests.verify(project));
    }

    private static void assertFinding(String location, String reason, Executable action) {
        String message = assertThrows(IllegalArgumentException.class, action).getMessage();
        assertAll(() -> assertTrue(message.contains(location), message),
                () -> assertTrue(message.contains(reason), message));
    }

    private void writeMap(String text) throws Exception {
        write("docs/rentz/ATF_ExecutableTests.md", text);
    }

    private void writeFixtures() throws Exception {
        writeCore("@Test ");
        writeAndroid(ANDROID_NEGATIVE);
    }

    private void writeCore(String passMarker) throws Exception {
        write("rentz-lab-app/game-core/src/test/java/demo/ExampleTest.java", """
                package demo;
                import org.junit.jupiter.api.Test;
                class ExampleTest {
                    @Test void chooses() {}
                    @Test void refusesChoice() {}
                    @Test void passes() {}
                """ + "    " + passMarker + """
                void refusesPass() {}
                    @Test void finishesTrick() {}
                    @Test void holdsTrick() {}
                    @Test void scores() {}
                    @Test void rejectsInvalidScore() {}
                }
                """);
    }

    private void writeAndroid(String negative) throws Exception {
        write("rentz-lab-app/app/src/test/java/demo/AndroidExample.java", """
                package demo;
                import org.junit.Test;
                public class AndroidExample {
                    @Test public void restoresProgress() {}
                """ + "    " + negative + "\n}\n");
    }

    private void write(String relative, String text) throws Exception {
        Path file = project.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private static String englishTable() {
        return table().replace("| Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |",
                        "| Scenario | Positive method | Negative case | Minimal command |")
                .replace("Alegerea contractului", "Contract choice").replace("Pasul forțat", "Forced pass")
                .replace("Închiderea levatei", "Closing the trick")
                .replace("Punctajul confirmat", "Confirmed scoring")
                .replace("Reluarea cu progresul realizărilor", "Resuming achievement progress");
    }

    private static String table() {
        return """
                # Harta testelor executabile Rentz

                | Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |
                |---|---|---|---|
                """ + coreRow("Alegerea contractului", "chooses", "refusesChoice")
                + coreRow("Pasul forțat", "passes", "refusesPass")
                + coreRow("Închiderea levatei", "finishesTrick", "holdsTrick")
                + coreRow("Punctajul confirmat", "scores", "rejectsInvalidScore")
                + row(RESUME, "app", "AndroidExample", "restoresProgress", "rejectsDelegation",
                        ".\\rentz-lab-app\\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest"
                        + " --tests 'demo.AndroidExample.restoresProgress' --tests 'demo.AndroidExample.rejectsDelegation'");
    }

    private static String coreRow(String title, String positive, String negative) {
        return row(title, "game-core", "ExampleTest", positive, negative,
                "mvn -o -pl rentz-lab-app/game-core '-Dtest=demo.ExampleTest#" + positive
                        + ",demo.ExampleTest#" + negative + "' test");
    }

    private static String row(String title, String module, String owner, String positive, String negative, String command) {
        String source = "../../rentz-lab-app/" + module + "/src/test/java/demo/" + owner + ".java";
        return "| " + title + " | [`" + owner + "#" + positive + "`](" + source + ") · Stare acceptată."
                + " | [`" + owner + "#" + negative + "`](" + source + ") · Stare refuzată."
                + " | `" + command + "` |\n";
    }
}
