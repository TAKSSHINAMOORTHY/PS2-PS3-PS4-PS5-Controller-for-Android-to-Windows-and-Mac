# Installs ONLY DualShock 4 SDL controller mapping(s) into $HOME\.omnipad\gamecontrollerdb.txt.
# Pure built-in PowerShell — NO Python, NO libraries, NO extra installs, NO prompts.
# Never modifies PCSX2, RPCS3, shadPS4, Steam, the Windows Registry, or any game app.
#
# Usage:
#   & "$HOME\.omnipad\omnipad-map.ps1"
#   & "$HOME\.omnipad\omnipad-map.ps1" YOUR_32_HEX_GUID

[CmdletBinding()]
param(
    [Parameter(Position = 0)]
    [string]$Guid = "",
    [string]$Db = (Join-Path $HOME ".omnipad\gamecontrollerdb.txt"),
    [string]$Platform = "Windows",
    [switch]$DryRun
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$ds4Buttons = "a:b1,b:b2,x:b0,y:b3,leftshoulder:b4,rightshoulder:b5,back:b8,start:b9,leftstick:b10,rightstick:b11,guide:b12,leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,"
$platSuffix = if ([string]::IsNullOrWhiteSpace($Platform)) { "" } else { "platform:${Platform}," }

if (-not [string]::IsNullOrWhiteSpace($Guid)) {
    $cleanGuid = ($Guid -replace '\s+', '').ToLowerInvariant()
    if ($cleanGuid -notmatch '^[0-9a-f]{32}$') {
        Write-Error "Error: expected exactly 32 hexadecimal characters (got: $cleanGuid)"
        exit 2
    }
    $lines = @("$cleanGuid,DualShock 4,${ds4Buttons}${platSuffix}")
} else {
    # Default DualShock 4 v2 & v1 Bluetooth mappings only (no other controllers).
    $lines = @(
        "050000004c050000cc09000000010000,DualShock 4,${ds4Buttons}${platSuffix}"
        "050000004c050000c405000000010000,DualShock 4,${ds4Buttons}${platSuffix}"
    )
}

$lines | ForEach-Object { Write-Host $_ }

if ($DryRun) {
    Write-Host ""
    Write-Host "Dry run - did not write $Db"
    exit 0
}

$dbDir = Split-Path -Parent $Db
New-Item -ItemType Directory -Force -Path $dbDir | Out-Null
if ((Test-Path -LiteralPath $Db) -and (-not (Test-Path -LiteralPath "$Db.bak"))) {
    Copy-Item -LiteralPath $Db -Destination "$Db.bak" -Force
}
Set-Content -LiteralPath $Db -Value $lines -Encoding UTF8

Write-Host ""
Write-Host "Installed DualShock 4 mapping only to: $Db"
Write-Host "No game, emulator, registry key, or profile was modified."
if ([string]::IsNullOrWhiteSpace($Guid)) {
    Write-Host "Note: uses Sony DS4 v2/v1 Bluetooth GUIDs. If your phone reports a different SDL GUID, re-run:"
    Write-Host "  & `"$HOME\.omnipad\omnipad-map.ps1`" YOUR_32_HEX_GUID"
}
