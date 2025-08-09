package com.financialhub.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financialhub.dto.CreateTransactionRequest;
import com.financialhub.entity.Category;
import com.financialhub.entity.Transaction;
import com.financialhub.repository.CategoryRepository;
import com.financialhub.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TransactionIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    private Category testCategory;
    
    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        categoryRepository.deleteAll();
        
        testCategory = Category.builder()
                .name("Test Category")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
        testCategory = categoryRepository.save(testCategory);
    }
    
    @Test
    void createTransaction_ShouldReturn201_WithValidRequest() throws Exception {
        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .date(LocalDate.now())
                .description("Test Transaction")
                .amount(new BigDecimal("100.00"))
                .categoryId(testCategory.getId())
                .type(Transaction.TransactionType.EXPENSE)
                .source(Transaction.TransactionSource.MANUAL)
                .build();
        
        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Test Transaction"))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.type").value("EXPENSE"));
    }
    
    @Test
    void createTransaction_ShouldReturn400_WithInvalidRequest() throws Exception {
        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .date(LocalDate.now().plusDays(1)) // Future date - invalid
                .description("") // Empty description - invalid
                .amount(new BigDecimal("-100.00")) // Negative amount - invalid
                .categoryId(testCategory.getId())
                .type(Transaction.TransactionType.EXPENSE)
                .build();
        
        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void getAllTransactions_ShouldReturnPagedResults() throws Exception {
        // Create test transaction
        Transaction transaction = Transaction.builder()
                .date(LocalDate.now())
                .description("Test Transaction")
                .amount(new BigDecimal("100.00"))
                .category(testCategory)
                .type(Transaction.TransactionType.EXPENSE)
                .source(Transaction.TransactionSource.MANUAL)
                .build();
        transactionRepository.save(transaction);
        
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].description").value("Test Transaction"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
    
    @Test
    void getTransactionById_ShouldReturn404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/transactions/{id}", java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }
}