# Calitatea Rentz: integritate, adaptoare și guvernanță

## Pe scurt

Aici se urmăresc rezultatele necesare pentru promovarea AI și limitele de mentenanță ale adaptoarelor. [Regulile și fidelitatea](ATF_Rentz.md) și [prezentarea tablei și scorului](ATF_Rentz_UI_ToDo.md) au criterii proprii.

<a id="q08-forța-ai-se-măsoară-la-obiectivul-declarat"></a>

## Q08 · AI strength is measured on the declared objective

**P2 · Engine AI and Android integration.** Promotion to the product default requires independent improvement on the declared objective and admission of the codec used by the app. [Evaluation contract](../rentz/game/ATF_Learning.md) · [Admission component](../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

- Compare a longer horizon with the fixed reference on fresh deals. Lock the candidate before exposing the batch. Keep a measured regression in the experimental profiles.
- Describe the sampled distribution and the opponent families. Separate variation between hypothetical deals from continuation errors. Reduce a loss to a focused regression once the expected decision has an independent justification. [Direct JVM evidence](#q08-deterministic-checks)
- Pin the live void-suit tactic and its switch before evaluation. Compare candidate and reference on the same deals and seat rotations, grouped by contract and table size. Record points, win credit, cost and the paired interval by seed. The full profile needs its own evaluation. [Tactical branch](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/TacticalPolicy.java)
- Evaluate the contextual profile separately from the candidate with public proof. Use the paired comparison to decide whether to retain a local tactic.
- Carry the complete public ledger across the Android boundary. Align the codec, policy identity and APK before native qualification.

<a id="q08-deterministic-checks"></a>

### Q08 evidence for the journal and the objective

Quick now exercises the public journal admitted by the sampler and the utility of a fixed result under each declared objective. The arena owns calibration across fresh deals and opponent families. [Learning guide](../rentz/game/ATF_Learning.md#q08-input-proofs)

| JaCoCo and JUnit | Before | With unit cases |
| --- | ---: | ---: |
| Sampler constructor (`KnowledgeSampler`) | 44/60 | 57/60 |
| `MatchUtility.value` | 20/28 | 28/28 |
| Engine branches | 1067/1181 | 1088/1181 |
| Passing engine cases | 258 | 285 |

The same 55 production class files were compared by SHA-256.

<a id="q08-search-admission"></a>

### Q08 evidence for search admission

Search admission validates the phase, actor and available actions before simulation. A single legal card returns immediately with zero simulated deals and zero transitions. [Learning guide](../rentz/game/ATF_Learning.md#q08-input-proofs)

| JaCoCo and JUnit | Before | With unit cases |
| --- | ---: | ---: |
| `SearchPolicy.choose` | 4/8 | 8/8 |
| `SearchPolicy.card` | 21/26 | 24/26 |
| Engine branches | 1094/1181 | 1101/1181 |
| Passing engine cases | 293 | 301 |

The same 55 production class files were compared by SHA-256.

## Analiza statică Android

**P2 · Responsabil: integrarea Android și motorul de realizări.** Prioritatea se stabilește după efectul observabil și sursa semnalării. Un refuz la validarea checkpoint-ului, un rezultat modificabil și un callback ajuns la ecranul greșit cer probe independente. Semnalele din fixture-uri, listele deja imuabile și dependențele injectate se verifică în cod înainte de a deveni sarcini. [Taskul Gradle și dovezile native](../../rentz-lab-app/app/README.md)

Decizia mesei se poate verifica în JVM prin starea cadrului și acțiunea programată. Tacticile pornesc de la levatele confirmate și au exemple cu mai multe fapte simultane. [Exemplele aplicației](../rentz/verification/ATF_TestingStrategy.md#scenarii-ca-documentație-executabilă)

## Documentația executabilă a aplicației

| Prioritate | Lacună observată | Criteriu de închidere |
|---|---|---|
| P3 | Jurnalul comun acoperă trecerea din joc la decontare și reluare prin ambele adaptoare. Alegerea contractului și pasul forțat au încă probe separate. | Refolosiți formatul jurnalului pentru un exemplu scurt numai dacă apare o divergență între adaptoare la aceste tranziții. Asigurați o singură așteptare per stare publică. |

[Harta testelor executabile](../rentz/verification/ATF_ExecutableTests.md) verifică metodele și comenzile JVM pentru mutările mesei, punctaj, Automat și tranzițiile sesiunii.

<a id="atlas-execution-index"></a>

### Atlas execution index

Atlas has one execution path across editions. The published index links directly to the owning guides. The edition check rejects a missing entry anchor, a missing route and a destination removed from both editions. [Execution index](../testing/execution/README.md#overview)

<a id="public-replay-coverage"></a>

### Public replay during a hand

The unit cases replay the first trick and a forced Rentz pass in two fixed deals. They reject disagreement about the actor, legal cards or the settled points before evaluating a continuation. The existing component checks still exercise sampled worlds and sequence opening. [Unit cases](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionEvaluatorUnitTest.java) · [Component checks](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/search/DecisionMomentsTest.java)

| JaCoCo and JUnit | Before | With unit cases |
| --- | ---: | ---: |
| `DecisionEvaluator.restore` | 10/14 | 14/14 |
| Engine branches | 1063/1181 | 1067/1181 |
| Passing engine cases | 253 | 258 |

The 55 compiled production classes matched by SHA-256.

<a id="command-admission-coverage"></a>

### Contract choice and forced pass in the engine

- The configured first chooser opens the hand. A wrong actor or a repeated choice leaves every seat observation intact. [Contract choice](../rentz/verification/ATF_ExecutableTests.md#contract-choice)
- A legal forced pass records the actor and board size, preserves hand sizes and points, and advances the turn. Quick also exercises refusals by phase, contract and actor. [Forced pass](../rentz/verification/ATF_ExecutableTests.md#forced-pass)

| JaCoCo and JUnit | Before | With unit cases |
| --- | ---: | ---: |
| First chooser in the constructor | 4/6 | 6/6 |
| `RentzMatch.choose` | 10/12 | 12/12 |
| `RentzMatch.pass` | 6/8 | 8/8 |
| Engine branches | 1088/1181 | 1094/1181 |
| Passing engine cases | 285 | 293 |

The same 55 production class files were compared by SHA-256.

## Distribuția APK

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|

| P2 | Contractele de transport și arhivă sunt adaptoare locale pentru distribuția produsului; reutilizarea printr-o bibliotecă comună nu este încă împachetată. Această lacună ține de publicare și este separată de adopția UI Card Table închisă în backlogul UI. | Prin ownerul comun, promovați un API generic cu nume de produs configurabil și oracole negative independente. Păstrați în consumator selecția versiunii, regulile Rentz și acceptanța consumatorului. |

<a id="rentz-comparative-review"></a>

## Comparative review against J4, J7, J1 and J8

Reviewed on 2026-12-09 from pinned Git revisions and the published Rentz catalog at `3ee3400`. The table retains the maturity scale from the previous review.

Rentz gains three points for recovering the full 0.36.0 dossier, verifying its files and successfully rereading it with RAG. These scores assess the proof for each axis.

| Axis | Rentz / reference, out of 100 | Observation | Next proof |
|---|---:|---|---|
| J7 · Release evidence | 95 / 97 | Rentz 0.36.0 has a verified portable dossier with 13 originals. The J7 archive includes an API 28 receipt that names the digest of the installed signed APK. It also retains the LangGraph review result. [Rentz manifest](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) · [J7 archive](https://github.com/crististefanita/chess/blob/0b1fa576686427d69b933db9b7d30694e29f751a/release/0.18.2/reports/README.md) | The installed identity, observed setup transition and original captures close this item. [Installed smoke](../rentz/delivery/ATF_Release.md#installed-signed-apk-smoke) |
| J4 · Commit-bound CI | 91 / 91 | Rentz verified its hosted `quick` result against 12 original XML reports, the Maven log and the receipt. J4 has a successful pinned run whose artifact list was empty at review time. [Rentz run](https://github.com/crististefanita/rentz/actions/runs/48342679478) · [J4 run](https://github.com/crististefanita/whist/actions/runs/44737166014) | Retain the ZIP and verification record with the next review that relies on hosted evidence. |
| J1 · Focused selection receipts | 92 / 96 | Rentz pins the revision, selector and original XML. J1 also documents the launch ID and ties each invocation to original XML and optional Extent bytes. [Rentz receipt](../rentz/verification/ATF_TestingGuide.md#focused-selection-receipt) · [J1 receipts](https://github.com/crististefanita/atf_j1/blob/e88dca217fd6f9808d975b07a002b70d711eb4f4/docs/testing/ATF_Test_Evidence.md) | Preserve the exact observed method population and its results when a narrow regression gates a change. |
| J8 · Shared oracle across adapters | 89 / 92 | Rentz reuses a journal for resumption and duplicate advance across Android and Web. J8 extracts normalized expected values with stable owner and comparison names through `EngineParity`. [Rentz executable map](../rentz/verification/ATF_ExecutableTests.md#next-hand-after-resume) · [J8 parity implementation](https://github.com/crististefanita/atf_j8/blob/e209ab60dc68a02d06d27116bade6a2b88f5a036/atf-governance/src/main/java/com/atf/governance/review/EngineParity.java) | Use the same input and expected public state for contract choice and forced pass when a change affects both adapters. |

### Hosted `quick` evidence

| Run | Commit | Result |
|---|---|---|
| [First run](https://github.com/crististefanita/rentz/actions/runs/48338281791) | `358bef8` | 127 cases · 5 failures · 3 errors |
| [After the corrections](https://github.com/crististefanita/rentz/actions/runs/48341269283) | `f084d03` | 127 passed · 12 original XML reports |
| [Delegated-turn test published](https://github.com/crististefanita/rentz/actions/runs/48342679478) | `ff2c491` | 127 passed · 12 original XML reports |

- **Corrections** — the launcher sets the temporary directory at JVM startup, including for Surefire forks. The coverage baseline now uses a table.
- **Verification** — the Maven totals and XML outcomes agree with the receipt. The receipt identifies the commit and tree and lists the 15 file hashes checked after download.
- **Scope** — `quick` covers the Maven rules, components and governance selection. The Android lifecycle tests use their own JVM reports. [Workflow](../../.github/workflows/rentz-jvm-qualification.yml)

### Auditul de disponibilitate

- **0.36.0.** The signed APK, checksum and 13 original files passed portable verification. The post-retention RAG reread confirmed all seven local gates for the same source. [Edition manifest](https://github.com/crististefanita/rentz/blob/bdbc483dd7e7b7d4ee34ad6c1b7b10b6cbc08dfa/release/0.36.0/release-validation.json) · [Offline verification](../rentz/delivery/ATF_Release.md#portable-release-dossier)

- **0.34.0.** Manifestul indică 766 de teste și trei mâini native complete, în ordinea Rentz, Levate și Whist. La audit, cele 11 originale externe lipseau de la căile declarate, iar APK-ul și checksum-ul lipseau din dosarul local. Dosarul de calificare rămâne incomplet. [Manifestul ediției 0.34.0](https://github.com/crististefanita/rentz/blob/47f17e951cb5f47ed0125017ea6b368e5b0528ff/release/0.34.0/release-validation.json)
- **Recuperare 0.34.0.** APK-ul și checksum-ul recuperate din copia arhivată a catalogului public corespund manifestului. Verificarea portabilă returnează `INCOMPLETE` cu toate cele 11 chei ale originalelor lipsă.
- **0.35.0.** APK-ul și checksum-ul au fost confruntate cu manifestul. Cele două originale Android recuperate corespund după dimensiune și SHA-256. Dosarul returnează `INCOMPLETE` cu celelalte 11 chei lipsă. Proba nativă rămâne deschisă și se leagă de SHA-256 al APK-ului semnat instalat. [Indexul dovezilor Android](../rentz/adapters/README.md#native-original-recovery)

### Engine unit coverage

**P2 · Engine contracts.** The scoring suite isolates award tables, exact numeric limits and invalid tricks. The seed suite checks that aliases of the same generator state are refused while replay retains the original seed labels. Both suites enter `quick` and `regression`. [Scoring tests](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreProfileUnitTest.java) · [Seed tests](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/deal/DealSeedUnitTest.java)

| JaCoCo 0.8.13 · branches | Before | With unit cases |
| --- | ---: | ---: |
| `ScoreProfile` | 60/83 | 82/83 |
| `DealSeed` | 0/6 | 6/6 |
| `game-core` | 972/1,181 | 1,000/1,181 |

- **Comparison** — On source `2d19386`, all 55 production class files kept the same SHA-256. Maven passed 153 cases before and 180 after.
- **Negative controls** — On isolated copies, allowing a nonzero last-place award fails the new scoring test. Preserving high seed bits fails both alias cases.
- **Evidence** — The external `validation/rentz-unit-coverage-0365` directory retains JUnit XML, logs, both JaCoCo reports, the class hashes and the failed controls. The Chess persistence review uses the same class-identity comparison. [Chess coverage review](https://github.com/crististefanita/chess/blob/3725e81b10b79ff399456662c17d7307f1cbd566/atf-tests/README.md#persistence-coverage)

### Settlement and public-ledger coverage

The public `HandResult` constructor exercises the settlement breakdown. `PublicProgress.restore` checks the schedule and score fund on constructed ledger rows. Both suites run in `quick` and `regression`. [Settlement tests](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/HandScoringUnitTest.java) · [Ledger tests](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/progress/PublicProgressUnitTest.java)

| JaCoCo 0.8.13 · branches | Before | After |
| --- | ---: | ---: |
| `HandScoring.verify` | 18/28 | 28/28 |
| Seat-limit predicate inside `verify` | 2/4 | 4/4 |
| `PublicProgress.restore` | 37/46 | 46/46 |
| `game-core` | 1,000/1,181 | 1,021/1,181 |

- **Comparison** — Baseline `f21740c` ran 180 engine cases. The new cohort ran 205 with the same SHA-256 for all 55 production class files.
- **Negative controls** — A wrapping subtotal and a blind last contract each fail their target case in an isolated copy.
- **Evidence** — The external `validation/rentz-ledger-coverage-0365` directory retains JUnit XML, logs, receipts, and both JaCoCo reports. The hosted baseline run has separate Maven and Android JVM evidence. [Quick CI baseline](https://github.com/crististefanita/rentz/actions/runs/48870305793)

### Bring the shared score projection into Quick

The same projection supplies Android and Web. Its isolated JVM suite now checks old results without a breakdown, malformed finishing order, and absent confirmed totals in `quick`. The adapter journeys still verify history after restart, localization and rendered layout. [Projection suite](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/score/ScoreSettlementTest.java)

| JaCoCo 0.8.13 · branches | Before | After |
| --- | ---: | ---: |
| `ScoreSettlement.project` | 16/18 | 18/18 |
| `ScoreSettlement.isCompleteSeatOrder` | 7/10 | 10/10 |
| `game-core` | 1,021/1,181 | 1,026/1,181 |

- **Proof** — Baseline `3086cfc` ran 205 engine cases. With the projection suite changes, 209 ran against the same 55 production class files. The receipts and reports are under `validation/rentz-shift-left-3086cfc`.
- **Journal identity** — `DealEndingUnitTest` verifies V1–V4, canonical version output and unknown-version rejection in Quick. On the same 55 production class files, JaCoCo measures `DealEnding.fromJournal` at 0/4 → 4/4 branches and `game-core` at 1,026/1,181 → 1,030/1,181. Android verifies missing JSON fields and replays legacy checkpoints. [Unit tests](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/deal/DealEndingUnitTest.java) · [Legacy replay](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/GameSessionTest.java)
- **Android impact** — The ScoreSettlement test-only push ran all 191 app cases under the earlier selector. The new selector admits `:game-core:test` for engine test files and retains app qualification for app and production inputs. Original comparison and routing receipts are under `validation/rentz-android-selector-31319e1`. [Hosted baseline](https://github.com/crististefanita/rentz/actions/runs/48880954031) · [Task and evidence map](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)

### Policy settings limits in the engine

The 19 unit cases check budget bounds, finite weights and required choices. The AI game component checks legal actions, finite estimates and the original table state. [Unit suite](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/ai/PolicySettingsUnitTest.java) · [AI game component](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/RentzAiTest.java)

| JaCoCo 0.8.13 · branches | Before | After |
| --- | ---: | ---: |
| `PolicySettings` | 17/28 | 28/28 |
| `game-core` | 1,030/1,181 | 1,041/1,181 |

- **Measurement.** The engine ran 214 cases at baseline `d6c9248` and 233 after, with identical hashes for the 55 production class files. Coverage held in all 126 measured methods.
- **Hosted route.** The comparison included two engine test files. Gradle ran `:game-core:test` with 233 cases and the receipt counted zero app cases. [Original run and artifacts](https://github.com/crististefanita/rentz/actions/runs/48957232255)

### Shift-left backed by JaCoCo

The ATF-AI coverage guide ties every measurement to its source, class files, executed cohort and native verdict. The Rentz recheck applies that model to `SessionRepositoryTest` on the production bytecode retained from 0.36.0. [ATF-AI coverage guide](https://github.com/crististefanita/ATF_AI/blob/edff91b9d9f643280ebdcf37a819def1eb5607fe/docs/quality/Test_Coverage.md)

```mermaid
flowchart LR
    accTitle: Move the stale owner contract to a JVM component
    accDescr: JaCoCo identifies the missed branch, the test compares the saved projection, and a negative control checks the oracle.
    MEASURE["Same bytecode · missed branch"] -->|selects| CASE["Revoked owner publication"]
    CASE -->|asserts| ORACLE["False result and identical projection"]
    ORACLE -->|validates| VERIFY["Repeat measurement and negative control"]
```

<details>
<summary><strong>Legend — baseline, assertion and repeat measurement</strong></summary>

- **Baseline.** The same compiled class anchors both JaCoCo measurements.
- **Assertion.** The revoked owner receives a rejection and the saved projection stays identical.
- **Repeat measurement.** The negative control checks that the new case detects a missing guard.

</details>

| Cohort | JUnit | Branches in `publishIfCurrent` |
|---|---:|---:|
| Original component suite | 5 passed | 1/2 |
| With revoked owner regression | 6 passed | 2/2 |

- **Positive and rejected paths** — the current owner publishes. The revoked owner returns `false` and the actor projection keeps the same bytes.
- **Negative control** — removing only the stale-owner guard in an isolated copy fails the new case. The path used for coverage uses the unmodified production class.
- **Scope** — the counters belong to one method and its selected suite. The APK smoke keeps its own installed identity and evidence. Use the same class files and denominator for a repeat measurement. [Strategy](../rentz/verification/ATF_TestingStrategy.md#rulare-și-dovezi) · [JaCoCo counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)

The local evidence under `validation/rentz-036-comparison/repository-cohort-verified` includes the matching class hashes, JUnit logs, JaCoCo XML, execution data and negative-control verdict.

**Android JVM baseline on `3ee3400`** · JaCoCo 0.8.13

| Measure | Result |
|---|---:|
| Normal debug cohort | 185 passed |
| Android app lines | 1,664/2,835 (58.69%) |
| Android app branches | 1,464/2,184 (67.03%) |

- The module report is `validation/rentz-036-comparison/android-jvm/jacoco.xml`.
- The full suite already reached both `publishIfCurrent` branches indirectly. The focused case checks the rejection and byte-identical projection.

**Published busy state**

| Human turn | Screen | Expected `busy` |
|---|---|---|
| Manual | GAME | `false` |
| Delegated | GAME | `true` |
| Delegated | MENU | `false` |
| Forced pass | GAME | `true` |

- **Component proof** — publication preserves the checkpoint and schedules no work. The focused JUnit cohort grew from 17 to 18 with the delegated-turn case, then to 19 with the forced-pass case. JaCoCo coverage of `SessionController.publish(String, boolean)` grew from 9/20 to 13/20 and then 14/20 branches on the same production class.
- **Negative control** — removing either condition in an isolated copy fails its corresponding case. Results are under `validation/rentz-036-comparison` in `controller-cohort` and `forced-pass-cohort`. [Session controller test](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java)

**Saved command validation**

| Saved command | Changes refused before replay |
|---|---|
| Reveal | A card or a blind flag |
| Choose a contract | A card or a missing contract |
| Play a card | A missing card, a contract or a blind flag |

- **Component proof** — the original journal restores the same commands and observation. The focused JUnit cohort grew from 10 to 11 passing tests. On the same production class, JaCoCo measured 14/21 → 21/21 branches for `SessionCheckpoint.requirePayload`.
- **Negative control** — omitting the blind-flag check for PLAY makes the new case fail. The evidence includes both JaCoCo XML reports and the isolated failure under `validation/rentz-036-comparison/checkpoint-command-cohort`. [Executable scenario](../rentz/verification/ATF_ExecutableTests.md#saved-commands)
