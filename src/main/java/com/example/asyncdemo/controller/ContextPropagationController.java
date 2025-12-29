package com.example.asyncdemo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;

/**
 * Controller demonstrating Context Propagation in Spring MVC.
 *
 * Context Propagation refers to the process of transferring context-specific
 * information (like ThreadLocal values) across different threads in an
 * asynchronous application.
 *
 * Key Concepts from Course:
 * - ThreadLocal is tied to the thread it was created on
 * - Doesn't naturally transfer across thread boundaries
 * - Micrometer Context Propagation solves this by:
 *   1. Capturing ThreadLocal values in a context snapshot
 *   2. Propagating values to the next thread or Reactive context
 *   3. Restoring ThreadLocal values in the new thread
 *
 * Common Use Cases:
 * - Locale propagation (language settings)
 * - Security context management
 * - Request attributes in distributed systems
 *
 * Benefits:
 * - Thread safety with Reactor Context
 * - Seamless asynchronous processing
 * - Declarative context access
 */
@RestController
@RequestMapping("/api/context")
public class ContextPropagationController {

    private static final Logger log = LoggerFactory.getLogger(ContextPropagationController.class);

    /**
     * Demonstrates context propagation with reactive types.
     *
     * The locale is retrieved from LocaleContextHolder and propagated
     * across async boundaries using Reactor Context.
     *
     * Testing with Accept-Language:
     * curl -H "Accept-Language: fr-FR" http://localhost:8080/api/context/async
     * Expected: Current locale: fr_FR
     *
     * Execution Flow:
     * 1. Spring resolves locale from Accept-Language header
     * 2. Locale stored in LocaleContextHolder
     * 3. Reactor Context captures and propagates locale
     * 4. Inside deferContextual, locale is accessible
     *
     * @return Mono with locale information
     */
    @GetMapping("/async")
    public Mono<Map<String, Object>> handleAsyncRequest() {
        log.info("Handling async request on thread: {}", Thread.currentThread().getName());

        // Get current locale before entering reactive context
        Locale currentLocale = LocaleContextHolder.getLocale();
        log.info("Locale at request start: {}", currentLocale);

        return Mono.deferContextual(ctx -> {
            // Access locale from LocaleContextHolder
            // Micrometer Context Propagation ensures it's available here
            Locale locale = LocaleContextHolder.getLocale();

            log.info("Locale in reactive context: {} on thread: {}",
                    locale, Thread.currentThread().getName());

            return Mono.just(Map.<String, Object>of(
                    "status", "success",
                    "currentLocale", locale.toString(),
                    "language", locale.getLanguage(),
                    "country", locale.getCountry(),
                    "displayName", locale.getDisplayName(),
                    "message", "Context successfully propagated",
                    "thread", Thread.currentThread().getName(),
                    "timestamp", Instant.now().toString()
            ));
        });
    }

    /**
     * Demonstrates locale-aware response generation.
     *
     * @return Map with localized content based on Accept-Language header
     */
    @GetMapping("/localized")
    public Map<String, Object> getLocalizedContent() {
        Locale locale = LocaleContextHolder.getLocale();
        log.info("Generating localized content for: {}", locale);

        // Simulate localized messages
        String greeting;
        String farewell;

        switch (locale.getLanguage()) {
            case "fr" -> {
                greeting = "Bonjour!";
                farewell = "Au revoir!";
            }
            case "es" -> {
                greeting = "Hola!";
                farewell = "Adios!";
            }
            case "de" -> {
                greeting = "Guten Tag!";
                farewell = "Auf Wiedersehen!";
            }
            case "ja" -> {
                greeting = "Konnichiwa!";
                farewell = "Sayonara!";
            }
            default -> {
                greeting = "Hello!";
                farewell = "Goodbye!";
            }
        }

        return Map.of(
                "locale", locale.toString(),
                "greeting", greeting,
                "farewell", farewell,
                "timestamp", Instant.now().toString()
        );
    }

    /**
     * Demonstrates context propagation with delayed execution.
     *
     * Even with a delay, the locale context should be preserved.
     *
     * @return Mono with locale after delay
     */
    @GetMapping("/async/delayed")
    public Mono<Map<String, Object>> handleDelayedAsync() {
        log.info("Starting delayed async request...");

        Locale requestLocale = LocaleContextHolder.getLocale();
        log.info("Request locale: {}", requestLocale);

        return Mono.delay(java.time.Duration.ofSeconds(2))
                .map(tick -> {
                    // After delay, check if locale is still accessible
                    Locale afterDelayLocale = LocaleContextHolder.getLocale();
                    log.info("Locale after delay: {}", afterDelayLocale);

                    return Map.<String, Object>of(
                            "status", "success",
                            "requestLocale", requestLocale.toString(),
                            "afterDelayLocale", afterDelayLocale.toString(),
                            "localePreserved", requestLocale.equals(afterDelayLocale),
                            "delayMs", 2000,
                            "timestamp", Instant.now().toString()
                    );
                });
    }

    /**
     * Demonstrates multiple context values propagation.
     *
     * Shows how multiple ThreadLocal values can be propagated.
     *
     * @return Mono with multiple context values
     */
    @GetMapping("/async/multi-context")
    public Mono<Map<String, Object>> handleMultiContextRequest() {
        log.info("Multi-context request received");

        // Capture multiple context values
        Locale locale = LocaleContextHolder.getLocale();

        return Mono.deferContextual(ctx -> {
            // All context values should be available here
            Locale propagatedLocale = LocaleContextHolder.getLocale();

            return Mono.just(Map.<String, Object>of(
                    "status", "success",
                    "locale", Map.of(
                            "original", locale.toString(),
                            "propagated", propagatedLocale.toString(),
                            "match", locale.equals(propagatedLocale)
                    ),
                    "thread", Thread.currentThread().getName(),
                    "timestamp", Instant.now().toString()
            ));
        });
    }

    /**
     * Synchronous endpoint for comparison.
     *
     * Shows locale handling in traditional synchronous context.
     *
     * @return Map with locale information
     */
    @GetMapping("/sync")
    public Map<String, Object> handleSyncRequest() {
        Locale locale = LocaleContextHolder.getLocale();
        log.info("Sync request with locale: {} on thread: {}",
                locale, Thread.currentThread().getName());

        return Map.of(
                "status", "success",
                "locale", locale.toString(),
                "language", locale.getLanguage(),
                "country", locale.getCountry(),
                "thread", Thread.currentThread().getName(),
                "mode", "synchronous",
                "timestamp", Instant.now().toString()
        );
    }
}
