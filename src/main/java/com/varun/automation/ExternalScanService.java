
package com.varun.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.StaleElementReferenceException;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExternalScanService {

    // Safely read HTML attributes to avoid null errors
    private String safeAttribute(WebElement element, String attribute) {
        String value = element.getAttribute(attribute);
        return value == null ? "" : value;
    }

    public Map<String, Object> scanWebsite(String url) {

        Map<String, Object> report = new LinkedHashMap<>();
        List<Map<String, Object>> fieldsReport = new ArrayList<>();

        WebDriver driver = null;

        try {
            // Validate website URL
            URI uri = URI.create(url);

            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getUserInfo() != null) {

                throw new IllegalArgumentException(
                        "Enter a valid public HTTPS website URL."
                );
            }

            // Launch Chrome browser
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");

            driver = new ChromeDriver(options);

            System.out.println("Opening website: " + url);

            driver.get(url);

            // Find all form fields
            List<WebElement> elements = driver.findElements(
                    By.cssSelector("input, textarea, select")
            );

            int passed = 0;
            int failed = 0;
            int skipped = 0;

            // Inspect each visible field
            for (WebElement element : elements) {

                try {

                    if (!element.isDisplayed()) {
                        continue;
                    }

                    String tag = element.getTagName();
                    String type = safeAttribute(element, "type");

                    if (type.isBlank()) {
                        if (tag.equalsIgnoreCase("textarea")) {
                            type = "textarea";
                        } else if (tag.equalsIgnoreCase("select")) {
                            type = "select";
                        } else {
                            type = "text";
                        }
                    }

                    // Skip sensitive and non-input controls
                    if (type.matches(
                            "(?i)hidden|password|file|submit|reset|button|image"
                    )) {
                        continue;
                    }

                    String issue = "";

                    // Read HTML validation attributes safely
                    String minLength = safeAttribute(element, "minlength");
                    String maxLength = safeAttribute(element, "maxlength");
                    String min = safeAttribute(element, "min");
                    String max = safeAttribute(element, "max");

                    String name = safeAttribute(element, "name");
                    String id = safeAttribute(element, "id");
                    String placeholder = safeAttribute(element, "placeholder");
                    String pattern = safeAttribute(element, "pattern");

                    boolean required =
                            element.getAttribute("required") != null;

                    // Check minimum and maximum length
                    if (!minLength.isBlank()
                            && !maxLength.isBlank()) {

                        int minimum = Integer.parseInt(minLength);
                        int maximum = Integer.parseInt(maxLength);

                        if (minimum > maximum) {
                            issue = "Minlength exceeds maxlength";
                        }
                    }

                    // Check numeric minimum and maximum
                    if (issue.isEmpty()
                            && type.equalsIgnoreCase("number")
                            && !min.isBlank()
                            && !max.isBlank()) {

                        double minimum = Double.parseDouble(min);
                        double maximum = Double.parseDouble(max);

                        if (minimum > maximum) {
                            issue = "Minimum exceeds maximum";
                        }
                    }

                    // Check dropdown options
                    if (issue.isEmpty()
                            && tag.equalsIgnoreCase("select")) {

                        List<WebElement> optionsList =
                                element.findElements(By.tagName("option"));

                        if (optionsList.isEmpty()) {
                            issue = "Dropdown has no options";
                        }
                    }

                    // Create field report
                    Map<String, Object> field = new LinkedHashMap<>();

                    field.put("tag", tag);
                    field.put("type", type);
                    field.put("name", name);
                    field.put("id", id);
                    field.put("placeholder", placeholder);
                    field.put("required", required);

                    field.put("minLength", minLength);
                    field.put("maxLength", maxLength);
                    field.put("min", min);
                    field.put("max", max);
                    field.put("pattern", pattern);

                    field.put(
                            "status",
                            issue.isEmpty() ? "PASS" : "FAIL"
                    );

                    field.put("issue", issue);

                    fieldsReport.add(field);

                    if (issue.isEmpty()) {
                        passed++;
                    } else {
                        failed++;
                    }

                } catch (NumberFormatException e) {

                    failed++;

                    Map<String, Object> field = new LinkedHashMap<>();
                    field.put("status", "FAIL");
                    field.put("issue", "Invalid numeric validation constraint");

                    fieldsReport.add(field);

                } catch (StaleElementReferenceException e) {

                    skipped++;
                }
            }

            // Generate final report
            report.put("success", true);
            report.put("website", driver.getCurrentUrl());
            report.put("title", driver.getTitle());

            report.put("totalFields", fieldsReport.size());
            report.put("passed", passed);
            report.put("failed", failed);
            report.put("skipped", skipped);

            report.put("fields", fieldsReport);

            System.out.println("\nExternal Website Scan Completed.");
            System.out.println("Total Fields: " + fieldsReport.size());
            System.out.println("Passed: " + passed);
            System.out.println("Failed: " + failed);
            System.out.println("Skipped: " + skipped);

        } catch (Exception e) {

            report.put("success", false);
            report.put(
                    "error",
                    e.getMessage() == null
                            ? "Website scanning failed."
                            : e.getMessage()
            );

            System.err.println("External scan error: " + e.getMessage());

        } finally {

            if (driver != null) {

                try {
                    System.out.println(
                            "Browser will close after 3 seconds..."
                    );

                    Thread.sleep(3000);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } finally {

                    driver.quit();

                    System.out.println("Browser closed successfully.");
                }
            }
        }

        return report;
    }
}
