package com.example.asyncdemo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

/**
 * Service for external API interactions.
 *
 * Uses WebClient for non-blocking, reactive HTTP calls.
 *
 * Key Concepts:
 * - WebClient is the reactive alternative to RestTemplate
 * - Returns Mono/Flux for async processing
 * - Integrates seamlessly with Spring MVC reactive return types
 */
@Service
public class ExternalApiService {

    private static final Logger log = LoggerFactory.getLogger(ExternalApiService.class);

    private final WebClient webClient;

    public ExternalApiService(WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Fetch data from external API.
     *
     * @return Mono containing the response data
     */
    public Mono<Map<String, Object>> fetchData() {
        log.info("Fetching data from external API...");

        return webClient.get()
                .uri("/posts/1")
                .retrieve()
                .bodyToMono(Map.class)
                .map(data -> {
                    log.info("Data fetched successfully");
                    return Map.<String, Object>of(
                            "source", "external-api",
                            "fetchedAt", Instant.now().toString(),
                            "content", data
                    );
                })
                .doOnError(e -> log.error("Error fetching data: {}", e.getMessage()));
    }

    /**
     * Fetch data with timeout handling.
     *
     * @param timeoutSeconds Timeout in seconds
     * @return Mono containing the response data
     */
    public Mono<Map<String, Object>> fetchDataWithTimeout(int timeoutSeconds) {
        log.info("Fetching data with {}s timeout...", timeoutSeconds);

        return webClient.get()
                .uri("/posts/1")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(java.time.Duration.ofSeconds(timeoutSeconds))
                .map(data -> Map.<String, Object>of(
                        "source", "external-api",
                        "fetchedAt", Instant.now().toString(),
                        "content", data
                ))
                .onErrorResume(e -> {
                    log.warn("Timeout or error, returning fallback");
                    return Mono.just(Map.of(
                            "source", "fallback",
                            "message", "External API unavailable",
                            "error", e.getMessage()
                    ));
                });
    }

    /**
     * Fetch multiple resources and combine results.
     *
     * @return Mono containing combined data
     */
    public Mono<Map<String, Object>> fetchCombinedData() {
        log.info("Fetching combined data from multiple endpoints...");

        Mono<Map> posts = webClient.get()
                .uri("/posts/1")
                .retrieve()
                .bodyToMono(Map.class);

        Mono<Map> users = webClient.get()
                .uri("/users/1")
                .retrieve()
                .bodyToMono(Map.class);

        return Mono.zip(posts, users, (post, user) -> Map.<String, Object>of(
                "post", post,
                "user", user,
                "fetchedAt", Instant.now().toString()
        ));
    }
}
