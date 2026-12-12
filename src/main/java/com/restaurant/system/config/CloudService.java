package com.restaurant.system.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.service.ImageStorageService;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class CloudService implements ImageStorageService {

    private final Cloudinary cloudinary;

    public CloudService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    // ---------- ImageStorageService (used by menu items) ----------

    @Override
    public UploadedImage upload(MultipartFile file, String folder) {
        Map<?, ?> result = uploadFile(file, folder);
        return new UploadedImage(
                (String) result.get("secure_url"),
                (String) result.get("public_id"));
    }

    @Override
    public void delete(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new BadRequestException("Failed to delete file: " + e.getMessage());
        }
    }

    // ---------- existing methods (used by profile pictures) ----------

    public Map<?, ?> uploadFile(MultipartFile file, String folder) {
        try {
            return cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", folder,
                    "resource_type", "image"
            ));
        } catch (IOException e) {
            throw new BadRequestException("Failed to upload file: " + e.getMessage());
        }
    }

    public String uploadAndGetUrl(MultipartFile file, String folder) {
        return (String) uploadFile(file, folder).get("secure_url");
    }

    public List<String> uploadMany(List<MultipartFile> files, String folder) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(uploadAndGetUrl(file, folder));
        }
        return urls;
    }

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Empty or Null File");
        }
        String type = file.getContentType();
        if (type == null || !type.startsWith("image/")) {
            throw new IllegalArgumentException("Invalid File Type");
        }
    }
}