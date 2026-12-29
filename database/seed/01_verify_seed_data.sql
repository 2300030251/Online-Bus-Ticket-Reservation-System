-- ============================================================================
-- BusConnect - Optional Manual Reference Seed Overview
-- ============================================================================
-- NOTE: BusConnect automatically runs Flyway migrations (V1__init_schema.sql
-- and V2__seed_data.sql) and idempotent startup seeders when each Spring Boot
-- microservice boots against the 6 databases created by:
--   database/init/01_create_databases.sql
--
-- You DO NOT need to run this script manually for normal startup.
-- It provides convenient verification queries to inspect seeded demo data
-- in MySQL Workbench after starting the backend services.
--
-- Demo Accounts (seeded automatically by auth-service & user-service):
--   Admin:     admin@busconnect.local     / Admin@123
--   Operator:  operator@busconnect.local  / Operator@123
--   Passenger: passenger@busconnect.local / Passenger@123
-- ============================================================================

-- Check Auth accounts
SELECT id, email, full_name, role, active, created_at FROM auth_db.users;

-- Check User profiles
SELECT id, auth_user_id, full_name, email, phone, role FROM user_db.user_profiles;

-- Check Bus Operators, Buses, Routes & Schedules
SELECT id, company_name, contact_email, status FROM bus_db.bus_operators;
SELECT id, bus_number, bus_name, bus_type, total_seats, active FROM bus_db.buses;
SELECT id, source_city, destination_city, distance_km, duration_minutes FROM bus_db.routes;
SELECT id, bus_id, route_id, travel_date, departure_time, fare, available_seats, status
FROM bus_db.schedules
ORDER BY travel_date, departure_time;

-- Check Bookings, Payments & Notifications
SELECT id, pnr, user_email, schedule_id, total_amount, status, payment_status, created_at
FROM booking_db.bookings
ORDER BY created_at DESC;

SELECT id, booking_id, pnr, transaction_ref, amount, payment_method, status, refund_amount
FROM payment_db.payments
ORDER BY created_at DESC;

SELECT id, user_email, event_type, channel, title, is_read, created_at
FROM notification_db.notifications
ORDER BY created_at DESC;
