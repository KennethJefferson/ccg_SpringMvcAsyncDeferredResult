# Spring MVC Async DeferredResult Demo

A comprehensive Spring MVC application demonstrating asynchronous request processing using DeferredResult, Callable, HTTP Streaming (ResponseBodyEmitter, SseEmitter, StreamingResponseBody), and Reactive Types (Mono, Flux).

## Overview

This project covers all aspects of asynchronous request processing in Spring MVC as taught in the "Complete Guide to Spring MVC" course, Section 8: Asynchronous Requests.

### Key Features

- **DeferredResult** - Handle long-running tasks without blocking the main thread
- **Callable** - Simple async task execution with thread pool management
- **ResponseBodyEmitter** - Stream multiple events to clients incrementally
- **SseEmitter** - Server-Sent Events for real-time updates
- **StreamingResponseBody** - Stream large files or data chunks
- **Reactive Types** - Mono and Flux integration with WebClient
- **Context Propagation** - ThreadLocal value propagation across async boundaries
- **Disconnect Handling** - Heartbeat mechanisms and WebSocket support
- **Timeout Configuration** - Global and per-request timeout management

## Tech Stack

- Java 17+
- Spring Boot 3.2.x
- Spring MVC
- Spring WebFlux (for WebClient and Reactive Types)
- Micrometer Context Propagation
- Maven

## Prerequisites

- JDK 17 or higher
- Maven 3.8+
- IDE (IntelliJ IDEA, Eclipse, or VS Code with Java extensions)

## Quick Start

### 1. Clone and Build

```bash
cd Project_SpringMvcAsyncDeferredResult
mvn clean install
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

Or run the `AsyncDemoApplication` class directly from your IDE.

### 3. Access the Application

The application runs on `http://localhost:8080`

## API Endpoints

### DeferredResult Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/async/deferred` | Long-running task with DeferredResult |
| GET | `/api/async/deferred/timeout` | DeferredResult with custom timeout |

### Callable Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/async/upload` | File upload with Callable |
| POST | `/api/async/order` | E-commerce order processing |

### Streaming Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/stream/events` | ResponseBodyEmitter events |
| GET | `/api/stream/download` | StreamingResponseBody file download |
| GET | `/api/stream/notifications` | SseEmitter real-time notifications |

### Reactive Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reactive/single` | Single value with Mono |
| GET | `/api/reactive/multi` | Multiple values with Flux (SSE) |
| GET | `/api/reactive/external` | External API call with WebClient |

### Context Propagation Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/context/async` | Locale context propagation demo |

### Heartbeat/Disconnect Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/heartbeat/sse` | SSE with heartbeat mechanism |
| GET | `/api/heartbeat/reactive` | Reactive streaming with heartbeat |

## Project Structure

```
src/main/java/com/example/asyncdemo/
├── AsyncDemoApplication.java
├── config/
│   ├── AsyncConfig.java              # Async support configuration
│   ├── WebMvcConfig.java             # MVC configuration
│   └── ContextPropagationConfig.java # Micrometer context setup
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

## Configuration

### application.properties

```properties
# Server Configuration
server.port=8080

# Async Configuration
spring.mvc.async.request-timeout=5000

# Thread Pool Configuration
async.executor.core-pool-size=10
async.executor.max-pool-size=50
async.executor.queue-capacity=100

# Logging
logging.level.com.example.asyncdemo=DEBUG
```

## Use Cases Demonstrated

### 1. File Uploads and Processing
Process large file uploads without blocking the main thread, notifying clients once processing completes.

### 2. Long-Running Background Tasks
Offload tasks like sending emails or generating reports to background threads.

### 3. Real-Time Updates
Push updates for stock tickers, chat applications, or live dashboards using SSE.

### 4. External Service Integration
Fetch data from slow or unreliable external APIs without blocking the server.

### 5. E-Commerce Order Processing
Handle order validation, inventory checks, payment processing, and notifications asynchronously.

## Testing

### Run Tests
```bash
mvn test
```

### Manual Testing with cURL

```bash
# Test DeferredResult
curl http://localhost:8080/api/async/deferred

# Test SSE Streaming
curl http://localhost:8080/api/stream/notifications

# Test File Download Streaming
curl http://localhost:8080/api/stream/download

# Test Reactive Single Value
curl http://localhost:8080/api/reactive/single
```

## Key Concepts

### DeferredResult vs Callable

| Feature | DeferredResult | Callable |
|---------|----------------|----------|
| Use Case | Unpredictable completion times | Predictable but long-running |
| Thread Management | Manual | Automatic (Spring handles) |
| Flexibility | More control | Simpler API |

### Request Processing Workflow

1. **Request Arrival** - Client sends HTTP request
2. **Controller Invocation** - Spring routes to controller method
3. **Async Handling** - Servlet container detects async return value
4. **Background Processing** - Task executes in separate thread
5. **Result Setting** - Result set on DeferredResult or returned from Callable
6. **Dispatch to Container** - Servlet container notified of completion
7. **Response Rendering** - Spring MVC renders response to client

## Benefits

- **Improved Scalability** - Free server threads during long operations
- **Non-Blocking Operations** - Handle more concurrent requests
- **Real-Time Updates** - Push data to clients as it becomes available
- **Efficient Resource Utilization** - Optimize thread pool usage
- **Timeout Handling** - Prevent indefinite waits

## References

- [Spring MVC Async Documentation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html)
- [Spring WebFlux Documentation](https://docs.spring.io/spring-framework/reference/web/webflux.html)
- [Micrometer Context Propagation](https://micrometer.io/docs/contextPropagation)

## License

This project is for educational purposes as part of the "Complete Guide to Spring MVC" course.
