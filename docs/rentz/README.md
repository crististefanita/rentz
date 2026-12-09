# Rentz rules and verification

## At a glance

Rentz combines trick-taking contracts with suit sequences. The engine defines each contract and its scoring profile. Fidelity to the reference app has a separate evidence path.

## Guides

| Area | Responsibility |
|---|---|
| [Game rules and engine](game/README.md) | Rules, scoring, state, session and offline policies. |
| [Android and Web adapters](adapters/README.md) | Session restore, shared presentation, and the paths from live code to [retained evidence](adapters/README.md#rag-evidence). |
| [Verification and governance](verification/README.md) | Test selection, exact selectors, components, documentation and qualifying evidence. |
| [Delivery and retention](delivery/README.md) | Release, workspaces, archival commitments and guidance for consumers. |

## Changing a rule

1. Identify the rule, variant and source in the [rules manifest](../../config/rentz-rules.yaml).
2. Specify the legal case, its rejected neighbor and the boundary of the rule.
3. Exercise the engine and compare the observation and score with an independent expectation.
4. Update the owning guide and retain the evidence outside the checkout.

Use the [test matrix](verification/ATF_TestMatrix.md) to choose a runner. Keep the case and original result with the rule change so another reviewer can reproduce the comparison.

[Project](../../README.md) · [Engine](../../rentz-lab-app/game-core/README.md) · [Feedback](../feedback/ATF_Rentz.md)
