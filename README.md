# Weather Info API

A REST API for weather information by pincode with caching optimization built using Spring Boot and Java.

## Overview

This API provides weather information for specific pincodes and dates, optimizing API calls by:
- Caching pincode coordinates (latitude, longitude)
- Caching weather data to minimize external API calls
- Using OpenWeather Geocoding API for pincode to coordinates conversion
- Using OpenWeather Weather API for weather information

## Features

- **RESTful API**: Clean REST endpoints following best practices
- **Caching Optimization**: Intelligent caching to minimize external API calls
- **Database Storage**: Persistent storage of pincode coordinates and weather data
- **Comprehensive Testing**: Full test coverage with unit, integration, and API tests
- **API Documentation**: Swagger/OpenAPI documentation for easy exploration
- **Error Handling**: Robust error handling with meaningful error messages
- **Validation**: Input validation for all API endpoints

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (for development/testing)
- **MySQL** (for production)
- **Spring WebFlux** (for reactive HTTP client)
- **OpenWeather API**
- **JUnit 5** (for testing)
- **Mockito** (for mocking)
- **Swagger/OpenAPI 3** (for documentation)
- **Maven** (for build management)

## Prerequisites

- Java 17 or higher
- Maven 3.6.0 or higher
- OpenWeather API key (free from https://openweathermap.org/api)

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd weather-info-api
```

### 2. Configure OpenWeather API Key

1. Get a free API key from [OpenWeather](https://openweathermap.org/api)
2. Update the `application.properties` file:

```properties
openweather.api.key=your_actual_api_key_here
```

### 3. Build the Application

```bash
mvn clean install
```

### 4. Run the Application

#### Development Mode
```bash
mvn spring-boot:run
```

#### Production Mode
```bash
java -jar target/weather-info-api-1.0.0.jar
```

### 5. Verify the Application

The application will start on `http://localhost:8080`

- Health Check: `http://localhost:8080/api/v1/weather/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/api-docs`

## API Endpoints

### 1. Get Weather Information

#### POST /api/v1/weather/info

**Request Body:**
```json
{
  "pincode": "411014",
  "forDate": "2020-10-15"
}
```

**Response:**
```json
{
  "pincode": "411014",
  "weatherDate": "2020-10-15",
  "temperature": 28.5,
  "feelsLike": 30.2,
  "humidity": 65,
  "pressure": 1013.25,
  "windSpeed": 3.5,
  "windDirection": 180,
  "visibility": 10.0,
  "cloudiness": 40,
  "weatherCondition": "Clear",
  "weatherDescription": "clear sky",
  "iconCode": "01d",
  "sunrise": "2020-10-15T06:30:00",
  "sunset": "2020-10-15T18:15:00",
  "dataSource": "OPENWEATHER_API",
  "responseTimestamp": "2023-12-07T10:30:00",
  "cached": false
}
```

#### GET /api/v1/weather/info

**Query Parameters:**
- `pincode`: The pincode (e.g., "411014")
- `forDate`: The date in YYYY-MM-DD format (e.g., "2020-10-15")

**Example:**
```
GET /api/v1/weather/info?pincode=411014&forDate=2020-10-15
```

### 2. Health Check

#### GET /api/v1/weather/health

**Response:**
```json
{
  "status": "UP",
  "service": "Weather API"
}
```

## Database Schema

### Pincode Table
- `id`: Primary key
- `pincode`: Unique pincode string
- `latitude`: Latitude coordinate
- `longitude`: Longitude coordinate
- `country_code`: Country code (e.g., "IN")
- `city_name`: City name
- `state_name`: State name
- `created_at`: Record creation timestamp
- `updated_at`: Record update timestamp

### Weather Data Table
- `id`: Primary key
- `pincode_id`: Foreign key to pincode table
- `weather_date`: Date of weather data
- `temperature`: Temperature in Celsius
- `feels_like`: Feels like temperature in Celsius
- `humidity`: Humidity percentage
- `pressure`: Atmospheric pressure in hPa
- `wind_speed`: Wind speed in m/s
- `wind_direction`: Wind direction in degrees
- `visibility`: Visibility in km
- `weather_condition`: Main weather condition
- `weather_description`: Detailed weather description
- `icon_code`: Weather icon code
- `cloudiness`: Cloudiness percentage
- `sunrise`: Sunrise time
- `sunset`: Sunset time
- `data_source`: Source of weather data
- `created_at`: Record creation timestamp
- `updated_at`: Record update timestamp

## Caching Strategy

The API implements a two-level caching strategy:

1. **Database Caching**: Pincode coordinates and weather data are stored in the database
2. **Application Caching**: Spring Boot caching is used for frequently accessed data

### Cache Keys
- Weather data: `{pincode}:{date}` (e.g., "411014:2020-10-15")

### Cache Behavior
- First API call for a pincode/date combination fetches data from OpenWeather API and stores it
- Subsequent calls return cached data from database
- Cache is automatically updated when new data is fetched

## Testing

### Run All Tests
```bash
mvn test
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
```

### Run Specific Test Classes
```bash
mvn test -Dtest=WeatherServiceTest
mvn test -Dtest=WeatherControllerTest
mvn test -Dtest=WeatherApiIntegrationTest
```

### Test Coverage
The project includes comprehensive tests:
- **Unit Tests**: Service layer, repository layer
- **Integration Tests**: Full API integration
- **Controller Tests**: REST endpoint testing

## Configuration

### Application Properties

#### Development (H2 Database)
```properties
# Database
spring.datasource.url=jdbc:h2:mem:weatherdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password

# JPA
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
```

#### Production (MySQL)
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/weather_db
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=your_password

# JPA
spring.jpa.hibernate.ddl-auto=update
```

### Environment Variables
You can also configure using environment variables:
- `OPENWEATHER_API_KEY`: Your OpenWeather API key
- `SERVER_PORT`: Server port (default: 8080)

## Error Handling

The API provides comprehensive error handling:

### HTTP Status Codes
- `200 OK`: Successful request
- `400 Bad Request`: Invalid input parameters
- `404 Not Found`: Weather data not available
- `500 Internal Server Error`: Server error
- `503 Service Unavailable`: External API unavailable

### Error Response Format
```json
{
  "status": 400,
  "error": "Validation failed",
  "message": "Pincode is required",
  "path": "/api/v1/weather/info",
  "timestamp": "2023-12-07T10:30:00"
}
```

## Performance Considerations

### API Call Optimization
1. **Pincode Caching**: Coordinates are cached after first lookup
2. **Weather Data Caching**: Weather data is cached for each pincode/date combination
3. **Database Indexing**: Proper indexes on frequently queried fields
4. **Connection Pooling**: Efficient database connection management

### Rate Limiting
- OpenWeather API has rate limits (free tier: 60 calls/minute)
- Caching helps minimize API calls
- Consider implementing rate limiting for production use

## Monitoring and Logging

### Logging Levels
- `DEBUG`: Detailed debugging information
- `INFO`: General information about application flow
- `WARN`: Potentially harmful situations
- `ERROR`: Error events that might still allow the application to continue

### Health Monitoring
- Health check endpoint for monitoring
- Database connectivity checks
- External API availability monitoring

## Production Deployment

### Docker Deployment
```dockerfile
FROM openjdk:17-jre-slim
COPY target/weather-info-api-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Environment Configuration
- Use environment variables for sensitive configuration
- Configure external database (MySQL/PostgreSQL)
- Set up proper logging configuration
- Configure monitoring and alerting

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Run all tests and ensure they pass
6. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Email: support@weather-api.com
- Issues: Create an issue in the repository
- Documentation: Check the Swagger UI at `/swagger-ui.html`

## API Examples

### Example 1: First Request (Cache Miss)
```bash
curl -X POST http://localhost:8080/api/v1/weather/info \
  -H "Content-Type: application/json" \
  -d '{"pincode":"411014","forDate":"2020-10-15"}'
```
Response will have `"cached": false`

### Example 2: Second Request (Cache Hit)
```bash
curl -X POST http://localhost:8080/api/v1/weather/info \
  -H "Content-Type: application/json" \
  -d '{"pincode":"411014","forDate":"2020-10-15"}'
```
Response will have `"cached": true`

### Example 3: GET Request
```bash
curl "http://localhost:8080/api/v1/weather/info?pincode=411014&forDate=2020-10-15"
```

## Troubleshooting

### Common Issues

1. **API Key Issues**
   - Ensure your OpenWeather API key is valid
   - Check if the key has sufficient quota

2. **Database Connection Issues**
   - Verify database configuration
   - Check database connectivity

3. **Port Conflicts**
   - Change server port in application.properties
   - Check if port is already in use

4. **Build Issues**
   - Ensure Java 17 is installed
   - Check Maven version compatibility

### Debug Mode
Enable debug logging:
```properties
logging.level.com.weather=DEBUG
logging.level.org.springframework.web=DEBUG
```
