<a id="proprietarul-sesiunii-și-calculul-de-fundal"></a>
# Session ownership and background computation

## At a glance

Follow a command from the current session owner to its durable checkpoint. After a pause or replacement, the owner and revision determine whether a background result can be applied. Use [Android acceptance](../adapters/ATF_Android.md) for a real process restart.

## Contract

Android can suspend or replace an activity while the AI is thinking. An accepted human command must remain recoverable. A result from the old activity must have no authority over the current session, file or UI.

| Component | Responsibility |
|---|---|
| `RentzApplication` | Owns one repository for the application process. Activities that use the same file share this repository. |
| `SessionRepository.Owner` | Identifies the current owner. Claiming ownership invalidates the previous owner's writes, publications and callbacks. |
| `SessionController` | Saves accepted commands. When the table requests a turn, it executes one AI turn on a separate copy. |
| `FileSessionStorage` | Writes and synchronizes a unique staging file before atomic replacement. The repository decides ownership. |
| `MainActivity` | Connects Android events and the display to these contracts. The controller handles calculation and persistence. |

<a id="de-la-comandă-la-rezultat"></a>
## From command to result

A human command and its automated continuation are saved separately. The table can resume from the last committed move if the background turn is interrupted.

```mermaid
flowchart LR
    accTitle: Checkpoint before advancing the table
    accDescr: The controller checks ownership and prepares a copy. Only a legal command that is saved can advance the table.
    INPUT["Human command"] -->|prepares copy| LEGAL{"Owner active and command accepted?"}
    LEGAL -->|no| HOLD["Keep current session"]
    LEGAL -->|yes| SAVE{"Checkpoint written?"}
    SAVE -->|no| HOLD
    SAVE -->|yes| FRAME["Adopt and show next player"]
    FRAME -->|schedules if needed| TURN["One automatic turn"]
```

<details>
<summary><strong>Legend — When a command becomes durable</strong></summary>

- **Admission** — the current owner can submit a command when no task is pending. The engine validates it on a session reconstructed from `GameSession.Saved`.
- **Commit** — `Owner.commit` checks ownership and writes under the repository lock before adoption. A rule or write failure preserves the previous checkpoint.
- **Display** — the table highlights the current player before the 550 ms turn pause. Trick collection precedes the next player's frame, and the center panel retains space for layout even without controls.

</details>

### What happens to a turn that has already been computed?

The worker receives an immutable saved state and restores a detached copy. Normal and Hard choose from the acting player's observation. One turn can contain a reveal followed by contract selection.

```mermaid
flowchart LR
    accTitle: Admission of a background result
    accDescr: A stale result is discarded. A current change must be saved before adoption. An unchanged result can complete without a write.
    RESULT["Candidate or error"] -->|checks captured input| CURRENT{"Owner and input still current?"}
    CURRENT -->|no| DROP["Discard"]
    CURRENT -->|yes| OK{"Computation succeeded?"}
    OK -->|no| FAIL["Notify current owner"]
    OK -->|yes| CHANGE{"State changed?"}
    CHANGE -->|yes| WRITE{"Write succeeds?"}
    CHANGE -->|no| READY["Report completion"]
    WRITE -->|yes and adopts| READY
    WRITE -->|no| FAIL
```

<details>
<summary><strong>Legend — What invalidates a delivery</strong></summary>

- **Captured input** — delivery checks the generation, pending task, session object and equality of its current `Saved` value with the captured one. The repository checks the owner again before writes, publications and callbacks.
- **Discard** — pause invalidates the ticket, and a new claim revokes the old handle. A task that ignores interruption can finish privately and still loses permission to commit.
- **Completion** — an unchanged turn can signal readiness directly, while a changed candidate needs a successful commit. A rejected worker or delivery executor releases the pending state.

</details>

[Controller tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionControllerTest.java) · [Repository tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/SessionRepositoryTest.java)

<a id="joc-automat-pentru-locul-tău"></a>
## Auto play for your seat

**Auto play** (`Joc automat`) delegates choices for your seat during the current hand. It starts unchecked.

