package com.example.demo.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
public class ResponseVO<T> {

    private int status;
    private Map<String, String> errors;
    private LocalDateTime timestamp;
    private T data;
    private String source;

    public ResponseVO(T data) {
        this.status = 200;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public ResponseVO(int status, Map<String, String> errors, String source) {
        this.status = status;
        this.errors = errors;
        this.timestamp = LocalDateTime.now();
        this.source = source;
    }
}
