# BusConnect — Online Bus Ticket Reservation System (Local Only)

A complete **Java Full Stack Microservices** application built with **React JS (Vite + Bootstrap 5)**, **Spring Boot 3.4 / Java 21**, **MySQL 8**, **Spring Security + JWT**, **Netflix Eureka**, **Spring Cloud API Gateway**, **Apache Kafka (KRaft)**, **Flyway**, **Swagger/OpenAPI**, and **JUnit 5 + Mockito** — engineered to run **100% locally on Windows** for demonstration.

> **No cloud deployment, no Docker app deployment, no Kubernetes, no CI/CD pipelines.** Everything runs directly on `localhost`.

## Architecture Overview
- **Frontend:** http://localhost:5173 (`React + Vite + Bootstrap 5 + React Router + Axios`)
- **API Gateway:** http://localhost:8080 (`Spring Cloud Gateway`)
- **Discovery Server:** http://localhost:8761 (`Netflix Eureka`)
- **Auth Service:** http://localhost:8081 (`auth_db`)
- **User Service:** http://localhost:8082 (`user_db`)
- **Bus Service:** http://localhost:8083 (`bus_db`)
- **Booking Service:** http://localhost:8084 (`booking_db`)
- **Payment Service:** http://localhost:8085 (`payment_db`)
- **Notification Service:** http://localhost:8086 (`notification_db`)
- **Apache Kafka:** `localhost:9092` (KRaft mode)
- **Swagger UI:** http://localhost:8080/swagger-ui.html

## Quick Start on Windows
1. **Create the 6 MySQL databases** by executing [`database/init/01_create_databases.sql`](database/init/01_create_databases.sql) in **MySQL Workbench**.
2. **Configure & start Apache Kafka** in KRaft mode — see [`docs/KAFKA_WINDOWS_SETUP.md`](docs/KAFKA_WINDOWS_SETUP.md) or run `.\scripts\start-kafka.ps1`.
3. **Install frontend packages:**
   ```powershell
   cd frontend
   npm install
   ```
4. **Launch all backend microservices + frontend:**
   ```powershell
   $env:MYSQL_PASSWORD = "YOUR_EXISTING_MYSQL_ROOT_PASSWORD"
   .\scripts\start-all.ps1
   ```
5. Open **http://localhost:5173** and sign in with any demo account:
   - **Passenger:** `passenger@busconnect.local` / `Passenger@123`
   - **Operator:** `operator@busconnect.local` / `Operator@123`
   - **Admin:** `admin@busconnect.local` / `Admin@123`

## Project Structure
```
BusConnect/
├── frontend/                  # React + Vite + Bootstrap 5 UI (port 5173)
├── backend/
│   ├── pom.xml                # Maven multi-module parent (Java 21)
│   ├── discovery-server/      # Eureka Server (8761)
│   ├── api-gateway/           # Spring Cloud Gateway + JWT Filter (8080)
│   ├── auth-service/          # Auth, JWT, BCrypt, Kafka Producer (8081)
│   ├── user-service/          # Profiles, Saved Passengers, Kafka Consumer (8082)
│   ├── bus-service/           # Operators, Buses, Routes, Schedules, Seats (8083)
│   ├── booking-service/       # Bookings, PNR, GST, Cancellation Refunds (8084)
│   ├── payment-service/       # Simulated Payments & Auto Refunds (8085)
│   └── notification-service/  # Kafka-Driven Notification Inbox (8086)
├── database/
│   ├── init/                  # MySQL Workbench DB creation script
│   └── seed/                  # Verification queries
├── scripts/                   # PowerShell local runner scripts
├── postman/                   # Postman collection + localhost environment
├── docs/                      # Architecture, API Reference, Windows & Kafka Guides
├── .env.example
├── .gitignore
├── TASKS.md
└── README.md
```

## Documentation
- [Windows Local Setup Guide](docs/WINDOWS_LOCAL_SETUP.md)
- [Apache Kafka KRaft Windows Setup](docs/KAFKA_WINDOWS_SETUP.md)
- [System Architecture](docs/ARCHITECTURE.md)
- [REST API Reference](docs/API_REFERENCE.md)

## Testing
- **Backend unit tests:** `cd backend && mvn test` (or `.\scripts\test-backend.ps1`)
- **Frontend build check:** `cd frontend && npm run build`
- **Postman:** Import `postman/BusConnect.postman_collection.json` and `postman/BusConnect.local.postman_environment.json`.
