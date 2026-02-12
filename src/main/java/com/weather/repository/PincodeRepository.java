package com.weather.repository;

import com.weather.entity.Pincode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Pincode entity operations
 */
@Repository
public interface PincodeRepository extends JpaRepository<Pincode, Long> {

    /**
     * Find pincode by pincode string
     * 
     * @param pincode the pincode to search for
     * @return Optional containing the pincode if found
     */
    Optional<Pincode> findByPincode(String pincode);

    /**
     * Check if a pincode exists
     * 
     * @param pincode the pincode to check
     * @return true if pincode exists, false otherwise
     */
    boolean existsByPincode(String pincode);

    /**
     * Find pincode with weather data count
     * 
     * @param pincode the pincode to search for
     * @return Optional containing the pincode with weather data count
     */
    @Query("SELECT p FROM Pincode p WHERE p.pincode = :pincode")
    Optional<Pincode> findWithWeatherData(@Param("pincode") String pincode);
}
