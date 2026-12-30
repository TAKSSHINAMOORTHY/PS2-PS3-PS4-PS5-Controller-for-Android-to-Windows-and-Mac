#!/usr/bin/env python3
"""Configure PCSX2 Automatic Mapping for OmniPad's DualShock 4 Bluetooth layout.

Hosted at: https://taksshinamoorthy.github.io/PS4-Controller/omnipad-pcsx2.py
Usage:
  curl -fsSL https://taksshinamoorthy.github.io/PS4-Controller/omnipad-pcsx2.py -o /tmp/omnipad-pcsx2.py && python3 /tmp/omnipad-pcsx2.py
  python3 omnipad-pcsx2.py YOUR_32_HEX_GUID
  python3 omnipad-pcsx2.py --list
"""
import argparse
import ctypes
import ctypes.util
import glob
import pathlib
import re
import shutil
import sys

# Matches OmniPad v0.11.0-alpha DualShock 4 Report ID 0x01 layout:
# b0=Square(x), b1=Cross(a), b2=Circle(b), b3=Triangle(y), b4=L1, b5=R1,
# b6=L2(dig), b7=R2(dig), b8=SELECT/Share(back), b9=START/Options(start),
# b10=L3, b11=R3, b12=HOME/PS(guide), b13=Touchpad(unused).
# Axes: X(a0)=LX, Y(a1)=LY, Z(a2)=RX, Rx(a3)=LT, Ry(a4)=RT, Rz(a5)=RY.
DS4_BUTTONS = {
    'x': 0, 'a': 1, 'b': 2, 'y': 3,
    'leftshoulder': 4, 'rightshoulder': 5,
    'back': 8, 'start': 9,
    'leftstick': 10, 'rightstick': 11, 'guide': 12,
}
BUTTON_ORDER = 'a b x y leftshoulder rightshoulder back start leftstick rightstick guide'.split()
AXES = 'leftx lefty rightx righty lefttrigger righttrigger'.split()
DS4_AXES = [0, 1, 2, 5, 3, 4]

PCSX2_PAD_LINES = [
    '[Pad1]',
    'Type = DualShock2',
    'Up = SDL-0/DPadUp',
    'Right = SDL-0/DPadRight',
    'Down = SDL-0/DPadDown',
    'Left = SDL-0/DPadLeft',
    'Triangle = SDL-0/FaceNorth',
    'Circle = SDL-0/FaceEast',
    'Cross = SDL-0/FaceSouth',
    'Square = SDL-0/FaceWest',
    'Select = SDL-0/Back',
    'Start = SDL-0/Start',
    'L1 = SDL-0/LeftShoulder',
    'L2 = SDL-0/+LeftTrigger',
    'R1 = SDL-0/RightShoulder',
    'R2 = SDL-0/+RightTrigger',
    'L3 = SDL-0/LeftStick',
    'R3 = SDL-0/RightStick',
    'LUp = SDL-0/-LeftY',
    'LRight = SDL-0/+LeftX',
    'LDown = SDL-0/+LeftY',
    'LLeft = SDL-0/-LeftX',
    'RUp = SDL-0/-RightY',
    'RRight = SDL-0/+RightX',
    'RDown = SDL-0/+RightY',
    'RLeft = SDL-0/-RightX',
    'Analog = SDL-0/Guide',
]


class _SDLGuid(ctypes.Structure):
    _fields_ = [('data', ctypes.c_ubyte * 16)]


def default_platform():
    if sys.platform == 'darwin':
        return 'Mac OS X'
    if sys.platform == 'win32':
        return 'Windows'
    return 'Linux'


def default_db_path():
    home = pathlib.Path.home()
    if sys.platform == 'darwin':
        return home / 'Library' / 'Application Support' / 'PCSX2' / 'game_controller_db.txt'
    if sys.platform == 'win32':
        return home / 'Documents' / 'PCSX2' / 'game_controller_db.txt'
    return home / '.config' / 'PCSX2' / 'game_controller_db.txt'


def build_mapping(guid, platform=None, name='OmniPad DS4', axes=None):
    clean = guid.strip().lower()
    if not re.fullmatch(r'[0-9a-f]{32}', clean):
        raise ValueError('Expected a 32-character hexadecimal SDL joystick GUID')
    if axes is None:
        axes = DS4_AXES
    if len(axes) != 6 or len(set(axes)) != 6 or min(axes) < 0:
        raise ValueError('Supply six distinct non-negative axis indices')
    parts = [clean, name]
    parts.extend(f'{btn}:b{DS4_BUTTONS[btn]}' for btn in BUTTON_ORDER)
    parts.extend(f'{axis}:a{i}' for axis, i in zip(AXES, axes))
    parts.extend(f'dp{d}:h0.{m}' for d, m in zip(('up', 'right', 'down', 'left'), (1, 2, 4, 8)))
    plat = platform or default_platform()
    if plat:
        parts.append(f'platform:{plat}')
    return ','.join(parts) + ','


