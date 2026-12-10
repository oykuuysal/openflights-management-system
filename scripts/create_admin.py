import os
import hashlib
import base64
import getpass
import mysql.connector


ITERATIONS = 600000
SALT_LENGTH = 16
KEY_LENGTH = 32


def hash_password(password):

    salt = os.urandom(SALT_LENGTH)

    password_hash = hashlib.pbkdf2_hmac(
        "sha256",
        password.encode("utf-8"),
        salt,
        ITERATIONS,
        dklen=KEY_LENGTH
    )

    encoded_salt = base64.b64encode(salt).decode("utf-8")
    encoded_hash = base64.b64encode(password_hash).decode("utf-8")

    return (
        f"pbkdf2_sha256${ITERATIONS}$"
        f"{encoded_salt}${encoded_hash}"
    )


def main():

    print("OpenFlights - Administrator Account Setup")
    print("-----------------------------------------")

    db_password = os.environ.get("DB_PASSWORD")

    if not db_password:
        print("Please set the DB_PASSWORD environment variable.")
        return

    connection = None
    cursor = None

    try:

        connection = mysql.connector.connect(
            host="localhost",
            user="openflights_app",
            password=db_password,
            database="openflights"
        )

        cursor = connection.cursor()

        cursor.execute(
            "SELECT COUNT(*) FROM users WHERE role = %s",
            ("admin",)
        )

        if cursor.fetchone()[0] > 0:
            print("An administrator account already exists.")
            print("No changes were made.")
            return

        first_name = input("First name: ").strip()
        last_name = input("Last name: ").strip()
        username = input("Username: ").strip()
        email = input("Email: ").strip()

        if not all([first_name, last_name, username, email]):
            print("All account fields are required.")
            return

        password = getpass.getpass("Password: ")
        confirmation = getpass.getpass("Confirm password: ")

        if password != confirmation:
            print("Passwords do not match.")
            return

        if not 8 <= len(password) <= 128:
            print("Password must contain 8 to 128 characters.")
            return

        encoded_password = hash_password(password)

        query = """
            INSERT INTO users (
                first_name,
                last_name,
                username,
                email,
                password_hash,
                role,
                is_active
            )
            VALUES (%s, %s, %s, %s, %s, %s, %s)
        """

        cursor.execute(
            query,
            (
                first_name,
                last_name,
                username,
                email,
                encoded_password,
                "admin",
                1
            )
        )

        connection.commit()

        print("Administrator account created successfully!")

    except mysql.connector.Error as error:

        if connection is not None:
            connection.rollback()

        print(f"Database operation failed. Error code: {error.errno}")

    finally:

        if cursor is not None:
            cursor.close()

        if connection is not None:
            connection.close()


if __name__ == "__main__":
    main()