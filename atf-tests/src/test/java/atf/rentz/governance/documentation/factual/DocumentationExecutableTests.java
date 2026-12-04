package atf.rentz.governance.documentation.factual;

import atf.rentz.bindings.TestVerification;
import atf.rentz.bindings.TestVerification.Framework;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Validates the copyable selectors in the same table that readers use. */
final class DocumentationExecutableTests {
    private static final String MAP = "docs/rentz/verification/ATF_ExecutableTests.md";
    private static final String HEADER = "| Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |";
    private static final Map<String, Framework> REQUIRED = Map.of(
            "Alegerea contractului", Framework.JUPITER, "Pasul forțat", Framework.JUPITER,
            "Închiderea levatei", Framework.JUPITER, "Punctajul confirmat", Framework.JUPITER,
            "Reluarea cu progresul realizărilor", Framework.JUNIT4,
            "Mutarea ilegală", Framework.JUPITER, "Jocul Automat", Framework.JUNIT4,
            "Mâna următoare", Framework.JUPITER);
    private static final String ENGLISH_HEADER = "| Scenario | Positive method | Negative case | Minimal command |";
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
        var headers = lines.stream().filter(line -> line.equals(HEADER) || line.equals(ENGLISH_HEADER)).toList();
        require(headers.size() == 1, 1, "one executable scenario table is required");
        String title = headers.getFirst();
        var required = requirements(title);
        int header = lines.indexOf(title);
        require(header + 2 < lines.size() && lines.get(header + 1).equals("|---|---|---|---|"),
                1, "one executable scenario table is required");

        var scenarios = new HashSet<String>();
        var references = new ArrayList<TestVerification.Reference>();
        for (int index = header + 2; index < lines.size() && lines.get(index).startsWith("|"); index++) {
            var cells = Arrays.stream(lines.get(index).split("\\|", -1)).map(String::strip).toList();
            int line = index + 1;
            require(cells.size() == 6 && cells.getFirst().isEmpty() && cells.getLast().isEmpty(),
                    line, "expected scenario, positive case, negative case and command");
            String scenario = cells.get(1);
            require(!scenario.isBlank() && scenarios.add(scenario), line, "missing or duplicate scenario: " + scenario);
            var positive = reference(project, scenario, line, cells.get(2));
            var negative = reference(project, scenario, line, cells.get(3));
            require(!positive.equals(negative), line, scenario + " needs distinct positive and negative methods");
            require(positive.framework() == negative.framework(), line, scenario + " needs both methods in one JVM runner");
            require(required.getOrDefault(scenario, positive.framework()) == positive.framework(), line,
                    scenario + " must stay in its documented JVM layer");
            String command = command(positive, negative);
            require(cells.get(4).equals(command), line, scenario + " needs the exact command " + command);
            references.add(positive);
            references.add(negative);
        }

        for (String scenario : required.keySet().stream().sorted().toList()) {
            require(scenarios.contains(scenario), header + 1, "required scenario missing: " + scenario);
        }
        try {
            TestVerification.requireAll(references);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("DOC-EXECUTABLE-MAP " + MAP + " " + invalid.getMessage(), invalid);
        }
    }

    private static Map<String, Framework> requirements(String title) {
        if (title.equals(HEADER)) return REQUIRED;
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
            case JUPITER -> "`mvn -o -pl rentz-lab-app/game-core '-Dtest=" + accepted + "," + rejected + "' test`";
            case JUNIT4 -> "`.\\rentz-lab-app\\gradlew.bat -p rentz-lab-app --offline :app:testDebugUnitTest"
                    + " --tests '" + accepted + "' --tests '" + rejected + "'`";
        };
    }

    private static void require(boolean valid, int line, String reason) {
        if (!valid) throw new IllegalArgumentException("DOC-EXECUTABLE-MAP " + MAP + ":" + line + " " + reason);
    }
}