def install_mapping(db_path, line, dry_run=False):
    path = pathlib.Path(db_path).expanduser()
    guid = line.split(',', 1)[0].lower()
    existing = path.read_text(encoding='utf-8').splitlines() if path.exists() else []
    kept = [row for row in existing if not row.lower().startswith(guid + ',')]
    kept.append(line)
    if dry_run:
        return path, None
    backup = None
    if path.exists():
        backup = path.with_suffix(path.suffix + '.bak')
        if not backup.exists():
            shutil.copy2(path, backup)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text('\n'.join(kept) + '\n', encoding='utf-8')
    return path, backup


def _candidate_sdl_libs():
    patterns = []
    if sys.platform == 'darwin':
        patterns.extend([
            '/Applications/*PCSX2*.app/Contents/Frameworks/*SDL*.dylib',
            '/Applications/*PCSX2*.app/Contents/Frameworks/SDL*.framework/SDL*',
            str(pathlib.Path.home() / 'Applications' / '*PCSX2*.app' / 'Contents' / 'Frameworks' / '*SDL*.dylib'),
            '/opt/homebrew/lib/libSDL3*.dylib',
            '/opt/homebrew/lib/libSDL2*.dylib',
            '/usr/local/lib/libSDL3*.dylib',
            '/usr/local/lib/libSDL2*.dylib',
        ])
    found = []
    for pat in patterns:
        for hit in sorted(glob.glob(pat)):
            if hit not in found and pathlib.Path(hit).is_file():
                found.append(hit)
    for name in ('SDL3', 'SDL2'):
        hit = ctypes.util.find_library(name)
        if hit and hit not in found:
            found.append(hit)
    return found


def detect_joysticks():
    """Return list of (name, guid) detected via local SDL3 or SDL2 shared library."""
    sdl_init_joystick = 0x00000200
    for lib_path in _candidate_sdl_libs():
        try:
            lib = ctypes.CDLL(lib_path)
            is_sdl3 = hasattr(lib, 'SDL_GetJoysticks') and hasattr(lib, 'SDL_GUIDToString')
            is_sdl2 = hasattr(lib, 'SDL_NumJoysticks') and hasattr(lib, 'SDL_JoystickGetGUIDString')
            if not (is_sdl3 or is_sdl2):
                continue
            lib.SDL_Init.argtypes = [ctypes.c_uint32]
            lib.SDL_Init.restype = ctypes.c_bool if is_sdl3 else ctypes.c_int
            ok = lib.SDL_Init(sdl_init_joystick)
            if (is_sdl3 and not ok) or (not is_sdl3 and ok != 0):
                continue
            try:
                devices = []
                buf = ctypes.create_string_buffer(64)
                if is_sdl3:
                    lib.SDL_GetJoysticks.argtypes = [ctypes.POINTER(ctypes.c_int)]
                    lib.SDL_GetJoysticks.restype = ctypes.POINTER(ctypes.c_uint32)
                    lib.SDL_GetJoystickNameForID.argtypes = [ctypes.c_uint32]
                    lib.SDL_GetJoystickNameForID.restype = ctypes.c_char_p
                    lib.SDL_GetJoystickGUIDForID.argtypes = [ctypes.c_uint32]
                    lib.SDL_GetJoystickGUIDForID.restype = _SDLGuid
                    lib.SDL_GUIDToString.argtypes = [_SDLGuid, ctypes.c_char_p, ctypes.c_int]
                    count = ctypes.c_int(0)
                    ids = lib.SDL_GetJoysticks(ctypes.byref(count))
                    try:
                        for i in range(count.value):
                            jid = ids[i]
                            raw_name = lib.SDL_GetJoystickNameForID(jid) or b'Unknown'
                            guid_struct = lib.SDL_GetJoystickGUIDForID(jid)
                            lib.SDL_GUIDToString(guid_struct, buf, len(buf))
                            devices.append((raw_name.decode('utf-8', 'replace'), buf.value.decode('ascii')))
                    finally:
                        if ids and hasattr(lib, 'SDL_free'):
                            lib.SDL_free(ids)
                else:
                    lib.SDL_NumJoysticks.restype = ctypes.c_int
                    lib.SDL_JoystickNameForIndex.argtypes = [ctypes.c_int]
                    lib.SDL_JoystickNameForIndex.restype = ctypes.c_char_p
                    lib.SDL_JoystickGetDeviceGUID.argtypes = [ctypes.c_int]
                    lib.SDL_JoystickGetDeviceGUID.restype = _SDLGuid
                    lib.SDL_JoystickGetGUIDString.argtypes = [_SDLGuid, ctypes.c_char_p, ctypes.c_int]
                    for i in range(lib.SDL_NumJoysticks()):
                        raw_name = lib.SDL_JoystickNameForIndex(i) or b'Unknown'
                        guid_struct = lib.SDL_JoystickGetDeviceGUID(i)
                        lib.SDL_JoystickGetGUIDString(guid_struct, buf, len(buf))
                        devices.append((raw_name.decode('utf-8', 'replace'), buf.value.decode('ascii')))
                return devices, lib_path
            finally:
                lib.SDL_Quit()
        except OSError:
            continue
        except Exception:
            continue
    return [], None


