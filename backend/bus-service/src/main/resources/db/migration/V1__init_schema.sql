CREATE TABLE IF NOT EXISTS bus_operators (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(140) NOT NULL UNIQUE,
    owner_email VARCHAR(160) NOT NULL,
    contact_email VARCHAR(160) NOT NULL,
    contact_phone VARCHAR(20),
    license_number VARCHAR(60),
    rating DECIMAL(2,1) NOT NULL DEFAULT 4.5,
    status VARCHAR(25) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS buses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id BIGINT NOT NULL,
    bus_number VARCHAR(40) NOT NULL UNIQUE,
    bus_name VARCHAR(120) NOT NULL,
    bus_type VARCHAR(40) NOT NULL,
    total_seats INT NOT NULL,
    deck_layout VARCHAR(20) NOT NULL DEFAULT 'SINGLE',
    amenities VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bus_operator FOREIGN KEY (operator_id) REFERENCES bus_operators(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_city VARCHAR(80) NOT NULL,
    destination_city VARCHAR(80) NOT NULL,
    distance_km INT NOT NULL,
    duration_minutes INT NOT NULL,
    boarding_points VARCHAR(500),
    dropping_points VARCHAR(500),
    UNIQUE KEY uq_route_cities (source_city, destination_city),
    INDEX idx_route_search (source_city, destination_city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bus_id BIGINT NOT NULL,
    route_id BIGINT NOT NULL,
    travel_date DATE NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    fare DECIMAL(10,2) NOT NULL,
    available_seats INT NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'SCHEDULED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_schedule_bus FOREIGN KEY (bus_id) REFERENCES buses(id),
    CONSTRAINT fk_schedule_route FOREIGN KEY (route_id) REFERENCES routes(id),
    INDEX idx_schedule_date_route (route_id, travel_date, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS seat_inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    deck VARCHAR(10) NOT NULL DEFAULT 'LOWER',
    seat_type VARCHAR(20) NOT NULL DEFAULT 'SEATER',
    row_index INT NOT NULL,
    col_index INT NOT NULL,
    fare DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    locked_by_pnr VARCHAR(40),
    locked_until TIMESTAMP NULL,
    UNIQUE KEY uq_schedule_seat (schedule_id, seat_number),
    CONSTRAINT fk_seat_schedule FOREIGN KEY (schedule_id) REFERENCES schedules(id) ON DELETE CASCADE,
    INDEX idx_seat_schedule (schedule_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
