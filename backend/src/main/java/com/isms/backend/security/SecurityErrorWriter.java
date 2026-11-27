package com.isms.backend.security;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;

import com.isms.backend.common.exception.ApiErrorResponse;

import tools.jackson.databind.json.JsonMapper;

public final class SecurityErrorWriter {

    private static final JsonMapper mapper =
            JsonMapper.builder().build();

    private SecurityErrorWriter() {
    }

    public static void write(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String message) throws IOException {

        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ApiErrorResponse error = ApiErrorResponse.of(
                status,
                message,
                request.getRequestURI()
        );

        response.getWriter().write(
                mapper.writeValueAsString(error)
        );
    }
}