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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    
    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @Mock
    private TransactionMapper transactionMapper;
    
    @InjectMocks
    private TransactionService transactionService;
    
    private Transaction transaction;
    private TransactionDTO transactionDTO;
    private Category category;
    private CreateTransactionRequest createRequest;
    private UpdateTransactionRequest updateRequest;
    
    @BeforeEach
    void setUp() {
        UUID transactionId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        
        category = Category.builder()
                .id(categoryId)
                .name("Groceries")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
        
        transaction = Transaction.builder()
                .id(transactionId)
                .date(LocalDate.now())
                .description("Test Transaction")
                .amount(new BigDecimal("100.00"))
                .category(category)
                .type(Transaction.TransactionType.EXPENSE)
                .source(Transaction.TransactionSource.MANUAL)
                .build();
        
        transactionDTO = TransactionDTO.builder()
                .id(transactionId)
                .date(LocalDate.now())
                .description("Test Transaction")
                .amount(new BigDecimal("100.00"))
                .type(Transaction.TransactionType.EXPENSE)
                .source(Transaction.TransactionSource.MANUAL)
                .build();
        
        createRequest = CreateTransactionRequest.builder()
                .date(LocalDate.now())
                .description("Test Transaction")
                .amount(new BigDecimal("100.00"))
                .categoryId(categoryId)
                .type(Transaction.TransactionType.EXPENSE)
                .source(Transaction.TransactionSource.MANUAL)
                .build();
        
        updateRequest = UpdateTransactionRequest.builder()
                .description("Updated Transaction")
                .amount(new BigDecimal("150.00"))
                .build();
    }
    
    @Test
    void getAllTransactions_ShouldReturnPagedTransactions() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Transaction> transactionPage = new PageImpl<>(List.of(transaction));
        Page<TransactionDTO> expectedPage = new PageImpl<>(List.of(transactionDTO));
        
        when(transactionRepository.findAll(pageable)).thenReturn(transactionPage);
        when(transactionMapper.toDTO(transaction)).thenReturn(transactionDTO);
        
        Page<TransactionDTO> result = transactionService.getAllTransactions(pageable);
        
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(transactionRepository).findAll(pageable);
        verify(transactionMapper).toDTO(transaction);
    }
    
    @Test
    void getTransactionById_ShouldReturnTransaction_WhenExists() {
        UUID id = transaction.getId();
        
        when(transactionRepository.findById(id)).thenReturn(Optional.of(transaction));
        when(transactionMapper.toDTO(transaction)).thenReturn(transactionDTO);
        
        TransactionDTO result = transactionService.getTransactionById(id);
        
        assertNotNull(result);
        assertEquals(transactionDTO.getId(), result.getId());
        verify(transactionRepository).findById(id);
        verify(transactionMapper).toDTO(transaction);
    }
    
    @Test
    void getTransactionById_ShouldThrowException_WhenNotExists() {
        UUID id = UUID.randomUUID();
        
        when(transactionRepository.findById(id)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> transactionService.getTransactionById(id));
        verify(transactionRepository).findById(id);
        verifyNoInteractions(transactionMapper);
    }
    
    @Test
    void createTransaction_ShouldReturnCreatedTransaction() {
        when(categoryRepository.findById(createRequest.getCategoryId())).thenReturn(Optional.of(category));
        when(transactionMapper.toEntity(createRequest)).thenReturn(transaction);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toDTO(transaction)).thenReturn(transactionDTO);
        
        TransactionDTO result = transactionService.createTransaction(createRequest);
        
        assertNotNull(result);
        assertEquals(transactionDTO.getId(), result.getId());
        verify(categoryRepository).findById(createRequest.getCategoryId());
        verify(transactionMapper).toEntity(createRequest);
        verify(transactionRepository).save(any(Transaction.class));
        verify(transactionMapper).toDTO(transaction);
    }
    
    @Test
    void createTransaction_ShouldThrowException_WhenCategoryNotFound() {
        when(categoryRepository.findById(createRequest.getCategoryId())).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> transactionService.createTransaction(createRequest));
        verify(categoryRepository).findById(createRequest.getCategoryId());
        verifyNoInteractions(transactionMapper);
        verifyNoInteractions(transactionRepository);
    }
    
    @Test
    void updateTransaction_ShouldReturnUpdatedTransaction() {
        UUID id = transaction.getId();
        
        when(transactionRepository.findById(id)).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(transaction)).thenReturn(transaction);
        when(transactionMapper.toDTO(transaction)).thenReturn(transactionDTO);
        
        TransactionDTO result = transactionService.updateTransaction(id, updateRequest);
        
        assertNotNull(result);
        verify(transactionRepository).findById(id);
        verify(transactionMapper).updateEntityFromRequest(updateRequest, transaction);
        verify(transactionRepository).save(transaction);
        verify(transactionMapper).toDTO(transaction);
    }
    
    @Test
    void deleteTransaction_ShouldDeleteTransaction_WhenExists() {
        UUID id = transaction.getId();
        
        when(transactionRepository.existsById(id)).thenReturn(true);
        
        assertDoesNotThrow(() -> transactionService.deleteTransaction(id));
        
        verify(transactionRepository).existsById(id);
        verify(transactionRepository).deleteById(id);
    }
    
    @Test
    void deleteTransaction_ShouldThrowException_WhenNotExists() {
        UUID id = UUID.randomUUID();
        
        when(transactionRepository.existsById(id)).thenReturn(false);
        
        assertThrows(ResourceNotFoundException.class, () -> transactionService.deleteTransaction(id));
        verify(transactionRepository).existsById(id);
        verify(transactionRepository, never()).deleteById(id);
    }
    
    @Test
    void getTotalByTypeAndDateRange_ShouldReturnTotal() {
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        BigDecimal expectedTotal = new BigDecimal("500.00");
        
        when(transactionRepository.getTotalAmountByTypeAndDateRange(Transaction.TransactionType.EXPENSE, startDate, endDate))
                .thenReturn(expectedTotal);
        
        BigDecimal result = transactionService.getTotalByTypeAndDateRange(Transaction.TransactionType.EXPENSE, startDate, endDate);
        
        assertEquals(expectedTotal, result);
        verify(transactionRepository).getTotalAmountByTypeAndDateRange(Transaction.TransactionType.EXPENSE, startDate, endDate);
    }
    
    @Test
    void getTotalByTypeAndDateRange_ShouldReturnZero_WhenNoTransactions() {
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        
        when(transactionRepository.getTotalAmountByTypeAndDateRange(Transaction.TransactionType.EXPENSE, startDate, endDate))
                .thenReturn(null);
        
        BigDecimal result = transactionService.getTotalByTypeAndDateRange(Transaction.TransactionType.EXPENSE, startDate, endDate);
        
        assertEquals(BigDecimal.ZERO, result);
        verify(transactionRepository).getTotalAmountByTypeAndDateRange(Transaction.TransactionType.EXPENSE, startDate, endDate);
    }
}