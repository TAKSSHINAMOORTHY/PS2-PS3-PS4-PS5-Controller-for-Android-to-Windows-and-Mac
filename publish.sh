#!/bin/bash
set -eu
cd "$(dirname "$0")"
gh auth status
bash build.sh
git push origin main
gh release create v0.12.0 OmniPad.apk --repo TAKSSHINAMOORTHY/PS4-Controller-for-Android --target "$(git rev-parse HEAD)" --title "OmniPad 0.12.0 — Bluetooth gamepad" --notes-file RELEASE.md
