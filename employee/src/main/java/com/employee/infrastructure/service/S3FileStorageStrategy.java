package com.employee.infrastructure.service;

//@Component
//@Profile("prod")
public class S3FileStorageStrategy{}
//implements FileStorageStrategy {
//    private final S3Client s3Client;
//
//    @Value("${media.storage.bucket}")
//    private String bucket;
//
//    public String save(String path, MultipartFile file) {
//        try {
//            s3Client.putObject(PutObjectRequest.builder()
//                            .bucket(bucket)
//                            .key(path)
//                            .acl("public-read") // or private
//                            .build(),
//                    RequestBody.fromBytes(file.getBytes()));
//            return path;
//        } catch (IOException e) {
//            throw new RuntimeException("S3 upload failed", e);
//        }
//    }
//
//    public void delete(String path) {
//        s3Client.deleteObject(DeleteObjectRequest.builder()
//                .bucket(bucket)
//                .key(path)
//                .build());
//    }
//
//    public String generateUrl(String path) {
//        return String.format("https://%s.s3.amazonaws.com/%s", bucket, path);
//    }
//}