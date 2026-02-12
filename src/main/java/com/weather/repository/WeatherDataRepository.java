package com.weather.repository;

import com.weather.entity.WeatherData;
import com.weather.entity.Pincode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for WeatherData entity operations
 */
@Repository
public interface WeatherDataRepository extends JpaRepository<WeatherData, Long> {
    
    /**
     * Find weather data by pincode and date
     * 
     * @param pincode the pincode entity
     * @param weatherDate the weather date
     * @return Optional containing the weather data if found
     */
    Optional<WeatherData> findByPincodeAndWeatherDate(Pincode pincode, LocalDate weatherDate);
    
    /**
     * Find weather data by pincode ID and date
     * 
     * @param pincodeId the pincode ID
     * @param weatherDate the weather date
     * @return Optional containing the weather data if found
     */
    Optional<WeatherData> findByPincodeIdAndWeatherDate(Long pincodeId, LocalDate weatherDate);
    
    /**
     * Find all weather data for a specific pincode
     * 
     * @param pincode the pincode entity
     * @return List of weather data for the pincode
     */
    List<WeatherData> findByPincodeOrderByWeatherDateDesc(Pincode pincode);
    
    /**
     * Find all weather data for a specific pincode ID
     * 
     * @param pincodeId the pincode ID
     * @return List of weather data for the pincode
     */
    List<WeatherData> findByPincodeIdOrderByWeatherDateDesc(Long pincodeId);
    
    /**
     * Find weather data for a date range
     * 
     * @param pincode the pincode entity
     * @param startDate the start date
     * @param endDate the end date
     * @return List of weather data in the date range
     */
    @Query("SELECT wd FROM WeatherData wd WHERE wd.pincode = :pincode AND wd.weatherDate BETWEEN :startDate AND :endDate ORDER BY wd.weatherDate DESC")
    List<WeatherData> findByPincodeAndDateRange(@Param("pincode") Pincode pincode, 
                                               @Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate);
    
    /**
     * Find latest weather data for a pincode
     * 
     * @param pincode the pincode entity
     * @return Optional containing the latest weather data
     */
    @Query("SELECT wd FROM WeatherData wd WHERE wd.pincode = :pincode ORDER BY wd.weatherDate DESC, wd.createdAt DESC")
    Optional<WeatherData> findLatestByPincode(@Param("pincode") Pincode pincode);
    
    /**
     * Count weather records for a pincode
     * 
     * @param pincode the pincode entity
     * @return count of weather records
     */
    long countByPincode(Pincode pincode);
    
    /**
     * Check if weather data exists for pincode and date
     * 
     * @param pincode the pincode entity
     * @param weatherDate the weather date
     * @return true if weather data exists, false otherwise
     */
    boolean existsByPincodeAndWeatherDate(Pincode pincode, LocalDate weatherDate);
}
