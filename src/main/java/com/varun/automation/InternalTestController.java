
package com.varun.automation;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InternalTestController implements HttpHandler {

    private static final AtomicBoolean RUNNING =
            new AtomicBoolean(false);

    private static final Pattern TEST_PATTERN = Pattern.compile(
            "Tests run:\\s*(\\d+),\\s*" +
                    "Failures:\\s*(\\d+),\\s*" +
                    "Errors:\\s*(\\d+),\\s*" +
                    "Skipped:\\s*(\\d+)"
    );

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendResponse(exchange, 405,
                    "{\"success\":false,\"error\":\"POST method required\"}");
            return;
        }

        if (!RUNNING.compareAndSet(false, true)) {
            sendResponse(exchange, 409,
                    "{\"success\":false,\"error\":\"Tests are already running\"}");
            return;
        }

        long startTime = System.currentTimeMillis();

        try {

            // Resolve project directory
            Path projectDirectory = Path.of(
                    System.getProperty("user.dir")
            ).toAbsolutePath().normalize();

            Path wrapper = projectDirectory.resolve("mvnw.cmd");

            if (!Files.isRegularFile(wrapper)) {
                sendResponse(exchange, 500,
                        "{\"success\":false,\"error\":\"Maven Wrapper not found\"}");
                return;
            }

            // Create target directory
            Path targetDirectory =
                    projectDirectory.resolve("target");

            Files.createDirectories(targetDirectory);

            // Maven execution log
            Path logFile =
                    targetDirectory.resolve("internal-tests.log");

            // Start Maven TestNG suite
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "cmd.exe",
                    "/c",
                    "mvnw.cmd",
                    "-B",
                    "test"
            );

            processBuilder.directory(projectDirectory.toFile());
            processBuilder.redirectErrorStream(true);
            processBuilder.redirectOutput(logFile.toFile());

            System.out.println("Starting internal TestNG suite...");

            Process process = processBuilder.start();

            // Wait maximum 10 minutes
            boolean completed = process.waitFor(
                    10, TimeUnit.MINUTES
            );

            if (!completed) {

                process.destroyForcibly();

                sendResponse(exchange, 504,
                        "{\"success\":false,\"error\":\"Test execution timed out\"}");

                return;
            }

            int exitCode = process.exitValue();

            // Read complete log safely
            byte[] logBytes = Files.readAllBytes(logFile);

            String output = new String(
                    logBytes,
                    StandardCharsets.UTF_8
            );

            // Extract TestNG summary
            int tests = 0;
            int failures = 0;
            int errors = 0;
            int skipped = 0;

            Matcher matcher = TEST_PATTERN.matcher(output);

            while (matcher.find()) {

                tests = Integer.parseInt(matcher.group(1));
                failures = Integer.parseInt(matcher.group(2));
                errors = Integer.parseInt(matcher.group(3));
                skipped = Integer.parseInt(matcher.group(4));

            }

            // Calculate passed tests
            int passed = Math.max(
                    0,
                    tests - failures - errors - skipped
            );

            long duration =
                    (System.currentTimeMillis() - startTime) / 1000;

            boolean success = exitCode == 0 && tests > 0;

            // Build JSON response
            String response = "{"
                    + "\"success\":" + success + ","
                    + "\"tests\":" + tests + ","
                    + "\"passed\":" + passed + ","
                    + "\"failures\":" + failures + ","
                    + "\"errors\":" + errors + ","
                    + "\"skipped\":" + skipped + ","
                    + "\"durationSeconds\":" + duration + ","
                    + "\"output\":\""
                    + escapeJson(lastLines(output, 12000))
                    + "\""
                    + "}";

            // Console summary
            System.out.println("Internal TestNG execution completed.");
            System.out.println("Maven Exit Code: " + exitCode);
            System.out.println("Tests: " + tests);
            System.out.println("Passed: " + passed);
            System.out.println("Failures: " + failures);
            System.out.println("Errors: " + errors);
            System.out.println("Skipped: " + skipped);

            sendResponse(exchange, success ? 200 : 500, response);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            sendResponse(exchange, 500,
                    "{\"success\":false,\"error\":\"Test execution interrupted\"}");

        } catch (Exception e) {

            e.printStackTrace();

            String errorMessage = escapeJson(
                    e.getClass().getSimpleName() + ": "
                            + (e.getMessage() == null
                            ? "Unknown error"
                            : e.getMessage())
            );

            sendResponse(exchange, 500,
                    "{\"success\":false,\"error\":\""
                            + errorMessage + "\"}");

        } finally {

            RUNNING.set(false);

        }
    }

    // Return last characters of Maven output
    private String lastLines(String output, int maxCharacters) {

        if (output.length() <= maxCharacters) {
            return output;
        }

        return output.substring(output.length() - maxCharacters);
    }

    // Escape special characters for JSON
    private String escapeJson(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Send HTTP JSON response
    private void sendResponse(
            HttpExchange exchange,
            int status,
            String response
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control",
                "no-store"
        );

        exchange.sendResponseHeaders(status, data.length);

        exchange.getResponseBody().write(data);

        exchange.close();
    }
}
