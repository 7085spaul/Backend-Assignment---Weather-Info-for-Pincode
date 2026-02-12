package com.weather.controller;

import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for WeatherController
 */
@WebMvcTest(WeatherController.class)
@DisplayName("Weather Controller Tests")
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherService weatherService;

    @Autowired
    private ObjectMapper objectMapper;

    private WeatherRequest weatherRequest;
    private WeatherResponse weatherResponse;

    @BeforeEach
    void setUp() {
        weatherRequest = new WeatherRequest("411014", "2020-10-15");

        weatherResponse = new WeatherResponse();
        weatherResponse.setPincode("411014");
        weatherResponse.setWeatherDate("2020-10-15");
        weatherResponse.setTemperature(28.5);
        weatherResponse.setFeelsLike(30.2);
        weatherResponse.setHumidity(65);
        weatherResponse.setPressure(1013.25);
        weatherResponse.setWindSpeed(3.5);
        weatherResponse.setWindDirection(180);
        weatherResponse.setVisibility(10.0);
        weatherResponse.setCloudiness(40);
        weatherResponse.setWeatherCondition("Clear");
        weatherResponse.setWeatherDescription("clear sky");
        weatherResponse.setIconCode("01d");
        weatherResponse.setSunrise(LocalDateTime.of(2020, 10, 15, 6, 30));
        weatherResponse.setSunset(LocalDateTime.of(2020, 10, 15, 18, 15));
        weatherResponse.setDataSource("OPENWEATHER_API");
        weatherResponse.setResponseTimestamp(LocalDateTime.now());
        weatherResponse.setCached(false);
    }

    @Test
    @DisplayName("Should return weather information for valid POST request")
    void shouldReturnWeatherInformationForValidPostRequest() throws Exception {
        // Given
        when(weatherService.getWeatherInfo(any(WeatherRequest.class))).thenReturn(weatherResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(weatherRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.pincode").value("411014"))
                .andExpect(jsonPath("$.weatherDate").value("2020-10-15"))
                .andExpect(jsonPath("$.temperature").value(28.5))
                .andExpect(jsonPath("$.weatherCondition").value("Clear"))
                .andExpect(jsonPath("$.cached").value(false))
                .andExpect(jsonPath("$.dataSource").value("OPENWEATHER_API"));

        verify(weatherService, times(1)).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return weather information for valid GET request")
    void shouldReturnWeatherInformationForValidGetRequest() throws Exception {
        // Given
        when(weatherService.getWeatherInfo(any(WeatherRequest.class))).thenReturn(weatherResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/weather/info")
                .param("pincode", "411014")
                .param("forDate", "2020-10-15"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.pincode").value("411014"))
                .andExpect(jsonPath("$.weatherDate").value("2020-10-15"))
                .andExpect(jsonPath("$.temperature").value(28.5))
                .andExpect(jsonPath("$.weatherCondition").value("Clear"));

        verify(weatherService, times(1)).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 400 for invalid POST request with missing pincode")
    void shouldReturn400ForInvalidPostRequestWithMissingPincode() throws Exception {
        // Given
        WeatherRequest invalidRequest = new WeatherRequest("", "2020-10-15");

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 400 for invalid POST request with invalid date format")
    void shouldReturn400ForInvalidPostRequestWithInvalidDateFormat() throws Exception {
        // Given
        WeatherRequest invalidRequest = new WeatherRequest("411014", "invalid-date");

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 400 for invalid POST request with invalid pincode format")
    void shouldReturn400ForInvalidPostRequestWithInvalidPincodeFormat() throws Exception {
        // Given
        WeatherRequest invalidRequest = new WeatherRequest("abc123", "2020-10-15");

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 400 for GET request with missing parameters")
    void shouldReturn400ForGetRequestWithMissingParameters() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/weather/info")
                .param("pincode", "411014"))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 404 when weather data not found")
    void shouldReturn404WhenWeatherDataNotFound() throws Exception {
        // Given
        when(weatherService.getWeatherInfo(any(WeatherRequest.class)))
                .thenThrow(new RuntimeException("No weather data available for pincode: 411014"));

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(weatherRequest)))
                .andExpect(status().isNotFound());

        verify(weatherService, times(1)).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 500 when service throws runtime exception")
    void shouldReturn500WhenServiceThrowsRuntimeException() throws Exception {
        // Given
        when(weatherService.getWeatherInfo(any(WeatherRequest.class)))
                .thenThrow(new RuntimeException("Service unavailable"));

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(weatherRequest)))
                .andExpect(status().isInternalServerError());

        verify(weatherService, times(1)).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return 400 when service throws illegal argument exception")
    void shouldReturn400WhenServiceThrowsIllegalArgumentException() throws Exception {
        // Given
        when(weatherService.getWeatherInfo(any(WeatherRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid date format"));

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(weatherRequest)))
                .andExpect(status().isBadRequest());

        verify(weatherService, times(1)).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should return health check status")
    void shouldReturnHealthCheckStatus() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/weather/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Weather API"));
    }

    @Test
    @DisplayName("Should handle cached weather data response")
    void shouldHandleCachedWeatherDataResponse() throws Exception {
        // Given
        weatherResponse.setCached(true);
        when(weatherService.getWeatherInfo(any(WeatherRequest.class))).thenReturn(weatherResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(weatherRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cached").value(true));

        verify(weatherService, times(1)).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should validate pincode length constraints")
    void shouldValidatePincodeLengthConstraints() throws Exception {
        // Given
        WeatherRequest invalidRequest = new WeatherRequest("123", "2020-10-15"); // Too short

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should validate pincode maximum length constraints")
    void shouldValidatePincodeMaximumLengthConstraints() throws Exception {
        // Given
        WeatherRequest invalidRequest = new WeatherRequest("12345678901", "2020-10-15"); // Too long

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }

    @Test
    @DisplayName("Should handle empty request body")
    void shouldHandleEmptyRequestBody() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());

        verify(weatherService, never()).getWeatherInfo(any(WeatherRequest.class));
    }
}
