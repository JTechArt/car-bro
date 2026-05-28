package com.carbro.shared.infrastructure.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, long[]> ipBuckets = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 5;      // 5 OTP requests per IP per window
    private static final long WINDOW_SECONDS = 300; // 5 minute window

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if ("/api/auth/otp/send".equals(request.getRequestURI()) && "POST".equals(request.getMethod())) {
            String ip = getClientIp(request);
            if (isRateLimited(ip)) {
                log.warn("OTP rate limit exceeded for IP: {}", ip);
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"error\":\"Too many OTP requests. Please wait.\"}");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isRateLimited(String ip) {
        long now = Instant.now().getEpochSecond();
        long[] bucket = ipBuckets.compute(ip, (k, existing) -> {
            if (existing == null || now - existing[1] > WINDOW_SECONDS) {
                return new long[]{1, now};
            }
            existing[0]++;
            return existing;
        });
        return bucket[0] > MAX_REQUESTS;
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
