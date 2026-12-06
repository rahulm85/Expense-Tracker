package com.expensetracker.controller;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
  Map<String,String> errors=new LinkedHashMap<>();
  ex.getBindingResult().getFieldErrors().forEach(e->errors.putIfAbsent(e.getField(),e.getDefaultMessage()));
  return ResponseEntity.badRequest().body(Map.of("status",400,"message","Validation failed","errors",errors));
 }
 @ExceptionHandler(HttpMessageNotReadableException.class)
 ResponseEntity<Map<String,Object>> unreadable(HttpMessageNotReadableException ex){
  return ResponseEntity.badRequest().body(Map.of("status",400,"message","Invalid request body, transaction type or date format"));
 }
}