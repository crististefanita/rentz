# Biblioteca UI Android admisă

## Pe scurt

Repository-ul Maven local conține `ro.cardtable:card-table-ui:0.3`, `ro.cardtable:card-table-core:0.3` și `ro.cardtable:card-table-names:0.1.0`, produse în Whist. `card-table-ui` conține adaptorul Android; `card-table-core` conține contractele Java portabile de geometrie, prezentare, temporizare și conținut. Rentz declară explicit ambele coordonate UI deoarece folosește tipuri din ambele artefacte.

- AAR-ul, JAR-ul core, fixture-urile de test, POM-urile, metadata, sursele și receipt-ul au SHA-256 în [proveniență](provenance.json). Browserul se distribuie separat, împreună cu JAR-ul de teste și receipt-ul său.
- Gradle rezolvă exclusiv grupul `ro.cardtable` din acest repository; build-ul nu folosește checkout-ul J4 sau o cale externă de calculator.
- `CardUiAdoptionTest` confruntă fișierele, coordonatele și clasele încărcate cu AAR-ul și JAR-ul core calificate; fiecare clasă comună trebuie să aparțină exact unui artefact.
- `PortableUiBuildTest` compară receipt-urile Android și Browser pentru același commit producător și confruntă inventarul lor comun cu octeții din arhiva de surse `card-table-core` fixată prin SHA-256 în proveniență; orice cale lipsă, duplicată sau cu hash diferit refuză paritatea.
- Testele de tipografie citesc valorile așteptate din `ActionTypography` comun, apoi verifică maparea Android `sp` și browser `rem` la factorii de scalare selectați.
- Actualizarea cere o nouă admitere a producătorului și rerularea componentelor Rentz; nu se înlocuiesc discret octeții unei versiuni.
- Receipt-ul nativ este inclus în proveniență. Receipt-ul Browser curent trebuie să fie identic cu ediția versionată consumată. Paritatea binară verifică sursele și proveniența; testele de componente verifică separat adaptările Rentz. Aceasta nu pretinde identitate de pixeli între randerele Android și browser.

Inventarul verifică toate fișierele Android și Browser din manifestele adoptate. Versiunile retrase se consultă la revizia Git a ediției care le-a folosit.

## Responsabilități

| Comun | Specific Rentz |
|---|---|
| Meniu, profil prin porturi și temă | Texte, limbă, preferințe și rute. |
| `GameTitleBar` și controlul opțional AutoPlay | `RentzGameHeader` proiectează progresul și contractul; Rentz păstrează starea și anularea AI. Oprirea rămâne accesibilă cât automatizarea este activă. |
| Lista, detaliile și panoul de progres la Realizări | Catalogul YAML, filtrele, eligibilitatea și stocarea progresului. |
| Chenare, geometrie, mână și cărți publice | Reveal, actor, legalitate, pas și secvențe. |
| Paleta marcajului și banda centrală dintre locuri | Alegerea cărților jucabile și a conținutului din bandă. |
| Selecție deterministă a numelor și colectare animată | Numele publice pe locuri, câștigătorul levatei și momentul publicării. |
| Temporizare comună după primul cadru vizibil | Adaptorul Rentz păstrează API-ul existent, delegând intervalul și verificările de scenă la J4. |
| Date vizibile și intenții | Punctaj, jurnal, lifecycle și aplicarea comenzii. |

[Integrarea și verificarea](../../docs/rentz/adapters/ATF_UiIntegration.md) · [Componentele aplicației](../app/README.md)

## Regresie și livrare către Rentz

Biblioteca Android și shell-ul Web au pachete și randări specifice platformei. Codul portabil stabilește ancorele, fețele cărților, intervalele și intențiile; adaptorul jocului stabilește datele, legalitatea și scorul. Cele patru șiruri Rentz se încadrează în banda liberă dintre ancorele comune.

1. Calificați Whist din același snapshot: componentele bibliotecii, afișajul, comenzile AutoPlay, licitarea, istoricul și realizările. Confirmați paritatea dintre JUnit și Extent; această probă offline nu este verdict de instalare sau randare Android.
2. Admiteți împreună AAR-ul `card-table-ui:0.3`, JAR-ul `card-table-core:0.3`, fixture-urile și sursele după verificarea inventarului și a amprentelor din `provenance.json`. Păstrați receipt-ul `card-ui-build.json`. Pentru Browser, păstrați runtime-ul 0.6, JAR-ul de teste, checksum-urile și receipt-ul versionat; verificați commitul și inventarul de intrări.
3. Comparați SHA-256 la producător, în pachetul de livrare și în acest repository. `card-table-ui` și `card-table-core` sunt o pereche de aceeași versiune; nu actualizați unul fără celălalt. Receipt-urile Android și Browser trebuie să aibă același commit-sursă și aceleași hash-uri pentru fiecare cale comună inventariată. Intrări identice reutilizează aceiași octeți, iar intrări schimbate cer versiune nouă. Nu reconstruiți biblioteca pentru o modificare doar în adaptorul Rentz.
4. Rulați componentele Rentz pentru adopția binară, ancore la 3–6 locuri, antet și anularea AutoPlay. Testele Web trebuie să fixeze versiunea și commitul producătorului din receipt-ul 0.6, apoi să folosească contractul de viewport din JAR-ul pereche plus secvențele și meniurile Rentz. [Calificarea Web](../../atf-ui-browser/README.md#compilare-și-verificări-locale)
5. Păstrați separat acceptanța pe dispozitiv pentru glyph-uri native, inset-uri, atingere și focus. Închideți criteriul din [feedback](../../docs/feedback/ATF_Rentz_UI_ToDo.md) numai cu identitatea versiunii verificate; testele JVM nu înlocuiesc această observație.

[Proveniență Android](provenance.json) · [Receipt Browser 0.6](../../atf-ui-browser/lib/browser-build-0.6.json) · [Regresii de geometrie](../app/src/test/java/ro/rentzlab/app/ui/table/RentzCardSpaceTest.java) · [Regresii AutoPlay](../app/src/test/java/ro/rentzlab/app/lifecycle/AutoPlayComponentTest.java)
