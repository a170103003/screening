package com.mitac.PreCheck.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Reads the optional request header {@code X-Base-Url-Key}:
 * <ul>
 *   <li>"1" (or absent) → use legacy.ws.base-url (production default)</li>
 *   <li>"2"             → use legacy.ws.base-url2 (alternate target)</li>
 * </ul>
 * The resolved URL is stored in {@link BaseUrlContextHolder} for the duration
 * of the request and is cleared in the finally block.
 *
 * Background service calls (APPServer → PreCheck) never send this header,
 * so they always use base-url transparently.
 */
@Component
public class BaseUrlOverrideFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(BaseUrlOverrideFilter.class);
    private static final String HEADER_NAME = "X-Base-Url-Key";

    private final LegacyWsProperties properties;

    public BaseUrlOverrideFilter(LegacyWsProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String key = request.getHeader(HEADER_NAME);
        if ("2".equals(key)) {
            String url2 = properties.getBaseUrl2();
            if (url2 != null && !url2.isBlank()) {
                BaseUrlContextHolder.set(url2);
                log.debug("BaseUrlOverride: key=2, url={}", url2);
            } else {
                log.warn("BaseUrlOverride: key=2 requested but legacy.ws.base-url2 is not set; falling back to base-url");
            }
        }
        try {
            chain.doFilter(request, response);
        } finally {
            BaseUrlContextHolder.clear();
        }
    }
}
