# Rentz documentation standard

## At a glance

A README leads to the contract that owns the behavior. Its first screen explains purpose, the usual entry point and the responsibility boundary. Active guides are readable from a Rentz checkout.

## Organization and style

| Material | What it contains | Where it belongs |
|---|---|---|
| Module README | Purpose, boundary, entry points and verification | Alongside the module |
| Contract guide | Mechanism, invariant, exception and responsible test | [Rentz guides](../README.md) |
| Feedback | Open gap, impact, owner and observable closure criterion | [Active register](../../feedback/README.md) |
| Run evidence | Commit, selection, outcome, report and digests | [External evidence store](../delivery/ATF_Infrastructure.md) |
| Versioned release snapshot | Published edition evidence bound to its payload | `artifacts/<version>/` |

Use one main title, ordered headings and typed code blocks. Use short tables or `<details>` for supporting material.

The main README gives readers the game links, the module map and routes to the relevant guides. Run results and original artifacts live in the evidence store or versioned release dossier. Link from the relevant guide to the record and explain which claim it supports.

### Diagrams and legends

Start with one question. Show the steps or owners, every decision that changes the outcome, and the observable result. Choose the node count and grouping from those relationships. Use a sentence or a table for a simple lookup. Use a short verb on each flowchart edge. Give the diagram an accessible title and description and place one collapsed legend directly below it.

| Question | Form | What to keep visible |
| --- | --- | --- |
| How do inputs become a result? | `flowchart LR` | Read input, transformation and output from left to right. Keep branches near the decision that owns them. |
| How are checks grouped by boundary? | `flowchart LR` or decision table | Keep decisions close to the evidence they use. Split independent questions when a diagram gets too wide. |
| In which order do the participants act? | `sequenceDiagram` | Keep the participants that own steps and show the order of requests and observations. |
| What changes after a command or refusal? | `stateDiagram-v2` with `direction LR` | Read states from left to right with conditions on the transitions. |

