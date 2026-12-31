<img src="omnipad.svg" width="80" alt="OmniPad logo">

# OmniPad · Android Bluetooth controller for Windows and Mac

Use your Android phone as a wireless Bluetooth HID gamepad for compatible games, ports and emulators on Mac and Windows. OmniPad sends joystick reports directly from the phone. It needs no internet permission, account, desktop receiver or keyboard bindings.

[Download OmniPad.apk](https://github.com/TAKSSHINAMOORTHY/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/releases/download/v0.13.2/OmniPad.apk) · [Website and setup guide](https://taksshinamoorthy.github.io/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/) · [Release notes](https://github.com/TAKSSHINAMOORTHY/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/releases/tag/v0.13.2)

![OmniPad landscape gamepad with dual analog sticks, triggers and D-pad](controller.jpg)

## PS2, PS3, PS4 and PS5 game compatibility

Use one Android touchscreen layout across compatible Windows and Mac games. OmniPad is a generic Bluetooth HID gamepad. Compatibility depends on the computer game or emulator.

| Games | How to use OmniPad | Verification status |
| --- | --- | --- |
| PS2 · PCSX2 | Map the phone to Controller Port 1 and save the profile. | **Verified on Mac** with God of War I and an iQOO 11. Windows verification pending. |
| PS3 · RPCS3 | Select the phone for Player 1 if listed. Motion input is unavailable. | Unverified |
| PS4 · shadPS4 | Check for a generic gamepad in controller settings. | Unverified |
| PS5 titles released on PC | Check the PC version for generic controller support. DualSense-specific features are unavailable. | Unverified |

## Bluetooth setup

**Android to Windows** — Open Bluetooth settings on the PC, select Add device and pair the phone. Games that require XInput may ignore a generic HID controller.

**Android to Mac** — Open System Settings → Bluetooth and pair the phone. If an emulator needs manual mapping, select the phone as the gamepad and save the profile.


OmniPad gives you a PS4-style touchscreen layout for PC and Mac. It sends standard joystick input to your computer. It does not connect to PlayStation consoles or control games running on the phone.

1. Install the signed APK on Android 9 or later. Install over an earlier OmniPad build signed with the same key to retain layouts. Your phone must support the Bluetooth HID Device profile.
2. Pair the computer in Android Bluetooth settings. Confirm the pairing code on both devices.
3. Open OmniPad, tap **CONNECT → Bluetooth HID**, allow Nearby devices if prompted, and select the paired computer. Wait for **BT ONLINE**.
4. Keep the phone unlocked with OmniPad in front. Start the game and select the phone as a gamepad. Save the controller bindings in your game. Some games only scan at launch.
5. Tap **BT ONLINE**, lock the phone or leave OmniPad to stop sending input. Bluetooth peripherals connected to the phone may pause during play.

## PCSX2 binding guide

Pair the phone first. Choose **Connect → Auto Mapping** and select the computer. This selects a DualShock 4-style HID layout. The device may still appear under your phone name. If the computer keeps the old layout, remove only that pairing and pair the phone again.

1. Enable SDL input in PCSX2 and open **Controller Port 1 → DualShock 2 → Bindings**.
2. Select the Cross field, then tap **Send** in OmniPad. Select the next matching PCSX2 field before each Send. Use Previous or Next to retry or skip an input.
3. Tap **Finish & play** and save the profile in PCSX2. Keep OmniPad in front. Use **Standard mapping** to return to generic mode.

**Send All** tests 25 inputs with a short release between each. Run it with games closed. If PCSX2 reports “No generic bindings”, use individual fields or the profile below. Android cannot install an SDL mapping over Bluetooth.

### Optional PCSX2 profile for macOS

Download [OmniPad.ini](OmniPad.ini) and quit PCSX2. Back up any file of the same name before copying it into `~/Library/Application Support/PCSX2/inputprofiles/`. Reopen PCSX2 and select OmniPad under Game Properties → Summary → Input Profile. The profile assumes SDL-0 and the iQOO 11 axis order. Other phones may require manual binding.

| Phone | PCSX2 2.8.2 display |
| --- | --- |
| Square, Cross, Circle, Triangle | Buttons 1–4 |
| L1, R1, L2, R2 | Buttons 5–8 |
| Share, Options, L3, R3 | Buttons 9–12 |
| Home | Button 13, PS2 Analog mode |
| D-pad | Hat 1 |
| Left stick X/Y | Axes 1 and 2 |
| Right stick X/Y | Axes 3 and 6 |

The profile uses digital trigger buttons. PCSX2 displays numbers starting at 1 while its saved file uses indices starting at 0. All 25 inputs returned to neutral during the Mac test. The profile was saved and checked in 2.8.2. The earlier gameplay check used 2.2.0.

## Controls

- Use both analog sticks, an eight-way D-pad, four face buttons, L1/R1, L3/R3, Share, Options and Home together. Press L2 or R2 for full input and slide down to reduce it.
- In **Floating sticks**, enable either screen half independently. Start on empty space to steer. Buttons take priority and a second finger can press one while you move.
- Open **Layout & sensitivity** to drag individual controls or a group. Use the top-centre edit menu to adjust size and sensitivity, then save the layout locally.
- **Offline test** lets you check touches and local haptic feedback. The controller does not provide game-driven rumble or adaptive trigger resistance.

## Compatibility and Mac launchers

God of War I gameplay was verified on an iQOO 11 with PCSX2 2.2.0 on macOS over Bluetooth. SpartanPort’s SDL3 library detected Cross. Other devices, game versions and Windows configurations may differ. Games requiring XInput or a specific branded controller may not accept generic HID.

The optional Mac helpers assume an existing /Applications/God of War I.app bundle with one versioned PCSX2 app. They are unnecessary for normal Bluetooth play.

- `bash Start-God-of-War.command` opens the installed ISO directly with the bundled emulator. It skips the wrapper that may overwrite settings.
- `bash Repair-God-of-War.command` is only for the matching legacy wrapper that reports “PCSX2 app missing” after upgrading to 2.8.2. It checks the original script checksum, backs it up under build/backups, then replaces the launch script inside the app. Use Start instead if you prefer to leave the app bundle unchanged.
- `bash Check-Bluetooth.command` uses x86_64 Python 3. On SDL3 it monitors an iQOO 11 in the 14-button layout for four minutes. On older SDL2 bundles it walks through calibration. The legacy Play-God-of-War command uses a temporary Port 1 profile on SDL2 and the direct launcher on SDL3.
- `bash Play-SpartanPort.command` uses the SDL3 library in /Applications/SpartanPort.app. Connect only OmniPad and press Cross when prompted.

These scripts use your existing installations. Games, system firmware and emulators are not included.

## Build and test

Use a JDK, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME if your SDK is outside the default Mac location. Run `bash test.sh` with Python 3 and Java installed, then `bash build.sh`. The build signs OmniPad.apk with the local keystore in the parent directory. Keep the signing files private. A new key cannot update the published APK in place.

For the Next.js and Three.js site, run `npm install` and `npm run build`. GitHub Pages serves index.html and omnipad-web.js from the repository root.
