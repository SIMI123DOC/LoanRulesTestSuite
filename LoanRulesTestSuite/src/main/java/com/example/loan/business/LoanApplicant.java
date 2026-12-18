package com.example.loan.business;
import java.math.BigDecimal;
public record LoanApplicant(String name, int age, int creditScore, BigDecimal monthlyIncome,
 BigDecimal monthlyDebt, int employmentYears, BigDecimal requestedLoan) {}
