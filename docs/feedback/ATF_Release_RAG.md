# Feedback · RAG pentru release

<a id="test-execution-audit"></a>

## Teste repetate în calificarea release-ului

**P1 · Împachetare Android.** Dovezile 0.36.4 identifică aceleași 190 de intrări de sursă Android după cale și SHA-256 în regresie, buildul UI sanity și buildul semnat. XML-urile Gradle indică aceleași cazuri de aplicație în toate cele trei rulări și aceleași cazuri de core în ambele builduri. [Sursa calificată](https://github.com/crististefanita/rentz/commit/ab5810cb88cd44be76064388f36181f30968b745) · [Indexul dovezilor de release](https://github.com/crististefanita/rentz/blob/24fe92223485bd355413f90a5da11569f803ceaa/release/0.36.4/reports/README.md)

| Etapă | Cazuri executate | Rol |
| --- | ---: | --- |
| Regresia Android JVM | 191 aplicație | Produce verdictul de componentă și XML-urile originale. |
| Buildul UI sanity | 191 aplicație + 153 core | Rularea aplicației folosește `rentz.uiEvidence` pentru a exporta verificările și fixture-ul de istoric folosite la acceptanța nativă. |
| Buildul semnat | 191 aplicație + 153 core | Lansatorul apelează din nou ambele taskuri de test Gradle. Același build rulează verificările Release, asamblează și verifică APK-ul semnat. |
| RAG înainte de build, pentru APK-ul semnat și la publicare | Trei citiri ale acelorași originale offline | Cele trei rapoarte leagă același Extent de componente și aceeași recipisă a suitelor prin SHA-256. |

Reactorul Maven a rulat, la rândul lui, 153 de cazuri game-core, cu etichete de invocare XML diferite de Gradle. Echivalența celor două execuții cere o dovadă separată.

- **Țintă de reutilizare** — buildul semnat execută **344 de cazuri** prezente în populațiile Gradle anterioare.
- **Durată** — cele 5m 42s din logul Gradle acoperă tot buildul semnat, inclusiv compilarea, lint-ul și împachetarea. Măsurați separat durata taskurilor de test înainte de a raporta o economie. [Selecția taskurilor de build](../../scripts/build-rentz-android.ps1)

### Admiterea pentru împachetarea semnată

Whist decide pentru fiecare grup de componente și păstrează Extent-ul, recipisa și amprenta sursei originale. Candidatul 0.36.5 aplică același principiu pentru două taskuri Gradle din același commit. [Reutilizarea dovezilor în Whist](https://github.com/crististefanita/whist/blob/07fb324f81ccda594ead21cd3c489cd7ea22331f/docs/testing/execution/ATF_ReleaseEvidence.md#re-use-of-component-evidence)

```mermaid
flowchart LR
    accTitle: Decizia de reutilizare la împachetarea semnată
    accDescr: Compară taskul Gradle cerut cu execuția sa originală. Refolosește rezultatul când intrările relevante și dovezile coincid. În caz contrar, execută taskul și înregistrează amprentele rezultatului.
    TASK["Task Gradle cerut"] -->|identifică| INPUTS["Surse, unelte și dependențe"]
    ORIGINAL["XML, log și recipisă originale"] -->|atestă| MATCH{"Coincid intrările și dovezile?"}
    INPUTS -->|compară| MATCH
    MATCH -->|da| KEEP["Referă originalul"]
    MATCH -->|nu sau necunoscut| RUN["Execută taskul"]
    KEEP -->|admite| PACK["Asamblează și verifică semnătura"]
    RUN -->|sigilează| PACK
    PACK -->|califică| SMOKE["Smoke instalat și închidere RAG"]
```

<details>
<summary><strong>Legendă — Ce trebuie să dovedească rezultatul reutilizat</strong></summary>

- **Aplicație** — Primul candidat este rularea JVM obișnuită din regresie. Execuția UI sanity păstrează fixture-urile și verificările proprii.
- **Game core** — Comparați rezultatul Gradle din UI sanity cu același task din buildul semnat. Înregistrați mai întâi amprentele XML-urilor, logului și recipisei originale.
- **Reluare** — Executați taskul când nu se pot verifica intrările, uneltele, dependențele, cazurile sau amprentele originalelor. O sursă modificată redeschide domeniul afectat.

</details>

Versiunea 0.36.4 a rulat din nou ambele taskuri. Pentru candidatul 0.36.5 măsoară rezultatul din logul buildului semnat, XML-urile păstrate și poarta RAG release-build. [Fluxul de livrare](../rentz/delivery/ATF_Release.md)

### Verificare găzduită a catalogului publicat

Quick pe `24fe922` a trecut cu **127 de teste** și **12 fișiere Surefire XML**. Jobul Android a comparat tagul sursei calificate cu commitul catalogului publicat și a emis `SKIPPED` cu `no-android-inputs-changed`. Amprentele ZIP coincid cu cele din logurile de upload, iar amprentele din recipise coincid cu fișierele extrase. [Rularea Quick CI și artefactele](https://github.com/crististefanita/rentz/actions/runs/48799434709)


## Calificarea permisiunilor pe canalul GitHub

**P3 · Echipa de distribuție Rentz.** Lansatorul RAG verifică distinct identitatea, drepturile și operațiile Git pe canalul privat de test. Închiderea cere receipt-ul live `PASS` și raportul Extent asociat, cu cele trei identități și referința eliberată la final. [Fluxul de calificare](../rentz/delivery/ATF_Release.md#calificarea-permisiunilor-pe-github)

- Pregătiți canalul privat de test și accesul pentru două conturi cu scriere și un cont cu citire. Verificați autenticarea prin ID-uri GitHub distincte.
- Arhivați dovada cu refuzul scrierii pentru cititor, refuzul SHA-ului străin și promovarea coordonată. [Probe de componentă](../../atf-tests/src/test/java/atf/rentz/distribution/publication/GitHubPromotionQualificationTest.java)
