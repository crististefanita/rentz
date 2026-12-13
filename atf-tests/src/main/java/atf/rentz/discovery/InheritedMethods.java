package atf.rentz.discovery;

import com.sun.source.tree.Tree;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.lang.model.element.Modifier;

/** Binds the source graph and Jupiter annotation policy to Java method inheritance. */
final class InheritedMethods {
    private record Scope(TestHierarchy.Declaration declaration, Map<String, String> variables) {
        JavaMethodInheritance.Owner owner() {
            return new JavaMethodInheritance.Owner(declaration.name(), declaration.unit().packageName(),
                    declaration.type().kind() == Tree.Kind.INTERFACE);
        }
    }

    record Resolved(TestHierarchy.Declaration owner, JavaTestDeclarations.Method method) {
        boolean runnable(AnnotationGraph annotations) {
            return method.body() && !method.modifiers().contains(Modifier.PRIVATE)
                    && !method.modifiers().contains(Modifier.STATIC)
                    && !annotations.resolve(method.annotations(), owner.unit(), AnnotationGraph.METHODS).isEmpty();
        }
    }

    static List<Resolved> effective(TestHierarchy graph, TestHierarchy.Declaration type, boolean strict) {
        var variables = new LinkedHashMap<String, String>();
        type.type().variables().forEach((name, bound) -> variables.put(name, graph.symbol(bound, type, variables)));
        return JavaMethodInheritance.effective(new Scope(type, variables), Scope::owner,
                scope -> declared(graph, scope),
                scope -> graph.parents(scope.declaration(), scope.variables(), strict).stream()
                        .map(parent -> new Scope(parent.declaration(), parent.variables())).toList())
                .stream().map(JavaMethodInheritance.Method::source).toList();
    }

    private static List<JavaMethodInheritance.Method<Resolved>> declared(TestHierarchy graph, Scope scope) {
        var type = scope.declaration();
        var owner = scope.owner();
        return type.type().methods().stream().map(method -> {
            var parameters = new LinkedHashMap<>(scope.variables());
            method.variables().forEach((name, bound) -> parameters.put(name, graph.symbol(bound, type, parameters)));
            var signature = new JavaMethodInheritance.Signature(method.name(),
                    method.parameters().stream().map(parameter -> graph.symbol(parameter, type, parameters)).toList());
            return new JavaMethodInheritance.Method<>(owner, signature, method.modifiers(), new Resolved(type, method));
        }).toList();
    }
}
