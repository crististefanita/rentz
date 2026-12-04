# ATF libraries

## At a glance

Six binary JAR/POM pairs supply reusable ATF mechanisms. JDK 21 and Maven consume their declared transitive dependencies; Rentz owns local policy and acceptance.

| Guide | Artifact in `atf.api` | Responsibility |
|---|---|---|
| [Core](README.Core.md) | `atf-core` | HTTP, configuration, JSON and lifecycle |
| [Reporting](README.Reporting.md) | `atf-reporting` | Extent/fallback and auditable evidence |
| [Console](README.Console.md) | `atf-console` | Maven and IDE diagnostics |
| [Mock](README.Mock.md) | `atf-mock` | Offline HTTP components and contracts |
| [Test Kit](README.TestKit.md) | `atf-test-kit` | Classification, evaluated comparisons and JUnit lifecycle |
| [Governance](README.Governance.md) | `atf-governance-kit` | Shared source, documentation and publication checks |

<a id="integrare"></a>

## Integration

1. Use an isolated workspace admitted by the [project infrastructure](../docs/rentz/delivery/ATF_Infrastructure.md).
2. Bootstrap the physical pairs into the selected private Maven repository.
3. Declare dependencies in the calling module and use the same JDK/repository for IDE import.

<details>
<summary><strong>Bootstrap and reuse outside the ATF reactor</strong></summary>

From the project root:

```powershell
mvn -B -ntp -N validate
```

For another consumer, copy the exact JAR/POM pairs into its `lib` directory and install them into its dedicated repository:

```powershell
$consumerMavenRepo = '<absolute-path-to-private-Maven-cache>'
Get-ChildItem lib\*.pom | ForEach-Object {
    mvn "-Dmaven.repo.local=$consumerMavenRepo" org.apache.maven.plugins:maven-install-plugin:3.2.0:install-file "-Dfile=$([IO.Path]::ChangeExtension($_.FullName,'jar'))" "-DpomFile=$($_.FullName)" -DgeneratePom=false
    if ($LASTEXITCODE) { throw "Installation failed: $($_.Name)" }
}
```

Use the coordinate/version from the standalone POM. Main-scope support needs compile scope; test-only wrappers use test scope. Do not copy implementation classes into the consumer.

</details>

<a id="identitate-și-verificare"></a>

## Identity and acceptance

- Keep one selected JAR/POM pair per library, this index and the six guides directly in `lib`.
- The root POM selects versions; [provenance](../config/library-provenance.json) binds physical bytes and origin.
- The [adoption gate](../docs/rentz/verification/ATF_Qualification.md#poarta-bibliotecilor) checks physical pairs and actual loaded classes.
- Producer qualification and Rentz acceptance are separate. A rehashed archive cannot conceal a different embedded POM.

<a id="alegerea-verificării-minime"></a>

## Minimum observable check

| Library | Start with | Observe |
|---|---|---|
| Core | [Minimal example](README.Core.md#exemplu-minim) | URL construction and exact JSON decimals |
| Reporting | [Minimal example](README.Reporting.md#exemplu-minim) | Completed publication and propagated failed comparison |
| Console | [Minimal example](README.Console.md#exemplu-minim) | Visible diagnostics or explicitly disabled output |
| Mock | [Minimal example](README.Mock.md#exemplu-minim) | Configured response or declared fallback |
| Test Kit | [Minimal example](README.TestKit.md#exemplu-minim) | One evaluation, preserved PASS/FAIL and JUnit cause |
| Governance | [Local guide](README.Governance.md) | Original negative refusal followed by an accepted repair |

<a id="mentenanță-și-feedback"></a>

## Maintenance and feedback

The producer owns implementation, native tests and packaging. Rentz reports the selected coordinate, hashes, reproduction, observed result and acceptance criterion through [local feedback](../docs/feedback/README.md#biblioteci-comune).

<a id="shared-library-source"></a>

The [producer catalog](https://github.com/crististefanita/atf_j0/blob/main/lib/README.md) explains common ownership. The local POM, provenance and tests determine the consumed version and acceptance.
