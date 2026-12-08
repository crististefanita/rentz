# Guvernanță

## Pe scurt

Folosește registrul schimbărilor de teste pentru a revizui un diff protejat. Consultă ghidul de guvernanță comună ca să urmărești un diagnostic până la validator și la testul original.

Schimbările testelor pentru regulile Rentz, aplicația, adaptoarele și calificarea release-ului rămân la ownerul acestui proiect. J0 întreține [bibliotecile comune](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Governance_Library.md) și [registrul lor de teste](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md).

- [Registrul schimbărilor de teste](ATF_Test_Changes_Baseline.md)
- [Guvernanța comună în Rentz](Shared_Governance.md)

[Indexul părinte](../README.md).

## Verificări specifice proiectului

- [RuleBindingGovernanceTest](../../atf-tests/src/test/java/atf/rentz/governance/RuleBindingGovernanceTest.java) — legarea regulilor și fixture-urilor Rentz.
- [TestChangeGovernanceTest](../../atf-tests/src/test/java/atf/rentz/governance/changes/TestChangeGovernanceTest.java) — calea și hash-ul probelor din registrul Rentz.
