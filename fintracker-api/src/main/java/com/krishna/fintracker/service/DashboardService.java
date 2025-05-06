package com.krishna.fintracker.service;

import com.krishna.fintracker.dto.response.DashboardSummaryResponse;

public interface DashboardService {
    DashboardSummaryResponse getSummary(String userId);
}
