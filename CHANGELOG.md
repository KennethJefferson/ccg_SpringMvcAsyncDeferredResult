# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2024-01-01

### Added

#### DeferredResult Support
- `DeferredResultController` with basic async task endpoint
- Timeout handling with configurable durations
- Error result handling for interrupted tasks
- Custom timeout callbacks

#### Callable Support
- `CallableController` for simplified async processing
- File upload processing with Callable
- E-commerce order processing example
- Thread pool configuration for Callable execution

#### HTTP Streaming
- `ResponseBodyEmitter` for incremental event streaming
- `StreamingResponseBody` for large file downloads
- `SseEmitter` for Server-Sent Events (SSE)
- Real-time notification system example

#### Reactive Types Integration
- `Mono` support for single-value async responses
- `Flux` support for multi-value streaming
- `WebClient` integration for non-blocking HTTP calls
- SSE streaming with Flux

#### Context Propagation
- Micrometer Context Propagation integration
- `LocaleContextThreadLocalAccessor` registration
- `RequestAttributesThreadLocalAccessor` registration
- Reactor Context integration with ThreadLocal values

#### Disconnect Handling
- Heartbeat mechanism with SSE
- Reactive streaming with heartbeat using Flux.interval
- WebSocket disconnect listener
- Output stream monitoring for HTTP disconnects

#### Configuration
- `AsyncConfig` with ThreadPoolTaskExecutor
- `WebMvcConfig` with async support configuration
- Configurable timeout settings
- Custom async interceptors

#### Services
- `OrderService` for e-commerce processing
- `FileProcessingService` for upload handling
- `ExternalApiService` with WebClient

#### Infrastructure
- Spring Boot 3.2.x setup
- Maven build configuration
- Application properties with async settings
- Test configuration

### Technical Details

#### Async Configuration
- Default timeout: 5000ms
- Core pool size: 10
- Max pool size: 50
- Queue capacity: 100
- Thread name prefix: "mvc-async-"

#### Supported Servlet Containers
- Tomcat (default)
- Jetty
- Undertow

### Documentation
- Comprehensive README with API documentation
- Detailed USAGE guide with examples
- CLAUDE.md for AI assistant guidance

## [Unreleased]

### Planned
- WebSocket STOMP integration
- Enhanced metrics with Micrometer
- Rate limiting for streaming endpoints
- Caching for external API calls
- Integration tests for all async endpoints
