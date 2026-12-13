# Lucrări deschise la realizările Rentz

## Pe scurt

[Ghidul profilului local](../rentz/adapters/ATF_AchievementsProfile.md) descrie catalogul livrat, progresul și regulile comune de reluare. Aici rămân lucrările care cer implementare sau dovezi de acceptanță.

<a id="profil-proveniență-și-progres"></a>

## Profil, proveniență și progres

| ID | Prioritate | Acceptanță rămasă |
| --- | --- | --- |
| ACH-01 | P1 | Califică schimbarea profilului și reconectarea unei identități remote asociate explicit. Verifică restaurarea independentă a progresului celor două profiluri. |
| ACH-02 | P1 | Califică importul repetat și retransmiterea dovezilor între dispozitive. Verifică acordarea unui singur credit pentru cheia formată din profil, partidă, mână, revizie și versiunea metricii. |
| ACH-04 | P1 | Califică partidele complete importate, confirmate prin **MATCH_END**, cu ordinea sosirilor la Rentz, ultimul loc atribuit, finalul timpuriu pentru K♥ sau 10♣ și loc comun la egalitate. Confirmă realizările pentru As și cartea minimă din tranzițiile acceptate. |
| ACH-05 | P1 | Definește migrarea fusului pentru zilele creditate și verific-o între dispozitive. Păstrează instantele UTC și calendarul folosit pentru fiecare credit istoric. |
| ACH-06 | P2 | Versiunează separat regulile catalogului și progresul salvat. Verifică migrarea explicită a pragurilor, păstrarea insignelor câștigate și proveniența dovezilor. |

## Meniu și accesibilitate

| Traseu | Acceptanță rămasă |
| --- | --- |
| Profil și detaliu | Deschide o realizare din profil și revino la aceeași selecție. Restaurează starea ecranului după un eventual import sau schimb de profil. |
| Antrenament | Parcurge catalogul virtualizat de 800 de intrări cu text mărit și TalkBack. Înregistrează ordinea focusului, navigarea prin filtre și detalii și poziția la întoarcere. |
| Rezultat final | Încheie ultima mână pe Android și verifică panoul de deblocare, închiderea și reluarea. Păstrează raportul Extent original și capturile. |

## Extinderea catalogului

Fiecare obiectiv nou cere un ID stabil, text EN/RO, prag și dovadă eligibilă pentru regulile Rentz. Măsoară ocaziile și reușitele la mese de 3–6 locuri, pe ambele dificultăți, și păstrează probe pozitive și negative pentru fiecare metrică. [Catalog și componente](../rentz/adapters/ATF_UiIntegration.md#realizări-și-profil-local)