def pick_guid(devices):
    omni = [(n, g) for n, g in devices if 'omnipad' in n.lower() or 'pulsepad' in n.lower()]
    if len(omni) == 1:
        print(f'Detected controller: {omni[0][0]}  ({omni[0][1]})')
        return omni[0][1]
    if devices:
        print('\nConnected SDL controllers:')
        for idx, (name, guid) in enumerate(devices, 1):
            print(f'  {idx}. {name}  [{guid}]')
        if sys.stdin.isatty():
            choice = input('Enter controller number (or paste a 32-hex GUID): ').strip()
            if choice.isdigit() and 1 <= int(choice) <= len(devices):
                return devices[int(choice) - 1][1]
            return choice
    return None


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('guid', nargs='?', help='32-character SDL joystick GUID (auto-detected if omitted)')
    parser.add_argument('--db', default=str(default_db_path()), help='Path to PCSX2 game_controller_db.txt')
    parser.add_argument('--platform', default=default_platform(), help='SDL platform tag (default: current OS)')
    parser.add_argument('--name', default='OmniPad DS4', help='Controller name in the mapping line')
    parser.add_argument('--axes', nargs=6, type=int, default=DS4_AXES, help='Override LX LY RX RY LT RT axis indices')
    parser.add_argument('--list', action='store_true', help='List detected SDL controllers and exit')
    parser.add_argument('--dry-run', action='store_true', help='Print mapping without editing game_controller_db.txt')
    parser.add_argument('--pcsx2-pad', action='store_true', help='Also print PCSX2 [Pad1] DualShock2 SDL-0 bindings')
    args = parser.parse_args(argv)

    if args.list:
        devices, lib_path = detect_joysticks()
        if not lib_path:
            print('No local SDL2/SDL3 library found (connect OmniPad and check PCSX2 controller list).')
            return 1
        print(f'Using SDL library: {lib_path}')
        if not devices:
            print('No SDL controllers detected. Make sure OmniPad shows DS4 ONLINE over Bluetooth.')
            return 0
        for idx, (name, guid) in enumerate(devices, 1):
            print(f'{idx}. {name}  {guid}')
        return 0

    guid = args.guid
    if not guid:
        devices, lib_path = detect_joysticks()
        if lib_path:
            print(f'Scanning controllers via {lib_path} ...')
        guid = pick_guid(devices)
        if not guid:
            if not sys.stdin.isatty():
                print('Could not auto-detect OmniPad GUID in non-interactive mode. Pass the 32-hex GUID as an argument.', file=sys.stderr)
                return 2
            print('\nOmniPad was not auto-detected. Make sure it is paired and shows DS4 ONLINE.')
            guid = input('Paste your 32-hex SDL joystick GUID: ').strip()

    try:
        line = build_mapping(guid, platform=args.platform, name=args.name, axes=args.axes)
    except ValueError as err:
        print(f'Error: {err}', file=sys.stderr)
        return 2

    target, backup = install_mapping(args.db, line, dry_run=args.dry_run)
    print('\nDualShock 4 SDL mapping:')
    print(line)
    if args.dry_run:
        print(f'\nDry run — did not modify {target}')
    else:
        if backup:
            print(f'\nBackup saved to: {backup}')
        print(f'Updated: {target}')
        print('\nNext: Restart PCSX2 -> Settings -> Controllers -> Controller Port 1 -> Automatic Mapping -> OmniPad DS4.')
    if args.pcsx2_pad:
        print('\n' + '\n'.join(PCSX2_PAD_LINES))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
