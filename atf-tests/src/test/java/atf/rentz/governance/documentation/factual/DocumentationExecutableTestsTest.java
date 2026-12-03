package atf.rentz.governance.documentation.factual;

import atf.rentz.governance.source.GovernanceProject;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class DocumentationExecutableTestsTest {
    @TempDir Path project;

    @Test void liveMapBindsBothScenariosToExactCoreMethods() throws Exception {
        DocumentationExecutableTests.verify(GovernanceProject.root());
    }

    @Test void exactSelectorsAndIndependentCasesAreAccepted() throws Exception {
        writeMap(table());
        writeSource("@Test ");
        assertDoesNotThrow(() -> DocumentationExecutableTests.verify(project));

        writeMap(englishTable());
        assertDoesNotThrow(() -> DocumentationExecutableTests.verify(project));
        writeMap(englishTable().replace("Forced pass", "Pasul forțat"));
        assertFinding("Forced pass", "missing", () -> DocumentationExecutableTests.verify(project));
        writeMap(table() + englishTable());
        assertFinding("DOC-EXECUTABLE-MAP", "one executable scenario table", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void widerSelectorAndReusedNegativeCaseAreRefused() throws Exception {
        writeSource("@Test ");
        writeMap(table().replace("ExampleTest#refusesChoice' test", "ExampleTest#*' test"));
        assertFinding("Alegerea contractului", "exact", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("ExampleTest#refusesPass", "ExampleTest#passes"));
        assertFinding("Pasul forțat", "distinct", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void aMissingCaseAndAHelperMasqueradingAsATestAreRefused() throws Exception {
        writeMap(table());
        writeSource("");
        assertFinding("ExampleTest.java#refusesPass", "Jupiter", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("refusesPass", "missing"));
        assertFinding("ExampleTest.java#missing", "method is missing", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void missingScenarioAndAnOutOfScopeLinkAreRefused() throws Exception {
        writeSource("@Test ");
        writeMap(table().replace(row("Pasul forțat", "passes", "refusesPass"), ""));
        assertFinding("Pasul forțat", "missing", () -> DocumentationExecutableTests.verify(project));

        writeMap(table().replace("/game-core/", "/app/"));
        assertFinding("Alegerea contractului", "game-core", () -> DocumentationExecutableTests.verify(project));
    }

    private static void assertFinding(String location, String reason, org.junit.jupiter.api.function.Executable action) {
        String message = assertThrows(IllegalArgumentException.class, action).getMessage();
        assertAll(() -> assertTrue(message.contains(location), message),
                () -> assertTrue(message.contains(reason), message));
    }

    private void writeMap(String text) throws Exception {
        Path file = project.resolve("docs/rentz/ATF_ExecutableTests.md");
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private void writeSource(String passMarker) throws Exception {
        Path file = project.resolve("rentz-lab-app/game-core/src/test/java/demo/ExampleTest.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, """
                package demo;
                import org.junit.jupiter.api.Test;
                class ExampleTest {
                    @Test void chooses() {}
                    @Test void refusesChoice() {}
                    @Test void passes() {}
                """ + "    " + passMarker + "void refusesPass() {}\n}\n");
    }

    private static String englishTable() {
        return table().replace("| Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |",
                        "| Scenario | Positive method | Negative case | Minimal command |")
                .replace("Alegerea contractului", "Contract choice").replace("Pasul forțat", "Forced pass");
    }

    private static String table() {
        return """
                # Harta testelor executabile Rentz

                | Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |
                |---|---|---|---|
                """ + row("Alegerea contractului", "chooses", "refusesChoice")
                + row("Pasul forțat", "passes", "refusesPass");
    }

    private static String row(String title, String positive, String negative) {
        String source = "../../rentz-lab-app/game-core/src/test/java/demo/ExampleTest.java";
        return "| " + title + " | [`ExampleTest#" + positive + "`](" + source + ") · Stare acceptată."
                + " | [`ExampleTest#" + negative + "`](" + source + ") · Stare refuzată."
                + " | `mvn -o -pl rentz-lab-app/game-core '-Dtest=demo.ExampleTest#" + positive
                + ",demo.ExampleTest#" + negative + "' test` |\n";
    }
}
