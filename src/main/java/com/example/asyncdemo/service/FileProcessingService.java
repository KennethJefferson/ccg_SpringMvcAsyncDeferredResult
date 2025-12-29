package com.example.asyncdemo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for file processing operations.
 *
 * Demonstrates async file handling:
 * - File validation
 * - Content processing
 * - Storage operations
 *
 * Used with Callable to offload processing to background threads.
 */
@Service
public class FileProcessingService {

    private static final Logger log = LoggerFactory.getLogger(FileProcessingService.class);

    /**
     * Process an uploaded file.
     *
     * @param file The uploaded file
     * @return Processing result message
     */
    public String processFile(MultipartFile file) {
        log.info("Starting file processing: {}", file.getOriginalFilename());

        try {
            // Step 1: Validate file
            validateFile(file);

            // Step 2: Process content
            processContent(file);

            // Step 3: Store file
            storeFile(file);

            log.info("File processing completed: {}", file.getOriginalFilename());
            return "File processed successfully: " + file.getOriginalFilename();

        } catch (Exception e) {
            log.error("Error processing file: {}", e.getMessage());
            throw new RuntimeException("File processing failed: " + e.getMessage(), e);
        }
    }

    /**
     * Validate file properties.
     *
     * @param file File to validate
     */
    private void validateFile(MultipartFile file) {
        log.info("Validating file...");
        simulateDelay(500);

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        if (file.getSize() > 10 * 1024 * 1024) { // 10MB limit
            throw new RuntimeException("File exceeds maximum size limit");
        }

        log.info("File validation passed");
    }

    /**
     * Process file content.
     *
     * @param file File to process
     */
    private void processContent(MultipartFile file) {
        log.info("Processing file content...");
        simulateDelay(1000);

        // Simulate content processing
        // In real app: parse, transform, extract data, etc.

        log.info("Content processing completed");
    }

    /**
     * Store file to storage system.
     *
     * @param file File to store
     */
    private void storeFile(MultipartFile file) {
        log.info("Storing file...");
        simulateDelay(500);

        // Simulate storage operation
        // In real app: save to disk, cloud storage, etc.

        log.info("File stored successfully");
    }

    /**
     * Simulate processing delay.
     *
     * @param milliseconds Delay in milliseconds
     */
    private void simulateDelay(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("File processing interrupted", e);
        }
    }
}
