package com.varun.automation;

import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void openGoogle() {

        driver.get("https://www.google.com");

        System.out.println("Google website opened successfully!");

        System.out.println("Page Title: " + driver.getTitle());
    }
}

