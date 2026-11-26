
package com.varun.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

public class RegistrationTest {

    WebDriver driver;

    @BeforeClass
    public void setUp() {

        driver = new ChromeDriver();

        driver.manage().window().maximize();

        System.out.println("Registration Chrome Browser Opened!");
    }

    @BeforeMethod
    public void openRegistrationForm() {

        String page = getClass()
                .getClassLoader()
                .getResource("registration.html")
                .toExternalForm();

        driver.get(page);

        System.out.println("Registration Form Loaded!");
    }

    @Test
    public void testEmptyName() {

        driver.findElement(By.id("email"))
                .sendKeys("varun@gmail.com");

        driver.findElement(By.id("password"))
                .sendKeys("Varun@123");

        driver.findElement(By.id("phone"))
                .sendKeys("9876543210");

        driver.findElement(By.xpath("//button")).click();

        String message = driver.findElement(By.id("message"))
                .getText();

        Assert.assertEquals(message, "Name is required");

        System.out.println("Empty Name Test Passed!");
    }

    @Test
    public void testInvalidEmail() {

        driver.findElement(By.id("name")).sendKeys("Varun");
        driver.findElement(By.id("email")).sendKeys("varungmail.com");
        driver.findElement(By.id("password")).sendKeys("Varun@123");
        driver.findElement(By.id("phone")).sendKeys("9876543210");

        driver.findElement(By.xpath("//button")).click();

        String message = driver.findElement(By.id("message"))
                .getText();

        Assert.assertEquals(message, "Enter a valid email");

        System.out.println("Invalid Email Test Passed!");
    }

    @Test
    public void testShortPassword() {

        driver.findElement(By.id("name")).sendKeys("Varun");
        driver.findElement(By.id("email")).sendKeys("varun@gmail.com");
        driver.findElement(By.id("password")).sendKeys("123");
        driver.findElement(By.id("phone")).sendKeys("9876543210");

        driver.findElement(By.xpath("//button")).click();

        String message = driver.findElement(By.id("message"))
                .getText();

        Assert.assertEquals(message,
                "Password must be at least 8 characters");

        System.out.println("Short Password Test Passed!");
    }

    @Test
    public void testInvalidPhone() {

        driver.findElement(By.id("name")).sendKeys("Varun");
        driver.findElement(By.id("email")).sendKeys("varun@gmail.com");
        driver.findElement(By.id("password")).sendKeys("Varun@123");
        driver.findElement(By.id("phone")).sendKeys("12345");

        driver.findElement(By.xpath("//button")).click();

        String message = driver.findElement(By.id("message"))
                .getText();

        Assert.assertEquals(message,
                "Enter a valid 10 digit phone number");

        System.out.println("Invalid Phone Test Passed!");
    }

    @Test
    public void testValidRegistration() {

        driver.findElement(By.id("name")).sendKeys("Varun");
        driver.findElement(By.id("email")).sendKeys("varun@gmail.com");
        driver.findElement(By.id("password")).sendKeys("Varun@123");
        driver.findElement(By.id("phone")).sendKeys("9876543210");

        driver.findElement(By.xpath("//button")).click();

        String message = driver.findElement(By.id("message"))
                .getText();

        Assert.assertEquals(message, "Registration Successful!");

        System.out.println("Valid Registration Test Passed!");
    }

    @AfterMethod
    public void waitAfterTest() {

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterClass
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }

        System.out.println("Registration Tests Completed!");
        System.out.println("Chrome Browser Closed!");
    }
}
