package com.krishna.fintracker.service;

import com.krishna.fintracker.dto.request.TransactionRequest;
import com.krishna.fintracker.dto.response.TransactionResponse;
import com.krishna.fintracker.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {

    TransactionResponse create(String userId, TransactionRequest request);

    TransactionResponse update(String userId, String transactionId, TransactionRequest request);

    void delete(String userId, String transactionId);

    TransactionResponse getById(String userId, String transactionId);

    Page<TransactionResponse> getAll(String userId, Pageable pageable);

    List<TransactionResponse> getByType(String userId, TransactionType type);

    List<TransactionResponse> getByDateRange(String userId, LocalDate startDate, LocalDate endDate);
}
