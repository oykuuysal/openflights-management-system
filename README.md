# ✈️ OpenFlights Management System

## Project Overview

OpenFlights Management System is a database-driven web application developed as a Database Management Systems term project.

The application provides a centralized platform for exploring and managing global aviation data, including airports, airlines, aircraft models, countries and international flight routes.

It also includes secure authentication, role-based authorization and personalized favorite route management.

The system uses historical OpenFlights datasets and does not provide real-time flight tracking.

---

## Main Features

- Interactive dashboard with database statistics
- Global flight map illustration
- Airport management
- Airline management
- Aircraft management
- Country management
- Flight route management
- Route–aircraft associations
- User management
- Personalized favorite routes
- Search and pagination
- Secure login and logout
- Role-based access control
- Input validation and database constraints

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | Web application framework |
| Spring Security | Authentication and authorization |
| Spring MVC | Application architecture |
| JDBC | Database connectivity |
| MySQL | Relational database management |
| Thymeleaf | Server-side HTML templates |
| HTML5 | User interface structure |
| CSS3 | User interface styling |
| Python | Dataset preparation and import |
| Maven | Dependency and build management |
| Git and GitHub | Version control |

---

## Database Overview

The database contains historical aviation information imported from the OpenFlights datasets.

| Entity | Imported Records |
|---|---:|
| Airports | 7,698 |
| Airlines | 6,162 |
| Flight Routes | 67,663 |
| Aircraft Models | 246 |
| Countries | 261 |

User accounts and favorite routes are managed dynamically through the application.

---

## Database Design

The main database tables represent the following entities:

- Airports
- Airlines
- Aircraft
- Countries
- Routes
- Route–Aircraft Associations
- Users
- Favorite Routes

The relational database design uses primary keys, foreign keys, unique constraints and check constraints to maintain data integrity.

Many-to-many relationships are implemented through associative tables.

Prepared statements are used for database operations to reduce the risk of SQL injection.

### Database Relationships

- Countries and airports
- Countries and user accounts
- Airlines and flight routes
- Airports and departure routes
- Airports and arrival routes
- Routes and aircraft models
- Users and favorite routes
- Flight routes and favorite routes

The route–aircraft association implements a many-to-many relationship between flight routes and aircraft models.

---

## Application Architecture

The application follows a layered architecture.

```text
User Interface
      |
Thymeleaf Templates
      |
Spring MVC Controllers
      |
Repository Layer
      |
JDBC
      |
MySQL Database
```

Controllers process HTTP requests and manage application logic.

Repositories execute SQL queries and communicate with the MySQL database.

Spring Security manages authentication, authorization and session security.

---

## User Roles and Permissions

The system supports two user roles: Administrator and User.

| Feature | Administrator | User |
|---|:---:|:---:|
| View Dashboard | Yes | Yes |
| Browse Airports | Yes | Yes |
| Browse Airlines | Yes | Yes |
| Browse Aircraft | Yes | Yes |
| Browse Countries | Yes | Yes |
| Browse Routes | Yes | Yes |
| Search Aviation Data | Yes | Yes |
| Manage Aviation Data | Yes | No |
| Manage Users | Yes | No |
| Manage Route–Aircraft Associations | Yes | No |
| Create Favorite Routes | Yes | Yes |
| Edit Own Favorites | Yes | Yes |
| Delete Own Favorites | Yes | Yes |
| Manage All Users' Favorites | Yes | No |

---

## Security Features

The application implements the following security mechanisms:

- Spring Security authentication
- Role-based authorization
- PBKDF2-HMAC-SHA256 password hashing
- 600,000 password hashing iterations
- Randomly generated individual salts
- CSRF protection
- Prepared SQL statements
- Server-side input validation
- Favorite route ownership verification
- Session invalidation during logout
- Database passwords supplied through environment variables

Normal users can access and manage only their own favorite routes.

Administrators can manage all favorite routes and user accounts.

Database credentials and default user passwords are not included in the source code intended for publication.

---

## CRUD Operations

Create, Read, Update and Delete operations are implemented for the following modules:

| Module | Create | Read | Update | Delete |
|---|:---:|:---:|:---:|:---:|
| Airports | ✓ | ✓ | ✓ | ✓ |
| Airlines | ✓ | ✓ | ✓ | ✓ |
| Aircraft | ✓ | ✓ | ✓ | ✓ |
| Countries | ✓ | ✓ | ✓ | ✓ |
| Routes | ✓ | ✓ | ✓ | ✓ |
| Users | ✓ | ✓ | ✓ | ✓ |
| Favorite Routes | ✓ | ✓ | ✓ | ✓ |

Access to these operations depends on the authenticated user's role.

---

## Favorite Route Management

Users can save flight routes to organize their future travel plans.

Each favorite route can contain:

- Favorite name
- Flight route
- Travel purpose
- Planned travel date
- Priority level
- Personal notes

Duplicate favorite routes for the same user are prevented through a unique database constraint.

Favorite route priorities must be between 1 and 5.

Ownership verification is implemented at both the controller and repository levels.

---

## User Interface

The application provides a consistent aviation-themed interface featuring:

- A global flight map illustration
- A centralized navigation menu
- Dynamic database statistics
- Searchable data tables
- Pagination
- Data management forms
- Role-aware navigation
- Login and logout functionality
- Personal favorite route management
- Success and error notifications

The global flight map is an illustrative design element and does not represent live aircraft positions.

