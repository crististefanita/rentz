# Biblioteci ATF

## Pe scurt

Șase perechi binare JAR/POM furnizează mecanisme ATF reutilizabile. JDK 21 și Maven consumă dependențele tranzitive declarate; Rentz deține politica și acceptanța locale.

| Ghid | Artefact în `atf.api` | Responsabilitate |
|---|---|---|
| [Core](README.Core.md) | `atf-core` | HTTP, configurație, JSON și lifecycle |
| [Reporting](README.Reporting.md) | `atf-reporting` | Extent/fallback și dovezi auditabile |
| [Console](README.Console.md) | `atf-console` | Diagnostic Maven și IDE |
| [Mock](README.Mock.md) | `atf-mock` | Componente și contracte HTTP offline |
| [Test Kit](README.TestKit.md) | `atf-test-kit` | Clasificare, comparații evaluate și lifecycle JUnit |
| [Governance](README.Governance.md) | `atf-governance-kit` | Verificări comune de sursă, documentație și distribuție |

<a id="integrare"></a>

## Integrare

1. Folosiți un workspace izolat admis de [infrastructura proiectului](../docs/rentz/delivery/ATF_Infrastructure.md).
2. Instalați perechile fizice în repository-ul Maven privat selectat.
3. Declarați dependențele în modulul apelant și folosiți același JDK/repository pentru importul IDE.

<details>
<summary><strong>Bootstrap și reutilizare fără reactorul ATF</strong></summary>

Din rădăcina proiectului:

```powershell
mvn -B -ntp -N validate
```

Pentru alt consumator, copiați perechile exacte JAR/POM în directorul său `lib` și instalați-le în repository-ul dedicat:

```powershell
$consumerMavenRepo = '<absolute-path-to-private-Maven-cache>'
Get-ChildItem lib\*.pom | ForEach-Object {
    mvn "-Dmaven.repo.local=$consumerMavenRepo" org.apache.maven.plugins:maven-install-plugin:3.2.0:install-file "-Dfile=$([IO.Path]::ChangeExtension($_.FullName,'jar'))" "-DpomFile=$($_.FullName)" -DgeneratePom=false
    if ($LASTEXITCODE) { throw "Installation failed: $($_.Name)" }
}
```

Folosiți coordonata/versiunea POM-ului independent. Suportul din sursele main necesită scope compile; adaptoarele exclusiv de test folosesc scope test. Nu copiați clasele implementării în consumator.

</details>

<a id="identitate-și-verificare"></a>

## Identitate și acceptanță

- Păstrați o pereche JAR/POM selectată per bibliotecă, acest index și cele șase ghiduri direct în `lib`.
- POM-ul rădăcină selectează versiunile; [proveniența](../config/library-provenance.json) leagă octeții fizici și originea.
- [Poarta adopției](../docs/rentz/verification/ATF_Qualification.md#poarta-bibliotecilor) verifică perechile fizice și clasele încărcate efectiv.
- Calificarea producătorului și acceptanța Rentz sunt separate. Recalcularea hash-ului arhivei nu poate ascunde un POM încorporat diferit.

<a id="alegerea-verificării-minime"></a>

## Verificarea minimă observabilă

| Bibliotecă | Punct de pornire | Observație |
|---|---|---|
| Core | [Exemplul minim](README.Core.md#exemplu-minim) | Construirea URL-ului și zecimale JSON exacte |
| Reporting | [Exemplul minim](README.Reporting.md#exemplu-minim) | Publicare încheiată și comparație eșuată propagată |
| Console | [Exemplul minim](README.Console.md#exemplu-minim) | Diagnostic vizibil sau ieșire dezactivată explicit |
| Mock | [Exemplul minim](README.Mock.md#exemplu-minim) | Răspuns configurat sau fallback declarat |
| Test Kit | [Exemplul minim](README.TestKit.md#exemplu-minim) | O singură evaluare, PASS/FAIL și cauză JUnit păstrate |
| Governance | [Ghidul local](README.Governance.md) | Refuzul negativ original urmat de reparație acceptată |

<a id="mentenanță-și-feedback"></a>

## Mentenanță și feedback

Producătorul deține implementarea, testele native și împachetarea. Rentz raportează coordonata selectată, hash-urile, reproducerea, rezultatul observat și criteriul de acceptanță prin [feedback-ul local](../docs/feedback/README.md#biblioteci-comune).

<a id="shared-library-source"></a>

[Catalogul producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/lib/README.md) explică responsabilitățile comune. POM-ul, proveniența și testele locale determină versiunea consumată și acceptanța.
