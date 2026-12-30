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
std = mapping(guid, platform='Mac OS X', layout='gamepad')
for token in ('a:b0,', 'b:b1,', 'x:b2,', 'y:b3,', 'leftshoulder:b4,', 'rightshoulder:b5,',
              'back:b6,', 'start:b7,', 'leftstick:b8,', 'rightstick:b9,', 'guide:b10,',
              'leftx:a0,', 'lefty:a1,', 'rightx:a3,', 'righty:a4,', 'lefttrigger:a2,', 'righttrigger:a5,',
              'dpup:h0.1,', 'dpright:h0.2,', 'dpdown:h0.4,', 'dpleft:h0.8,', 'platform:Mac OS X,'):
    assert token in std, f'Missing {token} in {std}'
ps = mapping(guid, platform='Mac OS X', layout='ps')
for token in ('x:b0,', 'a:b1,', 'b:b2,', 'y:b3,', 'leftshoulder:b4,', 'rightshoulder:b5,',
              'back:b8,', 'start:b9,', 'leftstick:b10,', 'rightstick:b11,', 'guide:b12,',
              'leftx:a0,', 'lefty:a1,', 'rightx:a2,', 'righty:a5,', 'lefttrigger:a3,', 'righttrigger:a4,',
              'dpup:h0.1,', 'platform:Mac OS X,'):
    assert token in ps, f'Missing {token} in {ps}'
pad_text = '\n'.join(PCSX2_PAD_LINES)
assert 'Keyboard/' not in pad_text and 'Select = SDL-0/Back' in pad_text and 'Start = SDL-0/Start' in pad_text
with tempfile.TemporaryDirectory() as tmp:
    p = pathlib.Path(tmp) / 'game_controller_db.txt'
    install_db(p, std)
    install_db(p, mapping(guid, platform='Mac OS X', name='OmniPad Updated'))
    lines = [row for row in p.read_text().splitlines() if row]
    assert len(lines) == 1 and 'OmniPad Updated' in lines[0]
print('SDL mapping (standard HID & PS) and PCSX2 binding tests passed')
PY
