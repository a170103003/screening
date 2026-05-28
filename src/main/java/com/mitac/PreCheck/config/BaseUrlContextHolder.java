package com.mitac.PreCheck.config;

/**
 * ThreadLocal holder for per-request base URL override.
 * Set by BaseUrlOverrideFilter when X-Base-Url-Key header is present.
 * Cleared after each request to prevent memory leak.
 */
public class BaseUrlContextHolder {

    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    private BaseUrlContextHolder() {}

    public static void set(String baseUrl) {
        CONTEXT.set(baseUrl);
    }

    /** Returns the override URL for this thread, or null if not set. */
    public static String get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
