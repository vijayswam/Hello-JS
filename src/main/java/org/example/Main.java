package org.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Serve index.html from classpath (src/main/resources)
        server.createContext("/", new StaticFileHandler("index.html"));

        server.setExecutor(null);
        server.start();
        System.out.println("Server started on http://localhost:" + port);
    }

    static class StaticFileHandler implements HttpHandler {
        private final String resourceName;

        StaticFileHandler(String resourceName) {
            this.resourceName = resourceName;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Load index.html from resources
            var resourceUrl = Main.class.getClassLoader().getResource(resourceName);
            if (resourceUrl == null) {
                byte[] notFound = "File not found".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(404, notFound.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound);
                }
                return;
            }

            Path path = Path.of(resourceUrl.getPath());
            byte[] bytes = Files.readAllBytes(path);

            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}
