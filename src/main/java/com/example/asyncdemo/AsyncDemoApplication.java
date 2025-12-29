package com.example.asyncdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Spring MVC Async DeferredResult Demo Application
 *
 * This application demonstrates asynchronous request processing in Spring MVC including:
 * - DeferredResult for async results with manual thread control
 * - Callable for simplified async processing
 * - HTTP Streaming (ResponseBodyEmitter, SseEmitter, StreamingResponseBody)
 * - Reactive Types (Mono, Flux) integration
 * - Context Propagation across async boundaries
 * - Disconnect handling with heartbeat mechanisms
 */
@SpringBootApplication
@EnableAsync
public class AsyncDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AsyncDemoApplication.class, args);
        System.out.println("""

            ╔══════════════════════════════════════════════════════════════╗
            ║     Spring MVC Async DeferredResult Demo                     ║
            ║     Application started successfully!                        ║
            ║                                                              ║
            ║     Endpoints:                                               ║
            ║     - DeferredResult: /api/async/deferred                    ║
            ║     - Callable:       /api/async/order                       ║
            ║     - SSE Streaming:  /api/stream/notifications              ║
            ║     - Reactive:       /api/reactive/single                   ║
            ║     - Context:        /api/context/async                     ║
            ║     - Heartbeat:      /api/heartbeat/sse                     ║
            ║                                                              ║
            ║     Running on: http://localhost:8080                        ║
            ╚══════════════════════════════════════════════════════════════╝
            """);
    }
}
