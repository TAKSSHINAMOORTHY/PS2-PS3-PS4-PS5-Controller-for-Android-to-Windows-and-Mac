"""Launch the installed game with a temporary controller-only Pad1 profile."""
import os, re, subprocess, sys
from pathlib import Path
from tempfile import NamedTemporaryFile

root=Path(__file__).resolve().parent
cfg=Path.home()/'Library/Application Support/PCSX2/inis/PCSX2.ini'
resources=Path('/Applications/God of War I.app/Contents/Resources')

game=resources/'God of War.iso'
section=re.compile(r'(?ms)^\[Pad1\]\n.*?(?=^\[|\Z)')
keys='Up Right Down Left Triangle Circle Cross Square Select Start L1 L2 R1 R2 L3 R3 LUp LRight LDown LLeft RUp RRight RDown RLeft'.split()
values='DPadUp DPadRight DPadDown DPadLeft Y B A X Back Start LeftShoulder +LeftTrigger RightShoulder +RightTrigger LeftStick RightStick -LeftY +LeftX +LeftY -LeftX -RightY +RightX +RightY -RightX'.split()
profile='[Pad1]\nType = DualShock2\nAxisScale = 1\nDeadzone = 0.05\n'+''.join(f'{k} = SDL-0/{v}\n' for k,v in zip(keys,values))+'\n'
def write(text):
    with NamedTemporaryFile(mode='w',dir=cfg.parent,delete=False) as tmp:
        tmp.write(text)
    os.replace(tmp.name,cfg)

def main():
    installed=list(resources.glob('PCSX2-v*.app/Contents/MacOS/PCSX2'))
    if len(installed)!=1:sys.exit('Expected one bundled PCSX2 installation.')
    pcsx=installed[0]
    if subprocess.run(['pgrep','-x','PCSX2'],stdout=subprocess.DEVNULL).returncode!=1:
        sys.exit('Close PCSX2 before launching.')
    line=(root/'build/active-sdl.txt').read_text().strip()
    if not re.fullmatch('[0-9a-f]{32},OmniPad,[^\n]+',line):sys.exit('Run Check-Bluetooth.command first.')
    if not pcsx.is_file() or not game.is_file():sys.exit('Game installation missing')
    original=cfg.read_text()
    if len(section.findall(original))!=1:sys.exit('Expected one Pad1 section')
    old=section.search(original).group()
    backup=root/'build/Pad1.before'
    if backup.exists():
        if old.strip()!=profile.strip() or not section.fullmatch(backup.read_text()):
            sys.exit('Saved Pad1 and current settings differ. Keeping both intact.')
        old=backup.read_text()
    else:
        with backup.open('x') as f:f.write(old)
    write(section.sub(profile,original))
    try:
        subprocess.run([str(pcsx),'-batch',str(game)],env=dict(os.environ,SDL_GAMECONTROLLERCONFIG=line),check=True)
    finally:
        current=cfg.read_text()
        if len(section.findall(current))==1:
            write(section.sub(lambda _:old,current))
            backup.unlink()
        else:print('Pad1 backup retained at',backup)
if __name__=='__main__':main()
