# Working-data retention

## At a glance

Keep the files needed to diagnose, qualify or resume a run with their source identity. The [infrastructure inventory](ATF_Infrastructure.md) identifies the registered location.

## Durable boundary

Versioned source stays in Git, and run evidence stays under the external `rentz_back/.imp` root. To reread evidence, keep the runtime referenced by its receipts along with the report itself.

```mermaid
flowchart LR
    accTitle: What makes evidence rereadable
    accDescr: Review checks the identity of source, original files and referenced runtime. If an input is missing, originals remain historical evidence and the review stops at the diagnosis it can verify.
    SRC["Source identity"] -->|pins| RECEIPT["Run receipt"]
    RECEIPT -->|points to| ORIGINAL["Original evidence and runtime"]
    ORIGINAL -->|compares on disk| MATCH{"Identity confirmed?"}
    MATCH -->|yes| RAG["Qualified reread"]
    MATCH -->|no| KEEP["Diagnose and locate original"]
```

<details>
<summary><strong>Legend — When evidence remains valid</strong></summary>

- **Identity** — commit, tree and manifest describe the executed inputs. The receipt, XML, Extent and captures belong to the same attempt or to explicitly linked retries.
- **Reference** — a `target` directory or classpath JAR can be needed to reread evidence even when the build is reproducible. Compare a preservation copy by hash and keep the original receipt's run identity and path.
- **Rereadable evidence** — confirm the originals at the boundary the evaluator expects. A new build at a different path receives its own qualification and receipts.

</details>

