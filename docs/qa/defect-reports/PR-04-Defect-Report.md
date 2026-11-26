# PR #4 — Defect Report

**Project:** Inventory and Stock Management System (ISMS)  
**Version:** 1.0  
**Date:** 26 November 2026  
**Reviewer:** Munesh Kumar  
**Module:** Product and Stock Management  
**PR:** #4 — feature/product-stock

## 1. Defect register

| ID | Title | Severity (proposed) | Priority (proposed) | Status | Test |
|---|---|---|---|---|---|
| DEF-01 | Direct quantity update bypasses stock history | High | High | Open | IT-12 |
| DEF-02 | Product deletion with history returns HTTP 500 | Medium | High | Open | IT-13 |
| DEF-03 | Missing SKU and product name length validation | Medium | High | Open | IT-14A/B |
| DEF-05 | Insufficient stock returns HTTP 500 | Medium | High | Open | IT-11 |
| DEF-06 | Missing movement reason length validation | Medium | High | Open | IT-14C |

Proposed assignee for all five: Tanveer Ali. Assignment has not been made on GitHub. IDs retain the original review numbering.

## 2. Common reproduction prerequisites

Run the reviewed backend against `isms_test_db`, authenticate as a test OWNER, retain the session cookie and include a valid CSRF header for state-changing requests. Use disposable test data. Product ID 15 is the original evidence ID; substitute the equivalent test product ID on reruns. Do not reproduce on production data.

## 3. Detailed defects

### DEF-01 — Direct quantity update bypasses stock history

**Steps:** Create a product with quantity 10; stock-in 20; stock-out 20; adjust -5. Confirm quantity 5 and three movement records. PUT `/api/products/15` with unchanged metadata and quantity 100. Retrieve the product and its movement history.

**Expected:** Reject direct quantity modification or record an auditable movement atomically.

**Actual:** PUT 200; GET 200 quantity 100; movement history remains three records, latest balance 5. Difference: 95 units without a corresponding movement.

**Impact:** Inventory balance and audit history disagree.

**Likely cause:** ProductService directly assigns the request quantity outside the stock movement service.

**Recommended fix:** Restrict general product updates to metadata; route quantity changes through transactional stock operations. Address concurrent metadata/stock writes separately.

**Regression criteria:** Metadata update preserves stock; attempted direct quantity change is rejected or properly recorded; product balance agrees with movement history.

### DEF-02 — Product deletion with history returns HTTP 500

**Steps:** With a product having three stock movements, DELETE `/api/products/15`; retrieve product and movement history.

**Expected:** Controlled rejection (proposed 409) preserving history, or an agreed archival policy.

**Actual:** 500 DataIntegrityViolationException, foreign key `fk_stock_movements_product`; product quantity 100 and all three records retained. Internal SQL and stack trace exposed in development.

**Impact:** Misleading server error and internal detail exposure; database protection itself worked.

**Recommended fix:** Check dependent records and handle the relevant constraint conflict safely, including concurrent changes. Retain the foreign key. Consider soft deletion only after policy agreement.

**Regression criteria:** Controlled response without internal details; product/history preserved; eligible deletion still works according to agreed policy.

### DEF-03 — Missing SKU and product name length validation

**Steps:** POST `/api/products` with valid remaining fields and a 51-character SKU; repeat with a valid unique SKU and 151-character name. Retrieve product list to verify no invalid product was created.

**Expected:** Controlled 400/422 validation response identifying the invalid field.

**Actual:** Both requests returned 500 with MySQL data-too-long errors for `sku` and `name`. Matching product counts were zero.

**Impact:** Invalid client input reaches the database; SQL details are exposed.

**Recommended fix:** Add `@Size(max = 50)` for SKU and `@Size(max = 150)` for name in CreateProductRequest and UpdateProductRequest, retaining existing constraints.

**Regression criteria:** Test lengths 49/50/51 and 149/150/151 with otherwise valid unique data, for both create and update. Invalid requests return safe 4xx responses without persistence.

### DEF-05 — Insufficient stock returns HTTP 500

**Steps:** Set up a product with available quantity 5. POST `/api/products/15/stock/out` with `quantityChange: 10` and a valid reason. Retrieve product and history.

**Expected:** Controlled business error (proposed 409) without stock or history changes.

**Actual:** 500 IllegalArgumentException: Insufficient stock. Available quantity: 5. Quantity remained 5 and three movement records were retained.

**Impact:** A normal business validation failure is reported as a server error; stack trace exposed in development.

**Recommended fix:** Introduce a specific insufficient-stock exception and map it to a safe client response in the exception handler.

**Regression criteria:** Excess stock-out rejected with safe 4xx; quantity/history unchanged; valid stock-out still succeeds.

### DEF-06 — Missing movement reason length validation

**Steps:** With product quantity 100 and three existing movement records, POST `/api/products/15/stock/in` with `quantityChange: 10` and a 256-character reason. Retrieve product and history.

**Expected:** Controlled 400/422; no stock or movement change.

**Actual:** 500, MySQL data-too-long error for `reason`. Final quantity 100 and movement count 3. Transaction integrity checks passed.

**Impact:** Invalid input reaches database and exposes SQL details.

**Recommended fix:** Add `@Size(max = 255)` to the reason in StockMovementRequest, retaining `@NotBlank`.

**Regression criteria:** Test 254/255/256-character reasons across stock operations; invalid requests return safe 4xx and leave state unchanged.

## 4. Additional observations and open verification

| ID | Finding | Disposition |
|---|---|---|
| DEF-04 | Concurrent metadata update may overwrite stock changes | Static concern; concurrency test pending |
| DEF-07 | Unhandled database constraint exceptions | Evidence overlaps DEF-02/03/06; not counted as separate confirmed defect |
| AUTH-01 | Invalid login returns 403 rather than proposed 401 | Functional denial passed; agree status convention |
| QA-01 | Existing automated tests left product records | Investigate isolation/cleanup |
| SEC-01 | Stack traces and SQL details exposed in development | Verify production behavior and configure safe error responses |
| DOC-01 | README lacks complete dev profile/OWNER setup | Document environment setup without credentials |

## 5. Resolution and retesting

For each confirmed defect, the proposed assignee should provide a fix and regression tests. The reviewer should verify the original reproduction steps, affected positive scenarios, full Maven suite and updated coverage. Record actual fix commit, retest date and result before closing a defect. No fixes or retests are claimed yet.

## 6. Review recommendation

Request changes; do not merge until confirmed defects are resolved or explicitly accepted by the team. Severity, priority, exact response codes and deletion policy are proposed review criteria pending SRS/team confirmation. This report is based on the recorded local review, not a fresh inspection of the current remote branch.
