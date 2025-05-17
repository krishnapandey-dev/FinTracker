package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.dto.request.CategoryRequest;
import com.krishna.fintracker.dto.response.CategoryResponse;
import com.krishna.fintracker.entity.Category;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.enums.TransactionType;
import com.krishna.fintracker.exception.AccessDeniedException;
import com.krishna.fintracker.exception.ResourceAlreadyExistsException;
import com.krishna.fintracker.exception.ResourceNotFoundException;
import com.krishna.fintracker.repository.CategoryRepository;
import com.krishna.fintracker.repository.UserRepository;
import com.krishna.fintracker.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // Default categories seeded on startup
    private static final List<Object[]> DEFAULT_CATEGORIES = List.of(
        new Object[]{"Salary", "#10B981", "💼", TransactionType.INCOME},
        new Object[]{"Freelance", "#6366F1", "💻", TransactionType.INCOME},
        new Object[]{"Investment", "#F59E0B", "📈", TransactionType.INCOME},
        new Object[]{"Rental", "#8B5CF6", "🏠", TransactionType.INCOME},
        new Object[]{"Other Income", "#14B8A6", "💰", TransactionType.INCOME},
        new Object[]{"Food & Dining", "#F43F5E", "🍽️", TransactionType.EXPENSE},
        new Object[]{"Transportation", "#3B82F6", "🚗", TransactionType.EXPENSE},
        new Object[]{"Housing", "#A855F7", "🏡", TransactionType.EXPENSE},
        new Object[]{"Entertainment", "#EC4899", "🎬", TransactionType.EXPENSE},
        new Object[]{"Shopping", "#F97316", "🛍️", TransactionType.EXPENSE},
        new Object[]{"Healthcare", "#EF4444", "🏥", TransactionType.EXPENSE},
        new Object[]{"Education", "#06B6D4", "📚", TransactionType.EXPENSE},
        new Object[]{"Utilities", "#64748B", "⚡", TransactionType.EXPENSE},
        new Object[]{"Travel", "#D946EF", "✈️", TransactionType.EXPENSE},
        new Object[]{"Other Expense", "#6B7280", "📦", TransactionType.EXPENSE}
    );

    /**
     * Seeds default categories on first startup if they don't exist.
     * Idempotent — safe to run multiple times.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDefaultCategories() {
        for (Object[] data : DEFAULT_CATEGORIES) {
            String name = (String) data[0];
            TransactionType type = (TransactionType) data[3];
            if (!categoryRepository.existsByNameIgnoreCaseAndIsDefaultTrue(name)) {
                Category category = Category.builder()
                    .categoryId(UUID.randomUUID().toString())
                    .name(name)
                    .color((String) data[1])
                    .icon((String) data[2])
                    .type(type)
                    .isDefault(true)
                    .build();
                categoryRepository.save(category);
            }
        }
        log.info("Default categories seeded successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll(String userId) {
        User user = getUser(userId);
        return categoryRepository.findAllForUser(user).stream()
            .map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllDefaults() {
        return categoryRepository.findByIsDefaultTrue().stream()
            .map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getByType(String userId, TransactionType type) {
        User user = getUser(userId);
        return categoryRepository.findAllForUserAndType(user, type).stream()
            .map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoryResponse create(String userId, CategoryRequest request) {
        User user = getUser(userId);
        if (categoryRepository.existsByNameIgnoreCaseAndUser(request.name(), user)) {
            throw new ResourceAlreadyExistsException("category.already.exists");
        }
        Category category = Category.builder()
            .categoryId(UUID.randomUUID().toString())
            .user(user)
            .name(request.name())
            .color(request.color())
            .icon(request.icon())
            .type(request.type())
            .isDefault(false)
            .build();
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(String userId, String categoryId, CategoryRequest request) {
        Category category = getCategoryForUser(userId, categoryId);
        category.setName(request.name());
        category.setColor(request.color());
        category.setIcon(request.icon());
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(String userId, String categoryId) {
        Category category = getCategoryForUser(userId, categoryId);
        categoryRepository.delete(category);
        log.info("Category deleted: categoryId={} userId={}", categoryId, userId);
    }

    // ──────────────────────────────────────────────────────────────────
    // Private helpers
    // ──────────────────────────────────────────────────────────────────

    private Category getCategoryForUser(String userId, String categoryId) {
        Category category = categoryRepository.findByCategoryId(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.categoryId"));
        if (category.getIsDefault()) {
            throw new AccessDeniedException("default.category.immutable");
        }
        // Ensure the category belongs to this user
        if (category.getUser() == null || !category.getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException("access.denied");
        }
        return category;
    }

    private User getUser(String userId) {
        return userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
    }

    public CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getCategoryId(), c.getName(), c.getColor(), c.getIcon(), c.getType(), c.getIsDefault());
    }
}
