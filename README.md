# Inventory and Stock Management System (ISMS)

Software Quality Engineering - Team Project

## Project Overview

ISMS is a web-based Inventory and Stock Management System
developed as part of the Software Quality Engineering course
at Sukkur IBA University.

The application manages products, inventory, stock movements,
sales, users and reports. The project also demonstrates software
quality practices through requirements analysis, software design,
automated testing, defect tracking and quality measurement.

## Project Objectives

- Manage products and inventory efficiently.
- Maintain stock movement records.
- Record sales and update inventory quantities.
- Provide role-based access to system functionality.
- Generate inventory and sales reports.
- Apply Software Quality Engineering practices.
- Maintain testing evidence and quality documentation.

## Main Features

- Login and logout
- Session-based authentication
- Role-based authorization
- User management
- Product management
- Product searching and filtering
- Stock-in and stock-out
- Stock adjustment
- Stock movement history
- Low-stock alerts
- Sales management
- Sales receipts
- Personal sales history
- Dashboard and analytics
- Inventory and sales reports
- Printable reports
- Responsive user interface

## User Roles

| Role | Responsibilities |
|---|---|
| Owner | User administration and system management |
| Manager | Product, stock, sales and report management |
| Staff | Product viewing, sales creation and personal sales history |

## Technology Stack

### Frontend

- React
- JavaScript
- Vite
- Tailwind CSS
- Axios
- React Router
- Lucide React
- Recharts

### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- REST APIs
- Maven Wrapper

### Database

- MySQL
- Flyway migrations

### Testing and Quality Assurance

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- Spring Security Test
- Selenium WebDriver
- Python
- pytest
- pytest-html
- JaCoCo
- ESLint
- Git and GitHub
- GitHub Actions

## System Architecture

The application follows a layered architecture.

```mermaid
flowchart TD
    A[User] --> B[React Frontend]
    B --> C[REST API]
    C --> D[Spring Security]
    D --> E[Controllers]
    E --> F[Services]
    F --> G[Repositories]
    G --> H[(MySQL Database)]
```

The frontend communicates with the backend through REST APIs.
Spring Security handles authentication and authorization.
Business logic is implemented in service classes, while
repositories manage database operations.

## Project Structure

```text
ISMS-SQE-Project/
|-- backend/
|   |-- src/main/
|   |-- src/test/
|   |-- pom.xml
|   |-- mvnw.cmd
|-- frontend/
|   |-- src/
|   |-- public/
|   |-- package.json
|-- e2e/
|   |-- pages/
|   |-- tests/
|   |-- conftest.py
|   |-- requirements.txt
|-- docs/
|   |-- requirements/
|   |-- design/
|   |-- qa/
|   |-- test-cases/
|   |-- defect-reports/
|   |-- metrics/
|   |-- ui-prototypes/
|-- .github/
|   |-- workflows/
|-- README.md
```

## Installation and Setup

### Prerequisites

- Git
- Java JDK 21 or compatible newer version
- Node.js 22.12+ or compatible newer version
- npm
- MySQL Server
- Python 3 for Selenium testing
- Google Chrome or Mozilla Firefox

### 1. Clone the Repository

```powershell
git clone https://github.com/muneshkumar-sh/ISMS-SQE-Project.git
cd ISMS-SQE-Project
```

Repository access is required.

### 2. Create the Database

Execute the following command in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS isms_db
CHARACTER SET utf8mb4;
```

Use a local MySQL account with the necessary permissions
on this database.

Flyway automatically applies database migrations when
the backend starts.

### 3. Run the Backend

Open PowerShell in the project root:

```powershell
cd backend

$env:DB_URL = "jdbc:mysql://localhost:3306/isms_db"
$env:DB_USERNAME = "isms_user"
$env:DB_PASSWORD = Read-Host "Enter database password"

$env:ISMS_OWNER_USERNAME = "owner"
$env:ISMS_OWNER_PASSWORD = Read-Host "Enter owner password"

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Replace the database username with your configured MySQL account.

The initial owner password must contain at least 12 characters.
The initializer creates an owner account if the specified username
does not already exist. It does not reset an existing password.

Backend URL:

http://localhost:8080

### 4. Run the Frontend

Open another PowerShell terminal in the project root:

```powershell
cd frontend
npm ci
npm run dev
```

Frontend URL:

http://localhost:5173

The Vite proxy forwards API requests to the Spring Boot backend.

## Authentication and Security

The application uses Spring Security session-based authentication
instead of JWT authentication.

