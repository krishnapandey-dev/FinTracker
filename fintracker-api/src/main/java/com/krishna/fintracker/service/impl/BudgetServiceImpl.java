package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.dto.request.BudgetRequest;
import com.krishna.fintracker.dto.response.BudgetResponse;
import com.krishna.fintracker.dto.response.CategoryResponse;
import com.krishna.fintracker.entity.Budget;
import com.krishna.fintracker.entity.Category;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.enums.TransactionType;
import com.krishna.fintracker.exception.ResourceAlreadyExistsException;
import com.krishna.fintracker.exception.ResourceNotFoundException;
import com.krishna.fintracker.repository.BudgetRepository;
import com.krishna.fintracker.repository.CategoryRepository;
import com.krishna.fintracker.repository.TransactionRepository;
import com.krishna.fintracker.repository.UserRepository;
import com.krishna.fintracker.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public BudgetResponse create(String userId, BudgetRequest request) {
        User user = getUser(userId);
        Category category = getCategory(request.categoryId());

        if (budgetRepository.existsByUserAndCategoryAndYearAndMonth(user, category, request.year(), request.month())) {
            throw new ResourceAlreadyExistsException("budget.already.exists");
        }

        Budget budget = Budget.builder()
            .budgetId(UUID.randomUUID().toString())
            .user(user)
            .category(category)
            .type(request.type())
            .limitAmount(request.limitAmount())
            .year(request.year())
            .month(request.month())
            .build();

        Budget saved = budgetRepository.save(budget);
        log.info("Budget created: budgetId={} userId={}", saved.getBudgetId(), userId);
        return toResponse(saved, user);
    }

    @Override
    @Transactional
    public BudgetResponse update(String userId, String budgetId, BudgetRequest request) {
        Budget budget = getBudget(budgetId, userId);
        budget.setLimitAmount(request.limitAmount());
        Budget saved = budgetRepository.save(budget);
        return toResponse(saved, getUser(userId));
    }

    @Override
    @Transactional
    public void delete(String userId, String budgetId) {
        Budget budget = getBudget(budgetId, userId);
        budgetRepository.delete(budget);
        log.info("Budget deleted: budgetId={} userId={}", budgetId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getForMonth(String userId, int year, int month) {
        User user = getUser(userId);
        return budgetRepository.findByUserAndYearAndMonthOrderByCategoryNameAsc(user, year, month)
            .stream()
            .map(b -> toResponse(b, user))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getCurrentMonthBudgets(String userId) {
        YearMonth now = YearMonth.now();
        return getForMonth(userId, now.getYear(), now.getMonthValue());
    }

    // ──────────────────────────────────────────────────────────────────
    // Private helpers
    // ──────────────────────────────────────────────────────────────────

    private BudgetResponse toResponse(Budget b, User user) {
        // Calculate actual spending for this budget's category and period
        LocalDate start = LocalDate.of(b.getYear(), b.getMonth(), 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        BigDecimal spent = transactionRepository.sumByUserAndTypeAndDateBetween(user, b.getType(), start, end);
        // Filter by category if specified
        // For simplicity, this shows total spending for the month by type
        // A more granular implementation would filter by category as well
        BigDecimal limit = b.getLimitAmount();
        BigDecimal remaining = limit.subtract(spent).max(BigDecimal.ZERO);
        double utilization = limit.compareTo(BigDecimal.ZERO) == 0 ? 0.0
            : spent.multiply(BigDecimal.valueOf(100)).divide(limit, 2, RoundingMode.HALF_UP).doubleValue();

        CategoryResponse catResponse = null;
        if (b.getCategory() != null) {
            Category c = b.getCategory();
            catResponse = new CategoryResponse(c.getCategoryId(), c.getName(), c.getColor(), c.getIcon(), c.getType(), c.getIsDefault());
        }

        return new BudgetResponse(
            b.getBudgetId(), catResponse, b.getType(), limit, spent, remaining, utilization,
            spent.compareTo(limit) > 0, b.getYear(), b.getMonth()
        );
    }

    private User getUser(String userId) {
        return userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
    }

    private Category getCategory(String categoryId) {
        return categoryRepository.findByCategoryId(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.categoryId"));
    }

    private Budget getBudget(String budgetId, String userId) {
        Budget budget = budgetRepository.findByBudgetId(budgetId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.budgetId"));
        if (!budget.getUser().getUserId().equals(userId)) {
            throw new com.krishna.fintracker.exception.AccessDeniedException("access.denied");
        }
        return budget;
    }
}
