# Inventory and Stock Management System (ISMS)

**Software Quality Engineering (SQE) team project**

ISMS is a web application for managing inventory, stock movements, sales, and reporting. The team develops modules in parallel and integrates them through a Spring Boot REST API.

> **Status:** In development. The core authentication flow is implemented on `feature/authentication`; other modules and APIs are planned/in progress. Do not assume a feature exists until it is merged and tested.

## Team responsibilities

| Member | Module | Main responsibilities |
| --- | --- | --- |
| **Munesh Kumar** | Authentication, user management, integration | Spring Security login/logout, sessions, CSRF, roles, user administration, shared integration |
| **Tanveer Ali** | Products and stock | Product CRUD, stock quantities, inventory changes, stock validation and related APIs/UI |
| **Yougesh Kumar** | Sales, dashboard and reports | Sales workflow, dashboard summaries, reporting APIs/UI, integration with product/stock data |

Coordinate shared files, database migrations, and API contracts before changing them. Each member should implement and test their own module.

## Technology stack

- **Frontend:** React 19, Vite 8, Tailwind CSS 4, JavaScript
- **Backend:** Java (compile target 21), Spring Boot 4.2, Maven Wrapper, Spring Web MVC, Spring Security, Spring Data JPA
- **Database:** MySQL, Flyway migrations, Hibernate schema validation
- **Testing:** JUnit 5, Spring Boot test, Spring Security test, MockMvc

## Repository structure

```text
ISMS-SQE-Project/
├── .github/
├── backend/
│   ├── src/main/java/com/isms/backend/
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/
│   ├── src/test/java/com/isms/backend/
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

The `docs/` directories currently contain placeholders; add reviewed project documents there as they become available.

## Prerequisites

Install Git, Java JDK **21 or newer** (project compiles for Java 21), Node.js compatible with Vite 8 (Node.js **20.19+ or 22.12+**), npm, and MySQL. The backend includes Maven Wrapper, so a separate Maven installation is not required.

## Clone and switch to your branch

```powershell
git clone https://github.com/muneshkumar-sh/ISMS-SQE-Project.git
cd ISMS-SQE-Project
git fetch origin
git switch main
git pull origin main
git switch -c feature/your-module
```

If you already have a feature branch, use `git switch feature/your-module` instead. **Do not create a second branch with the same purpose.** Until authentication is merged, its implementation can be inspected on `feature/authentication`.

## Database setup

The backend expects a MySQL database named `isms_db` and, by default, a database user named `isms_user`. Each developer must configure their own local database and credentials; **do not share passwords in Git or chat**.

Example SQL, run as a MySQL administrator (choose a unique strong password):

```sql
CREATE DATABASE IF NOT EXISTS isms_db;
CREATE USER IF NOT EXISTS 'isms_user'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_LOCAL_PASSWORD';
GRANT ALL PRIVILEGES ON isms_db.* TO 'isms_user'@'localhost';
```

If the user already exists, set or confirm its password separately. For local development, the database user needs permission to run Flyway migrations.

Set environment variables in **the same PowerShell terminal** where you will start Spring Boot:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/isms_db"
$env:DB_USERNAME = "isms_user"
$env:DB_PASSWORD = Read-Host "Enter local MySQL password"
```

The backend uses `spring.jpa.hibernate.ddl-auto=validate`: Hibernate **does not create missing tables**. Flyway applies migrations from `backend/src/main/resources/db/migration`. Do not manually edit a migration that has already been applied and shared; create a new versioned migration for schema changes.

### Development OWNER account

The development profile includes a first-run OWNER initializer. For a **new local database only**, configure a strong password and username before starting with the `dev` profile:

```powershell
$env:ISMS_OWNER_USERNAME = "owner"
$env:ISMS_OWNER_PASSWORD = Read-Host "Choose a development OWNER password (12+ characters)"
$env:SPRING_PROFILES_ACTIVE = "dev"
```

The initializer creates the OWNER only if appropriate; **changing the environment password does not reset an existing database account**. Do not use example credentials in production.

## Run the backend (Windows PowerShell)

From the repository root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Default backend address: `http://localhost:8080`.

To run tests:

```powershell
.\mvnw.cmd clean test
```

The integration tests currently use the configured MySQL database, so MySQL must be running and the environment variables must be set.

## Run the frontend (Windows PowerShell)

Open a **second terminal** at the repository root:

```powershell
cd frontend
npm ci
npm run dev
```

Vite prints the local development URL (commonly `http://localhost:5173`). To check frontend quality:

