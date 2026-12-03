package atf.rentz.bindings;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.JavacTask;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import javax.lang.model.element.Modifier;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

/** Source eligibility only: compilation, JUnit discovery and execution remain separate gates. */
public final class TestVerification {
    public enum Framework {
        JUPITER(Set.of("org.junit.jupiter.api.Test", "org.junit.jupiter.params.ParameterizedTest"),
                "unambiguous Jupiter @Test or @ParameterizedTest declaration required"),
        JUNIT4(Set.of("org.junit.Test"), "unambiguous JUnit 4 @Test declaration required");

        private final Set<String> testMarkers;
        private final String missingMarker;

        Framework(Set<String> testMarkers, String missingMarker) {
            this.testMarkers = testMarkers;
            this.missingMarker = missingMarker;
        }
    }

    public record Reference(String rule, Path source, String owner, String method, Framework framework) {
        public Reference(String rule, Path source, String owner, String method) {
            this(rule, source, owner, method, Framework.JUPITER);
        }
    }

    private TestVerification() { }

    public static void requireAll(List<Reference> references) throws IOException {
        if (references.isEmpty()) return;
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("JDK compiler required for test declaration bindings");
        try (var files = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8)) {
            var units = new HashMap<Path, CompilationUnitTree>();
            for (var reference : references) {
                Path source = reference.source().toAbsolutePath().normalize();
                if (!Files.isRegularFile(source)) throw rejected(reference, "source file is missing");
                var unit = units.get(source);
                if (unit == null) {
                    var diagnostics = new DiagnosticCollector<JavaFileObject>();
                    var task = (JavacTask) compiler.getTask(null, files, diagnostics, List.of("-proc:none"), null,
                            files.getJavaFileObjects(source));
                    unit = task.parse().iterator().next();
                    var error = diagnostics.getDiagnostics().stream()
                            .filter(d -> d.getKind() == Diagnostic.Kind.ERROR).findFirst();
                    if (error.isPresent()) throw rejected(reference, "invalid Java syntax at line " + error.get().getLineNumber());
                    units.put(source, unit);
                }
                require(unit, reference);
            }
        }
    }

    private static void require(CompilationUnitTree unit, Reference reference) {
        int separator = reference.owner().lastIndexOf('.');
        String packageName = reference.owner().substring(0, separator);
        String simpleName = reference.owner().substring(separator + 1);
        if (unit.getPackageName() == null || !unit.getPackageName().toString().equals(packageName))
            throw rejected(reference, "package differs from the bound owner");
        var owners = unit.getTypeDecls().stream().filter(ClassTree.class::isInstance).map(ClassTree.class::cast)
                .filter(type -> type.getSimpleName().contentEquals(simpleName)).toList();
        if (owners.size() != 1) throw rejected(reference, "exact top-level owner is missing or ambiguous");
        var owner = owners.getFirst();
        if (owner.getKind() != com.sun.source.tree.Tree.Kind.CLASS || owner.getModifiers().getFlags().contains(Modifier.ABSTRACT))
            throw rejected(reference, "owner must be a concrete test class");
        var methods = owner.getMembers().stream().filter(MethodTree.class::isInstance).map(MethodTree.class::cast)
                .filter(method -> method.getName().contentEquals(reference.method())).toList();
        if (methods.size() != 1) throw rejected(reference, "direct method is missing or overloaded");
        var method = methods.getFirst();
        var flags = method.getModifiers().getFlags();
        if (flags.contains(Modifier.PRIVATE) || flags.contains(Modifier.STATIC) || flags.contains(Modifier.ABSTRACT)
                || method.getBody() == null || method.getReturnType() == null || !method.getReturnType().toString().equals("void"))
            throw rejected(reference, "test method must be an instance void method with a body");
        var framework = reference.framework();
        boolean marked = method.getModifiers().getAnnotations().stream()
                .anyMatch(annotation -> JUnitMethodMarkers.recognizes(unit, owner,
                        annotation.getAnnotationType().toString(), framework.testMarkers));
        if (!marked) throw rejected(reference, framework.missingMarker);
        if (framework == Framework.JUNIT4) requireJUnit4(unit, owner, method, reference);
    }

    private static void requireJUnit4(CompilationUnitTree unit, ClassTree owner, MethodTree method, Reference reference) {
        if (!owner.getModifiers().getFlags().contains(Modifier.PUBLIC)
                || !method.getModifiers().getFlags().contains(Modifier.PUBLIC) || !method.getParameters().isEmpty())
            throw rejected(reference, "JUnit 4 requires a public class and public no-argument method");
        boolean ignored = Stream.concat(owner.getModifiers().getAnnotations().stream(), method.getModifiers().getAnnotations().stream())
                .anyMatch(annotation -> JUnitMethodMarkers.recognizes(unit, owner,
                        annotation.getAnnotationType().toString(), Set.of("org.junit.Ignore")));
        if (ignored) throw rejected(reference, "JUnit 4 method is ignored");
    }

    private static IllegalArgumentException rejected(Reference reference, String reason) {
        return new IllegalArgumentException("Rule " + reference.rule() + ": " + reference.source() + "#"
                + reference.method() + " is not an eligible test declaration: " + reason);
    }
}
