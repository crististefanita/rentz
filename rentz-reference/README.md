# Instrumente pentru acceptanța Android Rentz Lab

## Pe scurt

Instrumentele din acest director susțin [runnerul Android Rentz Lab](../docs/rentz/adapters/ATF_Android.md). Acceptanța pe dispozitiv urmărește APK-ul, scenariul selectat și dovezile capturate în aceeași încercare.

| Instrument | Responsabilitate |
| --- | --- |
| [Transport ADB](tools/RentzAndroid.psm1) | Verifică rezervarea dispozitivului și capturează o ierarhie UI proaspătă și PNG-ul original. |
| [Oracolul UI](tools/RentzUiOracle.psm1) | Identifică elementele de control în ierarhia curentă și așteaptă starea cerută. |
| [Izolarea pe dispozitiv](tools/RentzSandbox.psm1) | Protejează datele existente și restaurează copia verificată după probă. |

Consultă [indexul dovezilor adaptoarelor](../docs/rentz/adapters/README.md#rag-evidence) pentru rezultatele păstrate la fiecare scenariu.
