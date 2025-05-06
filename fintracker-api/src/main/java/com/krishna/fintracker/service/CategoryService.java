package com.krishna.fintracker.service;

import com.krishna.fintracker.dto.request.CategoryRequest;
import com.krishna.fintracker.dto.response.CategoryResponse;
import com.krishna.fintracker.enums.TransactionType;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> getAll(String userId);

    List<CategoryResponse> getAllDefaults();

    List<CategoryResponse> getByType(String userId, TransactionType type);

    CategoryResponse create(String userId, CategoryRequest request);

    CategoryResponse update(String userId, String categoryId, CategoryRequest request);

    void delete(String userId, String categoryId);
}
