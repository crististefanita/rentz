package atf.rentz.governance.documentation.factual;

import atf.rentz.bindings.TestVerification;
import atf.rentz.bindings.TestVerification.Framework;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Validates the copyable selectors in the same scenarios that readers use. */
final class DocumentationExecutableTests {
    private static final String MAP = "docs/rentz/verification/ATF_ExecutableTests.md";
    private static final String ROMANIAN_TITLE = "# Harta testelor executabile Rentz";
    private static final Map<String, Framework> REQUIRED = Map.of(
            "Alegerea contractului", Framework.JUPITER, "Pasul forțat", Framework.JUPITER,
            "Închiderea levatei", Framework.JUPITER, "Punctajul confirmat", Framework.JUPITER,
            "Reluarea cu progresul realizărilor", Framework.JUNIT4,
            "Mutarea ilegală", Framework.JUPITER, "Jocul Automat", Framework.JUNIT4,
            "Mâna următoare", Framework.JUPITER);
    private static final String ENGLISH_TITLE = "# Rentz executable test map";
    private static final Map<String, String> ENGLISH_LABELS = Map.ofEntries(
            Map.entry("Alegerea contractului", "Contract choice"),
            Map.entry("Pasul forțat", "Forced pass"),
            Map.entry("Închiderea levatei", "Closing the trick"),
            Map.entry("Punctajul confirmat", "Confirmed scoring"),
            Map.entry("Reluarea cu progresul realizărilor", "Resuming achievement progress"),
            Map.entry("Mutarea ilegală", "Illegal move"),
            Map.entry("Jocul Automat", "Automatic play"),
            Map.entry("Mâna următoare", "Next hand"));
    private static final String IDENTIFIER = "[A-Za-z_$][A-Za-z0-9_$]*";
    private static final String OWNER_ROUTE = Path.of(MAP).getParent().relativize(Path.of("rentz-lab-app"))
            .toString().replace('\\', '/');
    private static final Pattern CASE = Pattern.compile("^\\[`(" + IDENTIFIER + ")#(" + IDENTIFIER
            + ")`\\]\\(" + Pattern.quote(OWNER_ROUTE)
            + "/(game-core|app)/src/test/java/((?:" + IDENTIFIER
            + "/)+)(" + IDENTIFIER + ")\\.java\\) · (\\S.*)$");

    private DocumentationExecutableTests() { }

    static void verify(Path project) throws IOException {
        var lines = Files.readAllLines(project.resolve(MAP));
        long titles = lines.stream().filter(line -> line.equals(ROMANIAN_TITLE) || line.equals(ENGLISH_TITLE)).count();
        require(titles == 1, 1, "one executable map title is required");
        boolean english = lines.contains(ENGLISH_TITLE);
        var required = requirements(english);
        String positiveMarker = english ? "- **Positive.** " : "- **Pozitiv.** ";
        String negativeMarker = english ? "- **Negative.** " : "- **Negativ.** ";

        var scenarios = new HashSet<String>();
        var references = new ArrayList<TestVerification.Reference>();
        for (int index = 0; index < lines.size(); index++) {
            String heading = lines.get(index);
            if (!heading.startsWith("### ")) continue;
            int line = index + 1;
            String scenario = heading.substring(4);
            require(!scenario.isBlank() && scenarios.add(scenario), line, "missing or duplicate scenario: " + scenario);
            require(index + 7 < lines.size() && lines.get(index + 1).isBlank()
                            && lines.get(index + 2).startsWith(positiveMarker)
                            && lines.get(index + 3).startsWith(negativeMarker),
                    line, scenario + " needs a positive case followed by a negative case");
            var positive = reference(project, scenario, line + 2, lines.get(index + 2).substring(positiveMarker.length()));
            var negative = reference(project, scenario, line + 3, lines.get(index + 3).substring(negativeMarker.length()));
            require(!positive.equals(negative), line, scenario + " needs distinct positive and negative methods");
            require(positive.framework() == negative.framework(), line, scenario + " needs both methods in one JVM runner");
            require(required.getOrDefault(scenario, positive.framework()) == positive.framework(), line,
                    scenario + " must stay in its documented JVM layer");
            String command = command(positive, negative);
            require(lines.get(index + 4).isBlank() && lines.get(index + 5).equals("~~~powershell")
                            && lines.get(index + 6).equals(command) && lines.get(index + 7).equals("~~~"),
                    line, scenario + " needs one PowerShell block with the exact command " + command);
            references.add(positive);
            references.add(negative);
            index += 7;
        }

        for (String scenario : required.keySet().stream().sorted().toList()) {
            require(scenarios.contains(scenario), 1, "required scenario missing: " + scenario);
        }
        require(lines.stream().filter("~~~powershell"::equals).count() == scenarios.size(),
                1, "each command must be attached to a scenario");
        try {
            TestVerification.requireAll(references);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("DOC-EXECUTABLE-MAP " + MAP + " " + invalid.getMessage(), invalid);
        }
    }

    private static Map<String, Framework> requirements(boolean english) {
        if (!english) return REQUIRED;
        var localized = new HashMap<String, Framework>();
        REQUIRED.forEach((scenario, framework) -> {
            String label = ENGLISH_LABELS.get(scenario);
            require(label != null, 1, "missing English label for scenario: " + scenario);
            require(localized.put(label, framework) == null, 1, "duplicate English scenario label: " + label);
        });
        return localized;
    }

    private static TestVerification.Reference reference(Path project, String scenario, int line, String cell) {
        var match = CASE.matcher(cell);
        require(match.matches() && match.group(1).equals(match.group(5)), line,
                scenario + " needs a named game-core or Android JVM test linked to its source and an observable result");
        String module = match.group(3);
        String owner = match.group(4).replace('/', '.') + match.group(5);
        Path source = project.resolve("rentz-lab-app/" + module + "/src/test/java/" + match.group(4) + match.group(5) + ".java");
        var framework = module.equals("game-core") ? Framework.JUPITER : Framework.JUNIT4;
        return new TestVerification.Reference(scenario, source, owner, match.group(2), framework);
    }

    private static String command(TestVerification.Reference positive, TestVerification.Reference negative) {
        char separator = positive.framework() == Framework.JUPITER ? '#' : '.';
        String accepted = positive.owner() + separator + positive.method();
        String rejected = negative.owner() + separator + negative.method();
        return switch (positive.framework()) {
            case JUPITER -> "mvn -o -pl rentz-lab-app/game-core '-Dtest=" + accepted + "," + rejected + "' test";
            case JUNIT4 -> ".\\rentz-lab-app\\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest"
                    + " --tests '" + accepted + "' --tests '" + rejected + "'";
        };
    }

    private static void require(boolean valid, int line, String reason) {
        if (!valid) throw new IllegalArgumentException("DOC-EXECUTABLE-MAP " + MAP + ":" + line + " " + reason);
    }
}
