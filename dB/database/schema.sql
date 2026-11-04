CREATE TABLE IF NOT EXISTS countries (
    country_id SERIAL PRIMARY KEY,
    country_name VARCHAR(100) NOT NULL,
    iso_code VARCHAR(10),
    continent VARCHAR(50),
    currency VARCHAR(10),
    phone_code VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS airports (
    airport_id INT PRIMARY KEY,
    airport_name VARCHAR(150) NOT NULL,
    city VARCHAR(100),
    iata_code VARCHAR(10),
    latitude DECIMAL(10, 6),
    longitude DECIMAL(10, 6),
    country_id INT,
    CONSTRAINT fk_airports_country FOREIGN KEY (country_id) REFERENCES countries(country_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS airlines (
    airline_id INT PRIMARY KEY,
    airline_name VARCHAR(150) NOT NULL,
    alias VARCHAR(100),
    iata_code VARCHAR(10),
    icao_code VARCHAR(10),
    callsign VARCHAR(100),
    country_id INT,
    CONSTRAINT fk_airlines_country FOREIGN KEY (country_id) REFERENCES countries(country_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS airplanes (
    airplane_id SERIAL PRIMARY KEY,
    airplane_name VARCHAR(100) NOT NULL,
    iata_code VARCHAR(10),
    icao_code VARCHAR(10),
    manufacturer VARCHAR(100),
    engine_type VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS routes (
    route_id SERIAL PRIMARY KEY,
    airline_id INT,
    source_airport_id INT,
    dest_airport_id INT,
    codeshare CHAR(1),
    stops INT DEFAULT 0,
    equipment VARCHAR(50),
    CONSTRAINT fk_routes_airline FOREIGN KEY (airline_id) REFERENCES airlines(airline_id) ON DELETE CASCADE,
    CONSTRAINT fk_routes_source FOREIGN KEY (source_airport_id) REFERENCES airports(airport_id) ON DELETE CASCADE,
    CONSTRAINT fk_routes_dest FOREIGN KEY (dest_airport_id) REFERENCES airports(airport_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    role VARCHAR(20) DEFAULT 'user'
);