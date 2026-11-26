package com.varun.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;

public class PassportApplicationTest extends BaseTest {

    private void openPassportForm() {

        String filePath = System.getProperty("user.dir")
                + "/src/main/resources/passport-application.html";

        driver.get("file:///" + filePath.replace("\\", "/"));
    }

    private void enterValidData() {

        driver.findElement(By.id("applicantName"))
                .sendKeys("Varun Rana");

        driver.findElement(By.id("email"))
                .sendKeys("varun.passport@example.com");

        driver.findElement(By.id("phone"))
                .sendKeys("9876543210");

        driver.findElement(By.id("dob"))
                .sendKeys("2005-06-15");

        new Select(driver.findElement(By.id("gender")))
                .selectByValue("Male");

        new Select(driver.findElement(By.id("nationality")))
                .selectByValue("Indian");

        driver.findElement(By.id("aadhaar"))
                .sendKeys("123456789012");

        driver.findElement(By.id("pan"))
                .sendKeys("ABCDE1234F");

        driver.findElement(By.id("address"))
                .sendKeys("House Number 123 Main Street");

        driver.findElement(By.id("city"))
                .sendKeys("Amritsar");

        driver.findElement(By.id("state"))
                .sendKeys("Punjab");

        driver.findElement(By.id("pincode"))
                .sendKeys("143001");

        new Select(driver.findElement(By.id("passportType")))
                .selectByValue("Normal");

        new Select(driver.findElement(By.id("identityStatus")))
                .selectByValue("verified");

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("verified");

        new Select(driver.findElement(By.id("biometricStatus")))
                .selectByValue("verified");

        driver.findElement(By.id("otpVerified")).click();

        driver.findElement(By.id("declaration")).click();
    }

    private void submitForm() {

        driver.findElement(By.cssSelector(
                "#passportForm button[type='submit']"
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
    public void testEmptyPassportForm() {

        openPassportForm();
        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid applicant name."
        );
    }

    @Test
    public void testInvalidEmail() {

        openPassportForm();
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

        openPassportForm();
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
    public void testInvalidDateOfBirth() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("dob")).clear();
        driver.findElement(By.id("dob"))
                .sendKeys(LocalDate.now().plusDays(1).toString());

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid date of birth."
        );
    }

    @Test
    public void testGenderRequired() {

        openPassportForm();
        enterValidData();

        new Select(driver.findElement(By.id("gender")))
                .selectByValue("");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Please select gender."
        );
    }

    @Test
    public void testNationalityRequired() {

        openPassportForm();
        enterValidData();

        new Select(driver.findElement(By.id("nationality")))
                .selectByValue("");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Indian nationality is required for this demo."
        );
    }

    @Test
    public void testInvalidAadhaarNumber() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("aadhaar")).clear();
        driver.findElement(By.id("aadhaar"))
                .sendKeys("12345");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid Aadhaar number format."
        );
    }

    @Test
    public void testInvalidPANNumber() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("pan")).clear();
        driver.findElement(By.id("pan"))
                .sendKeys("INVALID123");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid PAN number format."
        );
    }

    @Test
    public void testInvalidAddress() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("address")).clear();
        driver.findElement(By.id("address"))
                .sendKeys("Short");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a complete residential address."
        );
    }

    @Test
    public void testInvalidCity() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("city")).clear();
        driver.findElement(By.id("city"))
                .sendKeys("12345");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid city."
        );
    }

    @Test
    public void testInvalidPINCode() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("pincode")).clear();
        driver.findElement(By.id("pincode"))
                .sendKeys("123");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid PIN code."
        );
    }

    @Test
    public void testPassportTypeRequired() {

        openPassportForm();
        enterValidData();

        new Select(driver.findElement(By.id("passportType")))
                .selectByValue("");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Please select passport type."
        );
    }

    @Test
    public void testIdentityVerificationRequired() {

        openPassportForm();
        enterValidData();

        new Select(driver.findElement(By.id("identityStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Identity verification pending."
        );
    }

    @Test
    public void testAddressDocumentVerificationRequired() {

        openPassportForm();
        enterValidData();

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Address document verification pending."
        );
    }

    @Test
    public void testBiometricVerificationRequired() {

        openPassportForm();
        enterValidData();

        new Select(driver.findElement(By.id("biometricStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Biometric verification pending."
        );
    }

    @Test
    public void testOTPVerificationRequired() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("otpVerified")).click();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Mobile OTP verification required."
        );
    }

    @Test
    public void testDeclarationRequired() {

        openPassportForm();
        enterValidData();

        driver.findElement(By.id("declaration")).click();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Applicant declaration is required."
        );
    }

    @Test
    public void testSuccessfulPassportApplication() {

        openPassportForm();
        enterValidData();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "SUCCESS: Passport application submitted successfully! (Demo)"
        );
    }
}