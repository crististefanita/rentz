# Test change register

## At a glance

Test changes for Rentz rules, application adapters and release qualification stay with this project. J0 maintains the [shared libraries](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) and [their test controls](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

The [Rentz executable register](../../config/test-change-controls.json) binds the Git base to the test path, owner, hash, expiry and required proof.

## Reviewing a change

- Identify the owner, invariant and exact path of each changed test.
- Bind the diff to an immutable Git base and to native test evidence from TMP.
- Keep the oracle and negative proof with the local policy owner.

Compare the recorded digest with the protected file and the proof with the exact selected case. The [qualification guide](../rentz/verification/ATF_Qualification.md) explains how to retain evidence for this review.

[Governance](README.md) · [Local checks](../../atf-tests/README.md).
