> **Shomer copy for the TCL Flip 2.** This is a copy of [DumberKit: Calculator](https://github.com/lbockaj/DumberKit-Calculator)
> by lbockaj (built on [Fossify Calculator](https://github.com/FossifyOrg/Calculator)), adapted for the TCL Flip 2
> (no touch, no Menu key). The licence is unchanged (GPL-3.0, see LICENSE). Changes in this copy:
> - App ID `com.shomer.calculator` in every variant, so it installs beside the upstream app.
> - The left soft key opens the menu wherever the Menu key did (calculator, unit converter).
> - The currency converter tab is removed, and with it the INTERNET permission and the network security config.
> - The arrows are the operators, `*` the decimal point and `#` the sign (upstream: `*` goes round the operators, `#` is
>   the decimal point, ←/→ switch tabs). The converter and the settings open from the menu, and a bar at the bottom says
>   what the soft keys do.
> - On the converter list and the settings OK acts on release, a held OK does not also click, and ↑/↓ move one row at a
>   time.
> - No new number-key shortcuts.

# DumberKit: Calculator
<img alt="Logo" src="graphics/icon.png" width="120" />

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-ffdd00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://ko-fi.com/lbockaj)

Calculator apps are made of on-screen buttons. On a keypad phone like the TCL Flip 2, Qin F21 or Dumber Mini you
end up steering a cursor from button to button with the D-pad, even though the phone has real number keys right
under the screen. DumberKit: Calculator throws the button grid away: you type the calculation straight on the
keypad, the way [Calc-U-Later](https://github.com/kouta-kun/Calc-U-Later) does it, and press OK for the result.

It's built on [Fossify Calculator](https://github.com/FossifyOrg/Calculator), so it keeps its themes, its history and
its unit converter, adapted for the Flip 2's small display and physical keys. Touch is off by default so nothing gets
pressed by accident in your pocket.

## Using it with the keys

The app opens on the calculator. The **left soft key** opens the menu, which also has the **Unit converter** and
**Settings**; **Back** there takes you back to the calculator. The bar at the bottom of the screen always says what the
left soft key, the centre key and the right soft key do at that moment.

### Calculator

You type the calculation as you'd write it down. Numbers go in with the digit keys, and the arrows are
the operators, as the small diamond on the screen shows: up +, down −, right ×, left ÷. Another arrow right after one
replaces it. **\*** is the decimal point, shown with your phone's own separator (a comma in many countries), and **#**
makes the number negative or positive again.

| Key | What it does |
| --- | --- |
| **0–9** | Type numbers |
| **↑ ↓ → ←** | + − × ÷ |
| **\*** | Decimal point |
| **#** | ± (negative or positive) |
| **Hold #** | Open the symbol palette (see below) |
| **OK** or **Call** (green key) | Show the result |
| **Back** | Delete the last character, or the whole result; with nothing typed it closes the app |
| **Hold Back** or the **right soft key** | Clear everything |
| **Left soft key** (or **Menu**) | History, symbols, copy the result, unit converter, settings, clear the history |

The result replaces the calculation in the input, and the calculation moves up into the history. Keep typing an
operator to go on with the result, or a digit to start a new calculation. The usual order of operations applies:
10 − 2 + 3 is 11 and 2 + 3 × 4 is 14, and decimals are exact, so 0.1 + 0.2 gives 0.3.

**The symbol palette** – hold **#** and a grid of square tiles shows up while you're still holding it. The tiles are
laid out like the keypad, so the digit at a tile's place puts its symbol in:

```
1 +    2 −    3 ×
4 ÷    5 ^    6 √
7 (    8 )    9 %
       0 ±
```

You can also move with the arrows and press OK. A new press of **#**, **Back** or the right soft key closes the palette. Percent works
the way people use it on paper: 50 + 10% is 55, 200 × 10% is 20.

**The history** works like a paper tape: the newest calculation sits right above the input. *History* in the
menu, or **↑** while nothing is typed, picks the last one; further presses go to older ones and **↓** comes back. **OK**
takes the picked calculation, to be changed or computed again, and **Back** returns to what you had typed. The history is kept while the app is open, switching to
another app and back keeps it, and it's cleared once you close the app.

### Unit converter

It lists length, area, volume, mass, temperature, time, speed, pressure and energy. Pick one with **↑ / ↓** and
**OK**.

The converter shows two unit rows. Type a number into the selected row and the other one is worked out, it works in
both directions.

| Key | What it does |
| --- | --- |
| **↑ / ↓** | Select the upper or lower row |
| **0–9**, **\*** | Type the value of the selected row |
| **← / →** | Previous / next unit of the selected row |
| **OK** | The list of all units for the selected row |
| **#** | Swap the two units |
| **Hold #** | Make a temperature negative |
| **Back** | Delete the last digit; with nothing typed it goes back to the list |
| **Hold Back** or the **right soft key** | Clear the value |
| **Left soft key** (or **Menu**) | Swap units, use the result in the calculator, clear the value |

*Use in the calculator* takes the converted value over to the calculator, ready to compute with.

### Settings and colors

Every option in *Settings* is a row you can reach with the arrows. Screens where changes need confirming, like the
colors, end with **Cancel** / **Save** rows instead of icons in the top bar.

- **Colors** – *System* (follows Android), light, dark, dark red and other themes, or your own colors. The color
  picker works in steps: the hue bar on the left, OK, the shade square, OK, then *Cancel* or *Save*. **Back** steps
  back.
- **App icon** – blue by default, any other color can be picked; switching the theme doesn't change it.
- **Allow touch input** – off by default. Turn it on if you'd like to use the touchscreen in the app too.
- **Show key hints** – the short line of key hints at the bottom of the unit converter.
- **Vibrate on button press** and **Prevent phone from sleeping** while the app is open.

## What else it does

- Numbers are shown the way your phone's language writes them, with spaces or commas between thousands.
- Very big and very small results switch to the 1.2E+20 form instead of filling the screen with zeros.
- The menu can copy the result, ready to paste into a text message.
- No ads, no tracking, and no internet access. All calculations and unit conversions are offline.
- Portrait only, sized for small screens. The calculator's own texts come with Fossify's translations into many
  languages; the keypad texts are in English and Slovak for now.

## Install

Get the FOSS Calculator APK from [Releases](../../releases), then open it on the phone and allow installation
from that source if Android prompts. The launcher shows **Calculator** with a blue icon on a fresh install.
Requires Android 8.0 (API 26) or newer. A debug APK has the same app ID as a manual release and cannot update
an installed copy signed with a different key.

## ROM integration

- **Package:** `com.shomer.calculator`. When a ROM launcher needs an explicit component for the default color,
  use `com.shomer.calculator/.activities.SplashActivity.Blue`. Prefer resolving the standard
  `MAIN` / `LAUNCHER` intent by package when possible because choosing another icon changes the active alias.
- **Placement and signing:** A normal sideload or ordinary preinstalled app works. No privileged placement,
  platform certificate, or `privapp-permissions*.xml` entry is required for Calculator.
- **Roles and services:** No default role, device-owner assignment, ROM service, or JoySystemUI integration is
  required. Calculations and conversions are offline. The app handles standard Android digit, D-pad, Back,
  and left-soft-key events; the ROM only needs to deliver those key events normally.
- **Device verification:** CI uses an Android 11 emulator. Check keypad timing, soft keys, and the small display
  on a physical Flip 2 before treating a ROM build as device-verified.

## Build and test

Use JDK 21 and Android SDK 36. Test locally with the checked-in Gradle wrapper:

```bash
./gradlew :app:testFossDebugUnitTest :app:assembleFossDebug
# With a disposable Android emulator connected:
python3 .github/scripts/calculator-e2e.py
```

The **Calculator tests** workflow runs the JVM tests and builds a debug APK, then installs it on Android 11
and checks actual keypad input, calculation/history output, and all three tabs. It does not publish or use
release signing keys.

To prepare a release manually, run `./gradlew :app:assembleFossRelease`. Configure your own signing using
`keystore.properties_sample` if needed; without release signing configuration the result is unsigned. APKs
are under `app/build/outputs/apk/foss/`.

## License

DumberKit: Calculator is free software under the [GNU General Public License v3.0](LICENSE).

## Credits

The core of the app is [Fossify Calculator](https://github.com/FossifyOrg/Calculator) and its
[Commons](https://github.com/FossifyOrg/Commons) library (GPL-3.0) – the unit converter, the history, themes and
translations come from there. The idea of typing the calculation on the keypad comes from
[Calc-U-Later](https://github.com/kouta-kun/Calc-U-Later) by kouta-kun (GPL-3.0). DumberKit: Calculator is a modified
version, reworked in 2026 for keypad navigation and small screens. Thanks to the Fossify team, its translators and
kouta-kun.
