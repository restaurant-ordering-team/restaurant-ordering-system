package com.restaurant.system.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurant.system.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Component
public class CloudService {
    private final Cloudinary cloudinary;
    public CloudService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }
    public Map<?,?> uploadFile(MultipartFile file, String folder) {
        try{
            return  cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", folder,
                    "resource_type", "image"
            ));

        } catch (IOException e){
            return new ResourceNotFoundException("Files not found!"+ e.getMessage());
        }
    }
}
