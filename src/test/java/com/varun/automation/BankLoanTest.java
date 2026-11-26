
package com.varun.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class BankLoanTest extends BaseTest {

    private void openLoanForm() {
        String filePath = System.getProperty("user.dir")
                + "/src/main/resources/bank-loan.html";

        driver.get("file:///" + filePath.replace("\\", "/"));
    }

    private void enterValidData() {
        driver.findElement(By.id("applicantName"))
                .sendKeys("Varun Rana");

        driver.findElement(By.id("pan"))
                .sendKeys("ABCDE1234F");

        driver.findElement(By.id("phone"))
                .sendKeys("9876543210");

        driver.findElement(By.id("income"))
                .sendKeys("50000");

        driver.findElement(By.id("loanAmount"))
                .sendKeys("1000000");

        new Select(driver.findElement(By.id("identityStatus")))
                .selectByValue("verified");

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("verified");

        driver.findElement(By.id("otpVerified")).click();
    }

    private void submitForm() {
        driver.findElement(By.cssSelector(
                "#loanForm button[type='submit']")).click();
    }

    private String getResult() {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(5));

        wait.until(d ->
                !d.findElement(By.id("result"))
                        .getText().isEmpty());

        return driver.findElement(By.id("result")).getText();
    }

    @Test
    public void testEmptyForm() {
        openLoanForm();
        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid applicant name.");
    }

    @Test
    public void testInvalidPAN() {
        openLoanForm();
        enterValidData();

        driver.findElement(By.id("pan")).clear();
        driver.findElement(By.id("pan")).sendKeys("INVALID123");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid PAN format.");
    }

    @Test
    public void testInvalidMobileNumber() {
        openLoanForm();
        enterValidData();

        driver.findElement(By.id("phone")).clear();
        driver.findElement(By.id("phone")).sendKeys("12345");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid mobile number.");
    }

    @Test
    public void testIdentityVerificationRequired() {
        openLoanForm();
        enterValidData();

        new Select(driver.findElement(By.id("identityStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Identity verification pending.");
    }

    @Test
    public void testDocumentVerificationRequired() {
        openLoanForm();
        enterValidData();

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Income document not verified.");
    }

    @Test
    public void testOTPRequired() {
        openLoanForm();
        enterValidData();

        driver.findElement(By.id("otpVerified")).click();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Mobile OTP verification required.");
    }

    @Test
    public void testSQLInjectionInput() {
        openLoanForm();
        enterValidData();

        driver.findElement(By.id("applicantName")).clear();
        driver.findElement(By.id("applicantName"))
                .sendKeys("' OR '1'='1");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid applicant name.");
    }

    @Test
    public void testXSSInput() {
        openLoanForm();

        driver.findElement(By.id("applicantName"))
                .sendKeys("<script>alert('XSS')</script>");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid applicant name.");

        Assert.assertFalse(
                driver.getPageSource().contains("<script>alert('XSS')</script>"));
    }

    @Test
    public void testSuccessfulLoanApplication() {
        openLoanForm();
        enterValidData();
        submitForm();

        Assert.assertEquals(
                getResult(),
                "SUCCESS: Loan application submitted successfully! (Demo)");
    }
}

