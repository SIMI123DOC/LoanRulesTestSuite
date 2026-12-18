package com.example.loan.business;
public record EligibilityDecision(boolean eligible, CreditBand creditBand, String reason) {}
