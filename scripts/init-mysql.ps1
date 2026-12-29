# Executes the MySQL initialization script against your existing local MySQL Server 8.0
param(
    [string]$MysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
)

$RootDir = Split-Path -Parent $PSScriptRoot
$InitSql = Join-Path $RootDir "database\init\01_create_databases.sql"

if (-not (Test-Path $MysqlExe)) {
    $cmd = Get-Command mysql -ErrorAction SilentlyContinue
    if ($cmd) { $MysqlExe = $cmd.Source }
    else {
        Write-Host "mysql.exe not found. Please run database\init\01_create_databases.sql directly in MySQL Workbench." -ForegroundColor Yellow
        exit 1
    }
}

Write-Host "Creating the 6 BusConnect databases in local MySQL (you will be prompted for root password)..." -ForegroundColor Cyan
Get-Content $InitSql | & $MysqlExe -h localhost -P 3306 -u root -p
Write-Host "Done! Databases created." -ForegroundColor Green
