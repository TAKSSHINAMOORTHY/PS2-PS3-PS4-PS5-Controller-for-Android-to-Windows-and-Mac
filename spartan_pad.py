import ctypes as c
from pathlib import Path
import os,time,sys
root=Path(__file__).resolve().parent
sys.path.insert(0,str(root))
from sdl_mapping import mapping
s=c.CDLL('/Applications/SpartanPort.app/Contents/Resources/bin/lib/libSDL3.0.dylib')
class Guid(c.Structure):
    _fields_=[('data',c.c_ubyte*16)]
s.SDL_GetJoysticks.restype=c.POINTER(c.c_uint32)
s.SDL_GetJoystickGUIDForID.restype=Guid
s.SDL_GetJoystickNameForID.restype=c.c_char_p
s.SDL_OpenGamepad.restype=c.c_void_p
s.SDL_GetGamepadButton.restype=c.c_bool
s.SDL_GetGamepadAxis.restype=c.c_int16
s.SDL_Init.restype=c.c_bool
s.SDL_SetHint(b'SDL_JOYSTICK_ALLOW_BACKGROUND_EVENTS',b'1')
assert s.SDL_Init(0x2000)
n=c.c_int()
ids=s.SDL_GetJoysticks(c.byref(n))
print('SDL3 devices',[(ids[i],s.SDL_GetJoystickNameForID(ids[i])) for i in range(n.value)])
if n.value!=1:sys.exit('Connect only OmniPad over Bluetooth.')
device=ids[0]
guid=bytes(s.SDL_GetJoystickGUIDForID(device)).hex()
s.SDL_OpenJoystick.restype=c.c_void_p
joy=c.c_void_p(s.SDL_OpenJoystick(device))
if not joy or s.SDL_GetNumJoystickAxes(joy)!=6 or s.SDL_GetNumJoystickHats(joy)!=1:
    sys.exit('Expected OmniPad with six axes and a D-pad.')
buttons=s.SDL_GetNumJoystickButtons(joy)
if buttons not in (14,16):sys.exit('Unexpected joystick profile')
line=mapping(guid,[0,1,2,5,3,4],True) if buttons==14 else mapping(guid,[0,1,3,4,2,5])
assert s.SDL_AddGamepadMapping(line.encode())>=0
pad=c.c_void_p(s.SDL_OpenGamepad(device))
if not pad:sys.exit('SDL3 could not open the controller')
print('Press and release Cross to open SpartanPort.')
pressed=False
for _ in range(4000):
    s.SDL_PumpEvents()
    s.SDL_UpdateGamepads()
    if s.SDL_GetGamepadButton(pad,0):pressed=True
    elif pressed:break
    time.sleep(.01)
else:sys.exit('No Cross input received by SDL3')
print('SDL3 received Cross. Axes at release:',[s.SDL_GetGamepadAxis(pad,i) for i in range(6)])
(root/'build/spartan-sdl.txt').write_text(line+'\n')
s.SDL_Quit()
