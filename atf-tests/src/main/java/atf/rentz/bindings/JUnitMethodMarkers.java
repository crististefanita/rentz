package atf.rentz.bindings;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import java.util.List;
import java.util.Set;

/** Resolves the closed declaration vocabulary without treating foreign or shadowed names as Jupiter. */
final class JUnitMethodMarkers {
    private JUnitMethodMarkers() { }

    static boolean recognizes(CompilationUnitTree unit, ClassTree owner, String name, Set<String> supported) {
        String first = name.contains(".") ? name.substring(0, name.indexOf('.')) : name;
        if (shadows(unit, owner, first)) return false;
        if (name.contains(".")) {
            boolean importedRoot = unit.getImports().stream()
                    .anyMatch(entry -> entry.getQualifiedIdentifier().toString().endsWith("." + first));
            return !importedRoot && supported.contains(name);
        }
        if (unit.getImports().stream().anyMatch(entry -> entry.isStatic()
                && entry.getQualifiedIdentifier().toString().endsWith("." + name))) return false;
        List<String> imports = unit.getImports().stream().filter(entry -> !entry.isStatic())
                .map(entry -> entry.getQualifiedIdentifier().toString()).toList();
        var explicit = imports.stream().filter(entry -> entry.endsWith("." + name)).distinct().toList();
        if (!explicit.isEmpty()) return explicit.size() == 1 && supported.contains(explicit.getFirst());
        boolean unknownStaticWildcard = unit.getImports().stream().filter(entry -> entry.isStatic())
                .map(entry -> entry.getQualifiedIdentifier().toString())
                .anyMatch(entry -> entry.endsWith(".*") && !entry.equals("org.junit.jupiter.api.Assertions.*") && !entry.equals("org.junit.Assert.*"));
        if (unknownStaticWildcard) return false;
        var wildcards = imports.stream().filter(entry -> entry.endsWith(".*"))
                .map(entry -> entry.substring(0, entry.length() - 2)).distinct().toList();
        var candidates = wildcards.stream().filter(pkg -> supported.contains(pkg + "." + name)).toList();
        return candidates.size() == 1 && wildcards.stream()
                .allMatch(pkg -> pkg.equals(candidates.getFirst()) || pkg.startsWith("java."));
    }

    private static boolean shadows(CompilationUnitTree unit, ClassTree owner, String name) {
        return unit.getTypeDecls().stream().anyMatch(tree -> tree instanceof ClassTree type && type.getSimpleName().contentEquals(name))
                || owner.getMembers().stream().anyMatch(tree -> tree instanceof ClassTree type && type.getSimpleName().contentEquals(name));
    }
}