Shorten labels and split unrelated branches before changing orientation. Keep the approved layout of an existing diagram when its question and readability still hold. Preserve node IDs, topology, reading order and orientation in both editions. Translate labels and the accessible description. [ATF documentation practices](https://github.com/crististefanita/atf_j0/blob/main/docs/practices/README_Atf_DocumentationBestPractices.md#diagrams-one-question-one-perspective)

Governance Kit checks left-to-right flowcharts and applies the compact module-map profile in the root README. Keep each module-map node within 18 visible characters and each edge label within 12, with details in the legend. The Rentz test uses the same parser to check the opening `direction LR` in state diagrams. [Rentz Mermaid governance](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationDiagramGovernanceTest.java)

In GitHub Preview, check the diagram and open its legend at the default zoom and at a narrow width. Measure the article and table widths, since GitHub’s gutters reduce usable space. Keep the comparison axes in the table and move long descriptions below it.

On a narrow screen, check for clipped labels, readable edge verbs and zoom in the diagram dialog. The legend explains who owns each step, the meaning of branches or dashed edges, and what the evidence establishes.

## Documentation groups

Group authored guides by responsibility. Each folder under `docs/rentz` has at most eight immediate navigation entries, including its `README.md`, Markdown guides and child groups containing documentation. A rendering asset belongs with its guide and does not count as another navigation entry.

Use the [Rentz index](../README.md) to find the group, then its `README.md` to find the owner. When moving a guide, keep its heading and explicit anchor IDs and update live routes. Historical edition evidence belongs to the release dossier.

[Organization governance](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/structure/DocumentationOrganizationGovernanceTest.java) tests the limit, an unindexed subgroup and a real responsibility split.

## Review and governance

1. Compare the documented behavior and command with the source and owning test.
2. Use relative links for code, examples and anchors. Use web addresses for published sources.
3. Keep stable mechanisms in the owning guide. Close feedback when evidence identifies the source and satisfies the closure criterion.
4. Run offline governance. The validators check inventory, structure, diagrams, prose, paths and anchors. [Offline qualification](ATF_Qualification.md#guvernanța-permanentă)

Governance rejects paths outside the checkout, even when a target exists on the author's machine. Find retired guides at their Git revision. The edition manifest verifies published documents. Negative fixtures include a valid neighbor in the same run. [Documentation policy](../../../config/documentation-policy.json) · [Controls](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/DocumentationControlsTest.java)

Style and relocation checks cover active guides. Published snapshots under `artifacts/<version>/` retain the payload hash recorded in the catalog.

<a id="feedback-closeout"></a>

### From finding to owner

~~~mermaid
flowchart LR
    accTitle: Reviewing a Rentz feedback item
    accDescr: Inspect the source and owning test. A demonstrated criterion moves to the owning guide and the receipt stays with its run. A remaining gap stays in the register.
    SOURCE["Live source and test"] -->|check| EVIDENCE{"Criterion met?"}
    EVIDENCE -->|pending| BACKLOG["Open owner criterion"]
    EVIDENCE -->|proved| CONTRACT["Owning guide"]
    CONTRACT -->|links| ORIGINAL["Original evidence"]
~~~

<details>
<summary><strong>Legend — Closeout and evidence</strong></summary>

- **Open criterion** — identify the owner, impact and remaining observation. Preserve the active criterion when only one part is verified.
- **Owner** — place the stable rule and its tests in the responsible guide. Remove the completed item from feedback, keeping a route for any published anchor still in use.
- **Run** — keep the native XML, logs and receipts with their run. Keep versioned release originals with the catalog.

</details>

## Verify the claims

| Claim | Source of truth | Local control |
|---|---|---|
| Modules and dependencies | [Maven reactor](../../../pom.xml) and [Gradle modules](../../../rentz-lab-app/settings.gradle) | Source inventory and binary adoption checks. |
| Offline command and selection | [Declared collections](../../../config/test-collections.json) and [launcher](../../../scripts/run-rentz-components.ps1) | Documentation checks for registered launchers. |
| Native hand count and order | [Android runner](../../../atf-tests/tools/run-shared-ui-sanity.ps1) and [native verifier](../../../atf-tests/src/main/java/atf/rentz/distribution/evidence/NativeUiEvidence.java) | [Factual governance](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) compares the documented count and first contract with the source. |
| APK link and current edition | [Edition catalog](../../../artifacts/index.json) and [README verifier](../../../release-tools/scripts/verify-release-readme.ps1) | Catalog and published-link checks. |

Use one visible **Android release path** claim in the root README, test README and the Android, release and strategy guides. Link supporting explanations to the release contract. Governance rejects missing, duplicate, contradictory and code-fenced claims.

### Edition parity

Verify the English and Romanian Git commits as a pair. The check compares the guide inventory, heading levels, runnable examples, link targets and Mermaid topology. Review the meaning of the translated text against source before recording the two guide fingerprints.

~~~mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: From editions to paired review
    accDescr: Compare both Git commits, review the translated text against source and pin the resulting fingerprints.
    EN["EN commit"] -->|supplies| REVIEW["Paired review"]
    RO["RO commit"] -->|supplies| REVIEW
~~~

<details>
<summary><strong>Legend — From editions to paired review</strong></summary>

- The comparison uses committed files from both Git objects. Local edits and generated results do not affect it.
- A change to prose can keep the same structure. Its fingerprint still changes and calls for a new paired review.
- Release snapshots, feedback and imported library guides keep their own validation and retention rules.

- Compare the technical structure and review the translated meaning before recording both fingerprints. The published check recomputes them.

</details>

Run from the project root with Git and Node.js 24.

~~~powershell
node --test atf-tests/tools/documentation-editions.test.mjs
git fetch --no-tags origin main main_RO
node atf-tests/tools/documentation-editions.mjs check origin/main origin/main_RO
~~~

For candidates, pass the two reviewed commit references to `inspect`. Resolve its differences, review both texts and copy the returned `review` object into [the shared record](../../../config/documentation-editions.json) on both branches. Recheck the committed pair before atomic push. [Comparator](../../../atf-tests/tools/documentation-editions.mjs) · [GitHub workflow](../../../.github/workflows/rentz-documentation-editions.yml)
