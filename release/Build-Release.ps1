$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
$fontDir = 'src/main/resources/fonts'
$required = @('LilitaOne.ttf','NunitoSans.ttf','LilitaOne-OFL.txt','NunitoSans-OFL.txt')
foreach ($name in $required) {
    if (!(Test-Path (Join-Path $fontDir $name))) {
        & ./scripts/Install-GameFonts.ps1
        break
    }
}
foreach ($name in $required) {
    if (!(Test-Path (Join-Path $fontDir $name))) { throw "Missing font resource: $name" }
}
& mvn clean package
if ($LASTEXITCODE -ne 0) { throw 'Maven build failed; release not created.' }
$jar = 'target/doodle-jump-adventure-1.0.0.jar'
if (!(Test-Path $jar)) { throw 'Executable JAR not found.' }
$dest = 'target/release-1.0.0'
New-Item -ItemType Directory -Force $dest | Out-Null
Copy-Item $jar "$dest/Doodle-Jump-Adventure.jar" -Force
Copy-Item release/Launch-Game.cmd,release/PLAYER-GUIDE.txt $dest -Force
Copy-Item levels,database $dest -Recurse -Force
$zip = 'target/Doodle-Jump-Adventure-v1.0.0.zip'
Compress-Archive -Path "$dest/*" -DestinationPath $zip -Force
$hash = (Get-FileHash $zip -Algorithm SHA256).Hash
"$hash  Doodle-Jump-Adventure-v1.0.0.zip" | Set-Content target/SHA256SUMS.txt -Encoding ascii
Write-Host "Created $zip and target/SHA256SUMS.txt" -ForegroundColor Green
