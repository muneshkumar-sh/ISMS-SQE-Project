# Backend Integration Defect and Regression Testing Report

## 1. Project Information

| Field | Details |
|---|---|
| Project | Inventory and Stock Management System (ISMS) |
| Course | Software Quality Engineering |
| Report Type | Integration Defect and Regression Testing Report |
| Report Version | 1.0 |
| Date | 28 November 2026 |
| Prepared By | Munesh Kumar |
| Integration Branch | fix/backend-integration |
| Target Branch | main |
| Pull Request | #8 |
| Verified Main Commit | aef7c8d |
| Status | Completed |

## 2. Objective

The objective of this report is to document the backend integration defects identified after merging the Authentication, User Management, Product Management and Stock Management modules.

The report also records the corrective actions, regression testing results, code coverage and post-merge verification performed to ensure that the integrated backend operates correctly.

## 3. Scope

The following backend modules were included in integration testing:

- Authentication
- User Management
- Product Management
- Stock Management
- Session Management
- CSRF Protection
- Database Integration
- API Exception Handling

Sales Management, Dashboard and Reports are not included in this testing baseline because their integration is pending.

## 4. Testing Environment

| Component | Technology |
|---|---|
| Operating System | Windows |
| Backend Framework | Spring Boot 4.2.0 |
| Java Runtime | Java 24.0.1 |
| Java Compilation Target | Java 21 |
| Database | MySQL 9.2 |
| Test Database | isms_user_test_db |
| Testing Framework | JUnit 5 |
| Mocking Framework | Mockito |
| API Testing | Spring MockMvc |
| Code Coverage | JaCoCo 0.8.13 |
| Build Tool | Maven Wrapper |
| Database Migration | Flyway |
| Version Control | Git and GitHub |

## 5. Initial Integration Testing

After merging Product and Stock Management into the main branch through PR #4, the combined backend regression test suite was executed.

Command:

```powershell
.\mvnw.cmd clean verify
```

### Initial Results

| Metric | Result |
|---|---:|
| Total Tests | 204 |
| Passed | 120 |
| Failed | 84 |
| Errors | 0 |
| Skipped | 0 |
| Pass Rate | 58.82% |
| Build Status | FAILURE |

Although the modules had passed their previous individual testing, the combined regression suite revealed cross-module integration defects.

## 6. Defect Report

### 6.1 DEF-INT-001: CSRF Interference Between Integration Tests

| Field | Details |
|---|---|
| Defect ID | DEF-INT-001 |
| Title | CSRF interference between backend integration tests |
| Defect Type | Integration Testing Defect |
| Severity | High |
| Priority | High |
| Affected Modules | Authentication, User Management and Product Management |
| Status | Resolved and Verified |

**Description**

After integrating Product Management, several Authentication and User Management integration tests failed because the expected CSRF cookie was not available.

**Expected Behavior**

The CSRF endpoint should return:

- Cookie: XSRF-TOKEN
- Header name: X-XSRF-TOKEN
- Valid CSRF token in the response body

**Actual Behavior**

The integration tests received X-CSRF-TOKEN as the header name without the expected XSRF-TOKEN cookie.

**Observed Error**

```text
No cookie with name 'XSRF-TOKEN'
```

**Root Cause**

ProductControllerTest used simulated CSRF tokens through Spring Security's MockMvc csrf() request post-processor.

This interfered with the CSRF token repository used by other tests sharing the Spring application context.

**Corrective Action**

The simulated CSRF calls were replaced with real CSRF token exchanges.

A realCsrf() helper method was implemented in ProductControllerTest to:

1. Request a token from /api/auth/csrf.
2. Verify that the XSRF-TOKEN cookie exists.
3. Extract the CSRF token from the response.
4. Attach the cookie and X-XSRF-TOKEN header to the request.

**Modified File**

```text
backend/src/test/java/com/isms/backend/product/ProductControllerTest.java
```

**Fix Commit**

```text
d9eb60b fix(test): prevent CSRF interference in backend integration tests
```

