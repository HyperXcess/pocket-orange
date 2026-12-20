![Pocket Orange — Remap the orange button and other buttons on the KONKR Pocket Block](art/pocket-orange.jpg)

<p align="center">
  <strong><a href="https://github.com/HyperXcess/pocket-orange/releases/latest">Download APK</a></strong> &nbsp; · &nbsp;
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.pocket.orange%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FHyperXcess%2Fpocket-orange%22%2C%22author%22%3A%22HyperXcess%22%2C%22name%22%3A%22Pocket%20Orange%22%2C%22categories%22%3A%5B%22Utilities%22%5D%2C%22additionalSettings%22%3A%22%7B%5C%22about%5C%22%3A%5C%22Customize%20the%20controls%20on%20your%20KONKR%20Pocket%20Block.%20Remap%20the%20orange%20button%2C%20both%20side%20buttons%20and%20the%20gray%20bar%20with%20separate%20shortcuts%20for%20taps%20and%20holds.%20Smart%20Mode%20lets%20you%20choose%20where%20the%20orange%20button%20acts%20as%20a%20hotkey%20and%20what%20it%20does%20everywhere%20else.%5C%22%7D%22%7D">Add to Obtainium</a> &nbsp; · &nbsp;
  <a href="#set-up-on-the-handheld">Setup guide</a> &nbsp; · &nbsp;
  <a href="#access-and-privacy">Permissions</a>
</p>

