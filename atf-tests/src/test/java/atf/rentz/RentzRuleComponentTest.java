package atf.rentz;

import ro.rentzlab.ai.*;

import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.RegisterExtension;
import ro.rentzlab.core.*;
import ro.rentzlab.core.sequence.SequenceOpening;
import java.nio.file.*;
import java.util.*;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
class RentzRuleComponentTest {
    private static RentzRulePublication.Report report;
    @BeforeAll static void open() throws Exception { report=new RentzRulePublication.Report(); }
    @AfterAll static void close() throws Exception { if(report!=null)report.close(); }
    @RegisterExtension static final ComponentAuditExtension audit=new ComponentAuditExtension(RentzRuleComponentTest.class,context->new RentzRulePublication(report,context.getDisplayName()));
    @Test void configuredProfileHasIndependentLaboratoryIdentity() throws Exception {
        var profile=RuleProfiles.read(Path.of("../config/rentz-score-profiles.yaml"));
        assertEquals(ScoreProfile.laboratory(),profile,"Typed YAML and explicitly provisional Java profile agree");
        assertEquals(25,profile.queenPenalty(),"Rentz Lab queen penalty");
    }
    @Test void totalsPreserveEveryOverlappingPenalty() {
        var cards=List.of(new Card(Card.Suit.DIAMONDS,12),new Card(Card.Suit.HEARTS,13),new Card(Card.Suit.CLUBS,8),new Card(Card.Suit.SPADES,7));
        assertEquals(-155,ScoreProfile.laboratory().trickPoints(Contract.TOTALS,cards,false),"Trick, diamond queen and heart king contribute");
        assertEquals(-310,ScoreProfile.laboratory().trickPoints(Contract.TOTALS,cards,true),"Blind applies once to the completed sum");
    }
    @Test void rentzDoesNotBorrowWhistTrumpOrBiddingRules() {
        var led=new TrickRules.Play(0,new Card(Card.Suit.CLUBS,10));
        assertEquals(0,TrickRules.winner(List.of(led,new TrickRules.Play(1,new Card(Card.Suit.HEARTS,14)),new TrickRules.Play(2,new Card(Card.Suit.DIAMONDS,14)))),"Off-suit aces cannot trump");
        assertEquals(8,Contract.values().length,"Base model contains eight game choices, no trick bids");
    }
    @Test void independentOracleUsesThePublicOpeningPolicyForPassAndCardLegality() {
        for (int players = 3; players <= 6; players++) {
            int openingRank = 15 - players;
            var jackGame = RentzMatch.fromOpeningDeal(deal(players, false), 7,
                    ScoreProfile.laboratory(), 0, SequenceOpening.JACK);
            jackGame.choose(0, Contract.RENTZ, false);
            var beforePass = jackGame.observe(0);
            assertTrue(beforePass.legal().isEmpty(), "No J is held at " + players + " seats");
            jackGame.pass(0);
            OfflineGameAudit.pass(beforePass, jackGame.observe(0));

            var legacyGame = RentzMatch.fromOpeningDeal(deal(players, true), 7,
                    ScoreProfile.laboratory(), 0, SequenceOpening.ACTIVE_MIDDLE);
            legacyGame.choose(0, Contract.RENTZ, false);
            var beforePlay = legacyGame.observe(0);
            assertFalse(beforePlay.legal().isEmpty(), "Legacy midpoint is held at " + players + " seats");
            assertTrue(beforePlay.legal().stream().allMatch(card -> card.rank() == openingRank),
                    "Only the historical opening rank is legal at " + players + " seats");
            var opener = beforePlay.legal().get(0);
            legacyGame.play(0, opener);
            OfflineGameAudit.card(beforePlay, opener, legacyGame.observe(0), ScoreProfile.laboratory());
        }
    }
    @Test void blindCannotBeRequestedAfterSeeingTheHand() {
        var game=new RentzMatch(4,41,ScoreProfile.laboratory());game.reveal(0);var before=game.observe(0);
        assertThrows(IllegalStateException.class,()->game.choose(0,Contract.RENTZ,true),"Blind is a pre-reveal commitment");
        assertEquals(before,game.observe(0),"Refused choice cannot consume the contract");
    }
    @Test void actorReceivesPrivateHandAndOnlyPublicOpponentSizes() {
        var game=new RentzMatch(4,17,ScoreProfile.laboratory());game.choose(0,Contract.WHIST,false);
        var actor=game.observe(2);assertEquals(8,actor.hand().size());assertEquals(List.of(8,8,8,8),actor.handSizes());
        assertTrue(actor.seen().isEmpty(),"No future cards are public before play");
        assertThrows(UnsupportedOperationException.class,()->actor.hand().clear());
    }
    @Test void publicScoreChangesAtTrickSettlementAndKeepsTheBlindCommitment() {
        var game=new RentzMatch(4,17,ScoreProfile.laboratory());game.choose(0,Contract.WHIST,true);
        var initial=game.observe(0);
        for(int action=0;action<3;action++){
            int actor=game.observe(0).turn();game.play(actor,LabPolicy.card(game.observe(actor)));
            assertEquals(List.of(0,0,0,0),game.observe(0).dealPoints(),"Incomplete trick cannot award points");
        }
        int actor=game.observe(0).turn();game.play(actor,LabPolicy.card(game.observe(actor)));
        var settled=game.observe(0);
        assertTrue(settled.blind(),"The public commitment remains visible during the deal");
        assertEquals(20,settled.dealPoints().stream().mapToInt(Integer::intValue).sum(),"One winning trick receives one doubled reward");
        assertEquals(List.of(0,0,0,0),settled.totals(),"Match totals are committed only at deal settlement");
        assertEquals(List.of(0,0,0,0),initial.dealPoints(),"An earlier observation remains a snapshot");
    }
    @Test void invalidYamlCannotSilentlyChangeTheRuleProfile(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        String original=Files.readString(Path.of("../config/rentz-score-profiles.yaml"));
        var variants=List.of(original+"unknown: true\n",original.replace("schemaVersion: 2","schemaVersion: '2'"),
                original.replace("queen: 25","queen: -25"),original.replace("LABORATORY_ONLY","UNREVIEWED"),"", "[]");
        int index=0;
        for(String changed:variants){Path file=folder.resolve("profile-"+(index++)+".yaml");Files.writeString(file,changed);
            assertThrows(IllegalArgumentException.class,()->RuleProfiles.read(file),"Invalid fields, types and unsupported qualification are refused");}
        Path duplicate=folder.resolve("duplicate.yaml");Files.writeString(duplicate,original.replace("queen: 25","queen: 25\n  queen: 30"));
        assertThrows(com.fasterxml.jackson.core.JsonParseException.class,()->RuleProfiles.read(duplicate),"Duplicate keys are rejected by the parser");
        Path multiple=folder.resolve("multiple.yaml");Files.writeString(multiple,original+"\n---\nprofile: laboratory\n");
        assertThrows(IllegalArgumentException.class,()->RuleProfiles.read(multiple),"A second YAML document cannot be silently ignored");
    }
    @Test void laboratoryScoreProfilePreservesLegacyValues(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        Path current = Path.of("../config/rentz-score-profiles.yaml");
        String v2 = Files.readString(current).replace("\r\n", "\n");
        Path legacy = folder.resolve("score-profile-v1.yaml");
        Files.writeString(legacy, v2.replace("schemaVersion: 2", "schemaVersion: 1")
                .replace("status: LABORATORY_ONLY\n", "status: LABORATORY_ONLY\nreferencePresetParity: UNCONFIRMED\n"));
        assertEquals(ScoreProfile.laboratory(), RuleProfiles.read(current));
        assertEquals(RuleProfiles.read(current), RuleProfiles.read(legacy),
                "Legacy metadata has no effect on the executable values");
    }

