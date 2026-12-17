package com.taskflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(TaskNotFoundException.class) public ResponseEntity<?> notFound(TaskNotFoundException e) { return response(HttpStatus.NOT_FOUND,e.getMessage()); }
    @ExceptionHandler({InvalidTaskRequestException.class, MethodArgumentNotValidException.class}) public ResponseEntity<?> badRequest(Exception e) { return response(HttpStatus.BAD_REQUEST,e.getMessage()); }
    private ResponseEntity<Map<String,Object>> response(HttpStatus status,String message) { return ResponseEntity.status(status).body(Map.of("timestamp",Instant.now(),"status",status.value(),"error",status.getReasonPhrase(),"message",message)); }
}
