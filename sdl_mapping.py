"""Generate a DualShock 4 SDL game_controller_db.txt mapping and PCSX2 [Pad1] config for OmniPad."""
import argparse
import pathlib
import re

# Matches BluetoothLayout.java DualShock 4 Report ID 0x01 layout:
# b0=Square(x), b1=Cross(a), b2=Circle(b), b3=Triangle(y), b4=L1, b5=R1,
# b6=L2(dig), b7=R2(dig), b8=SELECT/Share(back), b9=START/Options(start),
# b10=L3, b11=R3, b12=HOME/PS(guide), b13=Touchpad(unused).
DS4_BUTTONS = {
    'x': 0, 'a': 1, 'b': 2, 'y': 3,
    'leftshoulder': 4, 'rightshoulder': 5,
    'back': 8, 'start': 9,
    'leftstick': 10, 'rightstick': 11, 'guide': 12,
}
BUTTON_ORDER = 'a b x y leftshoulder rightshoulder back start leftstick rightstick guide'.split()
AXES = 'leftx lefty rightx righty lefttrigger righttrigger'.split()
# DualShock 4 HID axis order: X(a0)=LX, Y(a1)=LY, Z(a2)=RX, Rx(a3)=LT, Ry(a4)=RT, Rz(a5)=RY.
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

def mapping(guid, axes=None, platform=None, name='OmniPad DS4'):
    if axes is None:
        axes = DS4_AXES
    if not re.fullmatch('[a-fA-F0-9]{32}', guid):
        raise ValueError('Expected 32 hexadecimal characters for the SDL joystick GUID')
    if len(axes)!=6 or len(set(axes))!=6 or min(axes)<0:
        raise ValueError('Supply six distinct non-negative joystick axis indices')
    parts=[guid.lower(),name]
    parts.extend(f'{btn}:b{DS4_BUTTONS[btn]}' for btn in BUTTON_ORDER)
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
    parser.add_argument('--axes',nargs=6,type=int,default=DS4_AXES,help='Override LX LY RX RY LT RT axis indices (default: 0 1 2 5 3 4)')
    parser.add_argument('--platform',help='Optional SDL platform tag, e.g. "Mac OS X", "Windows", "Linux"')
    parser.add_argument('--name',default='OmniPad DS4',help='Controller display name in the mapping')
    parser.add_argument('--pcsx2-pad',action='store_true',help='Print PCSX2 [Pad1] DualShock2 SDL-0 bindings')
    parser.add_argument('--install-db',help='Add or replace this GUID line in the given game_controller_db.txt path')
    args=parser.parse_args()
    if args.pcsx2_pad and not args.guid:
        print('\n'.join(PCSX2_PAD_LINES))
        raise SystemExit(0)
    if not args.guid:
        parser.error('guid is required unless --pcsx2-pad is used')
    try:
        line=mapping(args.guid,args.axes,args.platform,args.name)
        print(line)
        if args.install_db:
            target=install_db(args.install_db,line)
            print(f'Updated {target}')
        if args.pcsx2_pad:
            print()
            print('\n'.join(PCSX2_PAD_LINES))
    except ValueError as error:
        parser.error(str(error))