```powershell
npm run lint
npm run build
```

**Integration note:** A Vite proxy or backend CORS configuration may be needed for browser requests. Do not assume a proxy is configured. Agree on one approach before implementing API calls.

## Authentication and roles

The backend currently uses **server-side HTTP sessions**, not JWT. Spring Security requires a CSRF token for state-changing requests.

Current endpoints on `feature/authentication`:

| Method | Endpoint | Purpose | Access |
| --- | --- | --- | --- |
| `GET` | `/api/auth/csrf` | Obtain CSRF token | Public |
| `POST` | `/api/auth/login` | Log in with username/password | Public, CSRF required |
| `GET` | `/api/auth/me` | Get signed-in username and authorities | Authenticated |
| `POST` | `/api/auth/logout` | End session | Authenticated, CSRF required |

Login JSON:

```json
{"username":"owner","password":"YOUR_LOCAL_PASSWORD"}
```

The client must preserve the `JSESSIONID` cookie across requests and send the CSRF token using the header name returned by `/api/auth/csrf` (currently `X-XSRF-TOKEN`). Fetch a fresh CSRF token when necessary, including after authentication changes.

Application roles: `OWNER`, `MANAGER`, `STAFF`. Currently `/api/users/**` is restricted to OWNER in the security configuration, but **user-management endpoints are not yet implemented**. Role rules for products, stock, sales, and reports must be agreed upon before those endpoints are added.

## Module integration guidelines

**Proposed API namespaces (not implemented contracts):**

| Module | Suggested API prefix | Responsible member |
| --- | --- | --- |
| Authentication | `/api/auth` | Munesh |
| Users | `/api/users` | Munesh |
| Products | `/api/products` | Tanveer |
| Stock | `/api/stock` | Tanveer |
| Sales | `/api/sales` | Yougesh |
| Dashboard | `/api/dashboard` | Yougesh |
| Reports | `/api/reports` | Yougesh |

Before implementing shared interfaces, agree on field names, JSON examples, validation rules, error formats, and access permissions. Document agreed API contracts in `docs/design/`.

**Dependencies between modules:**
- Sales must use authoritative product IDs and stock quantities from Tanveer's module.
- A sale should reduce stock reliably and reject insufficient inventory.
- Dashboard/report data should derive from persisted sales and inventory records, not hard-coded values.
- Munesh coordinates shared authentication, authorization, and cross-module integration.

These are design expectations, **not claims that these features are already implemented**.

## Git collaboration workflow

1. Start from an up-to-date `main` and work on your own `feature/...` branch.
2. Commit only relevant source code, migrations, tests, and documentation.
3. Run the tests/build for your module before pushing.
4. Push your feature branch and open a pull request into `main`.
5. Review and merge after resolving conflicts and verifying integration.

Useful commands:

```powershell
git status
git branch --show-current
git add <paths-to-your-files>
git commit -m "feat(products): describe the change"
git push -u origin feature/your-module
```

Avoid committing `node_modules/`, `backend/target/`, `.env` files, passwords, or local IDE/build artifacts. **Do not force-push someone else's branch.** Coordinate changes to shared configuration, migrations, and routing.

### Getting a shared README to teammates

Changes pushed only to `feature/authentication` **will not appear on `main`** until merged. For a README-only update, create a dedicated documentation branch from `main`, commit `README.md`, push it, and open a pull request. This avoids accidentally merging unfinished authentication code.

## SQE documentation and testing

Place project artifacts under their matching `docs/` directories: requirements, design, test cases, QA evidence, defect reports, metrics, and UI prototypes.

For each feature, include positive and negative tests (e.g., valid/invalid input, unauthorized access, insufficient stock). Track defects with reproduction steps, expected versus actual results, severity, and resolution status.

## Current development status

| Area | Status |
| --- | --- |
| Project scaffolding | Present |
| Database users migration and model | Implemented on `feature/authentication` |
| BCrypt password hashing and initial OWNER setup | Implemented on `feature/authentication` |
| Session login, logout, CSRF and `/me` | Implemented and manually verified on `feature/authentication` |
| Initial unauthorized-access MockMvc test | Passing on `feature/authentication` |
| Additional authentication tests | Pending |
| User CRUD APIs | Pending |
| Products and stock | Team-owned; implementation status not verified here |
| Sales, dashboard and reports | Team-owned; implementation status not verified here |
| Frontend/backend integration | Pending verification |

**Team rule:** Update this status table when features are merged and tested on `main`.
