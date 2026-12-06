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
| Versioned release snapshot | Published edition evidence bound to its payload | `release/<version>/` |

Use one main title, ordered headings and typed code blocks. Use short tables or `<details>` for supporting material.

### Diagrams and legends

- Give each diagram one question to answer. Use compact labels and put a short verb on each flowchart edge.
- Keep the same nodes, relations and reading order in EN and RO. Translate the accessible title and description and give the immediate, collapsed legend a specific name.
- State responsibilities and proof limits in the legend. At narrow widths, verify that it opens and that GitHub’s diagram dialog and zoom expose the drawing.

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

Style and relocation checks cover active guides. Published snapshots under `release/<version>/` retain the payload hash recorded in the catalog.

## Verify the claims

| Claim | Source of truth | Local control |
|---|---|---|
| Modules and dependencies | [Maven reactor](../../../pom.xml) and [Gradle modules](../../../rentz-lab-app/settings.gradle) | Source inventory and binary adoption checks. |
| Offline command and selection | [Declared collections](../../../config/test-collections.json) and [launcher](../../../scripts/run-rentz-components.ps1) | Documentation checks for registered launchers. |
| Native hand count and order | [Android runner](../../../atf-tests/tools/run-shared-ui-sanity.ps1) and [native verifier](../../../atf-tests/src/main/java/atf/rentz/distribution/evidence/NativeUiEvidence.java) | [Factual governance](../../../atf-tests/src/test/java/atf/rentz/governance/documentation/factual/DocumentationNativeFlowTest.java) compares the documented count and first contract with the source. |
| APK link and current edition | [Edition catalog](../../../release/index.json) and [README verifier](../../../scripts/verify-release-readme.ps1) | Catalog and published-link checks. |

Use one visible **Android release path** claim in the root README, test README and the Android, release and strategy guides. Link supporting explanations to the release contract. Governance rejects missing, duplicate, contradictory and code-fenced claims.

### Edition parity

Verify the English and Romanian Git commits as a pair. The check compares the guide inventory, heading levels, runnable examples, link targets and Mermaid topology. Review the meaning of the translated text against source before recording the two guide fingerprints.

~~~mermaid
%%{init: {"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: From editions to paired review
    accDescr: Compare both Git commits, review the translated text against source and pin the resulting fingerprints.
    EN["English commit"] -->|supplies| COMPARE["Compare contracts"]
    RO["Romanian commit"] -->|supplies| COMPARE
    COMPARE -->|requires| REVIEW["Review text against source"]
    REVIEW -->|pins| HASH["Two guide fingerprints"]
    HASH -->|gates| CI["Published check"]
~~~

<details>
<summary><strong>Legend — From editions to paired review</strong></summary>

- The comparison uses committed files from both Git objects. Local edits and generated results do not affect it.
- A change to prose can keep the same structure. Its fingerprint still changes and calls for a new paired review.
- Release snapshots, feedback and imported library guides keep their own validation and retention rules.

</details>

Run from the project root with Git and Node.js 24.

~~~powershell
node --test atf-tests/tools/documentation-editions.test.mjs
git fetch --no-tags origin main main_RO
node atf-tests/tools/documentation-editions.mjs check origin/main origin/main_RO
~~~

For candidates, pass the two reviewed commit references to `inspect`. Resolve its differences, review both texts and copy the returned `review` object into [the shared record](../../../config/documentation-editions.json) on both branches. Recheck the committed pair before atomic push. [Comparator](../../../atf-tests/tools/documentation-editions.mjs) · [GitHub workflow](../../../.github/workflows/rentz-documentation-editions.yml)
