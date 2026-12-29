# Compiles and runs JUnit/Mockito unit tests for all 8 backend microservices
$RootDir = Split-Path -Parent $PSScriptRoot
$BackendDir = Join-Path $RootDir "backend"

Push-Location $BackendDir
try {
    Write-Host "Running Maven clean test across all BusConnect modules..." -ForegroundColor Cyan
    mvn clean test
} finally {
    Pop-Location
}
