package com.expensetracker.dto;
import java.math.BigDecimal;
public record TransactionSummaryResponse(BigDecimal totalIncome,BigDecimal totalExpense,BigDecimal balance){}