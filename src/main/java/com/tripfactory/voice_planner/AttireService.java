package com.tripfactory.voice_planner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AttireService {

    @Autowired
    private GroqService groqService; // 👈 Using Groq now

    public Map<String, Object> generateAttireWithAI(Map<String, Object> tripData) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String itineraryJson = mapper.writeValueAsString(tripData);

            // Detailed Prompt for Llama-3
            String prompt = "You are a Professional Fashion Stylist AI. " +
                    "Analyze the provided Travel Itinerary JSON. " +
                    "Generate a Daily Attire Plan for EACH person in the 'travelerProfile'. " +
                    
                    "RULES: " +
                    "1. Identify travelers (e.g. Adult Male, Child Female). " +
                    "2. Suggest outfits based on LOCATION VIBE (Temple=Modest, Club=Fancy) and WEATHER context. " +
                    "3. Provide specific 'reason'. " +
                    
                    "INPUT JSON: " + itineraryJson + " " +
                    
                    "OUTPUT FORMAT: Return ONLY valid JSON matching this schema: " +
                    "{" +
                    "  'dailyAttire': [" +
                    "    {" +
                    "      'day': 1," +
                    "      'locationVibe': 'String'," +
                    "      'weatherNote': 'String'," +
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

            System.out.println("👗 Sending Request to Grok (Llama-3)...");
            String jsonResponse = groqService.generateContent(prompt);
            
            return mapper.readValue(jsonResponse, Map.class);

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("error", "Failed to generate attire: " + e.getMessage());
        }
    }
}