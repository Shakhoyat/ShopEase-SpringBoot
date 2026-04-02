package com.mini_markerplace.shopease.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String PROBLEM_TYPE_BASE = "https://shopease.example.com/problems/";

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

    /** Build an RFC 7807 ProblemDetail response. */
    private ResponseEntity<ProblemDetail> problemResponse(HttpStatus status, String type,
                                                           String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(PROBLEM_TYPE_BASE + type));
        problem.setTitle(title);
        problem.setProperty("timestamp", Instant.now());
        return ResponseEntity.status(status).body(problem);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException ex, Model model,
                                 HttpServletRequest request) {
        if (isApiRequest(request)) {
            return problemResponse(HttpStatus.NOT_FOUND, "not-found", "Resource Not Found", ex.getMessage());
        }
        model.addAttribute("error", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException ex, Model model,
                                     HttpServletRequest request) {
        if (isApiRequest(request)) {
            return problemResponse(HttpStatus.FORBIDDEN, "forbidden", "Access Denied",
                    "You do not have permission to access this resource.");
        }
        model.addAttribute("error", "You do not have permission to access this resource.");
        return "error/403";
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public Object handleDuplicate(DuplicateResourceException ex, Model model,
                                  HttpServletRequest request) {
        if (isApiRequest(request)) {
            return problemResponse(HttpStatus.CONFLICT, "conflict", "Duplicate Resource", ex.getMessage());
        }
        model.addAttribute("error", ex.getMessage());
        return "error/400";
    }

    @ExceptionHandler(InsufficientStockException.class)
    public Object handleInsufficientStock(InsufficientStockException ex, Model model,
                                          HttpServletRequest request) {
        if (isApiRequest(request)) {
            return problemResponse(HttpStatus.BAD_REQUEST, "insufficient-stock", "Insufficient Stock", ex.getMessage());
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
            return problemResponse(HttpStatus.BAD_REQUEST, "validation-error", "Validation Failed", details);
        }
        model.addAttribute("error", details);
        return "error/400";
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneral(Exception ex, Model model,
                                HttpServletRequest request) {
        if (isApiRequest(request)) {
            return problemResponse(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error",
                    "Internal Server Error", "An unexpected error occurred.");
        }
        model.addAttribute("error", "An unexpected error occurred. Please try again.");
        return "error/500";
    }
}
