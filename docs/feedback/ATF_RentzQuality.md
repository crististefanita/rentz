# Calitatea Rentz: integritate, adaptoare și guvernanță

## Pe scurt

Aici se urmăresc rezultatele necesare pentru promovarea AI și limitele de mentenanță ale adaptoarelor. [Regulile și fidelitatea](ATF_Rentz.md) și [prezentarea tablei și scorului](ATF_Rentz_UI_ToDo.md) au criterii proprii.

## Q08: forța AI se măsoară la obiectivul declarat

**P2 · Responsabil: motorul AI și integrarea Android.** Promovarea candidatului la strategia implicită cere progres independent pe obiectivul declarat și admiterea codec-ului folosit de produs. [Contractul de evaluare](../rentz/game/ATF_Learning.md) · [Regresia de admitere](../../atf-tests/src/test/java/atf/rentz/OfflineArenaComponentTest.java)

- Un orizont mai lung trebuie să depășească reperul pe obiectivul declarat, pe lot nou, fără ajustare după expunere. O regresie măsurată păstrează candidatul experimental și implicitul produsului neschimbat.
- Identificați distribuția samplerului și familia de politici adverse, apoi separați variația lumilor de eroarea continuării. O pierdere devine regresie mică după justificarea independentă a deciziei.
- Pentru tactica live de joc în lipsa culorii, fixați varianta și comutatorul înaintea lotului. Comparați reperul și candidata pe aceleași distribuiri și rotații, separat pe contracte și număr de locuri. Raportați puncte, credit de victorie, cost și intervalul pereche pe seed. Un câștig pe subsetul tactic nu validează singur profilul global. [Ramura tactică](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/ai/TacticalPolicy.java)
- Profilul contextual rămâne separat de candidatul cu dovadă publică. Reguli locale plauzibile sau componente verzi nu justifică păstrarea lor într-un candidat care pierde comparația pereche.
- Integrarea Android trebuie să transporte registrul public complet și să alinieze codec-ul, identitatea politicii și APK-ul înaintea calificării native. Componentele JVM nu închid această frontieră.

## Analiza statică Android

**P2 · Responsabil: integrarea Android și motorul de realizări.** Prioritatea se stabilește după efectul observabil și sursa semnalării. Un refuz la validarea checkpoint-ului, un rezultat modificabil și un callback ajuns la ecranul greșit cer probe independente. Semnalele din fixture-uri, listele deja imuabile și dependențele injectate se verifică în cod înainte de a deveni sarcini. [Taskul Gradle și dovezile native](../../rentz-lab-app/app/README.md)