**Retesting Results**

| Metric | Result |
|---|---:|
| Total Tests | 204 |
| Passed | 184 |
| Failed | 20 |
| Errors | 0 |
| Skipped | 0 |
| Pass Rate | 90.20% |

The CSRF-related failures were resolved. The remaining failures revealed a separate exception handling conflict.

### 6.2 DEF-INT-002: Cross-Module Exception Handler Conflict

| Field | Details |
|---|---|
| Defect ID | DEF-INT-002 |
| Title | Global product exception handler interferes with user validation |
| Defect Type | Backend Integration Defect |
| Severity | Medium |
| Priority | High |
| Affected Modules | User Management and Product Management |
| Status | Resolved and Verified |

**Description**

Twenty User Management API validation tests failed after resolving the CSRF integration defect.

The HTTP status code was correctly returned as 400 Bad Request, but the validation response structure was incorrect.

**Expected Response**

```json
{
    "message": "Validation failed",
    "errors": {
        "password": "Password is required"
    }
}
```

**Actual Response**

```json
{
    "password": "Password is required"
}
```

**Observed Error**

```text
java.lang.AssertionError:
No value at JSON path "$.message"
```

**Affected Test Cases**

| Test Group | Failed Tests |
|---|---:|
| Invalid user creation requests | 11 |
| Invalid user update requests | 7 |
| Invalid account status requests | 2 |
| Total | 20 |

**Root Cause**

ProductExceptionHandler used a globally scoped RestControllerAdvice annotation.

As a result, it could handle validation exceptions originating from User Management controllers instead of allowing UserExceptionHandler to produce the expected response.

**Corrective Action**

The global exception handler annotation:

```java
@RestControllerAdvice
```

Was replaced with:

```java
@RestControllerAdvice(basePackages = "com.isms.backend.product")
```

This restricted ProductExceptionHandler to the Product Management package and its subpackages, including Stock Management.

The existing UserExceptionHandler and API response formats were preserved.

**Modified File**

```text
backend/src/main/java/com/isms/backend/product/exception/ProductExceptionHandler.java
```

**Fix Commit**

```text
92d5d91 fix(backend): scope product exception handler to prevent cross-module conflicts
```

**Retesting Results**

| Metric | Result |
|---|---:|
| Total Tests | 204 |
| Passed | 204 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Pass Rate | 100% |
| Build Status | SUCCESS |

Both integration defects were successfully resolved.

## 7. Regression Testing Summary

| Testing Stage | Total | Passed | Failed | Pass Rate |
|---|---:|---:|---:|---:|
| Initial integration testing | 204 | 120 | 84 | 58.82% |
| After CSRF fix | 204 | 184 | 20 | 90.20% |
| After exception handler fix | 204 | 204 | 0 | 100% |
| Post-merge verification | 204 | 204 | 0 | 100% |

## 8. Final Test Execution Results

| Test Class | Tests | Passed | Failed |
|---|---:|---:|---:|
| AuthControllerTest | 2 | 2 | 0 |
| AuthSecurityTest | 14 | 14 | 0 |
| BackendApplicationTests | 1 | 1 | 0 |
| ProductControllerTest | 18 | 18 | 0 |
| ProductRepositoryTest | 5 | 5 | 0 |
| ProductServiceTest | 11 | 11 | 0 |
| ProductTest | 3 | 3 | 0 |
| StockControllerTest | 5 | 5 | 0 |
| StockMovementRepositoryTest | 2 | 2 | 0 |
| StockMovementTest | 2 | 2 | 0 |
| StockServiceTest | 15 | 15 | 0 |
| PasswordConfigTest | 3 | 3 | 0 |
| SessionRevocationServiceTest | 9 | 9 | 0 |
| AccountChangeIntegrationTest | 10 | 10 | 0 |
| AccountConcurrencyIntegrationTest | 5 | 5 | 0 |
| AccountRollbackIntegrationTest | 4 | 4 | 0 |
| UserApiIntegrationTest | 67 | 67 | 0 |
| UserServiceTest | 28 | 28 | 0 |
| **Total** | **204** | **204** | **0** |

