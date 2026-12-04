# Governance

## At a glance

Choose the guide that owns the policy or verification you need.

Test changes for Rentz rules, application adapters and release qualification stay with this project. J0 maintains the [shared libraries](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) and [their test controls](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

- [Test change register](ATF_Test_Changes_Baseline.md)
- [Shared governance in Rentz](Shared_Governance.md)

[Parent index](../README.md).

## Project-specific checks

- [RuleBindingGovernanceTest](../../atf-tests/src/test/java/atf/rentz/governance/RuleBindingGovernanceTest.java) — Rentz rules and fixture binding.
- [TestChangeGovernanceTest](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) — path and evidence identity in the Rentz register.
