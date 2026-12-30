#!/bin/bash
set -eu
mkdir -p build/tests
javac -d build/tests BluetoothLayout.java BluetoothLayoutTest.java Report.java ReportTest.java Dsu.java DsuTest.java Layout.java LayoutTest.java LinkChoice.java LinkChoiceTest.java
java -ea -cp build/tests dev.tak.pulsepad.BluetoothLayoutTest
java -ea -cp build/tests dev.tak.pulsepad.ReportTest
java -ea -cp build/tests dev.tak.pulsepad.LayoutTest
java -ea -cp build/tests dev.tak.pulsepad.LinkChoiceTest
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
from sdl_mapping import mapping
m=mapping('0'*32,[0,1,3,4,2,5])
assert 'rightx:a3,' in m and 'lefttrigger:a2,' in m and 'guide:b10,' in m and 'dpup:h0.1,' in m
print('SDL mapping test passed')
PY
