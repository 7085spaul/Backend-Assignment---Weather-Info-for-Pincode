package com.weather.service;

import com.weather.dto.GeocodingResponse;
import com.weather.dto.WeatherApiResponse;
import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.entity.Pincode;
import com.weather.entity.WeatherData;
import com.weather.repository.PincodeRepository;
import com.weather.repository.WeatherDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

/**
 * Service for weather information operations with caching optimization
 */
@Service
@Transactional
public class WeatherService {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    
    private final PincodeRepository pincodeRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final OpenWeatherApiService openWeatherApiService;

    @Autowired
    public WeatherService(PincodeRepository pincodeRepository, 
                         WeatherDataRepository weatherDataRepository,
                         OpenWeatherApiService openWeatherApiService) {
        this.pincodeRepository = pincodeRepository;
        this.weatherDataRepository = weatherDataRepository;
        this.openWeatherApiService = openWeatherApiService;
    }

    /**
     * Get weather information for a pincode and date with caching optimization
     * 
     * @param weatherRequest the weather request containing pincode and date
     * @return WeatherResponse containing weather information
     * @throws RuntimeException if weather data cannot be retrieved
     */
    @Cacheable(value = "weatherCache", key = "#weatherRequest.pincode + ':' + #weatherRequest.forDate")
    public WeatherResponse getWeatherInfo(WeatherRequest weatherRequest) {
        logger.info("Processing weather request for pincode: {}, date: {}", 
                weatherRequest.getPincode(), weatherRequest.getForDate());

        LocalDate weatherDate = weatherRequest.getWeatherDate();
        String pincode = weatherRequest.getPincode();

        // Check if weather data exists in database
        Optional<WeatherData> existingWeatherData = getWeatherDataFromDatabase(pincode, weatherDate);
        
        if (existingWeatherData.isPresent()) {
            logger.info("Weather data found in database for pincode: {}, date: {}", pincode, weatherDate);
            WeatherResponse response = convertToWeatherResponse(existingWeatherData.get());
            response.setCached(true);
            return response;
        }

        // Weather data not found in database, fetch from API
        logger.info("Weather data not found in database, fetching from API for pincode: {}, date: {}", 
                pincode, weatherDate);
        
        return fetchAndSaveWeatherData(pincode, weatherDate);
    }

    /**
     * Get weather data from database
     */
    private Optional<WeatherData> getWeatherDataFromDatabase(String pincode, LocalDate weatherDate) {
        Optional<Pincode> pincodeEntity = pincodeRepository.findByPincode(pincode);
        
        if (pincodeEntity.isPresent()) {
            return weatherDataRepository.findByPincodeAndWeatherDate(pincodeEntity.get(), weatherDate);
        }
        
        return Optional.empty();
    }

    /**
     * Fetch weather data from API and save to database
     */
    private WeatherResponse fetchAndSaveWeatherData(String pincode, LocalDate weatherDate) {
        try {
            // Get or create pincode entity
            Pincode pincodeEntity = getOrCreatePincode(pincode);
            
            // Fetch weather data from API
            WeatherApiResponse apiResponse = openWeatherApiService
                    .getWeatherForPincode(pincode, "IN")
                    .block(); // Block for synchronous operation
            
            if (apiResponse == null) {
                throw new RuntimeException("No weather data available for pincode: " + pincode);
            }
            
            // Convert and save weather data
            WeatherData weatherData = convertToWeatherData(apiResponse, pincodeEntity, weatherDate);
            weatherData = weatherDataRepository.save(weatherData);
            
            logger.info("Weather data saved to database for pincode: {}, date: {}", pincode, weatherDate);
            
            WeatherResponse response = convertToWeatherResponse(weatherData);
            response.setCached(false);
            return response;
            
        } catch (Exception e) {
            logger.error("Error fetching and saving weather data for pincode: {}, date: {}", 
                    pincode, weatherDate, e);
            throw new RuntimeException("Failed to fetch weather data: " + e.getMessage(), e);
        }
    }

