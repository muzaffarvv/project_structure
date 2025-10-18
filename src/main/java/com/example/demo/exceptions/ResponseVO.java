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

    private int status = 200;
    private Map<String, String> errors;
    private LocalDateTime timestamp = LocalDateTime.now();
    private T data;

    public ResponseVO(T data) {
        this.data = data;
    }

    public ResponseVO(int status, Map<String, String> errors) {
        this.status = status;
        this.errors = errors;
    }
}
