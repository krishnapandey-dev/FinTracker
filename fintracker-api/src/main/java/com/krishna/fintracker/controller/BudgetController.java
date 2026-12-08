package com.krishna.fintracker.controller;

import com.krishna.fintracker.dto.request.BudgetRequest;
import com.krishna.fintracker.dto.response.ApiResponse;
import com.krishna.fintracker.dto.response.BudgetResponse;
import com.krishna.fintracker.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
@Tag(name = "Budgets", description = "Monthly budget management and utilization tracking")
@SecurityRequirement(name = "bearerAuth")
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    @Operation(summary = "Get budgets for the current month")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getCurrentMonth(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getCurrentMonthBudgets(userDetails.getUsername())));
    }

    @GetMapping("/{year}/{month}")
    @Operation(summary = "Get budgets for a specific month")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getForMonth(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable int year,
        @PathVariable int month
    ) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getForMonth(userDetails.getUsername(), year, month)));
    }

    @PostMapping
    @Operation(summary = "Create a new monthly budget")
    public ResponseEntity<ApiResponse<BudgetResponse>> create(
        @AuthenticationPrincipal UserDetails userDetails,
        @Valid @RequestBody BudgetRequest request
    ) {
        BudgetResponse response = budgetService.create(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Budget created", response));
    }

    @PutMapping("/{budgetId}")
    @Operation(summary = "Update a budget's limit amount")
    public ResponseEntity<ApiResponse<BudgetResponse>> update(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String budgetId,
        @Valid @RequestBody BudgetRequest request
    ) {
        BudgetResponse response = budgetService.update(userDetails.getUsername(), budgetId, request);
        return ResponseEntity.ok(ApiResponse.ok("Budget updated", response));
    }

    @DeleteMapping("/{budgetId}")
    @Operation(summary = "Delete a budget")
    public ResponseEntity<ApiResponse<Void>> delete(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String budgetId
    ) {
        budgetService.delete(userDetails.getUsername(), budgetId);
        return ResponseEntity.ok(ApiResponse.ok("Budget deleted"));
    }
}
