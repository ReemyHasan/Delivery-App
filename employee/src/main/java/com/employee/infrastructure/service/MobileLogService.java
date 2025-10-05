package com.employee.infrastructure.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
@Service
public class MobileLogService {
    private final Logger log = LoggerFactory.getLogger(MobileLogService.class);
    private final Path baseDir;
    private final int maxLogChars;

    public MobileLogService(
            @Value("${mobile.logs.base-dir:logs/mobile}") String baseDir,
            @Value("${mobile.logs.max-log-size-chars:200000}") int maxLogChars) {
        this.baseDir = Paths.get(baseDir);
        this.maxLogChars = maxLogChars;
    }

    // Asynchronous write — returns completed future quickly
    @Async
    public CompletableFuture<Void> saveMobileLog(String deviceOrUserId, String payload) {
        if (payload == null || payload.isBlank()) {
            return CompletableFuture.completedFuture(null);
        }

        if (payload.length() > maxLogChars) {
            payload = payload.substring(0, maxLogChars) + "\n[TRUNCATED]";
        }

        String safeName = sanitize(deviceOrUserId);
        String dateStr = java.time.LocalDate.now().toString(); // YYYY-MM-DD
        Path dateDir = baseDir.resolve(dateStr);

        Path file = dateDir.resolve(safeName + ".log");


        try {
            Files.createDirectories(dateDir);
            String entry = Instant.now().toString() + " " + payload + System.lineSeparator();
            Files.write(file, entry.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("Failed to write mobile log for {}: {}", safeName, e.getMessage(), e);
        }
        return CompletableFuture.completedFuture(null);
    }

    private String sanitize(String id) {
        if (id == null || id.isBlank()) return "unknown";
        String sanitized = id.replaceAll("[^A-Za-z0-9_-]", "_");
        if (sanitized.length() > 80) sanitized = sanitized.substring(0, 80);
        return sanitized;
    }
}