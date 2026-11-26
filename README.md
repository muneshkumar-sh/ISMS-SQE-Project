
# Inventory and Stock Management System (ISMS)

**Software Quality Engineering (SQE) — Team Project**

ISMS is a web-based Inventory and Stock Management System developed as a Software Quality Engineering team project. The system aims to manage products, inventory, stock movements, sales, user access, and reporting through a structured web application backed by a REST API.

The project focuses not only on functionality but also on software quality practices, including requirements analysis, test design, automated testing, defect tracking, version control, integration testing, and documentation.

> **Project status:** In development. Backend authentication and product-related work are underway on feature branches. Stock movement functionality, frontend integration, sales integration, comprehensive testing, and SQE deliverables are still being developed and verified.

---

## Table of Contents

- [Project Objectives](#project-objectives)
- [Features and Development Status](#features-and-development-status)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Repository Structure](#repository-structure)
- [Team Responsibilities](#team-responsibilities)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Backend Setup](#backend-setup)
- [Frontend Setup](#frontend-setup)
- [Authentication and Security](#authentication-and-security)
- [API Overview](#api-overview)
- [Database and Migrations](#database-and-migrations)
- [Testing Strategy](#testing-strategy)
- [Software Quality Engineering Deliverables](#software-quality-engineering-deliverables)
- [Git Collaboration Workflow](#git-collaboration-workflow)
- [Development Guidelines](#development-guidelines)
- [Project Information](#project-information)

---

## Project Objectives

The primary objectives of ISMS are:

- Develop a reliable inventory management application.
- Maintain product information and stock quantities.
- Record and track inventory movements.
- Manage sales and inventory interactions.
- Provide role-based access to system functionality.
- Generate meaningful dashboard summaries and reports.
- Apply Software Quality Engineering principles throughout development.
- Develop, test, and integrate modules collaboratively.
- Maintain technical documentation and quality evidence.

---

## Features and Development Status

| Feature | Status |
|---|---|
| Project scaffolding and backend configuration | Implemented |
| Database connectivity | Implemented |
| Authentication and session management | Implemented on authentication branch |
| CSRF protection | Implemented on authentication branch |
| User and role foundation | Implemented on authentication branch |
| Product management APIs | Under development |
| Product validation | Under development |
| Stock management and movement tracking | In progress |
| Stock-in and stock-out operations | In progress |
| Stock adjustment | In progress |
| Sales management | Under development |
| Dashboard | Under development |
| Reports | Under development |
| Frontend UI | Under development |
| Frontend-backend integration | Pending |
| Comprehensive integration testing | Pending |
| SQE reports and documentation | In progress |

> Development status is maintained according to actual implementation, testing, and integration. A feature branch containing code does not automatically mean the feature is integrated into `main`.

---

## Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.2 | Application framework |
| Spring Web MVC | REST API development |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database persistence |
| Jakarta Validation | Input validation |
| MySQL | Relational database |
| Flyway | Database versioning and migrations |
| Maven Wrapper | Build and dependency management |

### Frontend

| Technology | Purpose |
|---|---|
| React 19 | User interface |
| JavaScript | Frontend programming |
| Vite 8 | Development server and build tool |
| Tailwind CSS 4 | Styling |

### Testing and Quality Assurance

| Technology | Purpose |
|---|---|
| JUnit 5 | Unit and integration testing |
| Spring Boot Test | Spring application testing |
| Spring Security Test | Security-related testing |
| MockMvc | HTTP endpoint testing |
| Mockito | Mocking dependencies |
| Git and GitHub | Version control and collaboration |

---

## System Architecture

The system follows a layered architecture in the backend and a separate frontend application.

```mermaid
flowchart TD
    A[User] --> B[React Frontend]
    B --> C[REST API]
    C --> D[Spring Security]
    D --> E[Controllers]
    E --> F[Services]
    F --> G[Repositories]
    G --> H[(MySQL Database)]
    H --> I[Flyway Migrations]
```

### Backend layers

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Contains business logic and application rules.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **Entity Layer:** Represents persistent database entities.
- **Security Layer:** Manages authentication, session handling, CSRF, and access control.
- **Database Layer:** Stores application data in MySQL.

### Frontend

The React frontend is responsible for:

- Displaying application interfaces.
- Handling user interactions.
- Communicating with backend REST APIs.
- Displaying validation messages and API responses.
- Providing module-specific screens.

The frontend and backend are developed separately and will be integrated through agreed API contracts.

---

## Repository Structure

```text
ISMS-SQE-Project/
├── .github/
│   └── workflows/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/isms/backend/
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── db/migration/
│   │   └── test/
│   │       └── java/com/isms/backend/
│   ├── mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── vite.config.js
├── docs/
│   ├── defect-reports/
│   ├── design/
│   ├── metrics/
│   ├── qa/
│   ├── requirements/
│   ├── test-cases/
│   └── ui-prototypes/
└── README.md
```

> The repository structure may evolve as modules are implemented and integrated. Documentation directories are maintained for the corresponding SQE deliverables.

---

## Team Responsibilities

| Team Member | Module | Responsibilities |
|---|---|---|
| **Munesh Kumar** | Authentication, User Management and Integration | Authentication, session management, CSRF, roles, user administration, shared configuration and integration coordination |
| **Tanveer Ali** | Products and Stock Management | Product CRUD, stock quantities, inventory movement logic, stock validation and related APIs/UI |
| **Yougesh Kumar** | Sales, Dashboard and Reports | Sales workflow, dashboard summaries, reporting functionality and integration with product/stock data |

### Module dependencies

- Authentication and authorization provide the shared security foundation.
- Products provide the information needed by inventory and sales.
- Stock operations maintain inventory quantities and movement records.
- Sales must interact with the stock module using agreed interfaces.
- Dashboard and reports should derive their information from persisted application data.
- Shared database schemas, APIs, configuration, and integration decisions should be coordinated among team members.

---

## Prerequisites

Install the following software before running the project:

- Git
- Java JDK 21 or newer
- Node.js compatible with Vite 8 (Node.js 20.19+ or 22.12+)
- npm
- MySQL
- Windows PowerShell (commands in this README use PowerShell)

Maven does not need to be installed separately because the backend includes Maven Wrapper.

---

## Getting Started

### 1. Clone the repository

```powershell
git clone https://github.com/muneshkumar-sh/ISMS-SQE-Project.git

cd ISMS-SQE-Project
```

### 2. Check repository branches

```powershell
git fetch origin

git branch -a
```

To inspect the main branch:

```powershell
git switch main

git pull origin main
```

To work on an existing feature branch:

```powershell
git switch feature/your-module
```

To create a new feature branch from the updated main branch:

```powershell
git switch main

git pull origin main

git switch -c feature/your-module
```

> Do not create duplicate branches for the same module or purpose. Coordinate with your team before starting work on shared files.

---

## Backend Setup

### 1. Create the database

Open MySQL Workbench or the MySQL command-line client and execute:

```sql
CREATE DATABASE IF NOT EXISTS isms_db;
```

The database name is `isms_db`.

### 2. Configure database credentials

The backend uses the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |

Set these variables in the same PowerShell terminal used to run the backend:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/isms_db"

$env:DB_USERNAME = "your_mysql_username"

$env:DB_PASSWORD = Read-Host "Enter MySQL password"
```

Replace the username with your local MySQL account.

> Environment variables are local to the current terminal session. They must be configured again when opening a new terminal unless you have configured them persistently.

### 3. Database migrations

The backend uses Flyway to manage database schema changes.

Migration files are located at:

```text
backend/src/main/resources/db/migration/
```

Existing migration files include:

```text
V1__create_users_table.sql
V2__create_products_table.sql
V3__create_stock_movements_table.sql
```

Flyway applies migrations when the application starts, provided the database is configured correctly.

Hibernate is configured with schema validation. It does not automatically create missing tables.

> Do not modify an already-applied and shared migration. Create a new versioned migration for subsequent schema changes.

### 4. Development OWNER account

The development profile supports initialization of a development OWNER account for a new local database.

Configure the environment variables before starting the backend with the `dev` profile:

```powershell
$env:ISMS_OWNER_USERNAME = "owner"

$env:ISMS_OWNER_PASSWORD = Read-Host "Choose a development OWNER password"

$env:SPRING_PROFILES_ACTIVE = "dev"
```

The initializer is intended for initial account setup. Changing the environment password does not reset an existing account.

> Do not use development credentials in production environments.

### 5. Run the backend

From the repository root:

```powershell
cd backend

.\mvnw.cmd spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 6. Run backend tests

From the `backend` directory:

```powershell
.\mvnw.cmd clean test
```

Tests requiring the configured MySQL database need the database to be running and the environment variables to be set.

---

## Frontend Setup

### 1. Open a second terminal

Navigate to the project root, then enter the frontend directory:

```powershell
cd frontend
```

### 2. Install dependencies

```powershell
npm install
```

If the project's lockfile is available and you want a reproducible dependency installation:

```powershell
npm ci
```

### 3. Run the frontend

```powershell
npm run dev
```

Vite prints the development URL in the terminal. It commonly uses:

```text
http://localhost:5173
```

### 4. Run frontend quality checks

```powershell
npm run lint
```

Build the frontend:

```powershell
npm run build
```

> Frontend-backend integration requires an agreed API communication approach. A Vite proxy or appropriate backend CORS configuration may be required. Verify the existing configuration before making changes.

---

## Authentication and Security

The authentication module uses **server-side HTTP sessions**, not JWT-based authentication.

### Authentication flow

1. The client requests a CSRF token.
2. The client sends login credentials.
3. Spring Security authenticates the user.
4. The authenticated session is maintained through the session cookie.
5. The client accesses protected endpoints using the session.
6. CSRF protection applies to state-changing requests.

### Authentication endpoints

The authentication endpoints currently implemented on `feature/authentication` include:

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/auth/csrf` | Obtain CSRF token |
| `POST` | `/api/auth/login` | Authenticate user |
| `GET` | `/api/auth/me` | Retrieve authenticated user information |
| `POST` | `/api/auth/logout` | End the authenticated session |

### CSRF handling

For state-changing requests, the client must:

1. Obtain a CSRF token through `/api/auth/csrf`.
2. Preserve the session cookie.
3. Send the token using the header name returned by the CSRF endpoint.
4. Obtain a fresh token when required, particularly after authentication changes.

The current CSRF header name is `X-XSRF-TOKEN`.

### Application roles

The planned application roles are:

| Role | Intended access |
|---|---|
| `OWNER` | Administrative control and user management |
| `MANAGER` | Operational management access |
| `STAFF` | Routine operational access |

Actual permissions must be enforced on the backend and verified through testing. Module-specific access rules should be agreed upon before implementation.

---

## API Overview

The project uses REST APIs to communicate between frontend and backend modules.

### Authentication

Base path:

```text
/api/auth
```

| Method | Endpoint |
|---|---|
| GET | `/api/auth/csrf` |
| POST | `/api/auth/login` |
| GET | `/api/auth/me` |
| POST | `/api/auth/logout` |

### Products

Proposed API namespace:

```text
/api/products
```

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/products` | Retrieve products |
| GET | `/api/products/{id}` | Retrieve a product |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

### Stock management

Proposed API namespace:

```text
/api/products/{productId}/stock
```

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/products/{productId}/stock/in` | Record stock-in operation |
| POST | `/api/products/{productId}/stock/out` | Record stock-out operation |
| POST | `/api/products/{productId}/stock/adjust` | Adjust stock quantity |
| GET | `/api/products/{productId}/stock/movements` | Retrieve stock movement history |

### Users

Proposed API namespace:

```text
/api/users
```

User administration endpoints are planned.

### Sales

Proposed API namespace:

```text
/api/sales
```

Sales endpoints are planned and should coordinate with the product and stock modules.

### Dashboard

Proposed API namespace:

```text
/api/dashboard
```

Dashboard functionality is planned.

### Reports

Proposed API namespace:

```text
/api/reports
```

Reporting functionality is planned.

> API namespaces and endpoints listed as proposed must not be treated as implemented contracts until the team agrees on them and verifies the implementation.

---

## Database and Migrations

The system uses MySQL as its relational database and Spring Data JPA for persistence.

### Database name

```text
isms_db
```

### Database management

Flyway manages schema changes using versioned SQL migration files.

Migration naming convention:

```text
V1__create_users_table.sql

V2__create_products_table.sql

V3__create_stock_movements_table.sql
```

### Database development guidelines

- Create versioned migrations for new schema changes.
- Coordinate migrations involving shared entities.
- Avoid manually changing database structures that conflict with Flyway.
- Verify migrations on a clean local database when appropriate.
- Keep entity definitions and migration schemas consistent.
- Test database constraints and relationships.
- Do not commit database passwords or personal credentials.

---

## Testing Strategy

Software testing is an integral part of the ISMS project.

The team applies testing practices across individual modules and integrated application functionality.

### Testing levels

| Testing level | Purpose |
|---|---|
| Unit Testing | Verify individual methods and business logic |
| Integration Testing | Verify interactions between components |
| API Testing | Validate HTTP endpoints and responses |
| Security Testing | Verify authentication, authorization and CSRF |
| Validation Testing | Verify valid and invalid inputs |
| System Testing | Evaluate integrated application functionality |
| Regression Testing | Ensure existing functionality remains stable after changes |

### Testing tools

- JUnit 5
- Spring Boot Test
- Spring Security Test
- MockMvc
- Mockito

### Testing considerations

The team should test:

- Valid and invalid inputs.
- Missing and malformed data.
- Duplicate records where applicable.
- Product creation, updating and deletion.
- Stock-in and stock-out operations.
- Insufficient stock.
- Stock adjustments and movement history.
- Authentication and authorization.
- CSRF protection.
- API error responses.
- Database constraints.
- Integration between sales and inventory.
- Regression scenarios.

### Testing documentation

Each test case should include:

- Test case ID.
- Test case title.
- Preconditions.
- Test steps.
- Test data.
- Expected result.
- Actual result.
- Status.
- Related defect, if applicable.

---

## Software Quality Engineering Deliverables

The `docs/` directory is reserved for the project's SQE documentation and supporting evidence.

| Directory | Purpose |
|---|---|
| `docs/requirements/` | Software requirements, functional and non-functional requirements |
| `docs/design/` | System design, architecture, API contracts and design documentation |
| `docs/test-cases/` | Test plans, test scenarios and test cases |
| `docs/qa/` | QA records, testing evidence and quality assurance documentation |
| `docs/defect-reports/` | Defect records, reproduction steps and resolution tracking |
| `docs/metrics/` | Software quality metrics and measurement results |
| `docs/ui-prototypes/` | UI mockups, wireframes and interface prototypes |

### Defect tracking

Reported defects should include:

- Defect ID.
- Defect title.
- Description.
- Reproduction steps.
- Expected behavior.
- Actual behavior.
- Severity.
- Priority, where applicable.
- Status.
- Assigned member.
- Resolution details.

### Quality evidence

Supporting evidence may include:

- Test execution screenshots.
- Automated test results.
- API testing results.
- Coverage reports.
- Defect resolution evidence.
- Integration test results.
- Requirements traceability.
- Quality metrics.

Documentation and evidence should reflect actual testing and project activity.

---

## Git Collaboration Workflow

The project uses Git and GitHub for collaborative development.

### Branching strategy

```text
main
│
├── feature/authentication
├── feature/product-stock
└── feature/sales-dashboard-reports
```

Branches are illustrative of module ownership and may change as the project evolves.

### Workflow

1. Update your local `main` branch.
2. Switch to your feature branch or create a new branch from `main`.
3. Implement your assigned feature.
4. Write and run relevant tests.
5. Commit your changes.
6. Push your feature branch.
7. Open a pull request into `main`.
8. Review changes and resolve conflicts.
9. Verify integrated functionality before merging.

### Useful Git commands

Check working tree status:

```powershell
git status
```

Check current branch:

```powershell
git branch --show-current
```

Update main:

```powershell
git switch main

git pull origin main
```

Create a feature branch:

```powershell
git switch -c feature/your-module
```

Stage relevant files:

```powershell
git add <files>
```

Commit:

```powershell
git commit -m "feat(products): implement product functionality"
```

Push:

```powershell
git push -u origin feature/your-module
```

### Commit message conventions

| Prefix | Purpose |
|---|---|
| `feat:` | New functionality |
| `fix:` | Bug fixes |
| `test:` | Testing-related changes |
| `docs:` | Documentation updates |
| `refactor:` | Code restructuring |
| `chore:` | Maintenance tasks |

Examples:

```text
feat(products): add product CRUD operations

test(products): add product service tests

fix(stock): prevent negative stock quantities

docs: update project README
```

### Collaboration rules

- Work on assigned feature branches.
- Avoid directly committing unfinished module work to `main`.
- Commit only relevant files.
- Run tests before pushing.
- Coordinate changes to shared files.
- Do not commit `.env` files, passwords, `node_modules/`, or build artifacts.
- Avoid force-pushing to branches owned by other members.
- Use pull requests to review and integrate changes.
- Keep API contracts and shared migrations coordinated.

### README collaboration

Changes to a feature branch are not automatically reflected on `main`.

For documentation-only changes, use a dedicated documentation branch based on `main`, commit the README changes, push the branch, and open a pull request.

This allows the README to be updated without merging unfinished feature implementation.

---

## Development Guidelines

- Follow the established backend package structure.
- Keep controllers focused on handling HTTP requests and responses.
- Put business logic in service classes.
- Use repositories for database operations.
- Validate incoming data.
- Handle errors consistently.
- Avoid duplicating business logic across modules.
- Coordinate changes to shared entities and database migrations.
- Write tests alongside feature implementation.
- Verify security requirements on the backend.
- Keep API contracts documented.
- Maintain project documentation as functionality evolves.
- Review and test integrated changes.

---

## Project Information

| Information | Details |
|---|---|
| Project | Inventory and Stock Management System (ISMS) |
| Course | Software Quality Engineering |
| Development approach | Collaborative, modular development |
| Backend | Spring Boot REST API |
| Frontend | React |
| Database | MySQL |
| Version control | Git and GitHub |
| Testing | JUnit 5, Spring Boot Test, MockMvc, Mockito |
| Repository | [ISMS-SQE-Project](https://github.com/muneshkumar-sh/ISMS-SQE-Project) |

---

**ISMS — Inventory and Stock Management System**

*A collaborative Software Quality Engineering project focused on functionality, quality, testing, and continuous improvement.*
