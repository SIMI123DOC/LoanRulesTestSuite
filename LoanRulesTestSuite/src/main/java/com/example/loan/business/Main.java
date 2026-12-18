
package com.example.loan.business;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {

        LoanEligibilityService service = new LoanEligibilityService();

        LoanApplicant applicant = new LoanApplicant(
            "Anita",
            30,
            780,
            new BigDecimal("50000"),
            new BigDecimal("10000"),
            3,
            new BigDecimal("1000000")
        );

        EligibilityDecision result = service.evaluate(applicant);

        System.out.println("Loan Eligibility Result");
        System.out.println("-----------------------");
        System.out.println("Applicant: " + applicant.name());
        System.out.println("Credit Band: " + result.creditBand());
        System.out.println("Eligible: " + result.eligible());
        System.out.println("Reason: " + result.reason());
    }
}
