package com.qlc.infrastructure.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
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



    public String writeImageFromBytes(String folder,String trackingNumber, byte[] bytes, String imageFormat) throws IOException {
        String filename = trackingNumber + imageFormat;
        String path = String.format("%s/%s",
                folder, UUID.randomUUID() + "_" + filename);
        System.out.println("BA: "+ path);

        return storageStrategy.write(path, bytes);

    }
}