Decizia mesei se poate verifica în JVM prin starea cadrului și acțiunea programată. Tacticile pornesc de la levatele confirmate și au exemple cu mai multe fapte simultane. [Exemplele aplicației](../rentz/verification/ATF_TestingStrategy.md#scenarii-ca-documentație-executabilă)

## Documentația executabilă a aplicației

| Prioritate | Lacună observată | Criteriu de închidere |
|---|---|---|
| P3 | Jurnalul comun acoperă trecerea din joc la decontare și reluare prin ambele adaptoare. Alegerea contractului și pasul forțat au încă probe separate. | Refolosiți formatul jurnalului pentru un exemplu scurt numai dacă apare o divergență între adaptoare la aceste tranziții. Asigurați o singură așteptare per stare publică. |

[Harta testelor executabile](../rentz/verification/ATF_ExecutableTests.md) verifică metodele și comenzile JVM pentru mutările mesei, punctaj, Automat și tranzițiile sesiunii.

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
| J7 · Release evidence | 95 / 97 | Rentz 0.36.0 has a verified portable dossier with 13 originals. The J7 archive includes an API 28 receipt that names the digest of the installed signed APK. It also retains the LangGraph review result. [Rentz manifest](../../release/0.36.0/release-validation.json) · [J7 archive](https://github.com/crististefanita/chess/blob/0b1fa576686427d69b933db9b7d30694e29f751a/release/0.18.2/reports/README.md) | Capture a short signed-APK smoke receipt with the installed identity, platform, expected and observed behavior, and original capture. |
| J4 · Commit-bound CI | 79 / 91 | J4 has a SHA-pinned workflow and a successful hosted run. Its artifact list is empty at review time. GitHub lists zero runs for the Rentz JVM qualification workflow. [J4 workflow](https://github.com/crististefanita/whist/blob/0d1b41ec53465c6f6be2b137abf67ac942534210/.github/workflows/whist-components.yml) · [J4 run](https://github.com/crististefanita/whist/actions/runs/44737166014) · [Rentz workflow](../../.github/workflows/rentz-jvm-qualification.yml) | Run the existing `quick` workflow on a full SHA and retain the original XML, log and receipt before the CI artifact expires. |
| J1 · Focused selection receipts | 92 / 96 | Rentz pins the revision, selector and original XML. J1 also documents the launch ID and ties each invocation to original XML and optional Extent bytes. [Rentz receipt](../rentz/verification/ATF_TestingGuide.md#focused-selection-receipt) · [J1 receipts](https://github.com/crististefanita/atf_j1/blob/e88dca217fd6f9808d975b07a002b70d711eb4f4/docs/testing/ATF_Test_Evidence.md) | Preserve the exact observed method population and its results when a narrow regression gates a change. |
| J8 · Shared oracle across adapters | 89 / 92 | Rentz reuses a journal for resumption and duplicate advance across Android and Web. J8 extracts normalized expected values with stable owner and comparison names through `EngineParity`. [Rentz executable map](../rentz/verification/ATF_ExecutableTests.md#next-hand-after-resume) · [J8 parity implementation](https://github.com/crististefanita/atf_j8/blob/e209ab60dc68a02d06d27116bade6a2b88f5a036/atf-governance/src/main/java/com/atf/governance/review/EngineParity.java) | Use the same input and expected public state for contract choice and forced pass when a change affects both adapters. |

### Auditul de disponibilitate

- **0.36.0.** The signed APK, checksum and 13 original files passed portable verification. The post-retention RAG reread confirmed all seven local gates for the same source. [Edition manifest](../../release/0.36.0/release-validation.json) · [Offline verification](../rentz/delivery/ATF_Release.md#portable-release-dossier)

- **0.34.0.** Manifestul indică 766 de teste și trei mâini native complete, în ordinea Rentz, Levate și Whist. La audit, cele 11 originale externe lipseau de la căile declarate, iar APK-ul și checksum-ul lipseau din dosarul local. Dosarul de calificare rămâne incomplet. [Manifestul ediției 0.34.0](https://github.com/crististefanita/rentz/blob/47f17e951cb5f47ed0125017ea6b368e5b0528ff/release/0.34.0/release-validation.json)
- **Recuperare 0.34.0.** APK-ul și checksum-ul recuperate din copia arhivată a catalogului public corespund manifestului. Verificarea portabilă returnează `INCOMPLETE` cu toate cele 11 chei ale originalelor lipsă.
- **0.35.0.** APK-ul și checksum-ul au fost confruntate cu manifestul. Cele două originale Android recuperate corespund după dimensiune și SHA-256. Dosarul returnează `INCOMPLETE` cu celelalte 11 chei lipsă. Proba nativă rămâne deschisă și se leagă de SHA-256 al APK-ului semnat instalat. [Indexul dovezilor Android](../rentz/adapters/README.md#native-original-recovery)

### Shift-left backed by JaCoCo

The ATF-AI coverage guide ties every measurement to its source, class files, executed cohort and native verdict. The Rentz recheck applies that model to `SessionRepositoryTest` on the production bytecode retained from 0.36.0. [ATF-AI coverage guide](https://github.com/crististefanita/ATF_AI/blob/edff91b9d9f643280ebdcf37a819def1eb5607fe/docs/quality/Test_Coverage.md)

```mermaid
flowchart LR
    accTitle: Move the stale owner contract to a JVM component
    accDescr: JaCoCo identifies the missed branch, the test compares the saved projection, and a negative control checks the oracle.
    MEASURE["Same bytecode · missed branch"] --> CASE["Revoked owner publication"]
    CASE --> ORACLE["False result and identical projection"]
    ORACLE --> VERIFY["Repeat measurement and negative control"]
```

| Cohort | JUnit | Branches in `publishIfCurrent` |
|---|---:|---:|
| Original component suite | 5 passed | 1/2 |
| With revoked owner regression | 6 passed | 2/2 |

- **Positive and rejected paths** — the current owner publishes. The revoked owner returns `false` and the actor projection keeps the same bytes.
- **Negative control** — removing only the stale-owner guard in an isolated copy fails the new case. The path used for coverage uses the unmodified production class.
- **Scope** — the counters belong to one method and its selected suite. The APK smoke keeps its own installed identity and evidence. Use the same class files and denominator for a repeat measurement. [Strategy](../rentz/verification/ATF_TestingStrategy.md#rulare-și-dovezi) · [JaCoCo counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)

The local evidence under `validation/rentz-036-comparison/repository-cohort-verified` includes the matching class hashes, JUnit logs, JaCoCo XML, execution data and negative-control verdict.

**Android JVM baseline on `3ee3400`.**

The normal debug test cohort passed all 185 cases with JaCoCo 0.8.13. It reached 1,664/2,835 lines (58.69%) and 1,464/2,184 branches (67.03%) in the Android app classes. The module report is `validation/rentz-036-comparison/android-jvm/jacoco.xml`.

The full suite already reached both `publishIfCurrent` branches indirectly. The focused case now verifies the rejection and byte-identical projection explicitly.

The next JVM candidate is the busy state reported by `SessionController.publish` on GAME versus MENU when the player is forced to pass. That method reached 13 of 20 branches. Keep touch and rendering proof for the real Android panel. [Session controller](../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/lifecycle/SessionController.java)
