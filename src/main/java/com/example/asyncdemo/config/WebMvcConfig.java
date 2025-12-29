package com.example.asyncdemo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC Configuration for the async demo application.
 *
 * This configuration handles:
 * - CORS settings for API endpoints
 * - Additional MVC configurations
 *
 * Note: Async support configuration is in AsyncConfig.java
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * Configure CORS for all endpoints.
     *
     * This is especially important for SSE and streaming endpoints
     * that may be consumed by frontend applications.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Type", "X-Requested-With", "Accept")
                .maxAge(3600);
    }
}
