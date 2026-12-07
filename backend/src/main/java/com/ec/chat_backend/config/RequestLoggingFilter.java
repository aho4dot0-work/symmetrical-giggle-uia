package com.ec.chat_backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Logs the method, request URI, remote address, and response status for each HTTP request.
 *
 * <p>The filter runs once per request and logs the response in a {@code finally} block
 * so that failed downstream processing is still observable.
 */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    /** Logger used for inbound request and outbound response summaries. */
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    /**
     * Logs request metadata, delegates to the remaining filter chain, and records the final status.
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain remaining servlet filters and request handler
     * @throws ServletException if downstream servlet processing fails
     * @throws IOException if request or response processing fails
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.info("Incoming request: {} {} from {}", request.getMethod(), request.getRequestURI(), request.getRemoteAddr());
        try {
            filterChain.doFilter(request, response);
        } finally {
            log.info("Outgoing response: {} {} with status {}", request.getMethod(), request.getRequestURI(), response.getStatus());
        }
    }
}
