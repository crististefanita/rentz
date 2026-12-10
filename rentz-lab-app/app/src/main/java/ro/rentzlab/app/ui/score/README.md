# Rentz score history

## At a glance

The grid has one row per confirmed hand. Its left column identifies the hand, subgame and chooser. Each player has two values, **Δ** for hand points and **Σ** for the confirmed total.

| Responsibility | Source |
|---|---|
| Data projection | [RentzScoreContent](RentzScoreContent.java) adapts [ScoreSettlement](../../../../../../../../../game-core/src/main/java/ro/rentzlab/core/score/ScoreSettlement.java) and [ScoreStandings](../../../../../../../../../game-core/src/main/java/ro/rentzlab/core/score/ScoreStandings.java). The same class is compiled for Web and projects seat order, Δ:/Σ:, contributions and standings. |
| Text and roles | [RentzText](../copy/RentzText.java) is portable. [RentzScoreLayout](RentzScoreLayout.java) selects column weights and a shared separator from `ScoreGridStyle`. The AAR supplies Android widgets. The browser uses the same portable models. |
| Dimensions | [HistoryGridMetrics](HistoryGridMetrics.java) is a compatibility facade for `ro.cardtable.ui.score.HistoryGridMetrics`. |
| Rendering and gestures | [RentzHistoryGrid](RentzHistoryGrid.java) supplies application IDs and the hand callback. The AAR's `ScoreHistoryView` measures text, aligns cells and synchronizes scroll positions. |
| Dialog | [RentzHistoryView](../screens/RentzHistoryView.java) selects display names, empty-state text and window size. |
| Hand details | [RentzHandDetails](RentzHandDetails.java) shows the profile, chooser, multiplier in the title, contributions and confirmed scores. |
| Compact result | [RentzSettlementTable](RentzSettlementTable.java) passes confirmed content to the AAR's `ScoreTableView`. It shows one row per seat, Player/Δ:/Σ: columns and regular text. Open details separately. |
| Help | [RentzAwardGrid](RentzAwardGrid.java) shows awards in finish order for the actual profile and 3–6 seats. |

## Keeping context while scrolling

```mermaid
flowchart LR
    accTitle: Which viewport scrolls the history?
    accDescr: Measure a complete row using the rendered text styles. When it fits, scroll rows below the retained header. Otherwise scroll the full content.
    MEASURE["Measure a complete row"] -->|compares with viewport| FIT{"First row fits?"}
    FIT -->|yes| BODY["Scroll rows"]
    FIT -->|no| FULL["Scroll full content"]
```

<details>
<summary><strong>Legend — Which viewport scrolls the history?</strong></summary>

- **Rows.** The hand label and player cells share a vertical viewport. Keep the header and legend visible when the first row fits entirely.
- **Full content.** A short viewport scrolls the outer container so the rows and legend are reachable.
- **Horizontal.** Move player headings and their Δ and Σ cells together. The hand label identifies the contract and chooser.

</details>

## Invariants for future changes

| Review point | Check |
| --- | --- |
| Text and alignment | Measure names, labels and signed numbers in their rendered styles. Let the hand description wrap, share the same column dimensions across header and body, and take the greater height of each row's two halves. |
| Identity and replay | Use the seat as identity and the name as its label. With a deterministic journal, compare the hand, delta and total before and after restore. |
| Last column and gesture | Check the full bounds of the last group, including the numeric values. Use logical hierarchy coordinates. On API 28 the PNG can retain its physical dimensions after WindowManager reduces the logical window. |

[HistoryGridMetricsTest](../../../../../../../test/java/ro/rentzlab/app/ui/score/HistoryGridMetricsTest.java) covers row and viewport measurement. [RentzHistoryReplayTest](../../../../../../../test/java/ro/rentzlab/app/ui/score/RentzHistoryReplayTest.java) covers confirmed values and restored ties. [RentzScoreContentTest](../../../../../../../test/java/ro/rentzlab/app/ui/score/RentzScoreContentTest.java) checks the projected score values. [Retained Android results](../../../../../../../../../../docs/rentz/adapters/ATF_Android.md#observed-android-evidence)

## Contributions and places

- Tap the underlined hand label to open its details. Returning preserves the grid and scroll position.
- In Totals, Q♦ contributes to both Queens and Diamonds. Contribution counts stay raw and the displayed points already include doubling.
- Rentz uses the engine's recorded finish order. The player with cards remaining finishes last and is the only one awarded zero in the current profile.
- Historical journals retain their profile's awards, including ties at zero. Hand details use the restored session's profile.
- Help shows `0` for an existing seat with a zero award and `—` for an absent seat. Trick prices on that screen use the same profile.
- Restore replays the canonical journal and rebuilds public results. A synthetic summary explicitly indicates when details are unavailable.

Whist supplies the neutral style. Rentz owns the points and labels. The Web renderer consumes the canonical grid directly. [Adaptive history in ATF](../../../../../../../../../../docs/rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz)
