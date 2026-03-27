[CmdletBinding(SupportsShouldProcess = $true, ConfirmImpact = "Medium")]
param(
    [string]$SystemDir = (Join-Path $env:WINDIR "System32"),
    [switch]$Force
)

$ErrorActionPreference = "Stop"

function Test-IsAdministrator {
    $identity = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = New-Object Security.Principal.WindowsPrincipal($identity)
    return $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
}

function Test-IsWindowsProtectedPath {
    param(
        [Parameter(Mandatory = $true)]
        [string]$PathToCheck
    )

    $fullPath = [System.IO.Path]::GetFullPath($PathToCheck)
    $windowsPath = [System.IO.Path]::GetFullPath($env:WINDIR)
    return $fullPath.StartsWith($windowsPath, [System.StringComparison]::OrdinalIgnoreCase)
}

if ((-not (Test-IsAdministrator)) -and (Test-IsWindowsProtectedPath -PathToCheck $SystemDir)) {
    $argList = @(
        "-ExecutionPolicy", "Bypass",
        "-File", "`"$PSCommandPath`"",
        "-SystemDir", "`"$SystemDir`""
    )

    if ($Force.IsPresent) {
        $argList += "-Force"
    }
    if ($WhatIfPreference) {
        $argList += "-WhatIf"
    }

    Write-Warning "Administrator rights are required to modify: $SystemDir"
    Write-Host "Requesting elevation (UAC)..."
    Start-Process -FilePath "powershell.exe" -Verb RunAs -ArgumentList $argList | Out-Null
    return
}

function Remove-IfExists {
    param(
        [Parameter(Mandatory = $true)]
        [string]$PathToRemove,
        [switch]$Recurse
    )

    if (-not (Test-Path -LiteralPath $PathToRemove)) {
        Write-Host "Skip (not found): $PathToRemove"
        return
    }

    if ($PSCmdlet.ShouldProcess($PathToRemove, "Remove")) {
        try {
            Remove-Item -LiteralPath $PathToRemove -Force:$Force -Recurse:$Recurse
            Write-Host "Removed: $PathToRemove"
        } catch {
            if ($_.CategoryInfo.Category -eq "PermissionDenied") {
                throw "Access denied while removing '$PathToRemove'. Run script as Administrator."
            }
            throw
        }
    }
}

$scrPath = Join-Path $SystemDir "FixByteScreensaver.scr"
$appDir = Join-Path $SystemDir "app"
$runtimeDir = Join-Path $SystemDir "runtime"
$cfgMarker = Join-Path $appDir "FixByteScreensaver.cfg"

Write-Host "Uninstall target: $SystemDir"

Remove-IfExists -PathToRemove $scrPath

# Only remove app/runtime when app marker belongs to this screensaver.
if (Test-Path -LiteralPath $cfgMarker) {
    Remove-IfExists -PathToRemove $appDir -Recurse
    Remove-IfExists -PathToRemove $runtimeDir -Recurse
} else {
    Write-Warning "Marker not found: $cfgMarker"
    Write-Warning "app/runtime were not removed to avoid deleting unrelated files."
}

Write-Host "Uninstall completed."

