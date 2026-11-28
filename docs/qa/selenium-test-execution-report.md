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
- Data-changing test database isolation is not yet confirmed.
- Functional Selenium tests are pending.
- Frontend authorization tests do not establish direct API security.
- Backend SRS gaps require separate verification.

## 10. Conclusion

All 21 authentication and authorization test instances
passed in the recorded Chrome execution.

Further functional and cross-browser testing is required
before final acceptance.
