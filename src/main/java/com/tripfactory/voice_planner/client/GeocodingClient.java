package com.tripfactory.voice_planner.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class GeocodingClient {

    @Value("${geocoding.nominatim.url}")
    private String nominatimUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("unchecked")
    public double[] getLatLng(String city) {
        try {
            String url = String.format("%s/search?q=%s&format=json&limit=1", 
                nominatimUrl, city);

            List<Map<String, Object>> response = 
                restTemplate.getForObject(url, List.class);

            if (response != null && !response.isEmpty()) {
                Map<String, Object> result = response.get(0);
                double lat = Double.parseDouble((String) result.get("lat"));
                double lon = Double.parseDouble((String) result.get("lon"));
                return new double[]{lat, lon};
            }
        } catch (Exception e) {
            System.err.println("Geocoding error for: " + city + " - " + e.getMessage());
        }

        // Default fallback (Mumbai coordinates)
        return new double[]{19.0760, 72.8777};
    }
}
