package com.example.userapp.security;

import com.example.userapp.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         org.springframework.security.core.AuthenticationException authException) throws IOException {
        // Handles missing/invalid token
        ApiResponse<String> apiResponse = new ApiResponse<>(
                "Invalid or missing token",
                null,
                HttpServletResponse.SC_UNAUTHORIZED
        );
        writeResponse(response, apiResponse, HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       org.springframework.security.access.AccessDeniedException accessDeniedException) throws IOException {
        // Handles insufficient permissions
        ApiResponse<String> apiResponse = new ApiResponse<>(
                "Access denied",
                null,
                HttpServletResponse.SC_FORBIDDEN
        );
        writeResponse(response, apiResponse, HttpServletResponse.SC_FORBIDDEN);
    }

    private void writeResponse(HttpServletResponse response, ApiResponse<String> apiResponse, int status) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}

