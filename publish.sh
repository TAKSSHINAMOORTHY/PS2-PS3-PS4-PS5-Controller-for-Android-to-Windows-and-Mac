#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.11.0-alpha OmniPad.apk --repo TAKSSHINAMOORTHY/PS4-Controller --target "$(git rev-parse HEAD)" --prerelease --title "OmniPad 0.11.0 alpha" --notes "Single DualShock 4 / PlayStation Bluetooth HID layout (Report ID 1, 14 buttons + hat + 6 axes). Removed keyboard fallback and extra controller modes. Built-in DualShock 4 bindings & SDL/PCSX2 auto-map helper."
