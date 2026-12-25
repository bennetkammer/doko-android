# Doko

A native, offline Doppelkopf scorekeeper for Android 8.0 and newer. It supports four to six players, multiple independent games, and English and German interfaces.

<p>
  <img src="docs/home.png" width="18%" alt="Doko home screen">
  <img src="docs/players.png" width="18%" alt="Six seats and dealer selection">
  <img src="docs/round.png" width="18%" alt="Choosing two winners and setting points">
  <img src="docs/scores.png" width="18%" alt="Player totals and the next dealer">
  <img src="docs/history.png" width="18%" alt="Editable history of team and solo rounds">
</p>

## At the table

1. Tap **New game**. Six seats are selected by default. Enter names in seating order or use the people icon to pick names from previous games. The × removes a seat or clears its name when four remain.
2. Tap a seat number to choose the first dealer. With six players, tap **Also on the bench** to choose the other resting seat. Tap **Start game**.
3. On **Scores**, check the dealer and the two **Bench** labels before the deal. **Last** shows the previous round’s changes. **Total** shows cumulative signed scores. A dash means the player sat out or there is no result yet.
4. After the hand, tap **Record round**, choose the game type, tap the winners, and enter the point value including bonuses. Use the buttons or type directly. **Bock** doubles the entered value. Check the preview and save.
5. Tap **Rounds** to see all results, latest first. Tap any round to correct its type, winners or points. Saving replaces that result and recalculates scores. The game menu also lets you undo a mistakenly added last round, correct names, finish or resume a game, or start a rematch.

Each save is local to this installation. No account or internet access is required. Uninstalling or clearing app storage removes saved games.

## Scoring and rotation

| Game type | Winners to select | Scoring |
| --- | --- | --- |
| Normal game, Hochzeit, Armut | Both winners | Each winner gets the round value and each opponent loses that value. |
| Solo, Solo Hochzeit | The soloist or all three opponents | The soloist gains or loses triple the round value. Each opponent scores the opposite sign at single value. |
| Zero round | None | Everyone scores zero and the dealer rotates. |

The round sum is the entered game value after any Bock multiplier. Its **Total** column adds these values across rounds. All signed player scores together balance to zero. For example, a solo won at 3 with Bock gives the soloist +18, each opponent −6 and both resting players 0. The round sum is 6.

After each saved round the dealer moves one seat in the entered order. With six players the dealer and a second seat at a fixed offset sit out. The default partner is opposite the dealer. With five, only the dealer sits out. With four, everyone plays. Editing a result leaves the seating sequence intact.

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
