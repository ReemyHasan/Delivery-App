package com.qlc.infrastructure.service;


import com.qlc.config.MediaStorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
//@Profile("dev")
public class LocalFileStorageStrategy implements FileStorageStrategy {
    private final MediaStorageProperties mediaStorageProperties;

    public LocalFileStorageStrategy(MediaStorageProperties mediaStorageProperties) {
        this.mediaStorageProperties = mediaStorageProperties;
    }

    @Override
    public Path resolvePath(String relativePath) {
        // Base path: project root + relative path from config
        Path base = Paths.get("").toAbsolutePath().resolve(mediaStorageProperties.getLocalPath());
        return base.resolve(relativePath);
    }

    @Override
    public String save(String relativePath, MultipartFile file) {
        try {
            Path fullPath = resolvePath(relativePath);

            // Ensure directories exist
            Files.createDirectories(fullPath.getParent());

            // Save the file
            file.transferTo(fullPath.toFile());

            return relativePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file locally", e);
        }
    }

    @Override
    public String write(String relativePath, byte[] fileBytes) {
        try {
            Path fullPath = resolvePath(relativePath);

            Files.createDirectories(fullPath.getParent());
            System.out.println("C: "+ fullPath);

            Files.write(fullPath, fileBytes);
            System.out.println("D: "+ fullPath);

            return relativePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file locally", e);
        }
    }

    @Override
    public boolean delete(String relativePath) {
        try {
            return Files.deleteIfExists(resolvePath(relativePath));
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public String generateUrl(String relativePath) {
        if (relativePath == null)
            return null;
        return mediaStorageProperties.getBaseUrl() + "/media/" + relativePath.replace("\\", "/"); // use relative web-accessible URL
    }
}