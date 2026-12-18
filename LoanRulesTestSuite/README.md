# Set 1 – Loan Rules Test Suite

## Description
Java project that tests a bank's loan eligibility rules using JUnit 5 and JaCoCo.

## Six Business Rules
1. Age must be 21–60 inclusive.
2. Credit score: 300–649 = POOR (reject); 650–749 = GOOD; 750–900 = EXCELLENT.
3. Monthly income must be at least 25,000.
4. Debt-to-income ratio must be 40% or less.
5. Employment history must be at least one year.
6. Requested loan must not exceed 60 times monthly income.

## Test Design Table

| Rule | Positive | Negative | Boundary / Edge |
|---|---|---|---|
| Age | 30 | 20, 61 | 21 and 60 accepted |
| Credit score | 650+ | 649 | 300, 649, 650, 749, 750, 900; 299/901 invalid |
| Income | 50,000 | 24,999 | 25,000 accepted; zero invalid |
| DTI | 20% | Above 40% | Exactly 40% accepted |
| Employment | 3 years | 0 years | Exactly 1 year accepted; negative invalid |
| Loan amount | Below 60x income | Above 60x income | Exactly 60x accepted; zero invalid |

## JUnit Features
- More than 15 tests, including parameterized tests with `@CsvSource` and `@ValueSource`.
- `@BeforeEach`, `@AfterEach`, `@DisplayName`, `assertAll`, and `assertThrows`.
- `smoke` and `regression` tags.
- One disabled test with a reason.

## Run
```bash
mvn clean test
mvn clean verify
```
Open `target/site/jacoco/index.html` for the coverage report. JaCoCo is configured to fail the verify build if instruction coverage for `com.example.loan.business` is below 90%.

## What coverage does not prove
Coverage shows which code was executed. It does not prove that requirements are correct, assertions are meaningful, every input combination was tested, or the software has no defects. A test may execute a line without checking the correct result.

The HTML coverage report is generated when you run Maven locally; no coverage percentage is fabricated in this source package.
