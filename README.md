<img src="icon.svg" width="92" alt="Orange equals button between two smaller controls">

# Pocket Orange

Use the orange **=** button between Start and Select on the KONKR Pocket Block as RetroArch’s **Hotkey Enable**. Hold orange briefly, then press the second button for your existing shortcut.

[Download the signed APK and checksum](https://github.com/HyperXcess/pocket-orange/releases/latest) · [Read the button handler](Orange.java) · [Read the keyboard code](Keys.java)

## Before installing

Tested on one KONKR Pocket Block running Android 12 with Gboard and 64-bit RetroArch (`com.retroarch.aarch64`). The app checks for the built-in `odm:gpio_keys` device and scan code 753. Other handhelds, keyboards, firmware and RetroArch packages may behave differently.

You need a computer for one-time setup, a USB data cable and [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools). No root is required. After setup, unlock the handheld after each reboot. You can leave the computer disconnected.

### What access does it need?

* **Accessibility** lets the service see window changes and filter hardware key events across apps. It checks for RetroArch and the orange button.
* **Input method** lets Pocket Orange send a held left Ctrl to RetroArch. The app switches from Gboard while you hold orange and switches back on release, focus loss or a 60-second timeout.
* **WRITE_SECURE_SETTINGS** is a broad permission. This version writes only the default input method setting. Review the source before granting it. The app has no network permission and does not log or save keystrokes.

## Setup

1. Download the APK from Releases. Enable USB debugging on the handheld, connect it to a trusted computer and accept the device prompt. With only the Pocket Block connected, run these commands from the download directory.

   ```sh
   adb install -r Pocket-Orange-1.1.1.apk
   adb shell pm grant local.pocket.orange android.permission.WRITE_SECURE_SETTINGS
   ```

2. Open **Pocket Orange** from the Android launcher. Use the settings shortcuts to enable Pocket Orange in **Accessibility** and **On-screen keyboard**. Keep **Gboard** selected as your default keyboard. Return to Pocket Orange to check all four rows. You may turn off USB debugging after setup.
3. In **AYANEO Handheld Settings → Controller → Custom Keys**, edit **Short Press =**. On the tested unit, its original action was Home. Replace it with **Keyboard → Input Specific Keyboard Key → + → KEYCODE_CTRL_LEFT** and save. Leave the side buttons alone. This is a global AYANEO mapping, so a short press outside RetroArch may also send Ctrl.
4. In **RetroArch → Settings → Input → Hotkeys → Hotkey Enable**, start binding and hold orange until **Key ctrl** appears. Keep your existing controller modifier if you want a fallback. Save via **Main Menu → Configuration File → Save Current Configuration**. This saves other pending RetroArch changes too.
5. Test a harmless shortcut. For example, bind **Menu Toggle** to a controller button, start a game, hold orange briefly and press that button. Orange + Start quits only if Start is bound to Quit. Save progress before testing Quit.

If you prefer to edit a backed-up retroarch.cfg with RetroArch closed, set `input_enable_hotkey = "ctrl"`. Keep the other bindings intact.

## Troubleshooting and removal

* Android setup checks do not inspect RetroArch’s configuration. If a combination fails, verify **Key ctrl**, ensure the desired shortcut has a binding, and allow a moment for the keyboard switch.
* If the keyboard stays on Pocket Orange, tap **Switch keyboard** and select Gboard. If the service stops, check the four rows after unlocking, then toggle the accessibility service off and on.
* To remove, select Gboard, disable Pocket Orange in Accessibility, and uninstall it. Restore your previous AYANEO and RetroArch mappings separately. The APK does not edit those settings or install games.

## Build from source

Use Bash, JDK 17, zip, Android SDK Platform 34 and Build Tools 34.0.0. Set JAVA_HOME and ANDROID_HOME, then run `./build.sh`. It prompts for a local signing key password and writes `build/Pocket-Orange.apk`. Use POCKET_KEYSTORE to supply your own keystore. A locally signed build cannot update the published APK unless it uses the same signing key.

Release signing certificate SHA-256

```
04e00233ba3e243fab8df34dd6b40ad90f4d0392927956c387a7f147002d352c
```
