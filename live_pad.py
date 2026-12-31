import ctypes as c,glob,time,os
import sys
from pathlib import Path
Path('build').mkdir(exist_ok=True)
s=c.CDLL(glob.glob('/Applications/God of War I.app/Contents/Resources/PCSX*/Contents/Frameworks/libSDL2*.dylib')[0])
s.SDL_JoystickNameForIndex.restype=c.c_char_p
s.SDL_SetHint(b"SDL_JOYSTICK_ALLOW_BACKGROUND_EVENTS",b"1")
assert s.SDL_Init(8192)==0
print(s.SDL_NumJoysticks(),[s.SDL_JoystickNameForIndex(i) for i in range(s.SDL_NumJoysticks())])
s.SDL_JoystickOpen.restype=c.c_void_p
for i in range(s.SDL_NumJoysticks()):
 j=c.c_void_p(s.SDL_JoystickOpen(i))
 print('axes buttons hats mapped',s.SDL_JoystickNumAxes(j),s.SDL_JoystickNumButtons(j),s.SDL_JoystickNumHats(j),s.SDL_IsGameController(i))
sys.path.insert(0,str(Path(__file__).resolve().parent))
from sdl_mapping import mapping
s.SDL_JoystickGetAxis.restype=c.c_int16
class Guid(c.Structure):
    _fields_=[('data',c.c_ubyte*16)]
s.SDL_JoystickGetDeviceGUID.restype=Guid
ids=[i for i in range(s.SDL_NumJoysticks()) if s.SDL_JoystickNumAxes(c.c_void_p(s.SDL_JoystickOpen(i)))==6]
if len(ids)!=1:sys.exit('Expected one six-axis pad. Keep OmniPad on BT ONLINE and disconnect other controllers.')
i=ids[0]
j=c.c_void_p(s.SDL_JoystickOpen(i))
guid=bytes(s.SDL_JoystickGetDeviceGUID(i)).hex()
ds4=s.SDL_JoystickNumButtons(j)==14 and s.SDL_JoystickNumHats(j)==1
if '--verify' in sys.argv:
    prior=Path('build/omnipad-sdl.txt')
    if i!=0:sys.exit('Connect only OmniPad as the first controller.')
    if ds4:
        line=mapping(guid,[0,1,2,5,3,4],True)
    elif prior.exists() and prior.read_text().startswith(guid+','):
        line=prior.read_text().strip()
    else:sys.exit('Use Auto Mapping or calibrate the standard layout.')
    if s.SDL_GameControllerAddMapping(line.encode())<0 or not s.SDL_IsGameController(i):
        sys.exit('SDL could not load the saved mapping.')
    s.SDL_GameControllerOpen.restype=c.c_void_p
    controller=c.c_void_p(s.SDL_GameControllerOpen(i))
    if not controller:sys.exit('Cannot open the SDL controller')
    print('Press and release Cross on OmniPad to launch God of War I.',flush=True)
    end=time.monotonic()+35
    pressed=False
    while time.monotonic()<end:
        s.SDL_PumpEvents()
        s.SDL_GameControllerUpdate()
        if s.SDL_GameControllerGetButton(controller,0):pressed=True
        elif pressed:break
        time.sleep(.008)
    else:sys.exit('Cross was not received. Keep OmniPad in BT ONLINE.')
    Path('build/active-sdl.txt').write_text(line+'\n')
    print('Cross received and released.')
    s.SDL_Quit()
    sys.exit(0)
def read():
    s.SDL_PumpEvents()
    s.SDL_JoystickUpdate()
    return [s.SDL_JoystickGetAxis(j,k) for k in range(6)]
print('Leave controls released for two seconds.')
for _ in range(100):
    base=read()
    time.sleep(.02)
axes=[]
if '--iqoo' in sys.argv:
    axes=[0,1,3,4,2,5]
for name in [] if axes else ['left stick RIGHT','left stick DOWN','right stick RIGHT','right stick DOWN','L2','R2']:
    print('Hold',name,'then release when prompted')
    end=time.monotonic()+45
    while True:
        diff=[v-b for v,b in zip(read(),base)]
        k=max(range(6),key=diff.__getitem__)
        if diff[k]>16000 and k not in axes:break
        if time.monotonic()>end:sys.exit('No distinct axis found for '+name)
        time.sleep(.01)
    axes.append(k)
    print('Release',name,'axis',k)
    while abs(read()[k]-base[k])>6000:
        if time.monotonic()>end+5:sys.exit('Control did not return to rest')
        time.sleep(.02)
guid=bytes(s.SDL_JoystickGetDeviceGUID(i)).hex()
line=mapping(guid,axes,ds4)
assert s.SDL_GameControllerAddMapping(line.encode())>=0 and s.SDL_IsGameController(i)
print('Tap the centre Home button first, then all buttons and roll the D-pad within 45 seconds')
mask=hat=0
end=time.monotonic()+45
while time.monotonic()<end:
    read()
    for b in ([1,2,0,3,4,5,8,9,10,11,12] if ds4 else range(11)):
        if s.SDL_JoystickGetButton(j,b):mask|=1<<([1,2,0,3,4,5,8,9,10,11,12].index(b) if ds4 else b)
    if s.SDL_JoystickNumHats(j):hat|=s.SDL_JoystickGetHat(j,0)
    if mask==2047 and hat==15:break
    time.sleep(.01)
print('Buttons detected:',[b for b in range(11) if mask>>b&1],'D-pad mask:',hat)
if mask&1023!=1023 or hat!=15:sys.exit('Incomplete button test')
if mask!=2047:print('Home unverified')
Path('build/ds4-sdl.txt' if ds4 else 'build/omnipad-sdl.txt').write_text(line+'\n')
print('Saved verified SDL mapping',line)
