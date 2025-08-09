package com.financialhub.service;

import com.financialhub.dto.CreateTransactionRequest;
import com.financialhub.dto.TransactionDTO;
import com.financialhub.dto.UpdateTransactionRequest;
import com.financialhub.entity.Category;
import com.financialhub.entity.Transaction;
import com.financialhub.exception.ResourceNotFoundException;
import com.financialhub.mapper.TransactionMapper;
import com.financialhub.repository.CategoryRepository;
import com.financialhub.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionMapper transactionMapper;
    
    @Transactional(readOnly = true)
    public Page<TransactionDTO> getAllTransactions(Pageable pageable) {
        log.debug("Fetching all transactions with pagination: {}", pageable);
        return transactionRepository.findAll(pageable)
                .map(transactionMapper::toDTO);
    }
    
    @Transactional(readOnly = true)
    public TransactionDTO getTransactionById(UUID id) {
        log.debug("Fetching transaction by ID: {}", id);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + id));
        return transactionMapper.toDTO(transaction);
    }
    
    public TransactionDTO createTransaction(CreateTransactionRequest request) {
        log.info("Creating new transaction: {}", request.getDescription());
        
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));
        
        Transaction transaction = transactionMapper.toEntity(request);
        transaction.setCategory(category);
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created successfully with ID: {}", savedTransaction.getId());
        
        return transactionMapper.toDTO(savedTransaction);
    }
    
    public TransactionDTO updateTransaction(UUID id, UpdateTransactionRequest request) {
        log.info("Updating transaction with ID: {}", id);
        
        Transaction existingTransaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + id));
        
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));
            existingTransaction.setCategory(category);
        }
        
        transactionMapper.updateEntityFromRequest(request, existingTransaction);
        
        Transaction updatedTransaction = transactionRepository.save(existingTransaction);
        log.info("Transaction updated successfully: {}", updatedTransaction.getId());
        
        return transactionMapper.toDTO(updatedTransaction);
    }
    
    public void deleteTransaction(UUID id) {
        log.info("Deleting transaction with ID: {}", id);
        
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction not found with ID: " + id);
        }
        
        transactionRepository.deleteById(id);
        log.info("Transaction deleted successfully: {}", id);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionDTO> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching transactions between {} and {}", startDate, endDate);
        return transactionRepository.findByDateBetween(startDate, endDate, pageable)
                .map(transactionMapper::toDTO);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionDTO> getTransactionsByType(Transaction.TransactionType type, Pageable pageable) {
        log.debug("Fetching transactions by type: {}", type);
        return transactionRepository.findByType(type, pageable)
                .map(transactionMapper::toDTO);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal getTotalByTypeAndDateRange(Transaction.TransactionType type, LocalDate startDate, LocalDate endDate) {
        log.debug("Calculating total {} for period {} to {}", type, startDate, endDate);
        BigDecimal total = transactionRepository.getTotalAmountByTypeAndDateRange(type, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionDTO> searchTransactions(String searchTerm, Pageable pageable) {
        log.debug("Searching transactions with term: {}", searchTerm);
        return transactionRepository.searchByDescriptionOrMerchant(searchTerm, pageable)
                .map(transactionMapper::toDTO);
    }
}