package atf.rentz.distribution.evidence;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import static atf.rentz.distribution.evidence.ReleaseEvidenceFiles.exactCount;
import static atf.rentz.distribution.evidence.ReleaseEvidenceFiles.externalRun;
import static atf.rentz.distribution.evidence.ReleaseEvidenceFiles.readExternalFile;
import static atf.rentz.distribution.evidence.ReleaseEvidenceFiles.sha256;

/** Independently reopens the two Gradle task seals, logs and original JUnit XML. */
public final class AndroidGradleEvidence {
    private static final long RECEIPT_LIMIT = 4L * 1024 * 1024;
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final Map<String, String> TASKS = Map.of("app", ":app:testDebugUnitTest", "game-core", ":game-core:test");

    private AndroidGradleEvidence() { }

    public static int verify(Path root, Path run, JsonNode release, JsonNode component, Path uiBuildRun) throws IOException {
        String commit = release.path("sourceCommit").asText();
        String source = sourceFingerprint(run.resolve("source-identity.json"));
        var seal = readSeal(run, release, commit, source, "build.log");
        var tasks = tasks(seal);
        require(tasks.keySet().equals(TASKS.keySet()), "POPULATION");
        var verified = new ArrayList<TestRow>();
        int reused = 0;
        for (var entry : tasks.entrySet()) {
            String module = entry.getKey();
            JsonNode task = entry.getValue();
            String decision = task.path("decision").asText();
            require(List.of("REUSED", "EXECUTED").contains(decision), "DECISION");
            var observed = verifyTask(run, "build.log", module, task, run.resolve("tests").resolve(module));
            verified.addAll(observed.values());
            if ("REUSED".equals(decision)) {
                verifyOriginal(root, component, uiBuildRun, commit, source, module, task, observed);
                reused += observed.values().stream().mapToInt(TestRow::tests).sum();
            } else {
                require(task.path("origin").isNull(), "ORIGIN");
            }
        }
        var actual = new ArrayList<TestRow>();
        for (var row : release.path("tests")) {
            actual.add(new TestRow(row.path("module").asText(), row.path("name").asText(), exactCount(row.path("tests")),
                    row.path("sha256").asText()));
        }
        require(actual.size() == verified.size() && actual.containsAll(verified), "BUILD-ROWS");
        return reused;
    }

    private static void verifyOriginal(Path root, JsonNode component, Path uiBuildRun, String commit, String source,
                                       String module, JsonNode task, Map<String, TestRow> observed) throws IOException {
        boolean app = module.equals("app");
        Path allowed = app ? Path.of(component.path("androidJvm").asText()) : uiBuildRun;
        Path original = externalRun(root, allowed);
        JsonNode origin = task.path("origin");
        require(origin.path("run").isTextual() && externalRun(root, Path.of(origin.path("run").asText())).equals(original),
                "ORIGINAL-RUN");
        String receiptName = app ? "result.json" : "ui-sanity-build-qualification.json";
        byte[] receiptBytes = readExternalFile(original.resolve(receiptName), RECEIPT_LIMIT);
        JsonNode receipt = JSON.readTree(receiptBytes);
        require(origin.path("receiptSha256").asText().equals(sha256(receiptBytes))
                && origin.path("sealSha256").asText().equals(receipt.path("gradleTestEvidenceSha256").asText())
                && receipt.path("status").asText().equals("PASS") && receipt.path("sourceCommit").asText().equals(commit)
                && sourceFingerprint(original.resolve(app ? "source.json" : "source-identity.json")).equals(source),
                "ORIGINAL-RECEIPT");
        String log = app ? "gradle.log" : "build.log";
        var originalTasks = tasks(readSeal(original, receipt, commit, source, log));
        require(originalTasks.keySet().equals(app ? java.util.Set.of("app") : TASKS.keySet()), "ORIGINAL-POPULATION");
        JsonNode retained = originalTasks.get(module);
        require(retained.path("decision").asText().equals("EXECUTED") && retained.path("origin").isNull()
                && retained.path("inputsSha256").asText().equals(task.path("inputsSha256").asText()), "ORIGINAL-INPUTS");
        var xml = verifyTask(original, log, module, retained, app ? original : original.resolve("tests").resolve(module));
        require(observed.equals(xml), "ORIGINAL-XML");
    }

    private static JsonNode readSeal(Path run, JsonNode receipt, String commit, String source, String log) throws IOException {
        byte[] bytes = readExternalFile(run.resolve("gradle-test-evidence.json"), RECEIPT_LIMIT);
        var seal = JSON.readTree(bytes);
        require(receipt.path("gradleTestEvidenceSha256").asText().equals(sha256(bytes))
                && seal.path("schemaVersion").intValue() == 1 && seal.path("sourceCommit").asText().equals(commit)
                && seal.path("sourceFingerprint").asText().equals(source) && seal.path("log").asText().equals(log)
                && seal.path("logSha256").asText().equals(sha256(readExternalFile(run.resolve(log), RECEIPT_LIMIT))),
                "SEAL");
        return seal;
    }

