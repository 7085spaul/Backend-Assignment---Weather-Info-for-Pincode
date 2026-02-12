package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for OpenWeather Geocoding API response
 */
public class GeocodingResponse {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("local_names")
    private Object localNames;
    
    @JsonProperty("lat")
    private Double lat;
    
    @JsonProperty("lon")
    private Double lon;
    
    @JsonProperty("country")
    private String country;
    
    @JsonProperty("state")
    private String state;

    // Constructors
    public GeocodingResponse() {}

    public GeocodingResponse(Double lat, Double lon, String name, String country) {
        this.lat = lat;
        this.lon = lon;
        this.name = name;
        this.country = country;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Object getLocalNames() {
        return localNames;
    }

    public void setLocalNames(Object localNames) {
        this.localNames = localNames;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "GeocodingResponse{" +
                "name='" + name + '\'' +
                ", lat=" + lat +
                ", lon=" + lon +
                ", country='" + country + '\'' +
                ", state='" + state + '\'' +
                '}';
    }
}
