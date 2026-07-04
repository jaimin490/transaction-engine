package com.txnengine.repository;

import com.txnengine.entity.Transaction;
import com.txnengine.entity.TransactionSource;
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

    @Query("""
            SELECT COUNT(t) > 0 FROM Transaction t WHERE t.merchantName = :merchantName 
            AND t.amount = :amount AND t.transactionDate = :transactionDate AND t.source = :source
            """)
    boolean existsDuplicate(
            @Param("merchantName") String merchantName,
            @Param("amount") BigDecimal amount,
            @Param("transactionDate") LocalDate transactionDate,
            @Param("source") TransactionSource source
    );

    @Query("""
            SELECT DISTINCT t.merchantName FROM Transaction t 
            LEFT JOIN MerchantCategory mc ON t.merchantName = mc.merchantName 
            WHERE mc.id IS NULL OR mc.category IS NULL
            """)
    List<String> findUncategorisedMerchants();

    @Query("""
            SELECT t FROM Transaction t LEFT JOIN MerchantCategory mc ON t.merchantName = mc.merchantName
            WHERE (:category IS NULL OR mc.category = :category)
            AND (:source IS NULL OR t.source = :source) 
            AND (:fromDate IS NULL OR t.transactionDate >= :fromDate)
            AND (:toDate IS NULL OR t.transactionDate <= :toDate)
            """)
    Page<Transaction> findTransactionsWithFilters(
            @Param("category") String category,
            @Param("source") TransactionSource source,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.transactionDate BETWEEN :fromDate AND :toDate")
    BigDecimal getTotalSpend(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("""
            SELECT COALESCE(mc.category, 'Uncategorised') as category, SUM(t.amount) as totalSpend, COUNT(t) as transactionCount 
               FROM Transaction t LEFT JOIN MerchantCategory mc ON t.merchantName = mc.merchantName 
               WHERE t.transactionDate BETWEEN :fromDate AND :toDate 
               GROUP BY mc.category
            """)
    List<Object[]> getSpendByCategory(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    @Query("""
            SELECT t.merchantName as merchantName, SUM(t.amount) as totalSpend, COUNT(t) as transactionCount 
                FROM Transaction t 
                WHERE t.transactionDate BETWEEN :fromDate AND :toDate 
                GROUP BY t.merchantName 
                ORDER BY SUM(t.amount) DESC
            """)
    List<Object[]> getTopMerchants(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );
}
