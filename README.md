# Doko

Die fertig gebaute und signierte Android-App liegt unter **[dist/Doko.apk](dist/Doko.apk)**. Version 1.2 unterstützt Android ab 8.0. Die APK ist für das Repository freigegeben und kann zusammen mit dem Quellcode gepusht werden. Hinweise zur Installation stehen in [dist/README.md](dist/README.md).

A native, offline Doppelkopf scorekeeper for Android 8.0 and newer. It supports four to six players, multiple independent games, and a German interface. The UI uses white and gray surfaces, sans-serif text and a layout designed for tablets. Positive scores are green, negative scores red and zero is black. Player totals are sorted from highest to lowest, with ties keeping the original seat order. Dealer and bench rotation always use the original seats.

<p>
  <img src="docs/home.png" width="30%" alt="Doko home screen">
  <img src="docs/players.png" width="30%" alt="Six seats and dealer selection">
  <img src="docs/round.png" width="30%" alt="Choosing two winners and setting points">
  <img src="docs/scores.png" width="30%" alt="Player totals and the next dealer">
  <img src="docs/history.png" width="30%" alt="Editable history of team and solo rounds">
</p>

## Chrome preview

Run `node scripts/preview.mjs` and open [the browser preview](http://localhost:5187/preview/). The preview supports the player setup, scoring, dealer and bench rotation, round edits, multiple games, and a German interface. It stores games in this browser independently of the Android app. It is a web recreation for reviewing the UI and workflow. Android system behavior is verified with the APK on an Android device or emulator.

Run `node scripts/test-preview.mjs` and `node scripts/test-bock.mjs` for scoring and rotation checks. Open `http://localhost:5187/preview/test.html` to run the browser journey check in a separate test save. The preview server serves only the preview and screenshots on localhost.

## At the table

1. Tap **Neues Spiel**. Six seats are selected by default. Enter names in seating order or use the people icon to pick names from previous games. The × removes a seat or clears its name when four remain.
2. Tap a seat number to choose the first dealer. With six players, tap **Weiterer Spieler setzt aus** to choose the other resting seat. Tap **Spiel starten**.
3. On **Punkte**, check the dealer and the two **setzt aus** labels before the deal. **Zuletzt** shows the previous round’s changes. **Gesamt** shows cumulative signed scores. A dash means the player sat out or there is no result yet.
4. After the hand, tap **Runde eintragen**, choose the game type, tap the winners, and enter the point value including bonuses. Use the buttons or type directly. **Bockphase starten** schedules the next four, five or six rounds for automatic double scoring, according to the player count. The triggering round keeps its current multiplier. Check the preview and save.
5. Tap **Runden** to see all results, latest first. Tap any round to correct its type, winners or points. Saving replaces that result and recalculates scores. The game menu also lets you undo a mistakenly added last round, correct names, finish or resume a game, or start a rematch.

Each save is local to this installation. No account or internet access is required. Uninstalling or clearing app storage removes saved games.

## Scoring and rotation

| Game type | Winners to select | Scoring |
| --- | --- | --- |
| Normal | Both winners | Each winner gets the round value and each opponent loses that value. |
| Solo | The soloist or all three opponents | The soloist gains or loses triple the round value. Each opponent scores the opposite sign at single value. |
| Nullrunde | None | Everyone scores zero and the dealer rotates. |

The round sum is the entered game value after any Bock multiplier. Its **Gesamt** column adds these values across rounds. All signed player scores together balance to zero. For example, a solo won at 3 with Bock gives the soloist +18, each opponent −6 and both resting players 0. The round sum is 6.

After each saved round the dealer moves one seat in the entered order. With six players the dealer and a second seat at a fixed offset sit out. The default partner is opposite the dealer. With five, only the dealer sits out. With four, everyone plays. Editing a result leaves the seating sequence intact.

A Solo played in an active Bock phase adds one Bock round, so the remaining count stays the same after that Solo. A Nullrunde consumes one Bock round and scores zero. Additional Bock starts append another block. The multiplier stays at ×2. Markers distinguish **×2 Bock**, **◆ Solo** and **↗ Bockstart**. Editing a trigger or Solo recalculates all following phases and scores. Existing games with old single-round Bock multipliers retain those values.

## Build and test

Open this folder in Android Studio or use JDK 17, Android SDK Platform 34 and Build Tools 34.0.0. Point `ANDROID_HOME` at the SDK.

```sh
./scripts/test.sh
./gradlew :app:lintDebug :app:assembleDebug
./gradlew :app:assembleRelease
./scripts/sign-apk.sh
```

The test script runs the scoring and rotation checks directly on the JVM. The signing script uses OpenSSL, Java keytool and the Android build tools. It creates a private local key on first use and writes an installable release to `dist/Doko.apk`. Keep `.signing/` private and backed up. Android requires the original signing key to install updates over an existing copy. Never distribute the signing directory with the APK.

To install, copy the APK to your Android device and open it, or use `adb install -r dist/Doko.apk` on a connected test device. Debug builds use a different key.
