package com.krishna.fintracker.service;

import com.krishna.fintracker.dto.request.BudgetRequest;
import com.krishna.fintracker.dto.response.BudgetResponse;

import java.util.List;

public interface BudgetService {

    BudgetResponse create(String userId, BudgetRequest request);

    BudgetResponse update(String userId, String budgetId, BudgetRequest request);

    void delete(String userId, String budgetId);

    List<BudgetResponse> getForMonth(String userId, int year, int month);

    List<BudgetResponse> getCurrentMonthBudgets(String userId);
}
