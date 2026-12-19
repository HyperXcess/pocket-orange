<img src="icon.svg" width="92" alt="Orange button between two gray controls">

# Pocket Orange

Turn the **orange = button** on a KONKR Pocket Block into a keyboard key you can bind in your apps. Choose one output in Pocket Orange. Each emulator remembers what that key does in its own controls.

[Download the APK](https://github.com/HyperXcess/pocket-orange/releases/latest) · [Button handler](Orange.java) · [Keyboard code](Keys.java)

## Set up on the handheld

No computer, USB debugging, root or secure-settings grant is required for v2. Use Android 12 or newer with Gboard. Tested on one Pocket Block running Android 12.

1. Download the APK from Releases on your Pocket Block and open it. Approve installation if you trust the source. Existing users can install over v1 with the same signature.
2. Open **Pocket Orange → Android setup**. Tap **Accessibility**, choose Pocket Orange and enable the service. Return to the app.
3. Tap **Pocket Orange keyboard** and enable it in Android. Keep **Gboard** selected as the default keyboard. Android asks you to approve these services separately.
4. In **AYANEO Handheld Settings → Controller → Custom Keys**, remove the **Short Press =** action with its × button. This prevents a duplicate Home or Ctrl tap. Leave **Short Press 2** alone. It controls the side Back button. This step also applies to v1 upgrades.
5. Turn on **System-wide remapping**. Tap orange in Pocket Orange and check for a release in **Button Test**. Hold it to check the down state.

## Bind a shortcut

The default is **Ctrl (left)**. Choose either Ctrl key, right Shift, or F1–F12. The selection applies across apps. If you change it, rebind any shortcuts that used the old key.

* **ARMSX1** — Under Controls → Hotkeys, select Menu / Pause or another action. Hold orange, wait a moment, tap your second button and release orange. For a single key, press and release orange by itself.
* **RetroArch** — Under Settings → Input → Hotkeys → Hotkey Enable, hold orange for at least one second until RetroArch recognizes the key. Save the current configuration if automatic saving is off. To use orange for a different command, clear the previous Ctrl assignment first to avoid triggering two actions. Keep Select as a backup if desired.
* **Other apps** — Open a binding prompt and press orange. The app must accept keyboard events. Some games only recognize physical controller buttons. ARMSX2 has not been tested.

Allow a moment for the keyboard to switch before the second button. The order matters. Check shortcuts before using them in a game, especially quit, load and save actions.

## Access and privacy

Android accessibility lets Pocket Orange receive window changes and filter hardware keys across apps. It checks the Pocket Block GPIO button (scan code 753) and ignores unrelated keys. The keyboard sends the chosen key through Android’s input connection. It uses the built-in controller ID when available so compatible apps can pair it with other buttons. RetroArch receives the same key through the virtual keyboard ID for compatibility.

While orange is down, Pocket Orange temporarily switches away from Gboard. It requests Gboard again on release, app change or a 60-second safety timeout. A short tap can finish just after release. There is no network permission or keystroke log. The app saves only your output selection and on/off preference.

## Troubleshooting and removal

* If Android setup is incomplete, check both services and select Gboard. After reboot, unlock Android first.
* If the keyboard gets stuck, use **Switch keyboard** to choose Gboard. Toggle Pocket Orange’s accessibility service if needed.
* Turning off remapping stops key output. To uninstall, select Gboard, turn off the accessibility service and uninstall Pocket Orange. Restore any prior AYANEO or emulator bindings manually.

## Build from source

Use Bash, JDK 17, zip, Android SDK Platform 34 and Build Tools 34.0.0. Set JAVA_HOME and ANDROID_HOME, then run `./build.sh`. It prompts for a local signing key password and writes `build/Pocket-Orange.apk`. Use POCKET_KEYSTORE to supply your own keystore. A locally signed build cannot update the published APK unless it uses the same signing key.

Release signing certificate SHA-256

```
04e00233ba3e243fab8df34dd6b40ad90f4d0392927956c387a7f147002d352c
```
