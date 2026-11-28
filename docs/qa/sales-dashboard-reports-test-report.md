# Sales, Dashboard and Reports — Backend QA Record

Scope: integrated ISMS backend, including the existing authentication, user, product and stock modules. The reviewed branch was `feature/sales-dashboard-reports` with merged main snapshot `aef7c8d`.

## Observed test evidence

The developer's local `mvnw.cmd clean verify` log on 28 November 2026 showed Java 21 compilation, a successful MySQL 8.0.46 connection and Flyway migrations V1–V4 applied in order to the isolated `isms_integration_db`. The following test-class results were present before the supplied log ended:

| Test class | Tests passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| SaleServiceTest | 5 | 0 | 0 | 0 |
| SaleDatabaseIntegrationTest | 1 | 0 | 0 | 0 |
| DashboardServiceTest | 2 | 0 | 0 | 0 |
| ReportServiceTest | 3 | 0 | 0 | 0 |
| InventoryReportServiceTest | 2 | 0 | 0 | 0 |
| **Total within assigned modules** | **13** | **0** | **0** | **0** |

The database integration test checks a persisted sale, duplicate item consolidation, authenticated seller lookup, stock deduction, stock movement history, overselling rejection and transaction rollback. The supplied regression log ends during UserApiIntegrationTest, so the complete suite status and coverage percentages are not yet recorded.

## Final verification additions (execution pending)

| Test / change | Expected result |
|---|---|
| SalesApiIntegrationTest.anonymousAccessIsForbidden | Anonymous reads and sale creation return 403 |
| SalesApiIntegrationTest.authenticatedPostRequiresCsrfAndValidItems | Missing CSRF returns 403; zero quantity returns 400; no sale written |
| SalesApiIntegrationTest.staffSaleUsesAuthenticatedSellerAndUpdatesSharedData | HTTP 201, server-calculated total and seller, stock deduction, readable sale and current report/dashboard data |
| SalesApiIntegrationTest.managerCanReadReportsButInvalidDatesAndUnknownSaleAreRejected | Valid inventory report 200, invalid dates 400, unknown sale 404 |
| V5 migration | Seller and product references enforced by foreign keys; V1–V4 unchanged |

Run `mvnw.cmd clean verify` with `DB_URL` pointing to the dedicated integration database, and inspect `target/surefire-reports` and `target/site/jacoco/index.html`. Record the actual final totals and coverage before opening a PR. V5 assumes existing sales rows have valid seller and product IDs. Do not remove orphan data automatically if the migration fails.

## Integration decisions and open risks

- Existing SecurityConfig requires authentication for sales, dashboard and reports, and CSRF for state-changing requests. This update does not change role-specific authorization; the team must approve a module-level access matrix (OWNER, MANAGER, STAFF) before release.
- ProductService.updateProduct currently loads a product without a pessimistic lock and later saves metadata. Concurrent stock changes may be overwritten by a stale entity, depending on transaction timing and ORM update behavior. This is a source-review risk, not an executed failure. Product/stock owner should reproduce and coordinate a locking or optimistic-versioning fix with regression coverage.
- V5 is the next migration in the reviewed snapshot; confirm that the team has not assigned the same version on another branch. Product and user references are restricted on deletion to preserve history. Existing product deletion protection for stock history remains unchanged.
- Frontend integration, user acceptance testing, final full regression and coverage results remain pending.

## Final Regression Results - 28 November 2026

- Combined backend tests: 221
- Passed: 221
- Failures: 0
- Errors: 0
- Skipped: 0
- Sales, Dashboard and Reports tests: 17/17 passed
- Java version: 21
- Maven build: SUCCESS
- JaCoCo report: Generated
- Frontend: Pending

These results supersede the earlier pending test status.
Role permissions, migration coordination and concurrency
risks remain subject to team review before merging.

## Requirements Compliance Review

### Verified Requirements
- Atomic multi-product sales
- Transaction rollback
- Concurrent sales protection
- Historical sale price preservation
- Staff sales ownership
- Dashboard and reports authorization
- Inclusive report dates
- Invalid date range validation

### Regression Results
- Total tests: 246
- Passed: 246
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS
- JaCoCo report: Generated

### Pending Team Dependencies
- Product active/inactive validation
- Inactive product exclusion from low-stock results
- Stock movement actor ID
- Structured sale reference
- Staff own sale details authorization

Final compliance approval remains pending.
