# Backend Security and API Improvement Report

## 1. Project Information

| Field | Details |
|---|---|
| Project | Inventory and Stock Management System (ISMS) |
| Course | Software Quality Engineering |
| Date | 28 November 2026 |
| Module | Backend Security and API Integration |
| Prepared By | Munesh Kumar |
| Status | Implemented, tested and merged |

## 2. Purpose

This report documents the backend security improvements, standardized API error responses, defect resolution and regression testing performed after the initial backend integration.

The main objective was to improve compliance with the Software Requirements Specification (SRS), strengthen backend security and provide consistent API responses for frontend integration.

## 3. Requirements Addressed

| Requirement ID | Description | Status |
|---|---|---|
| FR-01 | Secure authentication | Existing functionality regression-tested |
| FR-02 | Role-based authorization | Implemented for configured endpoints |
| FR-03 | Secure logout and session invalidation | Regression-tested |
| FR-26 | Staff access to own sales history and details | Security configuration implemented; ownership verification pending |
| FR-28 | Consistent API error responses | Partially completed |
| NFR-04 | Security and least-privilege access | Improved |
| NFR-06 | Software maintainability | Improved |

## 4. Role-Based Authorization Improvements

Previously, some backend endpoints were accessible to authenticated users without sufficient role-specific restrictions.

The Spring Security configuration was updated to enforce permissions according to the OWNER, MANAGER and STAFF roles.

### 4.1 Role Permission Matrix

| Operation | OWNER | MANAGER | STAFF |
|---|---|---|---|
| Login and logout | Allowed | Allowed | Allowed |
| View products | Allowed | Allowed | Allowed |
| Create and update products | Allowed | Allowed | Denied |
| Delete or deactivate products | Allowed | Allowed | Denied |
| Manual stock operations | Allowed | Allowed | Denied |
| View stock movement history | Allowed | Allowed | Denied |
| Manage user accounts | Allowed | Denied | Denied |
| Create sales | Allowed | Allowed | Allowed |
| View own sales history | Allowed | Allowed | Allowed |
| View own sale details | Allowed | Allowed | Allowed |
| View organization-wide sales | Allowed | Allowed | Denied |
| View low-stock dashboard | Allowed | Allowed | Allowed |
| View aggregate dashboard information | Allowed | Allowed | Denied |
| Access reports | Allowed | Allowed | Denied |

The matrix represents configured backend authorization rules. Sales, dashboard and report permissions require final verification after their controllers are integrated.

### 4.2 Security Measures

- Server-side role-based authorization.
- Denial of unspecified endpoints.
- Session-based authentication.
- HttpOnly session cookies.
- CSRF protection for state-changing requests.
- Session invalidation after logout.
- Session revocation following relevant account changes.

### 4.3 Testing

Thirteen additional product and stock authorization tests were introduced.

The tests covered authorized product access, unauthorized product modifications, restricted stock operations, invalid roles, missing CSRF tokens and unspecified endpoints.

Regression result:

- Total tests: 217
- Passed: 217
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

## 5. Standardized API Error Responses

### 5.1 Problem

Different backend modules previously returned different error response structures.

Product validation errors used a flat field-error structure, while user management errors used a message and nested errors object.

Spring Security also returned default or hardcoded responses for certain authentication and authorization failures.

These inconsistencies could make frontend error handling difficult.

### 5.2 Implemented Solution

A shared API error response class was introduced:

`common/exception/ApiErrorResponse.java`

The following classes were created or updated:

| Class | Purpose |
|---|---|
| ApiErrorResponse.java | Shared API error structure |
| ProductExceptionHandler.java | Product and stock error handling |
| UserExceptionHandler.java | User management error handling |
| AuthExceptionHandler.java | Authentication and malformed login request handling |
| SecurityErrorWriter.java | JSON responses from the security filter chain |
| SecurityConfig.java | Authentication, authorization, CSRF and expired-session error configuration |

### 5.3 Standard Error Structure

Example of a forbidden request:

```json
{
  "timestamp": "2026-11-28T00:00:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/users"
}
```

Example of a validation error:

