package com.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main Spring Boot application class for Weather Info API
 * 
 * @author Weather API Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
public class WeatherInfoApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherInfoApiApplication.class, args);
    }
}
