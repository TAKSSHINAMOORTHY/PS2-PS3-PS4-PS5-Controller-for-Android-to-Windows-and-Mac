#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
/usr/bin/arch -x86_64 python3 -u spartan_pad.py 2>&1 | tee build/spartan-test.txt
export SDL_GAMECONTROLLERCONFIG="$(cat build/spartan-sdl.txt)"
exec /Applications/SpartanPort.app/Contents/MacOS/SpartanPort