    @Test void ruleManifestResolvesToLiveImplementationAndTestDeclarations() throws Exception {
        var claims = RuleCatalog.claims(Path.of("../config/rentz-rules.yaml"));
        assertDoesNotThrow(() -> RuleCatalog.verifyBindings(Path.of(".."), claims),
                "Each declaration binds to a public engine API and an existing core test method");
        var chooser = claims.stream().filter(c -> c.id().equals("CHOOSER-LEADS")).findFirst().orElseThrow();
        assertEquals("LAB_RULE_IMPLEMENTED", chooser.status());
        var opening = claims.stream().filter(c -> c.id().equals("SEQUENCE-OPENING-RANK")).findFirst().orElseThrow();
        assertEquals("LAB_RULE_IMPLEMENTED_WITH_LEGACY_REPLAY", opening.status());
        assertEquals("SequenceOpening.rankFor", opening.implementation());
        assertEquals("RentzRulesTest.rentzOpensFromTheUpperMiddleAtEveryTableSize", opening.verification());
        var bad = new RuleCatalog.Claim("BROKEN", "LAB_RULE_IMPLEMENTED",
                "RentzMatch.nonexistentMethod", chooser.verification());
        assertThrows(IllegalArgumentException.class, () -> RuleCatalog.verifyBindings(Path.of(".."), List.of(bad)));
        var badTest = new RuleCatalog.Claim("BROKEN", "LAB_RULE_IMPLEMENTED",
                "RentzMatch.choose", "RentzBoundaryTest.nonexistentCase");
        assertThrows(IllegalArgumentException.class, () -> RuleCatalog.verifyBindings(Path.of(".."), List.of(badTest)));
    }

    @Test void ruleManifestRejectsForeignOwnershipAndDuplicatedClaims(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        String manifest = Files.readString(Path.of("../config/rentz-rules.yaml")).replace("\r\n", "\n");
        var mutations = List.of(
                manifest.replace("owner: RENTZ_LAB", "owner: EXTERNAL"),
                manifest.replace("status: LAB_RULE_IMPLEMENTED\n", "status: VERIFIED_BY_SIMULATOR\n"),
                manifest.replace("id: DECK-RANKS", "id: TABLE-SIZE"),
                manifest.replace("manifestRole: TRACEABILITY_NOT_RUNTIME_INTERPRETER", "manifestRole: RUNTIME_PROFILE"),
                manifest + "externalSource: unsupported\n");
        var file = folder.resolve("rule-manifest.yaml");
        for (String changed : mutations) {
            assertNotEquals(manifest, changed, "The mutation must exercise a real document change");
            Files.writeString(file, changed);
            assertThrows(IllegalArgumentException.class, () -> RuleCatalog.claims(file));
        }
    }

