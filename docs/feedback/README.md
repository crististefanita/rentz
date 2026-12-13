# Feedback și responsabilități

## Pe scurt

Criteriile de acceptanță sunt în registrele responsabile. Tabelul grupează prioritățile rămase, iar unele rânduri cuprind mai multe criterii. [Ghidurile Rentz](../rentz/README.md)

| Arie | Registru responsabil |
| --- | --- |
| Reguli și model | [Regulile și modelul Rentz Lab](ATF_Rentz.md) |
| Interfață și profil | [Acceptanța interfeței](ATF_Rentz_UI_ToDo.md) · [Realizări](ATF_Rentz_Achievements_ToDo.md) |
| Calitate și livrare | [Motor și verificare](ATF_RentzQuality.md) · [RAG și APK](ATF_Release_RAG.md) · [Cerințe de calitate](ATF_Comparative_Review.md) |
| Guvernanță comună | [Adopție și traduceri rămase](ATF_Shared_Governance.md) |

<a id="verified-progress"></a>

## Progres verificat

| Criteriu sau decizie | Dovadă sau temei | Efect asupra tabelului de priorități |
| --- | --- | --- |
| Domeniul livrării curente | Decizie de produs. [Android, Web și opțiunea iOS](../rentz/delivery/ATF_Release.md#calificarea-ios) | **5 → 4.** Android și Web sunt active. iOS nativ trece la prioritate foarte mică. |
| Politica Hard livrată | Comparația la patru locuri, proba samplerului și identitatea APK-ului semnat sunt verificate. [Decizia și originalele](../rentz/game/ATF_Learning.md#signed-0366-policy) | **4 → 3.** Comparația s-a închis cu decizia de a opri promovarea. |
| Apelant APK și progres local | [Controlul intrărilor înainte de jobul Windows](ATF_Release_RAG.md#first-private-apk-qualification) · [Reguli comune de reluare pentru Android și Web](../rentz/adapters/ATF_AchievementsProfile.md#local-progress-admission) | **3 → 3.** Rămân proba pe dispozitiv, transferul profilului și accesibilitatea. |

La închidere, consemnați criteriul acceptat și dovada originală. Actualizați tabelul când se schimbă ce mai rămâne de făcut într-un rând. Publicați edițiile verificate și confirmați sincronizarea copiei live cu origin/main.

<a id="todo-uri-active-prioritate-100"></a>

## Priorități deschise și criterii rămase

Tabelul are **3 priorități deschise**. Scorul de prioritate adună impactul /40, lacuna /30, lucrabilitatea /20 și datoria documentară /10. Scorurile ordonează lucrările în interiorul fiecărei clase P1, P2 și P3.

| Ordine | Prioritate și criteriu | Prioritate /100 | Restanță concretă |
|---:|---|---:|---|
| 1 | **P1 · Primul APK calificat din apelantul privat Actions** · [feedback de livrare](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | Candidatul din staging așteaptă un runner `rentz-release` online. Califică și publică APK-ul semnat cu originalele native și ZIP-ul de execuție. |
| 2 | **P1 · Identitate, progres și accesibilitatea realizărilor** · [backlog realizări](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | Califică importul și sincronizarea profilului, migrarea pragurilor și fusurilor, textul mărit și navigarea asistivă. |
| 3 | **P3 · Permisiunile rezervării pe GitHub** · [criteriul de distribuție](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Califică un depozit privat de test gol cu două conturi de scriere și unul de citire. Păstrează recipisa live și raportul Extent după eliberarea rezervării. |

<details>
<summary><strong>Legenda scorurilor și închiderea</strong></summary>

- **90–100** · Atenție imediată
- **75–89** · Risc sau impact ridicat
- **50–74** · Remediere planificabilă
- Lucrabilitatea ține cont de dimensiunea schimbării, dovezile disponibile și capacitatea responsabilului de a executa lucrarea.
- Închide criteriul de testare cu recipisa originală. Înregistrează retragerea din scop ca decizie de produs.

</details>

### Prioritate foarte mică

- **iOS nativ.** Reevaluează opțiunea când o decizie separată de produs o introduce în planul de livrare. [Criterii de admitere](../rentz/delivery/ATF_Release.md#calificarea-ios)

## Închidere și transfer

- [Originalele release-ului și dovezile instalării](../rentz/delivery/ATF_Retention.md#published-evidence-pair) · Edițiile publicate și retenția lor.
- [Reluare nativă, preflight ADB și verificările LangGraph](ATF_Release_RAG.md#android-native-resume) · Controalele integrate în livrare.
- [Registrul lansatoarelor în Quick](ATF_Release_RAG.md#apk-launcher-preflight) · [Reutilizarea bibliotecilor Maven](ATF_Release_RAG.md#offline-library-bootstrap)
- [Guvernanța testelor](../governance/ATF_Test_Changes_Baseline.md) · Sursa, verificarea și dovada pentru o schimbare de test.

## Biblioteci comune

Producătorul deține biblioteca, testele native și împachetarea. Feedbackul include versiunea, SHA-256, reproducerea și criteriul de acceptanță. [Contractele binare și probele locale](../../lib/README.md)

## Contract generic pentru guvernanță

API-ul tipizat de moștenire este calificat cu oracolul Jupiter existent. [Criteriile de acceptanță](ATF_Shared_Governance.md#remaining-reuse-boundary) · [Responsabilitate](../governance/Shared_Governance.md)

### Inventar executabil și runtime comun

[Infrastructura](../rentz/delivery/ATF_Infrastructure.md#rolurile-scripturilor-și-citirea-temp) deține verificările fizice ale workspace-ului. [Guvernanța comună](../governance/Shared_Governance.md) deține clasificarea sursei și inventarul runtime.
