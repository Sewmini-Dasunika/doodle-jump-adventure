$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dest = Join-Path $root 'src/main/resources/fonts'
New-Item -ItemType Directory -Path $dest -Force | Out-Null
$base = 'https://raw.githubusercontent.com/google/fonts/main/ofl'
$files = @{
 'LilitaOne.ttf' = "$base/lilitaone/LilitaOne-Regular.ttf"
 'NunitoSans.ttf' = "$base/nunitosans/NunitoSans%5BYTLC%2Copsz%2Cwdth%2Cwght%5D.ttf"
 'LilitaOne-OFL.txt' = "$base/lilitaone/OFL.txt"
 'NunitoSans-OFL.txt' = "$base/nunitosans/OFL.txt"
}
foreach ($name in $files.Keys) {
  Invoke-WebRequest -Uri $files[$name] -OutFile (Join-Path $dest $name)
}
Write-Host 'Game fonts and licenses downloaded. Rebuild with mvn clean package.'
