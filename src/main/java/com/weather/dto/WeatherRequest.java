package com.weather.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * DTO for weather information request
 */
@Schema(description = "Weather information request")
public class WeatherRequest {
    
    @NotBlank(message = "Pincode is required")
    @Size(min = 5, max = 10, message = "Pincode must be between 5 and 10 characters")
    @Pattern(regexp = "^[0-9]+$", message = "Pincode must contain only digits")
    @Schema(description = "Pincode for which weather information is requested", 
            example = "411014", 
            required = true)
    private String pincode;
    
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date must be in YYYY-MM-DD format")
    @Schema(description = "Date for which weather information is requested in YYYY-MM-DD format", 
            example = "2020-10-15", 
            required = true)
    private String forDate;

    // Constructors
    public WeatherRequest() {}

    public WeatherRequest(String pincode, String forDate) {
        this.pincode = pincode;
        this.forDate = forDate;
    }

    // Getters and Setters
    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getForDate() {
        return forDate;
    }

    public void setForDate(String forDate) {
        this.forDate = forDate;
    }

    /**
     * Convert string date to LocalDate
     * 
     * @return LocalDate object
     * @throws IllegalArgumentException if date format is invalid
     */
    public LocalDate getWeatherDate() {
        try {
            return LocalDate.parse(forDate, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD format");
        }
    }

    @Override
    public String toString() {
        return "WeatherRequest{" +
                "pincode='" + pincode + '\'' +
                ", forDate='" + forDate + '\'' +
                '}';
    }
}
