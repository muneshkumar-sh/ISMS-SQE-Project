# ISMS - Software Quality Metrics Report

## 1. Introduction

This report evaluates the software quality of the Inventory
and Stock Management System (ISMS) using recorded backend
automated testing, Selenium regression testing and JaCoCo
code coverage results.

## 2. Test Pass Rate

### Recorded Results

| Testing Level | Executed | Passed | Failed |
|---|---:|---:|---:|
| Backend automated tests | 249 | 249 | 0 |
| Selenium Chrome | 46 | 46 | 0 |
| Selenium Firefox | 46 | 46 | 0 |
| Total executions | 341 | 341 | 0 |

### Calculation

Test Pass Rate = (Passed / Executed) x 100

= (341 / 341) x 100

= 100%

### Interpretation

All recorded backend and Selenium test executions passed.
No failed tests were recorded in the final regression results.

Note: Selenium cases were executed in two browsers.
Therefore, the total includes both browser executions.

## 3. Backend Code Coverage

Source: Previously recorded JaCoCo verification report.

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 3230 | 3383 | 95.48% |
| Lines | 804 | 843 | 95.37% |
| Branches | 119 | 156 | 76.28% |
| Methods | 268 | 278 | 96.40% |
| Classes | 60 | 61 | 98.36% |

### Interpretation

- Line coverage is 95.37%.
- Instruction coverage is 95.48%.
- Branch coverage is 76.28%.
- Method coverage is 96.40%.
- Class coverage is 98.36%.

Branch coverage is comparatively lower. Additional tests
should focus on untested decision paths.

These figures represent the previously verified backend
revision and do not represent frontend coverage.

## 4. Cross-Browser Compatibility

| Browser | Passed | Total | Pass Rate | Duration |
|---|---:|---:|---:|---:|
| Google Chrome | 46 | 46 | 100% | 402.14 seconds |
| Mozilla Firefox | 46 | 46 | 100% | 711.84 seconds |

Combined regression duration: 1113.98 seconds.

### Interpretation

All planned Selenium regression tests passed in both
browsers. This provides evidence of compatibility for
the tested application workflows.

## 5. Defect and Retesting Summary

| Defect ID | Description | Status |
|---|---|---|
| E2E-DEF-01 | Desktop navigation assumption in responsive test | Resolved |
| E2E-DEF-02 | Incorrect generic heading assumption | Resolved |

Both findings were related to Selenium test scripts.
The corrected responsive test passed subsequent executions.

## 6. Requirements Coverage

The SRS contains functional requirements FR-01 to FR-28
and non-functional requirements NFR-01 to NFR-10.

Executed test cases are mapped to relevant requirements
in the QA test-case documentation.

A final numerical requirements coverage percentage
requires a complete audit of the RTM against executed
test cases. It is not claimed as measured in this report.

## 7. Known Limitations

- Frontend code coverage has not been measured.
- Formal performance benchmarks remain pending.
- Physical mobile device testing has not been performed.
- Product category and soft-deactivation requirements
  require further verification.
- Stock movement actor tracking remains unverified.
- Some SRS requirements have only partial test coverage.

## 8. Recommendations

1. Increase branch coverage through additional tests.
2. Complete the requirements-to-test traceability audit.
3. Perform performance testing under the SRS conditions.
4. Verify remaining functional requirements.
5. Continue reviewing unresolved quality risks.

## 9. References

- docs/qa/final-backend-verification-report.md
- docs/qa/selenium-test-plan.md
- docs/qa/selenium-test-cases.md
- docs/qa/selenium-test-execution-report.md
- Backend JaCoCo report
- Selenium Chrome and Firefox HTML reports

## 10. Conclusion

The recorded testing results demonstrate a 100% pass rate
across 341 test executions.

Backend code coverage is strong for instructions and lines,
while branch coverage provides an opportunity for improvement.

Further requirements traceability and performance verification
are recommended before final project acceptance.
