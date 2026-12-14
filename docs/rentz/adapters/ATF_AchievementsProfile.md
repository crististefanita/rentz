# Achievements and local profile

## At a glance

The local profile identifies progress, the game journal proves eligibility, and each achievement credits distinct evidence up to its target. On Android, **Achievements** presents 18 gameplay milestones and **Training** presents 800 objectives. The browser presents the combined catalog and stores progress in its own local profile.

## Profile identity

```mermaid
flowchart LR
    accTitle: Opening or creating a local profile
    accDescr: Each platform loads a local UUID and calendar zone. It creates a new pair when none is stored.
    START["Open the app"] -->|reads local identity| FOUND{"Profile already stored?"}
    FOUND -->|yes| READ["Load UUID and zone"]
    FOUND -->|no| CREATE["Generate UUID and assign zone"]
    CREATE -->|persists| READ
    READ -->|scopes| PROGRESS["Achievement progress"]
```

<details>
<summary><strong>Legend — Which fields identify the profile</strong></summary>

- **Android** — `ProfileSettings` stores the UUID and the system time zone at creation in the `rentz-ui` preferences. The saved zone is used when the device time zone later changes.
- **Browser** — `RentzBrowserProfile` creates a UUID with `UTC` and puts the pair in the versioned progress field. Pages keeps it under the current origin in `localStorage`.
- **Display** — the preferred name and language are presentation choices. Achievement ownership follows profile identity, and seat ownership follows the game.

</details>

| What the app preserves | Android | Browser |
|---|---|---|
| Display name | Preference `name`, with the UI default when empty | `name`, separate from progress |
| Match and progress | `session.json` includes the journal and achievement marks for the current identity | Separate `checkpoint` and `progress` fields in the stored object |
| Results | `rentz-rankings-v1` in UI preferences | `rankings` in the stored object |

