package com.restaurant.system.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurant.system.exception.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
            throw new BadRequestException("Failed to upload file: " + e.getMessage());
        }
    }
    public String uploadAngGetUrl(MultipartFile file, String folder) {
        return (String) uploadFile(file, folder).get("secure_url");
    }
    public String uploadMany(List<MultipartFile> files, String folder) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(uploadAngGetUrl(file, folder));
        }
        return String.join(",", urls);
    }

    public void delete(String publicId){
        try{
            cloudinary.uploader().destroy(publicId,  ObjectUtils.asMap());
        }catch (IOException e){
            throw new BadRequestException("Failed to delete file: " + e.getMessage());
        }
    }

    public void validate(MultipartFile file){
        if (file == null || file.isEmpty()){
            throw new IllegalArgumentException("Empty or Null File");
        }
        String type = file.getContentType();
        if (type == null || !type.startsWith("image/")){
            throw new IllegalArgumentException("Invalid File Type");
        }
    }
}
