# Open Rentz interface checks

## Overview

Record the platform, build, window and visible result for each check. The [UI integration guide](../rentz/adapters/ATF_UiIntegration.md#matricea-de-afișaj) owns geometry and typography.

<a id="p1--geometrie-secvențe-și-scor"></a>

## P1 · Board, sequence and AutoPlay

| Area | Remaining acceptance |
| --- | --- |
| R03 · Sequence guidance | Confirm that the last play is distinguishable and the UI explains the legal ends or a forced pass using public information. Cover a position that opens each end. [Engine pass cases](../rentz/verification/ATF_ExecutableTests.md#forced-pass) |
| Android compact sequence | On an identified APK at 3, 5 and 6 seats with enlarged text, check overlapping indices, free slots and the unplayed opening rank through the final play and forced pass. [Android capture routes](../rentz/adapters/ATF_Android.md#livrabile-și-limite) |
| Seat continuity | Resize the window and enlarge text. Track the same frame through choice, turn change and collection or arrival. [Continuity component](../../atf-ui-browser/pages/src/test/java/ro/rentzlab/app/ui/table/RentzSeatContinuityTest.java) |
| Browser AutoPlay | Stop AutoPlay during computation and during playback. Confirm that the request produces no further actions and that controls remain reachable when Chrome changes the visible viewport. [Web acceptance](../../atf-ui-browser/README.md#acceptanța-web-prin-browser-mcp) |

## P2 · Profile, score and history

| Area | Remaining acceptance |
| --- | --- |
| U02–U03 · Profile and replacement | At enlarged text, verify Cancel, Reset, a refused save and confirmation before replacing the active session. Check focus, dismissal and the preserved value or session for each route. [Profile guide](../rentz/adapters/ATF_AchievementsProfile.md) |
| U09 · Horizontal history | In a narrow display profile that requires horizontal scroll, verify aligned headings, rows and the fixed player column during a gesture and after returning from details. [Adaptive history](../rentz/adapters/ATF_UiIntegration.md#istoricul-adaptiv-rentz) |
| Score continuation | When score details open from a scrolled result, close them and reach the continuation. Check whole action labels and the last action in both languages with enlarged text. [Score projection](../rentz/adapters/ATF_UiIntegration.md#adaptarea-secvenței-și-a-scorului-în-browser) |

<a id="compact-native-table"></a>
<a id="native-menu-history"></a>
<a id="android-autoplay-timing"></a>
<a id="name-dialog-policy"></a>

[Native table, timing and history checks](../rentz/adapters/ATF_Android.md#platform-observations) · [Name validation](../rentz/adapters/ATF_AchievementsProfile.md#local-name-policy)
