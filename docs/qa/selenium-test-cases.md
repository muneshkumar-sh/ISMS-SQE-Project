# ISMS - Selenium E2E Test Cases

## 1. Purpose

Document automated browser test scenarios, expected results
and relevant SRS requirements.

## 2. Batch B - Authentication and Authorization

Preconditions: Application running, browser available,
and valid role-specific accounts configured where required.

| ID | Scenario | Test action | Expected result | SRS | Status |
|---|---|---|---|---|---|
| E2E-01 | Valid login | Submit valid owner credentials | Dashboard opens | FR01 | Passed |
| E2E-02 | Invalid login | Submit invalid credentials | Login rejected | FR01 | Passed |
| E2E-03 | Session persistence | Refresh authenticated dashboard | Session remains active | FR01 | Passed |
| E2E-04 | Logout | Logout and reopen dashboard | Redirect to login | FR03 | Passed |
| E2E-05 | Protected routes | Open six protected routes without login | Redirect to login | FR02 | Passed |
| AUTH-01 | Owner navigation | Login as owner | Owner menu available | FR02 | Passed |
| AUTH-02 | Manager navigation | Login as manager | Management menu without user management | FR02 | Passed |
| E2E-09 | Manager restriction | Open /users as manager | Forbidden page | FR02 | Passed |
| AUTH-03 | Staff navigation | Login as staff | Only permitted menu items visible | FR02, FR26 | Passed |
| E2E-24 | Staff restrictions | Open five restricted routes | Forbidden page | FR02, FR26 | Passed |
| AUTH-04 | Staff sales redirect | Open /sales as staff | Redirect to personal sales | FR26 | Passed |
| E2E-30 | Unknown route | Open an invalid URL | Page not found | Additional UI | Passed |

### Parameterized Cases

E2E-05 routes:

- /dashboard
- /products
- /users
- /stock
- /sales/new
- /reports

E2E-24 routes:

- /users
- /stock
- /stock/history
- /reports
- /sales/1

Total executed test instances: 21.

## 3. Batch C - Users, Products and Stock

Preconditions: Owner account and isolated test database.
Use unique test records for each execution.

| ID | Scenario | Test action | Expected result | SRS | Status |
|---|---|---|---|---|---|
| USR-01 | Create user | Submit valid user details | User appears in table | FR04, FR05 | Planned |
| USR-02 | Duplicate username | Submit an existing username | Duplicate rejected | FR05 | Planned |
| USR-03 | Update user | Edit user information | Updated details persist | FR04 | Planned |
| USR-04 | Account status | Deactivate and reactivate test user | Status changes correctly | FR04 | Planned |
| USR-05 | User search | Search and filter users | Matching records displayed | Additional UI | Planned |
| PRD-01 | Create product | Submit valid product details | Product appears in table | FR06 | Planned |
| PRD-02 | Product search | Search by name or SKU | Matching product displayed | FR07 | Planned |
| PRD-03 | Update product | Edit product information | Changes persist | FR08 | Planned |
| PRD-04 | Duplicate SKU | Submit an existing SKU | Duplicate rejected | FR10 | Planned |
| PRD-05 | Invalid product | Submit invalid product values | Validation prevents creation | FR10 | Planned |
| STK-01 | Stock in | Add 10 units | Quantity increases by 10 | FR11 | Planned |
| STK-02 | Stock out | Remove 3 units | Quantity decreases by 3 | FR12 | Planned |
| STK-03 | Insufficient stock | Remove more than available | Rejected without stock change | FR14 | Planned |
| STK-04 | Stock adjustment | Apply signed adjustment | Quantity changes correctly | FR13 (partial) | Planned |
| STK-05 | Movement history | Open stock history | Recorded movement displayed | FR15 (partial) | Planned |
| STK-06 | Low stock | Reduce quantity to threshold | Product appears in alerts | FR22 (partial) | Planned |

## 4. Batch D - Sales and Reports

| ID | Scenario | Expected result | SRS | Status |
|---|---|---|---|---|
| E2E-20 | Create sale | Sale recorded successfully | FR17-FR19 | Planned |
| E2E-21 | Sale stock deduction | Stock decreases correctly | FR19 | Planned |
| E2E-22 | Receipt verification | Correct sale details displayed | FR21 | Planned |
| E2E-23 | Personal sales | Staff sees own sales | FR26 | Planned |
| E2E-25 | Inventory report | Current inventory displayed | FR23 | Planned |
| E2E-26 | Low-stock report | Stock alerts displayed | FR23 | Planned |
| E2E-27 | Sales date filter | Sales within selected dates displayed | FR24 | Planned |
| E2E-28 | Invalid date range | Invalid range rejected | FR24 | Planned |

## 5. Batch E - Final Regression

| ID | Scenario | Expected result | Status |
|---|---|---|---|
| E2E-29 | Mobile navigation | Sidebar opens and closes correctly | Planned |
| CROSS-01 | Firefox execution | Supported workflows pass | Planned |

## 6. Traceability Limitations

Requirement mappings indicate relevant coverage, not complete
requirement compliance.

Signed stock adjustment does not establish target-count
adjustment compliance.

Movement history tests do not establish actor tracking.

Product category, deactivation and active-product filtering
require separate verification.
