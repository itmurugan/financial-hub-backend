package com.financialhub.service;

import com.financialhub.dto.CategoryDTO;
import com.financialhub.entity.Category;
import com.financialhub.exception.ResourceNotFoundException;
import com.financialhub.mapper.CategoryMapper;
import com.financialhub.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @Mock
    private CategoryMapper categoryMapper;
    
    @InjectMocks
    private CategoryService categoryService;
    
    private Category category;
    private CategoryDTO categoryDTO;
    
    @BeforeEach
    void setUp() {
        UUID categoryId = UUID.randomUUID();
        
        category = Category.builder()
                .id(categoryId)
                .name("Groceries")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
        
        categoryDTO = CategoryDTO.builder()
                .id(categoryId)
                .name("Groceries")
                .color("#10b981")
                .type(Category.CategoryType.EXPENSE)
                .build();
    }
    
    @Test
    void getAllCategories_ShouldReturnAllCategories() {
        List<Category> categories = List.of(category);
        List<CategoryDTO> expectedDTOs = List.of(categoryDTO);
        
        when(categoryRepository.findAll()).thenReturn(categories);
        when(categoryMapper.toDTOList(categories)).thenReturn(expectedDTOs);
        
        List<CategoryDTO> result = categoryService.getAllCategories();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDTOs, result);
        verify(categoryRepository).findAll();
        verify(categoryMapper).toDTOList(categories);
    }
    
    @Test
    void getCategoryById_ShouldReturnCategory_WhenExists() {
        UUID id = category.getId();
        
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.toDTO(category)).thenReturn(categoryDTO);
        
        CategoryDTO result = categoryService.getCategoryById(id);
        
        assertNotNull(result);
        assertEquals(categoryDTO.getId(), result.getId());
        verify(categoryRepository).findById(id);
        verify(categoryMapper).toDTO(category);
    }
    
    @Test
    void getCategoryById_ShouldThrowException_WhenNotExists() {
        UUID id = UUID.randomUUID();
        
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(id));
        verify(categoryRepository).findById(id);
        verifyNoInteractions(categoryMapper);
    }
    
    @Test
    void createCategory_ShouldReturnCreatedCategory() {
        when(categoryRepository.existsByNameIgnoreCase(categoryDTO.getName())).thenReturn(false);
        when(categoryMapper.toEntity(categoryDTO)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDTO(category)).thenReturn(categoryDTO);
        
        CategoryDTO result = categoryService.createCategory(categoryDTO);
        
        assertNotNull(result);
        assertEquals(categoryDTO.getId(), result.getId());
        verify(categoryRepository).existsByNameIgnoreCase(categoryDTO.getName());
        verify(categoryMapper).toEntity(categoryDTO);
        verify(categoryRepository).save(category);
        verify(categoryMapper).toDTO(category);
    }
    
    @Test
    void createCategory_ShouldThrowException_WhenNameExists() {
        when(categoryRepository.existsByNameIgnoreCase(categoryDTO.getName())).thenReturn(true);
        
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory(categoryDTO));
        verify(categoryRepository).existsByNameIgnoreCase(categoryDTO.getName());
        verifyNoMoreInteractions(categoryRepository);
        verifyNoInteractions(categoryMapper);
    }
    
    @Test
    void updateCategory_ShouldReturnUpdatedCategory() {
        UUID id = category.getId();
        CategoryDTO updateDTO = CategoryDTO.builder()
                .name("Updated Groceries")
                .color("#22c55e")
                .build();
        
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCase(updateDTO.getName())).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDTO(category)).thenReturn(categoryDTO);
        
        CategoryDTO result = categoryService.updateCategory(id, updateDTO);
        
        assertNotNull(result);
        verify(categoryRepository).findById(id);
        verify(categoryMapper).updateEntityFromDTO(updateDTO, category);
        verify(categoryRepository).save(category);
        verify(categoryMapper).toDTO(category);
    }
    
    @Test
    void deleteCategory_ShouldDeleteCategory_WhenNoTransactions() {
        UUID id = category.getId();
        
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.countTransactionsByCategory(id)).thenReturn(0L);
        
        assertDoesNotThrow(() -> categoryService.deleteCategory(id));
        
        verify(categoryRepository).findById(id);
        verify(categoryRepository).countTransactionsByCategory(id);
        verify(categoryRepository).deleteById(id);
    }
    
    @Test
    void deleteCategory_ShouldThrowException_WhenHasTransactions() {
        UUID id = category.getId();
        
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.countTransactionsByCategory(id)).thenReturn(5L);
        
        assertThrows(IllegalStateException.class, () -> categoryService.deleteCategory(id));
        verify(categoryRepository).findById(id);
        verify(categoryRepository).countTransactionsByCategory(id);
        verify(categoryRepository, never()).deleteById(id);
    }
    
    @Test
    void findOrCreateCategory_ShouldReturnExisting_WhenExists() {
        String name = "Groceries";
        Category.CategoryType type = Category.CategoryType.EXPENSE;
        
        when(categoryRepository.findByNameIgnoreCase(name)).thenReturn(Optional.of(category));
        when(categoryMapper.toDTO(category)).thenReturn(categoryDTO);
        
        CategoryDTO result = categoryService.findOrCreateCategory(name, type);
        
        assertNotNull(result);
        assertEquals(categoryDTO.getId(), result.getId());
        verify(categoryRepository).findByNameIgnoreCase(name);
        verify(categoryMapper).toDTO(category);
        verify(categoryRepository, never()).save(any());
    }
    
    @Test
    void findOrCreateCategory_ShouldCreateNew_WhenNotExists() {
        String name = "New Category";
        Category.CategoryType type = Category.CategoryType.EXPENSE;
        
        when(categoryRepository.findByNameIgnoreCase(name)).thenReturn(Optional.empty());
        when(categoryRepository.existsByNameIgnoreCase(name)).thenReturn(false);
        when(categoryMapper.toEntity(any(CategoryDTO.class))).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDTO(category)).thenReturn(categoryDTO);
        
        CategoryDTO result = categoryService.findOrCreateCategory(name, type);
        
        assertNotNull(result);
        verify(categoryRepository).findByNameIgnoreCase(name);
        verify(categoryRepository).existsByNameIgnoreCase(name);
        verify(categoryRepository).save(category);
    }
}