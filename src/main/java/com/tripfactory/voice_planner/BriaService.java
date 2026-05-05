package com.tripfactory.voice_planner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class BriaService {

    @Value("${tripfactory.bria.key}")
    private String briaApiKey;

    private static final String BRIA_GENERATE_URL = "https://engine.prod.bria-api.com/v2/image/generate";
    
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(60))
            .build();
    private static final ObjectMapper mapper = new ObjectMapper();

    public String generateImage(String prompt) {
        try {
            // 1. START GENERATION
            Map<String, Object> payload = new HashMap<>();
            payload.put("prompt", "Travel photography, 4k, photorealistic, " + prompt);
            payload.put("model_version", "FIBO");
            payload.put("aspect_ratio", "16:9");
            payload.put("num_images", 1);
            payload.put("sync", false);

            String jsonBody = mapper.writeValueAsString(payload);
            System.out.println("🎨 Sending to BRIA: " + BRIA_GENERATE_URL);

            HttpRequest startRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BRIA_GENERATE_URL))
                    .header("api_token", briaApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> startResponse = client.send(startRequest, HttpResponse.BodyHandlers.ofString());
            
            if (startResponse.statusCode() != 200 && startResponse.statusCode() != 202) {
                System.out.println("❌ Start Failed: " + startResponse.body());
                return "Error: BRIA Start Failed (" + startResponse.statusCode() + ")";
            }

            Map<String, Object> startMap = mapper.readValue(startResponse.body(), Map.class);
            
            String pollUrl = null;
            if (startMap.containsKey("result_url")) pollUrl = (String) startMap.get("result_url");
            else if (startMap.containsKey("status_url")) pollUrl = (String) startMap.get("status_url");

            if (pollUrl == null) return "Error: No polling URL found.";

            System.out.println("⏳ Polling URL: " + pollUrl);

            // 2. POLL FOR RESULTS
            for (int i = 0; i < 45; i++) { 
                TimeUnit.SECONDS.sleep(2);

                HttpRequest pollRequest = HttpRequest.newBuilder()
                        .uri(URI.create(pollUrl))
                        .header("api_token", briaApiKey)
                        .GET()
                        .build();

                HttpResponse<String> pollResponse = client.send(pollRequest, HttpResponse.BodyHandlers.ofString());
                String pollBody = pollResponse.body();
                Map<String, Object> pollMap = mapper.readValue(pollBody, Map.class);

                String status = (String) pollMap.get("status");
                System.out.println("   Attempt " + (i+1) + ": Status = " + status);

                if ("COMPLETED".equalsIgnoreCase(status) || "complete".equalsIgnoreCase(status)) {
                    System.out.println("✅ Generation Complete!");
                    
                    Map<String, Object> resultMap = (Map<String, Object>) pollMap.get("result");
                    
                    // 🛡️ FINAL FIX: Extract correct key 'image_url'
                    if (resultMap.containsKey("image_url")) {
                        return (String) resultMap.get("image_url");
                    } else {
                        // Fallback just in case structure changes again
                        System.out.println("❌ JSON Structure Mismatch. Available keys: " + resultMap.keySet());
                        return "Error: JSON key 'image_url' missing.";
                    }
                } 
                else if ("failed".equalsIgnoreCase(status)) {
                    System.out.println("❌ API FAILED: " + pollBody);
                    return "Error: Image generation failed.";
                }
            }

            return "Error: Timed out waiting for image.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
}