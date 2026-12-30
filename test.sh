#!/bin/bash
set -eu
mkdir -p build/tests
javac -d build/tests BluetoothLayout.java BluetoothLayoutTest.java Report.java ReportTest.java Dsu.java DsuTest.java Layout.java LayoutTest.java LinkChoice.java LinkChoiceTest.java Bindings.java BindingsTest.java
java -ea -cp build/tests dev.tak.pulsepad.BluetoothLayoutTest
java -ea -cp build/tests dev.tak.pulsepad.ReportTest
java -ea -cp build/tests dev.tak.pulsepad.LayoutTest
java -ea -cp build/tests dev.tak.pulsepad.LinkChoiceTest
java -ea -cp build/tests dev.tak.pulsepad.BindingsTest
python3 -c "import receiver; open('build/request','wb').write(receiver.subscribe())"
java -ea -cp build/tests dev.tak.pulsepad.DsuTest > build/frames
python3 - <<'PY'
import receiver,struct
with open('build/frames','rb') as f:
    for i in range(2048):
        b=f.read(100)
        assert receiver.decode(b)==struct.pack('<H7B',i,i%9,1,255,128,64,i%256,255-i%256)
        assert receiver.decode(b[:-1]+b'X') is None
print('2048 DSU round trips passed')
PY
python3 - <<'PY'
import tempfile, pathlib
from sdl_mapping import mapping, install_db, PCSX2_PAD_LINES
guid = '050000004c050000cc09000000010000'
ds4 = mapping(guid, platform='Mac OS X')
assert ds4.startswith(f'{guid},OmniPad DS4,')
for token in ('x:b0,', 'a:b1,', 'b:b2,', 'y:b3,', 'leftshoulder:b4,', 'rightshoulder:b5,',
              'back:b8,', 'start:b9,', 'leftstick:b10,', 'rightstick:b11,', 'guide:b12,',
              'leftx:a0,', 'lefty:a1,', 'rightx:a2,', 'righty:a5,', 'lefttrigger:a3,', 'righttrigger:a4,',
              'dpup:h0.1,', 'dpright:h0.2,', 'dpdown:h0.4,', 'dpleft:h0.8,', 'platform:Mac OS X,'):
    assert token in ds4, f'Missing {token} in {ds4}'
pad_text = '\n'.join(PCSX2_PAD_LINES)
assert 'Keyboard/' not in pad_text and 'Select = SDL-0/Back' in pad_text and 'Start = SDL-0/Start' in pad_text
with tempfile.TemporaryDirectory() as tmp:
    p = pathlib.Path(tmp) / 'game_controller_db.txt'
    install_db(p, ds4)
    install_db(p, mapping(guid, platform='Mac OS X', name='OmniPad DS4 Updated'))
    lines = [row for row in p.read_text().splitlines() if row]
    assert len(lines) == 1 and 'OmniPad DS4 Updated' in lines[0]
print('DualShock 4 SDL mapping and PCSX2 binding tests passed')
PY
sh -n omnipad-map.sh
sh - <<'SH'
set -eu
guid="050000004c050000cc09000000010000"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
db="$tmp/gamecontrollerdb.txt"
printf 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,Other Pad,a:b0,\n' > "$db"
sh omnipad-map.sh --db "$db" --platform "Mac OS X" "$guid" >/dev/null
test -f "$db.bak"
grep -q "Other Pad" "$db.bak"
grep -q "Other Pad" "$db"
grep -q "x:b0,.*back:b8,start:b9,leftstick:b10,rightstick:b11,guide:b12,leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,platform:Mac OS X," "$db"
test -f "$tmp/env.sh"
. "$tmp/env.sh"
test -n "$SDL_GAMECONTROLLERCONFIG"
test "$SDL_GAMECONTROLLERCONFIG_FILE" = "$db"
sh omnipad-map.sh --db "$db" --platform "Mac OS X" --dry-run "$guid" >/dev/null
sh omnipad-map.sh --db "$db" --platform "Mac OS X" --name "OmniPad DS4 v2" "$guid" >/dev/null
count=$(grep -c "^${guid}," "$db")
test "$count" -eq 1
grep -q "OmniPad DS4 v2" "$db"
! sh omnipad-map.sh --db "$db" "bad-guid" >/dev/null 2>&1
echo "omnipad-map.sh zero-install POSIX shell tests passed"
SH
python3 - <<'PY'
import pathlib, shutil, subprocess, tempfile
ps1 = pathlib.Path('omnipad-map.ps1').read_text(encoding='utf-8')
expected = 'a:b1,b:b2,x:b0,y:b3,leftshoulder:b4,rightshoulder:b5,back:b8,start:b9,leftstick:b10,rightstick:b11,guide:b12,leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,'
assert expected in ps1, 'PowerShell DS4 mapping does not match canonical layout'
assert 'Join-Path $HOME ".omnipad\\gamecontrollerdb.txt"' in ps1
assert 'env.ps1' in ps1 and 'env.cmd' in ps1
# Ensure script never writes to emulator paths or registry.
for banned in ('Registry::', 'HKCU:', 'HKLM:', 'Set-ExecutionPolicy'):
    assert banned not in ps1, f'Unexpected reference {banned} in omnipad-map.ps1'
if shutil.which('pwsh'):
    guid = '050000004c050000cc09000000010000'
    with tempfile.TemporaryDirectory() as tmp:
        db = pathlib.Path(tmp) / 'gamecontrollerdb.txt'
        db.write_text('aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,Other Pad,a:b0,\n', encoding='utf-8')
        subprocess.run(['pwsh', '-NoProfile', '-File', 'omnipad-map.ps1', '-Db', str(db), '-Platform', 'Windows', guid], check=True)
        assert (pathlib.Path(str(db) + '.bak')).exists()
        assert (pathlib.Path(tmp) / 'env.ps1').exists()
        assert (pathlib.Path(tmp) / 'env.cmd').exists()
        assert 'OmniPad DS4' in db.read_text(encoding='utf-8') and 'Other Pad' in db.read_text(encoding='utf-8')
    print('omnipad-map.ps1 PowerShell runtime tests passed')
else:
    print('omnipad-map.ps1 static consistency checks passed (pwsh not installed on macOS host)')
PY
