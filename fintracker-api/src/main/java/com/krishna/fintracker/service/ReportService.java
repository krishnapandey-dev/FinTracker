package com.krishna.fintracker.service;

import java.time.LocalDate;

public interface ReportService {
    byte[] exportToCsv(String userId, LocalDate startDate, LocalDate endDate);
}
