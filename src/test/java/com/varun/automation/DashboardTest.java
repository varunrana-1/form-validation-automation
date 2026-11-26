package com.varun.automation;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DashboardTest extends BaseTest {

    private void openDashboard() {

        String filePath = System.getProperty("user.dir")
                + "/src/main/resources/index.html";

        driver.get("file:///" + filePath.replace("\\", "/"));

        pauseForDemo(2000);
    }

    private void pauseForDemo(long milliseconds) {

        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void openFormAndVerify(String linkText, String expectedPage) {

        driver.findElement(By.linkText(linkText)).click();

        // Form ko screen par clearly dekhne ke liye pause
        pauseForDemo(4000);

        Assert.assertTrue(
                driver.getCurrentUrl().contains(expectedPage),
                "Expected page was not opened: " + expectedPage
        );

        System.out.println(expectedPage + " opened successfully!");
    }

    @Test
    public void testDashboardTitle() {

        openDashboard();

        Assert.assertEquals(
                driver.getTitle(),
                "Form Validation Automation"
        );

        System.out.println("Dashboard Title Test Passed!");
    }

    @Test
    public void testBankLoanLink() {

        openDashboard();

        openFormAndVerify(
                "Open Loan Form",
                "bank-loan.html"
        );
    }

    @Test
    public void testUniversityAdmissionLink() {

        openDashboard();

        openFormAndVerify(
                "Open Admission Form",
                "university-admission.html"
        );
    }

    @Test
    public void testVisaApplicationLink() {

        openDashboard();

        openFormAndVerify(
                "Open Visa Form",
                "visa-application.html"
        );
    }

    @Test
    public void testPassportApplicationLink() {

        openDashboard();

        openFormAndVerify(
                "Open Passport Form",
                "passport-application.html"
        );
    }

    @Test
    public void testStudentRegistrationLink() {

        openDashboard();

        openFormAndVerify(
                "Open Registration Form",
                "registration.html"
        );
    }
}
