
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

public class ExternalFormTest {

    private WebDriver driver;

    @BeforeMethod
    public void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
    }

    @Test
    public void scanExternalWebsite() {

        // Read website URL from VM options
        String url = System.getProperty("targetUrl");

        Assert.assertNotNull(
                url,
                "Target URL is missing. Please set targetUrl in VM options."
        );

        // Validate URL
        URI uri = URI.create(url);

        Assert.assertEquals(
                uri.getScheme(),
                "https",
                "Only HTTPS websites are allowed."
        );

        Assert.assertNotNull(
                uri.getHost(),
                "Invalid website URL."
        );

        // Open external website
        driver.get(url);

        System.out.println("\n========== EXTERNAL WEBSITE SCAN ==========");

        System.out.println("Website: " + driver.getCurrentUrl());
        System.out.println("Title: " + driver.getTitle());

        // Initialize scanner
        ExternalFormScanner scanner =
                new ExternalFormScanner(driver);

        // Detect visible fields
        List<WebElement> fields = scanner.scanFields();

        // Print scan report
        scanner.printReport(fields);

        // Verify fields are detected
        Assert.assertTrue(
                fields.size() > 0,
                "No visible form fields found."
        );

        System.out.println("\nExternal Website Scan Completed!");

        System.out.println("===========================================\n");
    }

    @AfterMethod
    public void tearDown() {

        try {

            System.out.println(
                    "Browser will close in 3 seconds..."
            );

            Thread.sleep(3000);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } finally {

            if (driver != null) {
                driver.quit();
                System.out.println("Browser closed successfully.");
            }
        }
    }
}
