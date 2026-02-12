package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Arrays;

/**
 * DTO for OpenWeather Weather API response
 */
public class WeatherApiResponse {
    
    @JsonProperty("coord")
    private Coordinates coord;
    
    @JsonProperty("weather")
    private Weather[] weather;
    
    @JsonProperty("base")
    private String base;
    
    @JsonProperty("main")
    private Main main;
    
    @JsonProperty("visibility")
    private Integer visibility;
    
    @JsonProperty("wind")
    private Wind wind;
    
    @JsonProperty("clouds")
    private Clouds clouds;
    
    @JsonProperty("dt")
    private Long dt;
    
    @JsonProperty("sys")
    private Sys sys;
    
    @JsonProperty("timezone")
    private Integer timezone;
    
    @JsonProperty("id")
    private Long id;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("cod")
    private Integer cod;

    // Inner classes
    public static class Coordinates {
        @JsonProperty("lon")
        private Double lon;
        
        @JsonProperty("lat")
        private Double lat;

        public Double getLon() { return lon; }
        public void setLon(Double lon) { this.lon = lon; }
        public Double getLat() { return lat; }
        public void setLat(Double lat) { this.lat = lat; }
    }

    public static class Weather {
        @JsonProperty("id")
        private Integer id;
        
        @JsonProperty("main")
        private String main;
        
        @JsonProperty("description")
        private String description;
        
        @JsonProperty("icon")
        private String icon;

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getMain() { return main; }
        public void setMain(String main) { this.main = main; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
    }

    public static class Main {
        @JsonProperty("temp")
        private Double temp;
        
        @JsonProperty("feels_like")
        private Double feelsLike;
        
        @JsonProperty("temp_min")
        private Double tempMin;
        
        @JsonProperty("temp_max")
        private Double tempMax;
        
        @JsonProperty("pressure")
        private Double pressure;
        
        @JsonProperty("humidity")
        private Integer humidity;
        
        @JsonProperty("sea_level")
        private Double seaLevel;
        
        @JsonProperty("grnd_level")
        private Double grndLevel;

        public Double getTemp() { return temp; }
        public void setTemp(Double temp) { this.temp = temp; }
        public Double getFeelsLike() { return feelsLike; }
        public void setFeelsLike(Double feelsLike) { this.feelsLike = feelsLike; }
        public Double getTempMin() { return tempMin; }
        public void setTempMin(Double tempMin) { this.tempMin = tempMin; }
        public Double getTempMax() { return tempMax; }
        public void setTempMax(Double tempMax) { this.tempMax = tempMax; }
        public Double getPressure() { return pressure; }
        public void setPressure(Double pressure) { this.pressure = pressure; }
        public Integer getHumidity() { return humidity; }
        public void setHumidity(Integer humidity) { this.humidity = humidity; }
        public Double getSeaLevel() { return seaLevel; }
        public void setSeaLevel(Double seaLevel) { this.seaLevel = seaLevel; }
        public Double getGrndLevel() { return grndLevel; }
        public void setGrndLevel(Double grndLevel) { this.grndLevel = grndLevel; }
    }

    public static class Wind {
        @JsonProperty("speed")
        private Double speed;
        
        @JsonProperty("deg")
        private Integer deg;
        
        @JsonProperty("gust")
        private Double gust;

        public Double getSpeed() { return speed; }
        public void setSpeed(Double speed) { this.speed = speed; }
        public Integer getDeg() { return deg; }
        public void setDeg(Integer deg) { this.deg = deg; }
        public Double getGust() { return gust; }
        public void setGust(Double gust) { this.gust = gust; }
    }

    public static class Clouds {
        @JsonProperty("all")
        private Integer all;

        public Integer getAll() { return all; }
        public void setAll(Integer all) { this.all = all; }
    }

    public static class Sys {
        @JsonProperty("type")
        private Integer type;
        
        @JsonProperty("id")
        private Long id;
        
        @JsonProperty("country")
        private String country;
        
        @JsonProperty("sunrise")
        private Long sunrise;
        
        @JsonProperty("sunset")
        private Long sunset;

        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        public Long getSunrise() { return sunrise; }
        public void setSunrise(Long sunrise) { this.sunrise = sunrise; }
        public Long getSunset() { return sunset; }
        public void setSunset(Long sunset) { this.sunset = sunset; }
    }

    // Getters and Setters for main class
    public Coordinates getCoord() { return coord; }
    public void setCoord(Coordinates coord) { this.coord = coord; }
    public Weather[] getWeather() { return weather; }
    public void setWeather(Weather[] weather) { this.weather = weather; }
    public String getBase() { return base; }
    public void setBase(String base) { this.base = base; }
    public Main getMain() { return main; }
    public void setMain(Main main) { this.main = main; }
    public Integer getVisibility() { return visibility; }
    public void setVisibility(Integer visibility) { this.visibility = visibility; }
    public Wind getWind() { return wind; }
    public void setWind(Wind wind) { this.wind = wind; }
    public Clouds getClouds() { return clouds; }
    public void setClouds(Clouds clouds) { this.clouds = clouds; }
    public Long getDt() { return dt; }
    public void setDt(Long dt) { this.dt = dt; }
    public Sys getSys() { return sys; }
    public void setSys(Sys sys) { this.sys = sys; }
    public Integer getTimezone() { return timezone; }
    public void setTimezone(Integer timezone) { this.timezone = timezone; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getCod() { return cod; }
    public void setCod(Integer cod) { this.cod = cod; }

    @Override
    public String toString() {
        return "WeatherApiResponse{" +
                "coord=" + coord +
                ", weather=" + Arrays.toString(weather) +
                ", main=" + main +
                ", wind=" + wind +
                ", clouds=" + clouds +
                ", name='" + name + '\'' +
                '}';
    }
}
