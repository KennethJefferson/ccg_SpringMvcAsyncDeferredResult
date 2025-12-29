package com.example.asyncdemo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service for e-commerce order processing.
 *
 * Demonstrates async order workflow with multiple steps:
 * 1. Order validation and inventory check
 * 2. Shipping cost calculation
 * 3. Payment processing
 * 4. Confirmation email
 * 5. Inventory update
 *
 * Each step simulates real-world processing delays.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    /**
     * Validate order and check inventory.
     *
     * @param orderRequest Order details
     * @throws RuntimeException if validation fails
     */
    public void validateOrder(Map<String, Object> orderRequest) {
        log.info("Validating order...");
        simulateDelay(500);

        // Simulate validation logic
        if (orderRequest == null || orderRequest.isEmpty()) {
            throw new RuntimeException("Invalid order: empty order data");
        }

        log.info("Order validated successfully");
    }

    /**
     * Calculate shipping costs based on order details.
     *
     * @param orderRequest Order details
     * @return Calculated shipping cost
     */
    public double calculateShipping(Map<String, Object> orderRequest) {
        log.info("Calculating shipping costs...");
        simulateDelay(300);

        // Simulate shipping calculation
        double baseCost = 5.99;
        double weight = Math.random() * 10; // Simulated weight
        double shippingCost = baseCost + (weight * 0.5);

        log.info("Shipping cost calculated: ${}", String.format("%.2f", shippingCost));
        return shippingCost;
    }

    /**
     * Process payment via payment gateway.
     *
     * @param orderRequest Order details (should contain payment info)
     * @return Payment result status
     */
    public String processPayment(Map<String, Object> orderRequest) {
        log.info("Processing payment...");
        simulateDelay(1000); // Payment processing typically takes longer

        // Simulate payment processing
        boolean paymentSuccess = Math.random() > 0.1; // 90% success rate

        if (!paymentSuccess) {
            throw new RuntimeException("Payment processing failed");
        }

        String transactionId = "TXN-" + System.currentTimeMillis();
        log.info("Payment processed successfully: {}", transactionId);
        return transactionId;
    }

    /**
     * Send order confirmation email.
     *
     * @param orderRequest Order details
     */
    public void sendConfirmation(Map<String, Object> orderRequest) {
        log.info("Sending confirmation email...");
        simulateDelay(200);

        // Simulate email sending
        log.info("Confirmation email sent successfully");
    }

    /**
     * Update inventory levels after order.
     *
     * @param orderRequest Order details
     */
    public void updateInventory(Map<String, Object> orderRequest) {
        log.info("Updating inventory...");
        simulateDelay(300);

        // Simulate inventory update
        log.info("Inventory updated successfully");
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
            throw new RuntimeException("Order processing interrupted", e);
        }
    }
}
