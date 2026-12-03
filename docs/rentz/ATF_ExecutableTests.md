# Harta testelor executabile Rentz

## Pe scurt

Fiecare rând leagă o regulă de rezultatul acceptat, de cazul refuzat și de comanda care execută exact cele două metode. Probele rulează în JVM la nivelul motorului și se opresc la tranziția verificată.

## Scenarii

Rulează comenzile din rădăcina proiectului, cu dependențele Maven disponibile local.

| Scenariu | Metoda pozitivă | Cazul negativ | Comanda minimă |
|---|---|---|---|
| Alegerea contractului | [`RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · Jucătorul care alege deschide jocul pentru fiecare contract, la mese de 3–6 locuri. | [`RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzRulesTest.java) · După ce cărțile au fost arătate, alegerea pe nevăzute este refuzată și observația rămâne identică. | `mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#chooserLeadsEachBaseContractAtEveryTableSize,ro.rentzlab.core.RentzRulesTest#blindChoiceRejectsPreviouslyRevealedCardsWithoutChangingState' test` |
| Pasul forțat | [`RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzBoundaryTest.java) · După as, dacă lista de cărți jucabile este goală, pasul schimbă jucătorul și păstrează masa și punctajul. | [`RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard`](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzSequenceTest.java) · Dacă există o carte jucabilă, pasul este refuzat și observația rămâne identică. | `mvn -o -pl rentz-lab-app/game-core '-Dtest=ro.rentzlab.core.RentzBoundaryTest#aceCanKeepTheTurnWithoutCreatingAPlayableContinuation,ro.rentzlab.core.RentzSequenceTest#mandatoryPlayRefusesPassAndPreservesTheBoard' test` |

## Întreținere

- Păstrează așteptările observabile în celulele de lângă metode, inclusiv ce stare se păstrează după un refuz.
- [Guvernanța hărții](../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationExecutableTestsTest.java) verifică sursa și declarația JUnit a ambelor metode. Verifică și că selecția Maven conține exact metodele afișate.
- [Strategia de testare](ATF_TestingStrategy.md) arată când merită adăugată o probă la nivel de adaptor sau de platformă.
