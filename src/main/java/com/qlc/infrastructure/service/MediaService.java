package com.qlc.infrastructure.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {

    private final FileStorageStrategy storageStrategy;



    public String storeFile(String folder, MultipartFile file) {
        String path = String.format("%s/%s",
                folder, UUID.randomUUID() + "_" + file.getOriginalFilename());
        return storageStrategy.save(path, file);
    }
    public void delete(String path) {
        storageStrategy.delete(path);
    }

    public String getPublicUrl(String path) {
        return storageStrategy.generateUrl(path);
    }

}
