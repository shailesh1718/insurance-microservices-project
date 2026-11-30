package com.shailesh.authservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {

    @Value("${internal.api.key}")
    private String internalApiKey;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String requestUri = request.getRequestURI();

        if (requestUri.equals("/api/auth/customer-association") || requestUri.startsWith("/api/auth/customer/")) {

            String providedApiKey = request.getHeader("X-Internal-API-Key");

            if (!internalApiKey.equals(providedApiKey)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or missing internal API key");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}