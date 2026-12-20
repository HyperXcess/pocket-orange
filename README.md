<img src="icon.svg" width="92" alt="Orange button between two gray controls">

# Pocket Orange

**Remap the orange button on the KONKR Pocket Block.** · Created by HyperXcess

[Download the latest APK](https://github.com/HyperXcess/pocket-orange/releases/latest) · [Add to Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.pocket.orange%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FHyperXcess%2Fpocket-orange%22%2C%22author%22%3A%22HyperXcess%22%2C%22name%22%3A%22Pocket%20Orange%22%2C%22categories%22%3A%5B%22Utilities%22%5D%2C%22additionalSettings%22%3A%22%7B%5C%22about%5C%22%3A%5C%22Remap%20the%20orange%20button%20on%20the%20KONKR%20Pocket%20Block.%5C%22%7D%22%7D) · [Set up on the handheld](#set-up-on-the-handheld) · [Bind a shortcut](#bind-a-shortcut)

### Track updates with Obtainium

With Obtainium installed, tap **Add to Obtainium** above to preview an import with the description and **Utilities** category. If you already track Pocket Orange, keep your existing settings. You can edit the description under **Pocket Orange → pencil icon → Additional options → About** and select **Utilities** on the details page.

## Using the dashboard

Press **Orange**, **1**, **2** or the **gray bar** while the editor is active to select a control. You can also tap the illustration or the side numbers, or cycle with **L1/R1**. The orange outline marks the selection. Its settings appear along the bottom. Selecting a button leaves its mapping intact.

Use the D-pad to navigate the tiles, A to select and B to go back. Open **Settings** for remapping, Android setup, gray-bar setup and About. Each tile below the handheld edits the selected control.

The editor shows the physical press and duration. Pocket Orange suspends its own mapped actions while you edit. Test the actual shortcut in another app. The AYANEO system panel can briefly appear when you press the physical gray bar. Pocket Orange tries to dismiss it automatically in the editor. Tap the illustrated gray bar, use **L1/R1**, or complete [gray-bar setup](#gray-bar-setup).

## Buttons

With **Orange** selected, use **Output key** to pick your hotkey, **Hotkey apps** to choose where it works and **Other apps** to set the other actions in Smart Mode. For **1**, **2** or the **gray bar**, open **Assignment** or tap a gesture tile directly.

* **Tap and hold** lets you choose Home, Recent Apps, Back, Notifications, Quick Settings or Disabled separately for each gesture. Select **Save actions** to apply both. Actions run on release. A hold starts at 600 ms. Recent Apps opens Android’s app switcher.
* **Held key** assigns one output to 1, 2 or the gray bar for the duration of a press. Picking a key applies it immediately. Bind it in your emulator. Only one generated key can be held at a time. You can combine it with a physical gamepad button.
* **Assignment → Original** returns a button to its firmware behavior. For orange, **Other apps → Home only** restores Home outside hotkey apps.

### Two example layouts

**Orange for games and navigation** — Enable Smart Mode and select your emulators. Outside those apps, tap orange for Home or hold it for at least 0.6 seconds and release for Recent Apps. Orange remains a held key in selected apps even on long presses.

**Dedicated hotkey everywhere** — Turn off Smart Mode in **Hotkey apps** and save. Under **1 · Mode → Assignment → Tap and hold**, save **Tap → Home** and **Hold → Recent Apps**. Leave 2 on Original for Back and choose your orange key under **Output key**.

### AYANEO shortcuts

* **2** already goes Back on the tested handheld. To give it a different action, first clear **Short Press 2** in AYANEO Handheld Settings → Controller → Custom Keys. With the shortcut present we saw both L3 and Back. If you remove it, restore Back in AYANEO manually when you stop using the override.
* **Gray bar is experimental.** On the tested Pocket Block it sent gamepad C but AYANEO also opened its panel. Pocket Orange cannot reliably suppress that panel. Leave it on Original if you need the menu alone. Disabled only affects Pocket Orange’s own action.

## Smart Mode

Want a hotkey in games and Home in your frontend? Open **Hotkey apps**, check your emulators or games and press **Save**. Checking an app turns on **Smart Mode**. Leave your frontend unchecked.

* **Selected apps** get your output key, including in menus. Hold orange to use a combination.
* **Everywhere else** a tap opens **Home** by default. Hold orange for at least 0.6 seconds and release to open **Recent Apps**. Both actions run on release.
* **Updating to 5.2.1** applies this default if you never saved an outside-app mapping. Saved choices, including **Home only**, stay in place. If a hold still opens Home, select **Orange → Other apps**, choose **Tap → Home** and **Hold → Recent Apps**, then tap **Save actions**. Test from the Android Home screen with your launcher unchecked in **Hotkey apps**.
* **Clear selection → Save** applies your outside-app actions everywhere. To use the hotkey everywhere again, turn **Smart Mode** off and save. Switching it off keeps your list. Fresh installs and upgrades from 3.0 start with the hotkey everywhere.

The picker lists launchable apps. The choice applies to the whole app, so select RetroArch for all of its cores. If a frontend launches a separate emulator, select that emulator. The editor always selects buttons, even if you previously added Pocket Orange to your hotkey apps.

Keep AYANEO **Short Press =** cleared in all modes. To restore the firmware action instead, turn off **Remapping** and set **Short Press =** back to **Return to Home Screen** in AYANEO Custom Keys.

## Will it work in my app?

The receiving app must accept the chosen input. If it lets you assign a key to an action, open the binding prompt and press orange. Apps that only accept physical gamepad buttons may ignore it. Pocket Orange does not create a new gamepad button or add a shortcut menu to other apps.

| App | What we verified on a Pocket Block running Android 12 |
| --- | --- |
| ARMSX1 | Menu / Pause accepted left Ctrl alone and left Ctrl + Button Y. |
| RetroArch (64-bit) | The Hotkeys screen recognized a held orange button as Ctrl. |
| Gamepad Tester | A quick tap sent F12 without an extra Ctrl after clearing the AYANEO shortcut. |
| ARMSX2 | Untested. Try a binding prompt before relying on it in a game. |

## Set up on the handheld

Use Android 12 or newer with Gboard. Tested on one Pocket Block running Android 12.

1. Download the APK from Releases on your Pocket Block and open it. Approve installation if you trust the source. Existing users can install over v1 with the same signature.
2. Open **Pocket Orange**. If the dashboard appears, open the **Settings → Android setup** screen. Tap **Accessibility → Pocket Orange**. Turn on **Use Pocket Orange**. Leave **Pocket Orange shortcut** **off** to avoid a floating button on your screen. Return to the app.
3. Tap **Pocket Orange keyboard** and enable it in Android. Keep **Gboard** selected as the default keyboard. Android asks you to approve these services separately.
4. In **AYANEO Handheld Settings → Controller → Custom Keys**, remove the **Short Press =** action with its × button. This prevents a duplicate Home or Ctrl tap. Leave **Short Press 2** alone. It controls the side Back button. This step also applies to v1 upgrades.
5. Turn on **Settings → Remapping** and return to the dashboard. Hold the physical orange button to light up the illustration in the editor. Release it to see the duration and press count.
6. Optionally open **Hotkey apps**, check the apps that should receive the hotkey and press **Save**. Leave other apps unchecked for Home.

## Gray-bar setup

The physical gray bar can flash the AYANEO panel because AYAHome also receives the press. To prevent this, open **Settings → Prevent gray-bar flash**. This step temporarily pauses AYAHome shortcuts on the dashboard. It restores them when you leave the dashboard, including when you open Settings.

1. Connect to trusted Wi-Fi. Enable Developer options if needed by tapping Build number seven times in About device.
2. Choose **Pair on this device**. Android opens Developer options. Turn on **Wireless debugging** and tap its name.
3. Choose **Pair device with pairing code**. Enter the six digits on the Pocket Orange keypad beside Android’s dialog. The keypad appears during this setup only. The app does not read the code from the screen.
4. After success, forget the temporary PocketOrange pairing in Android and turn off Wireless debugging. Return to **Settings → Prevent gray-bar flash** and check that it says **On**. If it says **Off**, tap it and choose **Turn on**.

Only grant this if you trust the APK. The grant allows broad changes to Android secure settings. Pocket Orange uses it to temporarily remove the AYAHome button service from the enabled accessibility list and restore it. Turning the feature off stops the changes but leaves the permission granted. If interrupted, reopen Pocket Orange or re-enable AYAHome in Accessibility. Exit the editor before uninstalling or force-stopping the app.

## Bind a shortcut

1. In Pocket Orange, choose **Output key**. Choose left or right Ctrl, right Shift, F1–F12, keyboard C, gamepad C or L3. Gamepad Tester recognized gamepad C and L3. Individual emulators may ignore synthesized gamepad inputs. Left Ctrl is the default. Choose a key that does not conflict with shortcuts you already use.
2. In the target app, open its controls or hotkeys menu and select the command you want.
3. **For one button**, press orange and release it. **For a combination**, hold orange, wait a moment for the keyboard to switch, press the second button and release orange last. The app must support combinations.
4. Save the binding in that app and test it. Start with a harmless command such as opening a menu.

To change just one app’s shortcut, edit it in that app. Changing **Output key** in Pocket Orange affects all apps that use the hotkey, so you may need to rebind shortcuts that used the previous key.

### ARMSX1 example

Open **Controls → Hotkeys → Menu / Pause**. Hold orange, tap Y and release orange. With the default output, look for **CTRL_LEFT + Button Y**.

### RetroArch example

Open **Settings → Input → Hotkeys** and select the action you want. Hold orange for at least one second until **Key ctrl** appears. Choose **Hotkey Enable** if you want orange to act as a modifier for other buttons. If you prefer a standalone action, clear any conflicting Ctrl assignment first. Use **Main Menu → Configuration File → Save Current Configuration** if automatic saving is off.

## Access and privacy

[Button handler](Orange.java) · [Keyboard code](Keys.java)

Android accessibility lets Pocket Orange receive window changes and filter hardware keys across apps. It checks GPIO keys 752, 753 and 754 and controller Mode 316. Other inputs pass through. The keyboard sends the chosen key through Android’s input connection. It uses the built-in controller ID when available so compatible apps can pair it with other buttons. RetroArch receives keyboard outputs through the virtual keyboard ID. Gamepad outputs use the controller ID when available.

Pocket Orange switches away from Gboard only for hotkey presses. It requests Gboard again on release, app change or a 60-second safety timeout. A short tap can finish just after release. The on-device pairing flow uses Android network discovery and connects to the local debugging service on 127.0.0.1. The temporary key is held in a separate setup process. The only command requests the secure settings permission for Pocket Orange itself. There is no keystroke log. The app saves your button assignments, output key, remapping and Smart Mode settings, and selected package names locally. It uses window changes to identify the current app. If the current app is unknown in Smart Mode, orange uses the outside-app mapping.

## Troubleshooting and removal

* **Floating button on the screen?** Open **Android Settings → Accessibility → Pocket Orange**. Turn off **Pocket Orange shortcut** and leave **Use Pocket Orange** on. The physical button will still work.
* If the icon is missing after an upgrade, restart the AYANEO Home launcher or reboot the handheld to refresh its app list.
* If Android setup is incomplete, check both services and select Gboard. After reboot, unlock Android first.
* If the keyboard gets stuck, use **Switch keyboard** to choose Gboard. Toggle Pocket Orange’s accessibility service if needed.
* Turning off remapping stops all Pocket Orange actions. To uninstall, select Gboard, turn off the accessibility service and uninstall Pocket Orange. Restore any prior AYANEO or emulator bindings manually.

## Build from source

Use Bash, curl, shasum, JDK 17, zip, unzip, Android SDK Platform 34 and Build Tools 34.0.0. Set JAVA_HOME and ANDROID_HOME, then run `./build.sh`. It prompts for a local signing key password and writes `build/Pocket-Orange.apk`. Use POCKET_KEYSTORE to supply your own keystore. A locally signed build cannot update the published APK unless it uses the same signing key.

Build dependencies are pinned in [dependencies.sh](dependencies.sh). See [third-party notices](third-party/README.txt).

Release signing certificate SHA-256

```
04e00233ba3e243fab8df34dd6b40ad90f4d0392927956c387a7f147002d352c
```
