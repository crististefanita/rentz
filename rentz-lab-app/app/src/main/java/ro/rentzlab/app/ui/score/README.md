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

| | Hand column | Player columns |
|---|---|---|
| Header | “Hand · game” | Name, Δ and Σ |
| Rows | Hand identity and chooser | Delta and total for each seat |

- Horizontal scrolling moves the player header and values together.
- Vertical scrolling uses one viewport for both halves of each row.
- The header and legend stay visible vertically when the first row fits entirely. A shorter window scrolls the complete content.

## Invariants for future changes

- Measure names, labels and numbers with the style that renders them. Wrap the hand column and preserve the width of numeric values, including the minus sign.
- Apply the same dimensions to header and cells. Row height is the greater of the hand description and player values so both halves line up.
- Use the seat as player identity. A name edit changes the label. The seat, delta and total still come from the same confirmed record.
- Check the complete width of the last group. Text can appear in the Android hierarchy while its cell is only partly visible.
- Use a legal deterministic journal to test a long grid. Components check projection and restore. Android checks gestures, measurement and access to both ends of the table.
- On resize, identify the vertical scroll container. A tall window scrolls the rows, while a short window scrolls the outer container to keep rows and legend reachable.
- Measure gestures using logical Android hierarchy coordinates. On API 28, the PNG can keep its physical size after WindowManager applies a smaller logical size.

## Contributions and places

- Tap the underlined hand label to open its details. Returning preserves the grid and scroll position.
- In Totals, Q♦ contributes to both Queens and Diamonds. Contribution counts stay raw and the displayed points already include doubling.
- Rentz uses the engine's recorded finish order. The player with cards remaining finishes last and is the only one awarded zero in the current profile.
- Historical journals retain their profile's awards, including ties at zero. Hand details use the restored session's profile.
- Help shows `0` for an existing seat with a zero award and `—` for an absent seat. Trick prices on that screen use the same profile.
- Restore replays the canonical journal and rebuilds public results. A synthetic summary explicitly indicates when details are unavailable.

Whist supplies the neutral style. Rentz owns the points and labels. The Web renderer consumes the canonical grid directly. [Adaptive history in ATF](../../../../../../../../../../docs/rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz)
