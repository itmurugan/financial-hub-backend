package com.financialhub.service;

import com.financialhub.dto.CategoryDTO;
import com.financialhub.entity.Category;
import com.financialhub.exception.ResourceNotFoundException;
import com.financialhub.mapper.CategoryMapper;
import com.financialhub.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        log.debug("Fetching all categories");
        List<Category> categories = categoryRepository.findAll();
        return categoryMapper.toDTOList(categories);
    }
    
    @Transactional(readOnly = true)
    public CategoryDTO getCategoryById(UUID id) {
        log.debug("Fetching category by ID: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        return categoryMapper.toDTO(category);
    }
    
    @Transactional(readOnly = true)
    public List<CategoryDTO> getCategoriesByType(Category.CategoryType type) {
        log.debug("Fetching categories by type: {}", type);
        List<Category> categories = categoryRepository.findByTypeOrderByName(type);
        return categoryMapper.toDTOList(categories);
    }
    
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        log.info("Creating new category: {}", categoryDTO.getName());
        
        if (categoryRepository.existsByNameIgnoreCase(categoryDTO.getName())) {
            throw new IllegalArgumentException("Category with name '" + categoryDTO.getName() + "' already exists");
        }
        
        Category category = categoryMapper.toEntity(categoryDTO);
        Category savedCategory = categoryRepository.save(category);
        log.info("Category created successfully with ID: {}", savedCategory.getId());
        
        return categoryMapper.toDTO(savedCategory);
    }
    
    public CategoryDTO updateCategory(UUID id, CategoryDTO categoryDTO) {
        log.info("Updating category with ID: {}", id);
        
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        
        if (categoryDTO.getName() != null && !categoryDTO.getName().equals(existingCategory.getName())) {
            if (categoryRepository.existsByNameIgnoreCase(categoryDTO.getName())) {
                throw new IllegalArgumentException("Category with name '" + categoryDTO.getName() + "' already exists");
            }
        }
        
        categoryMapper.updateEntityFromDTO(categoryDTO, existingCategory);
        
        Category updatedCategory = categoryRepository.save(existingCategory);
        log.info("Category updated successfully: {}", updatedCategory.getId());
        
        return categoryMapper.toDTO(updatedCategory);
    }
    
    public void deleteCategory(UUID id) {
        log.info("Deleting category with ID: {}", id);
        
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        
        Long transactionCount = categoryRepository.countTransactionsByCategory(id);
        if (transactionCount > 0) {
            throw new IllegalStateException("Cannot delete category with existing transactions. Found " + transactionCount + " transactions.");
        }
        
        categoryRepository.deleteById(id);
        log.info("Category deleted successfully: {}", id);
    }
    
    @Transactional(readOnly = true)
    public CategoryDTO findOrCreateCategory(String name, Category.CategoryType type) {
        log.debug("Finding or creating category: {} of type: {}", name, type);
        
        return categoryRepository.findByNameIgnoreCase(name)
                .map(categoryMapper::toDTO)
                .orElseGet(() -> {
                    log.info("Category '{}' not found, creating new category", name);
                    CategoryDTO newCategory = CategoryDTO.builder()
                            .name(name)
                            .type(type)
                            .color(getDefaultColorForType(type))
                            .build();
                    return createCategory(newCategory);
                });
    }
    
    private String getDefaultColorForType(Category.CategoryType type) {
        return type == Category.CategoryType.INCOME ? "#22c55e" : "#6b7280";
    }
}