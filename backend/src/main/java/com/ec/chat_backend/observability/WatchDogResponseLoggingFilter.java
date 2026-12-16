package com.ec.chat_backend.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Captures Backend HTTP response bodies and sends response observations to WatchDog.
 *
 * <p>The wrapper streams bytes to the original client and retains only the configured
 * bounded sample for logging. The filter does not inspect or log request bodies.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class WatchDogResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(WatchDogResponseLoggingFilter.class);

    private final WatchDog watchDog;

    /**
     * Creates the response logging filter.
     *
     * @param watchDog file-backed response logger
     */
    public WatchDogResponseLoggingFilter(WatchDog watchDog) {
        this.watchDog = watchDog;
    }

    /**
     * Streams the response unchanged while recording response metadata and a bounded body sample.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain remaining servlet filters and request handler
     * @throws ServletException if downstream servlet processing fails
     * @throws IOException if response streaming fails
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (!watchDog.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        WatchDogResponseCaptureWrapper wrapped =
                new WatchDogResponseCaptureWrapper(response, watchDog.maxBodyBytes());
        long started = System.nanoTime();
        boolean completed = false;
        try {
            filterChain.doFilter(request, wrapped);
            completed = true;
        } finally {
            try {
                if (completed && !request.isAsyncStarted()) {
                    wrapped.flushCaptured();
                }
            } catch (IOException exception) {
                log.warn("Could not flush the captured Backend response before WatchDog logging", exception);
            }
            watchDog.logResponse(request, wrapped, System.nanoTime() - started);
        }
    }
}
