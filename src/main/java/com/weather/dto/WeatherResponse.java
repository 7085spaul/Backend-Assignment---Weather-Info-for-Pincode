package com.weather.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * DTO for weather information response
 */
@Schema(description = "Weather information response")
public class WeatherResponse {
    
    @Schema(description = "Pincode for which weather information is provided", example = "411014")
    private String pincode;
    
    @Schema(description = "Date for which weather information is provided", example = "2020-10-15")
    private String weatherDate;
    
    @Schema(description = "Temperature in Celsius", example = "28.5")
    private Double temperature;
    
    @Schema(description = "Feels like temperature in Celsius", example = "30.2")
    private Double feelsLike;
    
    @Schema(description = "Humidity percentage", example = "65")
    private Integer humidity;
    
    @Schema(description = "Atmospheric pressure in hPa", example = "1013.25")
    private Double pressure;
    
    @Schema(description = "Wind speed in meters per second", example = "3.5")
    private Double windSpeed;
    
    @Schema(description = "Wind direction in degrees", example = "180")
    private Integer windDirection;
    
    @Schema(description = "Visibility in meters", example = "10000")
    private Double visibility;
    
    @Schema(description = "Cloudiness percentage", example = "40")
    private Integer cloudiness;
    
    @Schema(description = "Main weather condition", example = "Clear")
    private String weatherCondition;
    
    @Schema(description = "Detailed weather description", example = "clear sky")
    private String weatherDescription;
    
    @Schema(description = "Weather icon code", example = "01d")
    private String iconCode;
    
    @Schema(description = "Sunrise time", example = "2020-10-15T06:30:00")
    private LocalDateTime sunrise;
    
    @Schema(description = "Sunset time", example = "2020-10-15T18:15:00")
    private LocalDateTime sunset;
    
    @Schema(description = "Data source", example = "OPENWEATHER_API")
    private String dataSource;
    
    @Schema(description = "Response timestamp", example = "2020-10-15T12:00:00")
    private LocalDateTime responseTimestamp;
    
    @Schema(description = "Cache hit indicator", example = "false")
    private Boolean cached;

    // Constructors
    public WeatherResponse() {
        this.responseTimestamp = LocalDateTime.now();
        this.cached = false;
    }

    public WeatherResponse(String pincode, String weatherDate, Double temperature, String weatherCondition) {
        this();
        this.pincode = pincode;
        this.weatherDate = weatherDate;
        this.temperature = temperature;
        this.weatherCondition = weatherCondition;
    }

    // Getters and Setters
    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getWeatherDate() {
        return weatherDate;
    }

    public void setWeatherDate(String weatherDate) {
        this.weatherDate = weatherDate;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getFeelsLike() {
        return feelsLike;
    }

    public void setFeelsLike(Double feelsLike) {
        this.feelsLike = feelsLike;
    }

    public Integer getHumidity() {
        return humidity;
    }

    public void setHumidity(Integer humidity) {
        this.humidity = humidity;
    }

    public Double getPressure() {
        return pressure;
    }

    public void setPressure(Double pressure) {
        this.pressure = pressure;
    }

    public Double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(Double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public Integer getWindDirection() {
        return windDirection;
    }

    public void setWindDirection(Integer windDirection) {
        this.windDirection = windDirection;
    }

    public Double getVisibility() {
        return visibility;
    }

    public void setVisibility(Double visibility) {
        this.visibility = visibility;
    }

    public Integer getCloudiness() {
        return cloudiness;
    }

    public void setCloudiness(Integer cloudiness) {
        this.cloudiness = cloudiness;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public void setWeatherDescription(String weatherDescription) {
        this.weatherDescription = weatherDescription;
    }

    public String getIconCode() {
        return iconCode;
    }

    public void setIconCode(String iconCode) {
        this.iconCode = iconCode;
    }

    public LocalDateTime getSunrise() {
        return sunrise;
    }

    public void setSunrise(LocalDateTime sunrise) {
        this.sunrise = sunrise;
    }

    public LocalDateTime getSunset() {
        return sunset;
    }

    public void setSunset(LocalDateTime sunset) {
        this.sunset = sunset;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public LocalDateTime getResponseTimestamp() {
        return responseTimestamp;
    }

    public void setResponseTimestamp(LocalDateTime responseTimestamp) {
        this.responseTimestamp = responseTimestamp;
    }

    public Boolean getCached() {
        return cached;
    }

    public void setCached(Boolean cached) {
        this.cached = cached;
    }

    @Override
    public String toString() {
        return "WeatherResponse{" +
                "pincode='" + pincode + '\'' +
                ", weatherDate='" + weatherDate + '\'' +
                ", temperature=" + temperature +
                ", weatherCondition='" + weatherCondition + '\'' +
                ", cached=" + cached +
                '}';
    }
}
