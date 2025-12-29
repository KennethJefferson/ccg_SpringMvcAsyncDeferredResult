package com.example.asyncdemo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.*;

/**
 * Controller demonstrating HTTP Streaming in Spring MVC.
 *
 * HTTP Streaming is a server-side technique that allows sending data to clients
 * incrementally as it becomes available, rather than waiting for the entire
 * response to be generated.
 *
 * HTTP Streaming Mechanisms:
 * 1. ResponseBodyEmitter - Send multiple events/data chunks over time
 * 2. SseEmitter - Server-Sent Events for real-time updates
 * 3. StreamingResponseBody - Stream large files or data chunks
 *
 * Use Cases:
 * - Real-time updates (stock tickers, chat applications, live dashboards)
 * - Large datasets
 * - Long-running tasks with progress updates
 */
@RestController
@RequestMapping("/api/stream")
public class StreamingController {

    private static final Logger log = LoggerFactory.getLogger(StreamingController.class);

    /**
     * ResponseBodyEmitter - Stream multiple events over time.
     *
     * How it works:
     * 1. ResponseBodyEmitter is returned from the controller
     * 2. A new thread is started to handle data generation
     * 3. Data chunks are sent using .send()
     * 4. Stream is closed with .complete()
     *
     * Client receives chunks immediately without waiting for entire response.
     *
     * Use Cases:
     * - Stock market data
     * - Chat messages
     * - Website notifications
     * - AI bot responses
     *
     * @return ResponseBodyEmitter for streaming events
     */
    @GetMapping("/events")
    public ResponseBodyEmitter streamEvents() {
        log.info("Starting event stream...");

        // Create ResponseBodyEmitter - acts as a bridge to stream data to client
        ResponseBodyEmitter emitter = new ResponseBodyEmitter();

        // Spawn async task for data generation and streaming
        new Thread(() -> {
            try {
                // Send first event
                log.info("Sending Event 1...");
                emitter.send("Event 1: " + Instant.now() + "\n");

                // Delay to simulate real-time processing
                Thread.sleep(1000);

                // Send second event
                log.info("Sending Event 2...");
                emitter.send("Event 2: " + Instant.now() + "\n");

                Thread.sleep(1000);

                // Send third event
                log.info("Sending Event 3...");
                emitter.send("Event 3: " + Instant.now() + "\n");

                // Complete the stream - signals that no more data will be sent
                emitter.complete();
                log.info("Event stream completed");

            } catch (IOException e) {
                // Client likely disconnected
                log.warn("Error sending event: {}", e.getMessage());
                emitter.completeWithError(e);
            } catch (InterruptedException e) {
                log.error("Stream interrupted", e);
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }

    /**
     * StreamingResponseBody - Stream large files or data chunks.
     *
     * Directly streams binary or raw data to the HTTP response output stream.
     * Suitable for low-level data streaming like large file downloads.
     *
     * How it works:
     * 1. StreamingResponseBody implemented using Lambda expression
     * 2. For loop simulates sending chunks of data
     * 3. outputStream.write() writes current chunk as byte array
     * 4. outputStream.flush() ensures immediate delivery to client
     *
     * Use Cases:
     * - Large file downloads
     * - Real-time logs
     * - Dynamic data generation
     *
     * @return StreamingResponseBody for chunked data transfer
     */
    @GetMapping("/download")
    public StreamingResponseBody downloadFile() {
        log.info("Starting file download stream...");

        return outputStream -> {
            // Simulate sending 5 chunks of data
            for (int i = 0; i < 5; i++) {
                String chunk = "Chunk " + i + ": " + Instant.now() + "\n";

                // Write chunk as byte array to output stream
                outputStream.write(chunk.getBytes());

                // Flush ensures data is immediately sent to client
                // Critical for real-time delivery of data chunks
                outputStream.flush();

                log.info("Sent chunk {}", i);

                try {
                    // Simulate delay (e.g., streaming live file or generating data)
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    log.error("Stream interrupted", e);
                    break;
                }
            }
            log.info("Download stream completed");
        };
    }

    /**
     * SseEmitter - Server-Sent Events for real-time notifications.
     *
     * SSE (Server-Sent Events) is a server push technology that allows
     * the server to send real-time updates to the client over a single
     * HTTP connection.
     *
     * Advantages:
     * - Event-based, one-way server-to-client communication
     * - Ideal for real-time, long-lived connections
     * - Built-in reconnection support in browsers
     *
     * Use Cases:
     * - Order tracking
     * - Live notifications
     * - Dashboard updates
     * - Progress indicators
     *
     * @return SseEmitter for Server-Sent Events
     */
    @GetMapping(value = "/notifications", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNotifications() {
        log.info("Starting SSE notification stream...");

        // Create SseEmitter with no timeout (0L means infinite)
        SseEmitter emitter = new SseEmitter(0L);

        // Handle client disconnect
        emitter.onCompletion(() -> log.info("SSE stream completed"));
        emitter.onTimeout(() -> log.warn("SSE stream timed out"));
        emitter.onError(e -> log.error("SSE stream error: {}", e.getMessage()));

        new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    // Send SSE event with data
                    SseEmitter.SseEventBuilder event = SseEmitter.event()
                            .id(String.valueOf(i))
                            .name("notification")
                            .data("Notification " + i + ": " + Instant.now());

                    emitter.send(event);
                    log.info("Sent notification {}", i);

                    Thread.sleep(1000);
                }
                emitter.complete();
                log.info("Notification stream completed");

            } catch (IOException e) {
                log.warn("Client disconnected: {}", e.getMessage());
                emitter.completeWithError(e);
            } catch (InterruptedException e) {
                log.error("Notification stream interrupted", e);
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }

    /**
     * SSE with progress updates - demonstrates order tracking.
     *
     * @param orderId The order ID to track
     * @return SseEmitter for order progress updates
     */
    @GetMapping(value = "/order-tracking/{orderId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter trackOrder(@PathVariable String orderId) {
        log.info("Starting order tracking for: {}", orderId);

        SseEmitter emitter = new SseEmitter(60000L); // 1 minute timeout

        new Thread(() -> {
            try {
                String[] stages = {
                        "Order Received",
                        "Payment Confirmed",
                        "Processing",
                        "Packaging",
                        "Shipped",
                        "Out for Delivery",
                        "Delivered"
                };

                for (int i = 0; i < stages.length; i++) {
                    SseEmitter.SseEventBuilder event = SseEmitter.event()
                            .id(String.valueOf(i))
                            .name("order-update")
                            .data(String.format("{\"orderId\":\"%s\",\"stage\":\"%s\",\"progress\":%d}",
                                    orderId, stages[i], (i + 1) * 100 / stages.length));

                    emitter.send(event);
                    log.info("Order {} - Stage: {}", orderId, stages[i]);

                    Thread.sleep(2000);
                }
                emitter.complete();

            } catch (IOException | InterruptedException e) {
                log.error("Order tracking error: {}", e.getMessage());
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }

    /**
     * ResponseBodyEmitter for log monitoring.
     *
     * Use Case: Stream real-time logs to client.
     *
     * @return ResponseBodyEmitter for log streaming
     */
    @GetMapping("/logs")
    public ResponseBodyEmitter streamLogs() {
        log.info("Starting log stream...");

        ResponseBodyEmitter emitter = new ResponseBodyEmitter(30000L); // 30 second timeout

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

        executor.scheduleAtFixedRate(() -> {
            try {
                String logEntry = String.format("[%s] INFO - Log entry: %s%n",
                        Instant.now(), Math.random());
                emitter.send(logEntry);
            } catch (IOException e) {
                log.info("Log stream client disconnected");
                emitter.complete();
                executor.shutdown();
            }
        }, 0, 500, TimeUnit.MILLISECONDS);

        // Clean up on completion
        emitter.onCompletion(executor::shutdown);
        emitter.onTimeout(executor::shutdown);

        return emitter;
    }

    /**
     * StreamingResponseBody for large data generation.
     *
     * Demonstrates streaming dynamically generated data without
     * loading everything into memory.
     *
     * @param lines Number of lines to generate
     * @return StreamingResponseBody for data streaming
     */
    @GetMapping("/generate-data")
    public StreamingResponseBody generateData(
            @RequestParam(defaultValue = "100") int lines) {

        log.info("Generating {} lines of data...", lines);

        return outputStream -> {
            for (int i = 0; i < lines; i++) {
                String line = String.format("Line %d: Random value = %.4f%n", i, Math.random());
                outputStream.write(line.getBytes());

                if (i % 10 == 0) {
                    outputStream.flush();
                }
            }
            outputStream.flush();
            log.info("Data generation completed");
        };
    }
}
