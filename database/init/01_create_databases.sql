-- ============================================================================
-- BusConnect - Online Bus Ticket Reservation System
-- MySQL Workbench Initialization Script (Local MySQL Server 8.0+)
-- ============================================================================
-- Instructions:
--   1. Open MySQL Workbench and connect to your existing local MySQL Server
--      (Hostname: localhost, Port: 3306, Username: root).
--   2. Open this file (File -> Open SQL Script...) and click Execute (⚡).
--   3. All 6 microservice databases will be created using utf8mb4 collation.
--   4. Tables and initial seed data are automatically created & versioned
--      by Flyway migrations when each Spring Boot microservice starts.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS auth_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS user_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS bus_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS booking_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS payment_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS notification_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Verify databases were created
SHOW DATABASES LIKE '%_db';

-- Optional quick inspection helper queries (run after starting backend services):
-- USE auth_db;         SHOW TABLES;
-- USE user_db;         SHOW TABLES;
-- USE bus_db;          SHOW TABLES;
-- USE booking_db;      SHOW TABLES;
-- USE payment_db;      SHOW TABLES;
-- USE notification_db; SHOW TABLES;
