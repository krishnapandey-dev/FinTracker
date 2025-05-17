package com.krishna.fintracker.controller;

import com.krishna.fintracker.dto.request.CategoryRequest;
import com.krishna.fintracker.dto.response.ApiResponse;
import com.krishna.fintracker.dto.response.CategoryResponse;
import com.krishna.fintracker.enums.TransactionType;
import com.krishna.fintracker.service.CategoryService;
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
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Default and custom transaction category management")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/defaults")
    @Operation(summary = "Get all default system categories (public endpoint)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getDefaults() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getAllDefaults()));
    }

    @GetMapping
    @Operation(summary = "Get all categories (defaults + user's custom)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAll(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(required = false) TransactionType type
    ) {
        List<CategoryResponse> result = type != null
            ? categoryService.getByType(userDetails.getUsername(), type)
            : categoryService.getAll(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @Operation(summary = "Create a custom category", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
        @AuthenticationPrincipal UserDetails userDetails,
        @Valid @RequestBody CategoryRequest request
    ) {
        CategoryResponse response = categoryService.create(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Category created", response));
    }

    @PutMapping("/{categoryId}")
    @Operation(summary = "Update a custom category", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String categoryId,
        @Valid @RequestBody CategoryRequest request
    ) {
        CategoryResponse response = categoryService.update(userDetails.getUsername(), categoryId, request);
        return ResponseEntity.ok(ApiResponse.ok("Category updated", response));
    }

    @DeleteMapping("/{categoryId}")
    @Operation(summary = "Delete a custom category", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> delete(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable String categoryId
    ) {
        categoryService.delete(userDetails.getUsername(), categoryId);
        return ResponseEntity.ok(ApiResponse.ok("Category deleted"));
    }
}
