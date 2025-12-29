package com.example.asyncdemo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.*;

/**
 * Controller demonstrating Disconnect Handling with Heartbeats.
 *
 * In Spring MVC, detecting and managing client disconnects during long-lived
 * or streaming responses is challenging because the Servlet API doesn't
 * natively notify the server when a client disconnects.
 *
 * Key Concepts from Course:
 * - Servlet API doesn't push-notify when client disconnects
 * - IO operations fail when client is disconnected
 * - Heartbeat mechanism detects disconnects by periodic data sending
 *
 * Strategies for Managing Disconnects:
 * 1. Periodic Data Sending (Heartbeats)
 * 2. Reactive Streaming with Flux.interval()
 * 3. WebSocket or STOMP for bidirectional communication
 * 4. Monitoring Servlet Output Stream
 *
 * Best Practices:
 * - Always clean up resources when detecting disconnect
 * - Use appropriate technology (SSE for simple, WebSocket for interactive)
 * - Log disconnect events for debugging
 * - Configure timeouts to avoid indefinite resource allocation
 */
@RestController
@RequestMapping("/api/heartbeat")
public class HeartbeatController {

    private static final Logger log = LoggerFactory.getLogger(HeartbeatController.class);

    /**
     * SSE with Heartbeat mechanism.
     *
     * Sending periodic data ensures the server can detect when a client
     * is no longer reachable. If the client disconnects, any attempt
     * to send data throws an exception, which can be handled gracefully.
     *
     * Behavior:
     * - Heartbeat message sent every 5 seconds
     * - IOException indicates client disconnect
     * - Resources cleaned up on disconnect
     *
     * @return SseEmitter with periodic heartbeats
     */
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sseWithHeartbeat() {
        log.info("Starting SSE with heartbeat...");

        // Create SseEmitter with no timeout (we handle timeout ourselves)
        SseEmitter emitter = new SseEmitter(0L);

        // Create scheduled executor for heartbeats
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

        // Schedule heartbeat every 5 seconds
        ScheduledFuture<?> heartbeatTask = executor.scheduleAtFixedRate(() -> {
            try {
                SseEmitter.SseEventBuilder event = SseEmitter.event()
                        .name("heartbeat")
                        .data("ping: " + Instant.now());
                emitter.send(event);
                log.debug("Heartbeat sent");
            } catch (IOException e) {
                // Client disconnected - clean up
                log.info("Client disconnected (heartbeat failed)");
                executor.shutdown();
                emitter.complete();
            }
        }, 0, 5, TimeUnit.SECONDS);

        // Handle cleanup on completion/timeout/error
        emitter.onCompletion(() -> {
            log.info("SSE stream completed, cleaning up resources");
            heartbeatTask.cancel(true);
            executor.shutdown();
        });

        emitter.onTimeout(() -> {
            log.info("SSE stream timed out");
            heartbeatTask.cancel(true);
            executor.shutdown();
        });

        emitter.onError(e -> {
            log.error("SSE stream error: {}", e.getMessage());
            heartbeatTask.cancel(true);
            executor.shutdown();
        });

        return emitter;
    }

