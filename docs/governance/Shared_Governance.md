# Shared governance in Rentz

## At a glance

Rentz consumes the common governance library as a binary. Shared mechanisms inspect evidence; local policies decide what Rentz must prove. The original JUnit tests remain the acceptance authority.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    accTitle: How shared checks become Rentz evidence
    accDescr: Local policy selects the scope and Governance Kit supplies checks. The local JUnit gate records original verdicts and actionable findings.
    POLICY["Rentz policy"]
    KIT["Shared Governance Kit"]
    GATE["Local JUnit gate"]
    ORIGINAL["Original JUnit verdict"]
    FINDINGS["File and rule findings"]
    REPORT["Published report"]
    POLICY -->|defines scope| GATE
    KIT -->|supplies checks| GATE
    GATE -->|records execution| ORIGINAL
    GATE -->|reports violations| FINDINGS
    ORIGINAL -->|grounds| REPORT
```

<details>
<summary><strong>Legend — Ownership and evidence</strong></summary>

- **Local policy** defines source roots, build variants, layer names and document owners.
- **Governance JAR** owns canonical admission, syntax parsing, document checks and physical publication verification.
- **JUnit gate** retains its test identity and original adversarial controls. A producer pass does not replace consumer acceptance.
- **Evidence** records the executed cases. An HTML presentation does not turn an unexecuted case into a pass.

- The gate passes the selected project files to the Kit and records the original verdict. The Kit returns the findings for rejected inputs.

</details>

## Reuse and local responsibility

| Concern | Shared mechanism | Rentz responsibility |
|---|---|---|
| Documentation | Structure, prose, style, diagrams, links and portability | Active document inventory, orientation headings and native owner tests |
| Java source quality | Canonical roots, syntax facts, package checks and cohesion | Declared Maven/Android/browser builds, forbidden dependencies and Android compatibility |
| Test discovery | Compiler admission and literal suite-selector extraction | Inherited override semantics, reviewed external bases and platform layer names |
| Library delivery | Physical pair hashes, coordinates and exact embedded POM | Accepted publications, marker namespace, flat inventory and provenance schema |
| Reports | The selected Reporting JAR and native JUnit evidence | Business comparisons, collection identity and original evidence authority |

<a id="typed-jupiter-inheritance"></a>

The typed resolver covers default methods, generic overrides, visibility and inherited annotations across nested suites. Rentz binds its annotations in the discovery adapter and compares the resulting population with Jupiter. [Resolver](../../atf-tests/src/main/java/atf/rentz/discovery/JavaMethodInheritance.java) · [Jupiter oracle](../../atf-tests/src/test/java/atf/rentz/governance/source/InheritedTestInventoryTest.java)

## Native checks and failure hints

<a id="command-disclosure-controls"></a>

For command examples, the Rentz adapter combines `ReadabilityRules.inspect` for shell fences and summaries with `MarkdownChecks.disclosures` for valid disclosure markup. [Adapter](../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationGovernanceSupport.java) · [Controls](../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationControlsTest.java)

| Gate | A rejected example | Repair |
|---|---|---|
| `LibraryAdoptionTest` | A rehashed JAR embeds a different POM | Restore the exact qualified JAR/POM pair |
| `TestLayerGovernanceTest` | Ambiguous or cyclic markers, escaped or empty roots | Repair the declaration or explicit source policy |
| `SourceLayoutTest` | A copied documentation engine or wrong package | Delegate to the common library; restore the physical package owner |
| `DocumentationControlsTest` | A removed link anchor or unexplained diagram legend | Repair the referenced owner and retain an explanatory legend |

Failures retain stable rule IDs and file/line hints where available. Never repair a failure by deleting its oracle, accepting an empty inventory or regenerating provenance around altered bytes.

Read the diagnostic code and the rejected input together. Use the neighboring valid input to confirm the contract still accepts a valid case. Record both original outcomes with the [local qualification evidence](../rentz/verification/ATF_Qualification.md).

## Reports and execution

Use a closed `<details>` block for runnable commands. Name the task in `<summary>` and leave a blank line before and after the language-tagged fence, such as `powershell` or `bash`. Keep the decision and the link to its evidence visible.

Quick CI checks shell examples in `docs/governance/` and in the release and qualification guides through `DocumentationStyleGovernanceTest`. The [control lookup](ATF_Test_Changes_Baseline.md#control-lookup) shows the format.

Extent comes from the same Reporting distribution used by the producer. Rentz adds its scenario narration and audited comparisons through its local publication adapter. Source inventory, native XML and collection receipts remain separate evidence.

<details>
<summary><strong>Run the focused Maven checks</strong></summary>

From the project root, with JDK 21 and the selected physical pairs present:

```powershell
mvn -B -ntp -pl atf-tests -am '-Dtest=LibraryAdoptionTest,SourceLayout*Test,TestLayerGovernanceTest,TestSourceInventoryTest,InheritedTestInventoryTest,Documentation*Test,DynamicPathDocumentationArchitectureTest,ReportNarrativeGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

This command runs existing component and governance tests. It does not execute Android acceptance or browser E2E.

</details>

See the [consumer guide](../../lib/README.Governance.md), [native source policy](../../config/java-source-layout.json), [documentation rule bindings](../../config/documentation-validators.json) and [Reporting contract](../../lib/README.Reporting.md).
