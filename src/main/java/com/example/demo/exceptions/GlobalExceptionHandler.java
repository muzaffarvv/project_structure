package com.example.demo.exceptions;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseVO<Boolean>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((org.springframework.validation.FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.BAD_REQUEST.value(), errors), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ResponseVO<Boolean>> handleMissingPart(MissingServletRequestPartException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("missingPart", "Required part '" + ex.getRequestPartName() + "' is missing in the request.");

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.BAD_REQUEST.value(), error), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseVO<Boolean>> handleInvalidJson(HttpMessageNotReadableException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("jsonError", "Invalid JSON format. Please check your request body structure.");

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.BAD_REQUEST.value(), error), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({NoSuchElementException.class, EmptyResultDataAccessException.class})
    public ResponseEntity<ResponseVO<Boolean>> handleNotFound(Exception ex) {
        Map<String, String> error = new HashMap<>();
        error.put("notFound", "The requested resource could not be found in the database.");

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.NOT_FOUND.value(), error), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<ResponseVO<Boolean>> handleFileIOException(IOException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("ioError", "An error occurred while reading or writing the file.");

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.INTERNAL_SERVER_ERROR.value(), error), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ResponseVO<Boolean>> handleFileNotFound(FileNotFoundException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("fileNotFound", "The requested file could not be found on the server.");

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.NOT_FOUND.value(), error), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseVO<Boolean>> handleGenericException(Exception ex) {
        Map<String, String> error = new HashMap<>();
        error.put("unexpectedError", "An unexpected error occurred: " + ex.getMessage());

        return new ResponseEntity<>(new ResponseVO<>(HttpStatus.INTERNAL_SERVER_ERROR.value(), error), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
