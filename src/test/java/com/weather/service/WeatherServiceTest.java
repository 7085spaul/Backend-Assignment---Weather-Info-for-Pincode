package com.weather.service;

import com.weather.dto.GeocodingResponse;
import com.weather.dto.WeatherApiResponse;
import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.entity.Pincode;
import com.weather.entity.WeatherData;
import com.weather.repository.PincodeRepository;
import com.weather.repository.WeatherDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Test class for WeatherService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Weather Service Tests")
class WeatherServiceTest {

    @Mock
    private PincodeRepository pincodeRepository;

    @Mock
    private WeatherDataRepository weatherDataRepository;

    @Mock
    private OpenWeatherApiService openWeatherApiService;

    @InjectMocks
    private WeatherService weatherService;

    private WeatherRequest weatherRequest;
    private Pincode testPincode;
    private WeatherData testWeatherData;
    private GeocodingResponse geocodingResponse;
    private WeatherApiResponse weatherApiResponse;

    @BeforeEach
    void setUp() {
        weatherRequest = new WeatherRequest("411014", "2020-10-15");

        // Create test pincode
        testPincode = new Pincode();
        testPincode.setId(1L);
        testPincode.setPincode("411014");
        testPincode.setLatitude(18.5204);
        testPincode.setLongitude(73.8567);
        testPincode.setCountryCode("IN");
        testPincode.setCityName("Pune");
        testPincode.setStateName("Maharashtra");

        // Create test weather data
        testWeatherData = new WeatherData();
        testWeatherData.setId(1L);
        testWeatherData.setPincode(testPincode);
        testWeatherData.setWeatherDate(LocalDate.of(2020, 10, 15));
        testWeatherData.setTemperature(28.5);
        testWeatherData.setFeelsLike(30.2);
        testWeatherData.setHumidity(65);
        testWeatherData.setPressure(1013.25);
        testWeatherData.setWindSpeed(3.5);
        testWeatherData.setWindDirection(180);
        testWeatherData.setVisibility(10.0);
        testWeatherData.setCloudiness(40);
        testWeatherData.setWeatherCondition("Clear");
        testWeatherData.setWeatherDescription("clear sky");
        testWeatherData.setIconCode("01d");
        testWeatherData.setDataSource("OPENWEATHER_API");

        // Create geocoding response
        geocodingResponse = new GeocodingResponse();
        geocodingResponse.setLat(18.5204);
        geocodingResponse.setLon(73.8567);
        geocodingResponse.setName("Pune");
        geocodingResponse.setCountry("IN");
        geocodingResponse.setState("Maharashtra");

        // Create weather API response
        weatherApiResponse = new WeatherApiResponse();
        weatherApiResponse.setName("Pune");

        // Create main weather data
        WeatherApiResponse.Main main = new WeatherApiResponse.Main();
        main.setTemp(28.5);
        main.setFeelsLike(30.2);
        main.setHumidity(65);
        main.setPressure(1013.25);
        weatherApiResponse.setMain(main);

        // Create weather condition
        WeatherApiResponse.Weather weather = new WeatherApiResponse.Weather();
        weather.setMain("Clear");
        weather.setDescription("clear sky");
        weather.setIcon("01d");
        weatherApiResponse.setWeather(new WeatherApiResponse.Weather[]{weather});

        // Create wind data
        WeatherApiResponse.Wind wind = new WeatherApiResponse.Wind();
        wind.setSpeed(3.5);
        wind.setDeg(180);
        weatherApiResponse.setWind(wind);

        // Create clouds data
        WeatherApiResponse.Clouds clouds = new WeatherApiResponse.Clouds();
        clouds.setAll(40);
        weatherApiResponse.setClouds(clouds);

        weatherApiResponse.setVisibility(10000);

        // Create sys data
        WeatherApiResponse.Sys sys = new WeatherApiResponse.Sys();
        sys.setSunrise(1602729000L); // 2020-10-15 06:30:00 UTC
        sys.setSunset(1602768500L);  // 2020-10-15 18:15:00 UTC
        weatherApiResponse.setSys(sys);
    }

    @Test
    @DisplayName("Should return cached weather data when found in database")
    void shouldReturnCachedWeatherDataWhenFoundInDatabase() {
        // Given
        when(pincodeRepository.findByPincode("411014")).thenReturn(Optional.of(testPincode));
        when(weatherDataRepository.findByPincodeAndWeatherDate(
                eq(testPincode), eq(LocalDate.of(2020, 10, 15))))
                .thenReturn(Optional.of(testWeatherData));

        // When
        WeatherResponse response = weatherService.getWeatherInfo(weatherRequest);

        // Then
        assertNotNull(response);
        assertEquals("411014", response.getPincode());
        assertEquals("2020-10-15", response.getWeatherDate());
        assertEquals(28.5, response.getTemperature());
        assertEquals("Clear", response.getWeatherCondition());
        assertTrue(response.getCached());

        // Verify no API calls were made
        verify(openWeatherApiService, never()).getCoordinatesForPincode(anyString(), anyString());
        verify(openWeatherApiService, never()).getWeatherForCoordinates(anyDouble(), anyDouble());
    }

