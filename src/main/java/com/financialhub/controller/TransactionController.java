package com.financialhub.controller;

import com.financialhub.dto.CreateTransactionRequest;
import com.financialhub.dto.TransactionDTO;
import com.financialhub.dto.UpdateTransactionRequest;
import com.financialhub.entity.Transaction;
import com.financialhub.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transactions", description = "Transaction management API")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @GetMapping
    @Operation(summary = "Get all transactions", description = "Retrieve paginated list of transactions")
    public ResponseEntity<Page<TransactionDTO>> getAllTransactions(
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        log.info("GET /api/transactions - fetching all transactions");
        Page<TransactionDTO> transactions = transactionService.getAllTransactions(pageable);
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID", description = "Retrieve a specific transaction")
    public ResponseEntity<TransactionDTO> getTransactionById(
            @Parameter(description = "Transaction ID") @PathVariable UUID id) {
        log.info("GET /api/transactions/{} - fetching transaction", id);
        TransactionDTO transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }
    
    @PostMapping
    @Operation(summary = "Create transaction", description = "Create a new transaction")
    public ResponseEntity<TransactionDTO> createTransaction(
            @Valid @RequestBody CreateTransactionRequest request) {
        log.info("POST /api/transactions - creating transaction: {}", request.getDescription());
        TransactionDTO transaction = transactionService.createTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update transaction", description = "Update an existing transaction")
    public ResponseEntity<TransactionDTO> updateTransaction(
            @Parameter(description = "Transaction ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateTransactionRequest request) {
        log.info("PUT /api/transactions/{} - updating transaction", id);
        TransactionDTO transaction = transactionService.updateTransaction(id, request);
        return ResponseEntity.ok(transaction);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete transaction", description = "Delete a transaction")
    public ResponseEntity<Void> deleteTransaction(
            @Parameter(description = "Transaction ID") @PathVariable UUID id) {
        log.info("DELETE /api/transactions/{} - deleting transaction", id);
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search transactions", description = "Search transactions by description or merchant")
    public ResponseEntity<Page<TransactionDTO>> searchTransactions(
            @Parameter(description = "Search term") @RequestParam String q,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        log.info("GET /api/transactions/search?q={}", q);
        Page<TransactionDTO> transactions = transactionService.searchTransactions(q, pageable);
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/filter")
    @Operation(summary = "Filter transactions", description = "Filter transactions by date range and type")
    public ResponseEntity<Page<TransactionDTO>> filterTransactions(
            @Parameter(description = "Start date") @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Transaction type") @RequestParam(required = false) 
            Transaction.TransactionType type,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        
        log.info("GET /api/transactions/filter - startDate: {}, endDate: {}, type: {}", startDate, endDate, type);
        
        Page<TransactionDTO> transactions;
        if (startDate != null && endDate != null) {
            transactions = transactionService.getTransactionsByDateRange(startDate, endDate, pageable);
        } else if (type != null) {
            transactions = transactionService.getTransactionsByType(type, pageable);
        } else {
            transactions = transactionService.getAllTransactions(pageable);
        }
        
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/totals")
    @Operation(summary = "Get transaction totals", description = "Get total amounts by type and date range")
    public ResponseEntity<BigDecimal> getTransactionTotals(
            @Parameter(description = "Transaction type") @RequestParam Transaction.TransactionType type,
            @Parameter(description = "Start date") @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("GET /api/transactions/totals - type: {}, period: {} to {}", type, startDate, endDate);
        BigDecimal total = transactionService.getTotalByTypeAndDateRange(type, startDate, endDate);
        return ResponseEntity.ok(total);
    }
}