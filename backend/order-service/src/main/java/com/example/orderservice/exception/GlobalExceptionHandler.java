package com.example.orderservice.exception;


import com.example.orderservice.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ApiError> error(HttpStatus status, String message, HttpServletRequest request, Map<String,String> errors) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now().toString(), status.value(), message, request.getRequestURI(), errors));
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiError> missing(ResourceNotFoundException ex,HttpServletRequest req) { return error(HttpStatus.NOT_FOUND,ex.getMessage(),req,Map.of()); }
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> invalid(IllegalArgumentException ex,HttpServletRequest req) { return error(HttpStatus.BAD_REQUEST,ex.getMessage(),req,Map.of()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex,HttpServletRequest req) {
        Map<String,String> errors=new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(),e.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST,"Dữ liệu không hợp lệ",req,errors);
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> type(MethodArgumentTypeMismatchException ex,HttpServletRequest req) { return error(HttpStatus.BAD_REQUEST,"Tham số "+ex.getName()+" không đúng kiểu dữ liệu",req,Map.of()); }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> json(HttpMessageNotReadableException ex,HttpServletRequest req) { return error(HttpStatus.BAD_REQUEST,"JSON không hợp lệ hoặc sai kiểu dữ liệu",req,Map.of()); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> conflict(DataIntegrityViolationException ex,HttpServletRequest req) { return error(HttpStatus.CONFLICT,"Dữ liệu trùng lặp, vượt giới hạn hoặc đang được tham chiếu",req,Map.of()); }
    @ExceptionHandler(DependencyException.class)
    ResponseEntity<ApiError> dependency(DependencyException ex,HttpServletRequest req) { return error(ex.getStatus(),ex.getMessage(),req,Map.of()); }
}
