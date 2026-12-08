# Governance

## At a glance

Use the test-change register to review an exact protected difference. Use the shared-governance guide to trace a diagnostic to its validator and original test.

Test changes for Rentz rules, application adapters and release qualification stay with this project. J0 maintains the [shared libraries](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) and [their test controls](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

- [Test change register](ATF_Test_Changes_Baseline.md)
- [Shared governance in Rentz](Shared_Governance.md)

[Parent index](../README.md).

## Project-specific checks

- [RuleBindingGovernanceTest](../../atf-tests/src/test/java/atf/rentz/governance/RuleBindingGovernanceTest.java) — Rentz rules and fixture binding.
- [TestChangeGovernanceTest](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) — path and evidence identity in the Rentz register.
