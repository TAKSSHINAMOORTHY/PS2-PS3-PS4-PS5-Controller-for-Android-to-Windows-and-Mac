#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.3.0-alpha PulsePad.apk --repo TAKSSHINAMOORTHY/PS4-Controller --target "$(git rev-parse HEAD)" --prerelease --title "PulsePad 0.3.0 alpha" --notes "Android 9+ Bluetooth HID, Wi-Fi and USB tethering via DSU. Optional receiver. See README for compatibility limits."
