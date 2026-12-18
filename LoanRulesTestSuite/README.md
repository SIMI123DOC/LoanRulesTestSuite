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
| Age | 30 | 20, 61 | 21 and 60 accepted; 0 and -1 rejected |
| Credit score | GOOD (650, 749) and EXCELLENT bands | POOR (649) | 300, 649, 650, 749, 750, 900; 299/901/1000 invalid |
| Income | 50,000 | 24,999 | 25,000 accepted; zero and null rejected |
| DTI | 20% and 0% debt | Above 40% | Exactly 40% accepted; null and negative debt rejected |
| Employment | 3 years | 0 years | Exactly 1 year accepted; negative years rejected |
| Loan amount | Below 60x income | Above 60x income | Exactly 60x accepted; zero and null rejected |

## Test Classes

The test suite is in `src/test/java/com/example/loan/business/LoanEligibilityServiceTest.java`.
`LoanEligibilityServiceTest` exercises all six eligibility rules, credit-score bands, input validation, and the console output from `Main`. It uses JUnit 5 lifecycle hooks, display names, smoke/regression tags, parameterized tests, and grouped/assertion-exception checks. One policy-placeholder test remains intentionally disabled with its explanation.

## JUnit Features
- 40 test invocations, including parameterized tests with `@CsvSource` and `@ValueSource`.
- `@BeforeEach`, `@AfterEach`, `@DisplayName`, `assertAll`, and `assertThrows`.
- `smoke` and `regression` tags.
- One disabled test with a reason.

## Coverage Report

Latest verified result for `com.example.loan.business`:

| Metric | Result |
|---|---:|
| Instruction coverage | 99.08% (324/327) |
| Branch coverage | 100% (44/44) |
| Tests | 40 run, 0 failures, 0 errors, 1 intentionally skipped |

The remaining uncovered instructions belong to the implicit `Main` constructor. The `Main.main` method and all business-rule and validation branches are covered.

Open the generated [JaCoCo HTML report](target/site/jacoco/index.html). It is recreated by `mvn clean verify`.

## Run
```bash
mvn clean test
mvn clean verify
```
JaCoCo is configured to fail the verify build if instruction coverage for `com.example.loan.business` is below 90%.

## What coverage does not prove
Coverage shows which code was executed. It does not prove that requirements are correct, assertions are meaningful, every input combination was tested, or the software has no defects. A test may execute a line without checking the correct result. The results above reflect the latest local `mvn clean verify` run; rerunning the build regenerates the report and may change the result.
