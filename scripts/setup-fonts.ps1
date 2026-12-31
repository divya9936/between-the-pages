$ErrorActionPreference = 'Stop'

Write-Host 'Satoshi is provided by Indian Type Foundry through Fontshare.'
Write-Host 'Review the ITF Free Font License at https://www.fontshare.com/fonts/satoshi before continuing.'
$accepted = Read-Host 'Have you reviewed and agree to the license terms? (y/N)'
if ($accepted -notmatch '^(y|yes)$') {
    Write-Error 'Font setup cancelled. Review the license and rerun this script if you agree.'
    exit 1
}

$fontDirectory = Join-Path $PSScriptRoot '..\app\src\main\res\font'
$fontDirectory = [System.IO.Path]::GetFullPath($fontDirectory)
New-Item -ItemType Directory -Path $fontDirectory -Force | Out-Null

$fonts = @(
    @{ Name = 'satoshi_regular.ttf'; Url = 'https://cdn.fontshare.com/wf/TTX2Z3BF3P6Y5BQT3IV2VNOK6FL22KUT/7QYRJOI3JIMYHGY6CH7SOIFRQLZOLNJ6/KFIAZD4RUMEZIYV6FQ3T3GP5PDBDB6JY.ttf' },
    @{ Name = 'satoshi_medium.ttf'; Url = 'https://cdn.fontshare.com/wf/P2LQKHE6KA6ZP4AAGN72KDWMHH6ZH3TA/ZC32TK2P7FPS5GFTL46EU6KQJA24ZYDB/7AHDUZ4A7LFLVFUIFSARGIWCRQJHISQP.ttf' },
    @{ Name = 'satoshi_bold.ttf'; Url = 'https://cdn.fontshare.com/wf/LAFFD4SDUCDVQEXFPDC7C53EQ4ZELWQI/PXCT3G6LO6ICM5I3NTYENYPWJAECAWDD/GHM6WVH6MILNYOOCXHXB5GTSGNTMGXZR.ttf' }
)

foreach ($font in $fonts) {
    $destination = Join-Path $fontDirectory $font.Name
    if (-not (Test-Path $destination)) {
        Invoke-WebRequest -Uri $font.Url -OutFile $destination
    }

    $signature = [System.IO.File]::ReadAllBytes($destination) | Select-Object -First 4
    if ($signature.Length -lt 4 -or $signature[0] -ne 0 -or $signature[1] -ne 1 -or $signature[2] -ne 0 -or $signature[3] -ne 0) {
        Remove-Item $destination -Force -ErrorAction SilentlyContinue
        throw "Downloaded font '$($font.Name)' is not a valid TrueType font. Check Fontshare and try again."
    }

    Write-Host "Ready: $($font.Name)"
}

Write-Host 'Satoshi fonts are ready. You can now sync and build the Android app.'
