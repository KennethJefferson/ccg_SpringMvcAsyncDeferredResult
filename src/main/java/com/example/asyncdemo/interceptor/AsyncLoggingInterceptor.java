package com.example.asyncdemo.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.async.CallableProcessingInterceptor;

import java.util.concurrent.Callable;

/**
 * Interceptor for async processing lifecycle logging.
 *
 * Spring MVC supports interceptors to hook into the async processing lifecycle.
 * Useful for:
 * - Logging request/response timing
 * - Resource cleanup
 * - Error handling
 * - Monitoring and metrics
 *
 * Key Concepts from Course:
 * - Register interceptors in configureAsyncSupport()
 * - Interceptor methods called at different lifecycle stages
 * - Useful for cross-cutting concerns in async processing
 */
public class AsyncLoggingInterceptor implements CallableProcessingInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AsyncLoggingInterceptor.class);

    /**
     * Called before the Callable is submitted to the executor.
     *
     * @param request The web request
     * @param task    The callable task
     * @param <T>     The result type
     */
    @Override
    public <T> void beforeConcurrentHandling(NativeWebRequest request, Callable<T> task) {
        log.debug("Before concurrent handling - preparing to execute Callable");
    }

    /**
     * Called before the Callable starts executing.
     *
     * @param request The web request
     * @param task    The callable task
     * @param <T>     The result type
     */
    @Override
    public <T> void preProcess(NativeWebRequest request, Callable<T> task) {
        log.info("Async processing started on thread: {}", Thread.currentThread().getName());
    }

    /**
     * Called after the Callable has completed (successfully or with error).
     *
     * @param request The web request
     * @param task    The callable task
     * @param <T>     The result type
     */
    @Override
    public <T> void postProcess(NativeWebRequest request, Callable<T> task,
                                Object concurrentResult) {
        log.info("Async processing completed on thread: {}", Thread.currentThread().getName());

        if (concurrentResult instanceof Throwable) {
            log.error("Async processing resulted in error: {}",
                    ((Throwable) concurrentResult).getMessage());
        }
    }

    /**
     * Called when the async processing is complete and response is about to be committed.
     *
     * @param request The web request
     * @param task    The callable task
     * @param <T>     The result type
     */
    @Override
    public <T> void afterCompletion(NativeWebRequest request, Callable<T> task) {
        log.info("Async request completed from Callable");
    }

    /**
     * Called when a timeout occurs during async processing.
     *
     * @param request The web request
     * @param task    The callable task
     * @param <T>     The result type
     * @return Object to use as the result (null to let normal timeout handling proceed)
     */
    @Override
    public <T> Object handleTimeout(NativeWebRequest request, Callable<T> task) {
        log.warn("Async request timed out!");
        // Return null to let normal timeout handling proceed
        // Or return a custom result to override the timeout behavior
        return null;
    }

    /**
     * Called when an error occurs during async processing.
     *
     * @param request The web request
     * @param task    The callable task
     * @param t       The error that occurred
     * @param <T>     The result type
     * @return Object to use as the result (null to let normal error handling proceed)
     */
    @Override
    public <T> Object handleError(NativeWebRequest request, Callable<T> task, Throwable t) {
        log.error("Async processing error: {}", t.getMessage());
        // Return null to let normal error handling proceed
        return null;
    }
}
