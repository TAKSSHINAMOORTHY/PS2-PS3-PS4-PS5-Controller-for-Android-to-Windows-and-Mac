<img src="omnipad.svg" width="80" alt="OmniPad logo">

# OmniPad · Android Bluetooth controller for Windows and Mac

Use your Android phone as a wireless Bluetooth HID gamepad for compatible games, ports and emulators on Mac and Windows. OmniPad sends joystick reports directly from the phone. It needs no internet permission, account, desktop receiver or keyboard bindings.

[Download OmniPad.apk](https://github.com/TAKSSHINAMOORTHY/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/releases/download/v0.12.0/OmniPad.apk) · [Website and setup guide](https://taksshinamoorthy.github.io/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/) · [Release notes](https://github.com/TAKSSHINAMOORTHY/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/releases/tag/v0.12.0)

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

## Controls

- Use both analog sticks, an eight-way D-pad, four face buttons, L1/R1, L3/R3, Share, Options and Home together. Press L2 or R2 for full input and slide down to reduce it.
- In **Floating sticks**, enable either screen half independently. Start on empty space to steer. Buttons take priority and a second finger can press one while you move.
- Open **Layout & sensitivity** to drag individual controls or a group. Use the top-centre edit menu to adjust size and sensitivity, then save the layout locally.
- **Offline test** lets you check touches and local haptic feedback. The controller does not provide game-driven rumble or adaptive trigger resistance.

## Compatibility and Mac launchers

God of War I gameplay was verified on an iQOO 11 with PCSX2 2.2.0 on macOS over Bluetooth. SpartanPort’s SDL3 library detected Cross. Other devices, game versions and Windows configurations may differ. Games requiring XInput or a specific branded controller may not accept generic HID.

For games with built-in joystick support, pair directly and configure the game. For SDL games, use **sdl_mapping.py** with the actual joystick GUID and axis order. Our Mac reported LX, LY, RX, RY, L2 and R2 at indices 0, 1, 3, 4, 2 and 5.

Optional scripts for these Mac installations require Python 3 with x86_64 support. Extract the source archive and run these commands from its folder. Connect only OmniPad and keep the terminal open.

- Run `bash Check-Bluetooth.command` once and follow the prompts to save your mapping. This uses the SDL library bundled in /Applications/God of War I.app.
- Quit PCSX2, then run `bash Play-God-of-War.command`. Press and release Cross to start. The launcher temporarily loads a gamepad-only Pad 1 profile and restores your settings on normal exit. If interrupted, check build/Pad1.before.
- For the iQOO 11, close SpartanPort and run `bash Play-SpartanPort.command` with /Applications/SpartanPort.app installed. Press Cross to launch with the SDL3 mapping.

These scripts use your existing installations. Games, system firmware and emulators are not included.

## Build and test

Use a JDK, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME if your SDK is outside the default Mac location. Run `bash test.sh` with Python 3 and Java installed, then `bash build.sh`. The build signs OmniPad.apk with the local keystore in the parent directory. Keep the signing files private. A new key cannot update the published APK in place.

For the Next.js and Three.js site, run `npm install` and `npm run build`. GitHub Pages serves index.html and omnipad-web.js from the repository root.
