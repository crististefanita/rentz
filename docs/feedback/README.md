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
| Reluarea offline a acceptanței native | Lansatorul refolosește regresia și buildul UI fixate. [Controalele reluării](ATF_Release_RAG.md#android-native-resume) · [Implementarea calificată](https://github.com/crististefanita/rentz/commit/bdaf101138ee891fd4892ec03c4d834e40eebab2) | **16 → 15.** S-a închis rândul pentru implementarea offline. Proba pe dispozitiv rămâne în calificarea primului APK privat. |
| Verificarea registrului lansatoarelor în Quick | Rularea găzduită a verificat registrul și ambele ediții păstrate. [Criteriul și recipisa registrului](ATF_Release_RAG.md#apk-launcher-preflight) | **15 → 15.** Criteriul s-a închis în registrul de livrare. |
| Reutilizarea perechilor Maven JAR/POM verificate | Quick găzduit a instalat șase perechi în cache nou. Probele locale au verificat șase reutilizări în cache pregătit și o singură reinstalare după alterare. [Criteriul și recipisele cache-ului](ATF_Release_RAG.md#offline-library-bootstrap) | **15 → 15.** Criteriul s-a închis în registrul de livrare. |
| Politica numelui în dialogul comun | Filtrul Whist fixat acceptă zece puncte de cod după normalizare. Trei cazuri Android de componentă acoperă tastarea, lipirea și validarea la salvare. [Criteriul și cazurile originale](ATF_Rentz_UI_ToDo.md#name-dialog-policy) | **15 → 14.** S-a închis criteriul filtrului. Focusul și rutele la text mărit rămân în acceptanța UI. |
| Compatibilitatea sesiunilor și migrarea scorului | Trei cazuri Android de componentă pe fișiere verifică reluarea cu scor, salvarea atomică și refuzul cu păstrarea originalului. [Regulile versiunilor și cazurile originale](ATF_Rentz.md#session-compatibility) | **14 → 13.** S-a închis criteriul de compatibilitate pentru identitățile de checkpoint acceptate. |
| Acceptanța nativă a meniului și istoricului | Android API 28 a confirmat focusul și tastatura, tragerea și fling-ul din coloana fixă, plus revenirea la același rând după un singur detaliu pe mese de 3–6 locuri. [Acceptanța](ATF_Rentz_UI_ToDo.md#native-menu-history) | **13 → 12.** U10–U11 s-a închis. Rutele negative ale profilului la text mărit rămân în U02–U03. |
| Portabilitatea exemplului Test Kit | IntelliJ IDEA 2024.3.7.1 a importat consumatorul separat din depozitul Maven izolat. Testul a verificat verdictul acceptat și excepția JUnit originală folosind Kit-ul publicat. [Importul offline și reproducerea](../../lib/README.TestKit.md#offline-intellij-import) | **12 → 11.** S-a închis criteriul de import. |
| Masa nativă, tura și scorul | Android API 28 a verificat masa compactă și scorul confirmat la 3, 5 și 6 locuri. [Acceptanța](ATF_Rentz_UI_ToDo.md#compact-native-table) | **11 → 10.** U01, U04, U05, R02, U07, S01 și S04 se închid pentru profilul nativ. |
| Ritmul și anularea AutoPlay pe Android | Jurnalul original și trasarea cadrelor confirmă delegarea, navigarea, pauza de sistem și resetarea la mâna nouă. [Acceptanța](ATF_Rentz_UI_ToDo.md#android-autoplay-timing) | **10 → 9.** Criteriul APK se închide. Oprirea redării Web rămâne în feedbackul UI. |
| Contractul variantelor și programul configurabil | Motorul a verificat portofoliile reduse și reluarea publică la 3–6 locuri. [Contractul și cazurile](ATF_Rentz.md#qualified-match-schedule) | **9 → 8.** Contractul motorului este calificat. Alegerea în interfață și punctajul Totale plus au cerințe de admitere proprii. |
| Moștenirea tipizată a testelor | Oracolul Jupiter a calificat rezolvarea generică folosită de inventarul Rentz. [API și cazuri](ATF_Shared_Governance.md#remaining-reuse-boundary) | **8 → 7.** API-ul reutilizabil este calificat în Rentz. |
| Regulile și punctajul Rentz Lab | Decizie de produs. [Contractul regulilor](../rentz/game/ATF_RuleSources.md) | **7 → 6.** Produsul folosește regulile și profilurile proprii. Criteriul de comparație a fost retras. |
| Domeniul acceptanței native | Decizie de produs. [Acceptanța Android](../rentz/adapters/ATF_Android.md) | **6 → 5.** Acceptanța pe dispozitiv acoperă APK-ul Rentz Lab. Criteriul extern de pornire a fost retras. |
| Domeniul livrării curente | Decizie de produs. [Android, Web și opțiunea iOS](../rentz/delivery/ATF_Release.md#calificarea-ios) | **5 → 4.** Android și Web sunt active. iOS nativ trece la prioritate foarte mică. |

La închidere, consemnați criteriul acceptat și dovada originală. Actualizați tabelul când se schimbă ce mai rămâne de făcut într-un rând. Publicați edițiile verificate și confirmați sincronizarea copiei live cu origin/main.

<a id="todo-uri-active-prioritate-100"></a>

## Priorități deschise și criterii rămase

Tabelul are **4 priorități deschise**. Scorul de prioritate adună impactul /40, lacuna /30, lucrabilitatea /20 și datoria documentară /10. Scorurile ordonează lucrările în interiorul fiecărei clase P1, P2 și P3.

| Ordine | Prioritate și criteriu | Prioritate /100 | Restanță concretă |
|---:|---|---:|---|
| 1 | **P1 · Primul APK calificat din apelantul privat Actions** · [feedback de livrare](ATF_Release_RAG.md#first-private-apk-qualification) | 82 (36+25+14+7) | [Dovezile APK-ului public](../../release/README.md) sunt verificate. Califică o ediție pe runnerul privat `rentz-release` și leagă APK-ul semnat, rapoartele native și ZIP-ul acelei rulări de publicare. |
| 2 | **P1 · Identitate, progres și accesibilitatea realizărilor** · [backlog realizări](ATF_Rentz_Achievements_ToDo.md) | 74 (30+21+15+8) | Califică importul și sincronizarea profilului, migrarea pragurilor și fusurilor, textul mărit și navigarea asistivă. |
| 3 | **P2 · Promovarea AI și calibrarea lumilor** · [calitatea Rentz](ATF_RentzQuality.md) | 82 (33+26+15+8) | Compară pe distribuiri noi, documentează samplerul și verifică politica selectată în APK-ul semnat. |
| 4 | **P3 · Permisiunile rezervării pe GitHub** · [criteriul de distribuție](ATF_Release_RAG.md#calificarea-permisiunilor-pe-canalul-github) | 56 (25+19+6+6) | Califică un depozit privat de test gol cu două conturi de scriere și unul de citire. Păstrează recipisa live și raportul Extent după eliberarea rezervării. |

<details>
<summary><strong>Legenda scorurilor și închiderea</strong></summary>

- **90–100** · Atenție imediată. **75–89** · Risc sau impact ridicat. **50–74** · Remediere planificabilă.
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
