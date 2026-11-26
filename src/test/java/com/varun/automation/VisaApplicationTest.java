
package com.varun.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;

public class VisaApplicationTest extends BaseTest {

    // Open Visa Application Form
    private void openVisaForm() {

        String filePath = System.getProperty("user.dir")
                + "/src/main/resources/visa-application.html";

        driver.get("file:///" + filePath.replace("\\", "/"));

        driver.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(2));

        // Reset duplicate application data before every test
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.removeItem('visaApplications');"
        );
    }

    // Set date fields reliably using JavaScript
    private void setDate(String fieldId, String date) {

        ((JavascriptExecutor) driver).executeScript(
                "const field = document.getElementById(arguments[0]);" +
                        "field.value = arguments[1];" +
                        "field.dispatchEvent(new Event('input', {bubbles:true}));" +
                        "field.dispatchEvent(new Event('change', {bubbles:true}));",
                fieldId, date
        );
    }

    // Set checkbox state reliably
    private void setCheckbox(String fieldId, boolean checked) {

        ((JavascriptExecutor) driver).executeScript(
                "const field = document.getElementById(arguments[0]);" +
                        "field.checked = arguments[1];" +
                        "field.dispatchEvent(new Event('input', {bubbles:true}));" +
                        "field.dispatchEvent(new Event('change', {bubbles:true}));",
                fieldId, checked
        );
    }

    // Enter valid application data
    private void enterValidData() {

        LocalDate today = LocalDate.now();

        driver.findElement(By.id("applicantName"))
                .sendKeys("Varun Rana");

        driver.findElement(By.id("email"))
                .sendKeys("varun.rana.visa@example.com");

        driver.findElement(By.id("phone"))
                .sendKeys("9876543210");

        setDate("dob", "2005-06-15");

        new Select(driver.findElement(By.id("nationality")))
                .selectByValue("Indian");

        driver.findElement(By.id("passportNumber"))
                .sendKeys("N1234567");

        setDate("passportExpiry", today.plusDays(365).toString());

        new Select(driver.findElement(By.id("destination")))
                .selectByValue("Australia");

        new Select(driver.findElement(By.id("travelPurpose")))
                .selectByValue("Education");

        setDate("travelDate", today.plusDays(30).toString());

        setDate("returnDate", today.plusDays(40).toString());

        driver.findElement(By.id("funds"))
                .sendKeys("200000");

        new Select(driver.findElement(By.id("identityStatus")))
                .selectByValue("verified");

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("verified");

        new Select(driver.findElement(By.id("biometricStatus")))
                .selectByValue("verified");

        setCheckbox("otpVerified", true);

        setCheckbox("declaration", true);
    }

    // Submit application
    private void submitForm() {

        driver.findElement(By.cssSelector(
                "#visaForm button[type='submit']"
        )).click();
    }

    // Get validation result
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

    // 1. Empty Form Test
    @Test
    public void testEmptyVisaForm() {

        openVisaForm();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Enter a valid applicant name."
        );
    }

    // 2. Invalid Email Test
    @Test
    public void testInvalidEmail() {

        openVisaForm();
        enterValidData();

        WebElement email = driver.findElement(By.id("email"));
        email.clear();
        email.sendKeys("invalid-email");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid email address."
        );
    }

    // 3. Invalid Mobile Number Test
    @Test
    public void testInvalidMobileNumber() {

        openVisaForm();
        enterValidData();

        WebElement phone = driver.findElement(By.id("phone"));
        phone.clear();
        phone.sendKeys("12345");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid mobile number."
        );
    }

    // 4. Invalid Passport Number Test
    @Test
    public void testInvalidPassportNumber() {

        openVisaForm();
        enterValidData();

        WebElement passport =
                driver.findElement(By.id("passportNumber"));

        passport.clear();
        passport.sendKeys("INVALID123");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Invalid passport number format."
        );
    }

    // 5. Expired Passport Test
    @Test
    public void testExpiredPassport() {

        openVisaForm();
        enterValidData();

        setDate(
                "passportExpiry",
                LocalDate.now().minusDays(10).toString()
        );

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Passport must be valid and unexpired."
        );
    }

    // 6. Destination Required Test
    @Test
    public void testDestinationRequired() {

        openVisaForm();
        enterValidData();

        new Select(driver.findElement(By.id("destination")))
                .selectByValue("");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Please select destination country."
        );
    }

    // 7. Travel Purpose Required Test
    @Test
    public void testTravelPurposeRequired() {

        openVisaForm();
        enterValidData();

        new Select(driver.findElement(By.id("travelPurpose")))
                .selectByValue("");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Please select travel purpose."
        );
    }

    // 8. Invalid Travel Date Test
    @Test
    public void testInvalidTravelDate() {

        openVisaForm();
        enterValidData();

        setDate(
                "travelDate",
                LocalDate.now().toString()
        );

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Travel date must be in the future."
        );
    }

    // 9. Invalid Return Date Test
    @Test
    public void testInvalidReturnDate() {

        openVisaForm();
        enterValidData();

        LocalDate travelDate = LocalDate.now().plusDays(30);

        setDate(
                "returnDate",
                travelDate.minusDays(5).toString()
        );

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Return date must be after travel date."
        );
    }

    // 10. Insufficient Funds Test
    @Test
    public void testInsufficientFunds() {

        openVisaForm();
        enterValidData();

        WebElement funds = driver.findElement(By.id("funds"));
        funds.clear();
        funds.sendKeys("10000");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Minimum available funds of INR 50000 required."
        );
    }

    // 11. Identity Verification Test
    @Test
    public void testIdentityVerificationRequired() {

        openVisaForm();
        enterValidData();

        new Select(driver.findElement(By.id("identityStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Identity verification pending."
        );
    }

    // 12. Passport Document Verification Test
    @Test
    public void testPassportDocumentVerificationRequired() {

        openVisaForm();
        enterValidData();

        new Select(driver.findElement(By.id("documentStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Passport document verification pending."
        );
    }

    // 13. Biometric Verification Test
    @Test
    public void testBiometricVerificationRequired() {

        openVisaForm();
        enterValidData();

        new Select(driver.findElement(By.id("biometricStatus")))
                .selectByValue("pending");

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Biometric verification pending."
        );
    }

    // 14. OTP Verification Test
    @Test
    public void testOTPVerificationRequired() {

        openVisaForm();
        enterValidData();

        setCheckbox("otpVerified", false);

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Mobile OTP verification required."
        );
    }

    // 15. Declaration Required Test
    @Test
    public void testDeclarationRequired() {

        openVisaForm();
        enterValidData();

        setCheckbox("declaration", false);

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Applicant declaration is required."
        );
    }

    // 16. Duplicate Visa Application Test
    @Test
    public void testDuplicateVisaApplication() {

        openVisaForm();
        enterValidData();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "SUCCESS: Visa application submitted successfully! (Demo)"
        );

        submitForm();

        Assert.assertEquals(
                getResult(),
                "Error: Duplicate visa application."
        );
    }

    // 17. Successful Visa Application Test
    @Test
    public void testSuccessfulVisaApplication() {

        openVisaForm();
        enterValidData();

        submitForm();

        Assert.assertEquals(
                getResult(),
                "SUCCESS: Visa application submitted successfully! (Demo)"
        );
    }
}
