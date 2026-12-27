package com.restaurant.system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class MenuImageResourceConfig implements WebMvcConfigurer {
    private final Path root;

    public MenuImageResourceConfig(@Value("${app.image-storage.menu-dir:uploads/menu-items}") String directory) {
        root = Path.of(directory).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/menu-items/**")
                .addResourceLocations(root.toUri().toString());
    }
}
