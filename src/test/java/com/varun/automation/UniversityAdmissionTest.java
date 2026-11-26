
package com.varun.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class UniversityAdmissionTest extends BaseTest {

    private void openAdmissionForm() {

        String filePath = System.getProperty("user.dir")
                + "/src/main/resources/university-admission.html";

        driver.get("file:///" + filePath.replace("\\", "/"));

        // Clear previous test data before each test
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.removeItem('admissionEmails');"
        );
    }

    private void enterValidData() {

        driver.findElement(By.id("studentName"))
                .sendKeys("Varun Rana");

        driver.findElement(By.id("email"))
                .sendKeys("varun.rana@example.com");

        driver.findElement(By.id("phone"))
                .sendKeys("9876543210");

        driver.findElement(By.id("dob"))
                .sendKeys("2005-06-15");

        driver.findElement(By.id("marks"))
                .sendKeys("85");

        new Select(driver.findElement(By.id("course")))
                .selectByValue("B.Tech CSE");

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("verified");

        driver.findElement(By.id("emailVerified")).click();

        driver.findElement(By.id("otpVerified")).click();
    }

    private void submitForm() {

        driver.findElement(By.cssSelector(
                "#admissionForm button[type='submit']"
        )).click();
    }

    private String getResult() {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(5)
        );

        wait.until(d ->
                !d.findElement(By.id("result"))
                        .getText().isEmpty()
        );

        return driver.findElement(By.id("result")).getText();
    }

    @Test
    public void testEmptyAdmissionForm() {

        openAdmissionForm();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid student name."
        );
    }

    @Test
    public void testInvalidEmail() {

        openAdmissionForm();
        enterValidData();

        driver.findElement(By.id("email")).clear();

        driver.findElement(By.id("email"))
                .sendKeys("invalid-email");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid email address."
        );
    }

    @Test
    public void testInvalidMobileNumber() {

        openAdmissionForm();
        enterValidData();

        driver.findElement(By.id("phone")).clear();

        driver.findElement(By.id("phone"))
                .sendKeys("12345");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid mobile number."
        );
    }

    @Test
    public void testInvalidMarks() {

        openAdmissionForm();
        enterValidData();

        driver.findElement(By.id("marks")).clear();

        driver.findElement(By.id("marks"))
                .sendKeys("120");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter valid 12th percentage."
        );
    }

    @Test
    public void testMinimumMarksEligibility() {

        openAdmissionForm();
        enterValidData();

        driver.findElement(By.id("marks")).clear();

        driver.findElement(By.id("marks"))
                .sendKeys("40");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Minimum 50% marks required."
        );
    }

    @Test
    public void testCourseSelectionRequired() {

        openAdmissionForm();
        enterValidData();

        new Select(driver.findElement(By.id("course")))
                .selectByValue("");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Please select a course."
        );
    }

    @Test
    public void testDocumentVerificationRequired() {

        openAdmissionForm();
        enterValidData();

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Document verification pending."
        );
    }

    @Test
    public void testEmailVerificationRequired() {

        openAdmissionForm();
        enterValidData();

        driver.findElement(By.id("emailVerified")).click();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Email verification required."
        );
    }

    @Test
    public void testOTPVerificationRequired() {

        openAdmissionForm();
        enterValidData();

        driver.findElement(By.id("otpVerified")).click();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Mobile OTP verification required."
        );
    }

    @Test
    public void testDuplicateAdmissionApplication() {

        openAdmissionForm();
        enterValidData();

        // First submission should succeed
        submitForm();

        Assert.assertEquals(
                getResult(),
                "SUCCESS: Admission application submitted successfully! (Demo)"
        );

        // Second submission with same email should fail
        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Duplicate admission application."
        );
    }

    @Test
    public void testSuccessfulAdmissionApplication() {

        openAdmissionForm();
        enterValidData();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "SUCCESS: Admission application submitted successfully! (Demo)"
        );
    }
}
