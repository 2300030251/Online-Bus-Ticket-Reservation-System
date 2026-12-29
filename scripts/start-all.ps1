# BusConnect Local Startup Script (Windows PowerShell)
# Usage:
#   $env:MYSQL_PASSWORD = "your_mysql_root_password"
#   .\scripts\start-all.ps1

param(
    [string]$MysqlPassword = $env:MYSQL_PASSWORD,
    [switch]$SkipFrontend
)

$ErrorActionPreference = "Stop"
$RootDir = Split-Path -Parent $PSScriptRoot
$BackendDir = Join-Path $RootDir "backend"
$FrontendDir = Join-Path $RootDir "frontend"

if (-not $MysqlPassword) {
    $SecurePwd = Read-Host "Enter your existing local MySQL root password" -AsSecureString
    $BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($SecurePwd)
    $MysqlPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)
}

$env:MYSQL_PASSWORD = $MysqlPassword
$env:KAFKA_BOOTSTRAP_SERVERS = "localhost:9092"
$env:EUREKA_SERVER_URL = "http://localhost:8761/eureka/"

Write-Host "Starting BusConnect Microservices on localhost..." -ForegroundColor Cyan

$services = @(
    @{ Name = "discovery-server"; Port = 8761; Delay = 10 },
    @{ Name = "api-gateway";      Port = 8080; Delay = 5 },
    @{ Name = "auth-service";     Port = 8081; Delay = 4 },
    @{ Name = "user-service";     Port = 8082; Delay = 3 },
    @{ Name = "bus-service";      Port = 8083; Delay = 4 },
    @{ Name = "booking-service";  Port = 8084; Delay = 3 },
    @{ Name = "payment-service";  Port = 8085; Delay = 3 },
    @{ Name = "notification-service"; Port = 8086; Delay = 2 }
)

foreach ($svc in $services) {
    $svcPath = Join-Path $BackendDir $svc.Name
    Write-Host "Launching $($svc.Name) (port $($svc.Port))..." -ForegroundColor Green
    $cmd = "`$env:MYSQL_PASSWORD='$MysqlPassword'; `$env:KAFKA_BOOTSTRAP_SERVERS='localhost:9092'; cd '$svcPath'; mvn spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd -WindowStyle Normal
    Start-Sleep -Seconds $svc.Delay
}

if (-not $SkipFrontend) {
    Write-Host "Launching React Frontend (http://localhost:5173)..." -ForegroundColor Yellow
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$FrontendDir'; npm run dev" -WindowStyle Normal
}

Write-Host "`nAll BusConnect services launched!" -ForegroundColor Cyan
Write-Host "  Frontend:         http://localhost:5173"
Write-Host "  API Gateway:      http://localhost:8080"
Write-Host "  Eureka Dashboard: http://localhost:8761"
Write-Host "  Swagger UI:       http://localhost:8080/swagger-ui.html"
