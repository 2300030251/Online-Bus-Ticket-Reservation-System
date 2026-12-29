# Windows Local Setup Guide

## Prerequisites
- **Java 21+** (JDK 21 LTS recommended; also compiles cleanly on newer JDKs with `--release 21`)
- **Apache Maven 3.9+** (`mvn -version`)
- **Node.js 20+ & npm** (`node -v`, `npm -v`)
- **MySQL Server 8.0 & MySQL Workbench** running locally on `localhost:3306`
- **Apache Kafka** running locally on `localhost:9092` (see [KAFKA_WINDOWS_SETUP.md](KAFKA_WINDOWS_SETUP.md))

## 1. Initialize the 6 MySQL Databases
Open **MySQL Workbench**, connect to `localhost:3306` as `root`, open:
```
database/init/01_create_databases.sql
```
and click **Execute**. This creates:
`auth_db`, `user_db`, `bus_db`, `booking_db`, `payment_db`, `notification_db`.

Alternatively, from PowerShell:
```powershell
.\scripts\init-mysql.ps1
```

## 2. Set Your Local MySQL Password Environment Variable
In PowerShell (do **not** commit your password anywhere):
```powershell
$env:MYSQL_PASSWORD = "YOUR_EXISTING_MYSQL_ROOT_PASSWORD"
```

## 3. Start Apache Kafka (KRaft Mode)
```powershell
.\scripts\start-kafka.ps1
```

## 4. Install Frontend Dependencies
```powershell
cd frontend
npm install
cd ..
```

## 5. Start All Services
Either run the automated launcher:
```powershell
.\scripts\start-all.ps1
```
OR open separate terminals and start in this order:
1. `cd backend/discovery-server && mvn spring-boot:run` (wait until port `8761` is UP)
2. `cd backend/api-gateway && mvn spring-boot:run` (`8080`)
3. `cd backend/auth-service && mvn spring-boot:run` (`8081`)
4. `cd backend/user-service && mvn spring-boot:run` (`8082`)
5. `cd backend/bus-service && mvn spring-boot:run` (`8083`)
6. `cd backend/booking-service && mvn spring-boot:run` (`8084`)
7. `cd backend/payment-service && mvn spring-boot:run` (`8085`)
8. `cd backend/notification-service && mvn spring-boot:run` (`8086`)
9. `cd frontend && npm run dev` (`5173`)

> On first boot, **Flyway** creates all tables automatically and seeds 3 demo accounts plus 6 routes and 7 days of searchable bus schedules with live seat maps!

## 6. Demo Credentials
| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@busconnect.local` | `Admin@123` |
| Operator | `operator@busconnect.local` | `Operator@123` |
| Passenger | `passenger@busconnect.local` | `Passenger@123` |

## 7. Local URLs
- **Frontend UI:** http://localhost:5173
- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761
- **Swagger UI (Aggregated):** http://localhost:8080/swagger-ui.html
