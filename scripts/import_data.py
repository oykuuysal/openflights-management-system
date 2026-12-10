import os
import csv
from pathlib import Path
from collections import defaultdict
import mysql.connector


# Data folder
DATA_DIR = Path(__file__).resolve().parent.parent / "data"


# Database connection
connection = mysql.connector.connect(
    host="localhost",
    user="openflights_app",
    password=os.environ["DB_PASSWORD"],
    database="openflights"
)

cursor = connection.cursor()

print("Successfully connected to OpenFlights database!")


# Clean missing values
def clean(value):
    value = value.strip()

    if value in ("", "\\N"):
        return None

    return value


# Check whether table contains data
def has_data(table_name):

    allowed_tables = {
        "countries",
        "airports",
        "airlines",
        "aircraft",
        "routes",
        "route_aircraft"
    }

    if table_name not in allowed_tables:
        raise ValueError("Invalid table name")

    cursor.execute(f"SELECT COUNT(*) FROM {table_name}")

    return cursor.fetchone()[0] > 0


# Read CSV files
def read_data(filename):

    with open(
        DATA_DIR / filename,
        encoding="utf-8",
        newline=""
    ) as file:

        yield from csv.reader(file)


# Get country IDs
def get_countries():

    cursor.execute("""
        SELECT country_id, country_name
        FROM countries
    """)

    return {
        name.strip().casefold(): country_id
        for country_id, name in cursor.fetchall()
    }


# Insert records in batches
def insert_records(query, records):

    for i in range(0, len(records), 500):

        cursor.executemany(
            query,
            records[i:i + 500]
        )

    connection.commit()


# 1. Import Countries
def import_countries():

    if has_data("countries"):
        print("Countries already contains data. Import skipped.")
        return

    query = """
        INSERT INTO countries (
            country_name,
            iso_code,
            dafif_code
        )
        VALUES (%s, %s, %s)
    """

    records = []

    for row in read_data("countries.dat"):

        records.append((
            clean(row[0]),
            clean(row[1]),
            clean(row[2])
        ))

    insert_records(query, records)

    print(f"Countries imported: {len(records)}")


# 2. Import Airports
def import_airports():

    if has_data("airports"):
        print("Airports already contains data. Import skipped.")
        return

    countries = get_countries()

    query = """
        INSERT INTO airports (
            airport_id,
            airport_name,
            city,
            country_id,
            iata_code,
            icao_code,
            latitude,
            longitude,
            altitude,
            timezone_offset,
            dst,
            timezone_name,
            airport_type,
            source
        )
        VALUES (
            %s, %s, %s, %s, %s, %s, %s,
            %s, %s, %s, %s, %s, %s, %s
        )
    """

    records = []
    unmatched = set()

    for row in read_data("airports.dat"):

        country_name = clean(row[3])

        country_id = countries.get(
            country_name.casefold()
        ) if country_name else None

        if country_name and country_id is None:
            unmatched.add(country_name)

        records.append((
            int(row[0]),
            clean(row[1]),
            clean(row[2]),
            country_id,
            clean(row[4]),
            clean(row[5]),
            clean(row[6]),
            clean(row[7]),
            clean(row[8]),
            clean(row[9]),
            clean(row[10]),
            clean(row[11]),
            clean(row[12]),
            clean(row[13])
        ))

    insert_records(query, records)

    print(f"Airports imported: {len(records)}")
    print("Unmatched airport countries:", sorted(unmatched))


# 3. Import Airlines
def import_airlines():

    if has_data("airlines"):
        print("Airlines already contains data. Import skipped.")
        return

    countries = get_countries()

    query = """
        INSERT INTO airlines (
            airline_id,
            airline_name,
            alias,
            iata_code,
            icao_code,
            callsign,
            country_id,
            active
        )
        VALUES (
            %s, %s, %s, %s,
            %s, %s, %s, %s
        )
    """

    records = []
    unmatched = set()

    for row in read_data("airlines.dat"):

        country_name = clean(row[6])

        country_id = countries.get(
            country_name.casefold()
        ) if country_name else None

        if country_name and country_id is None:
            unmatched.add(country_name)

        records.append((
            int(row[0]),
            clean(row[1]),
            clean(row[2]),
            clean(row[3]),
            clean(row[4]),
            clean(row[5]),
            country_id,
            clean(row[7])
        ))

    insert_records(query, records)

    print(f"Airlines imported: {len(records)}")
    print("Unmatched airline countries:", sorted(unmatched))