```json
{
  "timestamp": "2026-11-28T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/products/1/stock/in",
  "errors": {
    "reason": "Reason must not exceed 255 characters."
  }
}
```

The timestamps and product IDs above are illustrative.

The errors field is included when field-level validation errors are available.

### 5.4 Supported Error Scenarios

| Scenario | HTTP Status | Response Message |
|---|---|---|
| Incorrect login credentials | 403 | Invalid username or password |
| Unknown username | 403 | Invalid username or password |
| Inactive account login | 403 | Invalid username or password |
| Unauthenticated request | 403 | Authentication required. Please login. |
| Unauthorized role | 403 | Access denied |
| Missing or invalid CSRF token | 403 | Invalid or missing CSRF token |
| Expired session | 403 | Session expired. Please login again. |
| Malformed request body | 400 | Invalid request body or field value |
| Field validation failure | 400 | Validation failed |
| Resource not found | 404 | Resource-specific message |
| Duplicate username or SKU | 409 | Conflict-specific message |

Existing HTTP status codes were preserved to maintain compatibility with the current backend API.

## 6. Defects Encountered and Resolved

The following defect identifiers are local to this report.

| Defect ID | Description | Severity | Status |
|---|---|---|---|
| DEF-SEC-001 | Insufficient role-specific endpoint restrictions | High | Resolved for configured endpoints |
| DEF-SEC-002 | Inconsistent API error response structures | Medium | Resolved for integrated modules |
| DEF-SEC-003 | Exception-handler failures during error-response integration | High | Resolved |
| DEF-SEC-004 | Outdated product validation JSON assertion | Medium | Resolved |
| DEF-SEC-005 | Missing security error writer source file | High | Resolved |
| DEF-SEC-006 | Missing staff own-sale details endpoint permission | High | Configuration fixed |

### 6.1 Exception Handler Regression

During the initial error-response integration, the targeted regression produced:

- Tests executed: 98
- Passed: 63
- Failures: 23
- Errors: 12

The shared ApiErrorResponse.java source file was missing from its expected directory.

After creating the file and performing a clean Maven build, 97 of 98 tests passed.

The remaining failure was caused by an outdated JSON assertion expecting `$.reason` instead of `$.errors.reason`.

The assertion was updated to match the new response contract without changing the expected validation message.

### 6.2 Security Error Writer Compilation Failure

The initial security error integration failed to compile because SecurityErrorWriter could not be resolved.

The required Java source files were created in their correct directories, and a clean build was performed.

The corrected targeted regression included 123 tests, reported as passing.

## 7. Error Response Contract Testing

Seven existing authentication and security tests were strengthened.

Three additional tests were introduced:

| Test ID | Test Scenario | Result |
|---|---|---|
| AT-15 | Standard error response for unauthorized role | Pass |
| AT-16 | Standard error response for invalid CSRF token | Pass |
| AT-17 | Standard error response for malformed login JSON | Pass |

The tests verified HTTP status, JSON content type, timestamp presence, status field, error description, message and request path.

The product validation test was also updated to verify the nested errors structure.

## 8. Staff Own-Sale Details Permission

During coordination with the sales module developer, a missing authorization rule was identified for individual sale details.

The existing permission supported:

`GET /api/sales/my`

The updated configuration supports:

