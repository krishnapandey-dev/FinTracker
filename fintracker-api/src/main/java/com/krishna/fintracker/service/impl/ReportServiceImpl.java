package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.entity.Transaction;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.exception.ResourceNotFoundException;
import com.krishna.fintracker.repository.TransactionRepository;
import com.krishna.fintracker.repository.UserRepository;
import com.krishna.fintracker.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public byte[] exportToCsv(String userId, LocalDate startDate, LocalDate endDate) {
        User user = getUser(userId);
        List<Transaction> transactions = transactionRepository
            .findByUserAndDateBetweenAndDeletedFalseOrderByDateDesc(user, startDate, endDate);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                 .builder()
                 .setHeader("Date", "Type", "Amount", "Category", "Description", "Notes")
                 .build())) {

            for (Transaction t : transactions) {
                printer.printRecord(
                    t.getDate(),
                    t.getType(),
                    t.getAmount(),
                    t.getCategory() != null ? t.getCategory().getName() : "",
                    t.getDescription() != null ? t.getDescription() : "",
                    t.getNotes() != null ? t.getNotes() : ""
                );
            }

            printer.flush();
            log.info("CSV export generated: userId={} transactions={}", userId, transactions.size());
            return out.toByteArray();

        } catch (IOException e) {
            log.error("Failed to generate CSV export for userId={}", userId, e);
            throw new RuntimeException("Failed to generate CSV export", e);
        }
    }

    private User getUser(String userId) {
        return userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
    }
}
