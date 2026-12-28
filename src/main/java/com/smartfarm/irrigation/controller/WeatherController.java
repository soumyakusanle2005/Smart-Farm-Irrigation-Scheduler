package com.smartfarm.irrigation.controller;

import com.smartfarm.irrigation.model.dto.ApiResponse;
import com.smartfarm.irrigation.model.dto.WeatherResponse;
import com.smartfarm.irrigation.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for live weather forecast and city geocoding search.
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<WeatherResponse>> getWeather(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(required = false) String locationName) {
        WeatherResponse weather = weatherService.getWeatherByCoordinates(lat, lon, locationName);
        return ResponseEntity.ok(ApiResponse.ok("Live weather data loaded.", weather));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<WeatherResponse.LocationSearchResult>>> searchLocation(
            @RequestParam String query) {
        List<WeatherResponse.LocationSearchResult> results = weatherService.searchCity(query);
        return ResponseEntity.ok(ApiResponse.ok("Location search completed.", results));
    }
}
