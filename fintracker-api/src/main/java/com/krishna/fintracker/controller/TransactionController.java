package com.krishna.fintracker.controller;

import com.krishna.fintracker.dto.request.TransactionRequest;
import com.krishna.fintracker.dto.response.ApiResponse;
import com.krishna.fintracker.dto.response.TransactionResponse;
import com.krishna.fintracker.enums.TransactionType;
import com.krishna.fintracker.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Income, expense, and transfer transaction management")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Create a new transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> create(
        @AuthenticationPrincipal UserDetails userDetails,
        @Valid @RequestBody TransactionRequest request
    ) {
        TransactionResponse response = transactionService.create(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Transaction created", response));
    }

    @GetMapping
    @Operation(summary = "Get all transactions with pagination")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getAll(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "date") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(page, size, sort);
        Page<TransactionResponse> result = transactionService.getAll(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{transactionId}")
    @Operation(summary = "Get a specific transaction by ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getById(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String transactionId
    ) {
        TransactionResponse response = transactionService.getById(userDetails.getUsername(), transactionId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get all transactions of a specific type (INCOME, EXPENSE, TRANSFER)")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getByType(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable TransactionType type
    ) {
        List<TransactionResponse> result = transactionService.getByType(userDetails.getUsername(), type);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/range")
    @Operation(summary = "Get transactions within a date range")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getByDateRange(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<TransactionResponse> result = transactionService.getByDateRange(userDetails.getUsername(), startDate, endDate);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{transactionId}")
    @Operation(summary = "Update an existing transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> update(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String transactionId,
        @Valid @RequestBody TransactionRequest request
    ) {
        TransactionResponse response = transactionService.update(userDetails.getUsername(), transactionId, request);
        return ResponseEntity.ok(ApiResponse.ok("Transaction updated", response));
    }

    @DeleteMapping("/{transactionId}")
    @Operation(summary = "Soft-delete a transaction")
    public ResponseEntity<ApiResponse<Void>> delete(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String transactionId
    ) {
        transactionService.delete(userDetails.getUsername(), transactionId);
        return ResponseEntity.ok(ApiResponse.ok("Transaction deleted"));
    }
}
