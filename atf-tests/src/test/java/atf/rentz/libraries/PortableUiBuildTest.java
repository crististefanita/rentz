package atf.rentz.libraries;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class PortableUiBuildTest {
    private static final Pattern NATIVE_COORDINATE = Pattern.compile(
            "ro[.]cardtable:card-table-ui:(?:0|[1-9][0-9]*)[.](?:0|[1-9][0-9]*)(?:[.](?:0|[1-9][0-9]*))?");
    private static final String SHARED_CORE_PREFIX = "whist-lab-app/card-table-core/src/main/";
    @Test void androidAndBrowserPinEverySharedCoreSourceFromTheSameProducerSnapshot() throws Exception {
        Path root = LibraryAdoptionTest.root();
        var json = new ObjectMapper();
        var android = nativeReceipt(root, json);
        var browser = json.readTree(root.resolve("atf-ui-browser/lib/browser-build.json").toFile());
        sameInputs(android, browser);
        var provenance = json.readTree(root.resolve("rentz-lab-app/ui-library/provenance.json").toFile());
        assertEquals(provenance.required("producerCommit").asText(), browser.required("sourceCommit").asText(),
                "Android and Browser exports must identify the same producer snapshot");
        assertEquals(provenance.required("producerSourceFingerprint").asText(), android.required("inputSha256").asText(),
                "The native producer inventory must match the fingerprint admitted by provenance");
        assertEquals(packagedCoreSources(root, json), sharedCoreInputs(android),
                "Both adapters must qualify the exact shared production source bytes in the admitted core archive");
    }

    @Test void currentBrowserReceiptIsTheVersionedReceiptBeingAdopted() throws Exception {
        Path root = LibraryAdoptionTest.root();
        assertArrayEquals(Files.readAllBytes(root.resolve("atf-ui-browser/lib/browser-build-0.6.json")),
                Files.readAllBytes(root.resolve("atf-ui-browser/lib/browser-build.json")),
                "The runnable Browser receipt must be byte-identical to the versioned adoption record");
    }
    @Test void onlyManifestedUiFilesAreKeptInTheCheckout() throws Exception {
        Path root = LibraryAdoptionTest.root();
        var json = new ObjectMapper();
        Path android = root.resolve("rentz-lab-app/ui-library");
        Path browser = root.resolve("atf-ui-browser/lib");
        var androidPin = json.readTree(android.resolve("provenance.json").toFile());
        var browserPin = json.readTree(browser.resolve("browser-build.json").toFile());
        assertAll(
                () -> assertLibraryInventory(android, androidPin, "README.md", "provenance.json"),
                () -> assertLibraryInventory(browser, browserPin, "browser-build.json",
                        "browser-build-" + browserPin.required("version").asText() + ".json"));
    }

    private static void assertLibraryInventory(Path library, JsonNode manifest, String... descriptors) throws Exception {
        var expected = new TreeSet<>(List.of(descriptors));
        for (var file : manifest.required("files")) {
            String path = file.required("path").asText();
            assertTrue(expected.add(path), "Repeated file in UI package inventory: " + path);
        }
        try (var files = Files.walk(library)) {
            var actual = new TreeSet<String>();
            files.filter(file -> !Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS))
                    .map(file -> library.relativize(file).toString().replace('\\', '/')).forEach(actual::add);
            assertEquals(expected, actual, "Only the admitted UI package belongs under " + library.getFileName());
        }
    }

    @Test void changingAnySharedCoreSourceCannotPassCrossPlatformQualification() throws Exception {
        Path root = LibraryAdoptionTest.root();
        var json = new ObjectMapper();
        var android = nativeReceipt(root, json);
        var browser = json.readTree(root.resolve("atf-ui-browser/lib/browser-build.json").toFile());
        sameInputs(android, browser);
        for (String path : sharedCoreInputs(browser).keySet()) {
            var changed = browser.deepCopy();
            var input = java.util.stream.StreamSupport.stream(changed.required("inputs").spliterator(), false)
                    .filter(row -> path.equals(row.required("path").asText())).findFirst().orElseThrow();
            ((ObjectNode) input).put("sha256", "0".repeat(64));
            assertThrows(AssertionError.class, () -> sameInputs(android, changed),
                    "A changed shared core source cannot pass by keeping the library version: " + path);
        }
    }

    private static JsonNode nativeReceipt(Path root, ObjectMapper json) throws Exception {
        Path repository = root.resolve("rentz-lab-app/ui-library");
        var pin = json.readTree(repository.resolve("provenance.json").toFile());
        String coordinate = pin.required("coordinate").asText();
        assertTrue(NATIVE_COORDINATE.matcher(coordinate).matches(), "Explicit native coordinate");
        String relative = "ro/cardtable/card-table-ui/" + coordinate.substring(coordinate.lastIndexOf(':') + 1) + "/card-ui-build.json";
        var hashes = java.util.stream.StreamSupport.stream(pin.required("files").spliterator(), false)
                .filter(row -> relative.equals(row.required("path").asText())).toList();
        assertEquals(1, hashes.size(), "The admitted native build receipt must be pinned exactly once");
        byte[] bytes = Files.readAllBytes(repository.resolve(relative));
        assertEquals(hashes.getFirst().required("sha256").asText(),
                java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes)),
                "Read the exact native producer receipt");
        var receipt = json.readTree(bytes);
        assertEquals(coordinate, receipt.required("coordinate").asText(), "The receipt belongs to the admitted native version");
        return receipt;
    }

    @Test void numericMinorVersionsDoNotAdmitDynamicOrForeignCoordinates(
            @org.junit.jupiter.api.io.TempDir Path fixture) throws Exception {
        var json = new ObjectMapper();
        Path repository = fixture.resolve("rentz-lab-app/ui-library");
        Files.createDirectories(repository);
        for (String version : List.of("0.+", "LATEST", "[0.2,)", "0.2-SNAPSHOT", "00.2", "0.02", "0.2/../other")) {
            var pin = json.createObjectNode().put("coordinate", "ro.cardtable:card-table-ui:" + version);
            json.writeValue(repository.resolve("provenance.json").toFile(), pin);
            var error = assertThrows(AssertionError.class, () -> nativeReceipt(fixture, json), version);
            assertTrue(error.getMessage().contains("Explicit native coordinate"),
                    "Reject the unpinned version before accessing a receipt: " + version);
        }
        assertTrue(NATIVE_COORDINATE.matcher("ro.cardtable:card-table-ui:0.1.24").matches(),
                "Historical exact patch coordinates remain valid");
    }

    @Test void nativeBuildReceiptCannotBeUnpinnedOrReplaced(@org.junit.jupiter.api.io.TempDir Path fixture) throws Exception {
        Path root = LibraryAdoptionTest.root(), repository = fixture.resolve("rentz-lab-app/ui-library");
        Files.createDirectories(repository);
        var json = new ObjectMapper();
        var pin = (ObjectNode) json.readTree(root.resolve("rentz-lab-app/ui-library/provenance.json").toFile());
        var missing = pin.deepCopy();
        missing.putArray("files");
        json.writeValue(repository.resolve("provenance.json").toFile(), missing);
        assertThrows(AssertionError.class, () -> nativeReceipt(fixture, json), "A version alone cannot identify its source receipt");
        json.writeValue(repository.resolve("provenance.json").toFile(), pin);
        String relative = java.util.stream.StreamSupport.stream(pin.required("files").spliterator(), false)
                .map(row -> row.required("path").asText()).filter(path -> path.endsWith("/card-ui-build.json"))
                .findFirst().orElseThrow();
        Path target = repository.resolve(relative);
        Files.createDirectories(target.getParent());
        byte[] original = Files.readAllBytes(root.resolve("rentz-lab-app/ui-library").resolve(relative));
        Files.write(target, original);
        assertEquals(pin.required("coordinate").asText(), nativeReceipt(fixture, json).required("coordinate").asText(),
                "The exact original receipt remains valid");
        Files.writeString(target, new String(original, java.nio.charset.StandardCharsets.UTF_8) + " ");
        assertThrows(AssertionError.class, () -> nativeReceipt(fixture, json), "Even valid JSON cannot replace the pinned receipt bytes");
    }
    private static void sameInputs(JsonNode android, JsonNode browser) {
        var androidSources = sharedCoreInputs(android);
        var browserSources = sharedCoreInputs(browser);
        assertFalse(androidSources.isEmpty(), "Android receipt must inventory shared UI core sources");
        assertEquals(androidSources.keySet(), browserSources.keySet(), "Both adapters must inventory the same shared UI core source paths");
        for (String path : androidSources.keySet()) {
            assertEquals(androidSources.get(path), browserSources.get(path),
                    "Android and browser must pin the same bytes for " + path);
        }
    }
    private static Map<String, String> sharedCoreInputs(JsonNode receipt) {
        var sources = new LinkedHashMap<String, String>();
        for (var input : receipt.required("inputs")) {
            String path = input.required("path").asText();
            if (path.startsWith(SHARED_CORE_PREFIX)) {
                String previous = sources.putIfAbsent(path, input.required("sha256").asText());
                assertNull(previous, "Duplicate shared core source in receipt: " + path);
            }
        }
        return sources;
    }

    private static Map<String, String> packagedCoreSources(Path root, ObjectMapper json) throws Exception {
        Path repository = root.resolve("rentz-lab-app/ui-library");
        var provenance = json.readTree(repository.resolve("provenance.json").toFile());
        String coordinate = provenance.required("coreCoordinate").asText();
        assertTrue(coordinate.matches("ro[.]cardtable:card-table-core:0[.]3"), "Explicit admitted core coordinate");
        String version = coordinate.substring(coordinate.lastIndexOf(':') + 1);
        String relative = "ro/cardtable/card-table-core/" + version + "/card-table-core-" + version + "-sources.jar";
        var pins = java.util.stream.StreamSupport.stream(provenance.required("files").spliterator(), false)
                .filter(row -> relative.equals(row.required("path").asText())).toList();
        assertEquals(1, pins.size(), "The core source archive must be pinned exactly once");
        Path archive = repository.resolve(relative);
        assertEquals(pins.getFirst().required("sha256").asText(), hash(Files.readAllBytes(archive)),
                "The source archive must match the consumer's admitted provenance");

        var sources = new LinkedHashMap<String, String>();
        try (var jar = new JarFile(archive.toFile())) {
            for (var entries = jar.entries(); entries.hasMoreElements();) {
                var entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".java")) continue;
                String path = SHARED_CORE_PREFIX + "java/" + entry.getName();
                try (var input = jar.getInputStream(entry)) {
                    assertNull(sources.putIfAbsent(path, hash(input.readAllBytes())), "Duplicate source archive entry: " + path);
                }
            }
        }
        assertFalse(sources.isEmpty(), "The admitted source archive must contain production Java sources");
        return sources;
    }

    private static String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    @Test void pagesWorkflowCoversEveryDeclaredPortableNativeJavaInput() throws Exception {
        Path root = LibraryAdoptionTest.root();
        String starter = Files.readString(root.resolve("atf-ui-browser/Start-RentzBrowser.ps1"));
        var imported = Pattern.compile("Join-Path \\$checkout '([^']+\\.java)'").matcher(starter).results().map(m -> m.group(1)).toList();
        assertTrue(imported.size() >= 10, "The source inventory cannot pass as an empty scan");
        String workflow = Files.readString(root.resolve(".github/workflows/rentz-pages.yml"));
        String paths = workflow.substring(workflow.indexOf("    paths:"), workflow.indexOf("  workflow_dispatch:"));
        var filters = Pattern.compile("(?m)^      - ([^\\r\\n]+)$").matcher(paths).results().map(m -> m.group(1).strip()).toList();
        assertEquals(List.of(), uncovered(imported, filters), "Changing any compiled native projection must qualify and rebuild WEB");
    }
    @Test void aProfileOnlyTriggerCannotAdmitScoreOrTableProjectionChanges() {
        var inputs = List.of("rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/score/RentzScoreContent.java",
                "rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/table/RentzTableContent.java");
        var old = List.of("atf-ui-browser/**", "rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/DisplayName.java");
        assertEquals(inputs, uncovered(inputs, old), "Both consumer-owned projections need an explicit trigger");
    }
    private static List<String> uncovered(List<String> inputs, List<String> filters) {
        var matchers = filters.stream().map(filter -> FileSystems.getDefault().getPathMatcher("glob:" + filter)).toList();
        return inputs.stream().filter(path -> matchers.stream().noneMatch(matcher -> matcher.matches(Path.of(path)))).toList();
    }
}
