
package com.varun.automation;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ApplicationServer {

    private static final int PORT = 8080;

    public static void main(String[] args) {

        try {
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(PORT), 0
            );

            Path resources = Path.of(
                    System.getProperty("user.dir"),
                    "src", "main", "resources"
            ).toAbsolutePath().normalize();

            // Existing Dashboard and HTML Pages
            server.createContext("/", exchange -> {

                String requestedPath =
                        exchange.getRequestURI().getPath();

                if (requestedPath.equals("/")) {
                    requestedPath = "/index.html";
                }

                Path file = resources.resolve(
                        requestedPath.substring(1)
                ).normalize();

                if (!file.startsWith(resources)
                        || !Files.isRegularFile(file)) {

                    byte[] message =
                            "404 - Page Not Found".getBytes(
                                    StandardCharsets.UTF_8
                            );

                    exchange.sendResponseHeaders(
                            404, message.length
                    );

                    exchange.getResponseBody().write(message);
                    exchange.close();
                    return;
                }

                String contentType;

                if (requestedPath.endsWith(".html")) {
                    contentType = "text/html; charset=UTF-8";
                } else if (requestedPath.endsWith(".css")) {
                    contentType = "text/css; charset=UTF-8";
                } else if (requestedPath.endsWith(".js")) {
                    contentType = "application/javascript; charset=UTF-8";
                } else {
                    contentType = "application/octet-stream";
                }

                byte[] response = Files.readAllBytes(file);

                exchange.getResponseHeaders().set(
                        "Content-Type", contentType
                );

                exchange.getResponseHeaders().set(
                        "X-Content-Type-Options", "nosniff"
                );

                exchange.sendResponseHeaders(
                        200, response.length
                );

                exchange.getResponseBody().write(response);
                exchange.close();
            });

            // External Website Scanner API
            server.createContext(
                    "/api/external-scan",
                    new ExternalScanController()
            );

            // Internal TestNG Automation API
            server.createContext(
                    "/api/internal-tests",
                    new InternalTestController()
            );

            // Start Application Server
            server.start();

            System.out.println("================================");
            System.out.println("APPLICATION SERVER STARTED");

            System.out.println(
                    "Dashboard: http://localhost:" + PORT
            );

            System.out.println(
                    "External Scanner API: /api/external-scan"
            );

            System.out.println(
                    "Internal TestNG API: /api/internal-tests"
            );

            System.out.println("================================");

        } catch (IOException e) {

            System.err.println("Server could not start.");
            e.printStackTrace();
        }
    }
}
