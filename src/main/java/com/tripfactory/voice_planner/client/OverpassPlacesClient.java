package com.tripfactory.voice_planner.client;

import com.tripfactory.voice_planner.config.NearbyConfig;
import com.tripfactory.voice_planner.model.NearbyPlace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class OverpassPlacesClient {

    @Value("${overpass.api.url}")
    private String overpassUrl;

    private final NearbyConfig config;
    private final RestTemplate restTemplate = new RestTemplate();

    public OverpassPlacesClient(NearbyConfig config) {
        this.config = config;
    }

    @SuppressWarnings("unchecked")
    public List<NearbyPlace> fetchNearbyPlaces(double lat, double lon) {
        List<NearbyPlace> places = new ArrayList<>();

        try {
            int radius = config.getSearch().getRadiusMeters();
            List<String> tags = config.getOsm().getTags();

            // Build Overpass QL query
            StringBuilder tagQuery = new StringBuilder();
            for (String tag : tags) {
                tagQuery.append(String.format("  node(around:%d,%f,%f)[\"%s\"];\n", 
                    radius, lat, lon, tag));
                tagQuery.append(String.format("  way(around:%d,%f,%f)[\"%s\"];\n", 
                    radius, lat, lon, tag));
            }

            String query = String.format("""
                [out:json][timeout:25];
                (
                %s
                );
                out body;
                >;
                out skel qt;
                """, tagQuery.toString());

            // Make request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            HttpEntity<String> request = new HttpEntity<>(query, headers);

            Map<String, Object> response = 
                restTemplate.postForObject(overpassUrl, request, Map.class);

            if (response != null && response.containsKey("elements")) {
                List<Map<String, Object>> elements = 
                    (List<Map<String, Object>>) response.get("elements");

                for (Map<String, Object> element : elements) {
                    if (element.containsKey("tags")) {
                        Map<String, Object> elementTags = 
                            (Map<String, Object>) element.get("tags");
                        
                        String name = (String) elementTags.get("name");
                        if (name == null || name.isEmpty()) continue;

                        // Determine type
                        String type = determineType(elementTags);

                        // Calculate rating (mock for OSM data)
                        double rating = 4.0;

                        places.add(new NearbyPlace(name, type, rating));

                        if (places.size() >= config.getSearch().getMaxResults()) {
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Overpass API error: " + e.getMessage());
            e.printStackTrace();
        }

        return places;
    }

    private String determineType(Map<String, Object> tags) {
        if (tags.containsKey("tourism")) return (String) tags.get("tourism");
        if (tags.containsKey("amenity")) return (String) tags.get("amenity");
        if (tags.containsKey("leisure")) return (String) tags.get("leisure");
        if (tags.containsKey("historic")) return (String) tags.get("historic");
        if (tags.containsKey("natural")) return (String) tags.get("natural");
        return "place";
    }
}
