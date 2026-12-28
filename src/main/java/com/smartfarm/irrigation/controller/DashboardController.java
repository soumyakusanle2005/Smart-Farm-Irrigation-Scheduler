package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.model.dto.DashboardResponse;
import com.smartfarm.irrigation.security.CustomUserDetails;
import com.smartfarm.irrigation.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint providing aggregated farm irrigation dashboard data.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DashboardResponse data = dashboardService.getDashboardData(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Dashboard data loaded.", data));
    }
}
