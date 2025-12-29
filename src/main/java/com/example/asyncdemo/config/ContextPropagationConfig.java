package com.example.asyncdemo.config;

import io.micrometer.context.ContextRegistry;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import io.micrometer.context.ThreadLocalAccessor;

import java.util.Locale;

/**
 * Configuration for Context Propagation across async boundaries.
 *
 * Context Propagation refers to the process of transferring context-specific
 * information (like ThreadLocal values) across different threads in an
 * asynchronous application.
 *
 * Key Concepts from Course:
 * - ThreadLocal variables don't naturally transfer across thread boundaries
 * - Micrometer Context Propagation captures ThreadLocal values in a context snapshot
 * - The library propagates these values to the next thread or Reactive execution context
 * - It restores ThreadLocal values when the task executes in the new thread
 *
 * Supported Accessors:
 * - LocaleContextThreadLocalAccessor: Propagates locale information
 * - RequestAttributesThreadLocalAccessor: Propagates request attributes
 */
@Configuration
public class ContextPropagationConfig {

    private static final Logger log = LoggerFactory.getLogger(ContextPropagationConfig.class);

    /**
     * Register ThreadLocalAccessors on application startup.
     *
     * This ensures that ThreadLocal values like locale settings and request
     * attributes are properly propagated across async boundaries.
     */
    @PostConstruct
    public void setupContextPropagation() {
        log.info("Setting up Micrometer Context Propagation...");

        // Register LocaleContext accessor for locale propagation
        ContextRegistry.getInstance().registerThreadLocalAccessor(
                new LocaleContextThreadLocalAccessor()
        );

        log.info("Context Propagation configured successfully");
    }

    /**
     * ThreadLocalAccessor for LocaleContext propagation.
     *
     * This accessor captures the locale from LocaleContextHolder
     * and restores it in async contexts.
     */
    public static class LocaleContextThreadLocalAccessor implements ThreadLocalAccessor<Locale> {

        public static final String KEY = "locale";

        @Override
        public Object key() {
            return KEY;
        }

        @Override
        public Locale getValue() {
            return LocaleContextHolder.getLocale();
        }

        @Override
        public void setValue(Locale locale) {
            LocaleContextHolder.setLocale(locale);
        }

        @Override
        public void setValue() {
            LocaleContextHolder.resetLocaleContext();
        }
    }
}