Cross-device sync, profile switching and importing progress are tracked separately as planned work. [Profile backlog](../../feedback/ATF_Rentz_Achievements_ToDo.md#profil-proveniență-și-progres)

[Android profile settings](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/profile/ProfileSettings.java) · [Browser profile adapter](../../../atf-ui-browser/src/main/java/ro/rentzlab/browser/RentzBrowserProfile.java)

<a id="local-name-policy"></a>

## Editing the display name

```mermaid
flowchart LR
    accTitle: Validating an edited player name on Android
    accDescr: Android validates a candidate name for the current table before writing a preference. A rejected edit leaves the previous name active.
    EDIT["Name edit or reset"] -->|normalizes| VALID{"Valid and available?"}
    VALID -->|no| KEEP["Preserve existing name"]
    VALID -->|yes| SAVE{"Preference write succeeds?"}
    SAVE -->|no| KEEP
    SAVE -->|yes| APPLY["Display the new name"]
```

<details>
<summary><strong>Legend — What a name edit changes</strong></summary>

- **Name rule** — trim and normalize to NFC, then allow up to ten Unicode code points using letters, digits, spaces, apostrophes or hyphens. Reset saves the empty preference and displays the default label.
- **Active table** — reject a collision with an opponent's seat name. New games avoid the chosen human name when assigning opponents, and existing matches keep their recorded opponent order.
- **Android dialog** — opening the editor from the table invalidates the displayed frame and suspends the controller. On dismissal the same match is loaded before any turn can continue.

</details>

Changing the name preserves the profile UUID, calendar and previously recorded achievement marks. The Android store reports a failed synchronous preference write to the owner. In Pages, a storage failure can leave the new value active only in memory. [Profile tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/profile/ProfileSettingsTest.java) · [Input component cases](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/ui/profile/RentzNameInputComponentTest.java) · [Lifecycle](../game/ATF_Lifecycle.md) · [Browser persistence](../../../atf-ui-browser/README.md#browser-resumption)

## Eligibility from accepted play

The recorder observes accepted commands and constructs evidence when the engine settles a hand. A goal can become eligible even while earlier goals in the suggested order remain locked.

```mermaid
flowchart LR
    accTitle: Evaluating achievement eligibility
    accDescr: A settled hand must match the contract, required play provenance and goal conditions. Rejection has a specific reason.
    HAND["Settled hand and command provenance"] -->|checks| MODE{"Contract and play mode match?"}
    MODE -->|no| DENY["Explain eligibility blocker"]
    MODE -->|yes| GOAL{"Context and objective met?"}
    GOAL -->|no| DENY
    GOAL -->|yes| CREDIT["Eligible evidence"]
```

<details>
<summary><strong>Legend — What the engine can prove</strong></summary>

- **Manual hand** — require at least one manual card and zero delegated or unknown human choices or plays. Opponent turns and forced passes do not invalidate manual evidence.
- **Manual match** — require the confirmed final hand, verified human decisions throughout and at least one manually played card. Confirmed ties share a rank, and the podium criterion also requires finishing ahead of the last place.
- **Context and objective** — use the actual table size, difficulty, contract, scoring categories or tactical facts reconstructed from accepted plays. The details view can explain the same refusal as the eligibility check.

</details>

| Recorded origin | Effect on local eligibility |
| --- | --- |
| `MANUAL` | A human card counts toward manual play. |
| `DELEGATED` | The assisted hand can earn assisted progress. A delegated human choice or card disqualifies manual evidence. |
| `AUTOMATIC` | An opponent turn or a forced pass can coexist with manual evidence. A forced pass earns no manual card credit. |
| `UNKNOWN` | Old commands without an origin restore as unknown. They supply no evidence of manual play. |

[Provenance and replay component](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementPilotTest.java) · [Forced-pass and match provenance component](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java)

The 18 gameplay rules are generated from YAML, six per difficulty. The catalog binds stable IDs, modes, metrics, thresholds and localized text, and build-time validation rejects invalid declarations. The Training catalog retains 500 Easy, 200 Medium and 100 Hard objectives. [Executable rules](../../../rentz-lab-app/app/src/main/achievement-rules/rentz-gameplay-achievements.yaml) · [Command recorder](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/achievements/AchievementHand.java)

## Crediting distinct evidence

```mermaid
flowchart LR
    accTitle: Deciding whether eligible evidence advances progress
    accDescr: Eligibility is followed by a threshold and duplicate check. A day goal also needs a strictly later day in the profile calendar.
    EVIDENCE["Eligible evidence"] -->|derives unit key| UNIQUE{"Below target and key new?"}
    UNIQUE -->|no| KEEP["Keep progress"]
    UNIQUE -->|yes| DAY{"Day goal and day not later?"}
    DAY -->|yes| KEEP
    DAY -->|no| ADD["Append key and UTC timestamp"]
```

<details>
<summary><strong>Legend — How repeat credit is rejected</strong></summary>

- **Match identity** — combine player count with the generator's effective 48-bit seed. Different raw seeds that reproduce the same deal stream share a key.
- **Progress** — each achievement has its own mark list. Replaying a previously credited hand or revisiting a satisfied target keeps the count.
- **Calendar** — day marks require both a different match and a date later than the previous credited day, interpreted in the profile's stored zone. The device clock provides the instant.

</details>

| Evidence unit | Part of the key |
|---|---|
| `HAND` | Match identity and hand number |
| `CONTRACT` | Contract ID |
| `TABLE` | Player count |
| `MATCH`, `DAY` | Match identity |

[Progress and deduplication](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/achievements/AchievementProgress.java) · [Effective deal identity](../game/ATF_Learning.md#identitatea-distribuirii-și-expunerea)

## Persistence and notifications

```mermaid
flowchart LR
    accTitle: Saving progress and deciding whether to show a notice
    accDescr: Android commits the session and marks in one file. Pages returns the checkpoint and progress as fields for its local transport.
    UPDATE["Confirmed play and updated marks"] -->|selects platform| PLATFORM{"Android or browser?"}
    PLATFORM -->|Android| NATIVE["Commit session.json atomically"]
    PLATFORM -->|browser| WEB["Return checkpoint and progress"]
    NATIVE -->|after commit| NOTICE{"Gameplay marks increased?"}
    WEB -->|after evaluation| NOTICE
    NOTICE -->|yes| SHOW["Offer a transient notice"]
    NOTICE -->|no| QUIET["Show score or current table"]
```

<details>
<summary><strong>Legend — What survives reopening</strong></summary>

- **Android** — the owner credits newly settled hands and writes their marks with the session. A failed write leaves the previous checkpoint and progress in effect.
- **Browser** — after an accepted action the adapter revisits the available settled hands and the evidence keys suppress repeat credit. The transport writes the returned fields as one local-storage object when storage is available.
- **Notice** — Android consumes the notice once at the matching score, with a preview of unlocks and partial progress. The browser notice is transient, and reconstructing a checkpoint alone does not award marks or recreate the notice.

</details>

<a id="local-progress-admission"></a>

| Restoring local progress | Admission rule |
| --- | --- |
| Profile | Each adapter reads its existing format and parses the profile UUID and saved time zone. Android applies marks only to the matching local profile. |
| Marks | The shared validator checks each achievement ID, goal, evidence key and duplicates. |
| Days | Daily marks need distinct matches and strictly increasing dates in the saved time zone. |
| Refusal | Invalid progress is refused on read. The original stored value is preserved by the read operation. |

[Android checkpoint tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) · [Browser restore tests](../../../atf-ui-browser/tests/ro/rentzlab/browser/RentzBrowserComponentTest.java) · [Checkpoint admission](../game/ATF_Lifecycle.md#citirea-checkpoint-ului)

## Browsing objectives

```mermaid
flowchart LR
    accTitle: From an achievement catalog to a filtered view
    accDescr: The Android view chooses Gameplay or Training and applies combined filters. Choosing a row shows the rule and latest eligible evidence.
    ROUTE["Achievements or Training"] -->|selects catalog| FILTER["Text and filters"]
    FILTER -->|matches in learning order| FOUND{"Any matching objectives?"}
    FOUND -->|no| EMPTY["Show empty results"]
    FOUND -->|yes| LIST["Project stable rows and status"]
    LIST -->|opens a goal| DETAIL["Explain criterion and latest hand"]
```

<details>
<summary><strong>Legend — What belongs to the view</strong></summary>

- **Filters** — Android combines difficulty, contract, status, play mode and search across Romanian and English text, including matches without diacritics. Recommendations inspect the selected table and difficulty even before play.
- **Details** — show the rule, evidence unit, progress and why the latest hand qualifies or fails. Eligible evidence can already have been counted.
- **Frame** — only the opening Android frame can apply or reset pending filter selections. The shared UI library renders the list, detail and progress panel using the Rentz projection.

</details>

The recommendation is advisory. Browser Pages groups the combined catalog by learning stage and projects localized text, thresholds and recorded progress from the same rules. [Android catalog and filters](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/ui/screens/AchievementBrowser.java) · [Browser catalog](../../../atf-ui-browser/src/main/java/ro/rentzlab/browser/RentzBrowserProfile.java)

## Final standings and local results

```mermaid
flowchart LR
    accTitle: Recording a confirmed result in local rankings
    accDescr: Only the finished match enters the local results. An existing match key keeps the prior snapshot, otherwise the ledger ranks and bounds the new rows.
    TOTAL["Confirmed final totals"] -->|looks up match key| KNOWN{"Match already retained?"}
    KNOWN -->|yes| HOLD["Keep stored rows"]
    KNOWN -->|no| STORE["Save named scores for every seat"]
    STORE -->|sorts and limits| LIST["Local top 40 rows"]
```

<details>
<summary><strong>Legend — Two different score views</strong></summary>

- **Final standings** — rank the confirmed totals within the current match using competition ranks. Ties share a place and preserve seat order.
- **Local results** — capture names and points for every seat, identify the match by player count, difficulty and raw seed, and sort by score then name. Deduplication consults the retained rows.
- **Achievements** — match goals use the confirmed game outcome and the achievement evidence key. The local results list supplies neither of those inputs.

</details>

[Local results ledger](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/profile/RentzRankings.java) · [Final standings in the UI](ATF_UiIntegration.md#clasamentul-final)

## Calibration and verification

```mermaid
flowchart LR
    accTitle: Comparing component evidence and achievement opportunities
    accDescr: A passing Android JVM receipt admits the offline calibration. Its separate calibration and holdout batches estimate opportunities and preserve the original outputs.
    RECEIPT["Android JVM component receipt"] -->|verifies| PASS{"Gameplay components passed?"}
    PASS -->|no| STOP["Refuse calibration"]
    PASS -->|yes| SIM["Simulate declared batches"]
    SIM -->|records opportunities| EVIDENCE["Preserve timeline and summary"]
```

<details>
<summary><strong>Legend — Which evidence answers which question</strong></summary>

- **Components** — use positive and negative hands to verify credit, manual provenance, failed writes, restored marks and calendar-day boundaries in the stored zone.
- **Calibration** — the plan separates calibration from holdout across 3–6 seats, Normal and Hard, and Product and Mixed simulation. It measures opportunities under the declared policy and budget.
- **Acceptance** — confirm the two Android routes, filtering, settlement notice and process restart on the declared device. On Web, check the catalog and continued game through the built page.

</details>

| Check | Entry point |
|---|---|
| Gameplay rules and evidence | [GameplayAchievementComponentTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/GameplayAchievementComponentTest.java) |
| Training coverage and filters | [AchievementFullCatalogComponentTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementFullCatalogComponentTest.java) · [AchievementBrowserComponentTest](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/achievements/AchievementBrowserComponentTest.java) |
| Offline opportunities | [Calibration plan](../../../rentz-lab-app/config/rentz-achievement-calibration.yaml) · [Qualified launcher](../../../scripts/run-achievement-calibration.ps1) |
| Device and Web scope | [Android sanity](../../../atf-tests/tools/run-shared-ui-sanity.ps1) · [Browser acceptance](../../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) · [Feedback and planned work](../../feedback/ATF_Rentz_Achievements_ToDo.md) |
