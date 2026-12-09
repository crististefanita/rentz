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

```mermaid
flowchart LR
    accTitle: What does Android show when the table reopens?
    accDescr: On the first cold resume, Android can hold the last confirmed trick if a complete trick exists and the current trick is empty. Other resumes show the current table.
    OPEN["Resume table"] -->|checks| COLD{"First cold resume?"}
    COLD -->|no| TABLE["Show current table"]
    COLD -->|yes| BOUNDARY{"At a trick boundary?"}
    BOUNDARY -->|no| TABLE
    BOUNDARY -->|yes| PREVIEW["Show last confirmed trick"]
```

<details>
<summary><strong>Legend — What does Android show when the table reopens?</strong></summary>

- **Boundary.** A completed public trick and an empty current trick admit the preview. A partial trick or Rentz sequence uses the current table.
- **Clock.** A trick has 1,500 ms from the first drawable frame with movement, shrinking and fading in the final 500 ms and the same deadline through redraws. A newly settled Rentz sequence has its own 1,800 ms arrival window.
- **State.** The preview reads the public journal. Collection from a checkpoint is presentation only, with the original moves and score preserved.

</details>

| At the table | Presentation contract |
| --- | --- |
| Visible hand | Sort ♠ ♥ ♣ ♦ and ascending rank. Resolve the tap against card identity and current legality. A rejected manual tap briefly marks the card red and legal alternatives gold. Rentz keeps the legal highlights during delegation. |
| Seats and score | A seat has the same name at the table, on played cards and in history. Read Δ and Σ as points and total. After the last trick, the confirmed row supplies the score screen and its continue, table and history routes. |
| Advice | [Contract advice](screens/ContractAdvice.java) uses the visible hand and legal offers. Closing the choice or changing screen cancels its calculation. |
| Rentz sequence | Use the engine's opening rank for the selected seat count. Empty slots and opening anchors show available positions. An automatic move or a forced pass waits 550 ms after the active seat is shown, then uses the worker. |

[TrickPreview](table/TrickPreview.java) owns the display window. The retained host selection recorded 13 passing preview and input-permit cases after the SDK-stub attempt failed in JSON construction. That selection exercised frame and deadline behavior. [Retained Android results](../../../../../../../../../docs/rentz/adapters/ATF_Android.md#observed-android-evidence) · [Application contract](../../../../../../../README.md)
