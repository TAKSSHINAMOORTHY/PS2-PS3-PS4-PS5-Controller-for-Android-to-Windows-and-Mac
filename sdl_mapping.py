"""Generate an SDL gamepad mapping and optional PCSX2 [Pad1] config for OmniPad."""
import argparse
import pathlib
import re

GAMEPAD_BUTTONS = 'a b x y leftshoulder rightshoulder back start leftstick rightstick guide'.split()
# Matches BluetoothLayout.PS button bit order (0..12).
PS_BUTTONS = {
    'x': 0, 'a': 1, 'b': 2, 'y': 3,
    'leftshoulder': 4, 'rightshoulder': 5,
    'back': 8, 'start': 9,
    'leftstick': 10, 'rightstick': 11, 'guide': 12,
}
AXES = 'leftx lefty rightx righty lefttrigger righttrigger'.split()
# Matches Report.java monotonic HID usages: X(a0), Y(a1), Z/LT(a2), Rx(a3), Ry(a4), Rz/RT(a5).
GAMEPAD_AXES = [0, 1, 3, 4, 2, 5]
# Matches BluetoothLayout.PS HID usages: X(a0), Y(a1), Z/RX(a2), Rx/LT(a3), Ry/RT(a4), Rz/RY(a5).
PS_AXES = [0, 1, 2, 5, 3, 4]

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

def mapping(guid, axes=None, platform=None, name=None, layout='gamepad'):
    if layout not in ('gamepad', 'ps'):
        raise ValueError('layout must be "gamepad" or "ps"')
    if axes is None:
        axes = PS_AXES if layout == 'ps' else GAMEPAD_AXES
    if name is None:
        name = 'OmniPad PS' if layout == 'ps' else 'OmniPad'
    if not re.fullmatch('[a-fA-F0-9]{32}', guid):
        raise ValueError('Expected 32 hexadecimal characters for the SDL joystick GUID')
    if len(axes)!=6 or len(set(axes))!=6 or min(axes)<0:
        raise ValueError('Supply six distinct non-negative joystick axis indices')
    parts=[guid.lower(),name]
    if layout == 'ps':
        parts.extend(f'{btn}:b{PS_BUTTONS[btn]}' for btn in GAMEPAD_BUTTONS)
    else:
        parts.extend(f'{btn}:b{i}' for i,btn in enumerate(GAMEPAD_BUTTONS))
    parts.extend(f'{axis}:a{i}' for axis,i in zip(AXES,axes))
    parts.extend(f'dp{dir_name}:h0.{mask}' for dir_name,mask in zip(('up','right','down','left'),(1,2,4,8)))
    if platform:
        parts.append(f'platform:{platform}')
    return ','.join(parts)+','

def install_db(db_path, line):
    path=pathlib.Path(db_path).expanduser()
    guid=line.split(',',1)[0].lower()
    existing=path.read_text(encoding='utf-8').splitlines() if path.exists() else []
    kept=[row for row in existing if not row.lower().startswith(guid+',')]
    kept.append(line)
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text('\n'.join(kept)+'\n',encoding='utf-8')
    return path

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('guid',nargs='?',help='32-character SDL joystick GUID')
    parser.add_argument('--layout',choices=('gamepad','ps'),default='gamepad',help='Bluetooth HID layout used in OmniPad')
    parser.add_argument('--axes',nargs=6,type=int,help='Override LX LY RX RY LT RT axis indices')
    parser.add_argument('--platform',help='Optional SDL platform tag, e.g. "Mac OS X", "Windows", "Linux"')
    parser.add_argument('--name',help='Controller display name in the mapping')
    parser.add_argument('--pcsx2-pad',action='store_true',help='Print PCSX2 [Pad1] DualShock2 SDL-0 bindings')
    parser.add_argument('--install-db',help='Add or replace this GUID line in the given game_controller_db.txt path')
    args=parser.parse_args()
    if args.pcsx2_pad and not args.guid:
        print('\n'.join(PCSX2_PAD_LINES))
        raise SystemExit(0)
    if not args.guid:
        parser.error('guid is required unless --pcsx2-pad is used')
    try:
        line=mapping(args.guid,args.axes,args.platform,args.name,args.layout)
        print(line)
        if args.install_db:
            target=install_db(args.install_db,line)
            print(f'Updated {target}')
        if args.pcsx2_pad:
            print()
            print('\n'.join(PCSX2_PAD_LINES))
    except ValueError as error:
        parser.error(str(error))
