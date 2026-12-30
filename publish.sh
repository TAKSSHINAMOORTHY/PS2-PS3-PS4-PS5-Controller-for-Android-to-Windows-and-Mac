#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.10.0-alpha OmniPad.apk --repo TAKSSHINAMOORTHY/PS4-Controller --target "$(git rev-parse HEAD)" --prerelease --title "OmniPad 0.10.0 alpha" --notes "Shows SELECT and START by default, standardizes monotonic HID axis order, adds in-app real-controller bindings reference and SDL/PCSX2 mapping export for standard HID and PlayStation layouts."