    @Test
    @DisplayName("Should fetch and save weather data when not found in database")
    void shouldFetchAndSaveWeatherDataWhenNotFoundInDatabase() {
        // Given
        when(pincodeRepository.findByPincode("411014")).thenReturn(Optional.empty());
        when(openWeatherApiService.getCoordinatesForPincode("411014", "IN"))
                .thenReturn(Mono.just(geocodingResponse));
        when(openWeatherApiService.getWeatherForCoordinates(18.5204, 73.8567))
                .thenReturn(Mono.just(weatherApiResponse));
        when(pincodeRepository.save(any(Pincode.class))).thenReturn(testPincode);
        when(weatherDataRepository.save(any(WeatherData.class))).thenReturn(testWeatherData);

        // When
        WeatherResponse response = weatherService.getWeatherInfo(weatherRequest);

        // Then
        assertNotNull(response);
        assertEquals("411014", response.getPincode());
        assertEquals("2020-10-15", response.getWeatherDate());
        assertEquals(28.5, response.getTemperature());
        assertEquals("Clear", response.getWeatherCondition());
        assertFalse(response.getCached());

        // Verify API calls were made
        verify(openWeatherApiService, times(1)).getCoordinatesForPincode("411014", "IN");
        verify(openWeatherApiService, times(1)).getWeatherForCoordinates(18.5204, 73.8567);
        verify(pincodeRepository, times(1)).save(any(Pincode.class));
        verify(weatherDataRepository, times(1)).save(any(WeatherData.class));
    }

    @Test
    @DisplayName("Should use existing pincode when fetching new weather data")
    void shouldUseExistingPincodeWhenFetchingNewWeatherData() {
        // Given
        when(pincodeRepository.findByPincode("411014")).thenReturn(Optional.of(testPincode));
        when(weatherDataRepository.findByPincodeAndWeatherDate(
                eq(testPincode), eq(LocalDate.of(2020, 10, 15))))
                .thenReturn(Optional.empty());
        when(openWeatherApiService.getWeatherForCoordinates(18.5204, 73.8567))
                .thenReturn(Mono.just(weatherApiResponse));
        when(weatherDataRepository.save(any(WeatherData.class))).thenReturn(testWeatherData);

        // When
        WeatherResponse response = weatherService.getWeatherInfo(weatherRequest);

        // Then
        assertNotNull(response);
        assertEquals("411014", response.getPincode());
        assertEquals(28.5, response.getTemperature());
        assertFalse(response.getCached());

        // Verify API calls were made but pincode was not saved again
        verify(openWeatherApiService, never()).getCoordinatesForPincode(anyString(), anyString());
        verify(openWeatherApiService, times(1)).getWeatherForCoordinates(18.5204, 73.8567);
        verify(pincodeRepository, never()).save(any(Pincode.class));
        verify(weatherDataRepository, times(1)).save(any(WeatherData.class));
    }

    @Test
    @DisplayName("Should throw exception when coordinates not found")
    void shouldThrowExceptionWhenCoordinatesNotFound() {
        // Given
        when(pincodeRepository.findByPincode("411014")).thenReturn(Optional.empty());
        when(openWeatherApiService.getCoordinatesForPincode("411014", "IN"))
                .thenReturn(Mono.just((GeocodingResponse) null));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> weatherService.getWeatherInfo(weatherRequest));
        
        assertTrue(exception.getMessage().contains("No coordinates found for pincode"));
    }

    @Test
    @DisplayName("Should throw exception when weather API fails")
    void shouldThrowExceptionWhenWeatherApiFails() {
        // Given
        when(pincodeRepository.findByPincode("411014")).thenReturn(Optional.empty());
        when(openWeatherApiService.getCoordinatesForPincode("411014", "IN"))
                .thenReturn(Mono.just(geocodingResponse));
        when(openWeatherApiService.getWeatherForCoordinates(18.5204, 73.8567))
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> weatherService.getWeatherInfo(weatherRequest));
        
        assertTrue(exception.getMessage().contains("Failed to fetch weather data"));
    }

    @Test
    @DisplayName("Should handle invalid date format")
    void shouldHandleInvalidDateFormat() {
        // Given
        WeatherRequest invalidRequest = new WeatherRequest("411014", "invalid-date");

        // When & Then
        assertThrows(IllegalArgumentException.class, 
                () -> invalidRequest.getWeatherDate());
    }

    @Test
    @DisplayName("Should convert API response to weather data correctly")
    void shouldConvertApiResponseToWeatherDataCorrectly() {
        // Given
        when(pincodeRepository.findByPincode("411014")).thenReturn(Optional.empty());
        when(openWeatherApiService.getCoordinatesForPincode("411014", "IN"))
                .thenReturn(Mono.just(geocodingResponse));
        when(openWeatherApiService.getWeatherForCoordinates(18.5204, 73.8567))
                .thenReturn(Mono.just(weatherApiResponse));
        when(pincodeRepository.save(any(Pincode.class))).thenReturn(testPincode);
        when(weatherDataRepository.save(any(WeatherData.class))).thenAnswer(invocation -> {
            WeatherData savedData = invocation.getArgument(0);
            savedData.setId(1L);
            return savedData;
        });

        // When
        WeatherResponse response = weatherService.getWeatherInfo(weatherRequest);

        // Then
        assertNotNull(response);
        assertEquals(28.5, response.getTemperature());
        assertEquals(30.2, response.getFeelsLike());
        assertEquals(65, response.getHumidity());
        assertEquals(1013.25, response.getPressure());
        assertEquals(3.5, response.getWindSpeed());
        assertEquals(180, response.getWindDirection());
        assertEquals(10.0, response.getVisibility()); // Converted from meters to km
        assertEquals(40, response.getCloudiness());
        assertEquals("Clear", response.getWeatherCondition());
        assertEquals("clear sky", response.getWeatherDescription());
        assertEquals("01d", response.getIconCode());
        assertNotNull(response.getSunrise());
        assertNotNull(response.getSunset());
        assertEquals("OPENWEATHER_API", response.getDataSource());
    }
}
