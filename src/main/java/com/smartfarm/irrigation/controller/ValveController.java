package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.Valve;
import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.model.dto.ValveRequest;
import com.smartfarm.irrigation.model.dto.ValveStatusRequest;
import com.smartfarm.irrigation.service.ValveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for managing water valves and toggling database ON/OFF status.
 */
@RestController
@RequestMapping("/api/valves")
public class ValveController {

    private final ValveService valveService;

    public ValveController(ValveService valveService) {
        this.valveService = valveService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Valve>>> getValves(
            @RequestParam(required = false) Integer zoneId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        List<Valve> valves = valveService.getAllValves(zoneId, status, search);
        return ResponseEntity.ok(ApiResponse.ok("Water valves loaded.", valves));
    }

    @GetMapping("/{valveId}")
    public ResponseEntity<ApiResponse<Valve>> getValveById(@PathVariable Integer valveId) {
        Valve valve = valveService.getValveById(valveId);
        return ResponseEntity.ok(ApiResponse.ok("Water valve loaded.", valve));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Valve>> createValve(@Valid @RequestBody ValveRequest request) {
        Valve created = valveService.createValve(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Water valve created successfully.", created));
    }

    @PutMapping("/{valveId}")
    public ResponseEntity<ApiResponse<Valve>> updateValve(@PathVariable Integer valveId,
                                                          @Valid @RequestBody ValveRequest request) {
        Valve updated = valveService.updateValve(valveId, request);
        return ResponseEntity.ok(ApiResponse.ok("Water valve updated successfully.", updated));
    }

    @PatchMapping("/{valveId}/status")
    public ResponseEntity<ApiResponse<Valve>> updateValveStatus(@PathVariable Integer valveId,
                                                                @Valid @RequestBody ValveStatusRequest request) {
        Valve updated = valveService.updateValveStatus(valveId, request.getValveStatus());
        return ResponseEntity.ok(ApiResponse.ok("Valve status updated to " + updated.getValveStatus() + ".", updated));
    }

    @DeleteMapping("/{valveId}")
    public ResponseEntity<ApiResponse<Void>> deleteValve(@PathVariable Integer valveId) {
        valveService.deleteValve(valveId);
        return ResponseEntity.ok(ApiResponse.ok("Water valve deleted successfully.", null));
    }
}
