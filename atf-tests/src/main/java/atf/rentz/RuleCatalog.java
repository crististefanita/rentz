package atf.rentz;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import atf.rentz.bindings.TestVerification;
import ro.rentzlab.core.*;
import ro.rentzlab.core.sequence.SequenceOpening;
import ro.rentzlab.ai.*;
import ro.rentzlab.ai.search.DecisionEvaluator;
import ro.rentzlab.ai.search.RolloutBudget;
import ro.rentzlab.ai.tactics.TargetTactics;

/** Audits the Rentz Lab rule manifest and its bindings to implementation and test declarations. */
public final class RuleCatalog {
    private RuleCatalog() { }
    private static final Map<String,Class<?>> IMPLEMENTATIONS=java.util.stream.Stream.of(
            Card.class,Contract.class,OpeningDeal.class,RentzMatch.class,RentzBoard.class,SequenceOpening.class,ScoreProfile.class,TrickRules.class,
            KnowledgeSampler.class,LabPolicy.class,PolicySettings.class,RentzPlayer.class,SearchPolicy.class,TacticalPolicy.class,MatchUtility.class,FullMatchRollout.class,DecisionEvaluator.class,RolloutBudget.class,TargetTactics.class)
            .collect(java.util.stream.Collectors.toUnmodifiableMap(Class::getSimpleName,type->type));
    public record Claim(String id, String status, String implementation, String verification) { }

    private static final Set<String> STATUSES = Set.of(
            "LAB_RULE_IMPLEMENTED", "LAB_RULE_IMPLEMENTED_WITH_LEGACY_REPLAY");

    public static List<Claim> claims(Path file) throws IOException {
        var root = YamlDocuments.read(file);
        fields(root, Set.of("schemaVersion", "domain", "owner", "manifestRole", "claims", "notImplemented"));
        if (integer(root.required("schemaVersion")) != 2 || !text(root, "domain").equals("rentz")
                || !text(root, "owner").equals("RENTZ_LAB")
                || !text(root, "manifestRole").equals("TRACEABILITY_NOT_RUNTIME_INTERPRETER")) {
            throw new IllegalArgumentException("Rentz Lab rule manifest identity");
        }
        var rows = root.required("claims");
        if (!rows.isArray() || rows.isEmpty()) throw new IllegalArgumentException("Claims required");
        var ids = new HashSet<String>();
        var claims = new ArrayList<Claim>();
        for (var node : rows) {
            fields(node, Set.of("id", "status", "rule", "implementation", "verification"));
            String id = text(node, "id");
            String status = text(node, "status");
            if (!id.matches("[A-Z][A-Z0-9-]+") || !ids.add(id) || !STATUSES.contains(status)
                    || text(node, "rule").isBlank()) {
                throw new IllegalArgumentException("Unknown status, duplicate id or empty rule");
            }
            claims.add(new Claim(id, status, text(node, "implementation"), text(node, "verification")));
        }
        var omitted = root.required("notImplemented");
        if (!omitted.isArray() || omitted.isEmpty()) throw new IllegalArgumentException("Explicit scope exclusions required");
        for (var entry : omitted) {
            if (!entry.isTextual() || entry.textValue().isBlank()) throw new IllegalArgumentException("Scope exclusion required");
        }
        return List.copyOf(claims);
    }
    public static void verifyBindings(Path project,List<Claim> claims) throws IOException {
        var references = new ArrayList<TestVerification.Reference>();
        for(var claim:claims) {
            String[] implementation=claim.implementation().split("\\.",-1);
            if(implementation.length<1||implementation.length>2||!implementation[0].matches("[A-Z][A-Za-z0-9]+"))throw new IllegalArgumentException("Implementation binding");
            var type=IMPLEMENTATIONS.get(implementation[0]);
            if(type==null)throw new IllegalArgumentException("Missing class: "+claim.implementation());
            if(implementation.length==2&&Arrays.stream(type.getMethods()).noneMatch(m->m.getName().equals(implementation[1])))throw new IllegalArgumentException("Missing method: "+claim.implementation());
            String[] test=claim.verification().split("\\.",-1);
            if(test.length!=2||!test[0].matches("[A-Z][A-Za-z0-9]+Test")||!test[1].matches("[A-Za-z][A-Za-z0-9]+"))throw new IllegalArgumentException("Test binding");
            Path path=project.resolve("rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/"+test[0]+".java");
            references.add(new TestVerification.Reference(claim.id(), path, "ro.rentzlab.core." + test[0], test[1]));
        }
        TestVerification.requireAll(references);
    }

    private static String text(JsonNode node,String name){var value=node.required(name);if(!value.isTextual())throw new IllegalArgumentException("Text required: "+name);return value.textValue();}
    private static int integer(JsonNode node){if(!node.isIntegralNumber()||!node.canConvertToInt())throw new IllegalArgumentException("Integer required");return node.intValue();}
    private static void fields(JsonNode node,Set<String> expected){if(node==null||!node.isObject())throw new IllegalArgumentException("Object required");var actual=new HashSet<String>();node.fieldNames().forEachRemaining(actual::add);if(!actual.equals(expected))throw new IllegalArgumentException("Unexpected or missing fields: "+actual);}
}
