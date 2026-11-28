# ISMS - Selenium E2E Test Plan

## 1. Objective

Verify the Inventory and Stock Management System through
automated browser-based end-to-end testing.

## 2. Scope

- Authentication and session management
- Role-based authorization
- User management
- Product management
- Stock management
- Sales and receipts
- Reports
- Responsive navigation
- Cross-browser compatibility

## 3. Testing Tools

| Tool | Purpose |
|---|---|
| Python 3.14.6 | Test programming |
| Selenium WebDriver | Browser automation |
| Pytest 9.2.0 | Test execution |
| Pytest HTML 4.2.0 | HTML reporting |
| Chrome | Primary browser |
| Firefox | Cross-browser testing |
| GitHub | Version control |

## 4. Test Environment

- Operating system: Windows 11
- Frontend: React, Vite and Tailwind CSS
- Backend: Java Spring Boot
- Database: MySQL
- Frontend URL: http://localhost:5173
- Backend URL: http://localhost:8080
- Authentication: Session-based authentication

## 5. Testing Strategy

- Page Object Model
- Explicit waits
- Independent browser sessions
- Positive and negative test cases
- Role-based access verification
- Unique test data
- Screenshots on test failures
- HTML execution reports

## 6. Testing Batches

| Batch | Scope |
|---|---|
| A | Selenium infrastructure |
| B | Authentication and authorization |
| C | Users, products and stock |
| D | Sales and reports |
| E | Cross-browser and final regression |

## 7. Entry Criteria

- Frontend and backend are running.
- Required dependencies are installed.
- Test accounts are available.
- Database connectivity is established.
- Isolated database is confirmed before data-changing tests.

## 8. Exit Criteria

- All planned critical and high-priority tests are executed.
- Critical defects are resolved and retested.
- Remaining defects and limitations are documented.
- Execution reports and screenshots are preserved.
- Test cases are mapped to relevant requirements.

## 9. Test Data and Security

Credentials are stored in a local ignored .env file.
Passwords and session cookies must not be committed.

Data-changing tests should use an isolated E2E database.
Existing development records must not be deleted.

## 10. Limitations

Browser tests do not replace backend unit, integration,
API security, concurrency or performance testing.
