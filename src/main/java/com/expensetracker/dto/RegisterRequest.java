package com.expensetracker.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(
 @NotBlank @Email @Size(max=254) String email,
 @NotBlank @Size(min=8,max=72,message="Password must contain 8 to 72 characters") String password
){}