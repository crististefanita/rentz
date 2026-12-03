# Governance Kit

## Pe scurt

Kitul fixează rădăcinile canonice, inventarul fizic și arborele sintactic Java folosit la selecția testelor. Consumatorul definește seturile de surse, colecțiile și semantica testelor moștenite.

- Maven instalează perechile JAR/POM declarate în [reactor](../pom.xml).
- Lansatorul verifică hash-urile perechilor din [proveniență](../config/library-provenance.json) și izolează JAR-urile folosite înainte de Maven.
- [Calificarea](../docs/rentz/ATF_Qualification.md#guvernanța-permanentă) confruntă rădăcinile, sursele și rezultatele cu politica Rentz.

[Inventarul bibliotecilor](README.md)
