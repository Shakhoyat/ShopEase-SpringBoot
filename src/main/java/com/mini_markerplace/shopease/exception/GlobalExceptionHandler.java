package com.mini_markerplace.shopease.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    /* ── REST API error helpers ── */

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

    private ResponseEntity<Map<String, Object>> apiError(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    /* ── Exception handlers ── */

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException ex, Model model,
                                 HttpServletRequest request) {
        if (isApiRequest(request)) {
            return apiError(HttpStatus.NOT_FOUND, ex.getMessage());
        }
        model.addAttribute("error", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException ex, Model model,
                                     HttpServletRequest request) {
        if (isApiRequest(request)) {
            return apiError(HttpStatus.FORBIDDEN, "You do not have permission to access this resource.");
        }
        model.addAttribute("error", "You do not have permission to access this resource.");
        return "error/403";
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public Object handleDuplicate(DuplicateResourceException ex, Model model,
                                  HttpServletRequest request) {
        if (isApiRequest(request)) {
            return apiError(HttpStatus.CONFLICT, ex.getMessage());
        }
        model.addAttribute("error", ex.getMessage());
        return "error/400";
    }

    @ExceptionHandler(InsufficientStockException.class)
    public Object handleInsufficientStock(InsufficientStockException ex, Model model,
                                          HttpServletRequest request) {
        if (isApiRequest(request)) {
            return apiError(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        model.addAttribute("error", ex.getMessage());
        return "error/400";
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidation(MethodArgumentNotValidException ex, Model model,
                                   HttpServletRequest request) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        if (isApiRequest(request)) {
            return apiError(HttpStatus.BAD_REQUEST, details);
        }
        model.addAttribute("error", details);
        return "error/400";
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneral(Exception ex, Model model,
                                HttpServletRequest request) {
        if (isApiRequest(request)) {
            return apiError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        }
        model.addAttribute("error", "An unexpected error occurred. Please try again.");
        return "error/500";
    }
}
