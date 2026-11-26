# PR #4 — Integration Test Execution Report

| Field | Value |
|---|---|
| Project | Inventory and Stock Management System (ISMS) |
| Version | 1.0 |
| Date | 26 November 2026 |
| Reviewer | Munesh Kumar |
| Module | Product and Stock Management |
| PR author | Tanveer Ali |
| Pull request | #4 |
| Source branch | feature/product-stock |
| Local review branch | review/product-stock |
| Decision | Request Changes (proposed; not submitted) |

## 1. Objective and scope

Verify product and stock operations, database integrity, input validation, and integration with session-based authentication and CSRF protection. This report records the planned manual integration suite and the previously executed automated suite. It is not a full system acceptance report.

## 2. Test environment

- Windows PowerShell, Java 24.0.1, Spring Boot 4.2.0, MySQL 9.2.
- Separate database: `isms_test_db`; Flyway migrations V1–V3 applied successfully.
- Backend: `http://localhost:8080`; development profile enabled for test OWNER initialization.
- Tools: Maven Wrapper, JUnit, Mockito, MockMvc, JaCoCo and curl.
- Test account: `test_owner` (OWNER); credentials and session tokens omitted.
- Test product: ID 15, SKU TEST-001, Test Laptop, initial quantity 10, price 75000, threshold 5.

## 3. Automated test execution

Command (with test database environment variables configured):

```powershell
cd backend
.\mvnw.cmd clean verify
```

| Metric | Result |
|---|---:|
| Tests executed | 58 |
| Passed | 58 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Pass rate | 100% |

The initial run encountered 21 errors due to database authentication. After correcting the local database credentials, the rerun passed all 58 tests. No source change was required.

## 4. Code coverage

| JaCoCo metric | Coverage |
|---|---:|
| Instruction | 86% (rounded) |
| Branch | 61% (rounded) |
| Line | 85.63% |
| Method | 88.28% |
| Class | 95.65% |

Report location: `backend/target/site/jacoco/index.html`. Coverage values are from the earlier local review, not a new execution. No formal coverage threshold has been verified.

## 5. Manual integration test results

| ID | Scenario / input | Expected result | Actual result | Status |
|---|---|---|---|---|
| IT-01 | Anonymous GET /api/products | Access denied | 403 | PASS |
| IT-02 | GET /api/auth/csrf | Token and header name returned | 200, token returned | PASS |
| IT-03 | Invalid login | Authentication denied | 403; /me also 403 | PASS* |
| IT-04 | Valid OWNER login | Authenticated session created | 200 after dev profile setup | PASS |
| IT-05 | GET /api/auth/me with session | OWNER identity returned | 200, test_owner | PASS |
| IT-06 | Create and retrieve TEST-001 | 201 creation; 200 retrieval | Product 15, quantity 10 | PASS |
| IT-07 | Stock-in +20 | Quantity 30; movement recorded | 201, quantity 30, movement 3 | PASS |
| IT-08 | Stock-out 20 | Quantity 10; movement recorded | 201, quantity 10, movement 4 | PASS* |
| IT-09 | Adjustment -5 | Quantity 5; movement recorded | 201, quantity 5, movement 5 | PASS |
| IT-10 | Retrieve movement history | Three correct movement records | 200, three records | PASS |
| IT-11 | Stock-out 10 with 5 available | Controlled 4xx; no mutation | 500; quantity 5 and three records retained | FAIL |
| IT-12 | PUT product quantity 5 to 100 | Reject or record quantity change | 200; quantity 100; history still ends at 5 | FAIL |
| IT-13 | DELETE product with movement history | Controlled rejection preserving history | 500 FK violation; product and three records retained | FAIL |
| IT-14 | Oversized input fields | Controlled 4xx; no invalid persistence | All three subtests returned 500; no invalid persistence observed | FAIL |
| IT-15 | Authenticated stock-in without CSRF header | 403; no mutation | 403; quantity 100; three records | PASS |
| IT-16 | Logout and reuse old session | 204 logout; protected requests denied | 204; all four subsequent protected requests 403 | PASS |

### IT-14 subtests

| ID | Input | Expected | Actual | Status |
|---|---|---|---|---|
| IT-14A | SKU 51 characters (max 50) | 400/422 | 500, SKU too long; no matching product | FAIL |
| IT-14B | Name 151 characters (max 150) | 400/422 | 500, name too long; no matching product | FAIL |
| IT-14C | Reason 256 characters (max 255), stock-in +10 | 400/422, no mutation | 500, reason too long; quantity 100, three movements | FAIL |

### Execution deviations

- IT-03: 403 instead of proposed 401; authentication was denied. Exact status requires SRS agreement.
- IT-04: initial login failed because the test database lacked an OWNER; enabling the dev profile resolved setup.
- IT-07: initial malformed URL omitted product ID; corrected request passed.
- IT-08: actual stock-out was 20 rather than planned 8, with reused reason text. Actual quantity and movement were verified; functional pass recorded.
- IT-14 counts as one parent scenario; its three subtests are not counted separately in the overall denominator.

## 6. Execution summary

| Metric | Result |
|---|---:|
| Planned scenarios | 16 |
| Executed | 16 |
| Passed | 12 |
| Failed | 4 |
| Pending within planned suite | 0 |
| Execution rate | 100% |
| Pass rate | 75% |
| Confirmed distinct defects | 5 |

## 7. Evidence and limitations

Evidence consists of the previously shared Maven output, JaCoCo screenshot and PowerShell HTTP responses. Preserve sanitized copies of these in the project evidence folder; raw logs and screenshots are not embedded in this report. Do not commit passwords, CSRF tokens or session cookie values.

Concurrency, role-specific authorization, full SRS traceability, production error exposure and CI verification are outside the completed suite and remain unverified. The 100% automated pass rate does not establish defect-free behavior.

## 8. Conclusion

Request changes before merging PR #4. Resolve or formally accept the five confirmed defects in the companion defect report, add regression tests, and rerun automated and manual tests. The proposed HTTP status conventions and severity levels require team/SRS agreement. No PR review submission or merge is claimed by this report.
