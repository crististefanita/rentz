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
    private static final String SCORE_HISTORY = "Punctaj și istoric Web–Android";
    private static final String RENTZ_FINISH = "Finalul Rentz la 3–6 jucători";
    private static final String TRICK_CONTRACTS = "Cele șapte contracte cu levate";
    private static final String NEXT_HAND_AFTER_RESUME = "Mâna următoare după reluare";
    private static final String WEB_JOURNAL = "atf-ui-browser/pages/src/test/java/ro/rentzlab/browser/RentzScoreHistoryJournalComponentTest.java";
    private static final String RESUME = "Reluarea cu progresul realizărilor";
    private static final String ANDROID_NEGATIVE = "@Test public void rejectsDelegation() {}";

    @TempDir Path project;

    @Test void liveMapBindsTheScenariosToExactJvmMethods() throws Exception {
        DocumentationExecutableTests.verify(GovernanceProject.root());
    }

    @Test void exactSelectorsAndIndependentCasesAreAccepted() throws Exception {
        writeMap(map());
        writeFixtures();
        assertDoesNotThrow(() -> DocumentationExecutableTests.verify(project));

        writeMap(englishMap());
        assertDoesNotThrow(() -> DocumentationExecutableTests.verify(project));
        writeMap(englishMap().replace("Forced pass", "Pasul forțat"));
        assertFinding("Forced pass", "missing", () -> DocumentationExecutableTests.verify(project));
        writeMap(map() + englishMap());
        assertFinding("DOC-EXECUTABLE-MAP", "one executable map title", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void widerSelectorAndReusedNegativeCaseAreRefused() throws Exception {
        writeFixtures();
        writeMap(map().replace("ExampleTest#refusesChoice' test", "ExampleTest#*' test"));
        assertFinding("Alegerea contractului", "exact", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("ExampleTest#refusesPass", "ExampleTest#passes"));
        assertFinding("Pasul forțat", "distinct", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void aMissingCaseAndAHelperMasqueradingAsATestAreRefused() throws Exception {
        writeMap(map());
        writeFixtures();
        writeCore("");
        assertFinding("ExampleTest.java#refusesPass", "Jupiter", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("refusesPass", "missing"));
        assertFinding("ExampleTest.java#missing", "method is missing", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void missingScenarioAndAnOutOfScopeLinkAreRefused() throws Exception {
        writeFixtures();
        writeMap(map().replace(coreRow("Mâna următoare", "startsNext", "refusesEarlyNext"), ""));
        assertFinding("Mâna următoare", "missing", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("../../../rentz-lab-app/", "../../rentz-lab-app/"));
        assertFinding("Alegerea contractului", "linked to its source", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("/game-core/src/test/", "/app/src/androidTest/"));
        assertFinding("Alegerea contractului", "game-core", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void androidScenariosMustKeepExactLocalJvmSelectors() throws Exception {
        writeFixtures();
        writeMap(map().replace(":app:testDebugUnitTest", ":app:connectedDebugAndroidTest"));
        assertFinding(RESUME, "exact", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("--tests 'demo.AndroidExample.startsAutomation'", "--tests 'demo.AndroidExample.*'"));
        assertFinding("Jocul Automat", "exact", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("/app/src/test/java/demo/AndroidExample", "/game-core/src/test/java/demo/AndroidExample"));
        assertFinding(RESUME, "documented JVM layer", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void jupiterNonPublicAndIgnoredAndroidMethodsAreRefused() throws Exception {
        writeMap(map());
        writeFixtures();
        writeAndroid("@org.junit.jupiter.api.Test public void rejectsDelegation() {}");
        assertFinding("AndroidExample.java#rejectsDelegation", "JUnit 4 @Test", () -> DocumentationExecutableTests.verify(project));

        writeAndroid("@Test void rejectsDelegation() {}");
        assertFinding("AndroidExample.java#rejectsDelegation", "public no-argument", () -> DocumentationExecutableTests.verify(project));

        writeAndroid("@org.junit.Ignore @Test public void rejectsDelegation() {}");
        assertFinding("AndroidExample.java#rejectsDelegation", "ignored", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void eachScenarioNeedsItsOwnCopyableCommandAndNegativeCase() throws Exception {
        writeFixtures();
        writeMap(map().replaceFirst("~~~powershell", "~~~text"));
        assertFinding("Alegerea contractului", "one PowerShell block", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replaceFirst("Negativ", "Pozitiv"));
        assertFinding("Alegerea contractului", "followed by a negative case", () -> DocumentationExecutableTests.verify(project));
    }

    @Test void eachSharedJournalRequiresItsFocusedWebCompanion() throws Exception {
        writeFixtures();
        writeMap(map().replace("-ScoreHistoryOnly", "-ComponentsOnly"));
        assertFinding(SCORE_HISTORY, "exact command sequence", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("-RentzFinishOnly", "-ScoreHistoryOnly"));
        assertFinding(RENTZ_FINISH, "exact command sequence", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("-TrickContractsOnly", "-RentzFinishOnly"));
        assertFinding(TRICK_CONTRACTS, "exact command sequence", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replace("-NextHandOnly", "-ScoreHistoryOnly"));
        assertFinding(NEXT_HAND_AFTER_RESUME, "exact command sequence", () -> DocumentationExecutableTests.verify(project));

        writeMap(map().replaceFirst("RentzScoreHistoryJournalComponentTest.java", "OtherComponentTest.java"));
        assertFinding(SCORE_HISTORY, "Web journal component", () -> DocumentationExecutableTests.verify(project));
    }

    private static void assertFinding(String location, String reason, Executable action) {
        String message = assertThrows(IllegalArgumentException.class, action).getMessage();
        assertAll(() -> assertTrue(message.contains(location), message),
                () -> assertTrue(message.contains(reason), message));
    }

    private void writeMap(String text) throws Exception {
        write("docs/rentz/verification/ATF_ExecutableTests.md", text);
    }

    private void writeFixtures() throws Exception {
        writeCore("@Test ");
        writeAndroid(ANDROID_NEGATIVE);
        write(WEB_JOURNAL, "class RentzScoreHistoryJournalComponentTest {}");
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
                    @Test void acceptsMove() {}
                    @Test void rejectsMove() {}
                    @Test void startsNext() {}
                    @Test void refusesEarlyNext() {}
                }
                """);
    }

    private void writeAndroid(String negative) throws Exception {
        write("rentz-lab-app/app/src/test/java/demo/AndroidExample.java", """
                package demo;
                import org.junit.Test;
                public class AndroidExample {
                    @Test public void restoresProgress() {}
                    @Test public void startsAutomation() {}
                    @Test public void cancelsAutomation() {}
                    @Test public void projectsHistory() {}
                    @Test public void rejectsEarlyAdvance() {}
                    @Test public void confirmsFinish() {}
                    @Test public void refusesEarlyFinish() {}
                    @Test public void confirmsTrickContracts() {}
                    @Test public void refusesEarlyTrickAdvance() {}
                    @Test public void rotatesChooserAfterResume() {}
                    @Test public void refusesDuplicateAdvance() {}
                """ + "    " + negative + "\n}\n");
    }

    private void write(String relative, String text) throws Exception {
        Path file = project.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private static String englishMap() {
        return map().replace("# Harta testelor executabile Rentz", "# Rentz executable test map")
                .replace("**Pozitiv.**", "**Positive.**").replace("**Negativ.**", "**Negative.**")
                .replace("Alegerea contractului", "Contract choice").replace("Pasul forțat", "Forced pass")
                .replace("Închiderea levatei", "Closing the trick")
                .replace("Punctajul confirmat", "Confirmed scoring")
                .replace("Reluarea cu progresul realizărilor", "Resuming achievement progress")
                .replace("Mutarea ilegală", "Illegal move")
                .replace("Jocul Automat", "Automatic play")
                .replace("### Mâna următoare\n", "### Next hand\n").replace(SCORE_HISTORY, "Web–Android score and history")
                .replace(RENTZ_FINISH, "Rentz finish at 3–6 seats")
                .replace(TRICK_CONTRACTS, "Seven trick-taking contracts")
                .replace(NEXT_HAND_AFTER_RESUME, "Next hand after resuming");
    }

    private static String map() {
        return """
                # Harta testelor executabile Rentz

                """ + coreRow("Alegerea contractului", "chooses", "refusesChoice")
                + coreRow("Pasul forțat", "passes", "refusesPass")
                + coreRow("Închiderea levatei", "finishesTrick", "holdsTrick")
                + coreRow("Punctajul confirmat", "scores", "rejectsInvalidScore")
                + androidRow(RESUME, "restoresProgress", "rejectsDelegation")
                + coreRow("Mutarea ilegală", "acceptsMove", "rejectsMove")
                + androidRow("Jocul Automat", "startsAutomation", "cancelsAutomation")
                + coreRow("Mâna următoare", "startsNext", "refusesEarlyNext")
                + webScenario(SCORE_HISTORY, "projectsHistory", "rejectsEarlyAdvance", "-ScoreHistoryOnly")
                + webScenario(RENTZ_FINISH, "confirmsFinish", "refusesEarlyFinish", "-RentzFinishOnly")
                + webScenario(TRICK_CONTRACTS, "confirmsTrickContracts", "refusesEarlyTrickAdvance", "-TrickContractsOnly")
                + webScenario(NEXT_HAND_AFTER_RESUME, "rotatesChooserAfterResume", "refusesDuplicateAdvance", "-NextHandOnly");
    }

    private static String webScenario(String title, String positive, String negative, String selector) {
        return androidRow(title, positive, negative)
                .replace("\n\n~~~powershell\n", "\n- **Web.** [RentzScoreHistoryJournalComponentTest](../../../"
                        + WEB_JOURNAL + ") · Aceeași stare.\n\n~~~powershell\n")
                .replace("\n~~~\n", "\n.\\atf-ui-browser\\Build-RentzPages.ps1 -WorkRoot $browserWork " + selector + "\n~~~\n");
    }

    private static String androidRow(String title, String positive, String negative) {
        return scenario(title, "app", "AndroidExample", positive, negative,
                ".\\rentz-lab-app\\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest"
                        + " --tests 'demo.AndroidExample." + positive + "' --tests 'demo.AndroidExample." + negative + "'");
    }

    private static String coreRow(String title, String positive, String negative) {
        return scenario(title, "game-core", "ExampleTest", positive, negative,
                "mvn -o -pl rentz-lab-app/game-core '-Dtest=demo.ExampleTest#" + positive
                        + ",demo.ExampleTest#" + negative + "' test");
    }

    private static String scenario(String title, String module, String owner, String positive, String negative, String command) {
        String source = "../../../rentz-lab-app/" + module + "/src/test/java/demo/" + owner + ".java";
        return "### " + title + "\n\n"
                + "- **Pozitiv.** [`" + owner + "#" + positive + "`](" + source + ") · Stare acceptată.\n"
                + "- **Negativ.** [`" + owner + "#" + negative + "`](" + source + ") · Stare refuzată.\n\n"
                + "~~~powershell\n" + command + "\n~~~\n\n";
    }
}
