package com.krishna.fintracker.controller;

import com.krishna.fintracker.dto.response.ApiResponse;
import com.krishna.fintracker.dto.response.DashboardSummaryResponse;
import com.krishna.fintracker.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Financial analytics and summary data for the dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get the full dashboard summary including totals, trends, and category breakdown")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        DashboardSummaryResponse summary = dashboardService.getSummary(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(summary));
    }
}