---

## Project Structure

```text
openflights-management-system/
│
├── backend/
│   ├── .mvn/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           ├── static/
│   │           │   ├── style.css
│   │           │   └── global-flight-map.png
│   │           ├── templates/
│   │           └── application.properties
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── data/
│   ├── airports.dat
│   ├── airlines.dat
│   ├── countries.dat
│   ├── planes.dat
│   └── routes.dat
│
├── scripts/
│   ├── import_data.py
│   └── create_admin.py
│
├── sql/
│   └── schema.sql
│
├── .gitignore
└── README.md
```

---

## Installation and Setup

### Prerequisites

Install the following software before running the application:

- Java 21
- Maven
- MySQL Server
- Python 3
- MySQL Connector for Python
- Git

### 1. Clone the Repository

Clone this repository using its GitHub URL and navigate to the project directory.

```bash
git clone https://github.com/oykuuysal/openflights-management-system.git
```

```bash
cd openflights-management-system
```

### 2. Initialize the Database

Start MySQL Server and connect using an administrative MySQL account.

Create the database if it does not already exist:

```sql
CREATE DATABASE IF NOT EXISTS openflights;
```

Select the database:

```sql
USE openflights;
```

Execute the SQL commands provided in:

```text
sql/schema.sql
```

The schema file defines the database tables, relationships and constraints.

Create a dedicated MySQL application user:

```sql
CREATE USER 'openflights_app'@'localhost'
IDENTIFIED BY 'REPLACE_WITH_YOUR_OWN_PASSWORD';
```

Replace the placeholder with a strong password of your choice.

Grant the required database permissions:

```sql
GRANT SELECT, INSERT, UPDATE, DELETE
ON openflights.*
TO 'openflights_app'@'localhost';
```

### 3. Install Python Dependencies

Create a Python virtual environment:

```bash
python3 -m venv venv
```

Activate the environment on macOS or Linux:

```bash
source venv/bin/activate
```

Install the required Python package:

```bash
python3 -m pip install mysql-connector-python
```

### 4. Configure Database Credentials

The backend uses the following database configuration:

```properties
db.url=jdbc:mysql://localhost:3306/openflights
db.username=openflights_app
db.password=${DB_PASSWORD}
```

Set the DB_PASSWORD environment variable to the password of the configured MySQL application account.

For macOS using zsh:

```bash
read -rs 'DB_PASSWORD?MySQL password: '; export DB_PASSWORD
```

Enter your MySQL application account password when prompted.

The password will not be displayed on the screen.

The environment variable must be available in the terminal used to run the Python scripts and Spring Boot application.

Database credentials must not be committed to the repository.

### 5. Import the Dataset

From the project root directory, execute:

```bash
python3 scripts/import_data.py
```

The Python script imports the historical aviation datasets into the MySQL database.

Run this process against a newly initialized database.

### 6. Create the Initial Administrator Account

After initializing the database and importing the datasets, create the first administrator account using:

```bash
python3 scripts/create_admin.py
```

Make sure the DB_PASSWORD environment variable is configured before running the script.

The script prompts for the following information:

- First name
- Last name
- Username
- Email address
- Password
- Password confirmation

Passwords are hashed using PBKDF2-HMAC-SHA256 with 600,000 iterations and a randomly generated salt.

If an administrator account already exists, the script does not create another account.

No default login password is required.

### 7. Start the Application

Navigate to the backend directory:

```bash
cd backend
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

### 8. Open the Application

Open the following address in a web browser:

http://localhost:8080

Log in using the administrator account created during the setup process.

Additional user accounts can be created through the User Management page.

---

## Testing

The application was manually tested for the following scenarios:

| Test Scenario | Result |
|---|---|
| Database connectivity | Passed |
| Airport CRUD operations | Passed |
| Airline CRUD operations | Passed |
| Aircraft CRUD operations | Passed |
| Country CRUD operations | Passed |
| Route CRUD operations | Passed |
| User CRUD operations | Passed |
| Favorite route CRUD operations | Passed |
| Search functionality | Passed |
| Pagination | Passed |
| Foreign key constraints | Passed |
| Unique constraints | Passed |
| Favorite route priority validation | Passed |
| Route–aircraft associations | Passed |
| Login and logout | Passed |
| Role-based page access | Passed |
| Personalized favorite route listing | Passed |
| Access restriction to another user's favorite editing page | Passed |
| User-specific favorite search | Passed |
| Navigation between application pages | Passed |

These tests verified the main functional requirements of the application.

Direct unauthorized POST request testing and comprehensive automated security and performance testing were outside the completed testing scope.

The final Python setup scripts were checked for syntax errors. A complete fresh-installation test remains to be performed.

---

## Dataset Source

The historical aviation datasets are obtained from OpenFlights.

Website: https://openflights.org/data

The datasets include information about:

- Airports
- Airlines
- Aircraft models
- Countries
- International and domestic flight routes

The datasets are subject to their original licensing and attribution requirements.

The application is intended for educational use and does not provide real-time aviation information.

---

## Academic Purpose

This project was developed for educational purposes to demonstrate:

- Relational database design
- Entity relationships
- SQL queries and database operations
- Database normalization
- Primary and foreign key constraints
- Many-to-many relationships
- Database connectivity
- CRUD application development
- Web application architecture
- Authentication and authorization
- Secure user management

---

**OpenFlights Management System | Database Term Project**
