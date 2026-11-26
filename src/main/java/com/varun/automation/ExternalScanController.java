
package com.varun.automation;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class ExternalScanController implements HttpHandler {

    private final ExternalScanService scanService =
            new ExternalScanService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendResponse(exchange, 405,
                        "{\"success\":false,\"error\":\"POST method required\"}");
                return;
            }

            if (!"application/x-www-form-urlencoded".equalsIgnoreCase(
                    exchange.getRequestHeaders().getFirst("Content-Type"))) {
                sendResponse(exchange, 415,
                        "{\"success\":false,\"error\":\"Unsupported content type\"}");
                return;
            }

            byte[] requestBody = exchange.getRequestBody().readNBytes(4097);

            if (requestBody.length > 4096) {
                sendResponse(exchange, 413,
                        "{\"success\":false,\"error\":\"Request too large\"}");
                return;
            }

            String body = new String(
                    requestBody, StandardCharsets.UTF_8
            );

            String url = "";

            for (String parameter : body.split("&")) {
                String[] parts = parameter.split("=", 2);

                if (parts.length == 2 && parts[0].equals("url")) {
                    url = URLDecoder.decode(
                            parts[1], StandardCharsets.UTF_8
                    );
                    break;
                }
            }

            if (url.isBlank()) {
                sendResponse(exchange, 400,
                        "{\"success\":false,\"error\":\"Website URL is required\"}");
                return;
            }

            Map<String, Object> result =
                    scanService.scanWebsite(url);

            sendResponse(exchange, 200, toJson(result));

        } catch (Exception e) {
            sendResponse(exchange, 500,
                    "{\"success\":false,\"error\":\"Internal server error\"}");
        }
    }

    private void sendResponse(
            HttpExchange exchange,
            int status,
            String response
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store"
        );

        exchange.sendResponseHeaders(status, data.length);
        exchange.getResponseBody().write(data);
        exchange.close();
    }

    private String toJson(Object value) {

        if (value == null) {
            return "null";
        }

        if (value instanceof String) {
            return "\"" + escapeJson((String) value) + "\"";
        }

        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }

        if (value instanceof Map<?, ?> map) {
            StringBuilder json = new StringBuilder("{");

            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (json.length() > 1) {
                    json.append(",");
                }

                json.append(toJson(entry.getKey().toString()));
                json.append(":");
                json.append(toJson(entry.getValue()));
            }

            return json.append("}").toString();
        }

        if (value instanceof List<?> list) {
            StringBuilder json = new StringBuilder("[");

            for (Object item : list) {
                if (json.length() > 1) {
                    json.append(",");
                }

                json.append(toJson(item));
            }

            return json.append("]").toString();
        }

        return toJson(value.toString());
    }

    private String escapeJson(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
