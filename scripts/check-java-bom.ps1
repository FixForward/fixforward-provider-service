param(
    [switch]$Fix
)

$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot

$javaDirectories = @(
    (Join-Path $repoRoot "src\main\java"),
    (Join-Path $repoRoot "src\test\java")
)

$bomFiles = @()

foreach ($directory in $javaDirectories) {

    if (-not (Test-Path $directory)) {
        continue
    }

    Get-ChildItem -Path $directory -Filter "*.java" -File -Recurse |
        ForEach-Object {

            $file = $_
            $bytes = [System.IO.File]::ReadAllBytes($file.FullName)

            $hasBom = (
                $bytes.Length -ge 3 -and
                $bytes[0] -eq 0xEF -and
                $bytes[1] -eq 0xBB -and
                $bytes[2] -eq 0xBF
            )

            if ($hasBom) {
                $bomFiles += $file.FullName

                if ($Fix) {
                    $cleanBytes = $bytes[3..($bytes.Length - 1)]

                    [System.IO.File]::WriteAllBytes(
                        $file.FullName,
                        $cleanBytes
                    )

                    Write-Host "FIXED BOM: $($file.FullName)" -ForegroundColor Yellow
                }
                else {
                    Write-Host "BOM FOUND: $($file.FullName)" -ForegroundColor Red
                }
            }
        }
}

if ($bomFiles.Count -gt 0 -and -not $Fix) {

    Write-Host "`nJava files contain UTF-8 BOM markers." -ForegroundColor Red
    Write-Host "Run the automatic repair:" -ForegroundColor Yellow
    Write-Host ".\scripts\check-java-bom.ps1 -Fix" -ForegroundColor Cyan

    exit 1
}

if ($Fix) {
    Write-Host "`nBOM repair scan completed." -ForegroundColor Green
}
else {
    Write-Host "`nJava BOM scan passed." -ForegroundColor Green
}

exit 0