    /**
     * Reactive streaming with heartbeat using Flux.interval().
     *
     * Advantages:
     * - Non-blocking, scalable implementation
     * - Reactive pipeline automatically propagates errors
     * - doOnCancel enables easy cleanup on client disconnect
     *
     * @return Flux with periodic heartbeats
     */
    @GetMapping(value = "/reactive", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> reactiveHeartbeat() {
        log.info("Starting reactive heartbeat stream...");

        return Flux.interval(Duration.ofSeconds(5))
                .map(tick -> "heartbeat: " + Instant.now())
                .doOnSubscribe(sub -> log.info("Client subscribed to heartbeat stream"))
                .doOnCancel(() -> log.info("Client disconnected (cancelled)"))
                .doOnError(e -> log.error("Heartbeat error: {}", e.getMessage()))
                .doOnComplete(() -> log.info("Heartbeat stream completed"));
    }

    /**
     * SSE with data and heartbeats combined.
     *
     * Demonstrates mixing actual data events with heartbeat pings.
     *
     * @param dataCount Number of data events to send
     * @return SseEmitter with data and heartbeats
     */
    @GetMapping(value = "/sse/data-with-heartbeat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter dataWithHeartbeat(
            @RequestParam(defaultValue = "10") int dataCount) {

        log.info("Starting data stream with {} items and heartbeats...", dataCount);

        SseEmitter emitter = new SseEmitter(0L);
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(2);

        // Counter for data events
        final int[] sentCount = {0};

        // Schedule data events every 3 seconds
        ScheduledFuture<?> dataTask = executor.scheduleAtFixedRate(() -> {
            try {
                if (sentCount[0] < dataCount) {
                    SseEmitter.SseEventBuilder event = SseEmitter.event()
                            .id(String.valueOf(sentCount[0]))
                            .name("data")
                            .data("Data item " + sentCount[0] + ": " + Instant.now());
                    emitter.send(event);
                    sentCount[0]++;
                    log.info("Sent data item {}/{}", sentCount[0], dataCount);
                } else {
                    // All data sent, complete the stream
                    emitter.complete();
                }
            } catch (IOException e) {
                log.info("Client disconnected during data send");
                emitter.completeWithError(e);
            }
        }, 0, 3, TimeUnit.SECONDS);

        // Schedule heartbeats every 1 second
        ScheduledFuture<?> heartbeatTask = executor.scheduleAtFixedRate(() -> {
            try {
                emitter.send(SseEmitter.event().name("heartbeat").data("ping"));
            } catch (IOException e) {
                // Handled by data task
            }
        }, 500, 1, TimeUnit.SECONDS);

        // Cleanup handler
        Runnable cleanup = () -> {
            dataTask.cancel(true);
            heartbeatTask.cancel(true);
            executor.shutdown();
        };

        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());

        return emitter;
    }

    /**
     * StreamingResponseBody with disconnect detection.
     *
     * Monitors the output stream directly for disconnect detection.
     * IOException during write indicates client disconnect.
     *
     * @return StreamingResponseBody with disconnect handling
     */
    @GetMapping("/stream/monitored")
    public StreamingResponseBody monitoredStream() {
        log.info("Starting monitored stream...");

        return outputStream -> {
            try {
                for (int i = 0; i < 100; i++) {
                    String data = "Data chunk " + i + ": " + Instant.now() + "\n";
                    outputStream.write(data.getBytes());
                    outputStream.flush();

                    // Send heartbeat periodically
                    if (i % 10 == 0) {
                        outputStream.write("--- heartbeat ---\n".getBytes());
                        outputStream.flush();
                    }

                    Thread.sleep(500);
                }
            } catch (IOException e) {
                // IOException indicates broken pipe/closed connection
                log.info("Client disconnected: broken pipe detected");
                // Resources released when method returns
            } catch (InterruptedException e) {
                log.error("Stream interrupted", e);
            }
        };
    }

    /**
     * Long-running SSE with configurable parameters.
     *
     * @param heartbeatIntervalSec Interval between heartbeats in seconds
     * @param maxDurationMin Maximum duration of stream in minutes
     * @return SseEmitter with configurable heartbeat
     */
    @GetMapping(value = "/sse/configurable", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter configurableHeartbeat(
            @RequestParam(defaultValue = "5") int heartbeatIntervalSec,
            @RequestParam(defaultValue = "5") int maxDurationMin) {

        log.info("Starting configurable heartbeat: interval={}s, max={}min",
                heartbeatIntervalSec, maxDurationMin);

        // Calculate timeout
        long timeoutMs = maxDurationMin * 60 * 1000L;
        SseEmitter emitter = new SseEmitter(timeoutMs);

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        long startTime = System.currentTimeMillis();

        ScheduledFuture<?> task = executor.scheduleAtFixedRate(() -> {
            try {
                long elapsedSec = (System.currentTimeMillis() - startTime) / 1000;
                SseEmitter.SseEventBuilder event = SseEmitter.event()
                        .name("heartbeat")
                        .data(String.format("ping (uptime: %ds)", elapsedSec));
                emitter.send(event);
            } catch (IOException e) {
                log.info("Client disconnected");
                executor.shutdown();
                emitter.complete();
            }
        }, 0, heartbeatIntervalSec, TimeUnit.SECONDS);

        emitter.onCompletion(() -> {
            task.cancel(true);
            executor.shutdown();
        });

        emitter.onTimeout(() -> {
            log.info("Stream timed out after {} minutes", maxDurationMin);
            task.cancel(true);
            executor.shutdown();
        });

        return emitter;
    }
}
