# Verificări deschise pentru interfața Rentz

## Pe scurt

Consemnează platforma, buildul, fereastra și rezultatul vizibil pentru fiecare probă. [Ghidul de integrare](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj) descrie geometria și tipografia.

<a id="p1--geometrie-secvențe-și-scor"></a>

## P1 · Masă, secvență și joc automat

| Arie | Acceptanță rămasă |
| --- | --- |
| R03 · Explicația secvenței | Confirmă că ultima mutare se distinge și că interfața explică prelungirile legale sau pasul forțat din informația publică. Acoperă câte o poziție care deschide fiecare capăt. [Probele de pas ale motorului](../rentz/verification/ATF_ExecutableTests.md#forced-pass) |
| Secvență compactă pe Android | Pe un APK identificat, la 3, 5 și 6 locuri cu text mărit, urmărește indicii suprapuși, sloturile libere și rangul de deschidere nejucat până la ultima carte și pasul forțat. [Trasee Android](../rentz/adapters/ATF_Android.md#livrabile-și-limite) |
| Continuitatea locurilor | Redimensionează fereastra și mărește textul. Urmărește același chenar la alegere, schimbarea turei și colectare sau sosire. [Componenta de continuitate](../../atf-ui-browser/pages/src/test/java/ro/rentzlab/app/ui/table/RentzSeatContinuityTest.java) |
| Joc automat în browser | Oprește jocul automat în timpul calculului și în timpul redării. Confirmă că cererea oprită nu mai aplică acțiuni și că comenzile rămân accesibile când Chrome schimbă zona vizibilă. [Acceptanța Web](../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) |

## P2 · Profil, rezultat și istoric

| Arie | Acceptanță rămasă |
| --- | --- |
| U02–U03 · Profil și înlocuire | La text mărit, verifică anularea, resetarea, refuzul salvării și confirmarea înainte de a înlocui sesiunea activă. Verifică focusul, închiderea și valoarea sau sesiunea păstrată pentru fiecare traseu. [Ghidul profilului](../rentz/adapters/ATF_AchievementsProfile.md) |
| U09 · Istoric orizontal | Într-un profil îngust care cere derulare orizontală, verifică alinierea antetului, rândurilor și coloanei fixe în timpul gestului și după revenirea din detalii. [Istoricul adaptiv](../rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz) |
| Continuarea după scor | Deschide detaliile dintr-un rezultat derulat, închide-le și revino la continuare. Verifică etichetele întregi și accesul la ultima acțiune în ambele limbi, cu text mărit. [Proiecția scorului](../rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser) |

<a id="compact-native-table"></a>
<a id="native-menu-history"></a>
<a id="android-autoplay-timing"></a>
<a id="name-dialog-policy"></a>

[Masa, temporizarea și istoricul pe Android](../rentz/adapters/ATF_Android.md#platform-observations) · [Validarea numelui](../rentz/adapters/ATF_AchievementsProfile.md#local-name-policy)
