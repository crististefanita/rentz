# Registrul schimbărilor de teste

## Pe scurt

Schimbările testelor pentru regulile Rentz, aplicația, adaptoarele și calificarea release-ului rămân la ownerul acestui proiect. J0 întreține [bibliotecile comune](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Governance_Library.md) și [registrul lor de teste](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md).

[Registrul executabil Rentz](../../config/test-change-controls.json) leagă baza Git de calea testului, owner, hash, expirare și dovada cerută.

## Revizuirea unei schimbări

- Identifică ownerul, regula și calea fiecărui test schimbat.
- Leagă diff-ul de o bază Git imuabilă și de testul local executat în TMP.
- Păstrează oracolul și proba negativă la ownerul regulii.

Compară amprenta înregistrată cu fișierul protejat și dovada cu cazul selectat exact. [Ghidul de calificare](../rentz/verification/ATF_Qualification.md) explică ce dovezi se păstrează pentru această revizuire.

[Guvernanță](README.md) · [Verificări locale](../../atf-tests/README.md).
