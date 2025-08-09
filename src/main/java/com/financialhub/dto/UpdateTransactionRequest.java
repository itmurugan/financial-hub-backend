package com.financialhub.dto;

import com.financialhub.entity.Transaction;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTransactionRequest {
    
    @PastOrPresent(message = "Date cannot be in the future")
    private LocalDate date;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Amount must have at most 13 integer digits and 2 decimal places")
    private BigDecimal amount;
    
    private UUID categoryId;
    
    private Transaction.TransactionType type;
    
    @Size(max = 200, message = "Merchant name cannot exceed 200 characters")
    private String merchant;
    
    private Transaction.TransactionSource source;
    
    @Size(max = 100, message = "Original category cannot exceed 100 characters")
    private String originalCategory;
}