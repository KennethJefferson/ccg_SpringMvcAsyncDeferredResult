package com.example.asyncdemo.controller;

import com.example.asyncdemo.service.ExternalApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/**
 * Controller demonstrating Reactive Types in Spring MVC.
 *
 * Reactive types in Spring MVC allow developers to use reactive programming
 * models within controllers, especially when interacting with:
 * - Spring WebFlux WebClient
 * - Spring Data Reactive Repositories
 *
 * Key Concepts from Course:
 * - Reactive programming bridges traditional synchronous models with modern async workflows
 * - Mono represents a single async value (or empty)
 * - Flux represents multiple async values (stream)
 * - Spring MVC integrates with Reactor (Mono/Flux) and RxJava (Single/Observable)
 *
 * Supported Scenarios:
 * 1. Single-Value Response (Mono)
 * 2. Multi-Value Stream (Flux)
 * 3. Server-Sent Events with MediaType.TEXT_EVENT_STREAM_VALUE
 * 4. Traditional media types adapted to DeferredResult
 *
 * Benefits:
 * - Efficient resource usage (event-driven, non-blocking)
 * - Real-time updates
 * - Seamless streaming
 * - Improved scalability for I/O-bound applications
 */
@RestController
@RequestMapping("/api/reactive")
public class ReactiveController {

    private static final Logger log = LoggerFactory.getLogger(ReactiveController.class);

    private final WebClient webClient;
    private final ExternalApiService externalApiService;

    public ReactiveController(WebClient webClient, ExternalApiService externalApiService) {
        this.webClient = webClient;
        this.externalApiService = externalApiService;
    }

    /**
     * Single-Value Response with Mono.
     *
     * Fetch a single value asynchronously from an external service.
     *
     * How it works:
     * 1. WebClient builder injected via constructor
     * 2. WebClient.get() initiates HTTP GET request
     * 3. retrieve() prepares response handling
     * 4. bodyToMono() converts response body to Mono
     *
     * Execution Flow:
     * 1. Request initiation - Spring routes to this method
     * 2. Reactive non-blocking call - WebClient performs GET async
     * 3. Data processing - Response deserialized to Map
     * 4. Thread efficiency - Servlet thread freed while waiting
     *
     * @return Mono containing the response data
     */
    @GetMapping("/single")
    public Mono<Map<String, Object>> getSingleValue() {
        log.info("Fetching single value on thread: {}", Thread.currentThread().getName());

        return webClient.get()
                .uri("/posts/1") // Fetch a single post
                .retrieve()
                .bodyToMono(Map.class)
                .map(data -> {
                    log.info("Received data on thread: {}", Thread.currentThread().getName());
                    return Map.of(
                            "status", "success",
                            "source", "external-api",
                            "data", data,
                            "timestamp", Instant.now().toString()
                    );
                })
                .doOnError(e -> log.error("Error fetching data: {}", e.getMessage()));
    }

