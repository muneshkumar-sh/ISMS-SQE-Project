# ISMS - Software Quality Metrics

## 1. Purpose

This document summarizes the recorded automated testing,
code coverage and cross-browser regression results.

## 2. Automated Testing Metrics

| Testing Level | Executed | Passed | Failed |
|---|---:|---:|---:|
| Backend automated tests | 249 | 249 | 0 |
| Selenium Chrome regression | 46 | 46 | 0 |
| Selenium Firefox regression | 46 | 46 | 0 |
| Total | 341 | 341 | 0 |

- Final recorded pass rate: 100%.
- Distinct backend and Selenium test instances: 295.
- Selenium regression executions: 92.

The total counts both browser executions.
Earlier development and retest executions are excluded.

## 3. Backend Code Coverage

Previously recorded JaCoCo verification results:

| Coverage Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 3230 | 3383 | 95.48% |
| Branches | 119 | 156 | 76.28% |
| Lines | 804 | 843 | 95.37% |
| Complexity | 315 | 356 | 88.48% |
| Methods | 268 | 278 | 96.40% |
| Classes | 60 | 61 | 98.36% |

Source: Final backend verification report.

These metrics describe the previously verified backend
revision and do not represent frontend code coverage.

## 4. Cross-Browser Compatibility

| Browser | Tests Passed | Pass Rate | Duration |
|---|---:|---:|---:|
| Chrome | 46/46 | 100% | 402.14 seconds |
| Firefox | 46/46 | 100% | 711.84 seconds |

Combined regression duration: 1113.98 seconds.

## 5. Defect and Retest Summary

| Finding | Description | Status |
|---|---|---|
| E2E-DEF-01 | Desktop navigation assumption in mobile test | Resolved |
| E2E-DEF-02 | Incorrect generic heading assumption | Resolved |

Both findings were test-script defects.

The corrected responsive test passed individually and
during both final browser regression runs.

## 6. Metrics Formulas

Test Pass Rate = Passed Tests / Executed Tests x 100

Test Failure Rate = Failed Tests / Executed Tests x 100

Code Coverage = Covered Elements / Total Elements x 100

## 7. Quality Assessment

The recorded backend automated tests and final Selenium
regression suites completed without failures.

The results provide evidence of functional correctness,
authorization behavior and browser compatibility for
the tested scenarios.

Known requirements gaps, performance testing limitations
and incomplete coverage must remain documented.

## 8. References

- final-backend-verification-report.md
- selenium-test-plan.md
- selenium-test-cases.md
- selenium-test-execution-report.md
- Selenium HTML execution reports
