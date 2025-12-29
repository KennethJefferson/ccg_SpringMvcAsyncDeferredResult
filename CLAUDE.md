# CLAUDE.md - AI Assistant Instructions

This file provides guidance for AI assistants working on this Spring MVC Async DeferredResult Demo project.

## Project Overview

This is a Spring Boot 3.2.x project demonstrating asynchronous request processing in Spring MVC. The project covers DeferredResult, Callable, HTTP Streaming (ResponseBodyEmitter, SseEmitter, StreamingResponseBody), Reactive Types (Mono, Flux), Context Propagation, and Disconnect Handling.

## Key Technologies

- **Java 17+**
- **Spring Boot 3.2.x**
- **Spring MVC** (servlet-based, not fully reactive)
- **Spring WebFlux** (for WebClient and reactive type support in MVC)
- **Micrometer Context Propagation** (for ThreadLocal propagation)
- **Maven** (build tool)

## Project Structure

```
src/main/java/com/example/asyncdemo/
├── AsyncDemoApplication.java       # Main entry point
├── config/
│   ├── AsyncConfig.java            # Thread pool and async support
│   ├── WebMvcConfig.java           # MVC configuration
│   └── ContextPropagationConfig.java
├── controller/
│   ├── DeferredResultController.java
│   ├── CallableController.java
│   ├── StreamingController.java
│   ├── ReactiveController.java
│   ├── ContextPropagationController.java
│   └── HeartbeatController.java
├── service/
│   ├── OrderService.java
│   ├── FileProcessingService.java
│   └── ExternalApiService.java
├── interceptor/
│   └── AsyncLoggingInterceptor.java
└── listener/
    └── WebSocketDisconnectListener.java
```

## Important Concepts

### DeferredResult vs Callable

| Aspect | DeferredResult | Callable |
|--------|----------------|----------|
| Use Case | Unpredictable timing | Predictable timing |
| Thread Control | Manual (you spawn thread) | Automatic (Spring manages) |
| Flexibility | High | Moderate |

### Request Processing Flow

1. Request arrives
2. Controller returns async object (DeferredResult/Callable)
3. Servlet thread is released
4. Task executes in background
5. Result set when complete
6. Container dispatches back to MVC
7. Response rendered

## Common Patterns

### DeferredResult Pattern

```java
@GetMapping("/async")
public DeferredResult<String> asyncEndpoint() {
    DeferredResult<String> result = new DeferredResult<>(5000L);

    // Spawn new thread for work
    new Thread(() -> {
        try {
            // Long running task
            result.setResult("Done");
        } catch (Exception e) {
            result.setErrorResult(e.getMessage());
        }
    }).start();

    // Return immediately - thread released
    return result;
}
```

### Callable Pattern

```java
@PostMapping("/process")
public Callable<String> processTask() {
    return () -> {
        // Spring executes this in thread pool
        return "Processed";
    };
}
```

### SSE Streaming Pattern

```java
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public SseEmitter streamData() {
    SseEmitter emitter = new SseEmitter();

    new Thread(() -> {
        try {
            for (int i = 0; i < 10; i++) {
                emitter.send("Data " + i);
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

## Configuration Notes

### Async Support Configuration

```java
@Override
public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
    configurer.setDefaultTimeout(5000);
    configurer.setTaskExecutor(asyncTaskExecutor());
}
```

### Thread Pool Configuration

```java
@Bean
public ThreadPoolTaskExecutor asyncTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(10);
    executor.setMaxPoolSize(50);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("mvc-async-");
    return executor;
}
```

## When Adding New Features

1. **New Async Endpoint**: Follow DeferredResult or Callable patterns
2. **New Streaming Endpoint**: Use appropriate emitter type
3. **External API Calls**: Use WebClient (not RestTemplate for async)
4. **Context Propagation**: Register ThreadLocalAccessors if needed

## Testing Endpoints

Use cURL for quick testing:

```bash
# DeferredResult
curl http://localhost:8080/api/async/deferred

# SSE Streaming
curl http://localhost:8080/api/stream/notifications

# Reactive
curl http://localhost:8080/api/reactive/single
```

## Common Issues

### 1. Timeout Errors
- Check `spring.mvc.async.request-timeout` property
- Check per-request timeout in DeferredResult constructor
- Add timeout handlers with `onTimeout()`

### 2. Thread Pool Exhaustion
- Monitor `executor.pool.size` metrics
- Increase pool size if needed
- Check for thread leaks

### 3. Context Not Propagating
- Ensure Micrometer Context Propagation dependency is present
- Register appropriate ThreadLocalAccessors
- Use `Mono.deferContextual()` for reactive context access

### 4. Client Disconnect Not Detected
- Implement heartbeat mechanism
- Use SSE or WebSocket instead of plain HTTP
- Add periodic ping/pong logic

## Dependencies to Remember

```xml
<!-- Core async support comes with spring-boot-starter-web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- For WebClient and reactive types -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>

<!-- For context propagation -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>context-propagation</artifactId>
</dependency>
```

## Build and Run Commands

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
mvn test

# Package
mvn package
```

## Port

Application runs on port 8080 by default.