    /**
     * Multi-Value Stream with Flux (Server-Sent Events).
     *
     * Stream messages to the client in real-time.
     *
     * How it works:
     * 1. Flux.interval() emits values at specified interval
     * 2. .map() transforms each value to a message
     * 3. .take(10) limits to 10 messages
     * 4. Client receives updates via Server-Sent Events
     *
     * @return Flux streaming messages every second
     */
    @GetMapping(value = "/multi", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamMessages() {
        log.info("Starting multi-value stream...");

        return Flux.interval(Duration.ofSeconds(1))
                .map(i -> "Message " + i + ": " + Instant.now())
                .take(10)
                .doOnComplete(() -> log.info("Stream completed"))
                .doOnError(e -> log.error("Stream error: {}", e.getMessage()));
    }

    /**
     * Reactive API Call with Flux - Multiple values from external API.
     *
     * Fetches multiple values from an external service and streams them.
     *
     * @return Flux streaming multiple posts
     */
    @GetMapping(value = "/external-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map> fetchExternalStream() {
        log.info("Starting external API stream...");

        return webClient.get()
                .uri("/posts")
                .retrieve()
                .bodyToFlux(Map.class)
                .take(5) // Limit to 5 items
                .delayElements(Duration.ofSeconds(1)) // Add delay between items
                .doOnNext(item -> log.info("Streaming item: {}", item.get("id")))
                .doOnComplete(() -> log.info("External stream completed"));
    }

    /**
     * Mono with error handling and fallback.
     *
     * Demonstrates reactive error handling with fallback values.
     *
     * @param shouldFail Whether to simulate a failure
     * @return Mono with result or fallback
     */
    @GetMapping("/single/with-fallback")
    public Mono<Map<String, Object>> getWithFallback(
            @RequestParam(defaultValue = "false") boolean shouldFail) {

        log.info("Fetching with fallback, shouldFail={}", shouldFail);

        String uri = shouldFail ? "/nonexistent" : "/posts/1";

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Map.class)
                .map(data -> Map.<String, Object>of(
                        "status", "success",
                        "data", data,
                        "timestamp", Instant.now().toString()
                ))
                .onErrorResume(e -> {
                    log.warn("Error occurred, returning fallback: {}", e.getMessage());
                    return Mono.just(Map.of(
                            "status", "fallback",
                            "message", "Using fallback data due to error",
                            "error", e.getMessage(),
                            "timestamp", Instant.now().toString()
                    ));
                });
    }

    /**
     * Delayed single value - demonstrates async timing.
     *
     * @param delaySeconds Delay before returning result
     * @return Mono that completes after specified delay
     */
    @GetMapping("/single/delayed")
    public Mono<Map<String, Object>> getDelayed(
            @RequestParam(defaultValue = "2") int delaySeconds) {

        log.info("Starting delayed response ({} seconds)...", delaySeconds);

        return Mono.delay(Duration.ofSeconds(delaySeconds))
                .map(tick -> Map.<String, Object>of(
                        "status", "success",
                        "message", "Response after " + delaySeconds + " seconds",
                        "timestamp", Instant.now().toString()
                ));
    }

    /**
     * Zip multiple Mono sources together.
     *
     * Combines results from multiple async operations.
     *
     * @return Mono with combined results
     */
    @GetMapping("/single/combined")
    public Mono<Map<String, Object>> getCombinedData() {
        log.info("Fetching combined data from multiple sources...");

        Mono<Map> post = webClient.get()
                .uri("/posts/1")
                .retrieve()
                .bodyToMono(Map.class);

        Mono<Map> user = webClient.get()
                .uri("/users/1")
                .retrieve()
                .bodyToMono(Map.class);

        return Mono.zip(post, user, (p, u) -> Map.<String, Object>of(
                "status", "success",
                "post", p,
                "user", u,
                "timestamp", Instant.now().toString()
        )).doOnSuccess(result -> log.info("Combined data fetched successfully"));
    }

    /**
     * Flux with back-pressure handling.
     *
     * Demonstrates controlling the rate of data emission.
     *
     * @param count Number of items to emit
     * @return Flux streaming numbers with controlled rate
     */
    @GetMapping(value = "/flux/numbers", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, Object>> streamNumbers(
            @RequestParam(defaultValue = "10") int count) {

        log.info("Starting number stream ({} items)...", count);

        return Flux.range(1, count)
                .delayElements(Duration.ofMillis(500))
                .map(n -> Map.<String, Object>of(
                        "number", n,
                        "square", n * n,
                        "timestamp", Instant.now().toString()
                ))
                .doOnComplete(() -> log.info("Number stream completed"));
    }

    /**
     * External API data using service layer.
     *
     * @return Mono with external data
     */
    @GetMapping("/external")
    public Mono<Map<String, Object>> fetchFromExternalService() {
        return externalApiService.fetchData()
                .map(data -> Map.<String, Object>of(
                        "status", "success",
                        "data", data,
                        "timestamp", Instant.now().toString()
                ));
    }
}
