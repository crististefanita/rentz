# Working-data retention

## At a glance

Keep the files needed to diagnose, qualify or resume a run with their source identity. The [infrastructure inventory](ATF_Infrastructure.md) identifies the registered location.

## Durable boundary

Versioned sources stay in the Git checkout. Retained working data lives under `rentz_back/.imp`, resolved from the primary checkout. Workspace allocation rejects Windows TEMP and sibling folders.

```mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Qualification, evidence and cleanup
    accDescr: Qualification writes original evidence. The retention tool verifies the cleanup plan and rereads the qualified evidence before disposing of quarantined data.
    G["Git snapshot"] -->|stages| W["Workspace"]
    W -->|runs| Q["Qualification"]
    Q -->|produces| E["Original evidence"]
    Q -->|produces| D["APK and Web"]
    E -->|feeds| R["RAG recheck"]
    D -->|feeds| R
    R -->|permits removal| C["Verified quarantine"]
```

<details>
<summary><strong>Legend — Qualification, evidence and cleanup</strong></summary>

- **Workspace.** Stages the commit outside the checkout for execution.
- **Qualification.** Produces evidence for the pinned source and declared libraries.
- **Cleanup.** The verified plan quarantines regenerable data. It removes the quarantined data after rereading the required evidence.

</details>

## What to retain

| Data | Role | Removal condition |
|---|---|---|
| `infrastructure/signing` | Recovery copy of the canonical key in `.atf-signing` | Verify another recoverable copy first. |
| `learning` | Exposure register and curated learning corpus | Verify the import and retain seed exposures. |
| `validation` | Original release evidence, relevant red/green proofs and migration inventory | Apply the explicit audit policy. |
| `distribution` | Current edition bytes and download receipts | Verify the successor and recovery from GitHub first. |
| `infrastructure/workspaces` | Uncommitted source or runtime still referenced by evidence | Save the work and inventory dependencies first. |
| `infrastructure/cache` | Regenerable dependencies | Release leases and confirm reconstruction from the declared libraries. |

## Moving and cleaning data

1. Inventory files, worktrees, uncommitted changes and runtime dependencies.
2. Copy the selected data and compare SHA-256 at both ends. Retain the base commit, binary patch and changed files for parallel work.
3. Preserve historical receipts with their original paths and run identities.
4. Qualify a fresh run in `.imp`. Reread the evidence with RAG and verify the current edition download.
5. Use the retention plan on verified physical roots. Keep active leases, the key, unique data and referenced dependencies.

[Infrastructure](ATF_Infrastructure.md#curățare-și-probe) · [Release process](ATF_Release.md)
