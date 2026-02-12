package com.weather.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for OpenWeather API
 */
@Component
@ConfigurationProperties(prefix = "openweather")
public class OpenWeatherProperties {
    
    private String apiKey;
    private String geocodingUrl;
    private String weatherUrl;

    // Getters and Setters
    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getGeocodingUrl() {
        return geocodingUrl;
    }

    public void setGeocodingUrl(String geocodingUrl) {
        this.geocodingUrl = geocodingUrl;
    }

    public String getWeatherUrl() {
        return weatherUrl;
    }

    public void setWeatherUrl(String weatherUrl) {
        this.weatherUrl = weatherUrl;
    }

    @Override
    public String toString() {
        return "OpenWeatherProperties{" +
                "apiKey='" + apiKey + '\'' +
                ", geocodingUrl='" + geocodingUrl + '\'' +
                ", weatherUrl='" + weatherUrl + '\'' +
                '}';
    }
}
