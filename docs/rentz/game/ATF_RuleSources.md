# Rentz Lab rule contract

## At a glance

Rentz Lab owns the [rules of play](ATF_Rules.md) and the score profile used by its adapters. Use the manifest to find the implementation and test for a rule. Use the run evidence to see which cases executed.

## From rule to evidence

```mermaid
flowchart LR
    accTitle: From Rentz Lab rules to execution evidence
    accDescr: The binding audit resolves the rule to its implementation and eligible test. Independent scoring cases check the local profiles. The runner retains the original XML and receipt.
    RULE["Rule manifest"] -->|declares bindings| AUDIT["Source audit"]
    AUDIT -->|resolves case| CASE["JUnit case"]
    PROFILE["Score profile"] -->|provides values| CASE
    CASE -->|records execution| EVIDENCE["XML and receipt"]
```

<details>
<summary><strong>Legend</strong></summary>

- **Rule manifest.** The owner is `RENTZ_LAB`. Each entry records its implementation and a specific test.
- **Source audit.** `RuleCatalog` resolves the implementation and checks that the referenced JUnit declaration is eligible.
- **Execution.** Each case exercises the contract against an independent expectation. The XML and receipt identify the executed selection.

</details>

## Local inputs

| Input | Responsibility |
| --- | --- |
| [Rule manifest](../../../config/rentz-rules.yaml) | `LAB_RULE_IMPLEMENTED` records the current behavior. `LAB_RULE_IMPLEMENTED_WITH_LEGACY_REPLAY` also covers a retained replay policy. |
| [Score profile](../../../config/rentz-score-profiles.yaml) | The offline arena reads typed scoring values. Android and Web use `ScoreProfile.laboratory()`. The [component tests](../../../atf-tests/src/test/java/atf/rentz/RentzRuleComponentTest.java) compare both profiles. |

For a rule change, update the API, manifest binding and expected test result together. Use the [execution index](../../testing/execution/README.md) to select the runner and retain the original result. Review [variant admission](../../feedback/ATF_Rentz.md#qualified-match-schedule) when the change affects the schedule or journal.
