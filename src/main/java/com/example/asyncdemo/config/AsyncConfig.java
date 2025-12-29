package com.example.asyncdemo.config;

import com.example.asyncdemo.interceptor.AsyncLoggingInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.Executor;

/**
 * Configuration for asynchronous request processing in Spring MVC.
 *
 * This configuration:
 * - Sets the default timeout for async requests
 * - Configures a custom ThreadPoolTaskExecutor for Callable execution
 * - Registers async interceptors for logging
 *
 * Key Concepts from Course:
 * - Ensure servlet container supports async operations
 * - Configure thread pools for optimal performance
 * - Set timeouts to avoid indefinite waiting
 */
@Configuration
public class AsyncConfig implements WebMvcConfigurer {

    @Value("${async.executor.core-pool-size:10}")
    private int corePoolSize;

    @Value("${async.executor.max-pool-size:50}")
    private int maxPoolSize;

    @Value("${async.executor.queue-capacity:100}")
    private int queueCapacity;

    @Value("${async.executor.thread-name-prefix:mvc-async-}")
    private String threadNamePrefix;

    @Value("${spring.mvc.async.request-timeout:5000}")
    private long asyncTimeout;

    /**
     * Configure async support for Spring MVC.
     *
     * This method:
     * 1. Sets default timeout for async requests (in milliseconds)
     * 2. Sets custom task executor for Callable execution
     * 3. Registers interceptors for async processing lifecycle
     */
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        // Set default timeout (5 seconds)
        // If an async request takes longer, it will be considered timed out
        configurer.setDefaultTimeout(asyncTimeout);

        // Set custom task executor for handling async requests
        // This replaces the default SimpleAsyncTaskExecutor
        configurer.setTaskExecutor(asyncTaskExecutor());

        // Register interceptors for async processing
        configurer.registerCallableInterceptors(new AsyncLoggingInterceptor());
    }

    /**
     * Create a ThreadPoolTaskExecutor bean for production-grade async processing.
     *
     * Configuration best practices:
     * - corePoolSize: Minimum threads to keep alive
     * - maxPoolSize: Maximum threads in pool
     * - queueCapacity: Queue size before creating new threads
     * - threadNamePrefix: Useful for debugging and monitoring
     */
    @Bean(name = "asyncTaskExecutor")
    public ThreadPoolTaskExecutor asyncTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Core pool size: always maintain at least this many threads
        executor.setCorePoolSize(corePoolSize);

        // Max pool size: maximum threads when queue is full
        executor.setMaxPoolSize(maxPoolSize);

        // Queue capacity: tasks wait here before new threads are created
        executor.setQueueCapacity(queueCapacity);

        // Thread name prefix: helps identify async threads in logs/monitoring
        executor.setThreadNamePrefix(threadNamePrefix);

        // Keep alive: idle threads wait this long before terminating
        executor.setKeepAliveSeconds(60);

        // Allow core threads to time out
        executor.setAllowCoreThreadTimeOut(true);

        // Wait for tasks to complete on shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);

        // Initialize the executor
        executor.initialize();

        return executor;
    }

    /**
     * General purpose async executor for @Async annotated methods.
     */
    @Bean(name = "applicationTaskExecutor")
    public Executor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("app-async-");
        executor.initialize();
        return executor;
    }
}
