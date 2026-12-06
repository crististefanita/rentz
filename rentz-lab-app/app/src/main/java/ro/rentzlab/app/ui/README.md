# Rentz presentation

## At a glance

The application projects the public Rentz observation into the `card-table-ui` renderers. The engine owns rules and the journal, while the AI owns opponent decisions. The UI receives neither the deal seed nor opponents' hands.

| Package | Contract |
|---|---|
| [copy](copy/RentzUiText.java) | Romanian and English text, English by default, labels and all eight Rentz subgames. |
| [profile](profile/ProfileSettings.java) | NFC names of 1–10 code points, durable preferences and visible I/O failures. Seat identity stays stable. |
| [navigation](navigation/InputPermit.java) | Retains choices and admits a single command for the current frame revision and route. |
| [table](table/RentzTableContent.java) | The revealed hand, current legal moves, the engine's active player, public plays and actual sequence slots. |
| [score](score/README.md) | Confirmed results in seat order, measured widths and the responsive history grid. |
| [screens](screens/RentzMenus.java) | Menu, setup, contract selection and [hand score](screens/RentzHandScoreScreen.java). The table has a fixed viewport. Score details can scroll. |
| [window](window/WindowContent.java) | Provides usable space and insets explicitly to the shared widgets. |
| [collection](collection/UiLists.java) | Ordered, immutable lists using Java 8 APIs available on the minimum Android version. |

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Shared rendering and local command ownership
    accDescr: The renderer emits the selected identity. The frame permit validates the current route and revision before Rentz applies a command.
    MODEL[Rentz observation] -->|projects public information| ADAPTER[Rentz adapter]
    ADAPTER -->|feeds| SHARED[Shared renderer]
    SHARED -->|emits selection identity| GUARD[Frame permit]
    GUARD -->|validates route and revision| COMMAND[Rentz command]
```

<details>
<summary><strong>Legend — Shared rendering and local command ownership</strong></summary>

- The renderer sends the selected identity.
- The adapter checks the selected identity against the current legal moves. The controller checkpoints before calculating on a separate copy, and navigation or suspension invalidates the earlier callback.

</details>

<a id="continuitate-și-limite"></a>

## Continuity and boundaries

- `TrickPreview` observes new public events and supplies the cards and winning seat to the shared animator. The window lasts 1,500 ms. Movement, shrinking and fading occur in the final 500 ms.
- The first resume after a cold start shows the last confirmed trick from the journal when the game is still at that trick boundary. Timing starts at the first drawable frame. Redraws use the existing deadline. Subsequent resumes in the same process continue from the current table.
- A partial trick and the Rentz sequence keep their current display. Collecting from a checkpoint is a presentation operation. The journal and score retain their recorded values.
- The visible hand uses ♠ ♥ ♣ ♦ order and ascending rank. The adapter resolves selections by card identity and current legality.
- On a manual turn a rejected tap briefly marks the card red and legal alternatives gold. The Rentz sequence keeps legal cards highlighted when play is delegated.
- Each opponent has the same seat name at the table, on played cards and in history. The frame shows Δ and Σ. Its accessible description spells out the points and total.
- After the last trick, the score screen uses the confirmed history row. The player can continue, return to the table or open history.
- [AI advice](screens/ContractAdvice.java) uses only the revealed hand observation and the player's legal choices. The dialog cancels the calculation when the choice closes or the screen changes.
- The Rentz board uses the engine's actual opening rank for each seat count. Empty slots and opening anchors represent available positions.
- The UI displays the active seat after the first frame and waits 550 ms before each automatic move, including a forced pass. Calculation runs on the worker. Per-opponent card-flight animation has a separate qualification.

[Application contract](../../../../../../../README.md)
