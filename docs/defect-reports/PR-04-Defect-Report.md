# PR-04 Defect Report

**Project:** Inventory and Stock Management System (ISMS)
**Team:** Software Quality Engineering
**Verification date:** 27 November 2026
**Branch:** `feature/product-stock`

## Defect status summary

| Defect ID | Summary | Status |
|---|---|---|
| DEF-01 | Product update bypasses stock movement history | Fixed and verified |
| DEF-02 | Deleting a product with stock history causes HTTP 500 | Fixed and verified |
| DEF-03 | Missing SKU and product-name maximum-length validation | Fixed and verified |
| DEF-05 | Insufficient stock withdrawal returns HTTP 500 | Fixed and verified |
| DEF-06 | Stock movement reason exceeding 255 characters returns HTTP 500 | Fixed and verified |

## DEF-01 â€” Product quantity update bypasses stock history

**Status:** Fixed and verified

**Resolution:** Removed `quantity` from `UpdateProductRequest` and removed direct quantity modification from `ProductService.updateProduct()`. Product quantity changes are handled through stock movement operations so that movement history is recorded. Initial quantity remains supported during product creation.

**Verification:**
- Targeted `ProductServiceTest`: 10 tests passed.
- Full backend suite after this fix: 58 tests passed, 0 failures.

## DEF-02 â€” Product deletion with stock history causes HTTP 500

**Status:** Fixed and verified

**Resolution:** Added `StockMovementRepository.existsByProductId()` and `ProductHasStockHistoryException`. Product deletion now checks for stock movement history and returns HTTP 409 Conflict when history exists. Products without movement history can still be deleted.

**Verification:**
- `ProductServiceTest`: 11 tests passed.
- `ProductControllerTest`: 12 tests passed.
- Full backend suite: 60 tests passed, 0 failures, 0 errors, 0 skipped.

## DEF-03 â€” Missing maximum-length validation for SKU and product name

**Status:** Fixed and verified

**Expected constraints:**
- SKU: maximum 50 characters.
- Product name: maximum 150 characters.
- Constraints apply to both product creation and product update.

**Resolution:** Added Jakarta Validation `@Size` constraints to the SKU and name fields in `CreateProductRequest` and `UpdateProductRequest`. Existing `@NotBlank` constraints were retained.

**Verification:**
- Added four controller integration tests:
  - Create product with SKU exceeding 50 characters returns HTTP 400.
  - Create product with name exceeding 150 characters returns HTTP 400.
  - Update product with SKU exceeding 50 characters returns HTTP 400.
  - Update product with name exceeding 150 characters returns HTTP 400.
- `ProductControllerTest`: 16 tests passed, 0 failures, 0 errors.
- Full backend suite at that stage: 64 tests passed, 0 failures, 0 errors, 0 skipped.
- Build result: `BUILD SUCCESS`.

## DEF-05 â€” Insufficient stock withdrawal returns HTTP 500

**Status:** Fixed and verified

**Resolution:** The stock service already rejects withdrawals that exceed available stock by throwing `IllegalArgumentException`. The global `ProductExceptionHandler` maps this exception to HTTP 400 Bad Request.

**Verification:**
- Added an integration test using the real Spring application context.
- A withdrawal request for 10 units when only 5 are available returns HTTP 400.
- The product quantity remains unchanged at 5.
- No stock movement is recorded for the rejected request.
- Targeted integration test: 1 test passed.
- Full backend suite after this fix: 66 tests passed, 0 failures, 0 errors, 0 skipped.
- Build result: `BUILD SUCCESS`.

## DEF-06 â€” Stock movement reason exceeds database column length

**Status:** Fixed and verified

**Resolution:** Added Jakarta Validation `@Size(max = 255)` to `StockMovementRequest.reason`, with the message `Reason must not exceed 255 characters.`

**Verification:**
- Added an integration test that submits a 256-character reason.
- The request is rejected with HTTP 400 Bad Request and the expected validation message.
- Targeted integration test: 1 test passed.
- Final full backend regression suite: **67 tests passed, 0 failures, 0 errors, 0 skipped.**
- Build result: `BUILD SUCCESS`.

## Final verification

The final full backend test run on 27 November 2026 completed successfully:

| Metric | Result |
|---|---:|
| Tests run | 67 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | `BUILD SUCCESS` |

All five defects listed in this report (DEF-01, DEF-02, DEF-03, DEF-05, and DEF-06) are fixed and verified.

## Verification notes

Earlier test runs reported non-blocking dependency metadata authentication warnings and a Flyway/MySQL version compatibility warning. These warnings did not cause test failures. The duplicate-SKU warning in `ProductRepositoryTest` is expected as part of the uniqueness constraint test.
