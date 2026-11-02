package edu.utsa.cs3773.shoppingwebappteam9.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Serves listing photos from app.upload-dir at /images/uploads/**. Because an
 * uploaded photo's Item.imageFile is "uploads/{name}", every template that
 * renders '/images/' + imageFile shows it with no changes.
 */
@Configuration
public class UploadsConfig implements WebMvcConfigurer {

    /** Prefix stored in Item.imageFile for photos uploaded through My Listings. */
    public static final String IMAGE_PREFIX = "uploads/";

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        // A resource location must end in "/", which toUri() only adds if the folder already exists.
        registry.addResourceHandler("/images/" + IMAGE_PREFIX + "**")
                .addResourceLocations(location.endsWith("/") ? location : location + "/");
    }

}
