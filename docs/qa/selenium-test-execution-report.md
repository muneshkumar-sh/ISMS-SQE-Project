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
| C | Users, products and stock | 16 | 16 | Completed |
| D | Sales and reports | 8 | 8 | Completed |
| E | Responsive and cross-browser testing | 1 | 1 | Completed |

## 8. Current Selenium Metrics

- Executed: 37
- Passed: 37
- Failed: 0
- Skipped: 0
- Errors: 0
- Pass rate: 100%

## 9. Known Limitations

- Firefox execution is pending.
- E2E database isolation verified through backend startup logs.
- User, product and stock tests passed; sales and reports remain pending.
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



## 13. Batch C - User and Product Management

### Execution Summary

| Field | Value |
|---|---|
| Date | 29 November 2026 |
| Browser | Chrome |
| Database | isms_e2e_db |
| Executed | 10 |
| Passed | 10 |
| Failed | 0 |
| Skipped | 0 |
| Errors | 0 |
| Pass rate | 100% |
| Duration | 101.07 seconds |

### Detailed Results

| Test ID | Scenario | Result |
|---|---|---|
| USR-01 | Create user | Passed |
| USR-02 | Duplicate username | Passed |
| USR-03 | Update user | Passed |
| USR-04 | Deactivate and reactivate user | Passed |
| USR-05 | Search and filter users | Passed |
| PRD-01 | Create product | Passed |
| PRD-02 | Search product | Passed |
| PRD-03 | Update product | Passed |
| PRD-04 | Duplicate SKU | Passed |
| PRD-05 | Invalid product price | Passed |

### Evidence

- e2e/reports/users-products-chrome.html
- e2e/tests/test_users.py
- e2e/tests/test_products.py
- Terminal execution summary

### Defects

No failures observed during this execution.

### Cumulative Results

- Total executed test instances: 31
- Passed: 37
- Failed: 0
- Combined execution duration: 266.05 seconds

Results are aggregated across two separate Chrome runs.
A complete regression run remains pending.



## 14. Batch C - Stock Management

### Execution Summary

| Field | Value |
|---|---|
| Date | 29 November 2026 |
| Browser | Chrome |
| Database | isms_e2e_db |
| Executed | 6 |
| Passed | 6 |
| Failed | 0 |
| Skipped | 0 |
| Errors | 0 |
| Pass rate | 100% |
| Duration | 72.95 seconds |

### Detailed Results

| Test ID | Scenario | Expected Result | Status |
|---|---|---|---|
| STK-01 | Stock-in | Quantity increases from 20 to 30 | Passed |
| STK-02 | Stock-out | Quantity decreases from 20 to 17 | Passed |
| STK-03 | Insufficient stock | Rejected; quantity remains 20 | Passed |
| STK-04 | Signed adjustment | Quantity decreases from 20 to 15 | Passed |
| STK-05 | Movement history | Correct movement details recorded | Passed |
| STK-06 | Low-stock alert | Product appears at threshold of 5 | Passed |

### Evidence

- e2e/reports/stock-chrome.html
- e2e/pages/stock_page.py
- e2e/tests/test_stock.py
- Terminal execution summary
- HTML report screenshot

### Defects

No failures observed during this execution.

### Coverage Limitations

- Insufficient stock rejection was verified through the UI.
- Adjustment testing covers signed quantity changes.
- Movement actor tracking is not covered.
- Passing tests do not establish complete SRS compliance.

### Batch C Final Results

| Module | Executed | Passed | Failed |
|---|---|---|---|
| User Management | 5 | 5 | 0 |
| Product Management | 5 | 5 | 0 |
| Stock Management | 6 | 6 | 0 |
| Total | 16 | 16 | 0 |

Batch C execution duration: 174.02 seconds.

### Updated Cumulative Selenium Results

- Total executed test instances: 37
- Passed: 37
- Failed: 0
- Skipped: 0
- Errors: 0
- Pass rate: 100%
- Combined execution duration: 339.00 seconds

Results are aggregated across three separate Chrome runs.
Full regression and cross-browser testing remain pending.

## 15. Batch D - Sales and Reports

| Test ID | Scenario | Result |
|---|---|---|
| E2E-20 | Create sale | Passed |
| E2E-21 | Automatic stock deduction | Passed |
| E2E-22 | Sales receipt verification | Passed |
| E2E-23 | Personal sales history | Passed |
| E2E-25 | Inventory report | Passed |
| E2E-26 | Low-stock report | Passed |
| E2E-27 | Sales report date filtering | Passed |
| E2E-28 | Invalid date range | Passed |

- Sales tests: 4 passed in 48.01 seconds.
- Report tests: 4 passed in 38.48 seconds.
- Failed: 0.
- Evidence: e2e/reports/sales-chrome.html
- Evidence: e2e/reports/reports-chrome.html

## 16. Batch E - Responsive Testing

Test ID: E2E-29

Initial execution failed because the login page object
expected desktop navigation to be visible on mobile.

The second execution failed because the test expected
a visible generic h1 heading.

The test was corrected to verify page-specific content
and viewport dimensions.

Final targeted execution: Passed in 9.43 seconds.

The actual Chrome viewport was 500 pixels.
All five tested pages had no horizontal page overflow.

Both historical failures are retained as evidence.
No frontend modification was required.

## 17. Final Cross-Browser Regression

### Environment

- Windows 11
- Python 3.14.6
- pytest 9.2.0
- pytest-html 4.2.0
- Selenium WebDriver
- Google Chrome
- Mozilla Firefox 160.0.1
- Isolated database: isms_e2e_db

### Execution Results

| Metric | Chrome | Firefox | Combined |
|---|---:|---:|---:|
| Executed | 46 | 46 | 92 |
| Passed | 46 | 46 | 92 |
| Failed | 0 | 0 | 0 |
| Skipped | 0 | 0 | 0 |
| Errors | 0 | 0 | 0 |
| Pass rate | 100% | 100% | 100% |
| Duration (seconds) | 402.14 | 711.84 | 1113.98 |

### Module Results

| Module | Chrome | Firefox |
|---|---|---|
| Authentication | 10/10 | 10/10 |
| Authorization | 11/11 | 11/11 |
| User Management | 5/5 | 5/5 |
| Product Management | 5/5 | 5/5 |
| Stock Management | 6/6 | 6/6 |
| Sales Management | 4/4 | 4/4 |
| Reports and Analytics | 4/4 | 4/4 |
| Responsive UI | 1/1 | 1/1 |

### Evidence

- e2e/reports/full-regression-chrome.html
- e2e/reports/full-regression-firefox.html
- e2e/reports/responsive-chrome-initial-failure.html
- e2e/reports/responsive-chrome-second-failure.html
- e2e/reports/responsive-chrome.html

### Final Status

All 46 planned Selenium test instances passed on both browsers.
The final regression supersedes earlier interim execution totals.

No unresolved Selenium execution failures remain.

### Remaining Coverage Limitations

- Signed stock adjustment differs from SRS target-count adjustment.
- Stock movement actor tracking is not verified.
- Product category and soft-deactivation requirements remain gaps.
- Receipt and report printing tests verify control availability.
- Physical mobile devices were not tested.
- Personal sales history does not establish cross-user isolation.
- Regression duration is not an application performance benchmark.
- Passing tests do not establish complete SRS compliance.