```mermaid
flowchart LR
    accTitle: Choosing whose decision is automated
    accDescr: Automated decisions apply during choice or play. Opponent turns and the compulsory pass have their own route. Choices for the human seat require current consent.
    FRAME["Current frame"] -->|checks phase| ACTIVE{"Choice or play?"}
    ACTIVE -->|no| SCORE["Wait at score"]
    ACTIVE -->|yes| TURN{"Opponent or forced pass?"}
    TURN -->|yes| ADVANCE["Use normal turn path"]
    TURN -->|no| CONSENT{"Auto play enabled?"}
    CONSENT -->|yes| DELEGATE["Delegate one decision"]
    CONSENT -->|no| MANUAL["Wait for player"]
```

<details>
<summary><strong>Legend — How delegation expires</strong></summary>

- **Choice or play** — use the current difficulty and player's observation to reveal and select an available contract, or to play a legal card. The required Rentz pass also runs in manual play.
- **Disabling** — turning the checkbox off invalidates a pending delegated decision, including one already queued for delivery. An opponent's turn can continue.
- **Hand boundary** — leaving the table, pausing or reaching the score ends delegation, and the player starts the next hand. Accepted delegated commands share the journal with manual actions and record their origin.

</details>

[Auto play components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java)

<a id="suspendare-înlocuire-și-reluare"></a>
## Suspension, replacement and resumption

The repository is shared for the app process. Each activity gets its own revocable owner handle.

```mermaid
flowchart LR
    accTitle: Ownership across activation, pause and replacement
    accDescr: Activation claims ownership before reading. A failed read releases the claim, and a successful read allows interaction. Pause or replacement ends the current owner's authority.
    START["Resume or reopen table"] -->|claims ownership| READ{"Checkpoint read succeeds?"}
    READ -->|no| RETRY["Release handle and allow retry"]
    READ -->|yes| ACTIVE["Activate session"]
    ACTIVE -->|pauses or leaves| REVOKE["Invalidate and release"]
    ACTIVE -->|new activity claims| REPLACE["Revoke old handle"]
```

<details>
<summary><strong>Legend — What survives an activity change</strong></summary>

- **Successful read** — restore the saved session, or show the menu if there is no checkpoint. A read failure leaves the file available for diagnosis and allows the same controller to retry.
- **Pause or leave** — cancel the display callbacks and pending work, invalidate their generations and revoke the handle. Resume from disk when ownership is reclaimed.
- **Replacement or destruction** — a new claim revokes the old handle, whose subsequent closure cannot revoke the new one. Destruction closes the controller and executor permanently.

</details>

The Android instance bundle stores presentation state such as the route and table setup. The accepted moves come from the file checkpoint.

<a id="fișiere-și-erori"></a>
## Files and errors

`RentzApplication` supplies the app's files directory and `cache/session-writes` to the same file adapter. Each file has an independent replacement.

```mermaid
flowchart LR
    accTitle: Atomic replacement of a session file
    accDescr: The adapter writes unique staging and synchronizes its bytes before attempting an atomic replacement. Failure leaves the previous canonical file in place.
    DATA["UTF-8 document"] -->|writes and syncs| STAGE["Unique staging file"]
    STAGE -->|attempts| MOVE{"Atomic replacement succeeds?"}
    MOVE -->|yes| COMMIT["New canonical file"]
    STAGE -->|write or sync fails| FAIL["Report error and clean staging"]
    MOVE -->|no| FAIL
```

<details>
<summary><strong>Legend — Two files with different authority</strong></summary>

