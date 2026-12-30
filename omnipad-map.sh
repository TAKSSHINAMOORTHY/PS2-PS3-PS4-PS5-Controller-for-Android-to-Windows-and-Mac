#!/bin/sh
# Installs ONLY DualShock 4 SDL controller mapping(s) into ~/.omnipad/gamecontrollerdb.txt.
# Pure POSIX shell — NO Python, NO libraries, NO extra installs, NO prompts.
# Never modifies PCSX2, RPCS3, shadPS4, Steam, shell dotfiles, or any game app.
#
# Usage:
#   mkdir -p "$HOME/.omnipad" && curl -fsSL https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.sh -o "$HOME/.omnipad/omnipad-map.sh" && sh "$HOME/.omnipad/omnipad-map.sh"
#   sh ~/.omnipad/omnipad-map.sh YOUR_32_HEX_GUID

set -eu

db_path="${HOME}/.omnipad/gamecontrollerdb.txt"
guid=""
dry_run=0

case "$(uname -s 2>/dev/null || printf 'Unknown')" in
  Darwin) platform="Mac OS X" ;;
  Linux) platform="Linux" ;;
  MINGW*|MSYS*|CYGWIN*) platform="Windows" ;;
  *) platform="" ;;
esac

while [ "$#" -gt 0 ]; do
  case "$1" in
    --db)
      [ "$#" -ge 2 ] || { printf 'Error: --db requires a path\n' >&2; exit 2; }
      db_path="$2"; shift 2 ;;
    --platform)
      [ "$#" -ge 2 ] || { printf 'Error: --platform requires a value\n' >&2; exit 2; }
      platform="$2"; shift 2 ;;
    --dry-run)
      dry_run=1; shift ;;
    -h|--help)
      printf 'Usage: sh omnipad-map.sh [--db PATH] [--platform TAG] [--dry-run] [32-hex-GUID]\n'
      exit 0 ;;
    -*)
      printf 'Error: unknown option: %s\n' "$1" >&2; exit 2 ;;
    *)
      [ -z "$guid" ] || { printf 'Error: unexpected argument: %s\n' "$1" >&2; exit 2; }
      guid="$1"; shift ;;
  esac
done

ds4_buttons="a:b1,b:b2,x:b0,y:b3,leftshoulder:b4,rightshoulder:b5,back:b8,start:b9,leftstick:b10,rightstick:b11,guide:b12,leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,"
plat_suffix=""
[ -n "$platform" ] && plat_suffix="platform:${platform},"

if [ -n "$guid" ]; then
  guid=$(printf '%s' "$guid" | tr -d '[:space:]' | tr 'A-F' 'a-f')
  if ! printf '%s\n' "$guid" | grep -Eq '^[0-9a-f]{32}$'; then
    printf 'Error: expected exactly 32 hexadecimal characters (got: %s)\n' "$guid" >&2
    exit 2
  fi
  lines="${guid},DualShock 4,${ds4_buttons}${plat_suffix}"
else
  # Default DualShock 4 v2 & v1 Bluetooth mappings only (no other controllers).
  lines="050000004c050000cc09000000010000,DualShock 4,${ds4_buttons}${plat_suffix}
050000004c050000c405000000010000,DualShock 4,${ds4_buttons}${plat_suffix}"
fi

printf '%s\n' "$lines"

if [ "$dry_run" -eq 1 ]; then
  printf '\nDry run — did not write %s\n' "$db_path"
  exit 0
fi

db_dir=$(dirname "$db_path")
mkdir -p "$db_dir"
if [ -f "$db_path" ] && [ ! -f "${db_path}.bak" ]; then
  cp -p "$db_path" "${db_path}.bak"
fi
printf '%s\n' "$lines" > "$db_path"

printf '\nInstalled DualShock 4 mapping only to: %s\n' "$db_path"
printf 'No game, emulator, or shell dotfile was modified.\n'
if [ -z "$guid" ]; then
  printf 'Note: uses Sony DS4 v2/v1 Bluetooth GUIDs. If your phone reports a different SDL GUID, re-run:\n'
  printf '  sh "%s/.omnipad/omnipad-map.sh" YOUR_32_HEX_GUID\n' "$HOME"
fi
