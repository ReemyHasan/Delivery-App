package com.qlc.infrastructure.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageStrategy {

    String save(String path, MultipartFile file);
    boolean delete(String path);
    String generateUrl(String path);
}