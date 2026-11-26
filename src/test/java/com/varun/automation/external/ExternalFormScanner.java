
package com.varun.automation.external;

import org.openqa.selenium.*;
import java.util.ArrayList;
import java.util.List;

public class ExternalFormScanner {

    private final WebDriver driver;

    public ExternalFormScanner(WebDriver driver) {
        this.driver = driver;
    }

    // Safely read HTML attributes
    private String safeAttribute(
            WebElement element,
            String attribute
    ) {
        String value = element.getAttribute(attribute);
        return value == null ? "" : value;
    }

    // Detect all visible form fields
    public List<WebElement> scanFields() {

        List<WebElement> fields = new ArrayList<>();

        List<WebElement> elements = driver.findElements(
                By.cssSelector("input, textarea, select")
        );

        for (WebElement element : elements) {

            try {

                if (!element.isDisplayed()) {
                    continue;
                }

                String type = safeAttribute(element, "type");

                // Skip sensitive and action controls
                if (type.matches(
                        "(?i)hidden|password|file|submit|reset|button|image"
                )) {
                    continue;
                }

                fields.add(element);

            } catch (StaleElementReferenceException ignored) {
                // Skip elements that change during scanning
            }
        }

        return fields;
    }

    // Find associated label of a field
    private String getFieldLabel(WebElement field) {

        String id = safeAttribute(field, "id");

        if (!id.isBlank()) {

            List<WebElement> labels = driver.findElements(
                    By.cssSelector("label[for='" + id + "']")
            );

            if (!labels.isEmpty()) {
                return labels.get(0).getText().trim();
            }
        }

        return "";
    }

    // Inspect HTML validation constraints
    public int validateFields(List<WebElement> fields) {

        int passed = 0;
        int failed = 0;
        int skipped = 0;
        int count = 1;

        System.out.println("\n========== VALIDATION REPORT ==========");

        for (WebElement field : fields) {

            try {

                String tag = field.getTagName();

                String type = safeAttribute(field, "type");

                if (type.isBlank()) {

                    if (tag.equalsIgnoreCase("textarea")) {
                        type = "textarea";

                    } else if (tag.equalsIgnoreCase("select")) {
                        type = "select";

                    } else {
                        type = "text";
                    }
                }

                String name = safeAttribute(field, "name");
                String id = safeAttribute(field, "id");

                String placeholder =
                        safeAttribute(field, "placeholder");

                String label = getFieldLabel(field);

                String minLength =
                        safeAttribute(field, "minlength");

                String maxLength =
                        safeAttribute(field, "maxlength");

                String min = safeAttribute(field, "min");
                String max = safeAttribute(field, "max");

                String pattern =
                        safeAttribute(field, "pattern");

                boolean required =
                        field.getAttribute("required") != null;

                boolean valid = true;
                String issue = "";

                // Check minimum and maximum length
                if (!minLength.isBlank()
                        && !maxLength.isBlank()) {

                    int minimum = Integer.parseInt(minLength);
                    int maximum = Integer.parseInt(maxLength);

                    if (minimum > maximum) {
                        valid = false;
                        issue = "Minlength exceeds maxlength";
                    }
                }

                // Check numeric minimum and maximum
                if (valid
                        && type.equalsIgnoreCase("number")
                        && !min.isBlank()
                        && !max.isBlank()) {

                    double minimum = Double.parseDouble(min);
                    double maximum = Double.parseDouble(max);

                    if (minimum > maximum) {
                        valid = false;
                        issue = "Minimum exceeds maximum";
                    }
                }

                // Check dropdown options
                if (valid && tag.equalsIgnoreCase("select")) {

                    List<WebElement> options =
                            field.findElements(By.tagName("option"));

                    if (options.isEmpty()) {
                        valid = false;
                        issue = "Dropdown has no options";
                    }
                }

                System.out.println("\nField " + count++);

                System.out.println("Tag: " + tag);
                System.out.println("Type: " + type);
                System.out.println("Name: " + name);
                System.out.println("ID: " + id);
                System.out.println("Label: " + label);
                System.out.println("Placeholder: " + placeholder);
                System.out.println("Required: " + required);
                System.out.println("Min Length: " + minLength);
                System.out.println("Max Length: " + maxLength);
                System.out.println("Min: " + min);
                System.out.println("Max: " + max);
                System.out.println("Pattern: " + pattern);

                if (valid) {

                    passed++;
                    System.out.println("Status: PASS");

                } else {

                    failed++;
                    System.out.println("Status: FAIL - " + issue);
                }

            } catch (NumberFormatException e) {

                failed++;

                System.out.println(
                        "Status: FAIL - Invalid numeric constraint"
                );

            } catch (StaleElementReferenceException e) {

                skipped++;

                System.out.println(
                        "Status: SKIPPED - Element changed"
                );
            }
        }

        System.out.println("\n========== SUMMARY ==========");

        System.out.println("Total Fields: " + fields.size());
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Skipped: " + skipped);

        System.out.println("=============================");

        return failed;
    }

    // Generate complete external website report
    public void printReport(List<WebElement> fields) {

        System.out.println("\n========== EXTERNAL WEBSITE REPORT ==========");

        System.out.println(
                "Website: " + driver.getCurrentUrl()
        );

        System.out.println(
                "Title: " + driver.getTitle()
        );

        System.out.println(
                "Visible Fields: " + fields.size()
        );

        validateFields(fields);

        System.out.println(
                "\n========== SCAN COMPLETED =========="
        );
    }
}
