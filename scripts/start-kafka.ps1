# Starts Apache Kafka locally in KRaft mode (no ZooKeeper required)
param(
    [string]$KafkaHome = "C:\kafka"
)

$ServerProps = Join-Path $KafkaHome "config\kraft\server.properties"
if (-not (Test-Path $ServerProps)) {
    $ServerProps = Join-Path $KafkaHome "config\server.properties"
}

if (-not (Test-Path $ServerProps)) {
    Write-Host "Kafka installation not found at $KafkaHome." -ForegroundColor Red
    Write-Host "Please follow docs\KAFKA_WINDOWS_SETUP.md to download and configure Kafka in KRaft mode." -ForegroundColor Yellow
    exit 1
}

$StartBat = Join-Path $KafkaHome "bin\windows\kafka-server-start.bat"
Write-Host "Starting Apache Kafka (KRaft) from $KafkaHome..." -ForegroundColor Cyan
& $StartBat $ServerProps
