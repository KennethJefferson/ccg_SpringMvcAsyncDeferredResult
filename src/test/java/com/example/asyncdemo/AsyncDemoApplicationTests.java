package com.example.asyncdemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the async demo application.
 *
 * Tests cover:
 * - DeferredResult endpoints
 * - Callable endpoints
 * - Streaming endpoints
 * - Reactive endpoints
 * - Context propagation
 */
@SpringBootTest
@AutoConfigureMockMvc
class AsyncDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
        // Application context should load successfully
    }

    /**
     * Test DeferredResult basic endpoint.
     */
    @Test
    void testDeferredResult() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/async/deferred"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"))
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * Test Callable simple endpoint.
     */
    @Test
    void testCallableSimple() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/async/callable/simple"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"));
    }

    /**
     * Test SSE notifications endpoint starts correctly.
     */
    @Test
    void testSseNotificationsStarted() throws Exception {
        mockMvc.perform(get("/api/stream/notifications")
                        .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
                .andExpect(request().asyncStarted());
    }

    /**
     * Test streaming download endpoint starts correctly.
     */
    @Test
    void testStreamingDownload() throws Exception {
        mockMvc.perform(get("/api/stream/download"))
                .andExpect(request().asyncStarted());
    }

    /**
     * Test context propagation with locale.
     */
    @Test
    void testContextPropagationSync() throws Exception {
        mockMvc.perform(get("/api/context/sync")
                        .header("Accept-Language", "fr-FR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locale").exists())
                .andExpect(jsonPath("$.mode").value("synchronous"));
    }

    /**
     * Test localized content endpoint.
     */
    @Test
    void testLocalizedContent() throws Exception {
        mockMvc.perform(get("/api/context/localized")
                        .header("Accept-Language", "es"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.greeting").value("Hola!"));
    }

    /**
     * Test heartbeat SSE endpoint starts correctly.
     */
    @Test
    void testHeartbeatSse() throws Exception {
        mockMvc.perform(get("/api/heartbeat/sse")
                        .accept(MediaType.TEXT_EVENT_STREAM_VALUE))
                .andExpect(request().asyncStarted());
    }

    /**
     * Test order processing with Callable.
     */
    @Test
    void testOrderProcessing() throws Exception {
        String orderJson = "{\"items\":[{\"productId\":\"123\",\"quantity\":2}]}";

        MvcResult mvcResult = mockMvc.perform(post("/api/async/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("order_success"))
                .andExpect(jsonPath("$.orderId").exists());
    }

    /**
     * Test reactive single value endpoint.
     */
    @Test
    void testReactiveSingleValue() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/reactive/single"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    /**
     * Test reactive single with fallback.
     */
    @Test
    void testReactiveWithFallback() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/reactive/single/with-fallback")
                        .param("shouldFail", "true"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("fallback"));
    }

    /**
     * Test computation with Callable.
     */
    @Test
    void testComputeTask() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/async/callable/compute")
                        .param("iterations", "1000"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"))
                .andExpect(jsonPath("$.result").exists());
    }
}
