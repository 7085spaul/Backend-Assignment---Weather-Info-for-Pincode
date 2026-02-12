package com.weather.service;

import com.weather.config.OpenWeatherProperties;
import com.weather.dto.GeocodingResponse;
import com.weather.dto.WeatherApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import reactor.core.publisher.Mono;

/**
 * Service for interacting with OpenWeather API
 */
@Service
public class OpenWeatherApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenWeatherApiService.class);
    
    private final WebClient webClient;
    private final OpenWeatherProperties openWeatherProperties;

    @Autowired
    public OpenWeatherApiService(WebClient.Builder webClientBuilder, OpenWeatherProperties openWeatherProperties) {
        this.openWeatherProperties = openWeatherProperties;
        this.webClient = webClientBuilder.build();
    }

    /**
     * Get geographical coordinates for a pincode using OpenWeather Geocoding API
     * 
     * @param pincode the pincode to get coordinates for
     * @param countryCode the country code (optional, defaults to IN for India)
     * @return GeocodingResponse containing coordinates
     * @throws RuntimeException if API call fails
     */
    public Mono<GeocodingResponse> getCoordinatesForPincode(String pincode, String countryCode) {
        logger.debug("Fetching coordinates for pincode: {}", pincode);
        
        String url = String.format("%s?zip=%s,%s&appid=%s", 
                openWeatherProperties.getGeocodingUrl(), 
                pincode, 
                countryCode != null ? countryCode : "IN",
                openWeatherProperties.getApiKey());

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(GeocodingResponse.class)
                .doOnSuccess(response -> {
                    if (response != null) {
                        logger.info("Successfully retrieved coordinates for pincode {}: lat={}, lon={}", 
                                pincode, response.getLat(), response.getLon());
                    } else {
                        logger.warn("No coordinates found for pincode: {}", pincode);
                    }
                })
                .doOnError(error -> {
                    if (error instanceof WebClientResponseException) {
                        WebClientResponseException webEx = (WebClientResponseException) error;
                        logger.error("OpenWeather Geocoding API error - Status: {}, Body: {}", 
                                webEx.getStatusCode(), webEx.getResponseBodyAsString());
                    } else {
                        logger.error("Error fetching coordinates for pincode {}: {}", pincode, error.getMessage());
                    }
                })
                .onErrorMap(error -> new RuntimeException("Failed to fetch coordinates for pincode: " + pincode, error));
    }

    /**
     * Get weather information for given coordinates
     * 
     * @param latitude the latitude
     * @param longitude the longitude
     * @return WeatherApiResponse containing weather information
     * @throws RuntimeException if API call fails
     */
    public Mono<WeatherApiResponse> getWeatherForCoordinates(Double latitude, Double longitude) {
        logger.debug("Fetching weather for coordinates: lat={}, lon={}", latitude, longitude);
        
        String url = String.format("%s?lat=%s&lon=%s&appid=%s&units=metric", 
                openWeatherProperties.getWeatherUrl(), 
                latitude, 
                longitude,
                openWeatherProperties.getApiKey());

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(WeatherApiResponse.class)
                .doOnSuccess(response -> {
                    if (response != null && response.getMain() != null) {
                        logger.info("Successfully retrieved weather for coordinates lat={}, lon={}: temp={}°C, condition={}", 
                                latitude, longitude, 
                                response.getMain().getTemp(), 
                                response.getWeather()[0].getMain());
                    }
                })
                .doOnError(error -> {
                    if (error instanceof WebClientResponseException) {
                        WebClientResponseException webEx = (WebClientResponseException) error;
                        logger.error("OpenWeather Weather API error - Status: {}, Body: {}", 
                                webEx.getStatusCode(), webEx.getResponseBodyAsString());
                    } else {
                        logger.error("Error fetching weather for coordinates lat={}, lon={}: {}", 
                                latitude, longitude, error.getMessage());
                    }
                })
                .onErrorMap(error -> new RuntimeException("Failed to fetch weather data", error));
    }

    /**
     * Get weather information for a pincode
     * 
     * @param pincode the pincode
     * @param countryCode the country code (optional)
     * @return WeatherApiResponse containing weather information
     * @throws RuntimeException if API call fails
     */
    public Mono<WeatherApiResponse> getWeatherForPincode(String pincode, String countryCode) {
        return getCoordinatesForPincode(pincode, countryCode)
                .flatMap(geocodingResponse -> {
                    if (geocodingResponse == null) {
                        return Mono.error(new RuntimeException("No coordinates found for pincode: " + pincode));
                    }
                    return getWeatherForCoordinates(geocodingResponse.getLat(), geocodingResponse.getLon());
                });
    }
}
