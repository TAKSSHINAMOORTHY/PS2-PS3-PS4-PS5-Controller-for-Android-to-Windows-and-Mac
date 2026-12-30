# PulsePad 0.3.0 alpha

Use an Android phone as a multitouch gamepad on a Mac or Windows PC. Play over Bluetooth, Wi-Fi or a USB data cable. All modes transmit controller inputs. PulsePad never types keystrokes or asks for accessibility access.

[Download the Android APK](https://github.com/TAKSSHINAMOORTHY/PS4-Controller/releases/download/v0.3.0-alpha/PulsePad.apk) · [Release notes](https://github.com/TAKSSHINAMOORTHY/PS4-Controller/releases/tag/v0.3.0-alpha)

| Mode | How it reaches the game | What the computer needs |
|---|---|---|
| Bluetooth HID | Generic gamepad recognized by the OS | Bluetooth HID support |
| Wi-Fi | DSU packets over a private LAN | Emulator with DSU button support or optional receiver |
| Wired USB | DSU packets through USB tethering | A working tether network adapter and the same DSU support or receiver |

Start with **Bluetooth for RPCS3 and shadPS4**. Direct DSU input in these emulators is unverified. A DSU client that accepts only motion data cannot use the buttons. For other games, the optional receiver translates the same packets into a virtual gamepad. The Windows backend targets Xbox 360 input. The Mac backend is experimental and failed to create a virtual device in development.

## Features

- Hold a stick, trigger and face button together. Each touch stays assigned to its original control until released.
- Use the two independent sticks for movement and camera control. Their dead zones reduce drift and releasing returns them to centre.
- Move around the eight-way directional pad for diagonals. L3 and R3 have dedicated buttons so clicking does not disturb the sticks.
- Tap L2 or R2 for full pressure, then slide down for finer control. A bar shows the current value.
- The phone gives local touch feedback when allowed by Android. There is no game-driven vibration, adaptive resistance, motion sensing or touchpad simulation.
- Tap the top-centre status to stop. Locking the screen or leaving the app also ends the session. There is no automatic startup.

## Compatibility

Use Android 9 or newer with the Bluetooth HID Device profile. Manufacturers can omit this profile. Both computers receive the same standards-based gamepad report. PulsePad does not guess the OS from the computer name, impersonate Sony hardware or advertise XInput. Games that require XInput or a specific controller may ignore it. RPCS3 and shadPS4 are intended targets. Physical compatibility and latency are unverified.

Use a data-capable USB cable. Wired mode uses networking over USB, not a native USB HID descriptor. If the computer does not expose a tether network interface, choose Wi-Fi or Bluetooth. In particular, do not assume Android USB tethering works on your Mac.

## Bluetooth setup

1. Pair your computer and phone through their normal Bluetooth settings. Confirm the matching code on both. Existing pairings can be reused.
2. Open PulsePad and tap CONNECT → Bluetooth HID. On Android 12 or later allow Nearby devices. Choose the paired computer. Registration begins only after selection.
3. Wait for BT ONLINE before pressing controls. If setup takes over 15 seconds, the app releases the profile. Check Bluetooth and retry. A paired phone alone does not establish a gamepad link.
4. On Windows open joy.cpl and inspect Properties. On Mac check System Settings → Game Controllers if available, then test the emulator's input panel. In RPCS3 try Pads → Player 1 → SDL. In shadPS4 check the controller list. Select the phone or generic gamepad if detected. Assign gamepad controls if necessary. Avoid keyboard handlers.
5. Tap the connection status to disconnect. Switching apps or locking stops the session. Returning requires a fresh selection.

## Wi-Fi and wired setup

1. **Wi-Fi** — put both devices on the same trusted private network. Avoid guest networks that block communication between devices.
2. **USB alternative** — plug in a data cable and enable USB tethering manually in Android settings. Verify a new network adapter appears on the computer. Tethering can share mobile data. Disable it manually when finished.
3. In PulsePad tap CONNECT and select Wi-Fi or USB tethering. Both display private IPv4 addresses. Choose the phone interface matching your connection, often wlan0 for Wi-Fi or rndis0/usb0 for tethering. Interface names vary. Choosing Wi-Fi while a cable is attached still routes over Wi-Fi.
4. Tap Start. In a compatible emulator add a DSU/Cemuhook input source using the displayed **phone IPv4** and UDP port **26760**. Select slot 0 (first pad). Alternatively run the receiver below. Only one active subscriber is supported.
5. Wait for DSU ONLINE. Test the sticks and buttons in the emulator. If the IP remains on screen, check the interface, UDP access and whether another client has subscribed. Stop and restart to change clients.

**Privacy** — DSU is unencrypted and unauthenticated. The first subscribing private address can receive your gamepad inputs. Use a private link only. Never expose port 26760 to the internet. The app binds to the selected phone address. The subscription expires after five seconds without renewal.

## Optional desktop receiver

Download and extract the source for this release. Run commands from that directory. Replace 192.168.1.25 with the IP shown on your phone. Start PulsePad first. Stop the receiver with Ctrl+C.

### Windows

Use Python 3 and [vgamepad](https://pypi.org/project/vgamepad/). Review its virtual bus driver requirements before installing. A driver installation may require administrator approval. If you prefer no driver changes, use Bluetooth or direct DSU.

    py -m pip install vgamepad
    py receiver.py 192.168.1.25

Check joy.cpl for the virtual Xbox controller, then select it in the emulator. Cross/Circle/Square/Triangle correspond to A/B/X/Y. Share and Options map to Back and Start.

### macOS

The experimental IOKit backend requires Xcode command line tools and permission to create virtual HID devices. Compilation succeeded but virtual HID creation was refused on the test Mac. Prefer direct Bluetooth or emulator-native DSU. Do not disable system protections.

    clang -dynamiclib mac.c -framework IOKit -framework CoreFoundation -o pad.dylib
    python3 receiver.py 192.168.1.25

The receiver requests fresh input every second and releases controls after about 250 ms without valid packets. The phone targets one state sample every 8 ms while subscribed. This is a scheduling target, not measured latency. Packet loss or taps shorter than a sampling interval can lose input.

## Normal phone use

Launch is idle. PulsePad never turns Bluetooth on or off, changes the phone name, unpairs devices, starts at boot, runs a background service or changes tethering settings. The Android Internet permission enables local UDP networking. There is no cloud service. Pairing and permission grants remain in Android unless you remove them. Display orientation and screen wake requests are scoped to the activity.

Android temporarily disables its HID Host service during HID Device registration, including setup. Bluetooth input accessories connected to the phone can be interrupted and may need reconnection afterwards. See [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice#registerApp(android.bluetooth.BluetoothHidDeviceAppSdpSettings,android.bluetooth.BluetoothHidDeviceAppQosSettings,android.bluetooth.BluetoothHidDeviceAppQosSettings,java.util.concurrent.Executor,android.bluetooth.BluetoothHidDevice.Callback)).

When the activity pauses or loses focus, PulsePad clears touch state, attempts a neutral report, disconnects the gamepad profile and unregisters. Interrupted links may prevent delivery of the last report. Android controls final cleanup if the process dies.

## Controls and protocol

- Cross, Circle, Square, Triangle, L1, R1, Share, Options, L3, R3 and Home occupy button bits 0 through 10. Home is a gamepad button.
- The D-pad uses eight directions and a neutral hat value of 8. Both sticks have radial dead zones of 8% and centre at 128.
- Tap L2/R2 for full travel. Slide downward to progressively reduce pressure. Each finger owns one control until lifted.
- Local touch haptics follow system preferences. Game rumble, mechanical resistance, motion and touchpad gestures are absent.
- Report ID 1 carries two button bytes, one hat byte, then X, Y, Rx, Ry, Z and Rz. Changed reports are sent immediately without a polling timer. Actual delay depends on the touchscreen, radio, OS and emulator.

## Source guide

| File | Purpose |
|---|---|
| Pad.java | Android UI, connection selection, touch ownership and Bluetooth lifecycle |
| Report.java | HID descriptor and input encoding |
| Dsu.java | [DSU protocol](https://v1993.github.io/cemuhook-protocol/) v1001 server, checksums, subscription and state encoding |
| receiver.py and mac.c | Optional host translation and experimental macOS backend |
| ReportTest.java, DsuTest.java and test.sh | Input tests and Java-to-Python protocol checks |
| AndroidManifest.xml, build.sh and publish.sh | Permissions, packaging, signing and prerelease tooling |

## Build and validation

Run `bash test.sh` with Python 3 and a JDK. Tests cover neutral state, dead zones, rejected bad checksums and all 2,048 digital button combinations across varied hats and triggers. They do not verify live network transport, drivers or emulator recognition.

Use JDK 17, Android platform 35, build-tools 35.0.0, OpenSSL and zip. Set ANDROID_HOME if necessary. Run bash build.sh from this directory. The script signs PulsePad.apk and verifies it. Preserve the parent directory's pulse.p12 and .pulse-sign privately for updates. Never publish them.

Before stable release test Mac and Windows separately. Verify idle launch, permission denial, canceled selection, timeout, two sticks plus buttons, trigger ranges, switching apps while holding a button, screen lock, Bluetooth loss and reconnection. Check normal phone accessories afterwards. Measure end-to-end latency with high-speed video of touch and host response across repeated trials.
