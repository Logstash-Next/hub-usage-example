package com.example.hub;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    @Override
    public void run(String... args) {
        LOGGER.info("Application started");
        LOGGER.atInfo()
                .addKeyValue("event", "example_completed")
                .addKeyValue("processedCount", 1)
                .log("Structured logging example completed");
        LOGGER.debug("Debug logging is enabled");

        String largePayload = "A".repeat(20 * 1024);
        LOGGER.info("Large log (>16KB, {} bytes): {}", largePayload.length(), largePayload);
        LOGGER.atInfo()
                .addKeyValue("event", "large_log_test")
                .addKeyValue("payloadSize", largePayload.length())
                .addKeyValue("payload", largePayload)
                .log("Structured log larger than 16KB");
    }
}
