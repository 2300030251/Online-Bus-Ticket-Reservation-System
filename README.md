# 🚌 BusConnect – Online Bus Ticket Reservation System

**Connecting Cities, Connecting People.**

*Java Full Stack | Industrial Capstone Project | Wipro Internship*

---

## 🌐 Live Demo

- **Application:** Live demo link pending.
- **Source Code:** [GitHub Repository](https://github.com/2300030251/Online-Bus-Ticket-Reservation-System)

---

## 📖 Project Overview

BusConnect is an industry-oriented, full-stack online bus ticket reservation platform designed to simplify digital transportation services through a secure, modular and scalable microservices architecture.

The platform enables passengers to search for buses, check seat availability, reserve tickets, complete simulated payments and manage their travel bookings. It also provides dedicated interfaces for bus operators and administrators to manage transportation operations.

The application integrates modern frontend technologies, Spring Boot microservices, secure authentication, relational databases and event-driven communication to demonstrate practical enterprise software development.

---

## 🎯 Project Objectives

- Digitize the bus ticket reservation process.
- Provide an intuitive and responsive booking experience.
- Manage bus schedules, routes and seat availability efficiently.
- Implement secure authentication and role-based authorization.
- Enable asynchronous communication between independent microservices.
- Maintain reliable booking, payment and cancellation workflows.
- Demonstrate enterprise Java Full Stack development practices.

---

## ✨ Key Features

### Passenger Module
- User registration and secure authentication
- Bus search and availability checking
- Interactive seat selection
- Online ticket reservation
- PNR-based booking identification
- Simulated payment processing
- Booking history
- Ticket cancellation and refund management
- User profile management
- In-app notifications

### Bus Operator Module
- Bus fleet management
- Route management
- Trip scheduling
- Seat configuration
- Fare management
- Passenger booking management
- Operator dashboard

### Administrator Module
- User management
- Operator management
- Bus and route monitoring
- Booking management
- Payment and refund monitoring
- Role-based administrative access

---

## 🛠️ Technology Stack

| Category | Technologies |
| --- | --- |
| Frontend | React JS, Vite, HTML5, CSS3, Bootstrap 5 |
| Backend | Java 21, Spring Boot 3.4 |
| Architecture | Microservices Architecture |
| Database | MySQL 8 |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT, BCrypt, RBAC |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Event Streaming | Apache Kafka – KRaft |
| Database Migration | Flyway |
| API Documentation | Swagger/OpenAPI |
| API Testing | Postman |
| Unit Testing | JUnit 5, Mockito |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |

---

## 🏗️ System Architecture

BusConnect follows a distributed microservices architecture in which independent services handle specific business responsibilities.

The React frontend communicates with the backend through a centralized API Gateway. Netflix Eureka provides service discovery, while Apache Kafka supports asynchronous event-driven communication.

Each business microservice maintains its own MySQL database, promoting modularity, service independence and separation of responsibilities.

---

## ⚙️ Microservices

| Service | Responsibility |
| --- | --- |
| Discovery Server | Service registration and discovery |
| API Gateway | Centralized API routing and request authentication |
| Auth Service | Authentication, JWT and role management |
| User Service | User profiles and account management |
| Bus Service | Bus, route, schedule and seat management |
| Booking Service | Ticket reservations, PNR and cancellations |
| Payment Service | Simulated payments and refunds |
| Notification Service | Event-driven user notifications |

---

## 🔄 Reservation Workflow

1. Passenger registers and logs into the application.
2. Passenger searches for available buses.
3. The system retrieves relevant routes and schedules.
4. Passenger selects a bus and available seats.
5. Booking Service processes the reservation.
6. Payment Service handles the simulated transaction.
7. Kafka communicates payment and booking events.
8. Booking confirmation and PNR are generated.
9. Notification Service delivers the booking update.
10. Passenger manages the reservation through the dashboard.

---

## 🔐 Security Implementation

- Spring Security authentication
- JWT-based authorization
- BCrypt password hashing
- Role-based access control
- Protected REST API endpoints
- Input validation
- Centralized exception handling
- Environment-based credential configuration

---

## 🗄️ Database Architecture

The application follows a database-per-service architecture using six independent MySQL schemas.

| Database | Purpose |
| --- | --- |
| `auth_db` | Authentication and authorization |
| `user_db` | User and operator information |
| `bus_db` | Bus, route and schedule information |
| `booking_db` | Reservations and cancellations |
| `payment_db` | Payment transactions and refunds |
| `notification_db` | User notifications |

Flyway is used to manage database schema migrations.

---

## 📡 Event-Driven Communication

Apache Kafka enables asynchronous communication between business microservices.

The event-driven architecture supports:
- User registration events
- Booking confirmation events
- Payment processing events
- Ticket cancellation events
- Refund processing events
- Notification events

This approach promotes loose coupling between services and improves the maintainability of distributed business workflows.

---

## 📂 Project Structure

```text
BusConnect/
├── frontend/
├── backend/
│   ├── discovery-server/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── bus-service/
│   ├── booking-service/
│   ├── payment-service/
│   └── notification-service/
├── database/
├── docs/
├── postman/
├── scripts/
├── .env.example
├── .gitignore
├── TASKS.md
└── README.md
```

---

## 🧪 Testing and Quality Assurance

The project includes testing tools and resources for validating application functionality, REST APIs and business logic.

- JUnit 5
- Mockito
- Postman API collections
- Frontend build validation
- Authentication and authorization testing
- Booking workflow testing
- Payment workflow testing
- Database validation

---

## 📚 Project Documentation

The repository contains technical documentation covering:
- [System Architecture](docs/ARCHITECTURE.md)
- [REST API Reference](docs/API_REFERENCE.md)
- [Windows Local Setup Instructions](docs/WINDOWS_LOCAL_SETUP.md)
- [Apache Kafka Configuration (KRaft Mode)](docs/KAFKA_WINDOWS_SETUP.md)
- Database initialization and verification scripts (`database/`)
- Postman API collection and environment (`postman/`)

Detailed documentation is available in the `docs` directory.

---

## 🚀 Future Enhancements

- Integration with real payment gateways
- Live GPS-based bus tracking
- Mobile application development
- Dynamic fare management
- Advanced reporting and analytics
- Multilingual support
- AI-based travel recommendations

---

## 🎓 Industrial Capstone Project

BusConnect was developed as part of the **Wipro Java Full Stack Internship Capstone Project**, with an emphasis on practical software engineering, microservices architecture, secure application development, database management and event-driven systems.

---

## ⚠️ Disclaimer

The application is developed for industrial training and demonstration purposes. Payment transactions are simulated, and no actual financial transactions are processed.

---

**BusConnect – Connecting Cities, Connecting People.**

© 2026 BusConnect. All Rights Reserved.
