#!/bin/bash
set -eu
cd "/Applications/God of War I.app/Contents/Resources"
shopt -s nullglob
apps=(PCSX2-v*.app)
[[ ${#apps[@]} == 1 && -f 'God of War.iso' ]] || { echo 'Check PCSX2 and game files'; exit 1; }
exec open -a "$PWD/${apps[0]}" "$PWD/God of War.iso"