Security features include:

- HttpOnly session cookies
- SameSite cookie configuration
- CSRF protection
- BCrypt password hashing
- Role-based authorization
- Protected API endpoints
- Input validation
- Session invalidation on logout

Passwords and configuration secrets must not be committed
to the repository.

The current configuration is intended for local development.
Production deployment requires HTTPS and additional hardening.

## Software Testing

The project includes unit, integration, API, security,
validation, system and regression testing.

### Backend Testing

Configure a dedicated test database before running backend
tests. Verify the test profile and database configuration.
Do not run data-changing tests against business data.

```powershell
cd backend
.\mvnw.cmd clean verify
```

### Frontend Quality Checks

```powershell
cd frontend
npm run lint
npm run build
```

### Selenium End-to-End Testing

Run the frontend and backend using an isolated E2E database.

```powershell
cd e2e

python -m venv .venv
.\.venv\Scripts\Activate.ps1

python -m pip install -r requirements.txt

Copy-Item .env.example .env
```

For an existing environment, do not overwrite the .env file.

Configure the .env file with the local application URL
and valid test accounts for Owner, Manager and Staff.

After confirming database isolation:

```powershell
$env:ISMS_ALLOW_MUTATIONS = "true"

python -m pytest --browser chrome --html=reports/chrome.html --self-contained-html

python -m pytest --browser firefox --html=reports/firefox.html --self-contained-html
```

## Recorded Test Results

| Testing Level | Executed | Passed | Failed |
|---|---:|---:|---:|
| Backend automated tests | 249 | 249 | 0 |
| Selenium Chrome | 46 | 46 | 0 |
| Selenium Firefox | 46 | 46 | 0 |
| Total | 341 | 341 | 0 |

Final recorded test pass rate: 100%.

The total counts both browser executions and represents
the recorded verification runs, not all historical executions.

## Software Quality Metrics

Previously recorded backend JaCoCo measurements:

| Metric | Result |
|---|---:|
| Instruction coverage | 95.48% |
| Line coverage | 95.37% |
| Branch coverage | 76.28% |
| Method coverage | 96.40% |
| Class coverage | 98.36% |

These coverage measurements apply to the verified backend
revision and do not represent frontend code coverage.

## Quality Assurance Documentation

- [Backend Verification Report](docs/qa/final-backend-verification-report.md)
- [Backend Security Report](docs/qa/backend-security-improvement-report.md)
- [Selenium Test Plan](docs/qa/selenium-test-plan.md)
- [Selenium Test Cases](docs/qa/selenium-test-cases.md)
- [Selenium Execution Report](docs/qa/selenium-test-execution-report.md)
- [Software Quality Metrics](docs/qa/software-quality-metrics.md)

Additional project documents include:

- Project Proposal
- Software Requirements Specification
- Software Design Specification
- Software Quality Assurance Plan
- Requirements Traceability Matrix
- Defect Reports
- Final Project Report

## Team Contributions

| Member | Responsibilities |
|---|---|
| Munesh Kumar | Authentication, user management, frontend development, frontend-backend integration, Selenium testing and QA documentation |
| Tanveer Ali | Product management, stock management, inventory movement logic and related backend testing |
| Yougesh Kumar | Sales management, dashboard, reports and related backend testing |

## GitHub Collaboration

The team uses GitHub for:

- Source code management
- Feature branches
- Issue tracking
- Meaningful commits
- Pull requests
- Module integration
- Testing and QA documentation

## Known Limitations

- Product category and soft-deactivation requirements need further verification.
- Stock adjustment currently uses signed quantity changes.
- Stock movement actor tracking requires further verification.
- Complete requirements coverage has not been established.
- Formal usability and performance measurements remain pending.
- Physical mobile-device testing has not been performed.
- SonarCloud analysis and final Selenium CI verification are not claimed as completed.

Passing automated tests do not establish complete compliance
with every SRS requirement.

## Future Improvements

- Complete remaining SRS requirements.
- Improve stock movement audit tracking.
- Increase backend branch coverage.
- Perform formal usability and performance testing.
- Improve production deployment and backup procedures.

## Project Information

- Project: Inventory and Stock Management System
- Abbreviation: ISMS
- Course: Software Quality Engineering
- University: Sukkur IBA University
- Repository: https://github.com/muneshkumar-sh/ISMS-SQE-Project

The project demonstrates software development and Software
Quality Engineering through implementation, systematic testing,
defect management and evidence-based quality measurement.
