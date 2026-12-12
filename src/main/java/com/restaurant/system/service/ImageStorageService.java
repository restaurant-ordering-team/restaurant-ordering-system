package com.restaurant.system.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
    UploadedImage upload(MultipartFile file, String folder);
    void delete(String publicId);

    record UploadedImage(String url, String publicId) {}
}
