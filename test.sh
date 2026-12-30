#!/bin/bash
set -eu
mkdir -p build/tests
javac -d build/tests Report.java ReportTest.java Layout.java LayoutTest.java
java -ea -cp build/tests dev.tak.pulsepad.ReportTest
java -ea -cp build/tests dev.tak.pulsepad.LayoutTest
python3 - <<'PY'
from sdl_mapping import mapping
m=mapping('0'*32,[0,1,3,4,2,5])
assert 'rightx:a3,' in m and 'lefttrigger:a2,' in m and 'guide:b10,' in m and 'dpup:h0.1,' in m
print('SDL mapping test passed')
PY

PYTHONPATH=. python3 profile_test.py
