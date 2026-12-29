# BusConnect

BusConnect is a full-stack bus ticket reservation starter built with React, Spring Boot microservices, MySQL, Kafka, Eureka, an API Gateway, and JWT authentication.

## Run locally

Requirements: Docker Compose.

```sh
docker compose up --build
```

Open [http://localhost:5173](http://localhost:5173). The API Gateway is available at `http://localhost:8080` and the Eureka dashboard at `http://localhost:8761`.

Create an account, search trips by origin and destination, reserve seats, and view your bookings. The sample trip schedule is seeded the first time the booking service starts. The JWT secret in `docker-compose.yml` is for local development only; replace it before deploying.

## Services

- `frontend`: React/Vite reservation interface
- `api-gateway`: routes `/api/auth/**` and `/api/bookings/**`
- `auth-service`: registration, password hashing, login, and JWT issuance
- `booking-service`: trip search and JWT-protected booking management; persists to MySQL and publishes booking events to Kafka
- `discovery-service`: Eureka registry
- `mysql` and `kafka`: local infrastructure

The Spring services are a Maven multi-module build under `backend/`. To run the backend tests locally, use `cd backend && mvn test`.
