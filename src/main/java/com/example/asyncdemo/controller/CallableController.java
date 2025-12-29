package com.example.asyncdemo.controller;

import com.example.asyncdemo.service.FileProcessingService;
import com.example.asyncdemo.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * Controller demonstrating Callable for asynchronous request processing.
 *
 * Callable is a simpler alternative to DeferredResult where Spring handles
 * thread management automatically.
 *
 * Key Concepts from Course:
 * - Callable interface represents a task that can return a result
 * - Unlike Runnable, Callable can return a value after execution
 * - Spring spawns a thread to execute the Callable and returns the result when complete
 * - The call() method executes asynchronously in a thread pool
 *
 * DeferredResult vs Callable:
 * - DeferredResult: Unpredictable completion times, manual thread control
 * - Callable: Predictable but long-running tasks, automatic thread management
 *
 * Checklist for Using Callable:
 * 1. Thread Pool Configuration - ensure proper workload handling
 * 2. Error Handling - use @ExceptionHandler for async exceptions
 * 3. Timeout Handling - configure to avoid indefinite waiting
 */
@RestController
@RequestMapping("/api/async")
public class CallableController {

    private static final Logger log = LoggerFactory.getLogger(CallableController.class);

    private final FileProcessingService fileProcessingService;
    private final OrderService orderService;

    public CallableController(FileProcessingService fileProcessingService,
                              OrderService orderService) {
        this.fileProcessingService = fileProcessingService;
        this.orderService = orderService;
    }

    /**
     * File upload processing with Callable.
     *
     * The processUpload method returns a Callable that processes
     * the file in a separate thread.
     *
     * Flow:
     * 1. Controller receives file upload request
     * 2. Returns Callable immediately (servlet thread released)
     * 3. Spring submits Callable to thread pool
     * 4. call() method executes asynchronously
     * 5. Once complete, "Upload success!" returned to client
     *
     * @param file The uploaded file
     * @return Callable that returns processing result
     */
    @PostMapping("/upload")
    public Callable<Map<String, Object>> processUpload(
            @RequestParam("file") MultipartFile file) {

        log.info("Received file upload request: {} ({} bytes) on thread: {}",
                file.getOriginalFilename(),
                file.getSize(),
                Thread.currentThread().getName());

        return () -> {
            log.info("Processing file in thread: {}", Thread.currentThread().getName());

            // Delegate to service for actual processing
            String result = fileProcessingService.processFile(file);

            return Map.of(
                    "status", "success",
                    "message", result,
                    "fileName", file.getOriginalFilename(),
                    "fileSize", file.getSize() + " bytes",
                    "processedBy", Thread.currentThread().getName(),
                    "timestamp", Instant.now().toString()
            );
        };
    }

    /**
     * E-commerce order processing with Callable.
     *
     * Real-world scenario: An e-commerce platform where placing an order
     * involves multiple operations:
     * 1. Validates the order and checks inventory
     * 2. Calculates the shipping costs
     * 3. Processes payment via payment gateway
     * 4. Sends email notifications for confirmation and shipping
     * 5. Updates inventory levels
     *
     * Using Callable, these tasks can be performed asynchronously
     * to improve performance and responsiveness.
     *
     * Benefits:
     * - Website doesn't put everything on hold during processing
     * - Users receive immediate feedback
     * - Efficient resource utilization
     *
     * @param orderRequest The order details
     * @return Callable that returns order processing result
     */
    @PostMapping("/order")
    public Callable<Map<String, Object>> placeOrder(
            @RequestBody Map<String, Object> orderRequest) {

        log.info("Received order request on thread: {}", Thread.currentThread().getName());

        return () -> {
            log.info("Processing order in thread: {}", Thread.currentThread().getName());

            // Step 1: Validate order and check inventory
            log.info("Step 1: Validating order and checking inventory...");
            orderService.validateOrder(orderRequest);

            // Step 2: Calculate shipping costs
            log.info("Step 2: Calculating shipping costs...");
            double shippingCost = orderService.calculateShipping(orderRequest);

            // Step 3: Process payment
            log.info("Step 3: Processing payment...");
            String paymentResult = orderService.processPayment(orderRequest);

            // Step 4: Send email notification
            log.info("Step 4: Sending confirmation email...");
            orderService.sendConfirmation(orderRequest);

            // Step 5: Update inventory
            log.info("Step 5: Updating inventory...");
            orderService.updateInventory(orderRequest);

            // Return order success response
            return Map.of(
                    "status", "order_success",
                    "orderId", "ORD-" + System.currentTimeMillis(),
                    "shippingCost", shippingCost,
                    "paymentResult", paymentResult,
                    "message", "Order placed successfully",
                    "processedBy", Thread.currentThread().getName(),
                    "timestamp", Instant.now().toString()
            );
        };
    }

    /**
     * Simple Callable example demonstrating basic async processing.
     *
     * @return Callable that returns a simple message
     */
    @GetMapping("/callable/simple")
    public Callable<Map<String, Object>> simpleCallable() {
        log.info("Simple callable request on thread: {}", Thread.currentThread().getName());

        return () -> {
            log.info("Executing in thread: {}", Thread.currentThread().getName());

            // Simulate some processing
            Thread.sleep(2000);

            return Map.of(
                    "status", "completed",
                    "message", "Simple callable executed successfully",
                    "servletThread", Thread.currentThread().getName(),
                    "timestamp", Instant.now().toString()
            );
        };
    }

    /**
     * Callable with simulated computation task.
     *
     * Demonstrates handling computationally intensive tasks
     * without blocking the servlet thread.
     *
     * @param iterations Number of iterations for computation
     * @return Callable that returns computation result
     */
    @GetMapping("/callable/compute")
    public Callable<Map<String, Object>> computeTask(
            @RequestParam(defaultValue = "1000000") int iterations) {

        log.info("Compute task requested with {} iterations", iterations);

        return () -> {
            log.info("Computing in thread: {}", Thread.currentThread().getName());
            long startTime = System.currentTimeMillis();

            // Simulate computation
            long result = 0;
            for (int i = 0; i < iterations; i++) {
                result += i;
            }

            long processingTime = System.currentTimeMillis() - startTime;

            return Map.of(
                    "status", "completed",
                    "iterations", iterations,
                    "result", result,
                    "processingTimeMs", processingTime,
                    "processedBy", Thread.currentThread().getName(),
                    "timestamp", Instant.now().toString()
            );
        };
    }

    /**
     * Demonstrates Callable error handling.
     *
     * When an exception occurs in the Callable, it can be handled
     * by @ExceptionHandler at the controller level.
     *
     * @param shouldFail Whether to simulate a failure
     * @return Callable that may throw an exception
     */
    @GetMapping("/callable/error-demo")
    public Callable<Map<String, Object>> errorDemo(
            @RequestParam(defaultValue = "false") boolean shouldFail) {

        log.info("Error demo requested, shouldFail={}", shouldFail);

        return () -> {
            Thread.sleep(1000);

            if (shouldFail) {
                throw new RuntimeException("Simulated error during async processing");
            }

            return Map.of(
                    "status", "success",
                    "message", "Task completed without errors",
                    "timestamp", Instant.now().toString()
            );
        };
    }
}
