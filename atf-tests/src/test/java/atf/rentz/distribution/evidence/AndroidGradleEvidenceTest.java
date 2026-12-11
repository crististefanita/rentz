package atf.rentz.distribution.evidence;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static atf.rentz.distribution.evidence.ReleaseEvidenceFiles.sha256;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfComponentTest
class AndroidGradleEvidenceTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String COMMIT = "a".repeat(40);
    private static final String INPUT = "b".repeat(64);
    private static final String SOURCE = "c".repeat(64);
    private static final String XML = """
            <testsuite name="example.SampleTest" tests="1" failures="0" errors="0" skipped="0">
              <testcase name="passes" classname="example.SampleTest"/>
            </testsuite>
            """;
    @TempDir Path temp;

    @Test void reusesEachTaskFromItsOwnOriginalEvidence() throws Exception {
        var fixture = fixture();
        assertEquals(2, AndroidGradleEvidence.verify(fixture.checkout(), fixture.signed(), fixture.build(),
                fixture.component(), fixture.ui()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"original-xml", "signed-xml", "log", "decision", "origin", "input"})
    void rejectsLostOrDriftingEvidence(String change) throws Exception {
        var fixture = fixture();
        switch (change) {
            case "original-xml" -> Files.delete(fixture.regression().resolve("TEST-example.SampleTest.xml"));
            case "signed-xml" -> Files.writeString(fixture.signed().resolve("tests/app/TEST-example.SampleTest.xml"),
                    XML.replace("passes", "fails_"));
            case "log" -> Files.writeString(fixture.signed().resolve("build.log"), "BUILD SUCCESSFUL\n");
            case "decision", "input", "origin" -> {
                var seal = (ObjectNode) JSON.readTree(fixture.signed().resolve("gradle-test-evidence.json").toFile());
                var row = (ObjectNode) seal.path("tasks").get(0);
                if (change.equals("decision")) row.put("decision", "EXECUTED");
                if (change.equals("input")) {
                    row.put("inputsSha256", "d".repeat(64));
                    row.put("decisionSha256", writeDecision(fixture.signed(), "app", "REUSED", "d".repeat(64)));
                }
                if (change.equals("origin")) ((ObjectNode) row.path("origin")).put("run", fixture.ui().toString());
                fixture.build().put("gradleTestEvidenceSha256", write(fixture.signed().resolve("gradle-test-evidence.json"), seal));
            }
            default -> throw new IllegalArgumentException(change);
        }
        assertThrows(IOException.class, () -> AndroidGradleEvidence.verify(fixture.checkout(), fixture.signed(),
                fixture.build(), fixture.component(), fixture.ui()));
    }

    private Fixture fixture() throws Exception {
        Path checkout = Files.createDirectory(temp.resolve("checkout"));
        Path regression = Files.createDirectory(temp.resolve("android-jvm"));
        Path ui = Files.createDirectory(temp.resolve("ui"));
        Path signed = Files.createDirectory(temp.resolve("signed"));
        for (Path run : new Path[]{regression, ui, signed}) {
            String manifest = run.equals(regression) ? "source.json" : "source-identity.json";
            Files.writeString(run.resolve(manifest), "[{\"path\":\"app/build.gradle\",\"sha256\":\"" + SOURCE + "\"}]");
        }
        var appSeal = seal(regression, "gradle.log");
        task(appSeal, regression, "app", "EXECUTED", regression, null);
        var appOrigin = producer(regression, "result.json", appSeal);
        var uiSeal = seal(ui, "build.log");
        task(uiSeal, ui, "app", "EXECUTED", ui.resolve("tests/app"), null);
        task(uiSeal, ui, "game-core", "EXECUTED", ui.resolve("tests/game-core"), null);
        var coreOrigin = producer(ui, "ui-sanity-build-qualification.json", uiSeal);
        var signedSeal = seal(signed, "build.log");
        task(signedSeal, signed, "app", "REUSED", signed.resolve("tests/app"), appOrigin);
        task(signedSeal, signed, "game-core", "REUSED", signed.resolve("tests/game-core"), coreOrigin);
        var build = JSON.createObjectNode().put("sourceCommit", COMMIT)
                .put("gradleTestEvidenceSha256", finishSeal(signed, signedSeal));
        var tests = build.putArray("tests");
        for (var entry : signedSeal.path("tasks")) tests.add(entry.path("xml").get(0));
        return new Fixture(checkout, regression, ui, signed, build,
                JSON.createObjectNode().put("androidJvm", regression.toString()));
    }

    private ObjectNode seal(Path run, String log) throws IOException {
        Files.createDirectory(run.resolve("gradle-tests"));
        var seal = JSON.createObjectNode().put("schemaVersion", 1).put("sourceCommit", COMMIT)
                .put("log", log).put("sourceFingerprint", sha256(("app/build.gradle\t" + SOURCE + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        seal.putArray("tasks");
        return seal;
    }

    private void task(ObjectNode seal, Path run, String module, String decision, Path xmlDir, ObjectNode origin) throws IOException {
        Files.createDirectories(xmlDir);
        Path xmlFile = xmlDir.resolve("TEST-example.SampleTest.xml");
        Files.writeString(xmlFile, XML);
        var task = ((com.fasterxml.jackson.databind.node.ArrayNode) seal.path("tasks")).addObject().put("module", module)
                .put("task", taskName(module)).put("decision", decision).put("inputsSha256", INPUT)
                .put("decisionSha256", writeDecision(run, module, decision, INPUT));
        task.set("origin", origin);
        task.putArray("xml").addObject().put("module", module).put("name", "example.SampleTest").put("tests", 1)
                .put("file", xmlFile.getFileName().toString()).put("sha256", sha256(Files.readAllBytes(xmlFile)));
    }

    private String writeDecision(Path run, String module, String decision, String hash) throws IOException {
        return write(run.resolve("gradle-tests/" + module + ".json"),
                JSON.createObjectNode().put("task", taskName(module)).put("decision", decision).put("inputsSha256", hash));
    }

    private ObjectNode producer(Path run, String file, ObjectNode seal) throws IOException {
        String digest = finishSeal(run, seal);
        String receipt = write(run.resolve(file), JSON.createObjectNode().put("status", "PASS")
                .put("gradleTestEvidenceSha256", digest).put("sourceCommit", COMMIT));
        return JSON.createObjectNode().put("run", run.toString()).put("receiptSha256", receipt).put("sealSha256", digest);
    }

    private String finishSeal(Path run, ObjectNode seal) throws IOException {
        var log = new StringBuilder();
        for (var task : seal.path("tasks")) {
            log.append("> Task ").append(task.path("task").asText());
            if ("REUSED".equals(task.path("decision").asText())) log.append(" SKIPPED");
            log.append('\n');
        }
        Path path = run.resolve(seal.path("log").asText());
        Files.writeString(path, log.append("BUILD SUCCESSFUL\n"));
        seal.put("logSha256", sha256(Files.readAllBytes(path)));
        return write(run.resolve("gradle-test-evidence.json"), seal);
    }

    private static String taskName(String module) {
        return module.equals("app") ? ":app:testDebugUnitTest" : ":game-core:test";
    }

    private String write(Path file, ObjectNode object) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(object);
        Files.write(file, bytes);
        return sha256(bytes);
    }

    private record Fixture(Path checkout, Path regression, Path ui, Path signed, ObjectNode build, ObjectNode component) { }
}
