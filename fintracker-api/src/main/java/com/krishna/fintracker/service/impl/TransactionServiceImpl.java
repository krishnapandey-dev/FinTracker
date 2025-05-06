package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.dto.request.TransactionRequest;
import com.krishna.fintracker.dto.response.CategoryResponse;
import com.krishna.fintracker.dto.response.TransactionResponse;
import com.krishna.fintracker.entity.Category;
import com.krishna.fintracker.entity.Transaction;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.enums.RecurrenceType;
import com.krishna.fintracker.enums.TransactionType;
import com.krishna.fintracker.exception.ResourceNotFoundException;
import com.krishna.fintracker.repository.CategoryRepository;
import com.krishna.fintracker.repository.TransactionRepository;
import com.krishna.fintracker.repository.UserRepository;
import com.krishna.fintracker.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public TransactionResponse create(String userId, TransactionRequest request) {
        User user = getUser(userId);
        Category category = resolveCategory(request.categoryId(), user);

        Transaction transaction = Transaction.builder()
            .transactionId(UUID.randomUUID().toString())
            .user(user)
            .type(request.type())
            .amount(request.amount())
            .date(request.date())
            .description(request.description())
            .notes(request.notes())
            .category(category)
            .recurrence(request.recurrence() != null ? request.recurrence() : RecurrenceType.NONE)
            .deleted(false)
            .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction created: transactionId={} userId={} type={}", saved.getTransactionId(), userId, request.type());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public TransactionResponse update(String userId, String transactionId, TransactionRequest request) {
        User user = getUser(userId);
        Transaction transaction = getTransaction(transactionId, user);
        Category category = resolveCategory(request.categoryId(), user);

        transaction.setType(request.type());
        transaction.setAmount(request.amount());
        transaction.setDate(request.date());
        transaction.setDescription(request.description());
        transaction.setNotes(request.notes());
        transaction.setCategory(category);
        if (request.recurrence() != null) {
            transaction.setRecurrence(request.recurrence());
        }

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction updated: transactionId={} userId={}", transactionId, userId);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String userId, String transactionId) {
        User user = getUser(userId);
        Transaction transaction = getTransaction(transactionId, user);
        transaction.setDeleted(true);
        transactionRepository.save(transaction);
        log.info("Transaction soft-deleted: transactionId={} userId={}", transactionId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getById(String userId, String transactionId) {
        User user = getUser(userId);
        return toResponse(getTransaction(transactionId, user));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAll(String userId, Pageable pageable) {
        User user = getUser(userId);
        return transactionRepository
            .findByUserAndDeletedFalseOrderByDateDesc(user, pageable)
            .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getByType(String userId, TransactionType type) {
        User user = getUser(userId);
        return transactionRepository
            .findByUserAndTypeAndDeletedFalseOrderByDateDesc(user, type)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getByDateRange(String userId, LocalDate startDate, LocalDate endDate) {
        User user = getUser(userId);
        return transactionRepository
            .findByUserAndDateBetweenAndDeletedFalseOrderByDateDesc(user, startDate, endDate)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // ──────────────────────────────────────────────────────────────────
    // Private helpers
    // ──────────────────────────────────────────────────────────────────

    private User getUser(String userId) {
        return userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
    }

    private Transaction getTransaction(String transactionId, User user) {
        return transactionRepository.findByTransactionIdAndUserAndDeletedFalse(transactionId, user)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.transactionId"));
    }

    private Category resolveCategory(String categoryId, User user) {
        if (categoryId == null || categoryId.isBlank()) return null;
        return categoryRepository.findByCategoryId(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.categoryId"));
    }

    public TransactionResponse toResponse(Transaction t) {
        CategoryResponse catResponse = null;
        if (t.getCategory() != null) {
            Category c = t.getCategory();
            catResponse = new CategoryResponse(
                c.getCategoryId(), c.getName(), c.getColor(), c.getIcon(), c.getType(), c.getIsDefault()
            );
        }
        return new TransactionResponse(
            t.getTransactionId(),
            t.getType(),
            t.getAmount(),
            t.getDate(),
            t.getDescription(),
            t.getNotes(),
            catResponse,
            t.getRecurrence(),
            t.getCreatedAt()
        );
    }
}
