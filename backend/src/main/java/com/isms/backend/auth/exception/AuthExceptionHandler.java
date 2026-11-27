package com.isms.backend.auth.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AccountStatusException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.isms.backend.common.exception.ApiErrorResponse;

@RestControllerAdvice(basePackages = "com.isms.backend.auth")
public class AuthExceptionHandler {

    @ExceptionHandler({
        BadCredentialsException.class,
        AccountStatusException.class
    })
    public ResponseEntity<ApiErrorResponse> handleAuthentication(
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiErrorResponse.of(
                        HttpStatus.FORBIDDEN,
                        "Invalid username or password",
                        request.getRequestURI()
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidJson(
            HttpServletRequest request) {

        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "Invalid request body or field value",
                        request.getRequestURI()
                ));
    }
}