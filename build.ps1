$ErrorActionPreference = 'Stop'
$java = Get-Command java -ErrorAction SilentlyContinue
if (-not $java) { throw 'Java was not found. Install a 64-bit JDK 21.' }
$version = (& java -version 2>&1 | Out-String)
if ($version -notmatch '21\.') { throw "This project requires JDK 21. Detected: $version" }
$gradle = Get-Command gradle -ErrorAction SilentlyContinue
if (-not $gradle) { throw 'Gradle was not found. Install Gradle and reopen PowerShell, then run .\build.ps1.' }
& gradle --no-daemon clean build
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }
Write-Host "Build complete. JAR output: $PWD\build\libs" -ForegroundColor Green
