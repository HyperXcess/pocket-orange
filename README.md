<img src="icon.svg" width="92" alt="Orange button between two gray controls">

# Pocket Orange

**System-wide orange button remapping for the KONKR Pocket Block** · Created by HyperXcess

Turn the orange **=** button between Start and Select into a keyboard key. Choose one key in Pocket Orange, then bind it to a different command in each compatible Android app, game or emulator.

For example, leave the output on **Ctrl (left)**. You can use **orange + Y** to pause in ARMSX1 and **hold orange** to enable shortcuts in RetroArch. Each app remembers its own bindings. There are no profiles to switch.

[Download the latest APK](https://github.com/HyperXcess/pocket-orange/releases/latest) · [Add to Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.pocket.orange%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FHyperXcess%2Fpocket-orange%22%2C%22author%22%3A%22HyperXcess%22%2C%22name%22%3A%22Pocket%20Orange%22%2C%22categories%22%3A%5B%22Utilities%22%5D%2C%22additionalSettings%22%3A%22%7B%5C%22about%5C%22%3A%5C%22Remap%20the%20KONKR%20Pocket%20Block%20orange%20button%20for%20compatible%20apps%2C%20games%20and%20emulators.%5C%22%7D%22%7D) · [Set up on the handheld](#set-up-on-the-handheld) · [Bind a shortcut](#bind-a-shortcut)

### Track updates with Obtainium

With Obtainium installed, tap **Add to Obtainium** above to preview an import with the description and **Utilities** category. If you already track Pocket Orange, keep your existing settings. You can edit the description under **Pocket Orange → pencil icon → Additional options → About** and select **Utilities** on the details page.

## Will it work in my app?

The app needs to accept keyboard input. If it lets you assign a key to an action, open the binding prompt and press orange. Apps that only accept physical gamepad buttons may ignore it. Pocket Orange does not create a new gamepad button or add a shortcut menu to other apps.

| App | What we verified on a Pocket Block running Android 12 |
| --- | --- |
| ARMSX1 | Menu / Pause accepted left Ctrl alone and left Ctrl + Button Y. |
| RetroArch (64-bit) | The Hotkeys screen recognized a held orange button as Ctrl. |
| Gamepad Tester | A quick tap sent F12 without an extra Ctrl after clearing the AYANEO shortcut. |
| ARMSX2 | Untested. Try a binding prompt before relying on it in a game. |

## Set up on the handheld

No computer, USB debugging, root or secure-settings grant is required for v2. Use Android 12 or newer with Gboard. Tested on one Pocket Block running Android 12.

1. Download the APK from Releases on your Pocket Block and open it. Approve installation if you trust the source. Existing users can install over v1 with the same signature.
2. Open **Pocket Orange**. If the setup checks are collapsed, tap **Android setup**. Tap **Accessibility**, choose Pocket Orange and enable the service. Return to the app.
3. Tap **Pocket Orange keyboard** and enable it in Android. Keep **Gboard** selected as the default keyboard. Android asks you to approve these services separately.
4. In **AYANEO Handheld Settings → Controller → Custom Keys**, remove the **Short Press =** action with its × button. This prevents a duplicate Home or Ctrl tap. Leave **Short Press 2** alone. It controls the side Back button. This step also applies to v1 upgrades.
5. Turn on **System-wide remapping**. Tap orange in Pocket Orange and check for a release in **Button Test**. Hold it to check the down state.

## Bind a shortcut

1. In Pocket Orange, choose **Output key**. The 15 choices are left or right Ctrl, right Shift and F1–F12. Left Ctrl is the default. Choose a key that does not conflict with shortcuts you already use.
2. In the target app, open its controls or hotkeys menu and select the command you want.
3. **For one button**, press orange and release it. **For a combination**, hold orange, wait a moment for the keyboard to switch, press the second button and release orange last. The app must support combinations.
4. Save the binding in that app and test it. Start with a harmless command such as opening a menu.

To change just one app’s shortcut, edit it in that app. Changing **Output key** in Pocket Orange affects every app, so you may need to rebind shortcuts that used the previous key.

### ARMSX1 example

Open **Controls → Hotkeys → Menu / Pause**. Hold orange, tap Y and release orange. With the default output, look for **CTRL_LEFT + Button Y**.

### RetroArch example

Open **Settings → Input → Hotkeys** and select the action you want. Hold orange for at least one second until **Key ctrl** appears. Choose **Hotkey Enable** if you want orange to act as a modifier for other buttons. If you prefer a standalone action, clear any conflicting Ctrl assignment first. Use **Main Menu → Configuration File → Save Current Configuration** if automatic saving is off.

## Access and privacy

[Button handler](Orange.java) · [Keyboard code](Keys.java)

Android accessibility lets Pocket Orange receive window changes and filter hardware keys across apps. It checks the Pocket Block GPIO button (scan code 753) and ignores unrelated keys. The keyboard sends the chosen key through Android’s input connection. It uses the built-in controller ID when available so compatible apps can pair it with other buttons. RetroArch receives the same key through the virtual keyboard ID for compatibility.

While orange is down, Pocket Orange temporarily switches away from Gboard. It requests Gboard again on release, app change or a 60-second safety timeout. A short tap can finish just after release. There is no network permission or keystroke log. The app saves only your output selection and on/off preference.

## Troubleshooting and removal

* If the icon is missing after an upgrade, restart the AYANEO Home launcher or reboot the handheld to refresh its app list.
* If Android setup is incomplete, check both services and select Gboard. After reboot, unlock Android first.
* If the keyboard gets stuck, use **Switch keyboard** to choose Gboard. Toggle Pocket Orange’s accessibility service if needed.
* Turning off remapping stops key output. To uninstall, select Gboard, turn off the accessibility service and uninstall Pocket Orange. Restore any prior AYANEO or emulator bindings manually.

## Build from source

Use Bash, JDK 17, zip, Android SDK Platform 34 and Build Tools 34.0.0. Set JAVA_HOME and ANDROID_HOME, then run `./build.sh`. It prompts for a local signing key password and writes `build/Pocket-Orange.apk`. Use POCKET_KEYSTORE to supply your own keystore. A locally signed build cannot update the published APK unless it uses the same signing key.

Release signing certificate SHA-256

```
04e00233ba3e243fab8df34dd6b40ad90f4d0392927956c387a7f147002d352c
```
