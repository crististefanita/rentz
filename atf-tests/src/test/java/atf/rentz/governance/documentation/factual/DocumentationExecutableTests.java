package atf.rentz.governance.documentation.factual;

import atf.rentz.bindings.TestVerification;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Validates the copyable selectors in the same table that readers use. */
final class DocumentationExecutableTests {
    private static final String MAP = "docs/rentz/ATF_ExecutableTests.md";
    private static final String MODULE = "rentz-lab-app/game-core";
    private static final String TEST_ROOT = MODULE + "/src/test/java/";
    private static final Map<String, List<String>> SCENARIOS_BY_HEADER = Map.of(
            "| Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |", List.of("Alegerea contractului", "Pasul forțat"),
            "| Scenario | Positive method | Negative case | Minimal command |", List.of("Contract choice", "Forced pass"));
    private static final String IDENTIFIER = "[A-Za-z_$][A-Za-z0-9_$]*";
    private static final Pattern CASE = Pattern.compile("^\\[`(" + IDENTIFIER + ")#(" + IDENTIFIER
            + ")`\\]\\(\\.\\./\\.\\./" + TEST_ROOT + "((?:" + IDENTIFIER + "/)+)(" + IDENTIFIER
            + ")\\.java\\) · (\\S.*)$");

    private DocumentationExecutableTests() { }

    static void verify(Path project) throws IOException {
        var lines = Files.readAllLines(project.resolve(MAP));
        var headers = lines.stream().filter(SCENARIOS_BY_HEADER::containsKey).toList();
        require(headers.size() == 1, 1, "one executable scenario table is required");
        String title = headers.getFirst();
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
            String command = "`mvn -o -pl " + MODULE + " '-Dtest=" + selector(positive)
                    + "," + selector(negative) + "' test`";
            require(cells.get(4).equals(command), line, scenario + " needs the exact Maven command " + command);
            references.add(positive);
            references.add(negative);
        }

        for (String scenario : SCENARIOS_BY_HEADER.get(title)) {
            require(scenarios.contains(scenario), header + 1, "required scenario missing: " + scenario);
        }
        try {
            TestVerification.requireAll(references);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("DOC-EXECUTABLE-MAP " + MAP + " " + invalid.getMessage(), invalid);
        }
    }

    private static TestVerification.Reference reference(Path project, String scenario, int line, String cell) {
        var match = CASE.matcher(cell);
        require(match.matches() && match.group(1).equals(match.group(4)), line,
                scenario + " needs a named game-core test method linked to its source and an observable result");
        String owner = match.group(3).replace('/', '.') + match.group(4);
        Path source = project.resolve(TEST_ROOT + match.group(3) + match.group(4) + ".java");
        return new TestVerification.Reference(scenario, source, owner, match.group(2));
    }

    private static String selector(TestVerification.Reference reference) {
        return reference.owner() + "#" + reference.method();
    }

    private static void require(boolean valid, int line, String reason) {
        if (!valid) throw new IllegalArgumentException("DOC-EXECUTABLE-MAP " + MAP + ":" + line + " " + reason);
    }
}
