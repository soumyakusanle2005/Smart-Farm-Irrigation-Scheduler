 
package com.smartfarm.irrigation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartfarm.irrigation.config.BadRequestException;
import com.smartfarm.irrigation.model.dto.WeatherResponse;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class WeatherService {

    private static final String OPEN_METEO_FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast";

    private static final String OPEN_METEO_GEOCODE_URL =
            "https://geocoding-api.open-meteo.com/v1/search";

    private static final String NOMINATIM_REVERSE_URL =
            "https://nominatim.openstreetmap.org/reverse";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WeatherService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper) {

        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    // 1. GET WEATHER USING LATITUDE AND LONGITUDE

    public WeatherResponse getWeatherByCoordinates(
            double latitude,
            double longitude,
            String customLocationName) {

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90.0
                || latitude > 90.0
                || longitude < -180.0
                || longitude > 180.0) {

            throw new BadRequestException(
                    "Invalid latitude or longitude coordinates.");
        }

        URI uri = UriComponentsBuilder
                .fromHttpUrl(OPEN_METEO_FORECAST_URL)
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam(
                        "current",
                        "temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m")
                .queryParam(
                        "daily",
                        "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max")
                .queryParam("timezone", "auto")
                .queryParam("forecast_days", 5)
                .build()
                .encode()
                .toUri();

        JsonNode root;

        try {
            String json = restTemplate.getForObject(uri, String.class);

            if (json == null || json.isBlank()) {
                throw new BadRequestException(
                        "Weather API returned an empty response.");
            }

            root = objectMapper.readTree(json);

        } catch (BadRequestException ex) {
            throw ex;

        } catch (Exception ex) {
            throw new BadRequestException(
                    "Unable to fetch live weather data from Open-Meteo API: "
                            + ex.getMessage());
        }

        JsonNode current = root.path("current");

        if (!current.isObject()) {
            throw new BadRequestException(
                    "Weather API response does not contain current weather data.");
        }

        // Validate required weather measurements

        String[] requiredFields = {
                "temperature_2m",
                "relative_humidity_2m",
                "precipitation",
                "weather_code",
                "wind_speed_10m",
                "time"
        };

        for (String field : requiredFields) {
            if (!current.hasNonNull(field)) {
                throw new BadRequestException(
                        "Weather API response is missing: " + field);
            }
        }

        WeatherResponse response = new WeatherResponse();

        response.setLatitude(
                root.path("latitude").asDouble(latitude));

        response.setLongitude(
                root.path("longitude").asDouble(longitude));

        response.setTimezone(
                root.path("timezone").asText("UTC"));

        response.setTemperatureCelsius(
                current.path("temperature_2m").asDouble());

        response.setAtmosphericHumidityPercent(
                current.path("relative_humidity_2m").asInt());

        response.setWindSpeedKmh(
                current.path("wind_speed_10m").asDouble());

        response.setCurrentRainfallMm(
                current.path("precipitation").asDouble());

        int currentCode = current.path("weather_code").asInt();

        response.setWeatherCode(currentCode);

        response.setWeatherCondition(
                describeWeatherCode(currentCode));

        response.setWeatherIcon(
                iconForWeatherCode(currentCode));

        response.setObservedAt(
                current.path("time").asText(""));

        response.setDataSource(
                "Open-Meteo Meteorological API");

        response.setSoilMoistureNote(
                "Physical soil moisture sensor is not connected. "
                        + "Atmospheric humidity is meteorological data "
                        + "and is not soil moisture.");

        // Resolve location name

        String resolvedName;

        if (customLocationName != null
                && !customLocationName.isBlank()) {

            resolvedName = customLocationName.trim();

        } else {

            resolvedName = reverseGeocode(latitude, longitude);
        }

        response.setLocationName(resolvedName);

        // Process daily forecast

        List<WeatherResponse.DailyForecast> forecastList =
                parseForecast(root.path("daily"));

        response.setForecast(forecastList);

        // Generate irrigation suggestions

        response.setAdvisorySuggestions(
                buildAdvisorySuggestions(response, forecastList));

        return response;
    }

    // 2. SEARCH CITY OR LOCATION

    public List<WeatherResponse.LocationSearchResult> searchCity(
            String query) {

        if (query == null || query.trim().length() < 2) {
            throw new BadRequestException(
                    "Please enter at least 2 characters to search for a city or location.");
        }

        URI uri = UriComponentsBuilder
                .fromHttpUrl(OPEN_METEO_GEOCODE_URL)
                .queryParam("name", query.trim())
                .queryParam("count", 6)
                .queryParam("language", "en")
                .queryParam("format", "json")
                .build()
                .encode()
                .toUri();

        try {
            String json = restTemplate.getForObject(uri, String.class);

            if (json == null || json.isBlank()) {
                return List.of();
            }

            JsonNode root = objectMapper.readTree(json);

            JsonNode results = root.path("results");

            List<WeatherResponse.LocationSearchResult> list =
                    new ArrayList<>();

            if (results.isArray()) {

                for (JsonNode item : results) {

                    WeatherResponse.LocationSearchResult res =
                            new WeatherResponse.LocationSearchResult();

                    res.setName(item.path("name").asText(""));
                    res.setAdmin1(item.path("admin1").asText(""));
                    res.setCountry(item.path("country").asText(""));
                    res.setLatitude(item.path("latitude").asDouble());
                    res.setLongitude(item.path("longitude").asDouble());

                    list.add(res);
                }
            }

            return list;

        } catch (Exception ex) {

            throw new BadRequestException(
                    "Unable to search location via geocoding API: "
                            + ex.getMessage());
        }
    }

    // 3. REVERSE GEOCODING

    public String reverseGeocode(
            double latitude,
            double longitude) {

        try {

            URI uri = UriComponentsBuilder
                    .fromHttpUrl(NOMINATIM_REVERSE_URL)
                    .queryParam("format", "jsonv2")
                    .queryParam("lat", latitude)
                    .queryParam("lon", longitude)
                    .build()
                    .encode()
                    .toUri();

            HttpHeaders headers = new HttpHeaders();

            headers.set(
                    "User-Agent",
                    "SmartFarmIrrigationScheduler/1.0 (Educational Project)");

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> resp =
                    restTemplate.exchange(
                            uri,
                            HttpMethod.GET,
                            entity,
                            String.class);

            if (resp.getBody() != null) {

                JsonNode root =
                        objectMapper.readTree(resp.getBody());

                JsonNode address = root.path("address");

                String locality = firstNonBlank(
                        address.path("village").asText(""),
                        address.path("town").asText(""),
                        address.path("city").asText(""),
                        address.path("county").asText(""),
                        address.path("state_district").asText("")
                );

                String state =
                        address.path("state").asText("");

                String country =
                        address.path("country").asText("");

                StringBuilder label = new StringBuilder();

                if (!locality.isBlank()) {
                    label.append(locality);
                }

                if (!state.isBlank()) {
                    if (!label.isEmpty()) {
                        label.append(", ");
                    }
                    label.append(state);
                }

                if (!country.isBlank()) {
                    if (!label.isEmpty()) {
                        label.append(", ");
                    }
                    label.append(country);
                }

                if (!label.isEmpty()) {
                    return label.toString();
                }

                String displayName =
                        root.path("display_name").asText("");

                if (!displayName.isBlank()) {
                    return displayName;
                }
            }

        } catch (Exception ignored) {

            // Use coordinates if reverse geocoding fails.
        }

        return String.format(
                Locale.US,
                "Coordinates (%.4f, %.4f)",
                latitude,
                longitude);
    }

    // 4. PARSE FIVE-DAY FORECAST

    private List<WeatherResponse.DailyForecast> parseForecast(
            JsonNode daily) {

        List<WeatherResponse.DailyForecast> list =
                new ArrayList<>();

        JsonNode dates = daily.path("time");

        if (!dates.isArray()) {
            return list;
        }

        for (int i = 0; i < dates.size(); i++) {

            WeatherResponse.DailyForecast df =
                    new WeatherResponse.DailyForecast();

            df.setDate(dates.get(i).asText(""));

            int code = daily
                    .path("weather_code")
                    .path(i)
                    .asInt(0);

            df.setWeatherCode(code);

            df.setWeatherCondition(
                    describeWeatherCode(code));

            df.setWeatherIcon(
                    iconForWeatherCode(code));

            df.setTempMaxCelsius(
                    daily.path("temperature_2m_max")
                            .path(i).asDouble());

            df.setTempMinCelsius(
                    daily.path("temperature_2m_min")
                            .path(i).asDouble());

            df.setPrecipitationSumMm(
                    daily.path("precipitation_sum")
                            .path(i).asDouble());

            df.setPrecipitationProbabilityMax(
                    daily.path("precipitation_probability_max")
                            .path(i).asInt(0));

            list.add(df);
        }

        return list;
    }

    // 5. BUILD IRRIGATION ADVISORY SUGGESTIONS

    private List<String> buildAdvisorySuggestions(
            WeatherResponse weather,
            List<WeatherResponse.DailyForecast> forecast) {

        List<String> suggestions = new ArrayList<>();

        boolean rainForecastSoon =
                weather.getCurrentRainfallMm() > 0.0;

        for (int i = 0; i < Math.min(2, forecast.size()); i++) {

            WeatherResponse.DailyForecast day = forecast.get(i);

            if (day.getPrecipitationSumMm() >= 2.0
                    || day.getPrecipitationProbabilityMax() >= 50) {

                rainForecastSoon = true;
                break;
            }
        }

        if (rainForecastSoon) {

            suggestions.add(
                    "Rain is occurring or forecast soon: consider reviewing "
                            + "or postponing scheduled irrigation.");
        }

        if (weather.getTemperatureCelsius() >= 32.0) {

            suggestions.add(
                    "Hot weather detected ("
                            + weather.getTemperatureCelsius()
                            + " °C): review crop watering requirements "
                            + "and prefer early morning or evening schedules.");

        } else if (weather.getTemperatureCelsius() <= 10.0) {

            suggestions.add(
                    "Cool temperatures detected ("
                            + weather.getTemperatureCelsius()
                            + " °C): crop evaporation may be lower; "
                            + "check watering intervals.");
        }

        if (weather.getWindSpeedKmh() >= 25.0) {

            suggestions.add(
                    "High wind speeds ("
                            + weather.getWindSpeedKmh()
                            + " km/h): sprinkler irrigation may experience "
                            + "drift loss; review scheduling.");
        }

        if (weather.getAtmosphericHumidityPercent() <= 35) {

            suggestions.add(
                    "Low atmospheric humidity ("
                            + weather.getAtmosphericHumidityPercent()
                            + "%): monitor crop stress closely before "
                            + "planning schedules.");
        }

        suggestions.add(
                "Check local weather and field conditions before scheduling "
                        + "irrigation. Suggestions are advisory only and "
                        + "do not automatically operate valves.");

        return suggestions;
    }

    // 6. FIND FIRST NON-EMPTY VALUE

    private String firstNonBlank(String... values) {

        for (String val : values) {

            if (val != null && !val.isBlank()) {
                return val;
            }
        }

        return "";
    }

    // 7. WEATHER CODE DESCRIPTION

    private String describeWeatherCode(int code) {

        return switch (code) {

            case 0 -> "Clear sky";

            case 1 -> "Mainly clear";

            case 2 -> "Partly cloudy";

            case 3 -> "Overcast";

            case 45, 48 -> "Fog";

            case 51, 53, 55 -> "Drizzle";

            case 56, 57 -> "Freezing drizzle";

            case 61, 63, 65 -> "Rain";

            case 66, 67 -> "Freezing rain";

            case 71, 73, 75, 77 -> "Snow";

            case 80, 81, 82 -> "Rain showers";

            case 85, 86 -> "Snow showers";

            case 95 -> "Thunderstorm";

            case 96, 99 -> "Thunderstorm with hail";

            default -> "Variable weather";
        };
    }

    // 8. WEATHER ICON

    private String iconForWeatherCode(int code) {

        return switch (code) {

            case 0, 1 -> "fa-sun";

            case 2 -> "fa-cloud-sun";

            case 3 -> "fa-cloud";

            case 45, 48 -> "fa-smog";

            case 51, 53, 55, 56, 57,
                 61, 63, 65, 66, 67,
                 80, 81, 82 -> "fa-cloud-rain";

            case 71, 73, 75, 77, 85, 86 ->
                    "fa-snowflake";

            case 95, 96, 99 -> "fa-cloud-bolt";

            default -> "fa-cloud-sun";
        };
    }
}