#!/bin/bash
set -eu
cd "$(dirname "$0")"
mkdir -p build
set -o pipefail
arch -x86_64 python3 -u live_pad.py "$@" 2>&1 | tee build/bluetooth-test.txt
