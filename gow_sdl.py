"""Run bash test.sh first, then arch -x86_64 python3 gow_sdl.py on the Mac with God of War I."""
import ctypes as c
from pathlib import Path
import sys
sys.path.insert(0,str(Path(__file__).resolve().parent))
from sdl_mapping import mapping

resources=Path('/Applications/God of War I.app/Contents/Resources')
s=c.CDLL(str(next(resources.glob('PCSX2*.app/Contents/Frameworks/libSDL2*.dylib'))))
def fn(name,result,*args):
    f=getattr(s,'SDL_'+name)
    f.restype=result
    f.argtypes=args
    return f
I,P,B=c.c_int,c.c_void_p,c.c_char_p
class GUID(c.Structure):
    _fields_=[('data',c.c_ubyte*16)]
ds4="--ds4" in sys.argv
assert s.SDL_Init(0x2000)==0
idx=s.SDL_JoystickAttachVirtual(0,6,14 if ds4 else 16,1)
assert idx>=0
guid=bytes(fn('JoystickGetDeviceGUID',GUID,I)(idx)).hex()
order=[0,1,2,5,3,4] if ds4 else [0,1,3,4,2,5]
assert s.SDL_GameControllerAddMapping(mapping(guid,order,ds4).encode())>=0
pad=fn('GameControllerOpen',P,I)(idx)
assert pad,fn('GetError',B)()
joy=fn('GameControllerGetJoystick',P,P)(pad)
get=fn('GameControllerGetButton',I,P,I)
axis=fn('GameControllerGetAxis',c.c_int16,P,I)
def set_value(kind,i,val):
    assert fn('JoystickSetVirtual'+kind,I,P,I,I)(joy,i,val)==0
    s.SDL_GameControllerUpdate()
for i,out in zip([1,2,0,3,4,5,8,9,10,11,12] if ds4 else range(11),[0,1,2,3,9,10,4,6,7,8,5]):
    set_value('Button',i,1)
    assert [j for j in range(15) if get(pad,j)]==[out],i
    set_value('Button',i,0)
for mask in (1,3,2,6,4,12,8,9,0):
    set_value('Hat',0,mask)
    assert sum(bit for j,bit in enumerate([1,4,8,2],11) if get(pad,j))==mask
for i in range(6):
    for val in (-32768,32767,0 if i<4 else -32768):
        set_value('Axis',order[i],val)
        assert axis(pad,i)==(val if i<4 else max(0,val)),(i,val,axis(pad,i))
assert not any(axis(pad,i) for i in range(6))
assert not any(get(pad,i) for i in range(15))
s.SDL_Quit()
print('God of War I bundled SDL passed 11 buttons, 8 directions, 6 axes and neutral')
