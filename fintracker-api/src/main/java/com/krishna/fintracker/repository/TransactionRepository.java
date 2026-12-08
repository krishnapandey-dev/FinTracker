package com.krishna.fintracker.repository;

import com.krishna.fintracker.entity.Transaction;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    Optional<Transaction> findByTransactionIdAndUserAndDeletedFalse(String transactionId, User user);

    Page<Transaction> findByUserAndDeletedFalseOrderByDateDesc(User user, Pageable pageable);

    List<Transaction> findByUserAndDeletedFalseOrderByDateDesc(User user);

    List<Transaction> findByUserAndTypeAndDeletedFalseOrderByDateDesc(User user, TransactionType type);

    /** Aggregate sum of amounts by type in a given date range. */
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user = :user
          AND t.type = :type
          AND t.deleted = false
          AND t.date BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumByUserAndTypeAndDateBetween(
        @Param("user") User user,
        @Param("type") TransactionType type,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /** Monthly trend: sum of amounts grouped by year and month. */
    @Query("""
        SELECT YEAR(t.date) as year, MONTH(t.date) as month, t.type, COALESCE(SUM(t.amount), 0) as total
        FROM Transaction t
        WHERE t.user = :user
          AND t.deleted = false
          AND t.date BETWEEN :startDate AND :endDate
        GROUP BY YEAR(t.date), MONTH(t.date), t.type
        ORDER BY YEAR(t.date), MONTH(t.date)
        """)
    List<Object[]> findMonthlyTrendRaw(
        @Param("user") User user,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /** Category breakdown: sum of amounts per category for a date range. */
    @Query("""
        SELECT c.name, c.color, COALESCE(SUM(t.amount), 0) as total
        FROM Transaction t
        JOIN t.category c
        WHERE t.user = :user
          AND t.type = :type
          AND t.deleted = false
          AND t.date BETWEEN :startDate AND :endDate
        GROUP BY c.name, c.color
        ORDER BY total DESC
        """)
    List<Object[]> findCategoryBreakdownRaw(
        @Param("user") User user,
        @Param("type") TransactionType type,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /** Get transactions for a specific month for CSV/PDF export. */
    List<Transaction> findByUserAndDateBetweenAndDeletedFalseOrderByDateDesc(
        User user, LocalDate startDate, LocalDate endDate
    );
}
