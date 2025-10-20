package com.example.demo.exceptions;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    /// 400 - Bean Validation (DTO validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseVO<Void>> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request
    ) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((org.springframework.validation.FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return buildResponse(HttpStatus.BAD_REQUEST, errors, ex, request);
    }

    /// 400 - Hibernate ConstraintViolation (database-level validation)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ResponseVO<Void>> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request
    ) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(v -> errors.put(
                v.getPropertyPath().toString(), v.getMessage()
        ));
        return buildResponse(HttpStatus.BAD_REQUEST, errors, ex, request);
    }

    /// 400 - Missing part in multipart/form-data
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ResponseVO<Void>> handleMissingPart(
            MissingServletRequestPartException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of(
                "missingPart", "Required part '" + ex.getRequestPartName() + "' is missing."
        );
        return buildResponse(HttpStatus.BAD_REQUEST, error, ex, request);
    }

    /// 400 - Invalid JSON structure
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseVO<Void>> handleInvalidJson(
            HttpMessageNotReadableException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("jsonError",
                "Invalid JSON format. Please check your request body.");
        return buildResponse(HttpStatus.BAD_REQUEST, error, ex, request);
    }

    /// 400 - Data integrity (duplicate key, FK constraint)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseVO<Void>> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("dataIntegrity",
                "Database integrity violation. Check unique or foreign key constraints.");
        return buildResponse(HttpStatus.BAD_REQUEST, error, ex, request);
    }

    /// 401 - Invalid login credentials
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ResponseVO<Void>> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("authError", "Invalid username or password.");
        return buildResponse(HttpStatus.UNAUTHORIZED, error, ex, request);
    }

    /// 401 - JWT token expired
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ResponseVO<Void>> handleExpiredJwt(
            ExpiredJwtException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("tokenExpired", "Your session has expired. Please log in again.");
        return buildResponse(HttpStatus.UNAUTHORIZED, error, ex, request);
    }

    /**
     * 401 Unauthorized
     */
    @ExceptionHandler(TokenException.class)
    public ResponseEntity<ResponseVO<String>> handleRefreshTokenException(TokenException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ResponseVO<>(ex.getMessage()));
    }


    /// 403 - Access denied
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseVO<Void>> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("accessDenied", "You do not have permission to access this resource.");
        return buildResponse(HttpStatus.FORBIDDEN, error, ex, request);
    }

    /// 404 - Entity or record not found
    @ExceptionHandler({EntityNotFoundException.class, NoSuchElementException.class, EmptyResultDataAccessException.class})
    public ResponseEntity<ResponseVO<Void>> handleNotFound(
            Exception ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("notFound", "The requested resource could not be found.");
        return buildResponse(HttpStatus.NOT_FOUND, error, ex, request);
    }

    /// 404 - File not found
    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ResponseVO<Void>> handleFileNotFound(
            FileNotFoundException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("fileNotFound", "The requested file could not be found.");
        return buildResponse(HttpStatus.NOT_FOUND, error, ex, request);
    }

    /// 500 - File IO issues
    @ExceptionHandler(IOException.class)
    public ResponseEntity<ResponseVO<Void>> handleFileIOException(
            IOException ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("ioError", "Error while reading or writing a file.");
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, error, ex, request);
    }

    /// 400 - Custom business validation
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ResponseVO<Void>> handleCustomValidation(
            ValidationException ex, HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getErrors(), ex, request);
    }

    /// 500 - Fallback for unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseVO<Void>> handleGenericException(
            Exception ex, HttpServletRequest request
    ) {
        Map<String, String> error = Map.of("unexpectedError", ex.getMessage());
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, error, ex, request);
    }

    private ResponseEntity<ResponseVO<Void>> buildResponse(
            HttpStatus status,
            Object errors,
            Exception ex,
            HttpServletRequest request
    ) {
        String source = getSource(ex, request);
        Map<String, String> errorMap = (errors instanceof Map)
                ? (Map<String, String>) errors
                : Map.of("error", String.valueOf(errors));

        ResponseVO<Void> response = new ResponseVO<>(
                status.value(),
                errorMap,
                LocalDateTime.now(),
                null,
                source
        );

        return ResponseEntity.status(status).body(response);
    }

    private String getSource(Exception ex, HttpServletRequest request) {
        StackTraceElement element = ex.getStackTrace()[0];
        String location = element.getClassName() + "." + element.getMethodName() + "(" + element.getLineNumber() + ")";
        String path = request != null ? " @ " + request.getRequestURI() : "";
        return location + path;
    }
}
