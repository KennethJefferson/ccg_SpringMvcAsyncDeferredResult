package com.example.asyncdemo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controller demonstrating DeferredResult for asynchronous request processing.
 *
 * DeferredResult allows you to return a result to the client asynchronously,
 * freeing the main thread for other requests.
 *
 * Key Concepts from Course:
 * - DeferredResult object is returned immediately from the controller method
 * - The server thread is released back to the pool, freeing it for other requests
 * - The actual computation runs on another thread
 * - Once the task completes, setResult() populates the response
 *
 * Use Cases:
 * - File uploads and processing
 * - Long-running background tasks
 * - Real-time updates
 * - Integration with external services
 */
@RestController
@RequestMapping("/api/async")
public class DeferredResultController {

    private static final Logger log = LoggerFactory.getLogger(DeferredResultController.class);

    // Store pending results for demonstration (could be database in production)
    private final Map<String, DeferredResult<Map<String, Object>>> pendingResults = new ConcurrentHashMap<>();

    /**
     * Basic DeferredResult endpoint demonstrating async processing.
     *
     * How it works:
     * 1. Controller creates a DeferredResult object
     * 2. A new thread is spawned to perform a simulated long-running task
     * 3. The controller returns immediately, releasing the servlet thread
     * 4. Once the task completes, setResult() sends the response
     *
     * @return DeferredResult that will be populated asynchronously
     */
    @GetMapping("/deferred")
    public DeferredResult<Map<String, Object>> asyncTask() {
        log.info("Received async request on thread: {}", Thread.currentThread().getName());

        // Create DeferredResult with 5 second timeout
        DeferredResult<Map<String, Object>> deferredResult = new DeferredResult<>(5000L);

        // Store start time for processing time calculation
        long startTime = System.currentTimeMillis();

        // Spawn a new thread for the long-running task
        new Thread(() -> {
            try {
                log.info("Processing task on thread: {}", Thread.currentThread().getName());

                // Simulate long-running task (3 seconds)
                Thread.sleep(3000);

                // Calculate processing time
                long processingTime = System.currentTimeMillis() - startTime;

                // Set the result - this will send the response to the client
                deferredResult.setResult(Map.of(
                        "status", "completed",
                        "message", "Task completed successfully",
                        "processingTime", processingTime + "ms",
                        "processedBy", Thread.currentThread().getName(),
                        "timestamp", Instant.now().toString()
                ));

                log.info("Task completed, result sent to client");

            } catch (InterruptedException e) {
                // Handle error gracefully
                log.error("Task was interrupted", e);
                deferredResult.setErrorResult(Map.of(
                        "status", "error",
                        "message", "Task was interrupted",
                        "error", e.getMessage()
                ));
            }
        }).start();

        // Return immediately - servlet thread is released
        log.info("Returning DeferredResult, servlet thread released");
        return deferredResult;
    }

    /**
     * DeferredResult with custom timeout handling.
     *
     * Demonstrates:
     * - Custom timeout configuration
     * - Timeout callback handling
     * - Error callback handling
     * - Completion callback
     *
     * @param timeoutSeconds Custom timeout in seconds
     * @return DeferredResult with timeout handling
     */
    @GetMapping("/deferred/timeout")
    public DeferredResult<Map<String, Object>> asyncTaskWithTimeout(
            @RequestParam(defaultValue = "5") int timeoutSeconds) {

        log.info("Starting async task with {}s timeout", timeoutSeconds);

        // Create DeferredResult with custom timeout (in milliseconds)
        DeferredResult<Map<String, Object>> deferredResult =
                new DeferredResult<>(timeoutSeconds * 1000L);

        // Handle timeout - called when the request times out
        deferredResult.onTimeout(() -> {
            log.warn("Request timed out after {}s", timeoutSeconds);
            deferredResult.setErrorResult(Map.of(
                    "status", "timeout",
                    "message", "Request timed out after " + timeoutSeconds + " seconds",
                    "timestamp", Instant.now().toString()
            ));
        });

        // Handle errors during async processing
        deferredResult.onError(throwable -> {
            log.error("Error during async processing", throwable);
            deferredResult.setErrorResult(Map.of(
                    "status", "error",
                    "message", throwable.getMessage()
            ));
        });

        // Completion callback (called regardless of success/failure)
        deferredResult.onCompletion(() -> {
            log.info("DeferredResult completed");
        });

        // Simulate a task that takes longer than the timeout (for demo)
        new Thread(() -> {
            try {
                // This will take 7 seconds - will timeout if timeout < 7
                Thread.sleep(7000);
                deferredResult.setResult(Map.of(
                        "status", "completed",
                        "message", "Task completed"
                ));
            } catch (InterruptedException e) {
                deferredResult.setErrorResult(Map.of(
                        "status", "interrupted",
                        "message", "Task was interrupted"
                ));
            }
        }).start();

        return deferredResult;
    }

    /**
     * Demonstrates DeferredResult for file processing use case.
     *
     * Use Case: Process large file uploads without blocking the main thread.
     * Notify the client once processing/validation/conversion completes.
     *
     * @param fileName Simulated file name to process
     * @return DeferredResult with processing status
     */
    @PostMapping("/deferred/process-file")
    public DeferredResult<Map<String, Object>> processFile(
            @RequestParam(defaultValue = "document.pdf") String fileName) {

        log.info("Starting file processing for: {}", fileName);

        DeferredResult<Map<String, Object>> deferredResult = new DeferredResult<>(30000L);

        new Thread(() -> {
            try {
                // Simulate file processing stages
                log.info("Stage 1: Validating file...");
                Thread.sleep(1000);

                log.info("Stage 2: Converting file...");
                Thread.sleep(2000);

                log.info("Stage 3: Storing file...");
                Thread.sleep(1000);

                deferredResult.setResult(Map.of(
                        "status", "completed",
                        "fileName", fileName,
                        "message", "File processed successfully",
                        "stages", Map.of(
                                "validation", "passed",
                                "conversion", "completed",
                                "storage", "saved"
                        ),
                        "timestamp", Instant.now().toString()
                ));

            } catch (InterruptedException e) {
                deferredResult.setErrorResult(Map.of(
                        "status", "error",
                        "fileName", fileName,
                        "message", "File processing was interrupted"
                ));
            }
        }).start();

        return deferredResult;
    }

    /**
     * Demonstrates DeferredResult for external service integration.
     *
     * Use Case: Fetch data from slow or unreliable external APIs
     * without blocking the server.
     *
     * @return DeferredResult with external API data
     */
    @GetMapping("/deferred/external-data")
    public DeferredResult<Map<String, Object>> fetchExternalData() {

        log.info("Fetching data from external service...");

        DeferredResult<Map<String, Object>> deferredResult = new DeferredResult<>(10000L);

        deferredResult.onTimeout(() -> {
            log.warn("External service call timed out");
            deferredResult.setErrorResult(Map.of(
                    "status", "timeout",
                    "message", "External service did not respond in time"
            ));
        });

        new Thread(() -> {
            try {
                // Simulate external API call delay
                Thread.sleep(2000);

                // Simulate data from external service
                deferredResult.setResult(Map.of(
                        "status", "success",
                        "source", "external-api",
                        "data", Map.of(
                                "id", "12345",
                                "name", "Sample Data",
                                "value", 42.5,
                                "active", true
                        ),
                        "timestamp", Instant.now().toString()
                ));

            } catch (InterruptedException e) {
                deferredResult.setErrorResult(Map.of(
                        "status", "error",
                        "message", "External service call was interrupted"
                ));
            }
        }).start();

        return deferredResult;
    }
}
