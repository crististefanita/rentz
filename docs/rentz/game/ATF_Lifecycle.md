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

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Saving a worker result
    accDescr: A worker computes on a copy. Adoption happens only after the current owner and revision have passed validation and the checkpoint has been replaced.
    HUMAN[Human command] -->|validated on a copy| CHECKPOINT[Durable checkpoint]
    CHECKPOINT -->|shows current player| FRAME[Table frame]
    FRAME -->|after turn delay| WORK[One AI turn on a copy]
    WORK -->|submits candidate| GUARD[Owner and revision]
    GUARD -->|accept only if current| STORE[Atomic replacement]
    STORE -->|precedes| ADOPT[Adopt and display]
```

<details>
<summary><strong>Legend — Saving a worker result</strong></summary>

- The session saves the human command before the next frame.
- The worker rebuilds a copy from `GameSession.Saved`. Once authorized, delivery saves one turn and adopts its result.
- Normal and Hard policies receive only the acting player's observation.

</details>

| Moment | Invariant |
|---|---|
| Accepting a command | A rejected rule or write leaves the previous session intact. The accepted checkpoint precedes the opponents' calculations. |
| Presenting a turn | The frame highlights the current player and waits 550 ms before an AI move. Collection of a trick finishes before the next player's frame. |
| Choosing an opponent | The center panel retains a minimum height when it has no controls. The table can finish measurement before scheduling the AI turn. |
| Computing | The worker changes only its copy. It does not write files or access Android controls. |
| Delivering | The generation, captured session and its log must still match. |
| Saving the continuation | The identity check and I/O are serialized together. A failed write leaves the candidate unadopted. |
| Running a callback | Only the active owner can run it. A callback can lose authority after it enters the queue. |

- The repository serializes ownership claims, owner checks and writes under a private monitor.
- The active handle identifies the current owner. Closing a revoked handle preserves the current owner.
- Achievement notifications and score details each keep an independent copy of the list they receive.

<a id="joc-automat-pentru-locul-tău"></a>
## Auto play for your seat

The **Auto play** (`Joc automat`) checkbox delegates decisions for the current hand. It starts unchecked.

- The policy uses the match difficulty and your seat's observation.
- When choosing a contract, the AI reveals the hand and selects an available contract.
- During play, the AI makes a legal move after the usual visual delay. The compulsory Rentz pass also applies in manual play.

| Event | Effect |
|---|---|
| You turn off auto play | A pending decision for your seat loses permission to save. An opponent's turn can continue. |
| You leave the table or pause the app | Delegation ends. When you return, the table resumes at the last saved move with the checkbox off. |
| The hand is scored | The AI stops at the score. The player starts the next hand. |

Delegated and manual moves share the same command log. The activity holds the checkbox state, so the save format stays the same. [Auto play components](../../../rentz-lab-app/app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java) cover a legal choice, revocation during delivery and complete Rentz and Whist hands through scoring.

<a id="suspendare-înlocuire-și-reluare"></a>
## Suspension, replacement and resumption

| Event | Behavior |
|---|---|
| Activation | Claim ownership and read the current checkpoint. Activate the session after loading. A failed read releases ownership so the same controller can retry. |
| Pause or stop | Invalidate the frame and generation, cancel the timer and request, then revoke write permission. Resumption starts at the last saved move. |
| Destruction | Close the controller and executor. A closed controller cannot reactivate. |
| New activity | The shared repository revokes the previous owner. Closing the old handle cannot revoke the new one. |
| Executor rejects work | Release the busy state. The unsaved candidate cannot become the current session. |

Interruption requests cancellation. A calculation that ignores the request may finish, but its generation and owner can no longer deliver the result. The engine limits actions, and the policies account for search budgets.

<a id="fișiere-și-erori"></a>
## Files and errors

- `session.json` is the private checkpoint. In debug builds, `actor-view.json` publishes hand state and scores for the observing seat. It omits the seed, opposing hands and completed-hand list. The audit reconstructs that list from the log and checks it against the UI history.
- Each write creates a unique staging file in the application cache, separate from canonical data. Concurrent writes never share a `.tmp` name.
- On error, the writer removes only its own staging file. The original and other cached files remain intact.
- If atomic replacement fails, the previous checkpoint survives and the owner receives the error.
- A failed debug publication is diagnosed separately. It cannot reset or rewrite the private checkpoint.

<a id="citirea-checkpoint-ului"></a>
### Reading a checkpoint

- Before replay, the decoder validates the game identity, the types of log entries and the origin of recorded progress. During replay, the game engine checks that each decision was legal.
- Older logs retain the defaults for options they omit. The human seat controls whether a hand continues. Progress stored separately preserves the same keys, thresholds and local calendar days.
- A malformed checkpoint or failed replay cancels loading and preserves the previous checkpoint. [Saved document contract](../../../rentz-lab-app/app/README.md#contractul-documentului-salvat)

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
