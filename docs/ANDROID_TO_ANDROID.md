# Two Android phones, one game

PocketPad Android **1.4** can turn one Android phone into a standard Bluetooth gamepad for a game running on another Android phone or tablet. The game runs and renders on the second device; this feature does not stream PC video or mirror a screen.

## Set up the controller phone

1. Install the latest PocketPad APK. Open **Android-to-Android → This phone is the Controller**.
2. Tap **Enable controller**. Allow **Nearby devices** when Android asks and turn on Bluetooth if needed.
3. Tap **Make this phone discoverable** and approve the system prompt. It stays discoverable for three minutes.
4. On the game phone, open Bluetooth settings and pair with this phone's system Bluetooth name. Confirm pairing on both devices.
5. If necessary, select **Connect a paired game phone** on the controller phone and choose the other phone.
6. Wait for **Connected**, open the controller HUD, and tap **Start controller**. Keep this phone in PocketPad while playing.

## Set up the game / display phone

1. Open **Android-to-Android → This phone is the Game display**.
2. Use **Open Bluetooth settings** to pair with the controller phone.
3. Select **Test controller inputs**. The tester shows the gamepad detected by Android, pressed buttons, both sticks, triggers and D-pad axes.
4. Use **Choose game / app**, or open your game normally from the home screen. The game needs built-in support for external gamepads.

PocketPad does not need to remain visible on the game phone. Android delivers gamepad input directly to the foreground game. Game audio stays on that device as usual.

## Controls and layouts

The controller HUD keeps the Xbox and PS5-style layouts, phone sizing, themes, driving/on-foot switch and optional gyro mapped to stick axes. When you connect the updated Android app to an updated PC, it remembers that PC's current four layout slots for later standalone Android play. Without a previous PC connection, the two factory layouts are available.

The Bluetooth device is a **generic gamepad**, regardless of the HUD style. Native DS4 touch contacts, game rumble and DualSense hardware features are not part of Android-to-Android mode. Touch-only games do not become controller-compatible, and this mode does not inject taps into another app.

Pausing, leaving PocketPad or switching layouts releases controls. A 600 ms native input watchdog releases a held report if the HUD stops sending. A lost Bluetooth link pauses the HUD; reconnect and tap Start controller to resume.

## Requirements and limits

| Device | Requirement |
| --- | --- |
| Controller phone | Android 9+ and manufacturer support for the Bluetooth HID Device profile. Keep PocketPad visible. |
| Game / display phone | Bluetooth gamepad host support; Android 8+ to install PocketPad's setup and tester UI. |
| Game | Native external-gamepad support. Games choose their own input mappings. |
| Network | Bluetooth pairing. No PC, Wi-Fi or internet is required during play. |

Some phones disable Bluetooth HID Device even on newer Android versions. PocketPad detects missing service support and shows an explanation; PC mode remains available. If pairing fails, close other Bluetooth-controller apps, remove the old pairing, enable Controller again, make it discoverable, and pair from the game phone.

The production HID encoder, button mapping, analog ranges, D-pad and shared HUD transport have automated checks. A physical two-phone Bluetooth connection and real-game behavior still need verification on your devices. Use the included tester to confirm Android receives input before testing a game.

## App updates

Android **Settings → Check for updates now** and Windows **Preferences → App updates** check the official GitHub release. Automatic checks are on by default, limited to once every six hours after a successful check, and can be disabled. They require internet; gameplay does not.

Update prompts open the official download. Install the APK or Windows setup over the existing app to keep preferences and layouts. Android and Windows still ask for normal installation confirmation; PocketPad does not silently replace itself.

**Existing versions need a one-time update.** Android 1.3 and Windows 2.2 do not contain the new native update checker, so an app that is already installed cannot acquire it remotely. Existing Android users who connect to an updated PC receive an in-HUD migration notice. Other users should download the latest APK/setup once from [GitHub Releases](https://github.com/SanjayG-xls/PocketPad/releases/latest); future releases can then be detected inside the app.

Release automation must attach `update.json` alongside the APK and installer. Its Android `versionCode` and desktop `version` drive the checks. Preserve the Android signing key for in-place updates; the private key is never included in Git or public release packages.
