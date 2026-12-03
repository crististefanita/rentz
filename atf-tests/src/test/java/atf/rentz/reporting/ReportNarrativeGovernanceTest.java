package atf.rentz.reporting;

import atf.rentz.governance.source.GovernanceProject;
import atf.testkit.AtfComponentTest;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.TreeScanner;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Checks authored narrative only; localized UI data and opaque evidence are not translated. */
@AtfComponentTest
class ReportNarrativeGovernanceTest {
    private static final Pattern ROMANIAN_COPY=Pattern.compile("[ăâîșțĂÂÎȘȚ]|\\b(?:Pachet|Dispozitiv|Domeniu)\\b");
    private static final List<String> PRODUCERS=List.of(
            "atf-tests/src/main/java/atf/rentz/OfflineArenaReport.java",
            "atf-tests/src/main/java/atf/rentz/reporting/ComponentSuiteExtentReport.java",
            "atf-tests/src/main/java/atf/rentz/distribution/qualification/ReleaseQualification.java",
            "atf-tests/src/test/java/atf/rentz/RentzRulePublication.java",
            "atf-tests/src/test/java/atf/rentz/android/RentzNativeFlow.java",
            "atf-tests/src/test/java/atf/rentz/android/reporting/RentzUiIntegrationReport.java",
            "atf-tests/src/test/java/atf/rentz/android/reporting/RentzCollectionMotionReport.java",
            "atf-ui-browser/tests/atf/rentz/browser/reporting/RentzWebAcceptanceReport.java");

    @Test void allOwnedReportProducersKeepTheirAuthoredCopyInEnglish() throws Exception {
        var findings=new ArrayList<String>();
        Path root=GovernanceProject.root();
        try(var analysis=atf.governance.jvm.JavaSourceContext.analyze(root,PRODUCERS.stream().map(root::resolve).toList())){
            assertEquals(1,analysis.taskCount(),"Report-copy governance uses one admitted syntax batch");
            for(var source:analysis.sources()) inspect(source.relativePath().toString().replace('\\','/'),source.facts(),findings);
        }
        assertEquals(List.of(),findings,"Authored report copy is English; localized data belongs to evidence, not headings");
    }

    @Test void theActualNarrativeInspectorRejectsAuthoredCopyAndKeepsLocalizedEvidenceSeparate() {
        String invalid="class Report { String heading(){return \"Pachet\";} }";
        var findings=new ArrayList<String>();
        inspect("Report.java",atf.governance.jvm.JavaSourceFacts.parse(invalid),findings);
        assertEquals(1,findings.size());
        findings.clear();
        inspect("Report.java",atf.governance.jvm.JavaSourceFacts.parse(invalid.replace("Pachet","Package")),findings);
        assertEquals(List.of(),findings);
        inspect("RentzNativeFlow.java",atf.governance.jvm.JavaSourceFacts.parse(invalid.replace("heading","decision")),findings);
        assertEquals(List.of(),findings);
        inspect("RentzNativeFlow.java",atf.governance.jvm.JavaSourceFacts.parse(invalid),findings);
        assertEquals(1,findings.size(),"Only the reviewed localized decision method is excluded");
    }

    private static void inspect(String relative,atf.governance.jvm.JavaSourceFacts facts,List<String> findings) {
        new TreeScanner<Void,Void>(){
            @Override public Void visitMethod(MethodTree method,Void unused){
                if(relative.endsWith("RentzNativeFlow.java")&&method.getName().contentEquals("decision"))return null;
                return super.visitMethod(method,unused);
            }
            @Override public Void visitLiteral(LiteralTree literal,Void unused){
                if(literal.getValue() instanceof String text&&ROMANIAN_COPY.matcher(text).find())findings.add(relative+": "+text);
                return super.visitLiteral(literal,unused);
            }
        }.scan(facts.tree(),null);
    }

}
