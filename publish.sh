#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.8.1-alpha OmniPad.apk OmniPad.ini --repo TAKSSHINAMOORTHY/PS4-Controller --target "$(git rev-parse HEAD)" --prerelease --title "OmniPad 0.8.1 alpha" --notes "Android 9+ Bluetooth HID, shared Wi-Fi, phone hotspot and USB tethering via DSU. Optional receiver. See README for compatibility limits."
