package com.financialhub.repository;

import com.financialhub.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    
    Optional<Category> findByNameIgnoreCase(String name);
    
    List<Category> findByType(Category.CategoryType type);
    
    @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Category> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.category.id = :categoryId")
    Long countTransactionsByCategory(@Param("categoryId") UUID categoryId);
    
    boolean existsByNameIgnoreCase(String name);
    
    @Query("SELECT c FROM Category c WHERE c.type = :type ORDER BY c.name ASC")
    List<Category> findByTypeOrderByName(@Param("type") Category.CategoryType type);
}