    @Test void ownedTrickRulesKeepTheMandatoryAndTerminalCasesBound() throws Exception {
        var claims = RuleCatalog.claims(Path.of("../config/rentz-rules.yaml"));
        var cases = Map.of("FOLLOW-SUIT-NO-TRUMP", "TrickRules.legal", "HIGHEST-LED-SUIT", "TrickRules.winner",
                "KING-TERMINATION", "RentzMatch.play", "TEN-TERMINATION", "RentzMatch.play",
                "BLIND-LAST-CHOICE", "RentzMatch.choose", "SEQUENCE-MANDATORY-PLAY", "RentzMatch.pass");
        cases.forEach((id, implementation) -> assertTrue(claims.stream().anyMatch(claim -> claim.id().equals(id)
                && claim.status().equals("LAB_RULE_IMPLEMENTED") && claim.implementation().equals(implementation)),
                () -> "Missing local rule binding for " + id));
    }
    @Test void strategyYamlMatchesTheRuntimeBudgetWeightsAndCodeBindings(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        Path file=Path.of("../config/rentz-policy.yaml");
        assertEquals(PolicySettings.defaults(),PolicyInputs.read(file,Path.of("..")),"Executable coefficients and code-bound rule declarations match the runtime factory");
        String original=Files.readString(file);
        for(String changed:List.of(original.replace("worlds: 8","worlds: 0"),original.replace("riskWeight: 0.05","riskWeight: 'NaN'"),original.replace("card: PUBLIC_TACTICAL","card: OMNISCIENT"),original.replace("TacticalPolicy.card","TacticalPolicy.missing"),original+"\n---\na: 1\n")) {
            Path bad=folder.resolve("bad-policy.yaml");Files.writeString(bad,changed);
            assertThrows(IllegalArgumentException.class,()->PolicyInputs.read(bad,Path.of("..")),"Budget, finite weights, public-information policy and live bindings are enforced");
        }
        Path malformed=folder.resolve("malformed-number.yaml");Files.writeString(malformed,original.replace("riskWeight: 0.05","riskWeight: .nan"));
        assertThrows(com.fasterxml.jackson.core.JsonParseException.class,()->PolicyInputs.read(malformed,Path.of("..")),"Parser rejects its malformed numeric representation before typed policy validation");
    }
    @Test void victoryCandidateChangesTheObjectiveAndTacticAtTheSameBudget() throws Exception {
        var reference = PolicySettings.defaults();
        var candidate = PolicyInputs.read(Path.of("../config/rentz-victory-policy.yaml"), Path.of(".."));
        assertEquals(PolicySettings.Objective.MATCH_WIN_LAST_HAND, candidate.objective());
        assertEquals(PolicySettings.Tactic.PUBLIC_CAPTURE_AWARE, candidate.tactic());
        assertEquals(reference.worlds(), candidate.worlds());
        assertEquals(reference.maxTransitions(), candidate.maxTransitions());
    }

    private static OpeningDeal deal(int players, boolean includeLegacyMiddle) {
        var remaining = new ArrayList<>(Card.deck(players));
        var first = new ArrayList<Card>();
        if (includeLegacyMiddle) {
            int rank = 15 - players;
            first.add(remaining.stream().filter(card -> card.rank() == rank).findFirst().orElseThrow());
        }
        for (var card : remaining) {
            if (first.size() == 8) break;
            if ((includeLegacyMiddle || card.rank() != 11) && !first.contains(card)) first.add(card);
        }
        remaining.removeAll(first);
        var hands = new ArrayList<List<Card>>();
        hands.add(List.copyOf(first));
        for (int offset = 0; offset < remaining.size(); offset += 8)
            hands.add(List.copyOf(remaining.subList(offset, offset + 8)));
        return new OpeningDeal(hands);
    }

    @Test void hardDecisionUsesTheSameAllowedObservationForDifferentRealDeals() {
        var scoring=ScoreProfile.laboratory();var first=new ArrayList<List<Card>>();var deck=Card.deck(4);
        for(int seat=0;seat<4;seat++)first.add(new ArrayList<>(deck.subList(seat*8,seat*8+8)));
        var second=new ArrayList<>(first);Collections.swap(second,1,2);
        var a=RentzMatch.fromOpeningDeal(new OpeningDeal(first),10,scoring,0);var b=RentzMatch.fromOpeningDeal(new OpeningDeal(second),9876,scoring,0);a.reveal(0);b.reveal(0);
        var player=new RentzPlayer(RentzPlayer.Difficulty.HARD,scoring,new PolicySettings(2,0.05,3,0.3,2));
        assertEquals(a.observe(0),b.observe(0),"Only real hidden opponent cards and continuation seed differ");
        assertEquals(player.choose(a.observe(0)),player.choose(b.observe(0)),"Same permitted observation produces the same estimate vector and decision");
    }
}
