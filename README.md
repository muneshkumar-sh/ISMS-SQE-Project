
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

Spring Data JPA and Hibernate manage database persistence,
while Flyway manages version-controlled database schema migrations.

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
|-- Reports/
|-- Screenshots/
|   |-- Selenium/
|-- .github/
|   |-- workflows/
|-- D5-Evidence.txt
|-- README.md
```

| Directory | Purpose |
|---|---|
| backend/ | Spring Boot application and backend tests |
| frontend/ | React application |
| e2e/ | Selenium end-to-end testing framework |
| docs/ | Technical documentation and QA records |
| Reports/ | Formal SQE project deliverables |
| Screenshots/ | Application screenshots and testing evidence |
| .github/workflows/ | GitHub Actions automation workflows |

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

Open the frontend URL in your browser and log in using the
configured owner account.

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

## Software Quality Engineering Practices

The project applies Software Quality Engineering practices
throughout requirements analysis, design, implementation,
testing and project verification.

### Static Quality Assurance

- Requirements review
- Software design review
- Code review through GitHub pull requests
- Requirements traceability
- Frontend static analysis using ESLint

### Dynamic Quality Assurance

- Unit testing
- Integration testing
- API testing
- Security testing
- Input validation testing
- Database integration testing
- Concurrency testing
- End-to-end browser testing
- Regression testing

### Test Design Techniques

- Equivalence Partitioning (EP)
- Boundary Value Analysis (BVA)
- Positive and negative testing
- Role-based access testing
- Business workflow testing

### Defect Management

Defects identified during reviews and testing are documented,
investigated, corrected and retested.

Historical failure evidence is retained to demonstrate
the defect identification and regression testing process.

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

The Maven verification process executes backend tests
and generates JaCoCo coverage reports.

The default JaCoCo HTML report location is:

```text
backend/target/site/jacoco/index.html
```

### Frontend Quality Checks

```powershell
cd frontend
npm ci
npm run lint
npm run build
```

ESLint checks frontend source code for configured linting
violations, while the production build verifies that the
frontend can be successfully compiled and bundled.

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

The generated HTML reports provide detailed browser test
execution results.

## Recorded Test Results

| Testing Level | Executed | Passed | Failed |
|---|---:|---:|---:|
| Backend automated tests | 249 | 249 | 0 |
| Selenium Chrome | 46 | 46 | 0 |
| Selenium Firefox | 46 | 46 | 0 |
| **Total** | **341** | **341** | **0** |

**Final recorded test pass rate: 100%.**

The total counts both browser executions and represents
the recorded verification runs, not all historical executions
or 341 distinct test cases.

The recorded results do not establish that every possible
system behavior or SRS requirement has been verified.

## Software Quality Metrics

Previously recorded backend JaCoCo measurements:

| Metric | Result |
|---|---:|
| Instruction coverage | 95.48% |
| Line coverage | 95.37% |
| Branch coverage | 76.28% |
| Method coverage | 96.40% |
| Class coverage | 98.36% |
| Complexity coverage | 88.48% |

These coverage measurements apply to the verified backend
revision and do not represent frontend code coverage.

Branch coverage remains an area for further improvement.

Detailed metrics are available in the
[Software Quality Metrics Report](docs/qa/software-quality-metrics.md).

## Quality Assurance Documentation

### Formal Project Deliverables

| Document | Version / Link |
|---|---|
| Project Proposal | [PDF](Reports/SQE_Project_Proposal_Munesh_Yougesh_Tanveer.pdf) |
| Software Requirements Specification | [V1.0](Reports/ISMS_SRS-V1.0.docx) / [V1.1](Reports/ISMS_SRS-V1.1.docx) |
| Software Design Specification and GitHub Repository | [V1.0](Reports/ISMS_SDS_and_GitHub_Repository_V1.0.docx) / [V1.1](Reports/ISMS_SDS_and_GitHub_Repository_V1.1.docx) |
| D4 - Software Quality Assurance Plan | [V1.0](Reports/ISMS_D4_SQA_Plan_V1.0.docx) / [V1.1](Reports/ISMS_D4_SQA_Plan_V1.1.docx) |
| D5 - Test Plan and Test Cases | [V1.0](Reports/ISMS_D5_Test_Plan_and_Test_Cases_V1.0.docx) |
| D5 - Testing Evidence | [Execution Evidence](D5-Evidence.txt) |
| D8 - Final Project Report | [V1.0](Reports/ISMS_D8_Final_Project_Report_V1.0.docx) |
| Additional SQE Project Report | [DOCX](Reports/SQE_Project_report.docx) |

Previous document versions are retained to demonstrate
requirements refinement, design evolution and quality
assurance improvements throughout the project.

[View all project reports](Reports/).

### Technical QA Documentation

- [Backend Verification Report](docs/qa/final-backend-verification-report.md)
- [Backend Security Report](docs/qa/backend-security-improvement-report.md)
- [Selenium Test Plan](docs/qa/selenium-test-plan.md)
- [Selenium Test Cases](docs/qa/selenium-test-cases.md)
- [Selenium Execution Report](docs/qa/selenium-test-execution-report.md)
- [Software Quality Metrics](docs/qa/software-quality-metrics.md)

### Additional Technical Documentation

- [Requirements Documentation](docs/requirements/)
- [Software Design Documentation](docs/design/)
- [Quality Assurance Documentation](docs/qa/)
- [Test Cases](docs/test-cases/)
- [Defect Reports](docs/defect-reports/)
- [Quality Metrics](docs/metrics/)
- [UI Prototypes](docs/ui-prototypes/)

## Application Screenshots

The following screenshots demonstrate the implemented
application modules and user workflows.

| Module | Screenshot |
|---|---|
| Login | [View Screenshot](Screenshots/01-Login.png) |
| Owner Dashboard | [View Screenshot](Screenshots/02-Owner-Dashboard.png) |
| User Management | [View Screenshot](Screenshots/03-User-Management.png) |
| Product Management | [View Screenshot](Screenshots/04-Product-Management.png) |
| Stock Management | [View Screenshot](Screenshots/05-Stock-Management.png) |
| Low Stock History | [View Screenshot](Screenshots/06-Low-Stock-History.png) |
| Low Stock Alert | [View Screenshot](Screenshots/07-Low-Stock-Alert.png) |
| Create Sale | [View Screenshot](Screenshots/08-create-sale.png) |
| Sales Receipt | [View Screenshot](Screenshots/09-Sales-Receipt.png) |
| Reports | [View Screenshot](Screenshots/10-Reports.png) |

### Application Preview

#### Login

![Login](Screenshots/01-Login.png)

#### Owner Dashboard

![Owner Dashboard](Screenshots/02-Owner-Dashboard.png)

#### Product Management

![Product Management](Screenshots/04-Product-Management.png)

#### Sales Receipt

![Sales Receipt](Screenshots/09-Sales-Receipt.png)

[View all application screenshots](Screenshots/).

## Selenium Testing Evidence

HTML reports generated using pytest-html are retained
as evidence of automated browser testing.

### Final Regression Reports

| Browser | Recorded Result | Report |
|---|---|---|
| Google Chrome | 46/46 Passed | [Chrome Regression Report](Screenshots/Selenium/full-regression-chrome.html) |
| Mozilla Firefox | 46/46 Passed | [Firefox Regression Report](Screenshots/Selenium/full-regression-firefox.html) |

### Module-Level Testing Reports

| Testing Area | Report |
|---|---|
| Authentication and Security | [View Report](Screenshots/Selenium/auth-security-chrome.html) |
| Users and Products | [View Report](Screenshots/Selenium/users-products-chrome.html) |
| Stock Management | [View Report](Screenshots/Selenium/stock-chrome.html) |
| Sales Management | [View Report](Screenshots/Selenium/sales-chrome.html) |
| Reports | [View Report](Screenshots/Selenium/reports-chrome.html) |
| Responsive UI | [View Report](Screenshots/Selenium/responsive-chrome.html) |

### Historical Failure Evidence

- [Initial Responsive Test Failure](Screenshots/Selenium/responsive-chrome-initial-failure.html)
- [Second Responsive Test Failure](Screenshots/Selenium/responsive-chrome-second-failure.html)
- [Subsequent Responsive Test Report](Screenshots/Selenium/responsive-chrome.html)

Historical failure reports are retained to document
defect detection, investigation and subsequent retesting.

These historical failures are separate from the final
recorded regression results.

Download the HTML reports and open them in a browser
to inspect the detailed test execution results.

[View all Selenium testing evidence](Screenshots/Selenium/).

## Continuous Integration

GitHub Actions workflows are maintained for automated
software verification and quality checks.

### Backend CI

- Maven verification
- Automated backend tests
- JaCoCo coverage report generation
- Test and coverage artifact collection

### Frontend CI

- Dependency installation
- ESLint checks
- Production build verification

### Selenium Workflow

A cross-browser Selenium workflow is included in the
repository for Chrome and Firefox testing.

The final recorded Selenium results were obtained through
local browser execution. Successful final Selenium CI
execution has not been independently established.

### Workflow Files

- [Backend and Frontend CI](.github/workflows/ci.yml)
- [Selenium Workflow](.github/workflows/selenium.yml)
- [GitHub Actions History](https://github.com/muneshkumar-sh/ISMS-SQE-Project/actions)

SonarCloud analysis and quality gate results are not
claimed as completed.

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
- Pull requests and peer code reviews
- Defect identification and correction
- Module integration
- Automated quality checks
- Testing and QA documentation
- Versioned project deliverables

### Development Workflow

```mermaid
flowchart LR
    A[Feature Branch] --> B[Development]
    B --> C[Commit]
    C --> D[Push]
    D --> E[Pull Request]
    E --> F[Review]
    F --> G{Changes Required?}
    G -->|Yes| B
    G -->|No| H[Merge to Main]
