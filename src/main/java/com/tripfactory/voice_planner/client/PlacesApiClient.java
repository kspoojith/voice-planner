package com.tripfactory.voice_planner.client;

import com.tripfactory.voice_planner.model.NearbyPlace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
public class PlacesApiClient {

    @Value("${tripfactory.ai.key}")
    private String googleApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("unchecked")
    public List<NearbyPlace> fetchNearbyPlaces(double lat, double lon) {
        List<NearbyPlace> allPlaces = new ArrayList<>();

        // Define place types to search for
        String[] placeTypes = {
            "restaurant", 
            "cafe", 
            "tourist_attraction", 
            "museum",
            "park",
            "shopping_mall",
            "movie_theater"
        };

        try {
            // Use Google Places API Nearby Search
            String url = String.format(
                "https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=%f,%f&radius=3000&key=%s",
                lat, lon, googleApiKey
            );

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !"OK".equals(response.get("status"))) {
                System.err.println("Google Places API error: " + response);
                return allPlaces;
            }

            List<Map<String, Object>> results = 
                (List<Map<String, Object>>) response.get("results");

            if (results == null) return allPlaces;

            // Process each place
            for (Map<String, Object> place : results) {
                String name = (String) place.get("name");
                List<String> types = (List<String>) place.get("types");
                
                if (name == null || name.isEmpty()) continue;

                // Get rating (default to 4.0 if not available)
                double rating = 4.0;
                if (place.get("rating") != null) {
                    Object ratingObj = place.get("rating");
                    if (ratingObj instanceof Integer) {
                        rating = ((Integer) ratingObj).doubleValue();
                    } else if (ratingObj instanceof Double) {
                        rating = (Double) ratingObj;
                    }
                }

                // Get primary type
                String primaryType = "place";
                if (types != null && !types.isEmpty()) {
                    primaryType = types.get(0);
                }

                // Check if place is currently open (if available)
                Map<String, Object> openingHours = 
                    (Map<String, Object>) place.get("opening_hours");
                boolean isOpen = true;
                if (openingHours != null && openingHours.containsKey("open_now")) {
                    isOpen = (Boolean) openingHours.get("open_now");
                }

                // Only add places with decent ratings and currently open
                if (rating >= 3.5 && isOpen) {
                    allPlaces.add(new NearbyPlace(name, primaryType, rating));
                }

                // Limit to top 20 places
                if (allPlaces.size() >= 20) break;
            }

            // Sort by rating (highest first)
            allPlaces.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));

        } catch (Exception e) {
            System.err.println("Error fetching places from Google API: " + e.getMessage());
            e.printStackTrace();
        }

        return allPlaces;
    }
}