[Rereading evidence after cleanup](ATF_Infrastructure.md#verificare-după-curățare)

## What to retain

| Data | Role | Removal condition |
|---|---|---|
| `infrastructure/signing` | Recovery copy of the canonical key in `release-tools/.atf-signing` | Verify another recoverable copy first. |
| `learning` | Exposure register and curated learning corpus | Verify the import and retain seed exposures. |
| `validation` | Original release evidence, relevant red/green proofs and migration inventory | Apply the explicit audit policy. |
| `distribution` | Signed APKs and portable dossiers for the current and previous published editions | Move an older dossier only under the audit policy after verifying both retained dossiers. |
| `infrastructure/workspaces` | Uncommitted source or runtime still referenced by evidence | Save the work and inventory dependencies first. |
| `infrastructure/cache` | Regenerable dependencies | Release leases and confirm reconstruction from the declared libraries. |

<a id="published-evidence-pair"></a>

## Published evidence pair

The [release catalog](../../../artifacts/README.md) keeps the current and previous qualified editions. Use `qualification.catalogReports` to identify the files published in Git.

Verify both portable dossiers before closing a publication. Each release tag pins its qualified source.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":16,"rankSpacing":18,"padding":7,"diagramPadding":8}}}%%
flowchart LR
    accTitle: Rotation of the two published Rentz dossiers
    accDescr: Publish only after matching the signed downloads. The new edition becomes current and the former current edition becomes previous. Verify both dossiers before considering older editions for retirement.
    DOWNLOAD{"Downloads match?"}
    HOLD["Keep pair"]
    CATALOG["Two editions"]
    CURRENT["New current"]
    PREVIOUS["Previous edition"]
    VERIFY{"Both verify?"}
    RECOVER["Recover evidence"]
    DONE["Closeout"]
    DOWNLOAD -->|fails| HOLD
    DOWNLOAD -->|admits| CATALOG
    CATALOG -->|promotes| CURRENT
    CATALOG -->|retains| PREVIOUS
    CURRENT -->|supplies| VERIFY
    PREVIOUS -->|supplies| VERIFY
    VERIFY -->|blocks| RECOVER
    VERIFY -->|confirms| DONE
```

<details>
<summary><strong>Legend — What moves with the published pair</strong></summary>

- **Catalog** — `artifacts/index.json` orders the published versions from newest to oldest. The candidate uses a separate field until publication.
- **Evidence** — Keep each edition's original Extents with its manifest, signed APK, checksum, XML and logs. Verify a dossier using the digest from the published catalog.
- **Rotation** — An older edition can leave the active catalog under the retention policy. Its source tag and original audit evidence stay available.

</details>

[Portable dossier verification](ATF_Release.md#portable-release-dossier)

## Moving and cleaning data

Inventory uncommitted changes, worktrees and runtime dependencies before moving working data. For parallel work, keep the base commit, binary patch and changed files. Verify preserved copies by SHA-256 and leave the historical receipts at their recorded run identities and paths.

Qualify a fresh run in the external store when the original cannot be reread. Verify the current edition download with the qualification checks.

| Keep available for | Files that matter |
| --- | --- |
| Offline audit | Published manifest, signed APK, official checksum and every original in the portable dossier. [Dossier verification](ATF_Release.md#portable-release-dossier) |
| RAG reread | The bound checkout, runtime and classpath, suite XML and Extent, Android receipts and raw evidence at the referenced paths. Verify the phase again after moving scratch files. [Qualification](../verification/ATF_Qualification.md#recovering-qualification) |
| Workspace cleanup | Reproducible probes, materialized catalog copies and synthetic fixture groups with an admitted retention plan. Retain the plan and the post-cleanup verdict. |

<a id="planul-pentru-grupul-runtime"></a>

### Plan for the runtime group

The plan applies to the synthetic group from a runtime control run. `REGENERABLE` describes the inventoried paths within the declared scope.

```mermaid
flowchart LR
    accTitle: The plan decision for a runtime control group
    accDescr: The plan requires an admitted control receipt and an inventoried physical group. Any dependency or incomplete scan retains every path in the group.
    INPUT["Receipt and descriptor"] -->|checks| OWNER{"Owned and inventoried group?"}
    OWNER -->|no| KEEP["KEEP"]
    OWNER -->|yes| REF{"Reference or incomplete scan?"}
    REF -->|yes| KEEP
    REF -->|no| PLAN["REGENERABLE"]
```

<details>
<summary><strong>Legend — What belongs to the group and what blocks it</strong></summary>

- **Identity** — a `PASS` receipt for synthetic controls binds the fixture, sample output and disposable caches. The descriptor and declared locations must match exactly.
- **Protection** — signing material, Git metadata, APK/AAB files, links and reusable caches block the plan. The APK exception covers only known fixture text payloads at the expected path and SHA-256.
- **Dependencies** — a reference in evidence, a process or a worktree overlapping one path retains the entire group. A missing, linked or unreadable evidence root makes the inventory incomplete.

</details>

An eligible synthetic cache is empty or contains only the zero-byte lease file with no active holder. Older controls may name the cache in per-case receipts. Declare the roots of receipts and active evidence, then save the plan outside those roots. [Runtime plan](../../../scripts/BuildRetention.psm1)

Build the plan from the control receipt and evidence roots.

~~~powershell
.\scripts\run-runtime-retention.ps1 -ControlReceipt $controls -EvidenceRoot $evidenceRoots -PlanFile $plan
~~~

<a id="aplicarea-planului"></a>

### Applying the plan

Apply checks the plan again before the first move. `VERIFIED` means the quarantine was verified, with its moved paths still present there.

```mermaid
flowchart LR
    accTitle: Reversible apply and the evidence reread
    accDescr: A changed plan is refused before moving. After moves, successful verification retains the verified quarantine. On failure it tries to restore paths in reverse order.
    PLAN["Reviewed plan"] -->|recalculates| FRESH{"Plan still matches?"}
    FRESH -->|no| STOP["Refuse before moving"]
    FRESH -->|yes| MOVE["Move to quarantine"]
    MOVE -->|verifies moved bytes| CHECK{"Reread confirmed?"}
    MOVE -->|move or inventory fails| ROLLBACK{"Restore complete?"}
    CHECK -->|yes| VERIFIED["VERIFIED"]
    CHECK -->|no or error| ROLLBACK
    ROLLBACK -->|yes| BACK["ROLLED_BACK"]
    ROLLBACK -->|no| PARTIAL["ROLLBACK_FAILED"]
```

<details>
<summary><strong>Legend — What can change between plan and apply</strong></summary>

- **Revalidation** — `-Apply` rereads processes, worktrees and dependencies, then compares the receipt SHA-256 and path inventory. The inventory of each path is checked before and after the move.
- **Confirmation** — apply requires Boolean `$true` from the operator-supplied `-VerifyEvidence` callback. `plan.json` and `result.json` retain the path mapping and inventories.
- **Restore** — on failure, restore paths that already moved in reverse order. If an original path was recreated, preserve both that path and the quarantine copy and identify the blocked restore in `rollbackFailures`.

</details>

[Retention launcher](../../../scripts/run-runtime-retention.ps1) · [Offline controls](../../../atf-tests/tools/test-runtime-retention.ps1)

Use a fresh audit directory below `validation`. The operator supplies `$readQualifiedRag` as a script block that rereads the original evidence and returns Boolean `$true` after confirming the component and Android Extent gates.

~~~powershell
.\scripts\run-runtime-retention.ps1 -Apply -PlanFile $plan -RunRoot $audit -VerifyEvidence $readQualifiedRag
~~~

Review `result.json` before deciding the next action. Verified quarantine remains available for a separate, authorized disposal decision.

[Infrastructure](ATF_Infrastructure.md#curățare-și-probe) · [Release process](ATF_Release.md)