    /**
     * Get existing pincode or create new one by fetching coordinates from API
     */
    private Pincode getOrCreatePincode(String pincode) {
        Optional<Pincode> existingPincode = pincodeRepository.findByPincode(pincode);
        
        if (existingPincode.isPresent()) {
            return existingPincode.get();
        }
        
        // Fetch coordinates from API
        GeocodingResponse geocodingResponse = openWeatherApiService
                .getCoordinatesForPincode(pincode, "IN")
                .block();
        
        if (geocodingResponse == null) {
            throw new RuntimeException("No coordinates found for pincode: " + pincode);
        }
        
        // Create new pincode entity
        Pincode newPincode = new Pincode();
        newPincode.setPincode(pincode);
        newPincode.setLatitude(geocodingResponse.getLat());
        newPincode.setLongitude(geocodingResponse.getLon());
        newPincode.setCountryCode(geocodingResponse.getCountry());
        newPincode.setCityName(geocodingResponse.getName());
        newPincode.setStateName(geocodingResponse.getState());
        
        newPincode = pincodeRepository.save(newPincode);
        logger.info("New pincode saved to database: {}", newPincode);
        
        return newPincode;
    }

    /**
     * Convert WeatherApiResponse to WeatherData entity
     */
    private WeatherData convertToWeatherData(WeatherApiResponse apiResponse, Pincode pincode, LocalDate weatherDate) {
        WeatherData weatherData = new WeatherData();
        weatherData.setPincode(pincode);
        weatherData.setWeatherDate(weatherDate);
        
        if (apiResponse.getMain() != null) {
            weatherData.setTemperature(apiResponse.getMain().getTemp());
            weatherData.setFeelsLike(apiResponse.getMain().getFeelsLike());
            weatherData.setHumidity(apiResponse.getMain().getHumidity());
            weatherData.setPressure(apiResponse.getMain().getPressure());
        }
        
        if (apiResponse.getWind() != null) {
            weatherData.setWindSpeed(apiResponse.getWind().getSpeed());
            weatherData.setWindDirection(apiResponse.getWind().getDeg());
        }
        
        if (apiResponse.getClouds() != null) {
            weatherData.setCloudiness(apiResponse.getClouds().getAll());
        }
        
        weatherData.setVisibility(apiResponse.getVisibility() != null ? 
                apiResponse.getVisibility() / 1000.0 : null); // Convert to km
        
        if (apiResponse.getWeather() != null && apiResponse.getWeather().length > 0) {
            weatherData.setWeatherCondition(apiResponse.getWeather()[0].getMain());
            weatherData.setWeatherDescription(apiResponse.getWeather()[0].getDescription());
            weatherData.setIconCode(apiResponse.getWeather()[0].getIcon());
        }
        
        if (apiResponse.getSys() != null) {
            if (apiResponse.getSys().getSunrise() != null) {
                weatherData.setSunrise(LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(apiResponse.getSys().getSunrise()), 
                        ZoneId.systemDefault()));
            }
            if (apiResponse.getSys().getSunset() != null) {
                weatherData.setSunset(LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(apiResponse.getSys().getSunset()), 
                        ZoneId.systemDefault()));
            }
        }
        
        weatherData.setDataSource("OPENWEATHER_API");
        
        return weatherData;
    }

    /**
     * Convert WeatherData entity to WeatherResponse DTO
     */
    private WeatherResponse convertToWeatherResponse(WeatherData weatherData) {
        WeatherResponse response = new WeatherResponse();
        
        response.setPincode(weatherData.getPincode().getPincode());
        response.setWeatherDate(weatherData.getWeatherDate().toString());
        response.setTemperature(weatherData.getTemperature());
        response.setFeelsLike(weatherData.getFeelsLike());
        response.setHumidity(weatherData.getHumidity());
        response.setPressure(weatherData.getPressure());
        response.setWindSpeed(weatherData.getWindSpeed());
        response.setWindDirection(weatherData.getWindDirection());
        response.setVisibility(weatherData.getVisibility());
        response.setCloudiness(weatherData.getCloudiness());
        response.setWeatherCondition(weatherData.getWeatherCondition());
        response.setWeatherDescription(weatherData.getWeatherDescription());
        response.setIconCode(weatherData.getIconCode());
        response.setSunrise(weatherData.getSunrise());
        response.setSunset(weatherData.getSunset());
        response.setDataSource(weatherData.getDataSource());
        response.setResponseTimestamp(LocalDateTime.now());
        
        return response;
    }
}
