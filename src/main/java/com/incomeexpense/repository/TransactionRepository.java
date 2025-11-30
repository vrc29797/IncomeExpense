package com.incomeexpense.repository;

import com.incomeexpense.model.Transaction;
import com.incomeexpense.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Page<Transaction> findAll(Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "CAST(t.amount AS string) LIKE CONCAT('%', :query, '%') OR " +
           "EXISTS (SELECT tag FROM t.tags tag WHERE LOWER(tag.name) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Transaction> searchTransactions(@Param("query") String query);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type = :type AND t.date BETWEEN :startDate AND :endDate")
    BigDecimal sumByTypeAndDateRange(@Param("type") TransactionType type, 
                                     @Param("startDate") LocalDate startDate, 
                                     @Param("endDate") LocalDate endDate);
    
    @Query("SELECT t.date, SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END) as income, " +
           "SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END) as expense " +
           "FROM Transaction t WHERE t.date BETWEEN :startDate AND :endDate " +
           "GROUP BY t.date ORDER BY t.date")
    List<Object[]> getIncomeVsExpenseByDate(@Param("startDate") LocalDate startDate, 
                                             @Param("endDate") LocalDate endDate);
    
    @Query("SELECT t.category.name, SUM(t.amount) as total " +
           "FROM Transaction t WHERE t.type = 'EXPENSE' AND t.date BETWEEN :startDate AND :endDate " +
           "GROUP BY t.category.name ORDER BY total DESC")
    List<Object[]> getTopExpenseCategories(@Param("startDate") LocalDate startDate, 
                                            @Param("endDate") LocalDate endDate, 
                                            Pageable pageable);
}

