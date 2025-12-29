# Usage Guide - Spring MVC Async DeferredResult Demo

This guide provides detailed usage examples for all asynchronous features demonstrated in this project.

## Table of Contents

1. [DeferredResult Usage](#deferredresult-usage)
2. [Callable Usage](#callable-usage)
3. [HTTP Streaming](#http-streaming)
4. [Reactive Types](#reactive-types)
5. [Context Propagation](#context-propagation)
6. [Disconnect Handling](#disconnect-handling)
7. [Configuration Options](#configuration-options)

---

## DeferredResult Usage

### Basic DeferredResult

DeferredResult allows you to return a result to the client asynchronously, freeing the main thread for other requests.

```java
@GetMapping("/deferred")
public DeferredResult<String> asyncTask() {
    DeferredResult<String> deferredResult = new DeferredResult<>(5000L);

    new Thread(() -> {
        try {
            Thread.sleep(3000); // Simulate long-running task
            deferredResult.setResult("Task completed!");
        } catch (InterruptedException e) {
            deferredResult.setErrorResult("Task was interrupted");
        }
    }).start();

    return deferredResult;
}
```

### Testing with cURL

```bash
# Basic DeferredResult
curl -X GET http://localhost:8080/api/async/deferred

# With timeout (will timeout after 5 seconds)
curl -X GET http://localhost:8080/api/async/deferred/timeout
```

### Expected Response

```json
{
    "status": "completed",
    "message": "Task completed successfully",
    "processingTime": "3002ms"
}
```

---

## Callable Usage

### File Upload Processing

Callable is a simpler alternative to DeferredResult where Spring handles thread management.

```java
@PostMapping("/upload")
public Callable<String> processUpload(@RequestParam("file") MultipartFile file) {
    return () -> {
        // Process file in separate thread
        fileProcessingService.process(file);
        return "Upload success!";
    };
}
```

### E-Commerce Order Processing

```java
@PostMapping("/order")
public Callable<OrderResponse> placeOrder(@RequestBody OrderRequest order) {
    return () -> {
        // 1. Validate order and check inventory
        orderService.validateOrder(order);

        // 2. Calculate shipping costs
        double shipping = orderService.calculateShipping(order);

        // 3. Process payment
        PaymentResult payment = orderService.processPayment(order);

        // 4. Send email notification
        orderService.sendConfirmation(order);

        // 5. Update inventory
        orderService.updateInventory(order);

        return new OrderResponse("order_success", order.getId());
    };
}
```

### Testing with cURL

```bash
# File upload
curl -X POST -F "file=@document.pdf" http://localhost:8080/api/async/upload

# Order processing
curl -X POST http://localhost:8080/api/async/order \
    -H "Content-Type: application/json" \
    -d '{"items": [{"productId": "123", "quantity": 2}]}'
```

---

## HTTP Streaming

### ResponseBodyEmitter (Event Streaming)

Use ResponseBodyEmitter to send multiple events or data chunks over time.

```java
@GetMapping("/events")
public ResponseBodyEmitter streamEvents() {
    ResponseBodyEmitter emitter = new ResponseBodyEmitter();

    new Thread(() -> {
        try {
            emitter.send("Event 1\n");
            Thread.sleep(1000);
            emitter.send("Event 2\n");
            Thread.sleep(1000);
            emitter.complete();
        } catch (Exception e) {
            emitter.completeWithError(e);
        }
    }).start();

    return emitter;
}
```

### StreamingResponseBody (File Downloads)

Stream large files or data in chunks without loading everything into memory.

```java
@GetMapping("/download")
public StreamingResponseBody downloadFile() {
    return outputStream -> {
        for (int i = 0; i < 5; i++) {
            String chunk = "Chunk " + i + "\n";
            outputStream.write(chunk.getBytes());
            outputStream.flush();
            Thread.sleep(1000);
        }
    };
}
```

### SseEmitter (Server-Sent Events)

Perfect for real-time notifications, order tracking, and live updates.

```java
@GetMapping(value = "/notifications", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public SseEmitter streamNotifications() {
    SseEmitter emitter = new SseEmitter();

    new Thread(() -> {
        try {
            for (int i = 1; i <= 5; i++) {
                emitter.send("Notification " + i);
                Thread.sleep(1000);
            }
            emitter.complete();
        } catch (Exception e) {
            emitter.completeWithError(e);
        }
    }).start();

    return emitter;
}
```

### Testing HTTP Streaming

```bash
# ResponseBodyEmitter events
curl http://localhost:8080/api/stream/events

# StreamingResponseBody download
curl http://localhost:8080/api/stream/download

# SseEmitter notifications (observe real-time)
curl http://localhost:8080/api/stream/notifications
```

### Expected SSE Output

```
data:Notification 1

data:Notification 2

data:Notification 3

data:Notification 4

data:Notification 5
```

---

## Reactive Types

### Single-Value Response (Mono)

Fetch a single value asynchronously from an external service.

```java
@GetMapping("/single")
public Mono<String> getSingleValue() {
    return webClient.get()
            .uri("/data")
            .retrieve()
            .bodyToMono(String.class);
}
```

### Multi-Value Stream (Flux)

Stream multiple values to the client in real-time.

```java
@GetMapping(value = "/multi", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> streamMessages() {
    return Flux.interval(Duration.ofSeconds(1))
            .map(i -> "Message " + i)
            .take(10);
}
```

### External API Integration

```java
@GetMapping("/external")
public Mono<ExternalData> fetchFromApi() {
    return webClient.get()
            .uri("/api/data")
            .retrieve()
            .bodyToMono(ExternalData.class)
            .onErrorResume(e -> Mono.just(new ExternalData("fallback")));
}
```

### Testing Reactive Endpoints

```bash
# Single value
curl http://localhost:8080/api/reactive/single

# Multi-value stream
curl http://localhost:8080/api/reactive/multi

# External API
curl http://localhost:8080/api/reactive/external
```

---

## Context Propagation

### Locale Context Propagation

Ensure ThreadLocal values like locale settings propagate across async boundaries.

```java
@GetMapping("/async")
public Mono<String> handleAsyncRequest() {
    return Mono.deferContextual(ctx -> {
        Locale locale = LocaleContextHolder.getLocale();
        return Mono.just("Current locale: " + locale);
    });
}
```

### Registration of ThreadLocalAccessors

```java
@Configuration
public class ContextPropagationConfig {

    @PostConstruct
    public void setupContextPropagation() {
        ContextRegistry.getInstance().registerThreadLocalAccessor(
            new LocaleContextThreadLocalAccessor()
        );
        ContextRegistry.getInstance().registerThreadLocalAccessor(
            new RequestAttributesThreadLocalAccessor()
        );
    }
}
```

### Testing with Accept-Language

```bash
# French locale
curl -H "Accept-Language: fr-FR" http://localhost:8080/api/context/async

# Expected: Current locale: fr_FR
```

---

## Disconnect Handling

### SSE with Heartbeat

Detect client disconnects by sending periodic heartbeats.

```java
@GetMapping("/heartbeat")
public SseEmitter sseWithHeartbeat() {
    SseEmitter emitter = new SseEmitter(0L); // No timeout

    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    executor.scheduleAtFixedRate(() -> {
        try {
            emitter.send("heartbeat");
        } catch (Exception e) {
            // Client disconnected
            executor.shutdown();
            emitter.complete();
        }
    }, 0, 5, TimeUnit.SECONDS);

    return emitter;
}
```

### Reactive Streaming with Heartbeat

```java
@GetMapping("/reactive-heartbeat")
public Flux<String> reactiveHeartbeat() {
    return Flux.interval(Duration.ofSeconds(5))
            .map(i -> "heartbeat")
            .doOnCancel(() -> log.info("Client disconnected"))
            .doOnError(e -> log.error("Error: " + e.getMessage()));
}
```

### WebSocket Disconnect Listener

```java
@Component
public class WebSocketDisconnectListener implements ApplicationListener<SessionDisconnectEvent> {

    @Override
    public void onApplicationEvent(SessionDisconnectEvent event) {
        log.info("Client disconnected: " + event.getSessionId());
        // Cleanup resources
    }
}
```

---

## Configuration Options

### AsyncConfig.java

```java
@Configuration
@EnableAsync
public class AsyncConfig implements WebMvcConfigurer {

    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        // Set default timeout (5 seconds)
        configurer.setDefaultTimeout(5000);

        // Set custom task executor
        configurer.setTaskExecutor(asyncTaskExecutor());
    }

    @Bean
    public ThreadPoolTaskExecutor asyncTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("mvc-async-");
        executor.initialize();
        return executor;
    }
}
```

### Thread Pool Best Practices

| Property | Recommended Value | Description |
|----------|-------------------|-------------|
| corePoolSize | 10 | Minimum threads to keep alive |
| maxPoolSize | 50 | Maximum threads in pool |
| queueCapacity | 100 | Queue size before creating new threads |
| keepAliveSeconds | 60 | Time idle threads wait before terminating |

### Timeout Configuration

```java
// Global timeout in application.properties
spring.mvc.async.request-timeout=5000

// Per-request timeout
DeferredResult<String> result = new DeferredResult<>(10000L); // 10 seconds

// With timeout handler
result.onTimeout(() -> result.setErrorResult("Request timed out"));
```

---

## Error Handling

### Global Exception Handler

```java
@RestControllerAdvice
public class AsyncExceptionHandler {

    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<String> handleTimeout(AsyncRequestTimeoutException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Request timed out. Please try again.");
    }
}
```

### DeferredResult Error Handling

```java
DeferredResult<String> result = new DeferredResult<>();

result.onTimeout(() ->
    result.setErrorResult(new TimeoutException("Task timed out")));

result.onError(throwable ->
    log.error("Error during async processing: " + throwable.getMessage()));
```

---

## Performance Monitoring

### Async Logging Interceptor

```java
public class AsyncLoggingInterceptor implements CallableProcessingInterceptor {

    @Override
    public <T> void afterCompletion(NativeWebRequest request, Callable<T> task) {
        log.info("Async request completed from Callable");
    }
}
```

### Metrics with Actuator

Add to `application.properties`:
```properties
management.endpoints.web.exposure.include=health,metrics
management.metrics.tags.application=async-demo
```

Monitor async thread pool metrics:
```bash
curl http://localhost:8080/actuator/metrics/executor.pool.size
```