## 9. JaCoCo Code Coverage

The combined backend coverage report was generated after successfully resolving both integration defects.

A total of 38 production classes were analyzed.

| Coverage Metric | Covered | Total | Coverage | Proposed Target | Status |
|---|---:|---:|---:|---:|---|
| Instructions | 1818 | 1921 | 94.64% | 85% | Achieved |
| Branches | 83 | 104 | 79.81% | 75% | Achieved |
| Lines | 539 | 569 | 94.73% | 85% | Achieved |
| Methods | 186 | 192 | 96.88% | 90% | Achieved |
| Classes | 37 | 38 | 97.37% | 90% | Achieved |

All five proposed aggregate coverage targets were achieved.

The coverage targets are assessment targets and are not currently enforced as automatic Maven build thresholds.

### Coverage Report Location

```text
backend/target/site/jacoco/index.html
```

The coverage report can be regenerated using:

```powershell
.\mvnw.cmd clean verify
```

## 10. Database Verification

Flyway successfully validated all three existing database migrations.

| Migration | Purpose | Status |
|---|---|---|
| V1 | Users table | Validated |
| V2 | Products table | Validated |
| V3 | Stock movements table | Validated |

The test database schema was up to date, and no additional migrations were required for these integration fixes.

## 11. Pull Request and Version Control

The integration fixes were implemented on the following branch:

```text
fix/backend-integration
```

| Commit | Description |
|---|---|
| d9eb60b | Resolve CSRF interference in backend integration tests |
| 92d5d91 | Restrict product exception handler scope |
| aef7c8d | Merge integration fixes into main through PR #8 |

Pull Request:

https://github.com/muneshkumar-sh/ISMS-SQE-Project/pull/8

Both corrective changes were committed separately to maintain traceability.

## 12. Post-Merge Regression Verification

After merging PR #8, the local main branch was updated using:

```powershell
git switch main
git pull --ff-only origin main
git status
git log -1 --oneline
```

The complete regression test suite was executed again on main:

```powershell
.\mvnw.cmd clean verify
```

### Final Execution Results

```text
Tests run: 204, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

Total time: 01:54 min
```

| Verification Item | Result |
|---|---|
| Branch | main |
| Commit | aef7c8d |
| Local and Remote Synchronization | Verified |
| Regression Tests | 204/204 Passed |
| Database Connection | Successful |
| Flyway Migration Validation | Successful |
| JAR Packaging | Successful |
| JaCoCo Report Generation | Successful |
| Final Build | SUCCESS |

The post-merge regression results confirm that both integration fixes remain effective on the main branch.

## 13. Defect Closure Summary

| Defect ID | Description | Severity | Status |
|---|---|---|---|
| DEF-INT-001 | CSRF test interference | High | Closed |
| DEF-INT-002 | Cross-module exception handler conflict | Medium | Closed |

Both defects were closed after corrective implementation, successful retesting, pull request merging and post-merge regression verification.

## 14. Known Limitations

- Sales Management, Dashboard and Reports are not included in the current integration baseline.
- Frontend and backend system integration testing is pending.
- Complete end-to-end testing is pending.
- Coverage thresholds are not automatically enforced by Maven.
- Authentication branch coverage requires further improvement.
- Maven repository metadata and Mockito dynamic agent warnings remain but did not prevent successful execution.
- A 100% test pass rate does not guarantee the absence of undiscovered defects.

## 15. Conclusion

The backend integration testing successfully identified and resolved two cross-module defects involving CSRF test interference and exception handling.

The test pass rate improved from 58.82% to 100%. All 204 automated tests passed before and after merging the integration fixes into main.

The combined backend achieved all five proposed aggregate code coverage targets.

The Authentication, User Management, Product Management and Stock Management modules now provide a verified backend baseline for frontend development and subsequent integration of the remaining modules.