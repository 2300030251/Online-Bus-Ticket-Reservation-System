# BusConnect — System Architecture (Local Microservices)

```mermaid
flowchart LR
    UI["React + Vite + Bootstrap 5\n(localhost:5173)"] --> GW["Spring Cloud API Gateway\n(localhost:8080)"]
    GW -.-> EUR["Eureka Discovery Server\n(localhost:8761)"]

    GW --> AUTH["Auth Service (8081)\nauth_db"]
    GW --> USER["User Service (8082)\nuser_db"]
    GW --> BUS["Bus Service (8083)\nbus_db"]
    GW --> BOOK["Booking Service (8084)\nbooking_db"]
    GW --> PAY["Payment Service (8085)\npayment_db"]
    GW --> NOTIF["Notification Service (8086)\nnotification_db"]

    BOOK -->|"REST: Lock / Confirm / Release Seats"| BUS

    AUTH -.->|"user.registered"| K["Apache Kafka\n(localhost:9092 KRaft)"]
    K -.-> USER
    K -.-> NOTIF

    BOOK -.->|"booking.created / confirmed / cancelled"| K
    PAY -.->|"payment.completed / failed / refund.processed"| K
    K -.-> PAY
    K -.-> BOOK
```

## Microservices & Databases

| Service | Port | MySQL Database | Responsibility |
| --- | --- | --- | --- |
| `discovery-server` | `8761` | — | Netflix Eureka Service Registry |
| `api-gateway` | `8080` | — | Routing, CORS, JWT Validation & Swagger Aggregator |
| `auth-service` | `8081` | `auth_db` | Register, Login, BCrypt, JWT Issuance & Refresh Rotation, Admin Account Control |
| `user-service` | `8082` | `user_db` | Profiles, Saved Co-Passengers, Kafka `user.registered` Consumer |
| `bus-service` | `8083` | `bus_db` | Operators, Buses, Routes, Schedules, Seat Map & Pessimistic Locking |
| `booking-service` | `8084` | `booking_db` | Booking Creation, GST Calculation, PNR Generation, Cancellation & Tiered Refund Policy |
| `payment-service` | `8085` | `payment_db` | Simulated Payment Processing (UPI/Card/NetBanking/Wallet) & Refunds |
| `notification-service` | `8086` | `notification_db` | Kafka Consumer for In-App / Email / SMS Notification Log |

## Security Model
- Stateless **JWT (HS256)** issued by `auth-service` with access + refresh tokens.
- **API Gateway** verifies Bearer tokens on protected routes and forwards `X-User-Id`, `X-User-Email`, and `X-User-Role`.
- Every downstream microservice also validates JWT tokens independently and enforces `@PreAuthorize` role checks (`PASSENGER`, `OPERATOR`, `ADMIN`).
- Passwords are stored exclusively as **BCrypt** hashes.
