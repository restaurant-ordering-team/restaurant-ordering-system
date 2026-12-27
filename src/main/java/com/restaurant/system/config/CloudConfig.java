package com.restaurant.system.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration("CloudinaryConfiguration")
public class CloudConfig {
    @Value("${cloudinary.url:}")
    private String cloudinaryUrl;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;
    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @Bean("cloudinaryClient")
    public Cloudinary cloudinary() {
        if (cloudinaryUrl != null && !cloudinaryUrl.isBlank()) {
            return new Cloudinary(cloudinaryUrl.trim());
        }

        Map<String, Object> cloud = new HashMap<>();
        cloud.put("cloud_name", cloudName);
        cloud.put("api_key", apiKey);
        cloud.put("api_secret", apiSecret);
        cloud.put("secure", true);

        return new Cloudinary(cloud);
    }
}
