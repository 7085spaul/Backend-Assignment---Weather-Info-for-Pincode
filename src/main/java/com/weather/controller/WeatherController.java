package com.weather.controller;

import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for weather information endpoints
 */
@RestController
@RequestMapping("/api/v1/weather")
@Validated
@Tag(name = "Weather API", description = "API endpoints for weather information")
public class WeatherController {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);
    
    private final WeatherService weatherService;

    @Autowired
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * Get weather information for a specific pincode and date
     * 
     * @param weatherRequest the weather request containing pincode and date
     * @return WeatherResponse containing weather information
     */
    @PostMapping("/info")
    @Operation(
        summary = "Get weather information for pincode and date",
        description = "Retrieves weather information for a specific pincode and date. " +
                    "First checks the database cache, if not found, fetches from OpenWeather API " +
                    "and saves the data for future requests to optimize API calls."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Weather information retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = WeatherResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(example = "{\"error\": \"Pincode is required\"}")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Weather data not found for the specified pincode and date",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(example = "{\"error\": \"No weather data available for pincode: 411014\"}")
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(example = "{\"error\": \"Failed to fetch weather data\"}")
            )
        )
    })
    public ResponseEntity<WeatherResponse> getWeatherInfo(
            @Valid @RequestBody WeatherRequest weatherRequest) {
        
        logger.info("Received weather request: {}", weatherRequest);
        
        try {
            WeatherResponse response = weatherService.getWeatherInfo(weatherRequest);
            logger.info("Weather information retrieved successfully for pincode: {}, date: {}", 
                    weatherRequest.getPincode(), weatherRequest.getForDate());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid request parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
            
        } catch (RuntimeException e) {
            logger.error("Error processing weather request for pincode: {}, date: {}", 
                    weatherRequest.getPincode(), weatherRequest.getForDate(), e);
            
            if (e.getMessage().contains("No weather data available") || 
                e.getMessage().contains("No coordinates found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get weather information for a specific pincode and date using GET method
     * 
     * @param pincode the pincode
     * @param forDate the date in YYYY-MM-DD format
     * @return WeatherResponse containing weather information
     */
    @GetMapping("/info")
    @Operation(
        summary = "Get weather information for pincode and date (GET method)",
        description = "Retrieves weather information for a specific pincode and date using GET method. " +
                    "First checks the database cache, if not found, fetches from OpenWeather API " +
                    "and saves the data for future requests to optimize API calls."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Weather information retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = WeatherResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(example = "{\"error\": \"Pincode is required\"}")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Weather data not found for the specified pincode and date",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(example = "{\"error\": \"No weather data available for pincode: 411014\"}")
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(example = "{\"error\": \"Failed to fetch weather data\"}")
            )
        )
    })
    public ResponseEntity<WeatherResponse> getWeatherInfoGet(
            @Parameter(description = "Pincode for which weather information is requested", 
                      example = "411014", required = true)
            @RequestParam String pincode,
            
            @Parameter(description = "Date for which weather information is requested in YYYY-MM-DD format", 
                      example = "2020-10-15", required = true)
            @RequestParam String forDate) {
        
        WeatherRequest weatherRequest = new WeatherRequest(pincode, forDate);
        return getWeatherInfo(weatherRequest);
    }

    /**
     * Health check endpoint
     * 
     * @return health status
     */
    @GetMapping("/health")
    @Operation(
        summary = "Health check endpoint",
        description = "Returns the health status of the weather API service"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Service is healthy",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(example = "{\"status\": \"UP\", \"service\": \"Weather API\"}")
        )
    )
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok()
                .body(new HealthResponse("UP", "Weather API"));
    }

    /**
     * DTO for health response
     */
    public static class HealthResponse {
        private String status;
        private String service;

        public HealthResponse(String status, String service) {
            this.status = status;
            this.service = service;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getService() { return service; }
        public void setService(String service) { this.service = service; }
    }
}
