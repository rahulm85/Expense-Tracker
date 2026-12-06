package com.expensetracker.dto;
import com.expensetracker.model.TransactionType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record TransactionRequest(
 @NotBlank(message="Description is required") @Size(max=100,message="Description must not exceed 100 characters") String description,
 @NotNull(message="Amount is required") @DecimalMin(value="0.01",message="Amount must be greater than zero")
 @Digits(integer=8,fraction=2,message="Amount can have up to 8 integer digits and 2 decimal places") BigDecimal amount,
 @NotNull(message="Transaction type is required") TransactionType type,
 @PastOrPresent(message="Transaction date cannot be in the future")
 @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss") LocalDateTime transactionDate
){}