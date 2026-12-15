# Governance — reusable quality mechanisms

## At a glance

The selected `atf-governance-kit` JAR owns common quality mechanisms. Rentz supplies explicit policy and executes its own JUnit acceptance. It consumes the physical pair declared by the root POM and provenance manifest.

The selected pair has the coordinate `atf.api:atf-governance-kit:1.0.0-g20`. [Reactor version](../pom.xml)

| Need | Shared entry point |
|---|---|
| Inspect project documentation | `DocumentationGovernance` and an explicit `DocumentationProfile` |
| Admit canonical source roots | `SourceRoot` and `SourceInventory` |
| Parse Java without executing it | `JavaSourceParser` or `JavaSourceContext` |
| Check packages and cohesion | `JavaSourceRules` and `PackageCohesionRules` |
| Inspect a physical JAR/POM pair | `PublishedLibrary` |
| Parse local XML securely | `XmlDocuments` with `DtdPolicy.REJECT` |
| Read native Android PMD and SpotBugs findings | `NativeAnalyzerDocument`. Rentz owns the six PMD rules and exact compiled-class census |

## Ownership

The library owns parsing and reusable algorithms. Rentz owns platform layer names, build variants, release rules, source roots and report comparisons. It retains native negative controls and stable failure IDs; no producer qualification is inherited as a consumer pass.

The [reuse map](../docs/governance/Shared_Governance.md) records the remaining inheritance-model boundary. Keep that behavior intact until a common API can express all original oracles.

## Physical adoption

`LibraryAdoptionTest` checks the flat distribution, declared coordinate, SHA-256, exact embedded POM, marker namespace and actual loaded archive. A changed archive cannot be authorized by editing only its outer hash. Source files are not included in the published JAR.

The [provenance manifest](../config/library-provenance.json) carries producer inputs and native qualification. Those facts attest the producer; the local tests establish Rentz acceptance separately. [Producer qualification](https://github.com/crististefanita/atf_j0/blob/main/release/governance-legend-markup/README.md).

<details>
<summary><strong>Run the local adoption gate</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am '-Dtest=LibraryAdoptionTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

</details>

See [source policy](../config/java-source-layout.json), [documentation bindings](../config/documentation-validators.json) and the [producer guide](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md).
