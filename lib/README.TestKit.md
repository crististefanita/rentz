# Test Kit — clasificare și audit JUnit

## Pe scurt

Kit oferă adnotări, comparații evaluate și lifecycle neutru. JAR-ul nu pornește browser, broker ori ADB și nu publică singur Extent.

| Nevoie | API și limită |
|---|---|
| Nivelul testului | `@AtfUnitTest`, `@AtfComponentTest`, `@AtfIntegrationTest`, `@AtfE2eTest`; clasificare, fără lansare automată. |
| Comparații auditabile | `RecordedAssertions`; verdictul JUnit precede preview-ul 240, care păstrează perechile Unicode complete. |
| Aserțiuni JUnit existente | `AuditedAssertions` în scope-ul adaptorului; diagnostic lazy, identitate și cauză originale. Apelurile JUnit directe nu devin automat auditabile. |
| Valori integrale | `AssertionValueDisplay` poate primi un observer `Projection` cu rol expected/actual și text redactat, înainte de preview; consumerul deține retenția. |
| Faze și cleanup | `ComponentAuditExtension` / `ComponentAuditAdapter`, `TestRunInitialization`, `FailureAwareCleanup`. |
| Politici și resurse | Resolverele `Atf*Policy`; `readResourceUtf8` pentru classpath/JAR, `requiredPath` pentru fișier real. |

## Exemplu minim

Adaptorul deține recorderul și publică rezultatul; o nepotrivire păstrează excepția JUnit originală:

```java
import atf.testkit.assertions.RecordedAssertions;

public static void verifyState(RecordedAssertions audit, String actual) {
    audit.equals("State", "ready", actual);
}
```

[Proba portabilității](../atf-tests/src/test/java/atf/rentz/libraries/LibraryUsageTest.java) compilează fragmentul din ghid într-un consumator separat. Verifică valorile expected și actual, verdictul și excepția JUnit folosind JAR-ul publicat și dependențele JUnit.

<a id="offline-intellij-import"></a>

## Import offline în IntelliJ

| Pas | Verificare |
| --- | --- |
| Pregătește cache-ul consumatorului | Folosește un depozit Maven separat, cu JAR-ul și POM-ul Test Kit publicate și cu dependențele consumatorului. Compară ambele amprente Kit cu [proveniența locală](../config/library-provenance.json). |
| Aliniază JUnit | Pentru Test Kit 1.0.0-k6, consumatorul separat folosește API-ul și motorul Jupiter 5.11.0 din POM-ul publicat. Dacă proiectul alege o versiune Jupiter mai nouă, aliniază API-ul și motorul împreună. |
| Importă și rulează | Configurează depozitul Maven local și **Work offline** în IntelliJ, apoi deschide pom.xml al consumatorului ca proiect. Verifică dacă biblioteca a fost rezolvată din acel depozit și rulează testul cu o valoare care corespunde și una care diferă. |

[Setările Maven în JetBrains](https://www.jetbrains.com/help/idea/maven.html) · [POM-ul Test Kit publicat](atf-test-kit-1.0.0-k6.pom)

## Scope și integrare

- Dependență `atf.api:atf-test-kit` cu versiunea `atf.testkit.version` din POM-ul proiectului. Folosiți scope test în modulele aplicației; compile este justificat numai pentru suportul main al unui modul de test. Nu includeți Kit în APK/aplicație.
- JUnit Jupiter API și Jackson sunt tranzitive. Runnerul declară motorul `junit-jupiter-engine` și selecția sa; adnotarea de nivel nu înlocuiește `@Test` ori extensia consumerului.
- Pentru Extent: adaptorul trimite checks către `AssertionAuditReport`; `AssertionAuditRun` deține sesiunea comună. Kit nu copiază rendererul. [Integrare Reporting](README.Reporting.md#scope-și-integrare).
- Sanitizer-ul se injectează prin `AssertionValueDisplay` înainte de preview. Comparația rulează o dată; valorile stocate sunt limitate și nu constituie arhivă integrală. Unitățile pure își păstrează politica proprie.
- Scope-urile și resursele sunt per invocare; închideți-le și păstrați cauza inițială. Politicile globale nu devin izolate între cititori externi printr-un lock local.


AtfTestKitConfigurationLoader verifică directorul config pentru YAML comun sau dedicat. Căile rămân relative la YAML implicit; `testKit.baseDirectory: project` selectează părintele lui config pentru rezolvarea surselor/resurselor în baza permisă.

---

Acest ghid descrie folosirea JAR-ului, nu sursa lui. Proveniența și hash-urile binarului sunt în [manifestul local](../config/library-provenance.json); lacunele și acceptanța consumatorului Rentz sunt în [registrul local](../docs/feedback/README.md#biblioteci-comune).

<a id="shared-library-source"></a>

> **Sursa bibliotecii:** [Test Kit · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.TestKit.md).
> POM-ul, proveniența și testele acestui proiect stabilesc versiunea consumată și acceptanța locală.
