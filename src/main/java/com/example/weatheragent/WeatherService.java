package com.example.weatheragent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);
    private final RestClient restClient;

    public WeatherService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Tool(description = "Get the current live weather (temperature, wind speed, and rain) for a given city.")
    public String getCurrentWeather(
            @ToolParam(description = "The name of the city, e.g., London, Tokyo, or New York") String city) {

        log.info("AI Agent called getCurrentWeather for city: {}", city);

        // city name ->latitude & longitude
        GeoResponse geo = restClient.get()
                .uri("https://geocoding-api.open-meteo.com/v1/search?name={city}&count=1&language=en&format=json", city)
                .retrieve()
                .body(GeoResponse.class);

        if (geo == null || geo.results() == null || geo.results().isEmpty()) {
            return "Could not find location: " + city;
        }

        GeoResult location = geo.results().getFirst();

        // fetch weather for those coordinates
        WeatherResponse weather = restClient.get()
                .uri("https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m",
                        location.latitude(), location.longitude())
                .retrieve()
                .body(WeatherResponse.class);

        if (weather == null || weather.current() == null) {
            return "Could not retrieve weather data for " + location.name();
        }

        CurrentWeather current = weather.current();
        return String.format(
                "Current weather in %s, %s: %.1f°C, Humidity: %d%%, Precipitation: %.1f mm, Wind Speed: %.1f km/h",
                location.name(),
                location.country(),
                current.temperature_2m(),
                current.relative_humidity_2m(),
                current.precipitation(),
                current.wind_speed_10m()
        );
    }

    record GeoResponse(List<GeoResult> results) {}
    record GeoResult(String name, String country, double latitude, double longitude) {}
    record WeatherResponse(CurrentWeather current) {}
    record CurrentWeather(double temperature_2m, int relative_humidity_2m, double precipitation, double wind_speed_10m) {}
}