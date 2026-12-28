package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.dto.AnalyticsResponse;
import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint serving MySQL-computed irrigation analytics.
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics() {
        AnalyticsResponse data = analyticsService.getAnalyticsData();
        return ResponseEntity.ok(ApiResponse.ok("Analytics data loaded.", data));
    }
}
