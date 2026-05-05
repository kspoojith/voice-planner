package com.tripfactory.voice_planner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GroqService {

    @Value("${tripfactory.groq.key}") 
    private String groqApiKey;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    public String generateContent(String prompt) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            
            // 👇 UPDATED PROMPT: Removed Weather, Focused on Mood & Location
            String simplifiedPrompt = prompt.replace("and WEATHER context", "")
                    .replace("'weatherNote': 'String',", "") // Remove field from schema instructions
                    .replace("Include 'weatherNote' based on location context.", ""); // Remove rule

            // If the prompt passed in doesn't match exactly, we construct a fresh specific one here 
            // to be safe and ensure the "No Weather" rule is strict.
            String finalPrompt = "You are a Professional Fashion Stylist AI. " +
                    "Analyze the provided Travel Itinerary JSON. " +
                    "Generate a Daily Attire Plan for EACH person in the 'travelerProfile'. " +
                    
                    "RULES: " +
                    "1. Identify travelers (e.g. Adult Male, Child Female). " +
                    "2. Suggest outfits based ONLY on LOCATION VIBE (e.g. Temple=Modest, Club=Party) and SOCIAL CONTEXT (Couple=Romantic, Family=Comfort). " +
                    "3. IGNORE WEATHER. Focus purely on style and occasion. " +
                    "4. Provide specific 'reason' related to the activity or vibe. " +
                    
                    "INPUT JSON: " + prompt.substring(prompt.indexOf("INPUT JSON:")) + // Extract JSON part from original prompt
                    
                    " OUTPUT FORMAT: Return ONLY valid JSON matching this schema: " +
                    "{" +
                    "  'dailyAttire': [" +
                    "    {" +
                    "      'day': 1," +
                    "      'locationVibe': 'String (e.g. Urban Chic, Sacred, Beachy)'," +
                    "      'suggestions': [" +
                    "        {" +
                    "          'traveler': 'String'," +
                    "          'outfit': 'String'," +
                    "          'footwear': 'String'," +
                    "          'accessory': 'String'," +
                    "          'reason': 'String'" +
                    "        }" +
                    "      ]" +
                    "    }" +
                    "  ]" +
                    "}";

            // 1. Construct Request
            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", finalPrompt);

            List<Map<String, Object>> messagesList = new ArrayList<>();
            messagesList.add(userMessage);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama-3.3-70b-versatile"); 
            requestBody.put("messages", messagesList);           
            requestBody.put("temperature", 0.5); 
            requestBody.put("response_format", Map.of("type", "json_object")); 

            String jsonBody = mapper.writeValueAsString(requestBody);
            System.out.println("🔍 Sending Request to Groq (No Weather)...");

            // 2. Send Request
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GROQ_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + groqApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 3. Handle Response
            if (response.statusCode() == 200) {
                Map<String, Object> root = mapper.readValue(response.body(), Map.class);
                List<Map<String, Object>> choices = (List<Map<String, Object>>) root.get("choices");
                Map<String, Object> messageObj = (Map<String, Object>) choices.get(0).get("message");
                String content = (String) messageObj.get("content");
                
                // 🛡️ EXTRACT JSON
                int start = content.indexOf("{");
                int end = content.lastIndexOf("}");
                
                if (start != -1 && end != -1) {
                    String cleanJson = content.substring(start, end + 1);
                    return cleanJson;
                } else {
                    return content;
                }
            } else {
                System.out.println("❌ Groq API Error: " + response.body());
                return "{\"error\": \"Groq API Failed: " + response.statusCode() + "\"}";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"error\": \"Groq Service Exception: " + e.getMessage() + "\"}";
        }
    }
}