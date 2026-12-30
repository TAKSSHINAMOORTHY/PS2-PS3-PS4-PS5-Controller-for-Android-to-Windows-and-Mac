#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.11.0-alpha OmniPad.apk --repo TAKSSHINAMOORTHY/PS4-Controller --target "$(git rev-parse HEAD)" --prerelease --title "OmniPad 0.11.0 alpha" --notes "Single DualShock 4 / PlayStation Bluetooth HID layout (no keyboard fallback). Zero-install local SDL mapping helpers for macOS/Linux (omnipad-map.sh) and Windows (omnipad-map.ps1) stored strictly in ~/.omnipad/ without modifying any game or emulator."