# 4. Import Aircraft
def import_aircraft():

    if has_data("aircraft"):
        print("Aircraft already contains data. Import skipped.")
        return

    query = """
        INSERT INTO aircraft (
            aircraft_name,
            iata_code,
            icao_code
        )
        VALUES (%s, %s, %s)
    """

    records = []

    for row in read_data("planes.dat"):

        records.append((
            clean(row[0]),
            clean(row[1]),
            clean(row[2])
        ))

    insert_records(query, records)

    print(f"Aircraft imported: {len(records)}")


# Validate foreign key IDs
def valid_id(value, valid_ids):

    value = clean(value)

    if value is None:
        return None

    try:
        value = int(value)
    except ValueError:
        return None

    if value in valid_ids:
        return value

    return None


# 5. Import Routes
def import_routes():

    if has_data("routes"):
        print("Routes already contains data. Import skipped.")
        return

    cursor.execute("SELECT airline_id FROM airlines")

    airline_ids = {
        row[0] for row in cursor.fetchall()
    }

    cursor.execute("SELECT airport_id FROM airports")

    airport_ids = {
        row[0] for row in cursor.fetchall()
    }

    query = """
        INSERT INTO routes (
            airline_id,
            source_airport_id,
            destination_airport_id,
            airline_code,
            source_airport_code,
            destination_airport_code,
            codeshare,
            stops,
            equipment
        )
        VALUES (
            %s, %s, %s,
            %s, %s, %s,
            %s, %s, %s
        )
    """

    records = []

    missing_airlines = 0
    missing_sources = 0
    missing_destinations = 0

    for row in read_data("routes.dat"):

        airline_id = valid_id(row[1], airline_ids)

        source_id = valid_id(row[3], airport_ids)

        destination_id = valid_id(row[5], airport_ids)

        if airline_id is None:
            missing_airlines += 1

        if source_id is None:
            missing_sources += 1

        if destination_id is None:
            missing_destinations += 1

        records.append((
            airline_id,
            source_id,
            destination_id,
            clean(row[0]),
            clean(row[2]),
            clean(row[4]),
            clean(row[6]),
            int(clean(row[7]) or 0),
            clean(row[8])
        ))

    insert_records(query, records)

    print(f"Routes imported: {len(records)}")

    print(f"Missing airline references: {missing_airlines}")

    print(f"Missing source airports: {missing_sources}")

    print(f"Missing destination airports: {missing_destinations}")


# 6. Import Route Aircraft relationships
def import_route_aircraft():

    if has_data("route_aircraft"):
        print("Route aircraft already contains data. Import skipped.")
        return

    cursor.execute("""
        SELECT aircraft_id, iata_code
        FROM aircraft
        WHERE iata_code IS NOT NULL
    """)

    aircraft_codes = defaultdict(set)

    for aircraft_id, code in cursor.fetchall():

        aircraft_codes[code.strip().upper()].add(aircraft_id)

    cursor.execute("""
        SELECT route_id, equipment
        FROM routes
        WHERE equipment IS NOT NULL
    """)

    routes = cursor.fetchall()

    records = set()
    unmatched_codes = set()
    ambiguous_codes = set()

    for route_id, equipment in routes:

        for code in equipment.split():

            code = code.strip().upper()

            matches = aircraft_codes.get(code, set())

            if len(matches) == 1:

                aircraft_id = next(iter(matches))

                records.add((
                    route_id,
                    aircraft_id
                ))

            elif len(matches) > 1:

                ambiguous_codes.add(code)

            else:

                unmatched_codes.add(code)

    query = """
        INSERT INTO route_aircraft (
            route_id,
            aircraft_id
        )
        VALUES (%s, %s)
    """

    insert_records(query, sorted(records))

    print(f"Route aircraft relationships imported: {len(records)}")

    print("Unmatched aircraft codes:", sorted(unmatched_codes))

    print("Ambiguous aircraft codes:", sorted(ambiguous_codes))


# Run import
try:

    import_countries()
    import_airports()
    import_airlines()
    import_aircraft()
    import_routes()
    import_route_aircraft()

    print("Data import completed successfully!")

except Exception:

    connection.rollback()
    raise

finally:

    cursor.close()
    connection.close()