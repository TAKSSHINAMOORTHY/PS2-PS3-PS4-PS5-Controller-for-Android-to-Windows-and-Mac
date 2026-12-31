"""Observe raw gamepad buttons from an iQOO 11 in DS4 layout via SDL3."""
import ctypes as c
import time
from pathlib import Path
lib=next(Path('/Applications/God of War I.app/Contents/Resources').glob('PCSX*/Contents/Frameworks/libSDL3*.dylib'),None)
if lib is None:raise SystemExit('This input monitor requires a bundled SDL3 installation.')
s=c.CDLL(str(lib))
s.SDL_SetHint(b'SDL_JOYSTICK_ALLOW_BACKGROUND_EVENTS',b'1')
s.SDL_Init.restype=c.c_bool
if not s.SDL_Init(8192):raise SystemExit('Could not initialize SDL joystick input')
s.SDL_GetJoysticks.restype=c.POINTER(c.c_uint32)
s.SDL_GetJoystickNameForID.restype=c.c_char_p
s.SDL_OpenJoystick.restype=c.c_void_p
n=c.c_int()
arr=s.SDL_GetJoysticks(c.byref(n))
ids=[i for i in arr[:n.value] if s.SDL_GetJoystickNameForID(i)==b'iQOO 11']
if len(ids)!=1:raise SystemExit('Cannot see iQOO 11')
i=ids[0]
s.SDL_IsGamepad.restype=c.c_bool
print('SDL3 automatic gamepad recognition:',s.SDL_IsGamepad(i))
j=c.c_void_p(s.SDL_OpenJoystick(i))
if not j.value:raise SystemExit('Unable to open the phone joystick')
print('Buttons axes hats',s.SDL_GetNumJoystickButtons(j),s.SDL_GetNumJoystickAxes(j),s.SDL_GetNumJoystickHats(j))
s.SDL_GetJoystickButton.restype=c.c_bool
s.SDL_GetJoystickHat.restype=c.c_uint8
s.SDL_GetJoystickAxis.restype=c.c_int16
def state():
    s.SDL_PumpEvents()
    s.SDL_UpdateJoysticks()
    buttons=tuple(k for k in range(14) if s.SDL_GetJoystickButton(j,k))
    hat=s.SDL_GetJoystickHat(j,0)
    axes=tuple(int(s.SDL_GetJoystickAxis(j,k)) for k in range(6))
    return buttons,hat,axes
base=state()[2]
print("Ready for OmniPad. Keep this running.",flush=True)
prev=None
end=time.monotonic()+240
while time.monotonic()<end:
    b,h,a=state()
    active=(b,h,tuple((i,1 if x>y else -1) for i,(x,y) in enumerate(zip(a,base)) if abs(x-y)>15000))
    if active!=prev:
        print(active,flush=True)
        prev=active
    time.sleep(.006)
s.SDL_Quit()
