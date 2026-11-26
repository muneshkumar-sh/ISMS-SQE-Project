# Inventory and Stock Management System (ISMS)

**Software Quality Engineering Project**

A web-based Inventory and Stock Management System developed as part of the Software Quality Engineering course. The project aims to help manage products, monitor stock levels, record stock movements, and support sales and reporting activities.

**Repository:** [ISMS-SQE-Project](https://github.com/muneshkumar-sh/ISMS-SQE-Project)

---

## 1. Project Overview

The Inventory and Stock Management System (ISMS) is designed to provide a centralized platform for managing inventory operations.

The system is being developed with a Java Spring Boot backend, a React frontend, and a MySQL database.

The project also focuses on Software Quality Engineering practices, including requirements analysis, software testing, defect tracking, test coverage, and quality documentation.

## 2. Project Status

The project is under active development.

| Component | Current Status |
|---|---|
| Authentication and session management | Implemented |
| User management foundation | Implemented |
| Product management APIs | Implemented |
| Stock movement APIs | Implemented |
| Database migrations | Implemented |
| Backend automated tests | Implemented |
| Frontend setup | Completed |
| Frontend application and API integration | In progress |
| Sales management | Planned / In progress |
| Dashboard and reports | Planned / In progress |
| SQE documentation and evidence | In progress |

*This table describes the current development status and will be updated as the project progresses.*

## 3. Features

### Implemented Backend Features

- User authentication and session management.
- CSRF protection for state-changing requests.
- Product creation, retrieval, updating, and deletion.
- Stock-in operations.
- Stock-out operations.
- Stock adjustments.
- Stock movement history.
- Input validation.
- Centralized exception handling.
- Database schema management through Flyway migrations.
- Automated backend tests.

### Planned / In-Progress Features

- Frontend integration with backend APIs.
- Sales management.
- Dashboard and inventory summaries.
- Reporting functionality.
- Additional system-level testing and quality documentation.

## 4. Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4.2.0 |
| Backend Architecture | Spring MVC, Spring Data JPA |
| Security | Spring Security |
| Validation | Jakarta Bean Validation |
| Database | MySQL |
| Database Migrations | Flyway |
| Frontend | React 19, JavaScript |
| Frontend Build Tool | Vite |
| Styling | Tailwind CSS 4 |
| Backend Testing | JUnit, Spring Boot Test, Mockito |
| Code Coverage | JaCoCo |
| API Testing | Postman |
| Version Control | Git and GitHub |
| Build Tool | Maven Wrapper |

## 5. System Architecture

The project follows a client-server architecture.

```text
                ISMS System
                     |
          +----------+----------+
          |                     |
     React Frontend         Spring Boot Backend
          |                     |
          |              +------+------+
          |              |             |
          |          Security       REST APIs
          |              |             |
          |       Authentication   +---+---+
          |       and Sessions     |       |
          |                        |       |
          |                    Products   Stock
          |                        |       |
          |                        +---+---+
          |                            |
          +----------------------------+
                                       |
                                  MySQL Database
                                       |
                                Flyway Migrations
```

The backend is organized into separate modules for authentication, users, products, and stock management.

Sales, dashboard, and reporting functionality is intended to build upon the existing backend modules as development continues.

## 6. Project Structure

ISMS-SQE-Project/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── index.css
│   │   └── main.jsx
│   └── package.json
│
├── docs/
│   ├── requirements/
│   ├── design/
│   ├── ui-prototypes/
│   ├── test-cases/
│   ├── defect-reports/
│   ├── metrics/
│   └── qa/
│
├── .github/
│   └── workflows/
│
├── .gitignore
└── README.md


*Note: The `docs` directories are reserved for project documentation and Software Quality Engineering deliverables.*

## 7. Prerequisites

Install the following software before running the project:

- Java Development Kit (JDK) 21.
- Node.js and npm.
- MySQL Server.
- Git.

The backend includes Maven Wrapper scripts, so a separate Maven installation is not required.

## 8. Installation and Setup

### Step 1: Clone the Repository

```bash
git clone https://github.com/muneshkumar-sh/ISMS-SQE-Project.git
cd ISMS-SQE-Project
```

### Step 2: Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE isms_db;
```

Flyway will manage the database schema through the project's migration files when the backend starts.

### Step 3: Configure Environment Variables

The backend requires the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL database connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |

For a local development environment, open PowerShell and configure:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/isms_db"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
```

Replace the example credentials with your own local MySQL credentials.

**Important:** Do not commit database credentials or other secrets to GitHub. The root `.env` file is ignored by Git, and Spring Boot does not automatically load an arbitrary `.env` file.

### Step 4: Run the Backend

Open a terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

### Step 5: Run the Frontend

Open another terminal from the project root:

```powershell
cd frontend
npm install
npm run dev
```

The frontend development server will be available at:

```text
http://localhost:5173
```

*Note: The frontend is currently at its initial setup stage and is not yet fully integrated with the backend.*

## 9. API Reference

The backend exposes REST API endpoints for authentication, product management, and stock operations.

### Authentication APIs

Base URL: `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/csrf` | Retrieve CSRF token information |
| POST | `/login` | Authenticate a user |
| GET | `/me` | Retrieve the current authenticated user |
| POST | `/logout` | Log out the current user |

### Product Management APIs

Base URL: `/api/products`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Retrieve all products |
| GET | `/api/products/{id}` | Retrieve a product by ID |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

### Stock Management APIs

Base URL: `/api/products/{productId}/stock`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products/{productId}/stock/in` | Record stock-in |
| POST | `/api/products/{productId}/stock/out` | Record stock-out |
| POST | `/api/products/{productId}/stock/adjust` | Adjust product stock |
| GET | `/api/products/{productId}/stock/movements` | Retrieve stock movement history |

### API Security

The backend uses Spring Security with session-based authentication.

- Protected endpoints require an authenticated session.
- CSRF protection is enabled.
- API clients should first obtain a CSRF token through `GET /api/auth/csrf`.
- For state-changing requests, send the token using the header name returned by that endpoint.
- API clients must preserve the session cookies between requests.

## 10. Database Management

The project uses MySQL as its relational database.

Database schema changes are managed through Flyway migration scripts.

Current migrations:

| Migration | Description |
|---|---|
| `V1__create_users_table.sql` | Creates the users table |
| `V2__create_products_table.sql` | Creates the products table |
| `V3__create_stock_movements_table.sql` | Creates the stock movements table |

The backend uses Hibernate schema validation rather than automatic schema creation. Flyway applies the migrations, and Hibernate validates the resulting schema.

## 11. Testing and Code Coverage

Software testing is an important part of this project.

The backend includes automated tests covering authentication, product management, stock management, repositories, services, and related application components.

### Run Backend Tests

From the `backend` directory:

```powershell
.\mvnw.cmd test
```

### Generate Code Coverage Report

```powershell
.\mvnw.cmd verify
```

After successful execution, the JaCoCo HTML report is generated at:

```text
backend/target/site/jacoco/index.html
```

Open this file in a browser to review code coverage results.

### Frontend Checks

From the `frontend` directory:

```bash
npm run lint
npm run build
```

These commands check frontend code quality and build the production bundle.

## 12. Software Quality Engineering Documentation

The `docs/` directory is reserved for project-related documentation and quality assurance deliverables.

| Directory | Purpose |
|---|---|
| `requirements/` | Software requirements and specifications |
| `design/` | System design and architecture documentation |
| `ui-prototypes/` | User interface prototypes |
| `test-cases/` | Test cases and test scenarios |
| `defect-reports/` | Identified defects and their reports |
| `metrics/` | Testing and quality metrics |
| `qa/` | Quality assurance reports and supporting evidence |

These directories will be populated as the project documentation and testing activities progress.

## 13. Team Responsibilities

The project is developed collaboratively, with responsibilities divided by module.

| Team Member | Responsibilities |
|---|---|
| Munesh Kumar | Authentication and User Management |
| Tanveer Ali | Product and Stock Management |
| Yougesh | Sales, Dashboard and Reports |

All modules are intended to work together as part of the same Inventory and Stock Management System.

## 14. Version Control and Collaboration

Git and GitHub are used for source code management and team collaboration.

The project follows a feature-branch workflow:

1. Create a feature branch for a specific task.
2. Implement the assigned functionality.
3. Test the changes locally.
4. Commit changes with meaningful commit messages.
5. Push the feature branch to GitHub.
6. Review and merge changes into the main branch.

## 15. Project Information

| Detail | Information |
|---|---|
| Project Name | Inventory and Stock Management System (ISMS) |
| Course | Software Quality Engineering |
| Project Type | Academic Team Project |
| Backend | Java Spring Boot |
| Frontend | React |
| Database | MySQL |
| Repository | [GitHub Repository](https://github.com/muneshkumar-sh/ISMS-SQE-Project) |

---

**Developed as part of the Software Quality Engineering course.**