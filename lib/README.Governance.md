# Governance — mecanisme reutilizabile de calitate

## Pe scurt

JAR-ul `atf-governance-kit` selectat deține mecanismele comune de calitate. Rentz furnizează politica explicită și își execută propria acceptanță JUnit. Consumă perechea fizică declarată de POM-ul rădăcină și manifestul provenienței.

Perechea selectată are coordonata `atf.api:atf-governance-kit:1.0.0-g20`. [Versiunea din reactor](../pom.xml)

| Nevoie | Punct comun de intrare |
|---|---|
| Inspectarea documentației proiectului | `DocumentationGovernance` și un `DocumentationProfile` explicit |
| Admiterea rădăcinilor canonice de surse | `SourceRoot` și `SourceInventory` |
| Parsarea Java fără execuție | `JavaSourceParser` sau `JavaSourceContext` |
| Verificarea pachetelor și coeziunii | `JavaSourceRules` și `PackageCohesionRules` |
| Inspectarea unei perechi fizice JAR/POM | `PublishedLibrary` |
| Parsarea sigură a XML-ului local | `XmlDocuments` cu `DtdPolicy.REJECT` |
| Citirea constatărilor native Android PMD și SpotBugs | `NativeAnalyzerDocument`. Rentz deține cele șase reguli PMD și inventarul exact al claselor compilate |

## Responsabilități

Biblioteca deține parsarea și algoritmii reutilizabili. Rentz deține numele nivelurilor platformelor, variantele de build, regulile de release, rădăcinile surselor și comparațiile rapoartelor. Păstrează controalele native negative și ID-urile stabile ale eșecurilor; calificarea producătorului nu este moștenită ca succes al consumatorului.

[Harta reutilizării](../docs/governance/Shared_Governance.md) înregistrează limita rămasă a modelului moștenirii. Păstrați comportamentul intact până când un API comun poate exprima toate oracolele originale.

## Adopție fizică

`LibraryAdoptionTest` verifică distribuția plată, coordonata declarată, SHA-256, POM-ul încorporat exact, namespace-ul markerului și arhiva încărcată efectiv. O arhivă modificată nu poate fi autorizată editând numai hash-ul exterior. Sursele nu sunt incluse în JAR-ul publicat.

[Manifestul provenienței](../config/library-provenance.json) conține intrările producătorului și calificarea nativă. Aceste fapte atestă producătorul; testele locale stabilesc separat acceptanța Rentz. [Calificarea producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/release/governance-legend-markup/README.md).

<details>
<summary><strong>Rulați poarta locală de adopție</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am '-Dtest=LibraryAdoptionTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

</details>

Consultați [politica surselor](../config/java-source-layout.json), [asocierile documentației](../config/documentation-validators.json) și [ghidul producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Governance_Library.md).
