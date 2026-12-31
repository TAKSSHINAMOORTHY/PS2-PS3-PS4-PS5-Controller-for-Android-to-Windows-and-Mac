#!/bin/bash
set -eu
cd "$(dirname "$0")"
resources="/Applications/God of War I.app/Contents/Resources"
target="$resources/script"
mkdir -p build/backups
[ -x "$resources/PCSX2-v2.8.2.app/Contents/MacOS/PCSX2" ] || { echo "Expected PCSX2 installation missing"; exit 1; }
if grep -q '^# Locate installed PCSX2' "$target"; then echo 'Already repaired'; exit 0; fi
[ "$(shasum -a 256 "$target" | cut -d' ' -f1)" = 35bfaf06453157fd1bc632b78548b39b67824d9b93c0f4e192772a8b1ecc1531 ] || { echo 'Launcher changed. No changes made.'; exit 1; }
cp -p "$target" "build/backups/gow-$(date +%s).sh"
cat > build/gow-fixed.sh <<'EOF'
#!/bin/bash
set -eu
RESOURCES="$(cd "$(dirname "$0")" && pwd)"
# Locate installed PCSX2 even after a version change.
shopt -s nullglob
apps=("$RESOURCES"/PCSX2-v*.app/Contents/MacOS/PCSX2)
if [[ ${#apps[@]} != 1 || ! -x "${apps[0]}" ]]; then
  osascript -e 'display dialog "Expected one installed PCSX2 emulator."'
  exit 1
fi
GAME="$RESOURCES/God of War.iso"
[[ -f "$GAME" ]] || { osascript -e 'display dialog "Game ISO missing"'; exit 1; }
CONFIG_DIR="$HOME/Library/Application Support/PCSX2"
mkdir -p "$CONFIG_DIR/bios" "$CONFIG_DIR/inis"
cp -n "$RESOURCES/bios/scph10000.bin" "$CONFIG_DIR/bios/" || [[ -f "$CONFIG_DIR/bios/scph10000.bin" ]]
if [[ ! -e "$CONFIG_DIR/inis/PCSX2.ini" ]]; then
  cp -n "$RESOURCES/PCSX2_settings/inis/PCSX2.ini" "$CONFIG_DIR/inis/"
fi
exec "${apps[0]}" "$GAME"
EOF
bash -n build/gow-fixed.sh
tmp=$(mktemp "$resources/.gow-launch-XXXXXX")
cp build/gow-fixed.sh "$tmp"
chmod 755 "$tmp"
mv "$tmp" "$target"
cmp build/gow-fixed.sh "$target"
echo "God of War launcher repaired."
