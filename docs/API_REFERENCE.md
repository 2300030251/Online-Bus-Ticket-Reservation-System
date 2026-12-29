# BusConnect REST API Reference

All client requests go through the **Spring Cloud API Gateway** at `http://localhost:8080/api`.

## Auth Service (`/api/auth`)
- `POST /api/auth/register` — Public. Creates `PASSENGER` or `OPERATOR` account; publishes `user.registered`.
- `POST /api/auth/login` — Public. Returns `{ accessToken, refreshToken, tokenType, expiresInMs, user }`.
- `POST /api/auth/refresh` — Public. Rotates refresh token.
- `POST /api/auth/logout` — Authenticated. Revokes refresh token.
- `GET /api/auth/me` — Authenticated. Returns current account.
- `POST /api/auth/change-password` — Authenticated.
- `GET /api/auth/admin/users` — `ADMIN`.
- `PATCH /api/auth/admin/users/{id}/status` — `ADMIN`.

## User Service (`/api/users`)
- `GET /api/users/me` — Authenticated. Fetches or auto-creates user profile.
- `PUT /api/users/me` — Authenticated. Updates profile details.
- `GET /api/users/me/passengers` — Authenticated. Lists saved co-passengers.
- `POST /api/users/me/passengers` — Authenticated. Adds saved passenger.
- `DELETE /api/users/me/passengers/{id}` — Authenticated.
- `GET /api/users` — `ADMIN`. Lists all user profiles.

## Bus Service (`/api/buses`, `/api/routes`, `/api/schedules`, `/api/operators`)
- `GET /api/buses/cities` — Public. Distinct cities list.
- `GET /api/schedules/search?source=&destination=&date=&busType=` — Public.
- `GET /api/schedules/{id}` — Public.
- `GET /api/schedules/{id}/seats` — Public. Full deck seat layout & live status.
- `POST /api/schedules/{id}/seats/lock` — Authenticated (used by Booking Service).
- `POST /api/schedules/{id}/seats/confirm` — Authenticated.
- `POST /api/schedules/{id}/seats/release` — Authenticated.
- `GET|POST /api/operators` — `OPERATOR`, `ADMIN`.
- `GET|POST|PUT|DELETE /api/buses` — `OPERATOR`, `ADMIN`.
- `GET /api/routes` (Public), `POST /api/routes` (`OPERATOR`, `ADMIN`).
- `GET|POST /api/schedules`, `PATCH /api/schedules/{id}/status` — `OPERATOR`, `ADMIN`.

## Booking Service (`/api/bookings`)
- `POST /api/bookings` — Authenticated. Locks seats, adds 5% GST, generates PNR, publishes `booking.created`.
- `GET /api/bookings/my` — Authenticated.
- `GET /api/bookings/pnr/{pnr}` — Public PNR verification.
- `POST /api/bookings/{id}/confirm` — Authenticated. Confirms seats & publishes `booking.confirmed`.
- `POST /api/bookings/{id}/cancel` — Owner or `ADMIN`. Releases seats, calculates tiered refund, publishes `booking.cancelled`.
- `GET /api/bookings` — `OPERATOR`, `ADMIN`.

## Payment Service (`/api/payments`)
- `POST /api/payments/process` — Authenticated. Supports `UPI`, `CREDIT_CARD`, `DEBIT_CARD`, `NET_BANKING`, `WALLET` + `simulateFailure` demo toggle. Publishes `payment.completed` / `payment.failed`.
- `POST /api/payments/refund` — `ADMIN`. Publishes `refund.processed`.
- `GET /api/payments/my` — Authenticated.
- `GET /api/payments` — `OPERATOR`, `ADMIN`.

## Notification Service (`/api/notifications`)
- `GET /api/notifications/my` — Authenticated.
- `GET /api/notifications/my/unread-count` — Authenticated.
- `PATCH /api/notifications/{id}/read` — Authenticated.
- `PATCH /api/notifications/my/read-all` — Authenticated.
- `GET /api/notifications` — `ADMIN`.
