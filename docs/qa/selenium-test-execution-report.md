# ISMS - Selenium E2E Test Execution Report

## 1. Overview

This report records actual automated browser test executions
for the Inventory and Stock Management System.

## 2. Execution Record - Batch B

| Field | Value |
|---|---|
| Execution date | 29 November 2026 |
| Browser | Chrome |
| Operating system | Windows 11 |
| Python | 3.14.6 |
| Pytest | 9.2.0 |
| Pytest HTML | 4.2.0 |
| Total tests | 21 |
| Passed | 21 |
| Failed | 0 |
| Skipped | 0 |
| Errors | 0 |
| Pass rate | 100% |
| Execution time | 164.98 seconds |

## 3. Detailed Results

| Test category | Executed | Passed | Failed |
|---|---:|---:|---:|
| Valid login | 1 | 1 | 0 |
| Invalid login | 1 | 1 | 0 |
| Session persistence | 1 | 1 | 0 |
| Logout | 1 | 1 | 0 |
| Unauthenticated routes | 6 | 6 | 0 |
| Owner navigation | 1 | 1 | 0 |
| Manager permissions | 2 | 2 | 0 |
| Staff permissions | 6 | 6 | 0 |
| Staff sales redirect | 1 | 1 | 0 |
| Unknown route | 1 | 1 | 0 |
| Total | 21 | 21 | 0 |

## 4. Execution Command

Run from the e2e directory:

    python -m pytest tests/test_authentication.py tests/test_authorization.py --browser chrome --html=reports/auth-security-chrome.html --self-contained-html --tb=short

## 5. Evidence

- e2e/reports/auth-security-chrome.html
- Terminal execution summary
- HTML report screenshots
- e2e/tests/test_authentication.py
- e2e/tests/test_authorization.py

Generated reports and screenshots are retained locally
and are not automatically tracked by Git.

## 6. Defects

No failures were observed during the recorded Batch B run.

This does not establish that the entire system is defect-free.

## 7. Batch Progress

| Batch | Scope | Executed | Passed | Status |
|---|---|---:|---:|---|
| A | Selenium infrastructure | N/A | N/A | Completed |
| B | Authentication and authorization | 21 | 21 | Completed |
| C | Users, products and stock | 0 | 0 | Pending |
| D | Sales and reports | 0 | 0 | Pending |
| E | Cross-browser regression | 0 | 0 | Pending |

## 8. Current Selenium Metrics

- Executed: 21
- Passed: 21
- Failed: 0
- Skipped: 0
- Errors: 0
- Pass rate: 100%

## 9. Known Limitations

- Firefox execution is pending.
- E2E database isolation verified through backend startup logs.
- Functional Selenium tests are pending.
- Frontend authorization tests do not establish direct API security.
- Backend SRS gaps require separate verification.

## 10. Conclusion

All 21 authentication and authorization test instances
passed in the recorded Chrome execution.

Further functional and cross-browser testing is required
before final acceptance.

## 11. E2E Database Environment Verification

Date: 29 November 2026

- Database: isms_e2e_db
- Database engine: MySQL 9.2
- Database connectivity: Successful
- Owner login: Successful
- Dashboard loading: Successful
- Flyway migrations: 5 successful
- Migration failures: 0

### Migration Results

| Version | Description | Result |
|---|---|---|
| V1 | Create users table | Passed |
| V2 | Create products table | Passed |
| V3 | Create stock movements table | Passed |
| V4 | Create sales tables | Passed |
| V5 | Add sales integrity constraints | Passed |

The E2E schema was initialized successfully.
Existing development data is stored separately.



## 12. Backend Runtime Verification

- Active profile: dev
- Backend port: 8080
- JDBC database: isms_e2e_db
- Flyway migrations: 5 successful
- Initial owner account: Created
- Startup time: 16.323 seconds
- Environment status: Ready for functional E2E testing

