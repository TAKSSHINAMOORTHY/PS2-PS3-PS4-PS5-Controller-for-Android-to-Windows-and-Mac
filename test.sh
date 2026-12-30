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
python3 - <<'PY'
import importlib.util, pathlib, tempfile
spec = importlib.util.spec_from_file_location('omnipad_map', 'omnipad-map.py')
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)
# Confirm default output is strictly ~/.omnipad/ (never inside any emulator directory).
default_db = str(mod.default_db_path())
assert default_db.endswith('/.omnipad/gamecontrollerdb.txt') or default_db.endswith('\\.omnipad\\gamecontrollerdb.txt')
for banned in ('pcsx2', 'rpcs3', 'shadps4', 'steam'):
    assert banned not in default_db.lower(), f'Default path must be app-agnostic, got {default_db}'
guid = '050000004c050000cc09000000010000'
line = mod.build_mapping(guid, platform='Mac OS X')
for token in ('x:b0,', 'a:b1,', 'b:b2,', 'y:b3,', 'back:b8,', 'start:b9,', 'guide:b12,',
              'leftx:a0,', 'lefty:a1,', 'rightx:a2,', 'righty:a5,', 'lefttrigger:a3,', 'righttrigger:a4,',
              'dpup:h0.1,', 'platform:Mac OS X,'):
    assert token in line, f'Missing {token} in {line}'
with tempfile.TemporaryDirectory() as tmp:
    db = pathlib.Path(tmp) / 'gamecontrollerdb.txt'
    db.write_text('aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,Other Pad,a:b0,\n', encoding='utf-8')
    assert mod.main([guid, '--db', str(db), '--platform', 'Mac OS X']) == 0
    backup = pathlib.Path(str(db) + '.bak')
    assert backup.exists() and 'Other Pad' in backup.read_text(encoding='utf-8')
    env_sh = pathlib.Path(tmp) / 'env.sh'
    assert env_sh.exists()
    env_text = env_sh.read_text(encoding='utf-8')
    assert 'SDL_GAMECONTROLLERCONFIG=' in env_text and 'SDL_GAMECONTROLLERCONFIG_FILE=' in env_text
    text = db.read_text(encoding='utf-8')
    assert 'Other Pad' in text and 'OmniPad DS4' in text
    assert mod.main([guid, '--db', str(db), '--platform', 'Mac OS X', '--dry-run']) == 0
    assert mod.main([guid, '--db', str(db), '--platform', 'Mac OS X', '--name', 'OmniPad DS4 v2']) == 0
    rows = [r for r in db.read_text(encoding='utf-8').splitlines() if r.startswith(guid)]
    assert len(rows) == 1 and 'OmniPad DS4 v2' in rows[0]
print('omnipad-map.py universal local helper tests passed')
PY
