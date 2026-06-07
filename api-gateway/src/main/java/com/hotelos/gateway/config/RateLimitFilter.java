package com.hotelos.gateway.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class RateLimitFilter implements Filter {

    private final ConcurrentHashMap<String, Queue<Long>> requestTimes = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS_PER_SECOND = 10;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (request instanceof HttpServletRequest httpRequest && response instanceof HttpServletResponse httpResponse) {
            String ip = httpRequest.getRemoteAddr();
            long now = System.currentTimeMillis();

            requestTimes.putIfAbsent(ip, new ConcurrentLinkedQueue<>());
            Queue<Long> times = requestTimes.get(ip);

            // Clean up timestamps older than 1 second (1000 ms)
            while (!times.isEmpty() && now - times.peek() > 1000) {
                times.poll();
            }

            if (times.size() >= MAX_REQUESTS_PER_SECOND) {
                httpResponse.setStatus(429); // Too Many Requests (Security Control)
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write("{\"message\": \"Too many requests. Limit is 10 requests per second.\"}");
                return;
            }

            times.add(now);
        }

        chain.doFilter(request, response);
    }
}
