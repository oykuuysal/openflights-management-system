# OpenFlights Database Design

## Project Overview

The OpenFlights Management System is a database-driven
web application developed for the Database Systems course.

The project uses the OpenFlights dataset to manage
airports, airlines, aircraft, and flight routes.

## Database Management System

PostgreSQL

Database connectivity will be implemented using JDBC.

SQL queries will be written manually without ORM frameworks.

## Main Tables

### 1. Airports

Stores information about airports worldwide.

Primary Key:
- airport_id

Non-Key Columns:
- name
- city
- country
- iata_code
- icao_code
- latitude
- longitude
- altitude
- timezone

### 2. Airlines

Stores information about airline companies.

Primary Key:
- airline_id

Non-Key Columns:
- name
- alias
- iata_code
- icao_code
- callsign
- country
- active
- website

### 3. Aircraft

Stores information about aircraft types.

Primary Key:
- aircraft_id

Non-Key Columns:
- name
- iata_code
- icao_code
- manufacturer
- category
- passenger_capacity
- range_km

### 4. Users

Stores application user information.

Primary Key:
- user_id

Non-Key Columns:
- username
- email
- password_hash
- full_name
- created_at
- role
- account_status

### 5. Routes

Stores flight route information.

Primary Key:
- route_id

Foreign Keys:
- airline_id -> airlines.airline_id
- source_airport_id -> airports.airport_id
- destination_airport_id -> airports.airport_id

Other Columns:
- codeshare
- stops
- equipment
- distance_km
- estimated_duration_minutes
- notes
- is_active

### 6. Saved Routes

Stores flight routes saved by application users.

Primary Key:
- saved_route_id

Foreign Keys:
- user_id -> users.user_id
- source_airport_id -> airports.airport_id
- destination_airport_id -> airports.airport_id

Other Columns:
- route_name
- notes
- created_at
- updated_at
- is_active
- preference_level

## Database Relationships

- One airline can have multiple routes.
- One airport can be connected to multiple routes.
- One user can save multiple routes.
- Each saved route belongs to one user.

## CRUD Operations

Each main table will support:

- CREATE: Insert new records.
- READ: Retrieve records.
- UPDATE: Modify existing records.
- DELETE: Remove records.

CRUD operations will be implemented using SQL statements
through JDBC.

## Dataset Source

OpenFlights

https://openflights.org/data

The following files will be used:

- airports.dat
- airlines.dat
- routes.dat
- planes.dat

Some additional columns and tables are planned
to support application functionality.

## Development Status

Phase 1: Database schema design

Status: Initial design completed.

Data import, CRUD operations, and web interface
development are planned for later phases.