    private static Map<String, JsonNode> tasks(JsonNode seal) throws IOException {
        Map<String, JsonNode> tasks = new HashMap<>();
        require(seal.path("tasks").isArray(), "TASKS");
        for (var task : seal.path("tasks")) {
            String module = task.path("module").asText();
            require(TASKS.containsKey(module) && tasks.putIfAbsent(module, task) == null, "TASKS");
        }
        return tasks;
    }

    private static Map<String, TestRow> verifyTask(Path run, String log, String module, JsonNode task, Path xmlDir)
            throws IOException {
        String path = TASKS.get(module);
        String decision = task.path("decision").asText();
        String fingerprint = task.path("inputsSha256").asText();
        byte[] decisionBytes = readExternalFile(run.resolve("gradle-tests").resolve(module + ".json"), RECEIPT_LIMIT);
        var observed = JSON.readTree(decisionBytes);
        require(path.equals(task.path("task").asText()) && fingerprint.matches("[a-f0-9]{64}")
                && task.path("decisionSha256").asText().equals(sha256(decisionBytes))
                && path.equals(observed.path("task").asText()) && decision.equals(observed.path("decision").asText())
                && fingerprint.equals(observed.path("inputsSha256").asText()), "TASK-DECISION");

        List<String> logLines = new String(readExternalFile(run.resolve(log), RECEIPT_LIMIT), StandardCharsets.UTF_8)
                .lines().toList();
        String marker = "> Task " + path;
        String expected = "REUSED".equals(decision) ? marker + " SKIPPED" : marker;
        require(logLines.stream().filter(line -> line.equals(marker) || line.startsWith(marker + " ")).toList()
                .equals(List.of(expected)) && logLines.stream().anyMatch(line -> line.startsWith("BUILD SUCCESSFUL")),
                "TASK-LOG");
        return readXml(module, task.path("xml"), xmlDir);
    }

    private static Map<String, TestRow> readXml(String module, JsonNode rows, Path folder) throws IOException {
        require(rows.isArray() && !rows.isEmpty(), "XML-POPULATION");
        Map<String, TestRow> results = new HashMap<>();
        for (var row : rows) {
            String file = row.path("file").asText();
            String name = row.path("name").asText();
            require(file.matches("TEST-[A-Za-z0-9_.$-]+[.]xml") && file.equals("TEST-" + name + ".xml"), "XML-PATH");
            byte[] xml = readExternalFile(folder.resolve(file), RECEIPT_LIMIT);
            int tests = exactCount(row.path("tests"));
            String hash = sha256(xml);
            require(row.path("sha256").asText().equals(hash) && tests > 0 && results.putIfAbsent(file,
                    new TestRow(module, name, tests, hash)) == null, "XML-HASH");
            verifyXml(xml, name, tests);
        }
        try (var files = java.nio.file.Files.list(folder)) {
            require(files.filter(path -> path.getFileName().toString().matches("TEST-.*[.]xml"))
                    .map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet())
                    .equals(results.keySet()), "XML-POPULATION");
        }
        return results;
    }

    private static void verifyXml(byte[] bytes, String name, int tests) throws IOException {
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var suite = factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes)).getDocumentElement();
            require(suite.getTagName().equals("testsuite") && suite.getAttribute("name").equals(name)
                    && suite.getAttribute("tests").equals(Integer.toString(tests))
                    && suite.getElementsByTagName("testcase").getLength() == tests, "XML-CASES");
            for (String status : List.of("failures", "errors", "skipped"))
                require(suite.getAttribute(status).equals("0"), "XML-STATUS");
            for (String node : List.of("failure", "error", "skipped"))
                require(suite.getElementsByTagName(node).getLength() == 0, "XML-STATUS");
        } catch (javax.xml.parsers.ParserConfigurationException | org.xml.sax.SAXException invalid) {
            throw new IOException("RAG-GRADLE-XML", invalid);
        }
    }

    private static String sourceFingerprint(Path path) throws IOException {
        var entries = JSON.readTree(readExternalFile(path, RECEIPT_LIMIT));
        require(entries.isArray() && !entries.isEmpty(), "SOURCE");
        var rows = new TreeMap<String, String>();
        for (var row : entries) {
            String file = atf.rentz.distribution.ReleasePaths.relative(row.path("path").asText());
            String digest = row.path("sha256").asText().toLowerCase(Locale.ROOT);
            require(digest.matches("[a-f0-9]{64}") && rows.putIfAbsent(file, digest) == null, "SOURCE");
        }
        var canonical = new StringBuilder();
        rows.forEach((file, digest) -> canonical.append(file).append('\t').append(digest).append('\n'));
        return sha256(canonical.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void require(boolean valid, String detail) throws IOException {
        if (!valid) throw new IOException("RAG-GRADLE-" + detail);
    }

    private record TestRow(String module, String name, int tests, String sha256) { }
}
