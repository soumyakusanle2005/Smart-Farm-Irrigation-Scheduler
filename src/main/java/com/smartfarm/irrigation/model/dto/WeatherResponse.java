package com.smartfarm.irrigation.model.dto;

import java.util.List;

/**
 * Real meteorological weather data fetched from external Weather API (Open-Meteo).
 * Note: Atmospheric humidity is meteorological data and NOT soil moisture.
 */
public class WeatherResponse {

    private String locationName;
    private double latitude;
    private double longitude;
    private String timezone;
    private double temperatureCelsius;
    private int atmosphericHumidityPercent;
    private double windSpeedKmh;
    private double currentRainfallMm;
    private int weatherCode;
    private String weatherCondition;
    private String weatherIcon;
    private String observedAt;
    private String dataSource;
    private String soilMoistureNote;
    private List<DailyForecast> forecast;
    private List<String> advisorySuggestions;

    public static class DailyForecast {
        private String date;
        private int weatherCode;
        private String weatherCondition;
        private String weatherIcon;
        private double tempMaxCelsius;
        private double tempMinCelsius;
        private double precipitationSumMm;
        private int precipitationProbabilityMax;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public int getWeatherCode() {
            return weatherCode;
        }

        public void setWeatherCode(int weatherCode) {
            this.weatherCode = weatherCode;
        }

        public String getWeatherCondition() {
            return weatherCondition;
        }

        public void setWeatherCondition(String weatherCondition) {
            this.weatherCondition = weatherCondition;
        }

        public String getWeatherIcon() {
            return weatherIcon;
        }

        public void setWeatherIcon(String weatherIcon) {
            this.weatherIcon = weatherIcon;
        }

        public double getTempMaxCelsius() {
            return tempMaxCelsius;
        }

        public void setTempMaxCelsius(double tempMaxCelsius) {
            this.tempMaxCelsius = tempMaxCelsius;
        }

        public double getTempMinCelsius() {
            return tempMinCelsius;
        }

        public void setTempMinCelsius(double tempMinCelsius) {
            this.tempMinCelsius = tempMinCelsius;
        }

        public double getPrecipitationSumMm() {
            return precipitationSumMm;
        }

        public void setPrecipitationSumMm(double precipitationSumMm) {
            this.precipitationSumMm = precipitationSumMm;
        }

        public int getPrecipitationProbabilityMax() {
            return precipitationProbabilityMax;
        }

        public void setPrecipitationProbabilityMax(int precipitationProbabilityMax) {
            this.precipitationProbabilityMax = precipitationProbabilityMax;
        }
    }

    public static class LocationSearchResult {
        private String name;
        private String admin1;
        private String country;
        private double latitude;
        private double longitude;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAdmin1() {
            return admin1;
        }

        public void setAdmin1(String admin1) {
            this.admin1 = admin1;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public double getLatitude() {
            return latitude;
        }

        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public int getAtmosphericHumidityPercent() {
        return atmosphericHumidityPercent;
    }

    public void setAtmosphericHumidityPercent(int atmosphericHumidityPercent) {
        this.atmosphericHumidityPercent = atmosphericHumidityPercent;
    }

    public double getWindSpeedKmh() {
        return windSpeedKmh;
    }

    public void setWindSpeedKmh(double windSpeedKmh) {
        this.windSpeedKmh = windSpeedKmh;
    }

    public double getCurrentRainfallMm() {
        return currentRainfallMm;
    }

    public void setCurrentRainfallMm(double currentRainfallMm) {
        this.currentRainfallMm = currentRainfallMm;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public String getWeatherIcon() {
        return weatherIcon;
    }

    public void setWeatherIcon(String weatherIcon) {
        this.weatherIcon = weatherIcon;
    }

    public String getObservedAt() {
        return observedAt;
    }

    public void setObservedAt(String observedAt) {
        this.observedAt = observedAt;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getSoilMoistureNote() {
        return soilMoistureNote;
    }

    public void setSoilMoistureNote(String soilMoistureNote) {
        this.soilMoistureNote = soilMoistureNote;
    }

    public List<DailyForecast> getForecast() {
        return forecast;
    }

    public void setForecast(List<DailyForecast> forecast) {
        this.forecast = forecast;
    }

    public List<String> getAdvisorySuggestions() {
        return advisorySuggestions;
    }

    public void setAdvisorySuggestions(List<String> advisorySuggestions) {
        this.advisorySuggestions = advisorySuggestions;
    }
}
