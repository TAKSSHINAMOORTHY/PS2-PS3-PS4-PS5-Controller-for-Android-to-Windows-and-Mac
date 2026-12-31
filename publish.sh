#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.13.2 OmniPad.apk OmniPad.ini SHA256SUMS.txt --repo TAKSSHINAMOORTHY/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac --target "$(git rev-parse HEAD)" --title "OmniPad 0.13.2 — Bluetooth gamepad" --notes-file RELEASE.md
