<img src="omnipad.svg" width="80" alt="OmniPad logo"/>

# OmniPad 0.11.0 alpha

![OmniPad controller design preview](controller.jpg)

Previously named PulsePad. Install OmniPad over the existing app to keep saved layouts. The Android application ID remains unchanged.

Use an Android phone as a customizable multitouch DualShock 4-layout gamepad for native games, PC ports, controller-aware apps and emulators on Mac or Windows. Play over Bluetooth HID (single PlayStation / DualShock 4 layout, no keyboard fallback), Wi-Fi, hotspot or USB tethering. SELECT and START are visible by default. No accessibility access is required.

[OmniPad website](https://taksshinamoorthy.github.io/PS4-Controller/) · [Download the Android APK](https://github.com/TAKSSHINAMOORTHY/PS4-Controller/releases/download/v0.11.0-alpha/OmniPad.apk) · [Release notes](https://github.com/TAKSSHINAMOORTHY/PS4-Controller/releases/tag/v0.11.0-alpha)

| Mode | How it reaches the game | What the computer needs |
|---|---|---|
| Bluetooth HID | Single DualShock 4 / PlayStation layout (Report ID 1) | Bluetooth HID gamepad support |
| Same Wi-Fi | Both devices join one private router | Emulator with DSU button support or optional receiver |
| Phone hotspot | Computer joins the Android phone’s private hotspot | Emulator with DSU button support or optional receiver |
| Wired USB | DSU packets through USB tethering | A working tether network adapter and the same DSU support or receiver |

Start with **Bluetooth for RPCS3, PCSX2 and shadPS4**. Direct DSU input in these emulators is unverified. A DSU client that accepts only motion data cannot use the buttons. For other games, the optional receiver translates the same packets into a virtual gamepad. The Windows backend targets Xbox 360 input. The Mac backend is experimental and failed to create a virtual device in development.

## DualShock 4 Bluetooth layout & auto-mapping

Open **Connect → Bluetooth HID** and choose your paired computer. There is only one Bluetooth controller profile: **DualShock 4 · PlayStation layout** (`DS4 ONLINE`). Keyboard fallback has been removed.

| Control | DualShock 4 HID | SDL mapping | PCSX2 `[Pad1]` |
|---|---|---|---|
| Square (□), Cross (×), Circle (○), Triangle (△) | `b0`, `b1`, `b2`, `b3` | `x`, `a`, `b`, `y` | `FaceWest`, `FaceSouth`, `FaceEast`, `FaceNorth` |
| L1, R1 | `b4`, `b5` | `leftshoulder`, `rightshoulder` | `LeftShoulder`, `RightShoulder` |
| L2, R2 (analog + digital) | `b6`+`Rx (a3)`, `b7`+`Ry (a4)` | `lefttrigger`, `righttrigger` | `+LeftTrigger`, `+RightTrigger` |
| SELECT (Share), START (Options) | `b8`, `b9` | `back`, `start` | `Back`, `Start` |
| L3, R3 | `b10`, `b11` | `leftstick`, `rightstick` | `LeftStick`, `RightStick` |
| HOME (PS) | `b12` | `guide` | `Guide` |
| Left Stick | `X (a0)`, `Y (a1)` | `leftx`, `lefty` | `-/+LeftX`, `-/+LeftY` |
| Right Stick | `Z (a2)`, `Rz (a5)` | `rightx`, `righty` | `-/+RightX`, `-/+RightY` |
| D-Pad | Hat 0 (`h0`) | `dpup`/`right`/`down`/`left` | `DPadUp`/`Right`/`Down`/`Left` |

*(Button `b13` touchpad click is declared in the 14-button DS4 descriptor and held at 0, followed by the 6-bit vendor counter field to match the 9-byte DualShock 4 Report ID 1 format.)*

**Universal zero-install SDL mapping helper (macOS, Linux & Windows — no Python/libraries, no emulator modification):** Android's `BluetoothHidDevice` API does not let apps advertise Sony's Vendor ID / Product ID (`054C:09CC`). Use built-in shell tools to save a universal DualShock 4 SDL mapping strictly inside `~/.omnipad/` (never touching PCSX2, RPCS3, shadPS4, Steam, dotfiles, registry, or any game):

**macOS / Linux (`sh`):**

    mkdir -p "$HOME/.omnipad" && curl -fsSL https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.sh -o "$HOME/.omnipad/omnipad-map.sh" && sh "$HOME/.omnipad/omnipad-map.sh"

**Windows (built-in PowerShell):**

    $d="$HOME\.omnipad"; New-Item -ItemType Directory -Force $d | Out-Null; Invoke-WebRequest "https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.ps1" -OutFile "$d\omnipad-map.ps1" -UseBasicParsing; & "$d\omnipad-map.ps1"

*(If Windows reports that running scripts is disabled, run once with `powershell -ExecutionPolicy Bypass -File "$HOME\.omnipad\omnipad-map.ps1"` — this does not change your system policy.)*

Enter your phone's 32-hex SDL joystick GUID when prompted (or pass it as an argument). Each script saves a `.bak` backup if `gamecontrollerdb.txt` already exists, and writes only inside `.omnipad/`:

- `omnipad-map.sh` / `omnipad-map.ps1` (the helper script itself)
- `gamecontrollerdb.txt` (universal SDL mapping database)
- `env.sh` on macOS/Linux, or `env.ps1` and `env.cmd` on Windows (`SDL_GAMECONTROLLERCONFIG` & `SDL_GAMECONTROLLERCONFIG_FILE` — source/call when launching any SDL-compatible game or emulator)

If the computer still sees an older Bluetooth descriptor after updating, remove the pairing on both devices and pair again.

## Controller design

The controller features a pearl and graphite shell, recessed directional pad, knurled analog sticks, raised keys and illuminated press feedback. Tap Connect to open the control centre. Choose Offline test to check the controls without pairing. Existing saved layouts remain in place. To try the new default positions, open Move buttons, tap the top centre and choose Restore default layout. Saving replaces your previous custom positions.

Render.java generates shaded surfaces at build time from height fields, surface normals and directional light. Skin.java composites the resulting bitmaps with Android hardware acceleration. The preview above is a design render, not a device screenshot.

## Make the phone fit your hands

Tap **CONNECT** before starting a session. If connected, tap the top status to edit controls or choose Disconnect. Settings stay on the phone.

| Menu | How to use it |
|---|---|
| Floating sticks | Enable either half independently. Touch empty space to create a neutral stick at your fingertip, drag to steer and release to centre. Disabled halves keep fixed sticks. |
| Move buttons | Drag any button, stick or D-pad. Tap the top-centre edit menu to tune the selection. |
| Select a group | Tap each control you want in the group. Drag any selected control to move them together. Use Clear selection to start over. |
| Size & sensitivity | Apply a size from 50–175% or a response setting from 50–200% to the selected controls. Apply previews the changes. Choose Save layout to persist them. |
| Sensitivity | Choose one control and adjust its size and response. |
| Create button | Enable Start or Select, drag into position, then use Edit menu → Save layout. |
| Offline test | Try combinations without pairing or sending input. Tap TEST · EXIT to leave. |

The editor reserves the top-centre menu. If OVERLAP appears, move controls apart or reduce their size before saving. Discard changes restores the last save. Restore default layout resets positions, sensitivity and sizes, then Save layout confirms the reset.

**Touch priority:** visible buttons take priority over enlarged touch targets. A stick drag cannot press another button or switch sticks when crossing the centre. Hold the stick and tap a button with another finger. Each stick accepts one finger at a time. The menu stays reserved.

**Sensitivity:** higher stick gain reaches full travel sooner. D-pad gain reduces the distance needed for a direction. Trigger gain changes how quickly downward movement eases off pressure. Digital buttons stay on/off. Their sensitivity adjusts the extra area around the button, from no padding to 30 layout units, without changing its visible size.

## Games, ports and other apps

Select a gamepad input device in the target app. Generic HID works only where the OS and app accept the controller. On Windows, try the optional virtual Xbox receiver for XInput-only games. For a port running through a compatibility layer, check that the layer forwards controllers. Keyboard-only games require matching key bindings. This app does not inject controls into other Android apps on the same phone.

For an SDL port that lists the Bluetooth joystick without a gamepad mapping, use the optional **sdl_mapping.py** helper. Obtain the actual 32-character SDL joystick GUID from the host's joystick diagnostics. Run `python3 sdl_mapping.py YOUR_GUID` and import the printed line using the game's supported SDL mapping mechanism. The helper assumes report-order buttons, hat 0 and axes LX LY RX RY LT RT. If the host reorders axes, pass the observed indices, for example `--axes 0 1 3 4 2 5`. It prints text only and never edits system settings. See [SDL gamepad mappings](https://wiki.libsdl.org/SDL3/SDL_AddGamepadMapping).

## Features

- Hold a stick, trigger and face button together. Each touch stays assigned to its original control until released.
- Use the two independent sticks for movement and camera control. Their dead zones reduce drift and releasing returns them to centre.
- Move around the eight-way directional pad for diagonals. L3 and R3 have dedicated buttons so clicking does not disturb the sticks.
- Tap L2 or R2 for full pressure, then slide down for finer control. A bar shows the current value.
- The phone gives local touch feedback when allowed by Android. There is no game-driven vibration, adaptive resistance, motion sensing or touchpad simulation.
- Choose Disconnect from the top-centre menu. Locking the screen or leaving the app also ends the session. There is no automatic startup.

## Compatibility

Use Android 9 or newer with the Bluetooth HID Device profile. Manufacturers can omit this profile. Both computers receive the same standards-based gamepad report. OmniPad does not guess the OS from the computer name, impersonate Sony hardware or advertise XInput. Games that require XInput or a specific controller may ignore it. RPCS3 and shadPS4 are intended targets. Physical compatibility and latency are unverified.

Use a data-capable USB cable. Wired mode uses networking over USB, not a native USB HID descriptor. If the computer does not expose a tether network interface, choose Wi-Fi or Bluetooth. In particular, do not assume Android USB tethering works on your Mac.

## Bluetooth setup

1. Pair your computer and phone through their normal Bluetooth settings. Confirm the matching code on both. Existing pairings can be reused.
2. Open OmniPad and tap CONNECT → Bluetooth HID → Gamepad for the original gamepad mode. On Android 12 or later allow Nearby devices. Choose the paired computer. Registration begins only after selection.
3. Wait for BT ONLINE before pressing controls. If setup takes over 15 seconds, the app releases the profile. Check Bluetooth and retry. A paired phone alone does not establish a gamepad link.
4. On Windows open joy.cpl and inspect Properties. On Mac check System Settings → Game Controllers if available, then test the emulator's input panel. In RPCS3 try Pads → Player 1 → SDL. In shadPS4 check the controller list. Select the phone or generic gamepad if detected. Assign gamepad controls if necessary. Avoid keyboard handlers.
5. Choose Disconnect from the connection menu. Switching apps or locking stops the session. Returning requires a fresh selection.

## Wi-Fi and wired setup

Choose one connection below. The Android phone hosts the DSU server in every mode. Controller packets travel locally. OmniPad does not turn on sharing or change network settings.

### Same Wi-Fi

Connect both devices to the same private router. Tap **CONNECT → Wi-Fi & hotspot → Same Wi-Fi**. Choose the phone’s Wi-Fi IPv4 address, often on wlan0. Use the phone IP, not the router address. Avoid guest networks with client isolation.

### Android phone hotspot

1. Enable a password-protected hotspot in Android settings. Connect the Mac or Windows PC to that hotspot before opening OmniPad. No external router is needed. The computer may use mobile data for other traffic.
2. Tap **CONNECT → Wi-Fi & hotspot → Phone hotspot**. Match the phone address with the computer’s Wi-Fi gateway. On Windows run `ipconfig` and check Default Gateway under Wi-Fi. On macOS check Router under Wi-Fi details → TCP/IP.
3. If Android hides the hotspot interface, choose **Enter hotspot gateway manually** and type that IPv4 address without a port. Interface names vary across phones. The list uses name hints only. A device that blocks local hotspot traffic may require shared Wi-Fi instead.

### Wired alternative

Enable Android USB tethering with a data cable. Verify the computer has a tether adapter. Tap **CONNECT → USB tethering** and choose the phone USB interface. Disable sharing yourself afterwards.

### Start playing

1. Tap **Start**. In the emulator add the phone IP and UDP port **26760** as a DSU source, or run the optional receiver below. Only one active subscriber is supported.
2. Wait for **DSU ONLINE**. If the phone keeps showing its IP, check the selected address and network isolation. When changing networks, choose Disconnect, then start again with the new address.

**Privacy** — DSU is unencrypted and unauthenticated. The first subscribing private address can receive your gamepad inputs. Use a private link only. Never expose port 26760 to the internet. The app binds to the selected phone address. The subscription expires after five seconds without renewal.

## Optional desktop receiver

Download and extract the source for this release. Run commands from that directory. Replace 192.168.1.25 with the IP shown on your phone. Start OmniPad first. Stop the receiver with Ctrl+C.

### Windows

Use Python 3 and [vgamepad](https://pypi.org/project/vgamepad/). Review its virtual bus driver requirements before installing. A driver installation may require administrator approval. If you prefer no driver changes, use Bluetooth or direct DSU.

    py -m pip install vgamepad
    py receiver.py 192.168.1.25

Check joy.cpl for the virtual Xbox controller, then select it in the emulator. Cross/Circle/Square/Triangle correspond to A/B/X/Y. Optional Select and Start map to Back and Start.

### macOS

The experimental IOKit backend requires Xcode command line tools and permission to create virtual HID devices. Compilation succeeded but virtual HID creation was refused on the test Mac. Prefer direct Bluetooth or emulator-native DSU. Do not disable system protections.

    clang -dynamiclib mac.c -framework IOKit -framework CoreFoundation -o pad.dylib
    python3 receiver.py 192.168.1.25

The receiver requests fresh input every second and releases controls after about 250 ms without valid packets. The phone targets one state sample every 8 ms while subscribed. This is a scheduling target, not measured latency. Packet loss or taps shorter than a sampling interval can lose input.

## Normal phone use

Launch is idle. OmniPad never turns Bluetooth on or off, changes the phone name, unpairs devices, starts at boot, runs a background service or changes tethering settings. The Android Internet permission enables local UDP networking. There is no cloud service. Pairing and permission grants remain in Android unless you remove them. Display orientation and screen wake requests are scoped to the activity.

Android temporarily disables its HID Host service during HID Device registration, including setup. Bluetooth input accessories connected to the phone can be interrupted and may need reconnection afterwards. See [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice#registerApp(android.bluetooth.BluetoothHidDeviceAppSdpSettings,android.bluetooth.BluetoothHidDeviceAppQosSettings,android.bluetooth.BluetoothHidDeviceAppQosSettings,java.util.concurrent.Executor,android.bluetooth.BluetoothHidDevice.Callback)).

When the activity pauses, OmniPad clears touch state, attempts a neutral report, disconnects the gamepad profile and unregisters. Interrupted links may prevent delivery of the last report. Android controls final cleanup if the process dies.

## Controls and protocol

- Cross, Circle, Square, Triangle, L1, R1, SELECT, START, L3, R3 and HOME occupy button bits 0 through 10 (`b0`–`b10`) in Standard HID mode, with 5 constant padding bits. Both SELECT and START are visible by default.
- The D-pad uses eight directions and a neutral hat value of 8. Both sticks have radial dead zones of 8% and centre at 128.
- Tap L2/R2 for full travel. Slide downward to progressively reduce pressure. Each finger owns one control until lifted.
- Local touch haptics follow system preferences. Game rumble, mechanical resistance, motion and touchpad gestures are absent.
- DualShock 4 Report ID 1 carries 9 bytes (72 bits): `X (LX), Y (LY), Z (RX), Rz (RY)`, 4-bit Hat 0 (`0..7`, null `8`), 14 buttons (`b0`–`b13`: Square, Cross, Circle, Triangle, L1, R1, L2 digital, R2 digital, SELECT, START, L3, R3, HOME/PS, Touchpad reserved), 6-bit vendor counter, then `Rx (L2 analog)` and `Ry (R2 analog)`. Changed reports are sent immediately without a polling timer. Actual delay depends on the touchscreen, radio, OS and emulator.

## Source guide

| File | Purpose |
|---|---|
| Pad.java | Android UI, single DS4 Bluetooth HID lifecycle, bindings/SDL dialogs and touch ownership |
| BluetoothLayout.java and BluetoothLayoutTest.java | Exact 9-byte DualShock 4 Report ID 1 HID descriptor and encoder |
| Bindings.java and BindingsTest.java | Canonical 16-control DualShock 4 binding table, SDL & PCSX2 `[Pad1]` export |
| LinkChoice.java and LinkChoiceTest.java | Network interface ordering and private IPv4 validation |
| Layout.java and LayoutTest.java | Touch routing, sensitivity, group movement, bounds and collision tests |
| sdl_mapping.py | DualShock 4 `game_controller_db.txt` and PCSX2 `[Pad1]` binding generator |
| Report.java | Internal controller state and monotonic HID descriptor |
| Dsu.java | [DSU protocol](https://v1993.github.io/cemuhook-protocol/) v1001 server, checksums, subscription and state encoding |
| receiver.py and mac.c | Optional host translation and experimental macOS backend |
| ReportTest.java, DsuTest.java and test.sh | Descriptor/binding/input tests and Java-to-Python protocol checks |
| AndroidManifest.xml, build.sh and publish.sh | Permissions, packaging, signing and prerelease tooling |

## Build and validation

Run `bash test.sh` with Python 3 and a JDK. Tests cover neutral state, dead zones, DS4 HID descriptor bit length and thresholds, 18,432 DS4 report combinations, SELECT/START default visibility, all 16 real-controller bindings (`b0`–`b12`), rejected bad checksums, `sdl_mapping.py` / `game_controller_db.txt` generation, and all 2,048 DSU round trips. They do not verify live network transport, drivers or emulator recognition.

Use JDK 17, Android platform 35, build-tools 35.0.0, OpenSSL and zip. Set ANDROID_HOME if necessary. Run bash build.sh from this directory. The script signs OmniPad.apk and verifies it. Preserve the parent directory's pulse.p12 and .pulse-sign privately for updates. Never publish them.

Before stable release test Mac and Windows separately. Verify idle launch, permission denial, canceled selection, timeout, two sticks plus buttons, trigger ranges, switching apps while holding a button, screen lock, Bluetooth loss and reconnection. Check normal phone accessories afterwards. Measure end-to-end latency with high-speed video of touch and host response across repeated trials.


## Website

The project website uses Next.js and Three.js. Edit site.jsx for copy, setup steps and links, phone.jsx for the 3D handset, and site.css for responsive styling. The on-screen controller is a rendered preview. It does not pair with a computer.

Use Node.js 22 or newer. Run `npm install` then `npm run build`. site-build.mjs exports a static page and embeds styles in index.html and defers omnipad-web.js. Commit both generated files alongside changes to the source. GitHub Pages serves the root of main. Keep .nojekyll in place.
