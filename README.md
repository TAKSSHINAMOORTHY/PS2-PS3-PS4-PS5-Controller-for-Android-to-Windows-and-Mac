# PulsePad 0.2.0 alpha

PulsePad is a single Android app that turns a phone into a Bluetooth gamepad for a paired Mac or Windows PC. The computer uses its built-in Bluetooth HID support. No desktop app, custom driver, keyboard shortcuts, USB debugging or account is required.

## Compatibility and limits

Use Android 9 or newer with the Bluetooth HID Device profile. Manufacturers can omit this profile. Both computers receive the same standards-based gamepad report. PulsePad does not guess the OS from the computer name, impersonate Sony hardware or advertise XInput. Games that require XInput or a specific controller may ignore it. RPCS3 and shadPS4 are intended targets. Physical compatibility and latency are unverified.

This version uses Bluetooth only. A Wi-Fi packet needs software on the computer to turn it into an input device. Stock Android apps cannot generally expose a custom wired USB HID gadget. You can charge over USB while playing through Bluetooth.

## First connection

1. Pair your computer and phone through their normal Bluetooth settings. Confirm the matching code on both. Existing pairings can be reused.
2. Open PulsePad and tap CONNECT. On Android 12 or later allow Nearby devices. Choose the paired computer. Registration begins only after selection.
3. Wait for BT ONLINE before pressing controls. If setup takes over 15 seconds, the app releases the profile. Check Bluetooth and retry. A paired phone alone does not establish a gamepad link.
4. On Windows open joy.cpl and inspect Properties. On Mac check System Settings → Game Controllers if available, then test the emulator's input panel. In RPCS3 try Pads → Player 1 → SDL. In shadPS4 check the controller list. Select the phone or generic gamepad if detected. Assign gamepad controls if necessary. Avoid keyboard handlers.
5. Tap the connection status to disconnect. Switching apps or locking stops the session. Returning requires a fresh selection.

## Normal phone use

Launch is idle. PulsePad never turns Bluetooth on or off, changes the phone name, unpairs devices, starts at boot, runs a background service or requests internet access. Pairing and permission grants remain in Android unless you remove them. Display orientation and screen wake requests are scoped to the activity.

Android temporarily disables its HID Host service during HID Device registration, including setup. Bluetooth input accessories connected to the phone can be interrupted and may need reconnection afterwards. See [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice#registerApp(android.bluetooth.BluetoothHidDeviceAppSdpSettings,android.bluetooth.BluetoothHidDeviceAppQosSettings,android.bluetooth.BluetoothHidDeviceAppQosSettings,java.util.concurrent.Executor,android.bluetooth.BluetoothHidDevice.Callback)).

When the activity pauses or loses focus, PulsePad clears touch state, attempts a neutral report, disconnects the gamepad profile and unregisters. Interrupted links may prevent delivery of the last report. Android controls final cleanup if the process dies.

## Controls and protocol

- Cross, Circle, Square, Triangle, L1, R1, Share, Options, L3, R3 and Home occupy button bits 0 through 10. Home is a gamepad button.
- The D-pad uses eight directions and a neutral hat value of 8. Both sticks have radial dead zones of 8% and centre at 128.
- Tap L2/R2 for full travel. Slide downward to progressively reduce pressure. Each finger owns one control until lifted.
- Local touch haptics follow system preferences. Game rumble, mechanical resistance, motion and touchpad gestures are absent.
- Report ID 1 carries two button bytes, one hat byte, then X, Y, Rx, Ry, Z and Rz. Changed reports are sent immediately without a polling timer. Actual delay depends on the touchscreen, radio, OS and emulator.

## Build and validation

Use JDK 17, Android platform 35, build-tools 35.0.0, OpenSSL and zip. Set ANDROID_HOME if necessary. Run bash build.sh from this directory. The script signs PulsePad.apk and verifies it. Preserve the parent directory's pulse.p12 and .pulse-sign privately for updates. Never publish them.

Before stable release test Mac and Windows separately. Verify idle launch, permission denial, canceled selection, timeout, two sticks plus buttons, trigger ranges, switching apps while holding a button, screen lock, Bluetooth loss and reconnection. Check normal phone accessories afterwards. Measure end-to-end latency with high-speed video of touch and host response across repeated trials.
