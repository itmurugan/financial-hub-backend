package com.financialhub.repository;

import com.financialhub.entity.Category;
import com.financialhub.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    
    Page<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    Page<Transaction> findByCategory(Category category, Pageable pageable);
    
    Page<Transaction> findByType(Transaction.TransactionType type, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.date BETWEEN :startDate AND :endDate AND t.type = :type")
    Page<Transaction> findByDateRangeAndType(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate, 
                                           @Param("type") Transaction.TransactionType type, 
                                           Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.category = :category AND t.date BETWEEN :startDate AND :endDate")
    List<Transaction> findByCategoryAndDateRange(@Param("category") Category category, 
                                               @Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type = :type AND t.date BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByTypeAndDateRange(@Param("type") Transaction.TransactionType type, 
                                              @Param("startDate") LocalDate startDate, 
                                              @Param("endDate") LocalDate endDate);
    
    @Query("SELECT t FROM Transaction t WHERE (LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(t.merchant) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Transaction> searchByDescriptionOrMerchant(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT t.category, SUM(t.amount) as total FROM Transaction t WHERE t.type = 'EXPENSE' AND t.date BETWEEN :startDate AND :endDate GROUP BY t.category ORDER BY total DESC")
    List<Object[]> getTopSpendingCategories(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    List<Transaction> findByAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);
    
    List<Transaction> findBySource(Transaction.TransactionSource source);
}