```

### Major Integration Milestones

| Milestone | Commit |
|---|---|
| Authentication integration | `e933b68` |
| User management integration | `839ffa8` |
| Product and stock management integration | `096fa3e` |
| Sales, dashboard and reports integration | `3a5770f` |
| Combined frontend integration | `6a11777` |
| CI/CD and quality integration | `6080555` |
| Final SQE deliverables and testing evidence | `2d4e34c` |

The main branch contains the integrated application,
quality assurance documentation, final project reports,
application screenshots and automated testing evidence.

### Repository History

- [Commit History](https://github.com/muneshkumar-sh/ISMS-SQE-Project/commits/main/)
- [Pull Requests](https://github.com/muneshkumar-sh/ISMS-SQE-Project/pulls)
- [Issues](https://github.com/muneshkumar-sh/ISMS-SQE-Project/issues)
- [GitHub Actions](https://github.com/muneshkumar-sh/ISMS-SQE-Project/actions)

The repository maintains a traceable development history
through regular commits and module integration.

### Synchronize an Existing Local Repository

Team members who already have the repository cloned
can retrieve the latest changes using:

```powershell
git status
git switch main
git pull origin main
git status
```

Commit or safely preserve any local changes before
switching branches or pulling remote updates.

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

The recorded test pass rate and code coverage measurements
represent different aspects of software quality and should
not be interpreted as proof of defect-free software.

## Future Improvements

- Complete remaining SRS requirements.
- Improve stock movement audit tracking.
- Increase backend branch coverage.
- Perform formal usability and performance testing.
- Conduct physical mobile-device testing.
- Complete Selenium CI verification.
- Evaluate additional static code quality analysis.
- Improve production deployment and backup procedures.

## Project Information

| Attribute | Details |
|---|---|
| Project | Inventory and Stock Management System |
| Abbreviation | ISMS |
| Course | Software Quality Engineering |
| University | Sukkur IBA University |
| Project Type | Team Project |
| Repository | [ISMS-SQE-Project](https://github.com/muneshkumar-sh/ISMS-SQE-Project) |

### Team Members

- Munesh Kumar
- Tanveer Ali
- Yougesh Kumar

## Conclusion

The Inventory and Stock Management System demonstrates
software development and Software Quality Engineering
through implementation, systematic testing, defect
management, version control and evidence-based quality
measurement.

The project combines a functional inventory management
application with documented quality assurance activities,
automated backend testing, cross-browser regression testing
and measurable software quality results.

The source code, formal project deliverables, application
screenshots and testing evidence are maintained in the
GitHub repository for academic evaluation and future
improvement.
