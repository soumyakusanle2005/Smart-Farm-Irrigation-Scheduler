package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.Zone;
import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.model.dto.ZoneRequest;
import com.smartfarm.irrigation.service.ZoneService;
import jakarta.validation.Valid;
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

import java.util.List;

/**
 * REST endpoints for managing farm irrigation zones.
 */
@RestController
@RequestMapping("/api/zones")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Zone>>> getZones(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String soilType,
            @RequestParam(required = false) String cropName) {
        List<Zone> zones = zoneService.getAllZones(search, soilType, cropName);
        return ResponseEntity.ok(ApiResponse.ok("Farm zones loaded.", zones));
    }

    @GetMapping("/{zoneId}")
    public ResponseEntity<ApiResponse<Zone>> getZoneById(@PathVariable Integer zoneId) {
        Zone zone = zoneService.getZoneById(zoneId);
        return ResponseEntity.ok(ApiResponse.ok("Farm zone loaded.", zone));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Zone>> createZone(@Valid @RequestBody ZoneRequest request) {
        Zone created = zoneService.createZone(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Farm zone created successfully.", created));
    }

    @PutMapping("/{zoneId}")
    public ResponseEntity<ApiResponse<Zone>> updateZone(@PathVariable Integer zoneId,
                                                        @Valid @RequestBody ZoneRequest request) {
        Zone updated = zoneService.updateZone(zoneId, request);
        return ResponseEntity.ok(ApiResponse.ok("Farm zone updated successfully.", updated));
    }

    @DeleteMapping("/{zoneId}")
    public ResponseEntity<ApiResponse<Void>> deleteZone(@PathVariable Integer zoneId) {
        zoneService.deleteZone(zoneId);
        return ResponseEntity.ok(ApiResponse.ok("Farm zone deleted successfully.", null));
    }
}
