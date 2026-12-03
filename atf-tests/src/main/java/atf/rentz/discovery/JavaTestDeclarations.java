package atf.rentz.discovery;

import atf.governance.jvm.JavaSourceParser;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.element.Modifier;

/** Syntax-only JDK parsing; no compilation, annotation processing or application-class loading. */
final class JavaTestDeclarations {
    record Method(String name, List<String> parameters, Map<String, String> variables,
                  Set<Modifier> modifiers, List<String> annotations, boolean body) { }
    record Type(String name, Tree.Kind kind, Set<Modifier> modifiers, List<String> annotations,
                List<Method> methods, List<Type> nested, String annotationSource,
                Map<String, List<String>> selectors, List<String> parents, Map<String, String> variables) {
        boolean concrete() {
            return (kind == Tree.Kind.CLASS || kind == Tree.Kind.RECORD || kind == Tree.Kind.ENUM)
                    && !modifiers.contains(Modifier.ABSTRACT);
        }
    }

    record Unit(String packageName, Map<String, String> imports, List<String> wildcards,
                String header, List<Type> types) {
        String qualified(String name, Map<String, String> known) {
            if (name.contains(".")) {
                int split = name.indexOf('.');
                String head = name.substring(0, split);
                if (imports.containsKey(head)) return imports.get(head) + name.substring(split);
                String local = packageName.isEmpty() ? name : packageName + "." + name;
                if (known.containsKey(local)) return local;
                var matches = wildcards.stream().map(prefix -> prefix + "." + name)
                        .filter(known::containsKey).distinct().toList();
                if (matches.size() > 1) throw new IllegalArgumentException("GOV-ANNOTATION-AMBIGUOUS: " + name);
                return matches.isEmpty() ? name : matches.getFirst();
            }
            if (imports.containsKey(name)) return imports.get(name);
            String local = packageName.isEmpty() ? name : packageName + "." + name;
            if (known.containsKey(local)) return local;
            var matches = wildcards.stream().map(prefix -> prefix + "." + name).filter(known::containsKey).distinct().toList();
            if (matches.size() > 1) throw new IllegalArgumentException("GOV-ANNOTATION-AMBIGUOUS: " + name);
            return matches.isEmpty() ? local : matches.getFirst();
        }
    }

    private JavaTestDeclarations() { }

    static Unit parse(String source) {
        try (var parser = new JavaSourceParser()) {
            return describe(parser.parse(source));
        }
    }

    static List<Unit> parseAll(List<String> sources) {
        try (var parser = new JavaSourceParser()) {
            return sources.stream().map(source -> describe(parser.parse(source))).toList();
        }
    }

    static Unit describe(CompilationUnitTree tree) {
        String owner = tree.getPackageName() == null ? "" : tree.getPackageName().toString();
        var imports = new LinkedHashMap<String, String>();
        var wildcards = new ArrayList<String>();
        StringBuilder header = new StringBuilder(owner.isEmpty() ? "" : "package " + owner + ";\n");
        for (var declaration : tree.getImports()) {
            if (declaration.isStatic()) continue;
            String name = declaration.getQualifiedIdentifier().toString();
            header.append(declaration).append('\n');
            if (name.endsWith(".*")) wildcards.add(name.substring(0, name.length() - 2));
            else if (imports.putIfAbsent(name.substring(name.lastIndexOf('.') + 1), name) != null)
                throw new IllegalArgumentException("GOV-ANNOTATION-AMBIGUOUS: duplicate type import");
        }
        var types = tree.getTypeDecls().stream().filter(ClassTree.class::isInstance)
                .map(ClassTree.class::cast).map(JavaTestDeclarations::describe).toList();
        return new Unit(owner, Map.copyOf(imports), List.copyOf(wildcards), header.toString(), types);
    }

    private static Type describe(ClassTree tree) {
        var annotations = tree.getModifiers().getAnnotations().stream().map(value -> value.getAnnotationType().toString()).toList();
        var methods = new ArrayList<Method>();
        var nested = new ArrayList<Type>();
        for (var member : tree.getMembers()) {
            if (member instanceof MethodTree method && method.getReturnType() != null)
                methods.add(new Method(method.getName().toString(),
                        method.getParameters().stream().map(p -> typeName(p.getType())).toList(),
                        variables(method.getTypeParameters()), Set.copyOf(method.getModifiers().getFlags()),
                        method.getModifiers().getAnnotations().stream().map(value -> value.getAnnotationType().toString()).toList(),
                        method.getBody() != null));
            else if (member instanceof ClassTree type) nested.add(describe(type));
        }
        var parents = new ArrayList<String>();
        if (tree.getExtendsClause() != null) parents.add(tree.getExtendsClause().toString());
        tree.getImplementsClause().forEach(parent -> parents.add(parent.toString()));
        return new Type(tree.getSimpleName().toString(), tree.getKind(), Set.copyOf(tree.getModifiers().getFlags()),
                annotations, List.copyOf(methods), List.copyOf(nested), tree.getKind() == Tree.Kind.ANNOTATION_TYPE ? tree.toString() : "",
                selectors(tree), List.copyOf(parents), variables(tree.getTypeParameters()));
    }

    private static Map<String, String> variables(List<? extends com.sun.source.tree.TypeParameterTree> parameters) {
        var result = new LinkedHashMap<String, String>();
        parameters.forEach(p -> result.put(p.getName().toString(), p.getBounds().isEmpty()
                ? "java.lang.Object" : typeName(p.getBounds().getFirst())));
        return java.util.Collections.unmodifiableMap(result);
    }
    private static String typeName(Tree tree) {
        if (tree instanceof com.sun.source.tree.AnnotatedTypeTree annotated) return typeName(annotated.getUnderlyingType());
        if (tree instanceof com.sun.source.tree.ArrayTypeTree array) return typeName(array.getType()) + "[]";
        if (tree instanceof com.sun.source.tree.ParameterizedTypeTree parameterized) return typeName(parameterized.getType());
        return tree.toString();
    }

    private static Map<String, List<String>> selectors(ClassTree tree) {
        var result = new LinkedHashMap<String, List<String>>();
        for (var annotation : tree.getModifiers().getAnnotations()) {
            String name = annotation.getAnnotationType().toString().replaceAll(".*\\.", "");
            if (!Set.of("SelectPackages", "SelectClasses", "IncludeTags", "IncludeEngines",
                    "IncludeClassNamePatterns", "ExcludeTags", "ExcludePackages", "ExcludeClassNamePatterns").contains(name)) continue;
            var values = new ArrayList<String>();
            for (var argument : annotation.getArguments()) selectorValues(argument, values);
            if (result.put(name, List.copyOf(values)) != null) throw new IllegalArgumentException("Duplicate suite selector: " + name);
        }
        return Map.copyOf(result);
    }
    private static void selectorValues(com.sun.source.tree.ExpressionTree expression, List<String> values) {
        if (expression instanceof com.sun.source.tree.AssignmentTree named) selectorValues(named.getExpression(), values);
        else if (expression instanceof com.sun.source.tree.NewArrayTree array) {
            if (array.getInitializers() != null) array.getInitializers().forEach(value -> selectorValues(value, values));
        } else if (expression instanceof com.sun.source.tree.LiteralTree literal && literal.getValue() instanceof String value) values.add(value);
        else if (expression instanceof com.sun.source.tree.MemberSelectTree member && member.getIdentifier().contentEquals("class")) values.add(member.getExpression().toString());
        else throw new IllegalArgumentException("Suite selector requires explicit string or class literals: " + expression);
    }
}