Use the orange button as a **hotkey in your emulators** and keep **Home and Recent Apps** in your frontend. Pocket Orange is a free Android app for the KONKR Pocket Block by [HyperXcess](https://github.com/HyperXcess).

<p align="center">
  <img src="art/orange.png" width="49%" alt="Orange selected with left Ctrl for RetroArch and ARMSX1, and Home and Recent Apps elsewhere">
  <img src="art/mode.png" width="49%" alt="Side button 1 selected with separate assignment, tap and hold controls">
</p>

## Smart Mode

Choose your emulators under **Hotkey apps** and leave your frontend unchecked. Here's what the default layout does with Smart Mode on.

| Where you are | What you press | What happens |
| --- | --- | --- |
| RetroArch | Hold orange and press a gamepad button | Runs the shortcut you assigned with Ctrl as Hotkey Enable |
| ARMSX1 | Hold orange and tap Y | Opens Menu / Pause once you bind that combination |
| Your frontend or another unselected app | Tap orange | Goes Home |
| Your frontend or another unselected app | Hold orange for 0.6 seconds and release | Opens Recent Apps |

Prefer a hotkey everywhere? Leave **Smart Mode** off. You can also customize **1**, **2** and the **gray bar** separately.

## Set up on the handheld

You'll need **Android 12 or newer** and **Gboard**. Tested on a KONKR Pocket Block running Android 12.

1. Install the [latest APK](https://github.com/HyperXcess/pocket-orange/releases/latest) or use the Obtainium link above. Install updates over your existing copy to keep your mappings.
2. Open **Pocket Orange → Settings → Android setup**. In Accessibility, turn on **Use Pocket Orange**. Leave **Pocket Orange shortcut** off to avoid a floating button.
3. Enable **Pocket Orange keyboard**. Keep **Gboard** selected for everyday typing.
4. In **AYANEO Handheld Settings → Controller → Custom Keys**, clear **Short Press =** with the × button to prevent duplicate actions. Leave **Short Press 2** alone for Back.
5. Turn on **Remapping** in Pocket Orange. Select orange, open **Hotkey apps**, check your emulators and tap **Save**. Bind the shortcut in each emulator using the examples below.

**Try it outside the editor.** Open Android Settings and tap orange to go Home. From Home, hold orange for a second and release to see Recent Apps. If both presses go Home, check **Other apps → Tap → Home** and **Hold → Recent Apps**, then choose **Save actions**. Updates preserve saved choices, including **Home only**.

## Bind a shortcut

### RetroArch example

Open **Settings → Input → Hotkeys** and select the action you want. Hold orange for at least one second until **Key ctrl** appears. Choose **Hotkey Enable** if you want orange to act as a modifier for other buttons. If you prefer a standalone action, clear any conflicting Ctrl assignment first. Use **Main Menu → Configuration File → Save Current Configuration** if automatic saving is off.

### ARMSX1 example

Open **Controls → Hotkeys → Menu / Pause**. Hold orange, tap Y and release orange. With the default output, look for **CTRL_LEFT + Button Y**.

<details>
<summary><strong>Other apps, supported keys and tested combinations</strong></summary>

1. In Pocket Orange, choose **Output key**. Choose left or right Ctrl, right Shift, F1–F12, keyboard C, gamepad C or L3. Gamepad Tester recognized gamepad C and L3. Individual emulators may ignore synthesized gamepad inputs. Left Ctrl is the default. Choose a key that does not conflict with shortcuts you already use.
2. In the target app, open its controls or hotkeys menu and select the command you want.
3. **For one button**, press orange and release it. **For a combination**, hold orange, wait a moment for the keyboard to switch, press the second button and release orange last. The app must support combinations.
4. Save the binding in that app and test it. Start with a harmless command such as opening a menu.

To change just one app’s shortcut, edit it in that app. Changing **Output key** in Pocket Orange affects all apps that use the hotkey, so you may need to rebind shortcuts that used the previous key.

The receiving app must accept the chosen input. If it lets you assign a key to an action, open the binding prompt and press orange. Apps that only accept physical gamepad buttons may ignore it. Pocket Orange does not create a new gamepad button or add a shortcut menu to other apps.

| App | What we verified on a Pocket Block running Android 12 |
| --- | --- |
| ARMSX1 | Menu / Pause accepted left Ctrl alone and left Ctrl + Button Y. |
| RetroArch (64-bit) | The Hotkeys screen recognized a held orange button as Ctrl. |
| Gamepad Tester | A quick tap sent F12 without an extra Ctrl after clearing the AYANEO shortcut. |
| ARMSX2 | Untested. Try a binding prompt before relying on it in a game. |

</details>

## Using the dashboard

Press a physical button or tap its illustration to select it. The tiles below show what you can change. While you edit, Pocket Orange shows the press duration and pauses its own shortcuts.

<details>
<summary><strong>Button assignments and AYANEO shortcuts</strong></summary>

Use the D-pad to navigate the tiles, A to select and B to go back. Open **Settings** for remapping, Android setup, gray-bar setup and About. Each tile below the handheld edits the selected control.

With **Orange** selected, use **Output key** to pick your hotkey, **Hotkey apps** to choose where it works and **Other apps** to set the other actions in Smart Mode. For **1**, **2** or the **gray bar**, open **Assignment** or tap a gesture tile directly.

* **Tap and hold** lets you choose Home, Recent Apps, Back, Notifications, Quick Settings or Disabled separately for each gesture. Select **Save actions** to apply both. Actions run on release. A hold starts at 600 ms. Recent Apps opens Android’s app switcher.
* **Held key** assigns one output to 1, 2 or the gray bar for the duration of a press. Picking a key applies it immediately. Bind it in your emulator. Only one generated key can be held at a time. You can combine it with a physical gamepad button.
* **Assignment → Original** returns a button to its firmware behavior. For orange, **Other apps → Home only** restores Home outside hotkey apps.

### Two example layouts

**Orange for games and navigation** — Enable Smart Mode and select your emulators. Outside those apps, tap orange for Home or hold it for at least 0.6 seconds and release for Recent Apps. Orange remains a held key in selected apps even on long presses.

**Dedicated hotkey everywhere** — Turn off Smart Mode in **Hotkey apps** and save. Under **1 · Mode → Assignment → Tap and hold**, save **Tap → Home** and **Hold → Recent Apps**. Leave 2 on Original for Back and choose your orange key under **Output key**.

### AYANEO shortcuts

* **2** already goes Back on the tested handheld. To give it a different action, first clear **Short Press 2** in AYANEO Handheld Settings → Controller → Custom Keys. With the shortcut present we saw both L3 and Back. If you remove it, restore Back in AYANEO manually when you stop using the override.
* **Gray bar is experimental.** On the tested Pocket Block it sent gamepad C but AYANEO also opened its panel. Outside the editor, AYANEO can still open the panel. Leave it on Original if you need the menu alone. Disabled only affects Pocket Orange’s own action.

The picker lists launchable apps. The choice applies to the whole app, so select RetroArch for all of its cores. If a frontend launches a separate emulator, select that emulator. The editor always selects buttons, even if you previously added Pocket Orange to your hotkey apps.

Keep AYANEO **Short Press =** cleared in all modes. To restore the firmware action instead, turn off **Remapping** and set **Short Press =** back to **Return to Home Screen** in AYANEO Custom Keys.

</details>

<details>
<summary><strong>Smart Mode, saved choices and Obtainium updates</strong></summary>

Want a hotkey in games and Home in your frontend? Open **Hotkey apps**, check your emulators or games and press **Save**. Checking an app turns on **Smart Mode**. Leave your frontend unchecked.

* **Selected apps** get your output key, including in menus. Hold orange to use a combination.
* **Everywhere else** a tap opens **Home** by default. Hold orange for at least 0.6 seconds and release to open **Recent Apps**. Both actions run on release.
* **Updating to 5.2.1** applies this default if you never saved an outside-app mapping. Saved choices, including **Home only**, stay in place. If a hold still opens Home, select **Orange → Other apps**, choose **Tap → Home** and **Hold → Recent Apps**, then tap **Save actions**. Test from the Android Home screen with your launcher unchecked in **Hotkey apps**.
* **Clear selection → Save** applies your outside-app actions everywhere. To use the hotkey everywhere again, turn **Smart Mode** off and save. Switching it off keeps your list. Fresh installs and upgrades from 3.0 start with the hotkey everywhere.

With Obtainium installed, tap **Add to Obtainium** above to preview an import with the description and **Utilities** category. If you already track Pocket Orange, keep your existing settings. You can edit the description under **Pocket Orange → pencil icon → Additional options → About** and select **Utilities** on the details page.

</details>

## Gray-bar setup

The gray bar can briefly open the AYANEO panel when pressed in the editor. Tap the illustration to avoid it, or use **Settings → Prevent gray-bar flash**. This optional feature requires broad Android secure settings access. It pauses AYAHome shortcuts while you edit and restores them when you leave.

<details>
<summary><strong>Pair on the handheld and restore AYAHome</strong></summary>

1. Connect to trusted Wi-Fi. Enable Developer options if needed by tapping Build number seven times in About device.
2. Choose **Pair on this device**. Android opens Developer options. Turn on **Wireless debugging** and tap its name.
3. Choose **Pair device with pairing code**. Enter the six digits on the Pocket Orange keypad beside Android’s dialog. Each key lights up and the last digit appears briefly. Use **⌫** to correct a mistake, then tap **Pair**. If pairing fails, tap **Retry**, dismiss any old code and choose **Pair device with pairing code** again. The keypad appears during this setup only. The app does not read the code from the screen.
4. After success, forget the temporary PocketOrange pairing in Android and turn off Wireless debugging. Return to **Settings → Prevent gray-bar flash** and check that it says **On**. If it says **Off**, tap it and choose **Turn on**.

Only grant this if you trust the APK. The grant allows broad changes to Android secure settings. Pocket Orange uses it to temporarily remove the AYAHome button service from the enabled accessibility list and restore it. Turning the feature off stops the changes but leaves the permission granted. If interrupted, reopen Pocket Orange or re-enable AYAHome in Accessibility. Exit the editor before uninstalling or force-stopping the app.

</details>

## Access and privacy

Accessibility identifies the active app and handles button presses. The keyboard sends your hotkey, then switches back to Gboard. Pocket Orange stores mappings on the handheld and keeps no keystroke log. Wireless debugging is only needed for the optional gray-bar setup.

<details>
<summary><strong>How input and local pairing work</strong></summary>

[Button handler](Orange.java) · [Keyboard code](Keys.java)

Android accessibility lets Pocket Orange receive window changes and filter hardware keys across apps. It checks GPIO keys 752, 753 and 754 and controller Mode 316. Other inputs pass through. The keyboard sends the chosen key through Android’s input connection. It uses the built-in controller ID when available so compatible apps can pair it with other buttons. RetroArch receives keyboard outputs through the virtual keyboard ID. Gamepad outputs use the controller ID when available.

Pocket Orange switches away from Gboard only for hotkey presses. It requests Gboard again on release, app change or a 60-second safety timeout. A short tap can finish just after release. The on-device pairing flow uses Android network discovery and connects to the local debugging service on 127.0.0.1. The temporary key is held in a separate setup process. The only command requests the secure settings permission for Pocket Orange itself. There is no keystroke log. The app saves your button assignments, output key, remapping and Smart Mode settings, and selected package names locally. It uses window changes to identify the current app. If the current app is unknown in Smart Mode, orange uses the outside-app mapping.

</details>

<details>
<summary><strong>Troubleshooting and removal</strong></summary>

* **Floating button on the screen?** Open **Android Settings → Accessibility → Pocket Orange**. Turn off **Pocket Orange shortcut** and leave **Use Pocket Orange** on. The physical button will still work.
* If the icon is missing after an upgrade, restart the AYANEO Home launcher or reboot the handheld to refresh its app list.
* If Android setup is incomplete, check both services and select Gboard. After reboot, unlock Android first.
* If the keyboard gets stuck, use **Switch keyboard** to choose Gboard. Toggle Pocket Orange’s accessibility service if needed.
* Turning off remapping stops all Pocket Orange actions. To uninstall, select Gboard, turn off the accessibility service and uninstall Pocket Orange. Restore any prior AYANEO or emulator bindings manually.

</details>

<details>
<summary><strong>Build from source and verify the signing certificate</strong></summary>

Use Bash, curl, shasum, JDK 17, zip, unzip, Android SDK Platform 34 and Build Tools 34.0.0. Set JAVA_HOME and ANDROID_HOME, then run `./build.sh`. It prompts for a local signing key password and writes `build/Pocket-Orange.apk`. Use POCKET_KEYSTORE to supply your own keystore. A locally signed build cannot update the published APK unless it uses the same signing key.

Build dependencies are pinned in [dependencies.sh](dependencies.sh). See [third-party notices](third-party/README.txt).

Release signing certificate SHA-256

```
04e00233ba3e243fab8df34dd6b40ad90f4d0392927956c387a7f147002d352c
```

</details>

---

[Report an issue](https://github.com/HyperXcess/pocket-orange/issues) · [Release history](https://github.com/HyperXcess/pocket-orange/releases) · Created by **HyperXcess**
