package com.krishna.fintracker.repository;

import com.krishna.fintracker.entity.Budget;
import com.krishna.fintracker.entity.Category;
import com.krishna.fintracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByBudgetId(String budgetId);

    List<Budget> findByUserAndYearAndMonthOrderByCategoryNameAsc(User user, Integer year, Integer month);

    Optional<Budget> findByUserAndCategoryAndYearAndMonth(User user, Category category, Integer year, Integer month);

    boolean existsByUserAndCategoryAndYearAndMonth(User user, Category category, Integer year, Integer month);
}
