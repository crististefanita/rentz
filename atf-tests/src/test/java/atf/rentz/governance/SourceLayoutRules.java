package atf.rentz.governance;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceRules;
import atf.governance.packages.PackageCohesionRules;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class SourceLayoutRules {
    private static final Pattern COLLECTION_FACTORY =
            Pattern.compile("\\b(?:List|Set|Map)\\s*\\.\\s*(?:of|copyOf|ofEntries)\\s*\\(");

    private SourceLayoutRules() {
    }

    static List<String> inspect(Path relative, JavaSourceFacts facts, List<String> forbidden) {
        Path directory = relative.getParent();
        String expectedPackage = directory == null ? "" : directory.toString().replace('\\', '.').replace('/', '.');
        var observed = JavaSourceRules.observe(facts, expectedPackage, forbidden);
        var result = new ArrayList<String>();
        if (observed.packageName().isEmpty()) result.add("GOV-PACKAGE-MISSING");
        else if (!observed.packageMatches()) result.add("GOV-PACKAGE-PATH");
        observed.duplicateImports().forEach(name -> result.add("GOV-DUPLICATE-IMPORT: " + name));
        observed.forbiddenReferences().forEach(name -> result.add("GOV-BOUNDARY:" + name));
        return result;
    }

    static List<PackageCohesionRules.Finding> cohesion(Map<String, List<String>> packages, int limit) {
        if (limit != 8) throw new IllegalArgumentException("The inherited cohesion limit is eight; no package waivers");
        return PackageCohesionRules.check(packages, limit, Map.of());
    }

    static boolean usesUnsupportedCollectionFactory(JavaSourceFacts facts) {
        return COLLECTION_FACTORY.matcher(facts.codeOnly()).find();
    }

    static List<Path> uncovered(Path project, List<Path> roots, List<Path> excluded) throws IOException {
        var result = new ArrayList<Path>();
        Files.walkFileTree(project, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) {
                return excluded.stream().anyMatch(directory::startsWith)
                        ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (file.toString().endsWith(".java") && roots.stream().noneMatch(file::startsWith)) result.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
        return result;
    }
}
