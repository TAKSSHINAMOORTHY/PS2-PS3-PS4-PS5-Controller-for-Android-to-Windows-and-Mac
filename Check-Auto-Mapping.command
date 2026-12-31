#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
arch -x86_64 python3 -u verify_inputs.py 2>&1 | tee build/auto-mapping-test.txt
