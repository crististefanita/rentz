package atf.rentz.discovery;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javax.lang.model.element.Modifier;

/** Resolves source method inheritance after the caller has bound generic parameter types. */
public final class JavaMethodInheritance {
    public record Signature(String name, List<String> parameterTypes) {
        public Signature { parameterTypes = List.copyOf(parameterTypes); }
    }

    public record Owner(String name, String packageName, boolean interfaceType) { }

    public record Method<M>(Owner owner, Signature signature, Set<Modifier> modifiers, M source) {
        public Method { modifiers = Set.copyOf(modifiers); }
    }

    private record MethodKey(Owner owner, Signature signature) { }

    private JavaMethodInheritance() { }

    /** The caller supplies direct parents in declaration order. Class declarations precede interfaces. */
    public static <T, M> List<Method<M>> effective(T root, Function<T, Owner> ownerOf,
            Function<T, List<Method<M>>> declared, Function<T, List<T>> directParents) {
        return effective(root, ownerOf, declared, directParents, new HashSet<>());
    }

    private static <T, M> List<Method<M>> effective(T scope, Function<T, Owner> ownerOf,
            Function<T, List<Method<M>>> declared, Function<T, List<T>> directParents, Set<String> visiting) {
        var owner = ownerOf.apply(scope);
        if (!visiting.add(owner.name())) throw new IllegalArgumentException("TEST-INVENTORY: cyclic type hierarchy");
        try {
            var result = new LinkedHashMap<MethodKey, Method<M>>();
            for (var method : declared.apply(scope)) {
                result.put(new MethodKey(method.owner(), method.signature()), method);
            }
            var parents = new ArrayList<>(directParents.apply(scope));
            parents.sort(java.util.Comparator.comparing(parent -> ownerOf.apply(parent).interfaceType()));
            for (var parent : parents) {
                for (var method : effective(parent, ownerOf, declared, directParents, visiting)) {
                    if (!method.modifiers().contains(Modifier.PRIVATE)
                            && result.values().stream().noneMatch(child -> overrides(child, method))) {
                        result.putIfAbsent(new MethodKey(method.owner(), method.signature()), method);
                    }
                }
            }
            return List.copyOf(result.values());
        } finally {
            visiting.remove(owner.name());
        }
    }

    private static boolean overrides(Method<?> child, Method<?> parent) {
        if (!child.signature().equals(parent.signature()) || child.modifiers().contains(Modifier.PRIVATE)) return false;
        if (parent.owner().interfaceType()) {
            return child.owner().interfaceType() || child.modifiers().contains(Modifier.PUBLIC);
        }
        return parent.modifiers().contains(Modifier.PUBLIC) || parent.modifiers().contains(Modifier.PROTECTED)
                || parent.owner().packageName().equals(child.owner().packageName());
    }
}
