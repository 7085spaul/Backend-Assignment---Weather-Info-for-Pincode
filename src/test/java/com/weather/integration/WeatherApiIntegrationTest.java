package com.weather.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.WeatherInfoApiApplication;
import com.weather.entity.Pincode;
import com.weather.entity.WeatherData;
import com.weather.repository.PincodeRepository;
import com.weather.repository.WeatherDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Weather API
 */
@SpringBootTest(classes = WeatherInfoApiApplication.class)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@DisplayName("Weather API Integration Tests")
class WeatherApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private PincodeRepository pincodeRepository;

    @Autowired
    private WeatherDataRepository weatherDataRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        
        // Clean up database before each test
        weatherDataRepository.deleteAll();
        pincodeRepository.deleteAll();
    }

    @Test
    @DisplayName("Should return cached weather data when exists in database")
    @Transactional
    void shouldReturnCachedWeatherDataWhenExistsInDatabase() throws Exception {
        // Given
        Pincode pincode = createTestPincode();
        pincode = pincodeRepository.save(pincode);

        WeatherData weatherData = createTestWeatherData(pincode);
        weatherDataRepository.save(weatherData);

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\",\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.pincode").value("411014"))
                .andExpect(jsonPath("$.weatherDate").value("2020-10-15"))
                .andExpect(jsonPath("$.temperature").value(28.5))
                .andExpect(jsonPath("$.weatherCondition").value("Clear"))
                .andExpect(jsonPath("$.cached").value(true))
                .andExpect(jsonPath("$.dataSource").value("OPENWEATHER_API"));
    }

    @Test
    @DisplayName("Should return 404 when no data exists for pincode and date")
    @Transactional
    void shouldReturn404WhenNoDataExistsForPincodeAndDate() throws Exception {
        // Given - Only pincode exists, no weather data
        Pincode pincode = createTestPincode();
        pincodeRepository.save(pincode);

        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\",\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 404 when pincode does not exist")
    @Transactional
    void shouldReturn404WhenPincodeDoesNotExist() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"999999\",\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should validate request parameters for POST endpoint")
    void shouldValidateRequestParametersForPostEndpoint() throws Exception {
        // Test missing pincode
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isBadRequest());

        // Test missing date
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\"}"))
                .andExpect(status().isBadRequest());

        // Test invalid pincode format
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"abc123\",\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isBadRequest());

        // Test invalid date format
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\",\"forDate\":\"15-10-2020\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should validate request parameters for GET endpoint")
    void shouldValidateRequestParametersForGetEndpoint() throws Exception {
        // Test missing pincode
        mockMvc.perform(get("/api/v1/weather/info")
                .param("forDate", "2020-10-15"))
                .andExpect(status().isBadRequest());

        // Test missing date
        mockMvc.perform(get("/api/v1/weather/info")
                .param("pincode", "411014"))
                .andExpect(status().isBadRequest());

        // Test invalid pincode format
        mockMvc.perform(get("/api/v1/weather/info")
                .param("pincode", "abc123")
                .param("forDate", "2020-10-15"))
                .andExpect(status().isBadRequest());

        // Test invalid date format
        mockMvc.perform(get("/api/v1/weather/info")
                .param("pincode", "411014")
                .param("forDate", "15-10-2020"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return health check status")
    void shouldReturnHealthCheckStatus() throws Exception {
        mockMvc.perform(get("/api/v1/weather/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Weather API"));
    }

    @Test
    @DisplayName("Should handle GET and POST endpoints consistently")
    @Transactional
    void shouldHandleGetAndPostEndpointsConsistently() throws Exception {
        // Given
        Pincode pincode = createTestPincode();
        pincode = pincodeRepository.save(pincode);

        WeatherData weatherData = createTestWeatherData(pincode);
        weatherDataRepository.save(weatherData);

        // Test POST endpoint
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\",\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pincode").value("411014"))
                .andExpect(jsonPath("$.cached").value(true));

        // Test GET endpoint
        mockMvc.perform(get("/api/v1/weather/info")
                .param("pincode", "411014")
                .param("forDate", "2020-10-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pincode").value("411014"))
                .andExpect(jsonPath("$.cached").value(true));
    }

    @Test
    @DisplayName("Should return different weather data for different dates")
    @Transactional
    void shouldReturnDifferentWeatherDataForDifferentDates() throws Exception {
        // Given
        Pincode pincode = createTestPincode();
        pincode = pincodeRepository.save(pincode);

        // Create weather data for first date
        WeatherData weatherData1 = createTestWeatherData(pincode);
        weatherData1.setWeatherDate(LocalDate.of(2020, 10, 15));
        weatherData1.setTemperature(28.5);
        weatherDataRepository.save(weatherData1);

        // Create weather data for second date
        WeatherData weatherData2 = createTestWeatherData(pincode);
        weatherData2.setWeatherDate(LocalDate.of(2020, 10, 16));
        weatherData2.setTemperature(29.0);
        weatherDataRepository.save(weatherData2);

        // Test first date
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\",\"forDate\":\"2020-10-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperature").value(28.5));

        // Test second date
        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pincode\":\"411014\",\"forDate\":\"2020-10-16\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperature").value(29.0));
    }

    private Pincode createTestPincode() {
        Pincode pincode = new Pincode();
        pincode.setPincode("411014");
        pincode.setLatitude(18.5204);
        pincode.setLongitude(73.8567);
        pincode.setCountryCode("IN");
        pincode.setCityName("Pune");
        pincode.setStateName("Maharashtra");
        return pincode;
    }

    private WeatherData createTestWeatherData(Pincode pincode) {
        WeatherData weatherData = new WeatherData();
        weatherData.setPincode(pincode);
        weatherData.setWeatherDate(LocalDate.of(2020, 10, 15));
        weatherData.setTemperature(28.5);
        weatherData.setFeelsLike(30.2);
        weatherData.setHumidity(65);
        weatherData.setPressure(1013.25);
        weatherData.setWindSpeed(3.5);
        weatherData.setWindDirection(180);
        weatherData.setVisibility(10.0);
        weatherData.setCloudiness(40);
        weatherData.setWeatherCondition("Clear");
        weatherData.setWeatherDescription("clear sky");
        weatherData.setIconCode("01d");
        weatherData.setDataSource("OPENWEATHER_API");
        return weatherData;
    }
}
