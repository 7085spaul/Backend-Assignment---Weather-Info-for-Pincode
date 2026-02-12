package com.weather.repository;

import com.weather.entity.Pincode;
import com.weather.entity.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for WeatherDataRepository
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Weather Data Repository Tests")
class WeatherDataRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private WeatherDataRepository weatherDataRepository;

    @Autowired
    private PincodeRepository pincodeRepository;

    private Pincode testPincode;
    private WeatherData testWeatherData;

    @BeforeEach
    void setUp() {
        // Create and save test pincode
        testPincode = new Pincode();
        testPincode.setPincode("411014");
        testPincode.setLatitude(18.5204);
        testPincode.setLongitude(73.8567);
        testPincode.setCountryCode("IN");
        testPincode.setCityName("Pune");
        testPincode.setStateName("Maharashtra");
        testPincode = pincodeRepository.save(testPincode);

        // Create test weather data
        testWeatherData = new WeatherData();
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
        testWeatherData.setSunrise(LocalDateTime.of(2020, 10, 15, 6, 30));
        testWeatherData.setSunset(LocalDateTime.of(2020, 10, 15, 18, 15));
        testWeatherData.setDataSource("OPENWEATHER_API");
    }

    @Test
    @DisplayName("Should save weather data successfully")
    void shouldSaveWeatherDataSuccessfully() {
        // When
        WeatherData savedWeatherData = weatherDataRepository.save(testWeatherData);

        // Then
        assertNotNull(savedWeatherData.getId());
        assertEquals(testPincode.getId(), savedWeatherData.getPincode().getId());
        assertEquals(LocalDate.of(2020, 10, 15), savedWeatherData.getWeatherDate());
        assertEquals(28.5, savedWeatherData.getTemperature());
        assertEquals("Clear", savedWeatherData.getWeatherCondition());
        assertEquals("OPENWEATHER_API", savedWeatherData.getDataSource());
        assertNotNull(savedWeatherData.getCreatedAt());
        assertNotNull(savedWeatherData.getUpdatedAt());
    }

    @Test
    @DisplayName("Should find weather data by pincode and date")
    void shouldFindWeatherDataByPincodeAndDate() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        // When
        Optional<WeatherData> foundWeatherData = weatherDataRepository
                .findByPincodeAndWeatherDate(testPincode, LocalDate.of(2020, 10, 15));

        // Then
        assertTrue(foundWeatherData.isPresent());
        assertEquals(28.5, foundWeatherData.get().getTemperature());
        assertEquals("Clear", foundWeatherData.get().getWeatherCondition());
        assertEquals(LocalDate.of(2020, 10, 15), foundWeatherData.get().getWeatherDate());
    }

    @Test
    @DisplayName("Should find weather data by pincode ID and date")
    void shouldFindWeatherDataByPincodeIdAndDate() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        // When
        Optional<WeatherData> foundWeatherData = weatherDataRepository
                .findByPincodeIdAndWeatherDate(testPincode.getId(), LocalDate.of(2020, 10, 15));

        // Then
        assertTrue(foundWeatherData.isPresent());
        assertEquals(28.5, foundWeatherData.get().getTemperature());
        assertEquals("Clear", foundWeatherData.get().getWeatherCondition());
    }

    @Test
    @DisplayName("Should return empty when weather data not found")
    void shouldReturnEmptyWhenWeatherDataNotFound() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        // When
        Optional<WeatherData> foundWeatherData = weatherDataRepository
                .findByPincodeAndWeatherDate(testPincode, LocalDate.of(2020, 10, 16));

        // Then
        assertFalse(foundWeatherData.isPresent());
    }

    @Test
    @DisplayName("Should find all weather data for pincode ordered by date desc")
    void shouldFindAllWeatherDataForPincodeOrderedByDateDesc() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        WeatherData olderWeatherData = new WeatherData();
        olderWeatherData.setPincode(testPincode);
        olderWeatherData.setWeatherDate(LocalDate.of(2020, 10, 14));
        olderWeatherData.setTemperature(27.5);
        olderWeatherData.setWeatherCondition("Cloudy");
        olderWeatherData.setDataSource("OPENWEATHER_API");
        entityManager.persistAndFlush(olderWeatherData);

        // When
        List<WeatherData> weatherDataList = weatherDataRepository
                .findByPincodeOrderByWeatherDateDesc(testPincode);

        // Then
        assertEquals(2, weatherDataList.size());
        assertEquals(LocalDate.of(2020, 10, 15), weatherDataList.get(0).getWeatherDate());
        assertEquals(LocalDate.of(2020, 10, 14), weatherDataList.get(1).getWeatherDate());
    }

    @Test
    @DisplayName("Should find weather data for date range")
    void shouldFindWeatherDataForDateRange() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        WeatherData olderWeatherData = new WeatherData();
        olderWeatherData.setPincode(testPincode);
        olderWeatherData.setWeatherDate(LocalDate.of(2020, 10, 14));
        olderWeatherData.setTemperature(27.5);
        olderWeatherData.setWeatherCondition("Cloudy");
        olderWeatherData.setDataSource("OPENWEATHER_API");
        entityManager.persistAndFlush(olderWeatherData);

        // When
        List<WeatherData> weatherDataList = weatherDataRepository.findByPincodeAndDateRange(
                testPincode, 
                LocalDate.of(2020, 10, 14), 
                LocalDate.of(2020, 10, 15)
        );

        // Then
        assertEquals(2, weatherDataList.size());
        assertTrue(weatherDataList.stream()
                .anyMatch(wd -> wd.getWeatherDate().equals(LocalDate.of(2020, 10, 15))));
        assertTrue(weatherDataList.stream()
                .anyMatch(wd -> wd.getWeatherDate().equals(LocalDate.of(2020, 10, 14))));
    }

    @Test
    @DisplayName("Should find latest weather data for pincode")
    void shouldFindLatestWeatherDataForPincode() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        WeatherData olderWeatherData = new WeatherData();
        olderWeatherData.setPincode(testPincode);
        olderWeatherData.setWeatherDate(LocalDate.of(2020, 10, 14));
        olderWeatherData.setTemperature(27.5);
        olderWeatherData.setWeatherCondition("Cloudy");
        olderWeatherData.setDataSource("OPENWEATHER_API");
        entityManager.persistAndFlush(olderWeatherData);

        // When
        Optional<WeatherData> latestWeatherData = weatherDataRepository.findLatestByPincode(testPincode);

        // Then
        assertTrue(latestWeatherData.isPresent());
        assertEquals(LocalDate.of(2020, 10, 15), latestWeatherData.get().getWeatherDate());
        assertEquals(28.5, latestWeatherData.get().getTemperature());
    }

    @Test
    @DisplayName("Should count weather records for pincode")
    void shouldCountWeatherRecordsForPincode() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        WeatherData anotherWeatherData = new WeatherData();
        anotherWeatherData.setPincode(testPincode);
        anotherWeatherData.setWeatherDate(LocalDate.of(2020, 10, 16));
        anotherWeatherData.setTemperature(29.0);
        anotherWeatherData.setWeatherCondition("Sunny");
        anotherWeatherData.setDataSource("OPENWEATHER_API");
        entityManager.persistAndFlush(anotherWeatherData);

        // When
        long count = weatherDataRepository.countByPincode(testPincode);

        // Then
        assertEquals(2, count);
    }

    @Test
    @DisplayName("Should check if weather data exists for pincode and date")
    void shouldCheckIfWeatherDataExistsForPincodeAndDate() {
        // Given
        entityManager.persistAndFlush(testWeatherData);

        // When
        boolean exists = weatherDataRepository.existsByPincodeAndWeatherDate(
                testPincode, LocalDate.of(2020, 10, 15));
        boolean notExists = weatherDataRepository.existsByPincodeAndWeatherDate(
                testPincode, LocalDate.of(2020, 10, 16));

        // Then
        assertTrue(exists);
        assertFalse(notExists);
    }
}
