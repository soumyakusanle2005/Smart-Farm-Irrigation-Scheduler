package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.UserFarmLocation;
import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.model.dto.LocationRequest;
import com.smartfarm.irrigation.security.CustomUserDetails;
import com.smartfarm.irrigation.service.FarmLocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for managing the authenticated user's saved farm locations.
 */
@RestController
@RequestMapping("/api/locations")
public class FarmLocationController {

    private final FarmLocationService farmLocationService;

    public FarmLocationController(FarmLocationService farmLocationService) {
        this.farmLocationService = farmLocationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserFarmLocation>>> getLocations(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<UserFarmLocation> locations = farmLocationService.getUserLocations(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Saved farm locations loaded.", locations));
    }

    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<UserFarmLocation>> getLatestLocation(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        UserFarmLocation latest = farmLocationService.getLatestLocation(userDetails.getUserId()).orElse(null);
        return ResponseEntity.ok(ApiResponse.ok("Latest farm location loaded.", latest));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserFarmLocation>> saveLocation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody LocationRequest request) {
        UserFarmLocation saved = farmLocationService.saveLocation(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Farm location saved successfully.", saved));
    }

    @PutMapping("/{locationId}")
    public ResponseEntity<ApiResponse<UserFarmLocation>> updateLocation(
            @PathVariable Integer locationId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody LocationRequest request) {
        UserFarmLocation updated = farmLocationService.updateLocation(locationId, userDetails.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Farm location updated successfully.", updated));
    }

    @DeleteMapping("/{locationId}")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(
            @PathVariable Integer locationId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        farmLocationService.deleteLocation(locationId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Farm location deleted successfully.", null));
    }
}
