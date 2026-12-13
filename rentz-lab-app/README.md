# Laboratorul aplicației Rentz

## Pe scurt

Directorul deține modelul local independent al jocului, jucătorii Normal/Hard și [prezentarea Android](app/README.md). [Motorul](game-core/README.md) se verifică fără dispozitiv și este folosit și de [adaptorul Web](../atf-ui-browser/README.md). Jurnalul privat și observația jucătorului rămân intrări distincte.

Pentru o schimbare la sesiune sau prezentare, urmărește [traseele Android și Web](../docs/rentz/adapters/README.md#adapter-routes) de la implementare la verificare. [Rezultatele păstrate](../docs/rentz/adapters/README.md#rag-evidence) identifică sursa sau artefactul și domeniul observat.

## Intrări

| Intrare | Scop |
|---|---|
| Maven din proiect | Motor, integrare cu Kit și publicarea verificărilor. |
| `algorithm-build` | Configurare Gradle exclusiv JVM pentru motor. |
| `settings.gradle` | Motorul și aplicația Android; SDK-ul este necesar pentru această selecție. |

Din rădăcina proiectului, în PowerShell 7, cu JDK 21, Maven și cache-ul pregătit:

```powershell
.\scripts\run-rentz-components.ps1 -Collection quick
```

- Lansatorul alocă un workspace înregistrat și rezultate externe, apoi verifică identitatea sursei și populația executată. SDK-ul Android nu este necesar acestei selecții; [infrastructura](../docs/rentz/delivery/ATF_Infrastructure.md) definește directoarele, cache-urile și contractul izolării.

- Rezultatul califică modelul și profilul selectat. [Guvernanța regulilor](../docs/rentz/game/ATF_RuleSources.md) leagă regulile Rentz Lab de verificările lor.

- [Protocolul Android](../docs/rentz/adapters/ATF_Android.md) explică build-ul izolat, identitatea APK-ului și acceptanța prin controale native. [Evaluarea offline](../docs/rentz/game/ATF_Learning.md) măsoară jucătorii separat de instalare.
