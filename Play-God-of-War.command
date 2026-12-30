#!/bin/bash
set -eu
cd "$(dirname "$0")"
set -o pipefail
arch -x86_64 python3 -u live_pad.py --verify 2>&1 | tee build/launch-test.txt
python3 play_gow.py
