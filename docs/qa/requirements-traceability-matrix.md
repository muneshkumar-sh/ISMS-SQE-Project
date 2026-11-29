# ISMS - Requirements Traceability Matrix (RTM)

## 1. Purpose

This document maps the functional and non-functional requirements
of the Inventory and Stock Management System (ISMS) to their
corresponding test cases.

## 2. Functional Requirements Traceability

| Requirement | Related Test Cases | Coverage Status |
|---|---|---|
| FR-01 | E2E-01, E2E-02, E2E-03 | Covered |
| FR-02 | E2E-05, AUTH-01, AUTH-02, AUTH-03, E2E-09, E2E-24 | Covered |
| FR-03 | E2E-04 | Covered |
| FR-04 | USR-01, USR-03, USR-04 | Covered |
| FR-05 | USR-01, USR-02 | Covered |
| FR-06 | PRD-01 | Covered |
| FR-07 | PRD-02 | Covered |
| FR-08 | PRD-03 | Covered |
| FR-09 | No direct test mapped | Not verified |
| FR-10 | PRD-04, PRD-05 | Covered |
| FR-11 | STK-01 | Covered |
| FR-12 | STK-02 | Covered |
| FR-13 | STK-04 | Partially covered |
| FR-14 | STK-03 | Covered |
| FR-15 | STK-05 | Partially covered |
| FR-16 | No direct test mapped | Not verified |
| FR-17 | E2E-20 | Covered |
| FR-18 | E2E-20 | Covered |
| FR-19 | E2E-21 | Covered |
| FR-20 | No direct test mapped | Not verified |
| FR-21 | E2E-22 | Partially covered |
| FR-22 | STK-06, E2E-26 | Partially covered |
| FR-23 | E2E-25, E2E-26 | Covered |
| FR-24 | E2E-27, E2E-28 | Covered |
| FR-25 | No direct test mapped | Not verified |
| FR-26 | AUTH-03, AUTH-04, E2E-23 | Covered |
| FR-27 | No direct test mapped | Not verified |
| FR-28 | No direct test mapped | Not verified |

Note: Requirement descriptions must be checked against the
original SRS. Coverage status reflects the reviewed test evidence,
not complete proof of requirement compliance.

## 3. Non-Functional Requirements Traceability

The original SRS contains NFR-01 to NFR-10.

| Requirement | Available Evidence | Status |
|---|---|---|
| NFR-01 | No direct mapping established | Pending verification |
| NFR-02 | No direct mapping established | Pending verification |
| NFR-03 | No direct mapping established | Pending verification |
| NFR-04 | No direct mapping established | Pending verification |
| NFR-05 | No direct mapping established | Pending verification |
| NFR-06 | No direct mapping established | Pending verification |
| NFR-07 | No direct mapping established | Pending verification |
| NFR-08 | No direct mapping established | Pending verification |
| NFR-09 | No direct mapping established | Pending verification |
| NFR-10 | No direct mapping established | Pending verification |

Additional available evidence:

- Responsive UI: E2E-29 passed.
- Cross-browser testing: 46/46 passed in Chrome and Firefox.
- Backend code coverage: recorded in the quality metrics report.
- Authentication and session tests: passed.
- Performance benchmarks and physical mobile testing remain pending.

## 4. Traceability Summary

| Category | Total | Directly Covered | Partially Covered | Not Verified |
|---|---:|---:|---:|---:|
| Functional Requirements | 28 | 18 | 4 | 6 |
| Non-Functional Requirements | 10 | Not established | Not established | 10 |

## 5. Identified Gaps

The following areas require additional verification:

1. FR-09, FR-16, FR-20, FR-25, FR-27 and FR-28.
2. Stock adjustment using the exact SRS target-count behavior.
3. Stock movement actor tracking.
4. Complete receipt and printing behavior.
5. Product category and soft-deactivation requirements.
6. All ten NFR mappings against the original SRS.
7. Performance testing and physical mobile testing.

## 6. Conclusion

The RTM provides traceability between the reviewed functional
requirements and the available Selenium test cases.

The matrix identifies requirements that are covered, partially
covered or still require verification.

Further verification is required before claiming complete
requirements coverage or full SRS compliance.

