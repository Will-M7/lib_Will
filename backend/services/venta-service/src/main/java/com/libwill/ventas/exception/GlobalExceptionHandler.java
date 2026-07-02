package com.libwill.ventas.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class) ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest request) { return build(HttpStatus.NOT_FOUND, List.of(ex.getMessage()), request); }
    @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ApiError> forbidden(AccessDeniedException ex, HttpServletRequest request) { return build(HttpStatus.FORBIDDEN, List.of(ex.getMessage()), request); }
    @ExceptionHandler(BusinessException.class) ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest request) { return build(HttpStatus.BAD_REQUEST, List.of(ex.getMessage()), request); }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField() + ": " + e.getDefaultMessage()).toList(), request);
    }
    @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ApiError> data(DataIntegrityViolationException ex, HttpServletRequest request) { return build(HttpStatus.CONFLICT, List.of("No se pudo guardar la venta por una restriccion de datos"), request); }
    private ResponseEntity<ApiError> build(HttpStatus status, List<String> messages, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), messages, request.getRequestURI()));
    }
}
