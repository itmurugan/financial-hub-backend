package com.financialhub.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financialhub.dto.CategoryDTO;
import com.financialhub.entity.Category;
import com.financialhub.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
    }
    
    @Test
    void createCategory_ShouldReturn201_WithValidRequest() throws Exception {
        CategoryDTO request = CategoryDTO.builder()
                .name("Food & Dining")
                .color("#ef4444")
                .type(Category.CategoryType.EXPENSE)
                .build();
        
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Food & Dining"))
                .andExpect(jsonPath("$.color").value("#ef4444"))
                .andExpect(jsonPath("$.type").value("EXPENSE"));
    }
    
    
    @Test
    void getAllCategories_ShouldReturnList() throws Exception {
        Category category = Category.builder()
                .name("Test Category")
                .color("#10b981")
                .type(Category.CategoryType.INCOME)
                .build();
        categoryRepository.save(category);
        
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Category"))
                .andExpect(jsonPath("$[0].type").value("INCOME"));
    }
    
    @Test
    void getCategoryById_ShouldReturn200_WithExistingCategory() throws Exception {
        Category category = Category.builder()
                .name("Test Category")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
        category = categoryRepository.save(category);
        
        mockMvc.perform(get("/api/categories/{id}", category.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Category"))
                .andExpect(jsonPath("$.id").value(category.getId().toString()));
    }
    
    @Test
    void getCategoryById_ShouldReturn404_WithNonExistentCategory() throws Exception {
        mockMvc.perform(get("/api/categories/{id}", java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }
    
    @Test
    void updateCategory_ShouldReturn200_WithValidRequest() throws Exception {
        Category category = Category.builder()
                .name("Original Name")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
        category = categoryRepository.save(category);
        
        CategoryDTO updateRequest = CategoryDTO.builder()
                .name("Updated Name")
                .color("#f59e0b")
                .type(Category.CategoryType.INCOME)
                .build();
        
        mockMvc.perform(put("/api/categories/{id}", category.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.color").value("#f59e0b"))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }
    
    @Test
    void deleteCategory_ShouldReturn204_WithExistingCategory() throws Exception {
        Category category = Category.builder()
                .name("To Delete")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
        category = categoryRepository.save(category);
        
        mockMvc.perform(delete("/api/categories/{id}", category.getId()))
                .andExpect(status().isNoContent());
        
        // Verify category is deleted
        mockMvc.perform(get("/api/categories/{id}", category.getId()))
                .andExpect(status().isNotFound());
    }
}