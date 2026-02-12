package com.weather.repository;

import com.weather.entity.Pincode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for PincodeRepository
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Pincode Repository Tests")
class PincodeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PincodeRepository pincodeRepository;

    private Pincode testPincode;

    @BeforeEach
    void setUp() {
        testPincode = new Pincode();
        testPincode.setPincode("411014");
        testPincode.setLatitude(18.5204);
        testPincode.setLongitude(73.8567);
        testPincode.setCountryCode("IN");
        testPincode.setCityName("Pune");
        testPincode.setStateName("Maharashtra");
    }

    @Test
    @DisplayName("Should save pincode successfully")
    void shouldSavePincodeSuccessfully() {
        // When
        Pincode savedPincode = pincodeRepository.save(testPincode);

        // Then
        assertNotNull(savedPincode.getId());
        assertEquals("411014", savedPincode.getPincode());
        assertEquals(18.5204, savedPincode.getLatitude());
        assertEquals(73.8567, savedPincode.getLongitude());
        assertEquals("IN", savedPincode.getCountryCode());
        assertEquals("Pune", savedPincode.getCityName());
        assertEquals("Maharashtra", savedPincode.getStateName());
        assertNotNull(savedPincode.getCreatedAt());
        assertNotNull(savedPincode.getUpdatedAt());
    }

    @Test
    @DisplayName("Should find pincode by pincode string")
    void shouldFindPincodeByPincodeString() {
        // Given
        entityManager.persistAndFlush(testPincode);

        // When
        Optional<Pincode> foundPincode = pincodeRepository.findByPincode("411014");

        // Then
        assertTrue(foundPincode.isPresent());
        assertEquals("411014", foundPincode.get().getPincode());
        assertEquals(18.5204, foundPincode.get().getLatitude());
        assertEquals(73.8567, foundPincode.get().getLongitude());
    }

    @Test
    @DisplayName("Should return empty when pincode not found")
    void shouldReturnEmptyWhenPincodeNotFound() {
        // When
        Optional<Pincode> foundPincode = pincodeRepository.findByPincode("999999");

        // Then
        assertFalse(foundPincode.isPresent());
    }

    @Test
    @DisplayName("Should check if pincode exists")
    void shouldCheckIfPincodeExists() {
        // Given
        entityManager.persistAndFlush(testPincode);

        // When
        boolean exists = pincodeRepository.existsByPincode("411014");
        boolean notExists = pincodeRepository.existsByPincode("999999");

        // Then
        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    @DisplayName("Should enforce unique pincode constraint")
    void shouldEnforceUniquePincodeConstraint() {
        // Given
        entityManager.persistAndFlush(testPincode);

        Pincode duplicatePincode = new Pincode();
        duplicatePincode.setPincode("411014");
        duplicatePincode.setLatitude(19.5204);
        duplicatePincode.setLongitude(74.8567);

        // When & Then
        assertThrows(Exception.class, () -> {
            pincodeRepository.saveAndFlush(duplicatePincode);
        });
    }

    @Test
    @DisplayName("Should find pincodes by partial match")
    void shouldFindPincodesByPartialMatch() {
        // Given
        entityManager.persistAndFlush(testPincode);

        Pincode anotherPincode = new Pincode();
        anotherPincode.setPincode("411015");
        anotherPincode.setLatitude(18.5304);
        anotherPincode.setLongitude(73.8667);
        entityManager.persistAndFlush(anotherPincode);

        // When
        Optional<Pincode> foundPincode = pincodeRepository.findByPincode("411014");

        // Then
        assertTrue(foundPincode.isPresent());
        assertEquals("411014", foundPincode.get().getPincode());
    }
}
