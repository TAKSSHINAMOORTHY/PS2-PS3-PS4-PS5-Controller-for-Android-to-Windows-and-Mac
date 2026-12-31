#!/bin/bash
set -eu
cd "$(dirname "$0")"
if compgen -G '/Applications/God of War I.app/Contents/Resources/PCSX*/Contents/Frameworks/libSDL3*.dylib' >/dev/null; then
    exec bash Check-Auto-Mapping.command
fi
mkdir -p build
set -o pipefail
arch -x86_64 python3 -u live_pad.py "$@" 2>&1 | tee build/bluetooth-test.txt
