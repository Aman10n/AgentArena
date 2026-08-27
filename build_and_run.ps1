$ErrorActionPreference = "Stop"

$projectDir = $PSScriptRoot
if (-not $projectDir) {
    $projectDir = (Get-Location).Path
}

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Error "Maven is required. Install Maven 3.8+ and ensure 'mvn' is on PATH."
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Error "Java 17+ is required and must be available on PATH."
}

Push-Location $projectDir
try {
    Write-Host "[1/2] Building and testing Agent Arena..." -ForegroundColor Cyan
    & mvn --batch-mode --no-transfer-progress clean verify
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed with exit code $LASTEXITCODE."
    }

    Write-Host "[2/2] Launching Agent Arena..." -ForegroundColor Green
    & java -jar "target/agent-arena.jar"
    if ($LASTEXITCODE -ne 0) {
        throw "Agent Arena exited with code $LASTEXITCODE."
    }
}
finally {
    Pop-Location
}
