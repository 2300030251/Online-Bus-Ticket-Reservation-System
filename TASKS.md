# BusConnect — Local Development Task Tracker

- [x] Project directory layout (no cloud/Docker/deployment artifacts)
- [x] MySQL Workbench initialization SQL for 6 separate databases (`database/init/01_create_databases.sql`)
- [x] Verification SQL queries (`database/seed/01_verify_seed_data.sql`)
- [x] Eureka Discovery Server (`discovery-server` on `8761`)
- [x] Spring Cloud API Gateway (`api-gateway` on `8080`) with CORS & JWT filter
- [x] Auth Service (`auth-service` on `8081`, `auth_db`, Flyway, JWT, BCrypt, Kafka producer)
- [x] User Service (`user-service` on `8082`, `user_db`, Flyway, saved passengers, Kafka consumer)
- [x] Bus Service (`bus-service` on `8083`, `bus_db`, Flyway, operators/buses/routes/schedules/seats, pessimistic locking, demo data seeder)
- [x] Booking Service (`booking-service` on `8084`, `booking_db`, Flyway, GST, PNR, tiered cancellation refunds, Kafka producer & consumer)
- [x] Payment Service (`payment-service` on `8085`, `payment_db`, Flyway, simulated payment + failure toggle + auto refunds, Kafka producer & consumer)
- [x] Notification Service (`notification-service` on `8086`, `notification_db`, Flyway, Kafka consumer for all 7 domain topics)
- [x] React + Vite + Bootstrap 5 Frontend (`http://localhost:5173`) — 12 pages routed through API Gateway
- [x] JUnit 5 & Mockito tests across backend services
- [x] Postman collection & local environment (`postman/`)
- [x] Local Windows startup scripts (`scripts/`) & documentation (`docs/`, `README.md`)
- [x] Compile & test all backend services and build frontend (all 8 Maven modules + Vite production build verified!)
