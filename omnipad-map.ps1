# Universal DualShock 4 SDL mapping helper for OmniPad (Windows).
# Pure built-in PowerShell — requires NO Python, NO libraries, NO extra installs.
# Stores everything strictly inside $HOME\.omnipad\ and never modifies any game,
# emulator (PCSX2, RPCS3, shadPS4, Steam, etc.), registry key, or PowerShell profile.
#
# Hosted at: https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.ps1
# Usage:
#   & "$HOME\.omnipad\omnipad-map.ps1"
#   & "$HOME\.omnipad\omnipad-map.ps1" -Guid YOUR_32_HEX_GUID
#   & "$HOME\.omnipad\omnipad-map.ps1" -DryRun -Guid YOUR_32_HEX_GUID

[CmdletBinding()]
param(
    [Parameter(Position = 0)]
    [string]$Guid = "",
    [string]$Db = (Join-Path $HOME ".omnipad\gamecontrollerdb.txt"),
    [string]$Platform = "Windows",
    [string]$Name = "OmniPad DS4",
    [switch]$DryRun
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($Guid)) {
    $Guid = Read-Host "Enter your OmniPad 32-character hex SDL joystick GUID"
}

$cleanGuid = ($Guid -replace '\s+', '').ToLowerInvariant()
if ($cleanGuid -notmatch '^[0-9a-f]{32}$') {
    Write-Error "Error: expected exactly 32 hexadecimal characters (got: $cleanGuid)"
    exit 2
}

# Exact OmniPad DualShock 4 Report ID 0x01 mapping:
# b0=Square(x), b1=Cross(a), b2=Circle(b), b3=Triangle(y), b4=L1, b5=R1,
# b8=SELECT/Share(back), b9=START/Options(start), b10=L3, b11=R3, b12=HOME/PS(guide).
# Axes: X(a0)=LX, Y(a1)=LY, Z(a2)=RX, Rx(a3)=LT, Ry(a4)=RT, Rz(a5)=RY.
$mapping = "$cleanGuid,$Name,a:b1,b:b2,x:b0,y:b3,leftshoulder:b4,rightshoulder:b5,back:b8,start:b9,leftstick:b10,rightstick:b11,guide:b12,leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,"
if (-not [string]::IsNullOrWhiteSpace($Platform)) {
    $mapping = "${mapping}platform:${Platform},"
}

Write-Host ""
Write-Host "Universal DualShock 4 SDL mapping:"
Write-Host $mapping

if ($DryRun) {
    Write-Host ""
    Write-Host "Dry run - did not write $Db"
    exit 0
}

$dbDir = Split-Path -Parent $Db
$envPs1 = Join-Path $dbDir "env.ps1"
$envCmd = Join-Path $dbDir "env.cmd"
New-Item -ItemType Directory -Force -Path $dbDir | Out-Null

$lines = @()
if (Test-Path -LiteralPath $Db) {
    $backup = "$Db.bak"
    if (-not (Test-Path -LiteralPath $backup)) {
        Copy-Item -LiteralPath $Db -Destination $backup -Force
        Write-Host ""
        Write-Host "Backup saved to: $backup"
    }
    $prefix = "$cleanGuid,"
    $lines = @(Get-Content -LiteralPath $Db -Encoding UTF8 | Where-Object {
        $null -ne $_ -and -not $_.ToLowerInvariant().StartsWith($prefix)
    })
}
$lines += $mapping
Set-Content -LiteralPath $Db -Value $lines -Encoding UTF8

# Escape single quotes for PowerShell single-quoted strings.
$escMapping = $mapping.Replace("'", "''")
$escDb = $Db.Replace("'", "''")
$ps1Content = @(
    "# Universal SDL mapping environment for OmniPad (dot-source manually when needed)."
    "`$env:SDL_GAMECONTROLLERCONFIG = '$escMapping'"
    "`$env:SDL_GAMECONTROLLERCONFIG_FILE = '$escDb'"
)
Set-Content -LiteralPath $envPs1 -Value $ps1Content -Encoding UTF8

# Also generate a Command Prompt helper for cmd.exe users.
$cmdContent = @(
    "@echo off"
    "rem Universal SDL mapping environment for OmniPad (call manually when needed)."
    "set ""SDL_GAMECONTROLLERCONFIG=$mapping"""
    "set ""SDL_GAMECONTROLLERCONFIG_FILE=$Db"""
)
Set-Content -LiteralPath $envCmd -Value $cmdContent -Encoding ASCII

Write-Host "Saved locally to: $Db"
Write-Host "PowerShell env:   $envPs1"
Write-Host "CMD env helper:   $envCmd"
Write-Host ""
Write-Host "No game, emulator, registry, or profile files were modified."
Write-Host "To use with any SDL-compatible app, either import $Db"
Write-Host "or run in PowerShell: . `"$envPs1`""
