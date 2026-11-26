
package com.varun.automation.external;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.net.URI;
import java.util.List;

public class ExternalValidationTest {

    private WebDriver driver;

    @BeforeMethod
    public void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);

        System.out.println("Chrome browser launched successfully.");
    }

    @Test
    public void validateExternalForm() {

        // Get website URL from VM options
        String url = System.getProperty("targetUrl");

        Assert.assertNotNull(
                url,
                "Target URL is missing. Set targetUrl in VM options."
        );

        // Validate URL format
        URI uri;

        try {
            uri = URI.create(url);

        } catch (IllegalArgumentException e) {
            Assert.fail("Invalid website URL: " + url);
            return;
        }

        Assert.assertEquals(
                uri.getScheme(),
                "https",
                "Only HTTPS websites are allowed."
        );

        Assert.assertNotNull(
                uri.getHost(),
                "Website hostname is missing."
        );

        // Open external website
        System.out.println("\nOpening website: " + url);

        driver.get(url);

        // Initialize scanner
        ExternalFormScanner scanner =
                new ExternalFormScanner(driver);

        // Detect visible form fields
        List<WebElement> fields = scanner.scanFields();

        System.out.println("\nExternal form scanning started.");

        // Ensure that fields are detected
        Assert.assertFalse(
                fields.isEmpty(),
                "No visible form fields detected."
        );

        // Generate validation report
        int failedFields = scanner.validateFields(fields);

        // Final test result
        Assert.assertEquals(
                failedFields,
                0,
                "Some HTML validation constraints are inconsistent."
        );

        System.out.println("\nExternal Form Validation Completed Successfully.");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        try {

            System.out.println(
                    "\nBrowser will remain open for 3 seconds..."
            );

            Thread.sleep(3000);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } finally {

            if (driver != null) {

                driver.quit();

                System.out.println(
                        "Browser closed successfully."
                );
            }
        }
    }
}
