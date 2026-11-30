<div align="center">

![PocketPad — your phone, your controller, plus a virtual mouse and keyboard for your PC](docs/images/banner.svg)

### Your phone. Your controller. Your touchpad.

A customizable gamepad for PC and Android games, with a virtual touchpad and keyboard for your PC.

**Made by [Sanjay](https://github.com/SanjayG-xls).**

[![Windows desktop](https://img.shields.io/badge/Windows-Desktop_2.3.1-a7adff?style=flat-square&labelColor=16181f)](https://github.com/SanjayG-xls/PocketPad/releases/latest)
[![Android companion](https://img.shields.io/badge/Android-Companion_1.4-a7adff?style=flat-square&labelColor=16181f)](https://github.com/SanjayG-xls/PocketPad/releases/latest)
[![Local play](https://img.shields.io/badge/Play-Over_your_local_network-8dc9b7?style=flat-square&labelColor=16181f)](#connect-your-way)

<p align="center">
  <a href="https://github.com/SanjayG-xls/PocketPad/releases/latest/download/PocketPad-Setup.exe"><img src="docs/images/download-windows.svg" alt="Download PocketPad — Windows x64 installer" width="252" height="56"></a>
  &nbsp;
  <a href="https://github.com/SanjayG-xls/PocketPad/releases/latest/download/PocketPad-Android.apk"><img src="docs/images/download-android.svg" alt="Get the Android app — Android 8+ APK" width="228" height="56"></a>
  &nbsp;
  <a href="https://github.com/SanjayG-xls/PocketPad/releases/latest/download/PocketPad-Portable.zip"><img src="docs/images/download-portable.svg" alt="Portable edition — Windows x64 ZIP" width="210" height="56"></a>
</p>

</div>

---

PocketPad turns your phone into a touch gamepad for your PC. Build a HUD that fits your hands, scan a QR code, and send buttons, sticks, triggers, touchpad gestures and gyro input to a virtual Windows controller. Play over your local network without an account or a cloud relay.

The PC app is a **native WPF application** with its own installer. The Android companion carries the same controller styling, plus camera pairing, haptics and motion sensors. An optional phone browser controller is also included.

![PocketPad native Windows controller studio](docs/images/desktop-studio.png)

<p align="center"><sub>The native controller studio, captured in isolated development preview mode.</sub></p>

## Built around the way you play

| Feature | What you get |
| --- | --- |
| **Two Android phones** | One phone becomes a Bluetooth gamepad; the other runs a controller-compatible Android game. No PC needed. |
| **App update notices** | Automatic checks and manual update buttons on Android and Windows, with a one-time migration path for older installs. |
| **Two familiar layouts** | Xbox-style and PS5-style HUDs, with matching symbols, D-pads and stick placement. |
| **Your own control surface** | A drag-and-drop library of buttons, joysticks, analog triggers, sliders, touchpad controls and HUD text. |
| **Room for bigger phones** | Individually adjustable controls, a whole-layout size slider and a separate saved phone scale. |
| **Four layout slots** | Two factory presets and two custom slots, plus JSON import/export for backups. |
| **Gyro aiming and steering** | A visible on/off button, GTA V aiming mode, tilt steering, sensitivity, invert axes and recenter. |
| **Two-finger touchpad** | Independent contacts and touchpad click with DS4 output; mouse control with Xbox output. |
| **Virtual mouse & keyboard** | A black phone touchpad, mobile keyboard typing, scrolling, pinch zoom, app switching and virtual desktop gestures. Works without a virtual gamepad driver. |
| **A matching dark interface** | Matte black, OLED black and translucent themes, launch animations, transitions and connection effects. |
| **Motion on your terms** | Rich UI animations are enabled by default and can be switched off separately from gameplay gyro. |
| **A smoother first session** | An interactive walkthrough, offline controller preview, pairing QR and a dedicated mobile download page. |
| **Live feedback** | Inspect incoming inputs on the PC, see connection states, and get optional phone haptic cues. |

## Get playing

1. **Install on Windows.** Download and run [PocketPad-Setup.exe](https://github.com/SanjayG-xls/PocketPad/releases/latest/download/PocketPad-Setup.exe). Open PocketPad from the Start menu or desktop shortcut.
2. **Install the virtual controller driver if needed.** Use **Connect phone → Install virtual controller driver**, finish the bundled ViGEmBus setup, then restart Windows if requested.
3. **Install on Android.** Download [PocketPad-Android.apk](https://github.com/SanjayG-xls/PocketPad/releases/latest/download/PocketPad-Android.apk), or open the PC app's **Mobile app** page and scan its download QR. Open the APK and allow installation from that source if Android asks.
4. **Pair locally.** Put your phone and PC on the same Wi-Fi or hotspot. Open **Connect phone** on the PC, select the correct network address, then use **Scan QR code** in the Android app.
5. **Choose a layout and play.** Turn your phone sideways, tap **Start controller**, and keep the PC app running. Choose Xbox/XInput or PlayStation/DS4 output before starting your game.

**Requirements:** Windows 10/11 x64 with .NET Framework 4.8; Android 8.0+ for the companion; a reachable local network; and ViGEmBus for virtual gamepad output. Virtual mouse & keyboard does not require ViGEmBus. The Windows downloads include the Python runtime and dependencies, so no separate Python installation is needed to play.

> Prefer a portable app? Extract the **entire** portable ZIP and run `PocketPad.exe`. Keep its runtime and supporting folders together. The driver is still required for gamepad emulation.

## New in 2.2: your PC, at your fingertips

![PocketPad virtual touchpad and keyboard](docs/images/virtual-touchpad-hero.png)

[See the release](https://github.com/SanjayG-xls/PocketPad/releases/tag/v2.2.0) · [Gesture and keyboard guide](docs/USER_GUIDE.md#virtual-mouse--keyboard)

### Use your phone as a PC touchpad

Pair as usual, then tap **Mouse & keyboard** in the phone controller toolbar. Android 1.3 also has a **Virtual mouse & keyboard** home-screen button. Tap **Start controller** to enable input. The screen becomes a black touchpad; the small keyboard button opens your phone's keyboard to type into the focused PC app. The keyboard strip includes Ctrl, Alt, Shift, Win, arrows and function keys. Tap **?** for the full gesture guide and pointer/scroll settings; **Gamepad** returns to the controller.

- One finger moves the pointer. Tap/double-tap to click/double-click; hold and move, or double-tap and move, to drag or select text.
- Two fingers scroll vertically/horizontally; a two-finger tap right-clicks. Pinch/spread zooms in apps supporting Ctrl + mouse wheel.
- Three fingers swipe left/right to switch apps, up for Task View, down to show the desktop; tap for Search.
- Four fingers swipe left/right to switch virtual desktops, up for Task View, down for the desktop; tap for Quick Settings/Action Center.

The phone must support the relevant number of simultaneous touches. These gestures send Windows mouse/keyboard shortcuts; they do not replace Windows Precision Touchpad hardware or its custom gesture settings. Pause, backgrounding, disconnect and the input watchdog release held mouse buttons. Keyboard text is sent to the focused PC app and is not saved by PocketPad. Windows may block input to apps running at a higher privilege level.

## Two Android phones, one game

Install **Android 1.4** on both phones. Open **Android-to-Android** and choose **Controller** on the first phone and **Game display** on the second. Enable the controller, make it discoverable, then pair from Bluetooth settings on the game phone. Open the controller HUD on the first phone and your game on the second.

The game runs directly on the game phone, with its own display and sound. No PC or Wi-Fi is needed. The controller phone needs **Android 9+ and Bluetooth HID Device support**; the game must support external gamepads. The game phone includes an input tester and a game/app launcher. [Read the two-phone setup guide](docs/ANDROID_TO_ANDROID.md).

![Standalone Android gamepad HUD](docs/images/android-controller.png)

<sub>Shared HUD captured with a simulated native Bluetooth bridge. Physical two-phone pairing and gameplay still need device testing.</sub>

## App updates

Android **Settings → Check for updates now** and Windows **Preferences → App updates** check GitHub for a newer release. Automatic checks are on by default and can be disabled. Updates open an official download; normal installation confirmation is still required, and settings/layouts are preserved.

**Already using PocketPad? Install this release once manually.** Older builds cannot acquire an update checker remotely. An older Android APK connected to an updated PC gets an in-HUD migration notice. After the one-time update, future releases can be detected inside the app. [Get the latest release](https://github.com/SanjayG-xls/PocketPad/releases/latest).

## Fine aim with your phone

The phone starts in **On foot** mode, with L moving your character and R looking around. After entering a GTA V vehicle, tap **On foot** in the toolbar to enable **Driving**. Drag **L up** to accelerate, **left/right** to steer, and **down** to brake/reverse. Pedal pressure and steering increase with drag distance; full throttle remains available while turning. **R** looks around. Releasing L releases the pedals and centers the steering. After leaving the vehicle, tap **Driving** to return to **On foot** movement. Switching is manual; PocketPad cannot detect whether you are in a vehicle. Each new controller session starts on foot.

Open **Gyro settings** on the phone and choose **GTA V aiming**. Switch **Gyro on** in the toolbar, hold **LT / L2**, and move the phone to adjust your aim. Use the right thumb stick for larger turns; it takes priority over gyro.

- Aiming responds to phone rotation speed and settles when you stop moving the phone.
- **Only while holding LT / L2** is enabled by default. Turn it off for continuous camera control.
- Adjust sensitivity from **25–200%**, invert either axis, or tap **Recenter phone**.
- Choose **Driving · tilt steering** to map phone tilt to the left stick instead.
- Gyro starts **off** on fresh installs. The on/off choice and tuning are remembered.

This sends ordinary controller-stick input; it does not require a game to implement native gyro support. Actual GTA V feel, sensor direction and sensitivity still need tuning on your phone.

<details>
<summary><strong>See the phone controller and gyro settings</strong></summary>

![PS5-style phone controller](docs/images/phone-ps5.png)

![Gyro on/off, mode, sensitivity and inversion controls](docs/images/gyro-aim.png)

<sub>Shared controller UI captured with a simulated native bridge during input checks.</sub>

</details>

## Make the HUD yours

Start with Xbox or PS5, drag controls from the library, and move or resize them on the canvas. Customize labels, mappings, dimensions, colors, opacity and joystick deadzones. Save to either custom slot; the factory layouts stay available.

On your phone, **Size** adjusts all controls immediately and remembers that phone's preference. **Layouts** switches presets during play. Export JSON from the PC for more layouts or backups.

<details>
<summary><strong>See the PS5 layout and Windows setup</strong></summary>

![PS5 layout in the native Windows editor](docs/images/desktop-ps5.png)

![PocketPad custom Windows installer](docs/images/windows-setup.png)

</details>

## Connect your way

| Connection | How it works |
| --- | --- |
| **Wi-Fi / PC hotspot** | The main connection method. QR scanning fills in the local pairing link. |
| **USB tethering** | Uses the phone's tethered network adapter and the selected PC IP address. |
| **Bluetooth tethering / PAN** | Uses a Bluetooth network connection when both devices support it. Direct Bluetooth HID/BLE pairing is not implemented. |

Internet is not needed during play. Your devices must be able to reach each other; guest-network isolation or a VPN can prevent pairing. After a PC host restart, scan the current QR again.

## Controller support, explained

**Xbox output** creates an Xbox 360/XInput device. **PlayStation output** creates a DualShock 4 device, including two-finger touchpad input and click. The PS5 HUD describes the screen layout; it does not emulate native DualSense hardware.

Gamepad recognition depends on the game and its Steam Input settings. Adaptive triggers, game-generated rumble, native DualSense features and multiple simultaneous gamepads are not included. Bluetooth PAN is a network transport, rather than direct Bluetooth controller pairing.

The desktop, Android app, installer, input pipeline and shared UI have automated checks. Real phone camera behavior, gyro feel, Bluetooth PAN and gameplay still need physical-device validation; GTA V has not been play-tested here.

## Guides and source

| Guide | Contents |
| --- | --- |
| [User guide](docs/USER_GUIDE.md) | Layout editing, touchpad gestures, connections and troubleshooting. |
| [Windows desktop](desktop/README.md) | Native app, install/update/uninstall and saved data. |
| [Android companion](android/README.md) | APK installation, sensors, permissions and build details. |
| [Build from source](docs/BUILDING.md) | Windows and Android prerequisites, builds and checks. |
| [Release notes](CHANGELOG.md) | Desktop 2.2 / Android 1.3 release details. |
| [Third-party notices](THIRD_PARTY_NOTICES.md) | Runtime, libraries, driver and upstream acknowledgements. |

```text
PocketPad/
├── desktop/       Native C# / WPF application and original brand assets
├── android/       Android Java shell, QR scanner and sensor bridge
├── web/           Shared phone controller UI and factory layouts
├── installer/     Custom Windows setup and uninstaller
├── tools/         Build helpers, packaging and focused checks
├── docs/          Guides and real app screenshots
└── host.py        Local connection engine and virtual gamepad output
```

Build tools, personal presets, Android signing keys and generated binaries are excluded from Git. Ready-to-run downloads live in [Releases](https://github.com/SanjayG-xls/PocketPad/releases).

---

<div align="center">

**PocketPad — made by Sanjay.**

Inspired by the phone-controller workflow at [RojX](https://rojx.io), with original application code and interface assets.

Xbox and PlayStation names and marks belong to their respective owners. PocketPad is an independent project.

</div>
