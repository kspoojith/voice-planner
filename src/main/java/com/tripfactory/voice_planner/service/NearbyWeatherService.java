package com.tripfactory.voice_planner.service;

import com.tripfactory.voice_planner.util.WeatherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class NearbyWeatherService {

    @Value("${tripfactory.openweathermap.key:NONE}")
    private String weatherApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("unchecked")
    public WeatherType getWeatherType(double lat, double lng) {
        if (weatherApiKey == null || weatherApiKey.equals("NONE") || weatherApiKey.length() < 10) {
            return WeatherType.CLEAR;
        }

        try {
            String url = String.format(
                "https://api.openweathermap.org/data/2.5/weather?lat=%f&lon=%f&appid=%s&units=metric",
                lat, lng, weatherApiKey
            );

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            if (response == null) {
                return WeatherType.CLEAR;
            }

            // Extract weather condition
            var weatherArray = (java.util.List<Map<String, Object>>) response.get("weather");
            if (weatherArray != null && !weatherArray.isEmpty()) {
                String main = (String) weatherArray.get(0).get("main");
                
                if (main != null) {
                    // Check temperature
                    Map<String, Object> mainData = (Map<String, Object>) response.get("main");
                    double temp = 20.0; // default
                    if (mainData != null && mainData.get("temp") != null) {
                        Object tempObj = mainData.get("temp");
                        temp = tempObj instanceof Integer ? ((Integer) tempObj).doubleValue() : (Double) tempObj;
                    }
                    
                    // Return appropriate WeatherType based on condition and temperature
                    return WeatherType.from(main.toUpperCase());
                }
            }

            return WeatherType.CLEAR;
        } catch (Exception e) {
            System.err.println("Error fetching weather: " + e.getMessage());
            return WeatherType.CLEAR;
        }
    }

    public Map<String, Object> getDetailedWeather(double lat, double lng) {
        if (weatherApiKey == null || weatherApiKey.equals("NONE") || weatherApiKey.length() < 10) {
            return Map.of("error", "Weather API key not configured");
        }

        try {
            String url = String.format(
                "https://api.openweathermap.org/data/2.5/weather?lat=%f&lon=%f&appid=%s&units=metric",
                lat, lng, weatherApiKey
            );

            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }
}

