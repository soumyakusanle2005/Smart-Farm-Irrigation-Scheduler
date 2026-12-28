package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.IrrigationSchedule;
import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.model.dto.ScheduleRequest;
import com.smartfarm.irrigation.service.ScheduleService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * REST endpoints for managing irrigation schedules.
 */
@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<IrrigationSchedule>>> getSchedules(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Integer zoneId,
            @RequestParam(required = false) Integer valveId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String scope) {
        List<IrrigationSchedule> schedules = scheduleService.getSchedules(date, zoneId, valveId, search, scope);
        return ResponseEntity.ok(ApiResponse.ok("Irrigation schedules loaded.", schedules));
    }

    @GetMapping("/{scheduleId}")
    public ResponseEntity<ApiResponse<IrrigationSchedule>> getScheduleById(@PathVariable Integer scheduleId) {
        IrrigationSchedule schedule = scheduleService.getScheduleById(scheduleId);
        return ResponseEntity.ok(ApiResponse.ok("Irrigation schedule loaded.", schedule));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IrrigationSchedule>> createSchedule(@Valid @RequestBody ScheduleRequest request) {
        IrrigationSchedule created = scheduleService.createSchedule(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Irrigation schedule created successfully.", created));
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<ApiResponse<IrrigationSchedule>> updateSchedule(@PathVariable Integer scheduleId,
                                                                          @Valid @RequestBody ScheduleRequest request) {
        IrrigationSchedule updated = scheduleService.updateSchedule(scheduleId, request);
        return ResponseEntity.ok(ApiResponse.ok("Irrigation schedule updated successfully.", updated));
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(@PathVariable Integer scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(ApiResponse.ok("Irrigation schedule deleted successfully.", null));
    }
}
