#!/bin/sh
# Universal DualShock 4 SDL mapping helper for OmniPad.
# Pure POSIX shell — requires NO Python, NO libraries, NO extra installs.
# Stores everything strictly inside ~/.omnipad/ and never modifies any game,
# emulator (PCSX2, RPCS3, shadPS4, etc.), or shell dotfile.
#
# Hosted at: https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.sh
# Usage:
#   mkdir -p "$HOME/.omnipad" && curl -fsSL https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.sh -o "$HOME/.omnipad/omnipad-map.sh" && sh "$HOME/.omnipad/omnipad-map.sh"
#   sh ~/.omnipad/omnipad-map.sh YOUR_32_HEX_GUID
#   sh ~/.omnipad/omnipad-map.sh --dry-run YOUR_32_HEX_GUID

set -eu

db_path="${HOME}/.omnipad/gamecontrollerdb.txt"
pad_name="OmniPad DS4"
dry_run=0
guid=""

case "$(uname -s 2>/dev/null || printf 'Unknown')" in
  Darwin) platform="Mac OS X" ;;
  Linux) platform="Linux" ;;
  MINGW*|MSYS*|CYGWIN*) platform="Windows" ;;
  *) platform="" ;;
esac

usage() {
  cat <<'EOF'
Usage: sh omnipad-map.sh [options] [32-hex-SDL-GUID]

Options:
  --db PATH        Local output file (default: ~/.omnipad/gamecontrollerdb.txt)
  --platform TAG   SDL platform tag (default: auto-detected from OS)
  --name NAME      Controller display name (default: OmniPad DS4)
  --dry-run        Print the mapping without writing files
  -h, --help       Show this help
EOF
}

while [ "$#" -gt 0 ]; do
  case "$1" in
    --db)
      [ "$#" -ge 2 ] || { printf 'Error: --db requires a path\n' >&2; exit 2; }
      db_path="$2"; shift 2 ;;
    --platform)
      [ "$#" -ge 2 ] || { printf 'Error: --platform requires a value\n' >&2; exit 2; }
      platform="$2"; shift 2 ;;
    --name)
      [ "$#" -ge 2 ] || { printf 'Error: --name requires a value\n' >&2; exit 2; }
      pad_name="$2"; shift 2 ;;
    --dry-run)
      dry_run=1; shift ;;
    -h|--help)
      usage; exit 0 ;;
    -*)
      printf 'Error: unknown option: %s\n' "$1" >&2; exit 2 ;;
    *)
      if [ -z "$guid" ]; then guid="$1"; else
        printf 'Error: unexpected argument: %s\n' "$1" >&2; exit 2
      fi
      shift ;;
  esac
done

if [ -z "$guid" ]; then
  if [ ! -t 0 ]; then
    printf 'Error: pass your 32-character hex SDL joystick GUID as an argument.\n' >&2
    exit 2
  fi
  printf 'Enter your OmniPad 32-character hex SDL joystick GUID: '
  IFS= read -r guid
fi

# Strip surrounding whitespace and lowercase.
guid=$(printf '%s' "$guid" | tr -d '[:space:]' | tr 'A-F' 'a-f')
if ! printf '%s\n' "$guid" | grep -Eq '^[0-9a-f]{32}$'; then
  printf 'Error: expected exactly 32 hexadecimal characters (got: %s)\n' "$guid" >&2
  exit 2
fi

# Exact OmniPad DualShock 4 Report ID 0x01 mapping:
# b0=Square(x), b1=Cross(a), b2=Circle(b), b3=Triangle(y), b4=L1, b5=R1,
# b8=SELECT/Share(back), b9=START/Options(start), b10=L3, b11=R3, b12=HOME/PS(guide).
# Axes: X(a0)=LX, Y(a1)=LY, Z(a2)=RX, Rx(a3)=LT, Ry(a4)=RT, Rz(a5)=RY.
mapping="${guid},${pad_name},a:b1,b:b2,x:b0,y:b3,leftshoulder:b4,rightshoulder:b5,back:b8,start:b9,leftstick:b10,rightstick:b11,guide:b12,leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,"
if [ -n "$platform" ]; then
  mapping="${mapping}platform:${platform},"
fi

printf '\nUniversal DualShock 4 SDL mapping:\n%s\n' "$mapping"

if [ "$dry_run" -eq 1 ]; then
  printf '\nDry run — did not write %s\n' "$db_path"
  exit 0
fi

db_dir=$(dirname "$db_path")
env_path="${db_dir}/env.sh"
mkdir -p "$db_dir"

tmp_file=$(mktemp "${db_dir}/.omnipad-db.XXXXXX")
trap 'rm -f "$tmp_file"' EXIT HUP INT TERM

if [ -f "$db_path" ]; then
  if [ ! -f "${db_path}.bak" ]; then
    cp -p "$db_path" "${db_path}.bak"
    printf '\nBackup saved to: %s.bak\n' "$db_path"
  fi
  grep -vi "^${guid}," "$db_path" > "$tmp_file" || true
fi
printf '%s\n' "$mapping" >> "$tmp_file"
mv "$tmp_file" "$db_path"

# Escape single quotes safely for POSIX sh export lines.
esc_mapping=$(printf '%s' "$mapping" | sed "s/'/'\\\\''/g")
esc_db=$(printf '%s' "$db_path" | sed "s/'/'\\\\''/g")
cat > "$env_path" <<EOF
# Universal SDL mapping environment for OmniPad (source manually when needed).
export SDL_GAMECONTROLLERCONFIG='${esc_mapping}'
export SDL_GAMECONTROLLERCONFIG_FILE='${esc_db}'
EOF

printf 'Saved locally to: %s\n' "$db_path"
printf 'Env helper saved: %s\n' "$env_path"
printf '\nNo game or emulator files were modified.\n'
printf "To use with any SDL-compatible app, either import %s\n" "$db_path"
printf "or run: . '%s'\n" "$(printf '%s' "$env_path" | sed "s/'/'\\\\''/g")"
