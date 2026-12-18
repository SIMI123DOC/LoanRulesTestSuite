package com.example.loan.business;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LoanEligibilityService {
 private static final BigDecimal MIN_INCOME = new BigDecimal("25000");
 private static final BigDecimal MAX_DTI = new BigDecimal("0.40");
 private static final BigDecimal MAX_LOAN_MULTIPLIER = new BigDecimal("60");

 public EligibilityDecision evaluate(LoanApplicant a) {
  validate(a);
  CreditBand band = creditBand(a.creditScore());
  if (a.age() < 21 || a.age() > 60) return new EligibilityDecision(false, band, "Age must be between 21 and 60");
  if (band == CreditBand.POOR) return new EligibilityDecision(false, band, "Credit score is below 650");
  if (a.monthlyIncome().compareTo(MIN_INCOME) < 0) return new EligibilityDecision(false, band, "Monthly income is below 25000");
  BigDecimal dti = a.monthlyDebt().divide(a.monthlyIncome(), 6, RoundingMode.HALF_UP);
  if (dti.compareTo(MAX_DTI) > 0) return new EligibilityDecision(false, band, "Debt-to-income ratio exceeds 40%");
  if (a.employmentYears() < 1) return new EligibilityDecision(false, band, "Employment history must be at least one year");
  if (a.requestedLoan().compareTo(a.monthlyIncome().multiply(MAX_LOAN_MULTIPLIER)) > 0)
   return new EligibilityDecision(false, band, "Requested loan exceeds affordability limit");
  return new EligibilityDecision(true, band, "Applicant satisfies all loan rules");
 }
 public CreditBand creditBand(int score) {
  if (score < 300 || score > 900) throw new IllegalArgumentException("Credit score must be between 300 and 900");
  if (score >= 750) return CreditBand.EXCELLENT;
  if (score >= 650) return CreditBand.GOOD;
  return CreditBand.POOR;
 }
 private void validate(LoanApplicant a) {
  if (a == null) throw new IllegalArgumentException("Applicant is required");
  if (a.name() == null || a.name().isBlank()) throw new IllegalArgumentException("Applicant name is required");
  if (a.age() <= 0) throw new IllegalArgumentException("Age must be positive");
  if (a.monthlyIncome() == null || a.monthlyIncome().signum() <= 0) throw new IllegalArgumentException("Monthly income must be positive");
  if (a.monthlyDebt() == null || a.monthlyDebt().signum() < 0) throw new IllegalArgumentException("Monthly debt cannot be negative");
  if (a.employmentYears() < 0) throw new IllegalArgumentException("Employment years cannot be negative");
  if (a.requestedLoan() == null || a.requestedLoan().signum() <= 0) throw new IllegalArgumentException("Requested loan must be positive");
 }
}
