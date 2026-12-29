# Apache Kafka Local Setup on Windows (KRaft Mode)

BusConnect uses **Apache Kafka** on `localhost:9092` for asynchronous event-driven communication across microservices (without ZooKeeper, using **KRaft mode**).

## Step 1: Download & Extract Apache Kafka
1. Download Apache Kafka 3.7+ or 3.8+ binary (Scala 2.13) from:
   https://kafka.apache.org/downloads
2. Extract it to a short path with **no spaces**, e.g.:
   ```
   C:\kafka
   ```

## Step 2: Configure Log Directory (KRaft)
Open `C:\kafka\config\kraft\server.properties` (or `config\server.properties` on Kafka 4.x) in a text editor and set:
```properties
log.dirs=C:/kafka/kraft-combined-logs
listeners=PLAINTEXT://localhost:9092,CONTROLLER://localhost:9093
advertised.listeners=PLAINTEXT://localhost:9092
auto.create.topics.enable=true
```
(Notice forward slashes `C:/kafka/...` prevent Windows escape issues.)

## Step 3: Format Kafka Storage (One-Time Only)
Open **Command Prompt** or **PowerShell** in `C:\kafka`:
```powershell
cd C:\kafka
.\bin\windows\kafka-storage.bat random-uuid
```
Copy the generated UUID, then run:
```powershell
.\bin\windows\kafka-storage.bat format -t <YOUR_UUID> -c .\config\kraft\server.properties
```

## Step 4: Start Apache Kafka Broker
```powershell
cd C:\kafka
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
```
Or simply run our helper script from the BusConnect project root:
```powershell
.\scripts\start-kafka.ps1
```
Keep that terminal open while using BusConnect.

## Step 5: Verify Topics (Optional)
In a second terminal:
```powershell
cd C:\kafka
.\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
```
BusConnect automatically creates these topics when services connect:
- `user.registered`
- `booking.created`
- `booking.confirmed`
- `booking.cancelled`
- `payment.completed`
- `payment.failed`
- `refund.processed`

## Watch Live Kafka Events During Your Demo
```powershell
.\bin\windows\kafka-console-consumer.bat --topic booking.confirmed --from-beginning --bootstrap-server localhost:9092
.\bin\windows\kafka-console-consumer.bat --topic payment.completed --from-beginning --bootstrap-server localhost:9092
.\bin\windows\kafka-console-consumer.bat --topic refund.processed --from-beginning --bootstrap-server localhost:9092
```
