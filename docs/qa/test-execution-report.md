# ISMS – QA Test Execution Report

## 1. Introduction

This document describes the testing activities performed for the Inventory and Stock Management System (ISMS).

The purpose of testing is to verify the functionality, security, validation, and reliability of the backend user management and authentication modules.

## 2. Testing Environment

| Component | Technology |
|---|---|
| Backend | Java Spring Boot |
| Database | MySQL 9.2 |
| Build Tool | Maven |
| Testing Framework | JUnit 5 |
| Mock Testing | Mockito |
| API Testing | Spring MockMvc |
| Code Coverage | JaCoCo 0.8.13 |
| Authentication | Spring Security |
| Session Management | HTTP Sessions |
| IDE | Visual Studio Code |

## 3. Testing Activities

The following testing activities were performed:

- Authentication and login testing
- User creation and retrieval testing
- User update and status management testing
- Password validation testing
- Username uniqueness testing
- Session management and revocation testing
- CSRF protection testing
- Role-based authorization testing
- Account activation and deactivation testing
- Transaction rollback testing
- Concurrent account update testing
- REST API integration testing
- Invalid input and boundary value testing
- Exception handling testing

## 4. Test Execution Results

The complete backend test suite was executed using Maven.

Command:

`./mvnw clean verify`

| Metric | Result |
|---|---:|
| Total tests | 143 |
| Passed | 143 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Pass percentage | 100% |
| Build status | SUCCESS |

## 5. Code Coverage Results

Code coverage was measured using JaCoCo 0.8.13.

| Coverage Metric | Result |
|---|---:|
| Instruction Coverage | 91% |
| Branch Coverage | 74% |
| Line Coverage | 92% |
| Method Coverage | 95% |
| Class Coverage | 95% |

### Package-wise Results

| Package | Instruction Coverage | Branch Coverage |
|---|---:|---:|
| User | 86% | 72% |
| Authentication | 94% | 50% |
| Security | 97% | 92% |
| Backend | 37% | N/A |
| User Exceptions | 100% | N/A |
| User DTOs | 100% | N/A |

## 6. Testing Observations

- All 143 automated tests passed.
- No test failures or execution errors were reported.
- Authentication and authorization functionality was tested.
- Session management and CSRF protection were verified.
- User management validation and business rules were tested.
- JaCoCo reported 91% overall instruction coverage.
- Branch coverage was 74%, indicating some conditional paths remain untested.

## 7. Conclusion

The backend user management and authentication modules successfully passed the executed automated test suite.

The testing results indicate that the implemented functionality is working as expected under the tested scenarios.

Further testing can improve branch coverage and verify additional edge cases.

The generated JaCoCo report is available at:

`backend/target/site/jacoco/index.html`
