package com.example.asyncdemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration for WebClient used in reactive type demonstrations.
 *
 * WebClient is the non-blocking, reactive alternative to RestTemplate.
 * It's used for making HTTP requests that return Mono or Flux.
 *
 * Key Concepts from Course:
 * - WebClient fetches data reactively
 * - Returns Mono for single values or Flux for multiple values
 * - Integrates seamlessly with Spring MVC for reactive return types
 */
@Configuration
public class WebClientConfig {

    @Value("${external.api.base-url:https://jsonplaceholder.typicode.com}")
    private String baseUrl;

    /**
     * Create a WebClient.Builder bean pre-configured with defaults.
     *
     * Spring Boot auto-configures this builder with:
     * - Default codecs
     * - Connection settings
     * - Base configurations
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Create a WebClient bean with a pre-configured base URL.
     *
     * This WebClient is used for external API calls in the reactive demos.
     */
    @Bean
    public WebClient webClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }
}
