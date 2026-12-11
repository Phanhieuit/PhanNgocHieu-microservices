package com.example.orderservice.exception;


import org.springframework.http.HttpStatus;
public class DependencyException extends RuntimeException {
    private final HttpStatus status;
    public DependencyException(HttpStatus status,String message) { super(message); this.status=status; }
    public HttpStatus getStatus() { return status; }
}
