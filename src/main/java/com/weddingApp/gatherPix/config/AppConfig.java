package com.weddingApp.gatherPix.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer  {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Mapear la carpeta de uploads a la URL /uploads/**
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:C:/gatherPix/uploads/");
    }
}
