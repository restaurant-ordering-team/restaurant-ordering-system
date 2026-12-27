package com.restaurant.system.service;

import com.restaurant.system.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/** Local persistent storage used only for menu dish images. */
@Component
public class LocalMenuImageStorageService {
    private final Path root;

    public LocalMenuImageStorageService(@Value("${app.image-storage.menu-dir:uploads/menu-items}") String directory) {
        root = Path.of(directory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException error) {
            throw new IllegalStateException("Could not create the menu image directory", error);
        }
    }

    public ImageStorageService.UploadedImage upload(MultipartFile file) {
        String filename = UUID.randomUUID() + extension(file.getOriginalFilename(), file.getContentType());
        try {
            Files.copy(file.getInputStream(), root.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            return new ImageStorageService.UploadedImage("/uploads/menu-items/" + filename, filename);
        } catch (IOException error) {
            throw new BadRequestException("Could not save the uploaded menu image");
        }
    }

    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank()) return;
        Path name = Path.of(publicId).getFileName();
        if (name == null || !name.toString().equals(publicId)) return;
        try {
            Files.deleteIfExists(root.resolve(name));
        } catch (IOException error) {
            throw new BadRequestException("Could not delete the uploaded menu image");
        }
    }

    private String extension(String filename, String contentType) {
        if (filename != null) {
            int dot = filename.lastIndexOf('.');
            if (dot >= 0 && dot < filename.length() - 1) {
                String candidate = filename.substring(dot).toLowerCase(Locale.ROOT);
                if (candidate.matches("\\.(jpg|jpeg|png|webp|gif|avif)")) return candidate;
            }
        }
        return switch (contentType == null ? "" : contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            case "image/avif" -> ".avif";
            default -> ".img";
        };
    }
}