- GET /api/sales/my
- GET /api/sales/my/**

OWNER, MANAGER and STAFF can access these routes at the security configuration level.

General sales endpoints remain restricted to OWNER and MANAGER.

The sales service must independently verify that the requested sale belongs to the authenticated user.

This ownership verification must be tested during final sales-module integration.

## 9. Regression Testing Summary

| Development Stage | Tests | Passed | Failures | Errors |
|---|---:|---:|---:|---:|
| Previous backend integration | 204 | 204 | 0 | 0 |
| Role authorization improvements | 217 | 217 | 0 | 0 |
| Initial error-response regression | 98 | 63 | 23 | 12 |
| Error-response clean retest | 98 | 97 | 1 | 0 |
| Corrected product regression | 31 | 31 | 0 | 0 |
| Authentication and security targeted regression | 123 | 123 | 0 | 0 |
| Error contract full regression | 220 | 220 | 0 | 0 |
| Staff own-sale permission regression | 220 | 220 | 0 | 0 |

Targeted regression runs are subsets of the full test suite and must not be added together to calculate the total number of tests.

### 9.1 Final Regression Result

- Command: `./mvnw.cmd clean verify`
- Total tests: 220
- Passed: 220
- Failures: 0
- Errors: 0
- Skipped: 0
- Pass rate: 100%
- Build status: SUCCESS
- Build duration: 1 minute 47 seconds
- Classes analyzed: 41

### 9.2 Test Environment

| Component | Technology |
|---|---|
| Backend | Spring Boot 4.2.0 |
| Java runtime | Java 24.0.1 |
| Java compilation target | Java 21 |
| Database | MySQL 9.2 |
| Test database | isms_user_test_db |
| Database migrations | Flyway V1–V3 |
| Testing tools | JUnit, Mockito, MockMvc |
| Build tool | Maven Wrapper |
| Coverage tool | JaCoCo 0.8.13 |

## 10. Code Coverage Analysis

The following coverage results were recorded after the error-response improvements.

| Metric | Initial Integration | Role Authorization | Error Response Improvements |
|---|---:|---:|---:|
| Instruction coverage | 94.64% | 95.20% | 95.31% |
| Branch coverage | 79.81% | 79.81% | 80.19% |
| Line coverage | 94.73% | 94.89% | 95.15% |
| Method coverage | 96.88% | 96.88% | 96.60% |
| Class coverage | 97.37% | 97.37% | 97.56% |
| Classes analyzed | 38 | 38 | 41 |

### 10.1 Package-Level Instruction Coverage

| Package | Coverage |
|---|---:|
| Shared exception | 100% |
| Authentication exception | 100% |
| User exception | 100% |
| Product management | 100% |
| Product DTO | 100% |
| User DTO | 100% |
| Stock DTO | 100% |
| Security | 99% |
| Stock management | 99% |
| Authentication | 94% |
| User management | 86% |
| Product exception | 84% |
| Backend application | 37% |

The improvements increased overall instruction, branch, line and class coverage. Method coverage decreased slightly following the addition of new methods.

Coverage indicates the extent of code exercised by automated tests. It does not independently establish complete requirements compliance or the absence of defects.

The staff own-sale permission regression generated a new coverage report, but its exact percentages have not been separately recorded here.

## 11. GitHub Change History

| Pull Request | Description | Status |
|---|---|---|
| #11 | Backend role-based authorization | Merged |
| #12 | Standardized backend API and security error responses | Merged |
| #13 | Staff own-sale details permission | Merged |

### 11.1 Implementation Commits

| Commit | Description |
|---|---|
| 3e7dd49 | fix(backend): standardize API and security error responses |
| 201ff4c | test(backend): verify standardized API error response contracts |
| 95c8549 | Merge pull request #12 |
| 41b7164 | fix(security): allow staff access to own sale details |
| 41d2ea4 | Merge pull request #13 |

Backend code baseline at the time of preparing this report: `41d2ea4`.

## 12. Design Decisions and Remaining Limitations

- HTTP 403 was retained for unauthenticated requests and invalid credentials to preserve existing API behavior. The SDS proposes HTTP 401 for unauthenticated requests.
- The shared validation response uses the field name errors instead of the SDS-proposed fieldErrors.
- Sales-module exceptions must be integrated with the shared error response structure.
- Unexpected server errors still require standardized handling.
- Sale ownership enforcement requires verification using the actual sales endpoints.
- Product active/inactive status, stock movement actor ID and structured sale references require final integration.
- A combined regression run is required after the remaining backend modules are merged.

## 13. Conclusion

The backend security and API error-response improvements were implemented, tested and merged successfully.

The latest regression completed with 220 passing tests, zero failures and zero errors.

The changes provide a more consistent and secure backend foundation for frontend development.

Final requirements compliance will be evaluated after the remaining product, stock, sales, dashboard and report improvements are integrated and tested.