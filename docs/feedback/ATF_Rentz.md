# Lacunele active ale modelului Rentz

## Reguli și fidelitate

| Prioritate | Responsabil și diferență | Criteriu de închidere |
|---|---|---|
| P1 | Domeniul: catalogul păstrează magnitudini vizibile, dar asocierea cu „Classic”/„Traditional” și câmpurile rămase nu sunt confirmate. | Captură care identifică preset-ul și fiecare valoare, inclusiv recompensa Whist și sosirile etichetate pentru fiecare masă; comparații independente și dublare pe sub-joc. [Proveniența](../rentz/game/ATF_RuleSources.md) delimitează observația numerică. |
| P1 | Domeniul: instrucțiunile APK declară pachetul, levatele fără atu, captura 10♣ și excluderea ultimei alegeri de la pe-nevăzute; frontierele rămase și execuția originală au calificare distinctă. | Confirmați primul alegător, închiderea pentru dame/carouri, actorii terminați și ultimul loc în secvențe. Nu redeschideți ca necunoscute regulile deja ancorate în resurse; păstrați diferența dintre declarație și verificare în execuție. [Primul alegător în motor](../rentz/verification/ATF_ExecutableTests.md#contract-choice) |
| P2 | AI. Alegerea Normal folosește reperul simplu, iar continuarea Hard presupune adversari tactici și distribuiri fezabile. | [Criteriile strategice](ATF_RentzQuality.md#q08-forța-ai-se-măsoară-la-obiectivul-declarat) urmăresc calibrarea distribuirilor, alegerea sub-jocului, jocul cărții și admiterea codec-ului Android. |

<a id="qualified-match-schedule"></a>

## Programul configurabil al motorului

| Intrare | Contract verificat |
| --- | --- |
| Portofoliu valid | Aceleași sub-jocuri se aleg o singură dată de fiecare loc. Un portofoliu gol se refuză. |
| Meci cu 3–6 locuri | Numărul de mâini este numărul locurilor înmulțit cu numărul de jocuri active. Ultima alegere a fiecărui loc rămâne disponibilă doar la vedere. |
| Continuare publică | Motorul reia portofoliul și totalurile confirmate. Un jurnal cu un joc care lipsește din selecție se refuză. |
| Formatul curent | Configurările și jurnalele Android și Web pornesc cu portofoliul standard de opt jocuri. |

[API-ul motorului](../../rentz-lab-app/game-core/src/main/java/ro/rentzlab/core/schedule/MatchSchedule.java) · [Testele portofoliului](../../rentz-lab-app/game-core/src/test/java/ro/rentzlab/core/schedule/MatchScheduleUnitTest.java)

### Admiterea unei variante de punctaj

| Caz de calificat | Dovada cerută pentru Totale plus |
| --- | --- |
| Identitatea și alegerea | Exemplu cu opțiunea activată și dezactivată, cu un identificator distinct în jurnal. |
| Punctajul unei levate | O mostră de referință cu categoriile etichetate și valorile lor. Includeți un caz în care aceeași carte contribuie la două categorii. |
| Închiderea și alegerea pe nevăzute | Comparați punctarea la vedere și pe nevăzute, ultima levată și fondul complet, după regula de închidere observată. |
| Salvarea și reluarea | Confirmați identitatea variantei și totalurile după reluare. Păstrați compatibilitatea cu jurnalele celor opt jocuri standard. |

Totale plus intră în portofoliul disponibil după calificarea punctajului și a regulii de închidere. Pentru expunerea portofoliilor în Android sau Web, adăugați selecția și identitatea ei în formatul jurnalului înaintea calificării pe dispozitiv. [Sursele regulilor](../rentz/game/ATF_RuleSources.md)

## Integrare și infrastructură

| Prioritate | Responsabil și diferență | Criteriu de închidere |
|---|---|---|
| P1 | Referința: pornirea poate produce WebView negru pe configurația Android inspectată. | Identificați runtime-ul și cauza prin probe delimitate; un ecran utilizabil și instrucțiuni lizibile preced calificarea regulilor. Instalarea sau PID-ul procesului nu constituie succes funcțional. |

## Platforma iOS

**P1 · Responsabil: produsul Rentz.** Prima decizie este includerea iOS în produs. După aprobare, criteriile de mai jos se aplică unei livrări distincte. [Calificarea curentă](../rentz/delivery/ATF_Release.md#calificarea-ios)

- **Componente.** Rulați aceiași vectori pentru reguli, scor, Normal/Hard, configurare și reluare pe motorul iOS ales. Testați separat persistența și lifecycle-ul adaptorului.
- **Acceptanță nativă.** Fixați versiunile Xcode și iOS folosite, verificați matricea declarată și probați pe un iPhone fizic instalarea, o partidă, salvarea și reluarea.
- **Distribuție.** Identificați artefactul, semnarea și receiptele canalului iOS. Într-o probă negativă, prezentați APK și dovezi Android pentru o livrare care declară și iOS. Poarta viitoare trebuie să identifice dovada iOS absentă și să blocheze acea calificare.

## Contracte înrudite

- [Guvernanță reutilizabilă și adopția Kit](README.md#contract-generic-pentru-guvernanță)
- [Retenția probelor](../rentz/delivery/ATF_Infrastructure.md#retenția-cache-urilor-și-a-fixture-urilor)
- [Prezentare și scor](ATF_Rentz_UI_ToDo.md)

<a id="session-compatibility"></a>

## Compatibilitatea verificată a sesiunilor

Fișierul Android folosește schema de checkpoint 1. Rentz reia jurnalul cu regulile și profilul de scor consemnate. Fișierul este rescris atomic la următoarea salvare reușită.

| Intrare | Regulă de compatibilitate |
| --- | --- |
| Reguli absente, V1 sau V2 | Se păstrează închiderea istorică a mâinilor și punctajele **LABORATORY_V1**. Următoarea scriere consemnează explicit V2. |
| V3 | Se păstrează închiderea la capturarea cărților de punctaj și profilul **LABORATORY_V1**. |
| V4 | Se păstrează regula ultimului loc unic și punctajele **LABORATORY_V2**. |
| Câmpuri opționale | Deschiderea implicită este **ACTIVE_MIDDLE**, iar adversarii omiși se reconstruiesc din seed. **JACK**, lista explicită a adversarilor, originea comenzilor și realizările profilului asociat se păstrează la salvare și reluare. În lipsa datelor, progresul pornește gol. |
| Identitate incompatibilă | O schemă, o versiune de reguli, un profil de scor, o politică sau o deschidere necunoscută duce la refuzul citirii și al primei scrieri. Fișierul original rămâne identic octet cu octet. |

Cazurile la cinci locuri verifică punctajul mâinii și totalurile după continuare. La o schimbare de format, de scor sau de opțiuni ale profilului, consemnați identitățile afectate și regulile de migrare, apoi extindeți matricea de fixture-uri. [Cazurile originale cu stocare pe disc](../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/migration/SessionMigrationComponentTest.java) · [Procedura pentru dovezile Quick](../rentz/verification/ATF_Qualification.md#quick-jvm-impact)
