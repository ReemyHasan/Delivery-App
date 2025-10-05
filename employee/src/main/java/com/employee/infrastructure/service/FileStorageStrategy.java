package com.employee.infrastructure.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface FileStorageStrategy {

    String save(String path, MultipartFile file);
    boolean delete(String path);
    String generateUrl(String path);
    String write(String path,  byte[] fileBytes);

    Path resolvePath(String relativePath);
}