- **Checkpoint** — `session.json` holds the private seed, accepted commands and optional achievement progress. The session and updated progress share one replacement.
- **Debug projection** — `actor-view.json` publishes the visible hand, current revision and [settled public ledger](#actor-public-ledger). The audit replays the private checkpoint independently.
- **Failure** — the default writer requires `ATOMIC_MOVE` and cleans only its own staging file. Debug publication errors are diagnosed separately from checkpoint writes.

</details>

<a id="actor-public-ledger"></a>

### Settled public ledger

| Field | Meaning |
| --- | --- |
| `view.completedHands` | Ordered settled hands, starting empty. Each row has `number`, `chooser`, `contract`, `blind`, `points` and `totals`. |
| `view.chooser` in an open hand | Combine the current chooser with the rows to verify rotation and rebuild cumulative points through `PublicProgress.restore`. |
| Private checkpoint | `session.json` retains the seed and accepted command stream for replay. Restoring it regenerates the same public projection. |

The [Android component](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java) checks a blind and a visible hand, rebuilds cumulative points from the exported rows and compares the projection after checkpoint replay.

[Application and storage](../../../rentz-lab-app/app/src/main/java/ro/rentzlab/app/RentzApplication.java) · [File adapter tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/FileSessionStorageTest.java)

<a id="citirea-checkpoint-ului"></a>

### Reading a checkpoint

Resumption rebuilds the table by applying the decisions recorded in the accepted command log.

```mermaid
flowchart LR
    accTitle: Reading and validating a private checkpoint
    accDescr: A strict document must have a supported identity and replay legally. Achievement marks are validated before the checkpoint is returned.
    DOC["Private JSON"] -->|parses| VALID{"Shape and identity valid?"}
    VALID -->|no| STOP["Reject and preserve file"]
    VALID -->|yes| MARKS{"Progress absent or valid?"}
    MARKS -->|no| STOP
    MARKS -->|yes| REPLAY{"Commands replay legally?"}
    REPLAY -->|no| STOP
    REPLAY -->|yes| LOAD["Load checkpoint"]
```

<details>
<summary><strong>Legend — Compatibility and local progress</strong></summary>

- **Document** — `SavedJson` reads a strict JSON object with known, unique fields and an exact integer seed. The codec requires a supported schema, the profile for the recorded rules and `RENTZ_PUBLIC_LOOKAHEAD_V1`.
- **Older saves** — omitted `rules` selects `RENTZ_RULES_V1`, omitted `sequenceOpening` selects `ACTIVE_MIDDLE`, and missing command origin is `UNKNOWN`. Every command is replayed under the recorded or default options.
- **Progress** — the decoder checks profile UUID, zone and marks, including keys, thresholds and local days. The local repository reuses progress for the same profile and zone and starts empty otherwise.

</details>

[Saved document contract](../../../rentz-lab-app/app/README.md#contractul-documentului-salvat) · [JSON component tests](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/SessionJsonValidationTest.java)

<a id="session-compatibility"></a>

| Saved input | Compatibility |
| --- | --- |
| Rules omitted, V1 or V2 | Keep legacy hand endings and `LABORATORY_V1` awards. The next successful write records V2 explicitly. |
| V3 | Keep completion on capture of the scoring cards and `LABORATORY_V1`. |
| V4 | Keep the unique-last-place rule and `LABORATORY_V2` awards. |
| Optional fields | Default to `ACTIVE_MIDDLE` without an opener and derive the roster from the seed if absent. Save explicit options, command origin and the matching profile's marks. |
| Unsupported identity | Refuse the read and first write. The original file stays intact. |

[File-backed migration cases](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/migration/SessionMigrationComponentTest.java)

<a id="verificare-și-reutilizare"></a>
## Verification and reuse

The [lifecycle components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/) use controlled queues and executors, a shared repository and injectable I/O. Tests explicitly interleave pausing, claiming ownership, computation and delivery, without `sleep` or an emulator.

| Level | What it checks | Scope |
|---|---|---|
| Components | Durable checkpoint, stale result, changed revision, I/O errors, rejected executor and resumption. | Android operating-system lifecycle callbacks require separate observation. |
| JVM file adapter | Unique staging, actual replacement and refusal that preserves the original. | Android filesystem behavior and performance are calibrated separately. |
| Android compilation | Types, application composition and calls into the controller. | Device acceptance requires its own run. |

The reusable mechanism separates state, computation, ownership and I/O. Commands, restoration and Rentz decisions belong to the game. Another consumer can adapt the coordinator without importing those rules.

[Architecture](ATF_Architecture.md) · [Save contract](../../../rentz-lab-app/app/README.md) · [Android acceptance](../adapters/ATF_Android.md)
