package com.example.loan.business;
import java.math.BigDecimal;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Loan eligibility business rules")
class LoanEligibilityServiceTest {
 private LoanEligibilityService service;
 private LoanApplicant applicant;
 @BeforeEach void setUp() {
  service = new LoanEligibilityService();
  applicant = make(30,780,"50000","10000",3,"1000000");
 }
 @AfterEach void tearDown() { service = null; applicant = null; }
 private LoanApplicant make(int age,int score,String income,String debt,int years,String loan) {
  return new LoanApplicant("Test Applicant",age,score,new BigDecimal(income),new BigDecimal(debt),years,new BigDecimal(loan));
 }
 @Test @Tag("smoke") @DisplayName("Eligible applicant passes all six rules")
 void eligibleApplicant() {
  EligibilityDecision d=service.evaluate(applicant);
  assertAll(() -> assertTrue(d.eligible()), () -> assertEquals(CreditBand.EXCELLENT,d.creditBand()),
    () -> assertEquals("Applicant satisfies all loan rules",d.reason()));
 }
 @Test @Tag("regression") @DisplayName("Age below minimum is rejected")
 void ageTooLow(){assertFalse(service.evaluate(make(20,780,"50000","10000",3,"100000")).eligible());}
 @Test @Tag("regression") @DisplayName("Age above maximum is rejected")
 void ageTooHigh(){assertEquals("Age must be between 21 and 60",service.evaluate(make(61,780,"50000","10000",3,"100000")).reason());}
 @ParameterizedTest @CsvSource({"21","60"}) @Tag("smoke") void ageBoundariesPass(int age){assertTrue(service.evaluate(make(age,780,"50000","10000",1,"100000")).eligible());}
 @Test @Tag("regression") @DisplayName("Poor credit score is rejected")
 void poorCredit(){assertFalse(service.evaluate(make(30,649,"50000","10000",3,"100000")).eligible());}
 @ParameterizedTest @CsvSource({"650","749"}) @Tag("smoke")
 @DisplayName("Good credit score is accepted")
 void goodCreditIsEligible(int score){assertTrue(service.evaluate(make(30,score,"50000","10000",3,"100000")).eligible());}
 @ParameterizedTest @CsvSource({"300,POOR","649,POOR","650,GOOD","749,GOOD","750,EXCELLENT","900,EXCELLENT"})
 @Tag("regression") void creditScoreBands(int score,CreditBand expected){assertEquals(expected,service.creditBand(score));}
 @ParameterizedTest @ValueSource(ints={299,901,1000}) @Tag("regression")
 void invalidCreditScores(int score){assertThrows(IllegalArgumentException.class,()->service.creditBand(score));}
 @Test @Tag("regression") void incomeBelowMinimum(){assertEquals("Monthly income is below 25000",service.evaluate(make(30,780,"24999","0",3,"100000")).reason());}
 @Test @Tag("smoke") void incomeAtMinimum(){assertTrue(service.evaluate(make(30,780,"25000","10000",1,"100000")).eligible());}
 @Test @Tag("regression") void dtiAboveFortyPercent(){assertEquals("Debt-to-income ratio exceeds 40%",service.evaluate(make(30,780,"50000","20001",3,"100000")).reason());}
 @Test @Tag("smoke") void dtiAtFortyPercent(){assertTrue(service.evaluate(make(30,780,"50000","20000",3,"100000")).eligible());}
 @Test @Tag("smoke") @DisplayName("Zero debt is accepted")
 void zeroDebt(){assertTrue(service.evaluate(make(30,780,"50000","0",3,"100000")).eligible());}
 @Test @Tag("regression") void noEmploymentHistory(){assertEquals("Employment history must be at least one year",service.evaluate(make(30,780,"50000","10000",0,"100000")).reason());}
 @Test @Tag("smoke") void oneYearEmployment(){assertTrue(service.evaluate(make(30,780,"50000","10000",1,"100000")).eligible());}
 @Test @Tag("regression") void loanAboveLimit(){assertEquals("Requested loan exceeds affordability limit",service.evaluate(make(30,780,"50000","10000",3,"3000001")).reason());}
 @Test @Tag("smoke") void loanAtLimit(){assertTrue(service.evaluate(make(30,780,"50000","10000",3,"3000000")).eligible());}
 @Test @Tag("regression") void nullApplicant(){assertThrows(IllegalArgumentException.class,()->service.evaluate(null));}
 @Test @Tag("regression") void blankName(){
  LoanApplicant bad=new LoanApplicant(" ",30,780,new BigDecimal("50000"),new BigDecimal("10000"),3,new BigDecimal("100000"));
  assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
 }
 @Test @Tag("regression") @DisplayName("Null applicant name is rejected")
 void nullName(){
  LoanApplicant bad=new LoanApplicant(null,30,780,new BigDecimal("50000"),new BigDecimal("10000"),3,new BigDecimal("100000"));
  IllegalArgumentException error=assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
  assertEquals("Applicant name is required",error.getMessage());
 }
 @ParameterizedTest @ValueSource(ints={0,-1}) @Tag("regression")
 @DisplayName("Non-positive age is rejected")
 void nonPositiveAge(int age){
  IllegalArgumentException error=assertThrows(IllegalArgumentException.class,
    ()->service.evaluate(make(age,780,"50000","10000",3,"100000")));
  assertEquals("Age must be positive",error.getMessage());
 }
 @Test @Tag("regression") void zeroIncome(){
  LoanApplicant bad=new LoanApplicant("A",30,780,BigDecimal.ZERO,new BigDecimal("10000"),3,new BigDecimal("100000"));
  assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
 }
 @Test @Tag("regression") @DisplayName("Null monthly income is rejected")
 void nullIncome(){
  LoanApplicant bad=new LoanApplicant("A",30,780,null,new BigDecimal("10000"),3,new BigDecimal("100000"));
  IllegalArgumentException error=assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
  assertEquals("Monthly income must be positive",error.getMessage());
 }
 @Test @Tag("regression") void negativeDebt(){
  LoanApplicant bad=new LoanApplicant("A",30,780,new BigDecimal("50000"),new BigDecimal("-1"),3,new BigDecimal("100000"));
  assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
 }
 @Test @Tag("regression") @DisplayName("Null monthly debt is rejected")
 void nullDebt(){
  LoanApplicant bad=new LoanApplicant("A",30,780,new BigDecimal("50000"),null,3,new BigDecimal("100000"));
  IllegalArgumentException error=assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
  assertEquals("Monthly debt cannot be negative",error.getMessage());
 }
 @Test @Tag("regression") void negativeEmployment(){assertThrows(IllegalArgumentException.class,()->service.evaluate(make(30,780,"50000","10000",-1,"100000")));}
 @Test @Tag("regression") void zeroLoan(){assertThrows(IllegalArgumentException.class,()->service.evaluate(make(30,780,"50000","10000",3,"0")));}
 @Test @Tag("regression") @DisplayName("Null requested loan is rejected")
 void nullLoan(){
  LoanApplicant bad=new LoanApplicant("A",30,780,new BigDecimal("50000"),new BigDecimal("10000"),3,null);
  IllegalArgumentException error=assertThrows(IllegalArgumentException.class,()->service.evaluate(bad));
  assertEquals("Requested loan must be positive",error.getMessage());
 }
 @Test @Tag("smoke") @DisplayName("Main prints the eligible applicant result")
 void mainPrintsEligibleApplicantResult(){
  ByteArrayOutputStream output=new ByteArrayOutputStream();
  PrintStream originalOut=System.out;
  try(PrintStream capturedOut=new PrintStream(output,true,StandardCharsets.UTF_8)){
   System.setOut(capturedOut);
   Main.main(new String[0]);
  }finally{
   System.setOut(originalOut);
  }
  String separator=System.lineSeparator();
  assertEquals(String.join(separator,"Loan Eligibility Result","-----------------------",
    "Applicant: Anita","Credit Band: EXCELLENT","Eligible: true",
    "Reason: Applicant satisfies all loan rules")+separator,
    output.toString(StandardCharsets.UTF_8));
 }
 @Test @Disabled("Policy owner has not confirmed the minimum age policy for applicants under 18.")
 @DisplayName("Disabled policy placeholder for minor applicants")
 void minorApplicantPolicyPending(){assertFalse(service.evaluate(make(17,780,"50000","10000",3,"100000")).eligible());}
}
