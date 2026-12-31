"""Generate an SDL gamepad mapping from a host's joystick GUID and axis order."""
import argparse
import re

def mapping(guid, axes, ds4=False):
    if not re.fullmatch('[a-fA-F0-9]{32}', guid):
        raise ValueError('Expected 32 hexadecimal characters for the SDL joystick GUID')
    if len(axes)!=6 or len(set(axes))!=6 or min(axes)<0:
        raise ValueError('Supply six distinct non-negative joystick axis indices')
    buttons='a b x y leftshoulder rightshoulder back start leftstick rightstick guide'.split()
    sticks='leftx lefty rightx righty lefttrigger righttrigger'.split()
    indices=[1,2,0,3,4,5,8,9,10,11,12] if ds4 else range(11)
    parts=[guid.lower(),'OmniPad']
    parts.extend(f'{name}:b{i}' for i,name in zip(indices,buttons))
    parts.extend(f'{name}:a{i}' for name,i in zip(sticks,axes))
    parts.extend(f'dp{name}:h0.{mask}' for name,mask in zip(('up','right','down','left'),(1,2,4,8)))
    return ','.join(parts)+','

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('guid')
    parser.add_argument('--axes',nargs=6,type=int,default=list(range(6)),help='LX LY RX RY LT RT indices')
    args=parser.parse_args()
    try:
        print(mapping(args.guid,args.axes))
    except ValueError as error:
        parser.error(str(error))
