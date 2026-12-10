USE openflights;

-- 1. Countries Table

CREATE TABLE IF NOT EXISTS countries (
    country_id INT AUTO_INCREMENT PRIMARY KEY,
    country_name VARCHAR(150) NOT NULL,
    iso_code CHAR(2),
    dafif_code VARCHAR(10),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);


-- 2. Airports Table

CREATE TABLE IF NOT EXISTS airports (
    airport_id INT PRIMARY KEY,
    airport_name VARCHAR(255) NOT NULL,
    city VARCHAR(150),
    country_id INT,
    iata_code CHAR(3),
    icao_code CHAR(4),
    latitude DOUBLE,
    longitude DOUBLE,
    altitude INT,
    timezone_offset DECIMAL(4,2),
    dst CHAR(1),
    timezone_name VARCHAR(100),
    airport_type VARCHAR(50),
    source VARCHAR(100),

    FOREIGN KEY (country_id)
        REFERENCES countries(country_id)
);


-- 3. Airlines Table

CREATE TABLE IF NOT EXISTS airlines (
    airline_id INT PRIMARY KEY,
    airline_name VARCHAR(255) NOT NULL,
    alias VARCHAR(255),
    iata_code VARCHAR(10),
    icao_code VARCHAR(10),
    callsign VARCHAR(150),
    country_id INT,
    active CHAR(1),

    FOREIGN KEY (country_id)
        REFERENCES countries(country_id)
);


-- 4. Aircraft Table

CREATE TABLE IF NOT EXISTS aircraft (
    aircraft_id INT AUTO_INCREMENT PRIMARY KEY,
    aircraft_name VARCHAR(255) NOT NULL,
    iata_code VARCHAR(10),
    icao_code VARCHAR(10),
    manufacturer VARCHAR(150),
    passenger_capacity INT,
    aircraft_category VARCHAR(100),
    description TEXT,

    CHECK (passenger_capacity > 0)
);


-- 5. Routes Table

CREATE TABLE IF NOT EXISTS routes (
    route_id INT AUTO_INCREMENT PRIMARY KEY,
    airline_id INT,
    source_airport_id INT,
    destination_airport_id INT,
    airline_code VARCHAR(10),
    source_airport_code VARCHAR(10),
    destination_airport_code VARCHAR(10),
    codeshare CHAR(1),
    stops INT DEFAULT 0,
    equipment VARCHAR(255),

    FOREIGN KEY (airline_id)
        REFERENCES airlines(airline_id),

    FOREIGN KEY (source_airport_id)
        REFERENCES airports(airport_id),

    FOREIGN KEY (destination_airport_id)
        REFERENCES airports(airport_id),

    CHECK (stops >= 0)
);


-- 6. Route Aircraft Junction Table

CREATE TABLE IF NOT EXISTS route_aircraft (
    route_id INT NOT NULL,
    aircraft_id INT NOT NULL,

    PRIMARY KEY (route_id, aircraft_id),

    FOREIGN KEY (route_id)
        REFERENCES routes(route_id)
        ON DELETE CASCADE,

    FOREIGN KEY (aircraft_id)
        REFERENCES aircraft(aircraft_id)
        ON DELETE CASCADE
);


-- 7. Users Table

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('admin', 'user') DEFAULT 'user',
    country_id INT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (country_id)
        REFERENCES countries(country_id)
        ON DELETE SET NULL
);


-- 8. Favorite Routes Table

CREATE TABLE IF NOT EXISTS favorite_routes (
    favorite_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    route_id INT NOT NULL,
    favorite_name VARCHAR(150),
    notes TEXT,
    priority INT DEFAULT 3,
    travel_purpose VARCHAR(100),
    planned_travel_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE (user_id, route_id),

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (route_id)
        REFERENCES routes(route_id)
        ON DELETE CASCADE,

    CHECK (priority BETWEEN 1 AND 5)
);