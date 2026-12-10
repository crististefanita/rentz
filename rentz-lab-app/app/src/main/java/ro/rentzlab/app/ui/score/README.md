# Istoricul scorului Rentz

## Pe scurt

Grila prezintă câte un rând pentru fiecare mână confirmată. Coloana din stânga identifică mâna, sub-jocul și alegătorul. Fiecare jucător are două valori, **Δ** pentru punctele mâinii și **Σ** pentru totalul confirmat.

| Responsabilitate | Sursă |
|---|---|
| Proiecția datelor | [RentzScoreContent](RentzScoreContent.java) adaptează [ScoreSettlement](../../../../../../../../../game-core/src/main/java/ro/rentzlab/core/score/ScoreSettlement.java) și [ScoreStandings](../../../../../../../../../game-core/src/main/java/ro/rentzlab/core/score/ScoreStandings.java). Aceeași clasă este compilată pentru WEB: ordinea locurilor, Δ:/Σ:, contribuțiile și clasamentul au o singură proiecție. |
| Limbaj și roluri | [RentzText](../copy/RentzText.java) este portabil; [RentzScoreLayout](RentzScoreLayout.java) selectează ponderile din `ScoreGridStyle` și separatorul comun adaptoarelor. AAR-ul deține widgeturile Android; browserul consumă aceleași modele portabile. |
| Calculul dimensiunilor | [HistoryGridMetrics](HistoryGridMetrics.java) este o fațadă de compatibilitate peste `ro.cardtable.ui.score.HistoryGridMetrics`; nu mai duplică algoritmul. |
| Randarea și gesturile | [RentzHistoryGrid](RentzHistoryGrid.java) păstrează ID-urile aplicației și callback-ul mâinii; `ScoreHistoryView` din AAR măsoară textul, aliniază celulele și sincronizează derularea. |
| Dialogul | [RentzHistoryView](../screens/RentzHistoryView.java) rezolvă numele afișate, mesajul pentru istoricul gol și dimensiunea ferestrei. |
| Detaliul mâinii | [RentzHandDetails](RentzHandDetails.java) afișează profilul, alegătorul, multiplicatorul din titlu, contribuțiile și scorurile confirmate. |
| Rezultatul compact | [RentzSettlementTable](RentzSettlementTable.java) transmite conținutul confirmat către `ScoreTableView` din AAR: un rând per loc, coloane Jucător/Δ:/Σ: și text normal. Detaliile se deschid separat. |
| Ajutorul din meniu | [RentzAwardGrid](RentzAwardGrid.java) afișează premiile profilului efectiv, în ordinea sosirii, pentru mesele de 3–6 jucători. |

## Cum se păstrează contextul

```mermaid
flowchart LR
    accTitle: Ce zonă derulează istoricul?
    accDescr: Măsoară un rând complet cu stilurile textului afișat. Dacă încape, derulează rândurile sub antetul păstrat. Altfel derulează întregul conținut.
    MEASURE["Măsoară un rând complet"] -->|compară cu fereastra| FIT{"Încape primul rând?"}
    FIT -->|da| BODY["Derulează rândurile"]
    FIT -->|nu| FULL["Derulează tot conținutul"]
```

<details>
<summary><strong>Legendă — Ce zonă derulează istoricul?</strong></summary>

- **Rânduri.** Eticheta mâinii și celulele jucătorilor partajează zona de derulare verticală. Antetul și legenda rămân vizibile dacă primul rând încape integral.
- **Conținut integral.** Într-o fereastră scundă, containerul exterior derulează pentru a păstra accesul la rânduri și legendă.
- **Orizontal.** Mută împreună antetele jucătorilor și celulele Δ și Σ. Eticheta mâinii identifică sub-jocul și alegătorul.

</details>

## Decizii de păstrat la următoarea schimbare

| Punct de verificare | Control |
| --- | --- |
| Text și aliniere | Măsoară numele, etichetele și numerele cu semn în stilurile de afișare. Permite împărțirea descrierii mâinii pe mai multe linii, folosește aceleași lățimi pentru antet și corp și alege înălțimea maximă a celor două jumătăți ale rândului. |
| Identitate și reluare | Locul este identitatea, iar numele este eticheta lui. Compară mâna, delta și totalul înainte și după restaurarea unui jurnal determinist. |
| Ultima coloană și gesturi | Verifică limitele complete ale ultimului grup, inclusiv valorile numerice. Folosește coordonatele logice din ierarhie. Pe API 28, PNG-ul poate păstra dimensiunile fizice după ce WindowManager micșorează fereastra logică. |

[HistoryGridMetricsTest](../../../../../../../test/java/ro/rentzlab/app/ui/score/HistoryGridMetricsTest.java) acoperă măsurarea rândurilor și ferestrei. [RentzHistoryReplayTest](../../../../../../../test/java/ro/rentzlab/app/ui/score/RentzHistoryReplayTest.java) acoperă valorile confirmate și egalitățile restaurate. [RentzScoreContentTest](../../../../../../../test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) verifică valorile proiectate în scor. [Rezultate Android păstrate](../../../../../../../../../../docs/rentz/adapters/ATF_Android.md#observed-android-evidence)

## Contribuții și locuri

- Atinge eticheta subliniată a unei mâini pentru a deschide detaliul. Întoarcerea păstrează aceeași grilă și poziția de derulare.
- La Totale, Q♦ contribuie atât la dame, cât și la carouri. Numărul contribuțiilor rămâne brut, iar punctele afișate includ deja dublarea.
- La Rentz, locurile urmează ordinea înregistrată de motor. Ultimul loc îi revine jucătorului cu cărți rămase și primește singur zero în profilul curent.
- Jurnalele cu profil istoric își păstrează premiile, inclusiv când mai multe locuri au primit zero. Detaliul folosește profilul sesiunii restaurate.
- În ajutor, un loc existent cu premiu zero afișează `0`, iar un loc care nu există la acea masă are marcajul `—`. Prețurile levatelor din același ecran vin din același profil.
- Reluarea reexecută jurnalul canonic și reconstruiește rezultatele publice. Un sumar sintetic fără detalii arată explicit lipsa lor.

Stilul neutru vine din biblioteca Whist; punctajele și vocabularul rămân în adaptorul Rentz. Rendererul WEB primește tabelul canonic, fără să reconstruiască punctele din alte celule. [Istoricul adaptiv în ATF](../../../../../../../../../../docs/rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz)
