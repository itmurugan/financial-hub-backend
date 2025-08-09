package com.financialhub.dto;

import com.financialhub.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private UUID id;
    private LocalDate date;
    private String description;
    private BigDecimal amount;
    private CategoryDTO category;
    private Transaction.TransactionType type;
    private String merchant;
    private Transaction.TransactionSource source;
    private String originalCategory;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}